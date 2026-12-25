<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 15-08-2016
 * Time: 23:06
 */
class user
{

    private mysqli $con;
    private int $isSlaveCall;
    private ?PDO $pdo_con = null;

    //Class constructor
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'time.php';
        require_once 'school.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'teacher.php';
        require_once 'staff.php';
        require_once 'principal.php';
        require_once 'schoolAdmin.php';
        require_once 'exStudent.php';
        require_once 'trustee.php';
        require_once 'main.php';
        require_once 'settings.php';
        require_once 'subscription.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();

        $this->isSlaveCall = $db->isSlaveCall();

        $this->pdo_con = $db->pdoConnect();
    }

    public function updateToken($userId, $token, $userOnline)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET token = ?, date_modified = ? 
            WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $token, $dateModified, $userId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();

                $user = new user();
                $user->setUserOnline($userId, $userOnline);
                $user->setUserLastSeen($userId);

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

    public function updateApiTokens($userId, $publicToken, $privateToken)
    {
        try {

            $stmt = $this->con->prepare("UPDATE users SET public_api_token = ?, private_api_token = ?, date_modified = ? WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssi", $publicToken, $privateToken, $dateModified, $userId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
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

    public function getPrivateApiToken($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT private_api_token FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $privateApiToken = null;
                $stmt->bind_result($privateApiToken);
                $stmt->fetch();
                $stmt->close();
                return $privateApiToken;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPublicApiToken($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT public_api_token FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $publicApiToken = null;
                $stmt->bind_result($publicApiToken);
                $stmt->fetch();
                $stmt->close();
                return $publicApiToken;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserNameFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT name FROM users WHERE user_id = ? LIMIT 1");
            $stmt->bind_param("s", $userId);
            if ($stmt->execute()) {
                $name = $stmt->get_result()->fetch_object()->name;
                $stmt->close();
                return $name;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserNameFromUserPrimeId($userPrimeId)
    {
        try {
            $firstName = $this->getPrimeUserFirstName($userPrimeId);
            $lastName = $this->getPrimeUserLastName($userPrimeId);
            $name = $firstName . " " . $lastName;
            return $name;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGoogleProfilePicFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_google_profile_pic FROM users WHERE user_id = ? LIMIT 1;");
            $stmt->bind_param("s", $userId);
            if ($stmt->execute()) {
                $userGoogleProfilePic = $stmt->get_result()->fetch_object()->user_google_profile_pic;
                $stmt->close();
                return $userGoogleProfilePic;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function apiLog($userId, $apiName, $verificationSuccessful)
    {
        try {
            $isPrime = 0;
            $stmt = $this->con->prepare("INSERT INTO api_log (user_id, api_name, date_created, 
            verification_successful, is_prime) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("issii", $userId, $apiName, $dateCreated, $verificationSuccessful, $isPrime); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $lastId = mysqli_insert_id($this->con);
                $stmt->close();
                // return true; - return last id if true
                return $lastId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function apiLogNew($userAccountType, $userId, $apiParent, $apiName, $verificationSuccessful)
    {
        try {
            $isPrime = 0;
            $stmt = $this->con->prepare("INSERT INTO api_log (user_account_type, user_id, parent, 
            api_name, date_created, verification_successful, is_prime, is_slave_call) 
            VALUES (?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $isSlaveCall = $this->isSlaveCall;

            $stmt->bind_param("sisssiii", $userAccountType, $userId, $apiParent, $apiName,
                $dateCreated, $verificationSuccessful, $isPrime, $isSlaveCall); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $lastId = mysqli_insert_id($this->con);
                $stmt->close();
                // return true; - return last id if true
                return $lastId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables,
                                $userAccountId, $userSubAccountType, $schoolId, $apiParent)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_api_log (api_log_id, user_prime_id, 
            variables, user_account_id,user_account_type,school_id,api_parent) VALUES (?,?,?,?,?,?,?);");
            $stmt->bind_param("iisisis", $publicApiTokenValid, $userPrimeId,
                $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $this->setIsPrimeFromApiLogId($publicApiTokenValid);
                $stmt->close();
                // return true; - return last id if true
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


    public function setUserOnline($userId, $userOnline)
    {
        try {
            $userIs = (int) $userOnline;
            if (is_bool($userOnline)) {
                if ($userOnline) {
                    $userIs = 1;
                } else {
                    $userIs = 0;
                }
            }

            $stmt = $this->con->prepare("UPDATE users SET user_online = ? WHERE users.user_id = ?;");
            $stmt->bind_param("ii", $userIs, $userId);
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

    public function isUserOnline($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_last_seen FROM users WHERE user_id = ? LIMIT 1;");
            $stmt->bind_param("i", $userId);
            //Executing the statement
            if ($stmt->execute()) {
                $userLastSeen = $stmt->get_result()->fetch_object()->user_last_seen;
                $currentTime = getComplexTime();
                $st_time = strtotime($userLastSeen);
                $cur_time = strtotime($currentTime) - 5;
                $stmt->close();
                if ($cur_time > $st_time) {
                    $this->setUserOnline($userId, false);
                    return false;
                } else {
                    $this->setUserOnline($userId, true);
                    return true;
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


    public function setUserLastSeen($userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET user_last_seen = ? WHERE users.user_id = ?;");
            $userLastSeen = getServerTimeComplete();
            $stmt->bind_param("si", $userLastSeen, $userId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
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

    public function getUserLastSeen($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_last_seen FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $userLastSeen = null;
                $stmt->bind_result($userLastSeen);
                $stmt->fetch();
                $stmt->close();
                return $userLastSeen;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserOnlineFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_online FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $userOnline = null;
                $stmt->bind_result($userOnline);
                $stmt->fetch();
                $stmt->close();
                return $userOnline;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function setResetUserOnline($userId, $isOnline, $activityTag)
    {
        try {
            if ($this->setUserOnlineFromUserId($userId, $isOnline)) {
                $this->setActivityTagFromUserId($activityTag, $userId);
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUserOnlineFromUserId($userId, $isOnline)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET user_online = ?, date_modified = ? 
            WHERE users.user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isOnline, $dateModified, $userId);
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

    public function setActivityTagFromUserId($activityTag, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET activity_tag = ?, date_modified = ? 
            WHERE users.user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $activityTag, $dateModified, $userId);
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

    public function setActivitySubTagFromUserId($activitySubTag, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET activity_sub_tag = ?, date_modified = ? 
            WHERE users.user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $activitySubTag, $dateModified, $userId);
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

    public function getActivityTagFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT activity_tag FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $activityTag = null;
                $stmt->bind_result($activityTag);
                $stmt->fetch();
                $stmt->close();
                return $activityTag;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getActivitySubTagFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT activity_sub_tag FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $activitySubTag = null;
                $stmt->bind_result($activitySubTag);
                $stmt->fetch();
                $stmt->close();
                return $activitySubTag;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function userExist($profileId, $email)
    {
        try {
            if ($this->userExistFromProfileId($profileId)) {
                return true;
            } elseif ($this->userExistFromEmailId($email)) {
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function userExistFromProfileId($profileId)
    {
        try {
            $stmt = $this->con->prepare("SELECT profile_id FROM users WHERE profile_id = ?;");
            $stmt->bind_param("s", $profileId);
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

    public function userExistFromEmailId($email)
    {
        try {
            $stmt = $this->con->prepare("SELECT email FROM users WHERE email = ?;");
            $stmt->bind_param("s", $email);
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

    public function userMultiple($userId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT user_id FROM prime_users 
            WHERE user_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $userId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 1) {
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

    public function getUserIdFromProfileId($profileId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM users WHERE profile_id= ? LIMIT 1;");
            $stmt->bind_param("s", $profileId);
            if ($stmt->execute()) {
                $userId = $stmt->get_result()->fetch_object()->user_id;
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

    public function getUserIdFromEmailId($email)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM users WHERE email = ? LIMIT 1;");
            $stmt->bind_param("s", $email);
            if ($stmt->execute()) {
                $userId = $stmt->get_result()->fetch_object()->user_id;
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

    public function getUserIdFromPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userId = null;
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

    public function updateUser($profileId, $userId, $email, $name, $phone,
                               $countryCode, $deviceType,
                               $userGoogleProfilePic, $appUserVersion)
    {
        try {
            $stmt = $this->con->prepare("update users set profile_id = IFNULL(?, profile_id), email = IFNULL(?, email), name = IFNULL(?, name),
            country_code = IFNULL(?, country_code), device_type = IFNULL(?, device_type),
            user_google_profile_pic = IFNULL(?, user_google_profile_pic),app_version = IFNULL(?, app_version), date_modified = ? 
            where users.user_id = $userId;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("ssssssis", $profileId, $email, $name, $countryCode,
                $deviceType, $userGoogleProfilePic, $appUserVersion, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                if ($profileId == "0") {
                    $result = $this->generateApiToken($userId);
                    return $result;
                } else {
                    return true;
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

    public function createUser($profileId, $email, $name, $phone,
                               $countryCode, $deviceType, $userGoogleProfilePic, $appUserVersion)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO users (profile_id, token, email, name, phone, country_code, device_type, 
            user_google_profile_pic, user_blocked, user_blocked_message, 
            user_last_seen,public_api_token,private_api_token,user_online,user_typing,user_is,has_job_profile,otp_verified,
            otp_code,app_version,date_created,date_modified,activity_tag,activity_sub_tag) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $token = "";
            $dateModified = getServerTimeComplete();
            $dateCreated = getServerTimeComplete();
            $userLastSeen = getServerTimeComplete();
            $userBlocked = 0;
            $userBlockedMessage = "Please contact Aya School support at support@shamik.app if you see this message";
            $publicApiToken = "";
            $privateApiToken = "";
            $userOnline = 1;
            $userTyping = 0;
            $userIs = "student";
            $hasJobProfile = 0;
            $otpVerified = 0;
            $otpCode = "";
            $activityTag = "";
            $activitySubTag = "";

            $stmt->bind_param("ssssssssissssiisiissssss", $profileId, $token, $email, $name, $phone, $countryCode, $deviceType,
                $userGoogleProfilePic, $userBlocked, $userBlockedMessage,
                $userLastSeen, $publicApiToken, $privateApiToken, $userOnline, $userTyping, $userIs, $hasJobProfile, $otpVerified,
                $otpCode, $appUserVersion, $dateCreated, $dateModified, $activityTag, $activitySubTag); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $userId = mysqli_insert_id($this->con);
                $stmt->close();
                //$userId = $this->getUserIdFromProfileId($profileId);
                $result = $this->generateApiToken($userId);
                $this->sendFirstLoginInGuestWelcomeSmsAndEmail($email, $name, $userId);
                $this->notifyMainUsersOfNewUserCreation($email, $name, $phone, $countryCode, $deviceType, $userGoogleProfilePic, $appUserVersion);
                return $result;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createNonInitializedUser($email, $name, $phone, $countryCode, $deviceType, $userGoogleProfilePic, $appUserVersion)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO users (profile_id, token, email, name, phone, country_code, device_type, 
            user_google_profile_pic, user_blocked, user_blocked_message, 
            user_last_seen,public_api_token,private_api_token,user_online,user_typing,user_is,has_job_profile,otp_verified,
            otp_code,app_version,date_created,date_modified,activity_tag,activity_sub_tag) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $token = "";
            $dateModified = getServerTimeComplete();
            $dateCreated = getServerTimeComplete();
            $userLastSeen = getServerTimeComplete();
            $userBlocked = 0;
            $userBlockedMessage = "Please contact Aya School support at support@shamik.app if you see this message";
            $publicApiToken = "";
            $privateApiToken = "";
            $userOnline = 1;
            $userTyping = 0;
            $userIs = "student";
            $hasJobProfile = 0;
            $otpVerified = 0;
            $otpCode = "";
            $profileId = "0";
            $activityTag = "";
            $activitySubTag = "";

            $stmt->bind_param("ssssssssissssiisiissssss", $profileId, $token, $email, $name, $phone, $countryCode, $deviceType,
                $userGoogleProfilePic, $userBlocked, $userBlockedMessage,
                $userLastSeen, $publicApiToken, $privateApiToken, $userOnline, $userTyping, $userIs, $hasJobProfile, $otpVerified,
                $otpCode, $appUserVersion, $dateCreated, $dateModified, $activityTag, $activitySubTag);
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

    // Will return true if prime .. will also return null
    public function isUserPrime($userId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE user_id = ? 
            AND is_deleted = ?;");
            $stmt->bind_param("ii", $userId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function isUserBlocked($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_blocked FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $userBlocked = null;
                $stmt->bind_result($userBlocked);
                $stmt->close();
                if ($userBlocked == 1) {
                    return true;
                } else {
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

    public function getHasJoProfileFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_job_profile FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $hasJobProfileId = null;
                $stmt->bind_result($hasJobProfileId);
                $stmt->fetch();
                $stmt->close();
                return $hasJobProfileId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserBlockedMessage($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_blocked_message FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $userBlockedMessage = null;
                $stmt->bind_result($userBlockedMessage);
                $stmt->fetch();
                $user = array();
                $user["user_blocked_message"] = $userBlockedMessage;
                $stmt->close();
                return $userBlockedMessage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function blockUser($userId, $userBlockedMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET user_blocked = IFNULL(?, user_blocked), user_blocked_message = IFNULL(?, user_blocked_message), date_modified = ? WHERE user_id= ?;");
            $dateModified = getServerTimeComplete();
            $userBlocked = 1;
            $stmt->bind_param("issi", $userBlocked, $userBlockedMessage, $dateModified, $userId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $this->notifyUserAndMainUserOfUserBlocked($userId, $userBlockedMessage);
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

    public function unblockUser($userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET user_blocked = IFNULL(?, user_blocked), date_modified = ? WHERE user_id= ?;");
            $dateModified = getServerTimeComplete();
            $userBlocked = 0;
            $stmt->bind_param("isi", $userBlocked, $dateModified, $userId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $this->notifyUserAndMainUserOfUserUnBlocked($userId);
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

    public function getPrimeUser($userId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE user_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $userId, $isDeleted);
            if ($stmt->execute()) {
                $primeId = null;
                $stmt->bind_result($primeId);
                $stmt->fetch();
                //$user = array();
                // $user["prime_id"] = $primeId;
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

    public function getPrimeIdFromSchoolIdAndUserId($userId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE user_id = ? AND school_id = ?;");
            $stmt->bind_param("ii", $userId, $schoolId);
            if ($stmt->execute()) {
                $primeId = null;
                $stmt->bind_result($primeId);
                $stmt->fetch();
                //$user = array();
                // $user["prime_id"] = $primeId;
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

    public function userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE user_id = ? AND school_id = ?;");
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

    public function getPrimeUserSchool($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $schoolId = null;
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

    public function getPrimeUserSchools($userId)
    {
        try {
            $school = new school();
            $subscription = new subscription();
            $user = new user();

            $queryListOfPrimeUserSchools = "select user_prime_id, school_id, primary_account_type, default_account_type,
            user_abb, first_name, middle_name, last_name, sex, user_profile_pic_set, 
            user_home_rectangle_image_set, user_home_rectangle_image, user_home_square_image, user_status
            from prime_users where user_id = $userId order by date_created asc;";
            $resultListOfPrimeUserSchools = mysqli_query($this->con, $queryListOfPrimeUserSchools);
            $responseListOfPrimeUserSchools = array();
            while ($row = mysqli_fetch_array($resultListOfPrimeUserSchools)) {
                $userPrimeId = $row['user_prime_id'];
                $schoolId = $row['school_id'];
                $primaryAccountType = $row['primary_account_type'];
                $defaultAccountType = $row['default_account_type'];
                $userAbb = $row['user_abb'];
                $firstName = $row['first_name'];
                $middleName = $row['middle_name'];
                $lastName = $row['last_name'];
                $sex = $row['sex'];
                $userProfilePicSet = $row['user_profile_pic_set'];
                $userHomeRectangleImageSet = $row['user_home_rectangle_image_set'];
                $userHomeRectangleImage = $row['user_home_rectangle_image'];
                $userHomeSquareImage = $row['user_home_square_image'];
                $userStatus = $row['user_status'];

                $hasSchoolBusService = $school->getHasSchoolBusServiceFromSchoolId($schoolId);
                $hasChat = $school->getHasChatFromSchoolId($schoolId);
                $hasContacts = $school->getHasContactsFromSchoolId($schoolId);
                $hasNews = $school->getHasNewsFromSchoolId($schoolId);

                $isStudent = $user->getIsStudentFromUserPrimeId($userPrimeId);
                $isTeacher = $user->getIsTeacherFromUserPrimeId($userPrimeId);
                $isGuardian = $user->getIsGuardianFromUserPrimeId($userPrimeId);
                $isStaff = $user->getIsStaffFromUserPrimeId($userPrimeId);
                $isPrincipal = $user->getIsPrincipalFromUserPrimeId($userPrimeId);
                $isExStudent = $user->getIsExStudentFromUserPrimeId($userPrimeId);
                $isSchoolAdmin = $user->getIsSchoolAdminFromUserPrimeId($userPrimeId);
                $isMain = $user->getIsMainFromUserPrimeId($userPrimeId);
                $isTrustee = $user->getIsTrusteeFromUserPrimeId($userPrimeId);

                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                $schoolIsActive = $subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId);

                $accounts = array();

                $response['guest_school_id'] = $guestSchoolId;

                if ($isStudent == 1) {
                    $student = new student();
                    $studentAccount = $student->getStudentProfile($userPrimeId);
                    if (strcasecmp($sex, 'male') == 0) {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_male_student_1.jpg";
                        $studentAccount["account_valid"] = true;
                        $studentAccount['move_to'] = 'stage5';
                    } else {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_female_student_1.jpg";
                        $studentAccount["account_valid"] = true;
                        $studentAccount['move_to'] = 'stage5';
                    }
                    $accounts["student"] = $studentAccount;
                } else {
                    $studentAccount = array();
                    if (strcasecmp($sex, 'male') == 0) {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_male_student_0.jpg";
                        $studentAccount["account_valid"] = false;
                        $accounts["student"] = $studentAccount;
                    } else {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_female_student_0.jpg";
                        $studentAccount["account_valid"] = false;
                        $accounts["student"] = $studentAccount;
                    }
                }

                if ($isTeacher == 1) {
                    $teacher = new teacher();
                    $teacherAccount = $teacher->getTeacherProfile($userPrimeId);
                    $teacherAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_teacher_1.jpg";
                    $teacherAccount["account_valid"] = true;
                    $teacherAccount['move_to'] = 'stage5';   //
                    $accounts["teacher"] = $teacherAccount;
                } else {
                    $teacherAccount = array();
                    $teacherAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_teacher_0.jpg";
                    $teacherAccount["account_valid"] = false;
                    $accounts["teacher"] = $teacherAccount;
                }

                if ($isGuardian == 1) {
                    $guardian = new guardian();
                    $guardianAccount = array();
                    $guardianMultipleCheck = $guardian->guardianMultiple($userPrimeId);
                    if ($guardianMultipleCheck) {
                        $guardianAccount["accounts"] = "many";
                        $guardianAccount['move_to'] = 'stage4';
                    } else {
                        $guardianAccount = $guardian->getGuardianProfile($userPrimeId);
                        $guardianAccount["accounts"] = "one";
                        $guardianAccount['move_to'] = 'stage5';
                    }

                    $guardianAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guardian_1.jpg";
                    $guardianAccount["account_valid"] = true;
                    $accounts["guardian"] = $guardianAccount;
                } else {
                    $guardianAccount = array();
                    $guardianAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guardian_0.jpg";
                    $guardianAccount["account_valid"] = false;
                    $accounts["guardian"] = $guardianAccount;
                }

                if ($isStaff == 1) {
                    $staff = new staff();
                    $staffAccount = $staff->getStaffProfile($userPrimeId);
                    $staffAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_staff_1.jpg";
                    $staffAccount["account_valid"] = true;
                    $staffAccount['move_to'] = 'stage5';
                    $accounts["staff"] = $staffAccount;
                } else {
                    $staffAccount = array();
                    $staffAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_staff_0.jpg";
                    $staffAccount["account_valid"] = false;
                    $accounts["staff"] = $staffAccount;
                }

                if ($isPrincipal == 1) {
                    $principal = new principal();
                    $principalAccount = $principal->getPrincipalProfile($userPrimeId);
                    $principalAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_principal_1.jpg";
                    $principalAccount["account_valid"] = true;
                    $principalAccount['move_to'] = 'stage5';
                    $accounts["principal"] = $principalAccount;
                } else {
                    $principalAccount = array();
                    $principalAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_principal_0.jpg";
                    $principalAccount["account_valid"] = false;
                    $accounts["principal"] = $principalAccount;
                }

                if ($isExStudent == 1) {
                    $exStudent = new exStudent();
                    $exStudentAccount = $exStudent->getExStudentProfile($userPrimeId);
                    $exStudentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_ex_student_1.jpg";
                    $exStudentAccount["account_valid"] = true;
                    $exStudentAccount['move_to'] = 'stage5';
                    $accounts["ex_student"] = $exStudentAccount;
                } else {
                    $exStudentAccount = array();
                    $exStudentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_ex_student_0.jpg";
                    $exStudentAccount["account_valid"] = false;
                    $accounts["ex_student"] = $exStudentAccount;
                }

                if ($isSchoolAdmin == 1) {
                    $schoolAdmin = new schoolAdmin();
                    $schoolAdminAccount = $schoolAdmin->getSchoolAdminProfile($userPrimeId);
                    $schoolAdminAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_school_admin_1.jpg";
                    $schoolAdminAccount["account_valid"] = true;
                    $schoolAdminAccount['move_to'] = 'stage5';
                    $accounts["school_admin"] = $schoolAdminAccount;
                } else {
                    $schoolAdminAccount = array();
                    $schoolAdminAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_school_admin_0.jpg";
                    $schoolAdminAccount["account_valid"] = false;
                    $accounts["school_admin"] = $schoolAdminAccount;
                }


                if ($isMain == 1) {
                    $main = new main();
                    $mainAccount = $main->getMainProfile($userPrimeId);
                    $mainAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_main_1.jpg";
                    $mainAccount["account_valid"] = true;
                    $mainAccount['move_to'] = 'stage5';
                    $accounts["main"] = $mainAccount;
                } else {
                    $mainAccount = array();
                    $mainAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_main_0.jpg";
                    $mainAccount["account_valid"] = false;
                    $accounts["main"] = $mainAccount;
                }

                if ($isTrustee == 1) {
                    $trustee = new trustee();
                    $trusteeAccount = $trustee->getTrusteeProfile($userPrimeId);
                    $trusteeAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_trustee_1.jpg";
                    $trusteeAccount["account_valid"] = true;
                    $trusteeAccount['move_to'] = 'stage5';
                    $accounts["trustee"] = $trusteeAccount;
                } else {
                    $trusteeAccount = array();
                    $trusteeAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_trustee_0.jpg";
                    $trusteeAccount["account_valid"] = false;
                    $accounts["trustee"] = $trusteeAccount;
                }

                // guest
                $guestAccount = array();
                $guestAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guest_1.jpg";
                $guestAccount["account_valid"] = true;
                $guestAccount["user_sub_account_type"] = "Guest";  // Remember to change this
                $guestAccount['move_to'] = 'stage5';
                $accounts["guest"] = $guestAccount;

                array_push($responseListOfPrimeUserSchools, array(
                    'user_prime_id' => (int) $userPrimeId,
                    'school_id' => (int) $schoolId,
                    'school_is_active' => (int) $schoolIsActive,
                    'school_title' => (string) $schoolTitle,
                    'school_image_link' => (string) $schoolImageLink,
                    'school_has_image' => (int) $schoolHasImage,
                    'school_abb' => (string) $schoolAbb,
                    'primary_account_type' => (string) $primaryAccountType,
                    'default_account_type' => (string) $defaultAccountType,
                    'user_abb' => (string) $userAbb,
                    'first_name' => (string) $firstName,
                    'middle_name' => (string) $middleName,
                    'last_name' => (string) $lastName,
                    'sex' => (string) $sex,
                    'has_school_bus_service' => (int) $hasSchoolBusService,
                    'has_chat' => (int) $hasChat,
                    'has_contacts' => (int) $hasContacts,
                    'has_news' => (int) $hasNews,
                    'is_student' => (int) $isStudent,
                    'is_teacher' => (int) $isTeacher,
                    'is_guardian' => (int) $isGuardian,
                    'is_staff' => (int) $isStaff,
                    'is_principal' => (int) $isPrincipal,
                    'is_ex_student' => (int) $isExStudent,
                    'is_school_admin' => (int) $isSchoolAdmin,
                    'is_main' => (int) $isMain,
                    'is_trustee' => (int) $isTrustee,
                    'user_profile_pic_set' => (int) $userProfilePicSet,
                    'user_home_rectangle_image_set' => (int) $userHomeRectangleImageSet,
                    'user_home_rectangle_image' => (string) $userHomeRectangleImage,
                    'user_home_square_image' => (string) $userHomeSquareImage,
                    'user_status' => (string) $userStatus,
                    'accounts' => $accounts
                ));
            }

            if (count($responseListOfPrimeUserSchools) > 0) {
                return $responseListOfPrimeUserSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmailIdFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT email FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $email = null;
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

    public function getNotificationTokenFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT token FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $token = null;
                $stmt->bind_result($token);
                $stmt->fetch();
                $stmt->close();
                return $token;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getProfileIdFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT profile_id FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $profileId = null;
                $stmt->bind_result($profileId);
                $stmt->fetch();
                $stmt->close();
                return $profileId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPic($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_google_profile_pic FROM users WHERE user_id= ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $userGoogleProfilePic = null;
                $stmt->bind_result($userGoogleProfilePic);
                $stmt->fetch();
                $stmt->close();
                return $userGoogleProfilePic;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserFirstName($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_name FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userFirstName = null;
                $stmt->bind_result($userFirstName);
                $stmt->fetch();
                $stmt->close();
                return $userFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserMiddleName($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT middle_name FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userMiddleName = null;
                $stmt->bind_result($userMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $userMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserLastName($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_name FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userLastName = null;
                $stmt->bind_result($userLastName);
                $stmt->fetch();
                $stmt->close();
                return $userLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserStatus($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_status FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userStatus = null;
                $stmt->bind_result($userStatus);
                $stmt->fetch();
                $stmt->close();
                if ($userStatus == NULL) {
                    return "";
                } else {
                    return $userStatus;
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

    public function getCompleteUserNameFromUserPrimeId($userPrimeId)
    {
        try {
            $firstName = $this->getPrimeUserFirstName($userPrimeId);
            $middleName = $this->getPrimeUserMiddleName($userPrimeId);
            $lastName = $this->getPrimeUserLastName($userPrimeId);
            $name = $firstName . " " . $middleName . " " . $lastName;
            return $name;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserSex($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT sex FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $sex = null;
                $stmt->bind_result($sex);
                $stmt->fetch();
                $stmt->close();
                return $sex;
            } else {
                $stmt->close();
                return "";
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return "";
        }
    }

    public function getPrimeUserDefaultAccount($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT default_account_type FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $defaultAccountType = null;
                $stmt->bind_result($defaultAccountType);
                $stmt->fetch();
                $stmt->close();
                return $defaultAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserPrimaryAccount($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT primary_account_type FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $primaryAccountType = null;
                $stmt->bind_result($primaryAccountType);
                $stmt->fetch();
                $stmt->close();
                return $primaryAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserSquarePic($primeId)
    {
        require_once(dirname(__FILE__) . "/../tools/user.php");
        $user = new user();

        try {
            $stmt = $this->con->prepare("SELECT user_profile_pic_set FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userProfilePicSet = null;
                $stmt->bind_result($userProfilePicSet);
                $stmt->fetch();
                if ($userProfilePicSet > 0) {
                    $stmt->close();
                    $stmt = $this->con->prepare("SELECT user_home_square_image FROM prime_users WHERE user_prime_id = ?;");
                    $stmt->bind_param("i", $primeId);
                    if ($stmt->execute()) {
                        $userProfileSquareImage = null;
                        $stmt->bind_result($userProfileSquareImage);
                        $stmt->fetch();
                        $stmt->close();
                        return $userProfileSquareImage;
                    } else {
                        return false;
                    }
                } else {
                    $userId = $user->getUserIdFromPrimeId($primeId);
                    $userProfileSquareImage = $user->getUserPic($userId);
                    return $userProfileSquareImage;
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

    public function getPrimeUserRectanglePic($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_home_rectangle_image_set FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $userRectangleImageSet = null;
                $stmt->bind_result($userRectangleImageSet);
                $stmt->fetch();
                if ($userRectangleImageSet == 1) {
                    $stmt->close();
                    $stmt = $this->con->prepare("SELECT user_home_rectangle_image FROM prime_users WHERE user_prime_id = ?;");
                    $stmt->bind_param("i", $primeId);
                    if ($stmt->execute()) {
                        $userRectangleImage = null;
                        $stmt->bind_result($userRectangleImage);
                        $stmt->fetch();
                        $stmt->close();
                        return $userRectangleImage;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else {
                    $userRectangleImage = "";
                    return $userRectangleImage;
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


    public function getGuestProfile()
    {
        $accounts = array();

        $studentAccount = array();
        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_male_student_0.jpg";
        $studentAccount["account_valid"] = false;
        $accounts["student"] = $studentAccount;

        $teacherAccount = array();
        $teacherAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_teacher_0.jpg";
        $teacherAccount["account_valid"] = false;
        $accounts["teacher"] = $teacherAccount;


        $guardianAccount = array();
        $guardianAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guardian_0.jpg";
        $guardianAccount["account_valid"] = false;
        $accounts["guardian"] = $guardianAccount;


        $staffAccount = array();
        $staffAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_staff_0.jpg";
        $staffAccount["account_valid"] = false;
        $accounts["staff"] = $staffAccount;


        $principalAccount = array();
        $principalAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_principal_0.jpg";
        $principalAccount["account_valid"] = false;
        $accounts["principal"] = $principalAccount;


        $exStudentAccount = array();
        $exStudentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_ex_student_0.jpg";
        $exStudentAccount["account_valid"] = false;
        $accounts["ex_student"] = $exStudentAccount;


        $schoolAdminAccount = array();
        $schoolAdminAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_school_admin_0.jpg";
        $schoolAdminAccount["account_valid"] = false;
        $accounts["school_admin"] = $schoolAdminAccount;

        $mainAccount = array();
        $mainAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_main_0.jpg";
        $mainAccount["account_valid"] = false;
        $accounts["main"] = $mainAccount;

        $trusteeAccount = array();
        $trusteeAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_trustee_0.jpg";
        $trusteeAccount["account_valid"] = false;
        $accounts["trustee"] = $trusteeAccount;

        // guest
        $guestAccount = array();
        $guestAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guest_1.jpg";
        $guestAccount["account_valid"] = true;
        $guestAccount["user_sub_account_type"] = "Guest";  // Remember to change this
        $guestAccount['move_to'] = 'stage5';
        $accounts["guest"] = $guestAccount;


        return $accounts;
    }

    public function getDateCreatedFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM api_log WHERE api_log_id = ?;");
            $stmt->bind_param("i", $apiLogId);
            if ($stmt->execute()) {
                $dateCreated = null;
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

    public function getDateModifiedFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM api_log WHERE api_log_id = ?;");
            $stmt->bind_param("i", $apiLogId);
            if ($stmt->execute()) {
                $dateModified = null;
                $stmt->bind_result($dateModified);
                $stmt->fetch();
                $stmt->close();
                return $dateModified;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime)
    {
        try {
            $dateModified = getServerTimeComplete();
            $this->setDateModifiedFromApiLogId($publicApiTokenValid, $dateModified);
            /*
            $dateModified = new DateTime($dateModified);
            $apiProcessingTime = $dateModified->diff($dateCreated);
            $apiProcessingTime = $apiProcessingTime->format('%s');
            */

            $this->setApiProcessingTimeFromApiLogId($publicApiTokenValid, $apiProcessingTime);
            $this->setApiResponseSizeFromApiLogId($publicApiTokenValid, $apiResponseSize);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function isApiTokenValidNew($userSubAccountType, $userId,
                                       $publicApiToken, $apiParent, $apiName)
    {
        $user = new user();
        $privateApiToken = $user->getPrivateApiToken($userId);
        $email = $user->getEmailIdFromUserId($userId);
        $profileId = $user->getProfileIdFromUserId($userId);
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        $key = $email . $profileId;

        $verifyHash = hash_hmac("sha256", $key, $privateApiToken);

        if ($verifyHash == $publicApiToken) {
            $lastId = $user->apiLogNew($userAccountType, $userId, $apiParent, $apiName, true);
            return $lastId;
        } else {
            $user->apiLogNew($userAccountType, $userId, $apiParent, $apiName, false);
            return 'false';
        }
    }

    public function generateApiToken($userId)
    {
        $user = new user();
        $email = $user->getEmailIdFromUserId($userId);
        $profileId = $user->getProfileIdFromUserId($userId);
        $key = $email . $profileId;

        $salt = bin2hex(random_bytes(32));
        $hash = hash_hmac("sha256", $key, $salt);
        if ($user->updateApiTokens($userId, $hash, $salt)) {
            return true;
        } else {
            return false;
        }
    }

    public function getUserSubAccountTypeFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $userSubAccountType = null;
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

    public function getMainHasImageFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_has_image FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainHasImage = null;
                $stmt->bind_result($mainHasImage);
                $stmt->fetch();
                $stmt->close();
                return $mainHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainImageLinkFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_image_link FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainImageLink = null;
                $stmt->bind_result($mainImageLink);
                $stmt->fetch();
                $stmt->close();
                return $mainImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainFirstNameFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_first_name FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainFirstName = null;
                $stmt->bind_result($mainFirstName);
                $stmt->fetch();
                $stmt->close();
                return $mainFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainMiddleNameFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_middle_name FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainMiddleName = null;
                $stmt->bind_result($mainMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $mainMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainLastNameFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_last_name FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainLastName = null;
                $stmt->bind_result($mainLastName);
                $stmt->fetch();
                $stmt->close();
                return $mainLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainNameFromMainId($userAccountId)
    {
        try {
            $mainFirstName = $this->getMainFirstNameFromMainId($userAccountId);
            $mainLastName = $this->getMainLastNameFromMainId($userAccountId);
            $mainMiddleName = substr($this->getMainFirstNameFromMainId($userAccountId), 0, 1);

            return $mainFirstName . " " . $mainMiddleName . " " . $mainLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainFullNameFromMainId($userAccountId)
    {
        try {
            $mainFirstName = $this->getMainFirstNameFromMainId($userAccountId);
            $mainLastName = $this->getMainLastNameFromMainId($userAccountId);
            $mainMiddleName = $this->getMainFirstNameFromMainId($userAccountId);

            return $mainFirstName . " " . $mainMiddleName . " " . $mainLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainAbbFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_abb FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainAbb = null;
                $stmt->bind_result($mainAbb);
                $stmt->fetch();
                $stmt->close();
                return $mainAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainEmailAddressFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_email_address FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainEmailAddress = null;
                $stmt->bind_result($mainEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $mainEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainPhoneNumberFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_phone_number FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainPhoneNumber = null;
                $stmt->bind_result($mainPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $mainPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainLocalAddressFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_local_address FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $mainLocalAddress = null;
                $stmt->bind_result($mainLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $mainLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserHasImageFromPrimeUserId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_profile_pic_set FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $userProfilePicSet = null;
                $stmt->bind_result($userProfilePicSet);
                $stmt->fetch();
                $stmt->close();
                return $userProfilePicSet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeUserAbbFromPrimeUserId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_abb FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $userAbb = null;
                $stmt->bind_result($userAbb);
                $stmt->fetch();
                $stmt->close();
                return $userAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $schoolId = null;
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

    public function getUserAccountTypeFromUserSubAccountType($userSubAccountType)
    {
        switch (strtolower($userSubAccountType)) {
            case "malestudentjr":
                return "student";

            case "femalestudentjr":
                return "student";

            case "malestudent":
                return "student";

            case "femalestudent":
                return "student";

            case "malestudentsr":
                return "student";

            case "femalestudentsr":
                return "student";

            case "student":
                return "student";

            case "teacher":
                return "teacher";

            case "teachertypea":
                return "teacher";

            case "teachertypeb":
                return "teacher";

            case "staff":
                return "staff";

            case "guardian":
                return "guardian";

            case "guardiantypea":
                return "guardian";

            case "guardiantypeb":
                return "guardian";

            case "guardiantypec":
                return "guardian";

            case "guardiantyped":
                return "guardian";

            case "stafftypea":
                return "staff";

            case "stafftypeb":
                return "staff";

            case "stafftypec":
                return "staff";

            case "stafftyped":
                return "staff";

            case "principal":
                return "principal";

            case "exstudentmale":
                return "exstudent";

            case "exstudentfemale":
                return "exstudent";

            case "exstudent":
                return "exstudent";

            case "guest":
                return "guest";

            case "schooladmin":
                return "schooladmin";

            case "trustee":
                return "trustee";

            case "main":
                return "main";

            default:
                return "guest";
        }
    }

    public function getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserName = $student->getStudentNameFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserName = $teacher->getTeacherNameFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserName = $staff->getStaffNameFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserName = $principal->getPrincipalNameFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserName = $schoolAdmin->getSchoolAdminNameFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserName = $user->getCompleteUserNameFromUserPrimeId($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserName = $user->getCompleteUserNameFromUserPrimeId($userPrimeId);
            }
                break;

            case "main": {
                $officialUserName = $user->getMainNameFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserName = $trustee->getTrusteeNameFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserName = $user->getCompleteUserNameFromUserPrimeId($userPrimeId);
            }
                break;
        }

        return $officialUserName;
    }

    public function getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserHasPic = $student->getStudentHasImageFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserHasPic = $teacher->getTeacherHasImageFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserHasPic = $staff->getStaffHasImageFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserHasPic = $principal->getPrincipalHasImageFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserHasPic = $schoolAdmin->getSchoolAdminHasImageFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserHasPic = $user->getPrimeUserHasImageFromPrimeUserId($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserHasPic = $user->getPrimeUserHasImageFromPrimeUserId($userPrimeId);
            }
                break;

            case "main": {
                $officialUserHasPic = $user->getMainHasImageFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserHasPic = $trustee->getTrusteeHasImageFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserHasPic = $user->getPrimeUserHasImageFromPrimeUserId($userPrimeId);
            }
                break;
        }

        return $officialUserHasPic;
    }

    public function getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserPic = $student->getStudentImageLinkFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserPic = $teacher->getTeacherImageLinkFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserPic = $staff->getStaffImageLinkFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserPic = $principal->getPrincipalImageLinkFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserPic = $schoolAdmin->getSchoolAdminImageLinkFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserPic = $user->getPrimeUserSquarePic($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserPic = $user->getPrimeUserSquarePic($userPrimeId);
            }
                break;

            case "main": {
                $officialUserPic = $user->getMainImageLinkFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserPic = $trustee->getTrusteeImageLinkFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserPic = $user->getPrimeUserSquarePic($userPrimeId);
            }
                break;
        }

        return $officialUserPic;
    }

    public function getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserAbb = $student->getStudentAbbFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserAbb = $teacher->getTeacherAbbFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserAbb = $staff->getStaffAbbFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserAbb = $principal->getPrincipalAbbFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserAbb = $schoolAdmin->getSchoolAdminAbbFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserAbb = $user->getPrimeUserAbbFromPrimeUserId($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserAbb = $user->getPrimeUserAbbFromPrimeUserId($userPrimeId);
            }
                break;

            case "main": {
                $officialUserAbb = $user->getMainAbbFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserAbb = $trustee->getTrusteeAbbFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserAbb = $user->getPrimeUserAbbFromPrimeUserId($userPrimeId);
            }
                break;
        }

        return $officialUserAbb;
    }

    public function getOfficialUserFirstName($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserFirstName = $student->getStudentFirstNameFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserFirstName = $teacher->getTeacherFirstNameFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserFirstName = $staff->getStaffFirstNameFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserFirstName = $principal->getPrincipalFirstNameFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserFirstName = $schoolAdmin->getSchoolAdminFirstNameFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserFirstName = $user->getPrimeUserFirstName($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserFirstName = $user->getPrimeUserFirstName($userPrimeId);
            }
                break;

            case "main": {
                $officialUserFirstName = $user->getMainFirstNameFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserFirstName = $trustee->getTrusteeFirstNameFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserFirstName = $user->getPrimeUserFirstName($userPrimeId);
            }
                break;
        }

        return $officialUserFirstName;
    }

    public function getOfficialUserMiddleName($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserMiddleName = $student->getStudentMiddleNameFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserMiddleName = $teacher->getTeacherMiddleNameFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserMiddleName = $staff->getStaffMiddleNameFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserMiddleName = $principal->getPrincipalMiddleNameFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserMiddleName = $schoolAdmin->getSchoolAdminMiddleNameFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserMiddleName = $user->getPrimeUserMiddleName($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserMiddleName = $user->getPrimeUserMiddleName($userPrimeId);
            }
                break;

            case "main": {
                $officialUserMiddleName = $user->getMainMiddleNameFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserMiddleName = $trustee->getTrusteeMiddleNameFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserMiddleName = $user->getPrimeUserMiddleName($userPrimeId);
            }
                break;
        }

        return $officialUserMiddleName;
    }

    public function getOfficialUserLastName($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $officialUserLastName = $student->getStudentLastNameFromStudentId($userAccountId);
            }
                break;

            case "teacher": {
                $officialUserLastName = $teacher->getTeacherLastNameFromTeacherId($userAccountId);
            }
                break;

            case "staff": {
                $officialUserLastName = $staff->getStaffLastNameFromStaffId($userAccountId);
            }
                break;

            case "principal": {
                $officialUserLastName = $principal->getPrincipalLastNameFromPrincipalId($userAccountId);
            }
                break;

            case "schooladmin": {
                $officialUserLastName = $schoolAdmin->getSchoolAdminLastNameFromSchoolAdminId($userAccountId);
            }
                break;

            case "exstudent": {
                $officialUserLastName = $user->getPrimeUserLastName($userPrimeId);
            }
                break;

            case "guardian": {
                $officialUserLastName = $user->getPrimeUserLastName($userPrimeId);
            }
                break;

            case "main": {
                $officialUserLastName = $user->getMainLastNameFromMainId($userAccountId);
            }
                break;

            case "trustee": {
                $officialUserLastName = $trustee->getTrusteeLastNameFromTrusteeId($userAccountId);
            }
                break;

            default: {
                $officialUserLastName = $user->getPrimeUserLastName($userPrimeId);
            }
                break;
        }

        return $officialUserLastName;
    }

    function formatSizeUnits($bytes)
    {
        if ($bytes >= 1073741824) {
            $bytes = number_format($bytes / 1073741824, 2) . ' GB';
        } elseif ($bytes >= 1048576) {
            $bytes = number_format($bytes / 1048576, 2) . ' MB';
        } elseif ($bytes >= 1024) {
            $bytes = number_format($bytes / 1024, 2) . ' KB';
        } elseif ($bytes > 1) {
            $bytes = $bytes . ' bytes';
        } elseif ($bytes == 1) {
            $bytes = $bytes . ' byte';
        } else {
            $bytes = '0 bytes';
        }

        return $bytes;
    }

    public function getLastMessage($message, $messageType)
    {
        switch (strtolower($messageType)) {
            case "text": {
                return $message;
            }
            case "gif": {
                return "shared a gif";
            }
            case "image": {
                return "shared an image";
            }
            default: {
                return $message;
            }
        }
    }

    public function sendFirstLoginInWelcomeEmail($to)
    {
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
    <html>
    <head>
        <title>Welcome to Aayaa</title>
    </head>
    <body>
        <h1>Thanks you for joining with us!</h1>
        <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
            <tr>
                <td>Aayaa</td>
            </tr>
            <tr style="background-color: #e0e0e0;">
                <th>Email:</th><td>support@shamik.app</td>
            </tr>
            <tr>
                <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
            </tr>
        </table>
    </body>
    </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($to, $subject, $htmlContent, $headers)):
            $successMsg = 'Email has sent successfully.';
        else:
            $errorMsg = 'Email sending fail.';
        endif;
    }

    public function sendFirstLoginInGuestWelcomeEmail($to)
    {
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($to, $subject, $htmlContent, $headers)):
            $successMsg = 'Email has sent successfully.';
        else:
            $errorMsg = 'Email sending fail.';
        endif;
    }

    public function sendFirstLoginInStudentWelcomeEmail($studentEmailAddress, $studentFirstName, $studentLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa student account has been created for ' . $schoolTitle . '. 
            Please use ' . $studentEmailAddress . ' while logging in, To use your student account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $studentFirstName . ' ' . $studentLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($studentEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function sendFirstLoginInGuardianWelcomeEmail($guardianEmailAddress, $guardianFirstName, $guardianLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa guardian account has been created for ' . $schoolTitle . '. 
            Please use ' . $guardianEmailAddress . ' while logging in, To use your guardian account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $guardianFirstName . ' ' . $guardianLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($guardianEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function sendFirstLoginInTeacherWelcomeEmail($teacherEmailAddress, $teacherFirstName, $teacherLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa teacher account has been created for ' . $schoolTitle . '. 
            Please use ' . $teacherEmailAddress . ' while logging in, To use your teacher account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $teacherFirstName . ' ' . $teacherLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($teacherEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function sendFirstLoginInExStudentWelcomeEmail($exStudentEmailAddress, $exStudentFirstName, $exStudentLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa exStudent account has been created for ' . $schoolTitle . '. 
            Please use ' . $exStudentEmailAddress . ' while logging in, To use your ex-student account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $exStudentFirstName . ' ' . $exStudentLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($exStudentEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function sendFirstLoginInPrincipalWelcomeEmail($principalEmailAddress, $principalFirstName, $principalLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa principal account has been created for ' . $schoolTitle . '. 
            Please use ' . $principalEmailAddress . ' while logging in, To use your principal account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $principalFirstName . ' ' . $principalLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($principalEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    private function sendFirstLoginInTrusteeWelcomeEmail($trusteeEmailAddress, $trusteeFirstName, $trusteeLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa trustee account has been created for ' . $schoolTitle . '. 
            Please use ' . $trusteeEmailAddress . ' while logging in, To use your trustee account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $trusteeFirstName . ' ' . $trusteeLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($trusteeEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function sendFirstLoginInStaffWelcomeEmail($staffEmailAddress, $staffFirstName, $staffLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa staff account has been created for ' . $schoolTitle . '. 
            Please use ' . $staffEmailAddress . ' while logging in, To use your staff account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $staffFirstName . ' ' . $staffLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($staffEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function sendFirstLoginInSchoolAdminWelcomeEmail($schoolAdminEmailAddress, $schoolAdminFirstName, $schoolAdminLastName, $schoolId)
    {
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $subject = "Welcome to Aayaa !";

        $htmlContent = '
        <html>
        <head>
            <title>Welcome to Aayaa</title>
        </head>
        <body>
            <h1>Thanks you for joining with us!</h1>
            <h2>Your Aayaa schoolAdmin account has been created for ' . $schoolTitle . '. 
            Please use ' . $schoolAdminEmailAddress . ' while logging in, To use your school admin account</h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name: ' . $schoolAdminFirstName . ' ' . $schoolAdminLastName . '</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>If you have any questions or face any difficulty with logging in please contact us at this 
                    Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($schoolAdminEmailAddress, $subject, $htmlContent, $headers)) {
            //$successMsg = 'Email has sent successfully.';
            return true;
        } else {
            //$errorMsg = 'Email sending fail.';
            return false;
        }
    }

    public function ordinal($number)
    {
        $ends = array('th', 'st', 'nd', 'rd', 'th', 'th', 'th', 'th', 'th', 'th');
        if ((($number % 100) >= 11) && (($number % 100) <= 13))
            return $number . 'th';
        else
            return $number . $ends[$number % 10];
    }

    public function getOtpVerifiedFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT otp_verified FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $otpVerified = null;
                $stmt->bind_result($otpVerified);
                $stmt->fetch();
                $stmt->close();
                if ($otpVerified > 0) {
                    return true;
                } else {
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

    public function setOtpVerifiedFromUserId($otpCode, $otpVerified, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET otp_code = ?, otp_verified = ?, date_modified = ?
            WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sisi", $otpCode, $otpVerified, $dateModified, $userId);

            //Executing the statement
            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyMainUsersOfOtpVerifiedUser($userId);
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

    public function setNameFromUserId($name, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET name = ?, date_modified = ? WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $name, $dateModified, $userId);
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

    public function setOtpCodeFromUserId($otpCode, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET otp_code = ?, date_modified = ? WHERE users.user_id = ?;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("ssi", $otpCode, $dateModified, $userId);
            //Executing the statement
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

    public function allApiLogList()
    {
        try {
            $user = new user();
            $responseListOfApiLogs = array();

            /*TODO Port to PDO*/

            $sql = 'CALL AllApiLogList()';
            $stmt = $this->pdo_con->prepare($sql);
            if ($stmt->execute()) {
                $result = $stmt->fetchAll();

                foreach( $result as $row ) {
                    $apiLogId = $row['api_log_id'];
                    $apiLogName = $row['api_name'];
                    $apiLogVerificationSuccessful = $row['verification_successful'];
                    $apiLogProcessingTime = $row['api_processing_time'];
                    $apiLogResponseSize = $row['api_response_size'];
                    $apiLogUserId = $row['user_id'];
                    $apiLogUserIsPrime = $row['is_prime'];
                    $apiLogDateCreated = $row['date_created'];
                    $isSlaveCall = $row['is_slave_call'];
                    $apiLogUserAccountType = $row['user_account_type'];

                    $apiLogDateCreatedTag = getTimeAgo($apiLogDateCreated);

                    if ($apiLogUserIsPrime > 0) {
                        $apiLogUserPrimeId = $this->getUserPrimeIdFromApiLogId($apiLogId);
                        $apiLogUserAccountId = $this->getUserAccountIdFromApiLogId($apiLogId);
                        $apiLogUserSubAccountType = $this->getUserSubAccountTypeFromApiLogId($apiLogId);
                        $apiLogUserName = $this->getOfficialUserName($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        $apiLogUserAbb = $this->getOfficialUserAbb($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        $apiLogUserHasImage = $this->getOfficialUserHasPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        $apiLogUserImageLink = $this->getOfficialUserPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                    } else {
                        $apiLogUserSubAccountType = "guest";
                        $apiLogUserName = $this->getUserNameFromUserId($apiLogUserId);
                        $apiLogUserAbb = "";
                        $apiLogUserHasImage = 1;
                        $apiLogUserImageLink = $this->getGoogleProfilePicFromUserId($apiLogUserId);
                    }

                    if ($apiLogUserSubAccountType == null) {
                        $apiLogUserSubAccountType = "guest";
                    }

                    if ($apiLogUserAbb == null) {
                        $apiLogUserAbb = "NA";
                    }

                    if ($apiLogUserHasImage == null) {
                        $apiLogUserHasImage = 0;
                    }

                    if ($apiLogUserImageLink == null) {
                        $apiLogUserImageLink = "";
                    }

                    if ($apiLogResponseSize == null or $apiLogProcessingTime == null) {

                    } else {
                        $tempDate = new DateTime($apiLogDateCreated);
                        $tempDate->modify('-1 day');
                        $tempDate = $tempDate->format('Y-m-d');

                        if ($user->checkIfUserAccountTypeAndApiNameExistsInApiPerformanceLog($apiLogUserAccountType, $apiLogName, $tempDate)) {
                            $averageResponseSize = $user->getAverageResponseSizeFromUserAccountTypeAndApiName($apiLogUserAccountType, $apiLogName);
                            $averageProcessingTime = $user->getAverageProcessingTimeFromUserAccountTypeAndApiName($apiLogUserAccountType, $apiLogName);
                        } else {
                            if ($user->createUpdateApiPerformance($apiLogUserAccountType, $apiLogName, $tempDate)) {
                                $averageResponseSize = $user->getAverageResponseSizeFromUserAccountTypeAndApiName($apiLogUserAccountType, $apiLogName);
                                $averageProcessingTime = $user->getAverageProcessingTimeFromUserAccountTypeAndApiName($apiLogUserAccountType, $apiLogName);
                            } else {
                                $averageResponseSize = 0;
                                $averageProcessingTime = 0;
                            }
                        }

                        array_push($responseListOfApiLogs, array(
                            '1' => $apiLogId,
                            '2' => $apiLogName,
                            '3' => $apiLogVerificationSuccessful,
                            '4' => $apiLogProcessingTime,
                            '5' => $apiLogResponseSize,
                            '6' => $apiLogUserIsPrime,
                            '7' => $apiLogUserSubAccountType,
                            '8' => $apiLogUserName,
                            '9' => $apiLogUserAbb,
                            'a' => $apiLogUserHasImage,
                            'b' => $apiLogUserImageLink,
                            'c' => $apiLogDateCreatedTag,

                            'f' => $isSlaveCall,
                            'g' => $averageResponseSize,
                            'h' => $averageProcessingTime
                        ));
                    }
                }

                $stmt->closeCursor();
            } else {
                $stmt->closeCursor();
                return false;
            }

            if (count($responseListOfApiLogs) > 0) {
                return $responseListOfApiLogs;
            } else {
                return false;
            }
        } catch (PDOException $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVariablesFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT variables FROM prime_api_log WHERE api_log_id = ?;");
            $stmt->bind_param("i", $apiLogId);
            if ($stmt->execute()) {
                $variables = null;
                $stmt->bind_result($variables);
                $stmt->fetch();
                $stmt->close();
                return $variables;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_api_log WHERE api_log_id = ?;");
            $stmt->bind_param("i", $apiLogId);
            if ($stmt->execute()) {
                $userPrimeId = null;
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

    private function getUserAccountIdFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM prime_api_log WHERE api_log_id = ?;");
            $stmt->bind_param("i", $apiLogId);
            if ($stmt->execute()) {
                $userAccountId = null;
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

    private function getUserSubAccountTypeFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_type FROM prime_api_log WHERE api_log_id = ?;");
            $stmt->bind_param("i", $apiLogId);
            if ($stmt->execute()) {
                $userAccountType = null;
                $stmt->bind_result($userAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsPrimeFromApiLogId($apiLogId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE api_log SET is_prime = ?, date_modified = ? WHERE api_log.api_log_id = ?;");

            $dateModified = getServerTimeComplete();
            $isPrime = 1;

            $stmt->bind_param("isi", $isPrime, $dateModified, $apiLogId);
            //Executing the statement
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

    public function setApiResponseSizeFromApiLogId($apiLogId, $apiResponseSize)
    {
        try {
            $stmt = $this->con->prepare("UPDATE api_log SET api_response_size = ? WHERE api_log.api_log_id = ?;");

            $stmt->bind_param("ii", $apiResponseSize, $apiLogId);
            //Executing the statement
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

    public function setApiProcessingTimeFromApiLogId($apiLogId, $apiProcessingTime)
    {
        try {
            $stmt = $this->con->prepare("UPDATE api_log SET api_processing_time = ? 
            WHERE api_log.api_log_id = ?;");
            $stmt->bind_param("di", $apiProcessingTime, $apiLogId);
            //Executing the statement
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

    private function setDateModifiedFromApiLogId($apiLogId, $dateModified)
    {
        try {
            $stmt = $this->con->prepare("UPDATE api_log SET date_modified = ? WHERE api_log.api_log_id = ?;");

            $stmt->bind_param("si", $dateModified, $apiLogId);
            //Executing the statement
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

    public function listOfUsers()
    {
        try {
            $users = new user();
            $school = new school();

            $responseListOfUsers = array();

            $queryListOfUsers = "SELECT user_id, email, name, phone, user_online, user_google_profile_pic,
            user_blocked, user_last_seen, app_version, otp_verified, date_created
            FROM users ORDER BY date_created DESC;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userId = $row['user_id'];
                $email = $row['email'];
                $name = $row['name'];
                $phone = $row['phone'];
                $userOnline = $row['user_online'];
                $userGoogleProfilePic = $row['user_google_profile_pic'];
                $userIsBlocked = $row['user_blocked'];
                $userLastSeen = $row['user_last_seen'];
                $appVersion = $row['app_version'];
                $otpVerified = $row['otp_verified'];

                $dateCreated = $row['date_created'];

                $dateCreatedTag = getTimeAgo($dateCreated);
                $userLastSeen = getTimeAgo($userLastSeen);

                $isPrime = $users->isUserPrime($userId);
                if ($isPrime > 0) {
                    if ($users->userMultiple($userId)) {
                        $schoolName = "Multiple";
                        $primaryUserAccountType = "Guest";
                    } else {
                        $userPrimeId = $users->getPrimeUser($userId);
                        $schoolId = $users->getSchoolIdFromUserPrimeId($userPrimeId);
                        $schoolName = $school->getPrimeSchoolTitle($schoolId);
                        $primaryUserAccountType = $users->getPrimeUserPrimaryAccount($userPrimeId);
                    }
                } else {
                    $schoolName = "";
                    $primaryUserAccountType = "Guest";
                }

                array_push($responseListOfUsers, array(
                    '1' => $userId,
                    '2' => $name,
                    '3' => $phone,
                    '4' => $email,
                    '5' => "NA",
                    '6' => $dateCreatedTag,
                    '7' => 1,
                    '8' => $userGoogleProfilePic,
                    '9' => $userOnline,
                    'a' => $isPrime,
                    'b' => $userIsBlocked,
                    'c' => $userLastSeen,
                    'd' => $otpVerified,
                    'e' => $appVersion,
                    'f' => $primaryUserAccountType,
                    'g' => $schoolName
                ));

            }

            if (count($responseListOfUsers) > 0) {
                return $responseListOfUsers;
            } else {
                return false;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllPrimeUsers()
    {
        try {
            $queryListOfPrimeUsers = "SELECT user_prime_id,  first_name, middle_name, last_name, primary_account_type,
            school_id, user_profile_pic_set, user_home_square_image, user_id, date_created, user_abb
            FROM prime_users ORDER BY date_created DESC;";
            $responseListOfPrimeUsers = array();
            $school = new school();
            $resultListOfPrimeUsers = mysqli_query($this->con, $queryListOfPrimeUsers);
            while ($row = mysqli_fetch_array($resultListOfPrimeUsers)) {
                $userId = $row['user_id'];
                $userPrimeId = $row['user_prime_id'];
                $userFirstName = $row['first_name'];
                $userMiddleName = $row['middle_name'];
                $userLastName = $row['last_name'];
                $userAbb = $row['user_abb'];
                $dateCreated = $row['date_created'];
                $primaryUserSubAccountType = $row['primary_account_type'];
                $schoolId = $row['school_id'];
                $userProfilePicSet = $row['user_profile_pic_set'];
                $userHomeSquareImage = $row['user_home_square_image'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);

                $dateCreatedTag = getTimeAgo($dateCreated);
                if ($this->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                array_push($responseListOfPrimeUsers, array(
                    '1' => $userPrimeId,
                    '2' => $userFirstName . " " . $userMiddleName . " " . $userLastName,
                    '3' => $userAbb,
                    '4' => $userProfilePicSet,
                    '5' => $userHomeSquareImage,
                    '6' => $schoolName,
                    '7' => $userIsOnline,
                    '8' => $primaryUserSubAccountType,
                    '9' => $dateCreatedTag
                ));
            }

            if (count($responseListOfPrimeUsers) > 0) {
                return $responseListOfPrimeUsers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolPrimeUsers($schoolId)
    {
        try {
            $queryListOfPrimeUsers = "select * from prime_users where school_id = $schoolId order by date_created desc;";
            $responseListOfPrimeUsers = array();
            $school = new school();
            $resultListOfPrimeUsers = mysqli_query($this->con, $queryListOfPrimeUsers);
            while ($row = mysqli_fetch_array($resultListOfPrimeUsers)) {

                $userId = $row['user_id'];
                $userPrimeId = $row['user_prime_id'];
                $userFirstName = $row['first_name'];
                $userMiddleName = $row['middle_name'];
                $userLastName = $row['last_name'];
                $sex = $row['sex'];
                $userAbb = $row['user_abb'];
                $isStudent = $row['is_student'];
                $isTeacher = $row['is_teacher'];
                $isGuardian = $row['is_guardian'];
                $isStaff = $row['is_staff'];
                $isPrincipal = $row['is_principal'];
                $isExStudent = $row['is_ex_student'];
                $isSchoolAdmin = $row['is_school_admin'];
                $isMain = $row['is_main'];
                $isTrustee = $row['is_trustee'];

                $schoolId = $row['school_id'];
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $userProfilePicSet = $row['user_profile_pic_set'];
                $userHomeRectangleImageSet = $row['	user_home_rectangle_image_set'];
                $userHomeRectangleImage = $row['user_home_rectangle_image'];
                $userHomeSquareImage = $row['user_home_square_image'];
                $userStatus = $row['user_status'];
                $userIsOnline = $this->isUserOnline($userId);
                $userLastSeen = $this->getUserLastSeen($userId);
                $defaultUserSubAccountType = $row['default_account_type'];
                $primaryUserSubAccountType = $row['primary_account_type'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $this->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $this->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $this->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $this->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeUsers, array(
                    'user_prime_id' => $userPrimeId,
                    'user_id' => $userId,
                    'user_first_name' => $userFirstName,
                    'user_middle_name' => $userMiddleName,
                    'user_last_name' => $userLastName,
                    'sex' => $sex,
                    'user_abb' => $userAbb,
                    'is_student' => $isStudent,
                    'is_teacher' => $isTeacher,
                    'is_guardian' => $isGuardian,
                    'is_staff' => $isStaff,
                    'is_principal' => $isPrincipal,
                    'is_ex_student' => $isExStudent,
                    'is_school_admin' => $isSchoolAdmin,
                    'is_main' => $isMain,
                    'is_trustee' => $isTrustee,
                    'school_id' => $schoolId,
                    'school_name' => $schoolName,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,
                    'user_profile_pic_set' => $userProfilePicSet,
                    'user_home_rectangle_image_set' => $userHomeRectangleImageSet,
                    'user_home_rectangle_image' => $userHomeRectangleImage,
                    'user_home_square_image' => $userHomeSquareImage,
                    'user_status' => $userStatus,
                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,
                    'default_user_sub_account_type' => $defaultUserSubAccountType,
                    'primary_user_sub_account_type' => $primaryUserSubAccountType,
                    'created_by_user_prime_id' => $createdByUserPrimeId,
                    'created_by_user_account_id' => $createdByUserAccountId,
                    'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'user_date_created' => $dateCreated
                ));
            }

            if (count($responseListOfPrimeUsers) > 0) {
                return $responseListOfPrimeUsers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfBlockedUsers()
    {
        try {
            $userIsBlocked = 1;
            $queryListOfApiLogs = "select * from users where user_blocked = $userIsBlocked order by date_created desc;";
            $responseListOfUsers = array();
            $resultListOfApiLogs = mysqli_query($this->con, $queryListOfApiLogs);
            while ($row = mysqli_fetch_array($resultListOfApiLogs)) {

                $userId = $row['user_id'];
                $profileId = $row['profile_id'];
                $isPrime = $this->getIsPrimeFromUserId($userId);
                $email = $row['email'];
                $name = $row['name'];
                $phone = $row['phone'];
                $countryCode = $row['country_code'];
                $deviceType = $row['device_type'];
                $userOnline = $row['user_online'];
                $userGoogleProfilePic = $row['user_google_profile_pic'];
                $userIsBlocked = $row['user_is_blocked'];
                $userBlockedMessage = $row['user_blocked_message'];
                $userLastSeen = $row['user_last_seen'];
                $userIs = $row['user_is'];
                $appVersion = $row['app_version'];
                $otpVerified = $row['otp_verified'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $timestamp = strtotime($dateCreated);
                $dateCreatedTag = date('Y-m-d H:i:s', $timestamp);
                $dateCreatedTag = getTimeAgo($dateCreatedTag);


                array_push($responseListOfUsers, array(
                    'user_id' => $userId,
                    'user_name' => $name,
                    'user_phone' => $phone,
                    'user_email' => $email,
                    'user_abb' => "NA",
                    'user_date_created' => $dateCreated,
                    'user_has_image' => 1,
                    'user_image_link' => $userGoogleProfilePic,
                    'user_is_online' => $userOnline,
                    'user_is_prime' => $isPrime,
                    'user_is_blocked' => $userIsBlocked,
                    'user_blocked_message' => $userBlockedMessage,
                    'user_device_type' => $deviceType,
                    'user_otp_verified' => $otpVerified,
                    'user_profile_id' => $profileId,
                    'user_country_code' => $countryCode,
                    'user_last_seen' => $userLastSeen,
                    'user_is' => $userIs,
                    'user_app_version' => $appVersion,
                    'date_created_tag' => $dateCreatedTag,
                    'date_modified' => $dateModified,
                    'date_created' => $dateCreated
                ));

            }

            if (count($responseListOfUsers) > 0) {
                return $responseListOfUsers;
            } else {
                return false;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllPrimeMainUsers()
    {
        try {
            $responseListOfPrimeMainUsers = array();

            $queryListOfPrimeMainUsers = "SELECT main_id, user_prime_id, user_sub_account_type,
            main_first_name, main_middle_name, main_last_name, main_abb, main_has_image,
            main_image_link, main_job_title, date_created 
            FROM prime_main ORDER BY date_created DESC;";
            $resultListOfPrimeMainUsers = mysqli_query($this->con, $queryListOfPrimeMainUsers);
            while ($row = mysqli_fetch_array($resultListOfPrimeMainUsers)) {
                $mainId = $row['main_id'];
                $userPrimeId = $row['user_prime_id'];
                $mainFirstName = $row['main_first_name'];
                $mainMiddleName = $row['main_middle_name'];
                $mainLastName = $row['main_last_name'];
                $mainJobTitle = $row['main_job_title'];
                $mainAbb = $row['main_abb'];
                $mainHasImage = $row['main_has_image'];
                $mainImageLink = $row['main_image_link'];
                $userSubAccountType = $row['user_sub_account_type'];
                $dateCreated = $row['date_created'];

                $userId = $this->getUserIdFromPrimeId($userPrimeId);
                if ($this->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeMainUsers, array(
                    '1' => $mainId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '5' => $mainJobTitle,
                    '6' => $mainFirstName . " " . $mainMiddleName . " " . $mainLastName,
                    '7' => $mainAbb,
                    '8' => $mainHasImage,
                    '9' => $mainImageLink,
                    'c' => $dateCreatedTag
                ));
            }

            if (count($responseListOfPrimeMainUsers) > 0) {
                return $responseListOfPrimeMainUsers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsPrimeFromUserId($userId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE user_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $userId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE user_id = ? AND school_id = ? limit 1;");
            $stmt->bind_param("ii", $userId, $schoolId);
            if ($stmt->execute()) {
                $userPrimeId = null;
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

    public function getPhoneFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT phone FROM users WHERE user_id = ?;");
            $stmt->bind_param("i", $userId);
            if ($stmt->execute()) {
                $phone = null;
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

    public function getIsDeletedFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $isDeleted = null;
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

    public function setIsDeletedFromUserPrimeId($isUserDeleted, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_users SET is_deleted = ?, date_modified = ? WHERE user_prime_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isUserDeleted, $dateModified, $userPrimeId);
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

    public function createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType1, $studentAbb, $studentFirstName, $studentMiddleName,
                                                  $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage, $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink,
                                                  $userStatus, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_users (user_id, primary_account_type,default_account_type,user_abb,first_name,middle_name,last_name,
            sex,school_id,date_of_birth,user_profile_pic_set, user_home_square_image,user_home_rectangle_image_set,user_home_rectangle_image,user_status,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("isssssssisisissiiisss", $userId, $studentUserSubAccountType, $studentUserSubAccountType1, $studentAbb, $studentFirstName,
                $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage, $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function setSexFromUserPrimeId($studentSex, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_users SET sex = ?, date_modified = ? WHERE user_prime_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $studentSex, $dateModified, $userPrimeId);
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

    public function getIsStudentFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsSchoolAdminFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsTeacherFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsGuardianFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsGuardianFromUserPrimeIdAndStudentId($guardianUserPrimeId, $studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians 
            WHERE prime_id = ? AND student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $guardianUserPrimeId, $studentId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsStaffFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsTrusteeFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsMainFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_id FROM prime_main WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsPrincipalFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIsExStudentFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsStudentFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsTeacherFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsGuardianFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsStaffFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsPrincipalFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsExStudentFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE user_prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsSchoolAdminFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsMainFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT main_id FROM prime_main WHERE user_prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getNonDeletedIsTrusteeFromUserPrimeId($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE user_prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return 1;
            } else {
                // user not existed
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getPrimeUserProfile($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT primary_account_type, default_account_type, first_name, 
            middle_name, last_name, sex, school_id, user_profile_pic_set, user_home_rectangle_image_set, 
            user_home_square_image, user_home_rectangle_image, user_status, user_id 
            FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                // $user = $stmt->get_result()->fetch_assoc();
                $primaryAccountType = null; $defaultAccountType = null; $firstName = null; $middleName = null; $lastName = null; $sex = null; $schoolId = null; $userProfilePicSet = null; $userHomeRectangleSet = null; $userHomeSquareImage = null; $userHomeRectangleImage = null; $userStatus = null; $userId = null;
                $stmt->bind_result($primaryAccountType, $defaultAccountType, $firstName, $middleName, $lastName, $sex,
                    $schoolId, $userProfilePicSet, $userHomeRectangleSet, $userHomeSquareImage, $userHomeRectangleImage,
                    $userStatus, $userId);
                $stmt->fetch();

                $user = new user();
                $school = new school();

                $hasSchoolBusService = $school->getHasSchoolBusServiceFromSchoolId($schoolId);
                $hasChat = $school->getHasChatFromSchoolId($schoolId);
                $hasContacts = $school->getHasContactsFromSchoolId($schoolId);
                $hasNews = $school->getHasNewsFromSchoolId($schoolId);

                $nonDeletedIsStudent = $user->getNonDeletedIsStudentFromUserPrimeId($primeId);
                $nonDeletedIsTeacher = $user->getNonDeletedIsTeacherFromUserPrimeId($primeId);
                $nonDeletedIsGuardian = $user->getNonDeletedIsGuardianFromUserPrimeId($primeId);
                $nonDeletedIsStaff = $user->getNonDeletedIsStaffFromUserPrimeId($primeId);
                $nonDeletedIsPrincipal = $user->getNonDeletedIsPrincipalFromUserPrimeId($primeId);
                $nonDeletedIsExStudent = $user->getNonDeletedIsExStudentFromUserPrimeId($primeId);
                $nonDeletedIsSchoolAdmin = $user->getNonDeletedIsSchoolAdminFromUserPrimeId($primeId);
                $nonDeletedIsMain = $user->getNonDeletedIsMainFromUserPrimeId($primeId);
                $nonDeletedIsTrustee = $user->getNonDeletedIsTrusteeFromUserPrimeId($primeId);


                $primeUserProfile = array();
                $accounts = array();
                $primeUserProfile["primary_account_type"] = $primaryAccountType;
                $primeUserProfile["default_account_type"] = $defaultAccountType;
                $primeUserProfile["first_name"] = $firstName;
                $primeUserProfile["middle_name"] = $middleName;
                $primeUserProfile["last_name"] = $lastName;
                $primeUserProfile["sex"] = $sex;
                $primeUserProfile["is_student"] = $nonDeletedIsStudent;
                $primeUserProfile["is_teacher"] = $nonDeletedIsTeacher;
                $primeUserProfile["is_guardian"] = $nonDeletedIsGuardian;
                $primeUserProfile["is_staff"] = $nonDeletedIsStaff;
                $primeUserProfile["is_principal"] = $nonDeletedIsPrincipal;
                $primeUserProfile["is_ex_student"] = $nonDeletedIsExStudent;
                $primeUserProfile["is_school_admin"] = $nonDeletedIsSchoolAdmin;
                $primeUserProfile["is_main"] = $nonDeletedIsMain;
                $primeUserProfile["is_trustee"] = $nonDeletedIsTrustee;
                $primeUserProfile["school_id"] = $schoolId;
                $primeUserProfile['school_title'] = $school->getPrimeSchoolTitle($schoolId);
                $primeUserProfile["has_school_bus_service"] = $hasSchoolBusService;
                $primeUserProfile["has_chat"] = $hasChat;
                $primeUserProfile["has_contacts"] = $hasContacts;
                $primeUserProfile["has_news"] = $hasNews;
                $primeUserProfile["user_profile_pic_set"] = $userProfilePicSet;
                $primeUserProfile["user_home_rectangle_image_set"] = $userHomeRectangleSet;
                $primeUserProfile["user_home_square_image"] = $userHomeSquareImage;
                $primeUserProfile["user_home_rectangle_image"] = $userHomeRectangleImage;
                $primeUserProfile["user_status"] = $userStatus;

                if ($nonDeletedIsStudent == 1) {
                    $student = new student();
                    $studentAccount = $student->getStudentProfile($primeId);
                    if (strcasecmp($sex, 'male') == 0) {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_male_student_1.jpg";
                        $studentAccount["account_valid"] = true;
                        $studentAccount['move_to'] = 'stage5';
                    } else {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_female_student_1.jpg";
                        $studentAccount["account_valid"] = true;
                        $studentAccount['move_to'] = 'stage5';
                    }
                    $accounts["student"] = $studentAccount;
                } else {
                    $studentAccount = array();
                    if (strcasecmp($sex, 'male') == 0) {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_male_student_0.jpg";
                        $studentAccount["account_valid"] = false;
                        $accounts["student"] = $studentAccount;
                    } else {
                        $studentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_female_student_0.jpg";
                        $studentAccount["account_valid"] = false;
                        $accounts["student"] = $studentAccount;
                    }
                }

                if ($nonDeletedIsTeacher == 1) {
                    $teacher = new teacher();
                    $teacherAccount = $teacher->getTeacherProfile($primeId);
                    $teacherAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_teacher_1.jpg";
                    $teacherAccount["account_valid"] = true;
                    $teacherAccount['move_to'] = 'stage5';   //
                    $accounts["teacher"] = $teacherAccount;
                } else {
                    $teacherAccount = array();
                    $teacherAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_teacher_0.jpg";
                    $teacherAccount["account_valid"] = false;
                    $accounts["teacher"] = $teacherAccount;
                }

                if ($nonDeletedIsGuardian == 1) {
                    $guardian = new guardian();
                    $guardianAccount = array();
                    $guardianMultipleCheck = $guardian->guardianMultiple($primeId);
                    if ($guardianMultipleCheck) {
                        $guardianAccount["accounts"] = "many";
                        $guardianAccount['move_to'] = 'stage4';
                    } else {
                        $guardianAccount = $guardian->getGuardianProfile($primeId);
                        $guardianAccount["accounts"] = "one";
                        $guardianAccount['move_to'] = 'stage5';
                    }

                    $guardianAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guardian_1.jpg";
                    $guardianAccount["account_valid"] = true;

                    $accounts["guardian"] = $guardianAccount;
                } else {
                    $guardianAccount = array();
                    $guardianAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guardian_0.jpg";
                    $guardianAccount["account_valid"] = false;
                    $accounts["guardian"] = $guardianAccount;
                }

                if ($nonDeletedIsStaff == 1) {
                    $staff = new staff();
                    $staffAccount = $staff->getStaffProfile($primeId);
                    $staffAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_staff_1.jpg";
                    $staffAccount["account_valid"] = true;
                    $staffAccount['move_to'] = 'stage5';
                    $accounts["staff"] = $staffAccount;
                } else {
                    $staffAccount = array();
                    $staffAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_staff_0.jpg";
                    $staffAccount["account_valid"] = false;
                    $accounts["staff"] = $staffAccount;
                }

                if ($nonDeletedIsPrincipal == 1) {
                    $principal = new principal();
                    $principalAccount = $principal->getPrincipalProfile($primeId);
                    $principalAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_principal_1.jpg";
                    $principalAccount["account_valid"] = true;
                    $principalAccount['move_to'] = 'stage5';
                    $accounts["principal"] = $principalAccount;
                } else {
                    $principalAccount = array();
                    $principalAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_principal_0.jpg";
                    $principalAccount["account_valid"] = false;
                    $accounts["principal"] = $principalAccount;
                }

                if ($nonDeletedIsExStudent == 1) {
                    $exStudent = new exStudent();
                    $exStudentAccount = $exStudent->getExStudentProfile($primeId);
                    $exStudentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_ex_student_1.jpg";
                    $exStudentAccount["account_valid"] = true;
                    $exStudentAccount['move_to'] = 'stage5';
                    $accounts["ex_student"] = $exStudentAccount;
                } else {
                    $exStudentAccount = array();
                    $exStudentAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_ex_student_0.jpg";
                    $exStudentAccount["account_valid"] = false;
                    $accounts["ex_student"] = $exStudentAccount;
                }

                if ($nonDeletedIsSchoolAdmin == 1) {
                    $schoolAdmin = new schoolAdmin();
                    $schoolAdminAccount = $schoolAdmin->getSchoolAdminProfile($primeId);
                    $schoolAdminAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_school_admin_1.jpg";
                    $schoolAdminAccount["account_valid"] = true;
                    $schoolAdminAccount['move_to'] = 'stage5';
                    $accounts["school_admin"] = $schoolAdminAccount;
                } else {
                    $schoolAdminAccount = array();
                    $schoolAdminAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_school_admin_0.jpg";
                    $schoolAdminAccount["account_valid"] = false;
                    $accounts["school_admin"] = $schoolAdminAccount;
                }

                if ($nonDeletedIsTrustee == 1) {
                    $trustee = new trustee();
                    $trusteeAccount = $trustee->getTrusteeProfile($primeId);
                    $trusteeAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_trustee_1.jpg";
                    $trusteeAccount["account_valid"] = true;
                    $trusteeAccount['move_to'] = 'stage5';
                    $accounts["trustee"] = $trusteeAccount;
                } else {
                    $trusteeAccount = array();
                    $trusteeAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_trustee_0.jpg";
                    $trusteeAccount["account_valid"] = false;
                    $accounts["trustee"] = $trusteeAccount;
                }


                if ($nonDeletedIsMain == 1) {
                    $main = new main();
                    $mainAccount = $main->getMainProfile($primeId);
                    $mainAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_main_1.jpg";
                    $mainAccount["account_valid"] = true;
                    $mainAccount['move_to'] = 'stage5';
                    $accounts["main"] = $mainAccount;
                } else {
                    $mainAccount = array();
                    $mainAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_main_0.jpg";
                    $mainAccount["account_valid"] = false;
                    $accounts["main"] = $mainAccount;
                }

                // guest
                $guestAccount = array();
                $guestAccount["account_pic"] = "https://api.aayaa.in/files/images/app_elements/accounts_available/img_account_available_guest_1.jpg";
                $guestAccount["account_valid"] = true;
                $guestAccount["user_sub_account_type"] = "Guest";  // Remember to change this
                $guestAccount['move_to'] = 'stage5';
                $accounts["guest"] = $guestAccount;

                $settings = new settings();
                $settings->initializeGuestSettings($userId);

                $primeUserProfile["accounts"] = $accounts;

                $stmt->close();
                return $primeUserProfile;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPrimeIdFromMainId($handlerMainUserAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_main WHERE main_id = ?;");
            $stmt->bind_param("i", $handlerMainUserAccountId);
            if ($stmt->execute()) {
                $userPrimeId = null;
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

    public function getDateOfBirthFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_of_birth FROM prime_users WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $dateOfBirth = null;
                $stmt->bind_result($dateOfBirth);
                $stmt->fetch();
                $stmt->close();
                return $dateOfBirth;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromUserAccountIdAndUserAccountType($userAccountId, $userAccountType)
    {
        $student = new student();
        $teacher = new teacher();
        $guardian = new guardian();
        $staff = new staff();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();
        $principal = new principal();
        $main = new main();
        $exStudent = new exStudent();

        switch (strtolower($userAccountType)) {
            case "student": {
                $isDeleted = $student->getIsDeletedFromStudentId($userAccountId);
            }
                return $isDeleted;

            case "teacher": {
                $isDeleted = $teacher->getIsDeletedFromTeacherId($userAccountId);
            }
                return $isDeleted;

            case "staff": {
                $isDeleted = $staff->getIsDeletedFromStaffId($userAccountId);
            }
                return $isDeleted;

            case "guardian": {
                $isDeleted = $guardian->getIsDeletedFromGuardianId($userAccountId);
            }
                return $isDeleted;

            case "principal": {
                $isDeleted = $principal->getIsDeletedFromPrincipalId($userAccountId);
            }
                return $isDeleted;

            case "exstudent": {
                $isDeleted = $exStudent->getIsDeletedFromExStudentId($userAccountId);
            }
                return $isDeleted;

            case "guest": {
            }
                return 0;

            case "schooladmin": {
                $isDeleted = $schoolAdmin->getIsDeletedFromSchoolAdminId($userAccountId);
            }
                return $isDeleted;

            case "trustee": {
                $isDeleted = $trustee->getIsDeletedFromTrusteeId($userAccountId);
            }
                return $isDeleted;

            case "main": {
                $isDeleted = $main->getIsDeletedFromMainId($userAccountId);
            }
                return $isDeleted;

            default: {
            }
                return "guest";
        }
    }

    public function checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($studentUserPrimeId)
    {
        $iterator = 0;
        $student = new student();
        $teacher = new teacher();
        $staff = new staff();
        $guardian = new guardian();
        $principal = new principal();
        $exStudent = new exStudent();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();

        $userPrimeId = $studentUserPrimeId;

        /*student*/
        if ($student->checkIfUserPrimeIdExistsNonDeletedInPrimeStudents($userPrimeId)) {
            $iterator++;
        }

        /*teacher*/
        if ($teacher->checkIfUserPrimeIdExistsNonDeletedInPrimeTeachers($userPrimeId)) {
            $iterator++;
        }

        /*staff*/
        if ($staff->checkIfUserPrimeIdExistsNonDeletedInPrimeStaff($userPrimeId)) {
            $iterator++;
        }

        /*guardian*/
        if ($guardian->checkIfUserPrimeIdExistsNonDeletedInPrimeGuardians($userPrimeId)) {
            $iterator++;
        }

        /*principal*/
        if ($principal->checkIfUserPrimeIdExistsNonDeletedInPrimePrincipals($userPrimeId)) {
            $iterator++;
        }

        /*$exStudent*/
        if ($exStudent->checkIfUserPrimeIdExistsNonDeletedInPrimeExStudents($userPrimeId)) {
            $iterator++;
        }

        /*$schoolAdmin*/
        if ($schoolAdmin->checkIfUserPrimeIdExistsNonDeletedInPrimeSchoolAdmin($userPrimeId)) {
            $iterator++;
        }

        /*$trustee*/
        if ($trustee->checkIfUserPrimeIdExistsNonDeletedInPrimeTrustee($userPrimeId)) {
            $iterator++;
        }

        if ($iterator > 0) {
            /*Do nothing*/
        } else {
            $isDeleted = 1;
            $this->setIsDeletedFromUserPrimeId($isDeleted, $userPrimeId);
        }
    }

    public function blockUnBlockUser($blockedUserId, $blockedUserMessage)
    {
        if ($this->isUserBlocked($blockedUserId)) {
            if ($this->unblockUser($blockedUserId)) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->blockUser($blockedUserId, $blockedUserMessage)) {
                return true;
            } else {
                return false;
            }
        }
    }

    private function getNumberOfOtpVerifiedUsers()
    {
        try {
            $otpVerified = 1;
            $stmt = $this->con->prepare("SELECT user_id FROM users WHERE otp_verified = ?;");
            $stmt->bind_param("i", $otpVerified);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfOtpVerifiedUsers = $stmt->num_rows;
                $stmt->close();
                return $numberOfOtpVerifiedUsers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfTotalUsers()
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM users;");
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTotalUsers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTotalUsers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfTotalBlockUsers()
    {
        try {
            $userBlocked = 1;
            $stmt = $this->con->prepare("SELECT user_id FROM users WHERE user_blocked = ?;");
            $stmt->bind_param("i", $userBlocked);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTotalBlockedUsers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTotalBlockedUsers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId)
    {
        $student = new student();
        $teacher = new teacher();
        $guardian = new guardian();
        $staff = new staff();
        $schoolAdmin = new schoolAdmin();
        $trustee = new trustee();
        $principal = new principal();
        $main = new main();
        $exStudent = new exStudent();

        switch (strtolower($userAccountType)) {
            case "student": {
                $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($userAccountId);
            }
                return $userSubAccountType;

            case "teacher": {
                $userSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);
            }
                return $userSubAccountType;

            case "staff": {
                $userSubAccountType = $staff->getUserSubAccountTypeFromStaffId($userAccountId);
            }
                return $userSubAccountType;

            case "guardian": {
                $userSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($userAccountId);
            }
                return $userSubAccountType;

            case "principal": {
                $userSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($userAccountId);
            }
                return $userSubAccountType;

            case "exstudent": {
                $userSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($userAccountId);
            }
                return $userSubAccountType;

            case "guest": {
            }
                return $userAccountType;

            case "schooladmin": {
                $userSubAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($userAccountId);
            }
                return $userSubAccountType;

            case "trustee": {
                $userSubAccountType = $trustee->getUserSubAccountTypeFromTrusteeId($userAccountId);
            }
                return $userSubAccountType;

            case "main": {
                $userSubAccountType = $main->getUserSubAccountTypeFromMainId($userAccountId);
            }
                return $userSubAccountType;

            default: {
            }
                return "guest";
        }
    }

    public function sendFirstLoginInStudentWelcomeSmsAndEmail($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                                                              $studentFirstName, $studentLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $studentFirstName . " " . $studentLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a student - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText ." - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $studentUserUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentEmailAddress = $user->getEmailIdFromUserId($studentUserUserId);
        $this->sendFirstLoginInStudentWelcomeEmail($studentEmailAddress, $studentFirstName, $studentLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $studentUserUserId,
            $userIsPrime, $studentUserPrimeId, $studentId,
            $studentUserSubAccountType);
    }

    public function sendFirstLoginInStudentSmsWelcomeSms($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                                                         $studentFirstName, $studentLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $studentFirstName . " " . $studentLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as a student and you will receive student related notifications from us on behalf of your institute.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $studentUserUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $studentUserUserId,
            $userIsPrime, $studentUserPrimeId, $studentId,
            $studentUserSubAccountType);
    }


    public function sendFirstLoginInExStudentWelcomeSmsAndEmail($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                                                                $exStudentFirstName, $exStudentLastName, $schoolTitle)
    {
        /*Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $exStudentFirstName . " " . $exStudentLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as an alumina - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $exStudentUserUserId = $user->getUserIdFromPrimeId($exStudentUserPrimeId);
        $exStudentEmailAddress = $user->getEmailIdFromUserId($exStudentUserUserId);
        $this->sendFirstLoginInExStudentWelcomeEmail($exStudentEmailAddress, $exStudentFirstName, $exStudentLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $exStudentUserUserId,
            $userIsPrime, $exStudentUserPrimeId, $exStudentId,
            $exStudentUserSubAccountType);
    }


    public function sendFirstLoginInExStudentSmsWelcomeSms($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                                                           $exStudentFirstName, $exStudentLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $exStudentFirstName . " " . $exStudentLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as an alumina and you will receive alumina related notifications from us on behalf of your institute.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $exStudentUserUserId = $user->getUserIdFromPrimeId($exStudentUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $exStudentUserUserId,
            $userIsPrime, $exStudentUserPrimeId, $exStudentId,
            $exStudentUserSubAccountType);
    }

    public function sendFirstLoginInSchoolAdminWelcomeSmsAndEmail($schoolAdminId, $schoolId, $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                                                                  $schoolAdminFirstName, $schoolAdminLastName, $schoolTitle)
    {
        /* Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $schoolAdminFirstName . " " . $schoolAdminLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a school admin - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $schoolAdminUserUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);
        $schoolAdminEmailAddress = $user->getEmailIdFromUserId($schoolAdminUserUserId);
        $this->sendFirstLoginInSchoolAdminWelcomeEmail($schoolAdminEmailAddress, $schoolAdminFirstName, $schoolAdminLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $schoolAdminUserUserId,
            $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
            $schoolAdminUserSubAccountType);
    }

    public function sendFirstLoginInSchoolAdminSmsWelcomeSms($schoolAdminId, $schoolId, $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                                                             $schoolAdminFirstName, $schoolAdminLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $schoolAdminFirstName . " " . $schoolAdminLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as a student and you will receive school admin related notifications from us on behalf of you institute.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $schoolAdminUserUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $schoolAdminUserUserId,
            $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
            $schoolAdminUserSubAccountType);
    }

    public function sendFirstLoginInStaffWelcomeSmsAndEmail($staffId, $schoolId, $staffUserPrimeId, $staffUserSubAccountType,
                                                            $staffFirstName, $staffLastName, $schoolTitle)
    {
        /* Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $staffFirstName . " " . $staffLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a staff - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $staffUserUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);
        $staffEmailAddress = $user->getEmailIdFromUserId($staffUserUserId);
        $this->sendFirstLoginInStaffWelcomeEmail($staffEmailAddress, $staffFirstName, $staffLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $staffUserUserId,
            $userIsPrime, $staffUserPrimeId, $staffId,
            $staffUserSubAccountType);
    }

    public function sendFirstLoginInStaffSmsWelcomeSms($staffId, $schoolId, $staffUserPrimeId, $staffUserSubAccountType,
                                                       $staffFirstName, $staffLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $staffFirstName . " " . $staffLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as staff and you will receive staff related notifications from us on behalf of your institute.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $staffUserUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $staffUserUserId,
            $userIsPrime, $staffUserPrimeId, $staffId,
            $staffUserSubAccountType);
    }

    public function sendFirstLoginInPrincipalWelcomeSmsAndEmail($principalId, $schoolId, $principalUserPrimeId, $principalUserSubAccountType,
                                                                $principalFirstName, $principalLastName, $schoolTitle)
    {
        /* Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $principalFirstName . " " . $principalLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a principal - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $principalUserUserId = $user->getUserIdFromPrimeId($principalUserPrimeId);
        $principalEmailAddress = $user->getEmailIdFromUserId($principalUserUserId);
        $this->sendFirstLoginInPrincipalWelcomeEmail($principalEmailAddress, $principalFirstName, $principalLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $principalUserUserId,
            $userIsPrime, $principalUserPrimeId, $principalId,
            $principalUserSubAccountType);
    }

    public function sendFirstLoginInPrincipalSmsWelcomeSms($principalId, $schoolId, $principalUserPrimeId, $principalUserSubAccountType,
                                                           $principalFirstName, $principalLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $principalFirstName . " " . $principalLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as a principal and you will receive principal related notifications from us on behalf of your school.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $principalUserUserId = $user->getUserIdFromPrimeId($principalUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $principalUserUserId,
            $userIsPrime, $principalUserPrimeId, $principalId,
            $principalUserSubAccountType);
    }

    public function sendFirstLoginInTrusteeWelcomeSmsAndEmail($trusteeId, $schoolId, $trusteeUserPrimeId, $trusteeUserSubAccountType,
                                                              $trusteeFirstName, $trusteeLastName, $schoolTitle)
    {
        /* Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $trusteeFirstName . " " . $trusteeLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a trustee - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $trusteeUserUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);
        $trusteeEmailAddress = $user->getEmailIdFromUserId($trusteeUserUserId);
        $this->sendFirstLoginInTrusteeWelcomeEmail($trusteeEmailAddress, $trusteeFirstName, $trusteeLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $trusteeUserUserId,
            $userIsPrime, $trusteeUserPrimeId, $trusteeId,
            $trusteeUserSubAccountType);
    }

    public function sendFirstLoginInTrusteeSmsWelcomeSms($trusteeId, $schoolId, $trusteeUserPrimeId, $trusteeUserSubAccountType,
                                                         $trusteeFirstName, $trusteeLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $trusteeFirstName . " " . $trusteeLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as a trustee and you will receive trustee related notifications from us on behalf of your institute.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $trusteeUserUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $trusteeUserUserId,
            $userIsPrime, $trusteeUserPrimeId, $trusteeId,
            $trusteeUserSubAccountType);
    }

    public function sendFirstLoginInTeacherWelcomeSmsAndEmail($teacherId, $schoolId, $teacherUserPrimeId, $teacherUserSubAccountType,
                                                              $teacherFirstName, $teacherLastName, $schoolTitle)
    {
        /* Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $teacherFirstName . " " . $teacherLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a teacher - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $teacherUserUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
        $teacherEmailAddress = $user->getEmailIdFromUserId($teacherUserUserId);
        $this->sendFirstLoginInTeacherWelcomeEmail($teacherEmailAddress, $teacherFirstName, $teacherLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);
    }

    public function sendFirstLoginInTeacherSmsWelcomeSms($teacherId, $schoolId, $teacherUserPrimeId, $teacherUserSubAccountType,
                                                         $teacherFirstName, $teacherLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $teacherFirstName . " " . $teacherLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as a teacher and you will receive teacher related notifications from us on behalf of your school.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $teacherUserUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);
    }

    public function sendFirstLoginInGuardianWelcomeSmsAndEmail($guardianId, $schoolId, $guardianUserPrimeId, $guardianUserSubAccountType,
                                                               $guardianFirstName, $guardianLastName, $schoolTitle)
    {
        /* Notifications */
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $guardianFirstName . " " . $guardianLastName . " welcome to the app. You have joined the "
            . $schoolTitle . " network of the app as a parent/guardian - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText ." - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $guardianUserUserId = $user->getUserIdFromPrimeId($guardianUserPrimeId);
        $guardianEmailAddress = $user->getEmailIdFromUserId($guardianUserUserId);
        $this->sendFirstLoginInGuardianWelcomeEmail($guardianEmailAddress, $guardianFirstName, $guardianLastName, $schoolId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $guardianUserUserId,
            $userIsPrime, $guardianUserPrimeId, $guardianId,
            $guardianUserSubAccountType);
    }

    public function sendFirstLoginInGuardianSmsWelcomeSms($guardianId, $schoolId, $guardianUserPrimeId, $guardianUserSubAccountType,
                                                          $guardianFirstName, $guardianLastName, $schoolTitle)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "welcome_notification";

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $guardianFirstName . " " . $guardianLastName . " sms notifications have been activated for you. You have joined the "
            . $schoolTitle . " network of the app as a parent/guardian and you will receive parent/guardian related notifications from us on behalf of your school.";
        $contentText = "If you have any question or you want to stop this service, Then please contact us we would love to help you out.\n
         You can do that by contacting us via email at support@shamik.app";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText ." - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $guardianUserUserId = $user->getUserIdFromPrimeId($guardianUserPrimeId);
        $userIsPrime = true;
        $sendSms = true;

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $guardianUserUserId,
            $userIsPrime, $guardianUserPrimeId, $guardianId,
            $guardianUserSubAccountType);
    }

    public function sendFirstLoginInGuestWelcomeSmsAndEmail($email, $name, $userId)
    {
        /* Notifications */
        $typeId = "welcome_notification";
        $schoolTitle = "";
        $schoolId = 0;

        $imageLink = "";

        $contentTitle = $name . " welcome to the app - Welcome !";
        $contentText = "If you have any question or face any difficulty in using the app, Then please contact us we would love to help you out.
        You can do that by opening the left navigation side bar, Moving to the ' Shamik ' tab and opening a support request.\n
        Shamik is your account manager and would help out through live chat, email or sms as soon as possible.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $smsText = $contentTitle . "\n\n" . $contentText . " - Sent by ". $schoolTitle . ". From Aya app";

        $hasLargeIcon = false;
        $largeIconLink = "";

        $guestUserUserId = $userId;
        $this->sendFirstLoginInGuestWelcomeEmail($email);
        $userIsPrime = false;
        $sendSms = true;
        $guestUserPrimeId = 0;
        $guestId = 0;
        $guestUserSubAccountType = "";

        $this->sendNotificationSimple($typeId, $sendSms, $smsText,
            $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $guestUserUserId,
            $userIsPrime, $guestUserPrimeId, $guestId,
            $guestUserSubAccountType);
    }

    public function checkForClientNotesReminders()
    {
        try {
            $subscription = new subscription();
            $school = new school();
            $user = new user();

            $timeRightNow = getServerTimeComplete();

            $typeId = "client_note_reminder";
            $userIsPrime = true;
            $sendSms = false;
            $smsText = "";
            $messageHasImage = 0;
            $messageImageLink = "";

            $queryClientNotes = "select client_note_id, title, description, guest_school_id, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type from client_notes where is_deleted = 0 
            and reminder_sent = 0 and reminder_date <= '$timeRightNow' order by date_created;";
            $resultClientNotes = mysqli_query($this->con, $queryClientNotes);
            while ($row = mysqli_fetch_array($resultClientNotes)) {
                $clientNoteId = $row['client_note_id'];
                $title = $row['title'];
                $description = $row['description'];
                $guestSchoolId = $row['guest_school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);

                $contentTitle = "Client note reminder - " . $title;
                $contentText = "Client - " . $guestSchoolTitle . ". Description - " . $description;

                if ($school->getGuestSchoolHasImage($guestSchoolId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $school->getGuestSchoolImage($guestSchoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $schoolId = $user->getSchoolIdFromUserPrimeId($createdByUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $mainUserUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);

                if ($subscription->setReminderSentFromClientNoteId(1, $clientNoteId)) {
                    $user->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                        $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $mainUserUserId,
                        $userIsPrime, $createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyMainUsersOfNewUserCreation($email, $name, $phone, $countryCode,
                                                      $deviceType, $userGoogleProfilePic, $appUserVersion)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "new_user_creation";

        $imageLink = (string) $userGoogleProfilePic;

        $totalNumberOfUsers = $user->getNumberOfTotalUsers();

        $contentTitle = $name . " has joined the app. Total number of user is " . $totalNumberOfUsers . " - New user created";
        $contentText = "Email - " . $email . " Phone -" . $phone . " Country code - "
            . $countryCode . " Device type - " . $deviceType . "\nApp version - " . $appUserVersion;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;
        $smsText = "";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $isDeleted = 0;
        $queryListOfSchoolMain = "select user_prime_id, main_id, user_sub_account_type 
        from prime_main where is_deleted = $isDeleted 
        order by date_created;";
        $resultListOfSchoolMain = mysqli_query($this->con, $queryListOfSchoolMain);
        while ($row = mysqli_fetch_array($resultListOfSchoolMain)) {
            $mainUserPrimeId = $row['user_prime_id'];
            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $mainUserAccountId = $row['main_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userIsPrime = true;

            $this->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserUserId,
                $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                $mainUserSubAccountType);
        }
    }

    private function notifyUserAndMainUserOfUserBlocked($userId, $userBlockedMessage)
    {
        $totalBlockedUsers = $this->getNumberOfTotalBlockUsers();

        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "user_was_blocked";

        $userGoogleProfilePic = $this->getGoogleProfilePicFromUserId($userId);
        $name = $this->getUserNameFromUserId($userId);
        $imageLink = (string) $userGoogleProfilePic;

        $contentTitle = $name . " has been blocked from using the app. Total number of blocked users is " . $totalBlockedUsers . " - User was blocked";
        $contentText = "User blocked message - " . $userBlockedMessage;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;
        $smsText = "";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $isDeleted = 0;
        $queryListOfSchoolMain = "select user_prime_id, main_id, user_sub_account_type 
        from prime_main where is_deleted = $isDeleted 
        order by date_created;";
        $resultListOfSchoolMain = mysqli_query($this->con, $queryListOfSchoolMain);
        while ($row = mysqli_fetch_array($resultListOfSchoolMain)) {
            $mainUserPrimeId = $row['user_prime_id'];
            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $mainUserAccountId = $row['main_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userIsPrime = true;

            $this->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserUserId,
                $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                $mainUserSubAccountType);
        }
    }

    private function notifyUserAndMainUserOfUserUnBlocked($userId)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "user_was_un_blocked";

        $userGoogleProfilePic = $this->getGoogleProfilePicFromUserId($userId);
        $name = $this->getUserNameFromUserId($userId);
        $totalBlockedUsers = $this->getNumberOfTotalBlockUsers();
        $imageLink = (string) $userGoogleProfilePic;

        $contentTitle = $name . " has been un-blocked from the app. Total number of blocked users is " . $totalBlockedUsers . " - User was un-blocked";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;
        $smsText = "";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $isDeleted = 0;
        $queryListOfSchoolMain = "select user_prime_id, main_id, user_sub_account_type 
        from prime_main where is_deleted = $isDeleted 
        order by date_created;";
        $resultListOfSchoolMain = mysqli_query($this->con, $queryListOfSchoolMain);
        while ($row = mysqli_fetch_array($resultListOfSchoolMain)) {
            $mainUserPrimeId = $row['user_prime_id'];
            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $mainUserAccountId = $row['main_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userIsPrime = true;

            $this->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserUserId,
                $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainUsersOfOtpVerifiedUser($userId)
    {
        /*Notifications*/
        $user = new user();
        $school = new school();
        $typeId = "user_was_otp_verified";

        $userGoogleProfilePic = $this->getGoogleProfilePicFromUserId($userId);
        $name = $this->getUserNameFromUserId($userId);

        $totalUsers = $this->getNumberOfTotalUsers();
        $totalNumberOfOtpVerifiedUser = $this->getNumberOfOtpVerifiedUsers();
        $imageLink = (string) $userGoogleProfilePic;

        $contentTitle = $name . " has just otp verified themselves. Total number of users is " . $totalUsers . " - User otp verified";
        $contentText = "Total number of otp verified user - " . $totalNumberOfOtpVerifiedUser;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;
        $smsText = "";

        $hasLargeIcon = $imageLink !== "";
        $largeIconLink = $hasLargeIcon ? $imageLink : "";

        $isDeleted = 0;
        $queryListOfSchoolMain = "select user_prime_id, main_id, user_sub_account_type 
        from prime_main where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolMain = mysqli_query($this->con, $queryListOfSchoolMain);
        while ($row = mysqli_fetch_array($resultListOfSchoolMain)) {
            $mainUserPrimeId = $row['user_prime_id'];
            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $mainUserAccountId = $row['main_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userIsPrime = true;

            $this->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserUserId,
                $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                $mainUserSubAccountType);
        }
    }

    private function sendNotificationSimple($typeId, $sendSms, $smsText,
                                            $schoolId, $schoolTitle, $contentTitle,
                                            $contentText, $hasLargeIcon, $largeIconLink,
                                            $messageHasImage, $messageImageLink, $userId,
                                            $userIsPrime, $userPrimeId, $userAccountId,
                                            $userSubAccountType)
    {
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Aya";

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "casual";
        $lines = array();
        $groupTag = "aya";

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


    private function sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                                                    $schoolId, $schoolTitle, $contentTitle,
                                                    $contentText, $hasLargeIcon, $largeIconLink,
                                                    $messageHasImage, $messageImageLink, $userId,
                                                    $userIsPrime, $userPrimeId, $userAccountId,
                                                    $userSubAccountType)
    {
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Aya";

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "aya";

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

    public function setHasJobProfileFromUserId($int, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET has_job_profile = ? WHERE users.user_id = ?;");
            $stmt->bind_param("ii", $int, $userId);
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

    public function updateUserPhoneNumber($userId, $phoneNumber)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET phone = ? WHERE users.user_id = ?;");
            $stmt->bind_param("si", $phoneNumber, $userId);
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

    public function selectAllPrimeMainUser()
    {
        try {
            $user = new user();
            $isDeleted = 0;
            $queryListOfPrimeMainUsers = "SELECT main_id, main_has_image, main_image_link,
            main_abb, main_job_title FROM prime_main where is_deleted = $isDeleted
            ORDER BY main_first_name ASC ;";
            $responseListOfPrimeMainUsers = array();

            $resultListOfPrimeMainUsers = mysqli_query($this->con, $queryListOfPrimeMainUsers);
            while ($row = mysqli_fetch_array($resultListOfPrimeMainUsers)) {
                $mainId = $row['main_id'];
                $mainTitle = $user->getMainNameFromMainId($mainId);
                $mainHasImage = $row['main_has_image'];
                $mainImageLink = $row['main_image_link'];
                $mainAbb = $row['main_abb'];
                $mainDescription = $row['main_job_title'];

                array_push($responseListOfPrimeMainUsers, array(
                    '1' => $mainId,
                    '2' => $mainTitle,
                    '3' => $mainDescription,
                    '4' => $mainHasImage,
                    '5' => $mainImageLink,
                    '6' => $mainAbb
                ));
            }

            if (count($responseListOfPrimeMainUsers) > 0) {
                return $responseListOfPrimeMainUsers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfTaskExistsInTaskLogFromTaskName($taskName)
    {
        try {
            $sql = 'CALL CheckIfTaskExistsInTaskLogFromTaskName(:taskName)';
            $stmt = $this->pdo_con->prepare($sql);
            $stmt->bindParam(':taskName', $taskName, PDO::PARAM_STR);
            if ($stmt->execute()) {
                $result = (int) $stmt->fetchColumn();
                if ($result > 0) {
                    $stmt->closeCursor();
                    return true;
                } else {
                    $stmt->closeCursor();
                    return false;
                }
            } else {
                $stmt->closeCursor();
                return false;
            }
        } catch (PDOException $e) {
            die("Error occurred:" . $e->getMessage());
        }


        /*try {
            $stmt = $this->con->prepare("SELECT task_log_id FROM task_log WHERE task_name = ?;");
            $stmt->bind_param("s", $taskName);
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
        }*/
    }

    public function createTaskEntryFromTaskName($taskName)
    {
        try {
            $taskProcessingTime = 0.00;
            $isCompleted = 0;
            $error = "none";
            $stmt = $this->con->prepare("INSERT INTO task_log (task_name, 
            date_created, date_completed, task_processing_time, is_completed, task_error) 
            VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("sssdis", $taskName, $dateCreated,
                $dateCreated, $taskProcessingTime, $isCompleted, $error);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $taskLogId = mysqli_insert_id($this->con);
                $stmt->close();
                return $taskLogId;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIndividualApiLog($apiLogId)
    {
        try {
            $queryListOfApiLogs = "SELECT api_log_id, api_name, verification_successful, api_processing_time,
            api_response_size, user_id, is_prime, date_created, date_modified
            FROM api_log WHERE api_log_id = $apiLogId ORDER BY date_created DESC LIMIT 200;";
            $responseListOfApiLogs = array();
            $resultListOfApiLogs = mysqli_query($this->con, $queryListOfApiLogs);
            while ($row = mysqli_fetch_array($resultListOfApiLogs)) {

                $apiLogId = $row['api_log_id'];
                $apiLogName = $row['api_name'];
                $apiLogVerificationSuccessful = $row['verification_successful'];
                $apiLogProcessingTime = $row['api_processing_time'];
                $apiLogResponseSize = $row['api_response_size'];
                $apiLogUserId = $row['user_id'];
                $apiLogUserIsPrime = $row['is_prime'];
                $apiLogDateCreated = $row['date_created'];
                $apiLogDateModified = $row['date_modified'];
                $timestamp = strtotime($apiLogDateCreated);
                $apiLogDateCreatedTag = date('Y-m-d H:i:s', $timestamp);
                $apiLogDateCreatedTag = getTimeAgo($apiLogDateCreatedTag);

                if ($apiLogUserIsPrime > 0) {
                    $apiLogUserPrimeId = $this->getUserPrimeIdFromApiLogId($apiLogId);
                    $apiLogUserAccountId = $this->getUserAccountIdFromApiLogId($apiLogId);
                    $apiLogUserSubAccountType = $this->getUserSubAccountTypeFromApiLogId($apiLogId);
                    $apiLogUserName = $this->getOfficialUserName($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                    $apiLogUserEmail = $this->getEmailIdFromUserId($apiLogUserId);
                    $apiLogUserAbb = $this->getOfficialUserAbb($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                    $apiLogUserHasImage = $this->getOfficialUserHasPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                    $apiLogUserImageLink = $this->getOfficialUserPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                    $apiLogVariables = $this->getVariablesFromApiLogId($apiLogId);
                } else {
                    $apiLogUserPrimeId = 0;
                    $apiLogUserAccountId = 0;
                    $apiLogUserSubAccountType = "guest";
                    $apiLogUserName = $this->getUserNameFromUserId($apiLogUserId);
                    $apiLogUserEmail = $this->getEmailIdFromUserId($apiLogUserId);
                    $apiLogUserAbb = "";
                    $apiLogUserHasImage = 1;
                    $apiLogUserImageLink = $this->getGoogleProfilePicFromUserId($apiLogUserId);
                    $apiLogVariables = "";
                }

                if ($apiLogUserPrimeId == null) {
                    $apiLogUserPrimeId = 0;
                }

                if ($apiLogUserPrimeId == null) {
                    $apiLogUserAccountId = 0;
                }

                if ($apiLogUserSubAccountType == null) {
                    $apiLogUserSubAccountType = "guest";
                }

                if ($apiLogUserAbb == null) {
                    $apiLogUserAbb = "NULL";
                }

                if ($apiLogUserHasImage == null) {
                    $apiLogUserHasImage = 0;
                }

                if ($apiLogUserImageLink == null) {
                    $apiLogUserImageLink = "";
                }

                if ($apiLogVariables == null) {
                    $apiLogVariables = "";
                }

                if ($apiLogResponseSize == null or $apiLogProcessingTime == null) {

                } else {
                    $responseListOfApiLogs = array(
                        'api_log_id' => $apiLogId,
                        'api_log_name' => $apiLogName,
                        'api_log_verification_successful' => $apiLogVerificationSuccessful,
                        'api_log_processing_time' => $apiLogProcessingTime,
                        'api_log_response_size' => $apiLogResponseSize,
                        'api_log_user_id' => $apiLogUserId,
                        'api_log_user_is_prime' => $apiLogUserIsPrime,
                        'api_log_user_prime_id' => $apiLogUserPrimeId,
                        'api_log_user_account_id' => $apiLogUserAccountId,
                        'api_log_user_sub_account_type' => $apiLogUserSubAccountType,
                        'api_log_user_name' => $apiLogUserName,
                        'api_log_user_email' => $apiLogUserEmail,
                        'api_log_user_abb' => $apiLogUserAbb,
                        'api_log_user_has_image' => $apiLogUserHasImage,
                        'api_log_user_image_link' => $apiLogUserImageLink,
                        'api_log_variables' => $apiLogVariables,
                        'date_created_tag' => $apiLogDateCreatedTag,
                        'date_modified' => $apiLogDateModified,
                        'date_created' => $apiLogDateCreated
                    );
                }
            }

            if (count($responseListOfApiLogs) > 0) {
                return $responseListOfApiLogs;
            } else {
                return false;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLastPerformedTaskLogIdFromTaskName($taskName)
    {
        try {
            $taskLogId = 0;
            $queryListOfLastNotification = "select task_log_id from task_log
                        where task_name = '$taskName' order by date_completed desc limit 1;";
            $resultListOfLastNotification = mysqli_query($this->con, $queryListOfLastNotification);
            while ($row = mysqli_fetch_array($resultListOfLastNotification)) {
                $taskLogId = $row['task_log_id'];
            }
            return $taskLogId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function setErrorFromTaskLogId($error, $taskLogId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE task_log SET task_error = ? 
            WHERE task_log.task_log_id = ?;");
            $stmt->bind_param("si", $error, $taskLogId);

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

    public function setIsCompletedWithErrorAndTaskProcessingTimeFromTaskLogId($isCompleted, $taskProcessingTime,
                                                                              $taskLogId, $taskName)
    {
        try {
            $dateCompleted = getServerTimeComplete();
            $taskError = "Manually set";
            $stmt = $this->con->prepare("UPDATE task_log SET is_completed = ?, date_completed = ? 
            , task_processing_time = ?, task_error = ? WHERE task_log.task_log_id = ?;");
            $stmt->bind_param("isdsi", $isCompleted, $dateCompleted,
                $taskProcessingTime, $taskError, $taskLogId);

            if ($stmt->execute()) {
                $stmt->close();
                $user = new user();
                $user->notifyMainUserOfFailedTask($taskName,$dateCompleted);
                return true;
            } else {
                $error = (String)$stmt->error;
                $user = new user();
                $user->setErrorFromTaskLogId($error, $taskLogId);
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsCompletedAndTaskProcessingTimeFromTaskLogId($isCompleted, $taskProcessingTime, $taskLogId)
    {
        try {
            $dateCompleted = getServerTimeComplete();

            $stmt = $this->con->prepare("UPDATE task_log SET is_completed = ?, date_completed = ? 
            , task_processing_time = ? WHERE task_log.task_log_id = ?;");
            $stmt->bind_param("isdi", $isCompleted, $dateCompleted, $taskProcessingTime, $taskLogId);

            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                $error = (String)$stmt->error;
                $user = new user();
                $user->setErrorFromTaskLogId($error, $taskLogId);
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDateCompletedFromTaskLogId($taskLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_completed FROM task_log WHERE task_log_id = ?;");
            $stmt->bind_param("i", $taskLogId);
            if ($stmt->execute()) {
                $dateCompleted = null;
                $stmt->bind_result($dateCompleted);
                $stmt->fetch();
                $stmt->close();
                return $dateCompleted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsCompletedFromTaskLogId($taskLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_completed FROM task_log WHERE task_log_id = ?;");
            $stmt->bind_param("i", $taskLogId);
            if ($stmt->execute()) {
                $isCompleted = null;
                $stmt->bind_result($isCompleted);
                $stmt->fetch();
                $stmt->close();
                return $isCompleted;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function removeFalseIsCompletedFromTaskLog()
    {
        try {
            $isCompleted = 0;
            $queryListOfPrimeSchools = "select task_log_id from task_log where is_completed = $isCompleted 
            order by date_created desc;";
            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $taskLogId = $row['task_log_id'];
                $this->setDefaultCompletedLog($taskLogId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setDefaultCompletedLog($taskLogId)
    {
        try {
            $isCompleted = 1;
            $responseTime = 1.1;

            $stmt = $this->con->prepare("UPDATE task_log SET is_completed = ?, task_processing_time = ?
                WHERE task_log_id = ?;");
            $stmt->bind_param("idi", $isCompleted, $responseTime, $taskLogId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                echo $stmt->error;
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function apiLogSortedByParentName()
    {
        try {
            $queryListOfApi = "SELECT DISTINCT parent FROM api_log ORDER BY parent ASC;";
            $responseListOfApiParents = array();
            $responseListOfApiLogs = array();
            $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
            while ($row = mysqli_fetch_array($resultListOfApi)) {
                $parent = $row['parent'];
                array_push($responseListOfApiParents, array(
                    '1' => $row['parent'],
                ));
                $queryListOfApiLogs = "SELECT api_log_id,api_name,verification_successful,api_processing_time,
                api_response_size,user_id, is_prime, date_created, date_modified FROM api_log WHERE parent = '$parent'
                ORDER BY date_created DESC LIMIT 10;";
                $resultListOfApiLogs = mysqli_query($this->con, $queryListOfApiLogs);
                while ($row = mysqli_fetch_array($resultListOfApiLogs)) {
                    $apiLogId = $row['api_log_id'];
                    $apiLogName = $row['api_name'];
                    $apiLogVerificationSuccessful = $row['verification_successful'];
                    $apiLogProcessingTime = $row['api_processing_time'];
                    $apiLogResponseSize = $row['api_response_size'];
                    $apiLogUserId = $row['user_id'];
                    $apiLogUserIsPrime = $row['is_prime'];
                    $apiLogDateCreated = $row['date_created'];
                    $apiLogDateModified = $row['date_modified'];

                    $timestamp = strtotime($apiLogDateCreated);
                    $apiLogDateCreatedTag = date('Y-m-d H:i:s', $timestamp);
                    $apiLogDateCreatedTag = getTimeAgo($apiLogDateCreatedTag);

                    if ($apiLogUserIsPrime > 0) {
                        $apiLogUserPrimeId = $this->getUserPrimeIdFromApiLogId($apiLogId);
                        $apiLogUserAccountId = $this->getUserAccountIdFromApiLogId($apiLogId);
                        $apiLogUserSubAccountType = $this->getUserSubAccountTypeFromApiLogId($apiLogId);
                        $apiLogUserName = $this->getOfficialUserName($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        $apiLogUserAbb = $this->getOfficialUserAbb($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        $apiLogUserHasImage = $this->getOfficialUserHasPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        $apiLogUserImageLink = $this->getOfficialUserPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                    } else {
                        $apiLogUserSubAccountType = "guest";
                        $apiLogUserName = $this->getUserNameFromUserId($apiLogUserId);
                        $apiLogUserAbb = "";
                        $apiLogUserHasImage = 1;
                        $apiLogUserImageLink = $this->getGoogleProfilePicFromUserId($apiLogUserId);
                    }

                    if ($apiLogUserSubAccountType == null) {
                        $apiLogUserSubAccountType = "guest";
                    }

                    if ($apiLogUserAbb == null) {
                        $apiLogUserAbb = "NULL";
                    }

                    if ($apiLogUserHasImage == null) {
                        $apiLogUserHasImage = 0;
                    }

                    if ($apiLogUserImageLink == null) {
                        $apiLogUserImageLink = "";
                    }


                    if ($apiLogResponseSize == null or $apiLogProcessingTime == null) {

                    } else {
                        array_push($responseListOfApiLogs, array(
                            '1' => $apiLogId,
                            '2' => $apiLogName,
                            '3' => $apiLogVerificationSuccessful,
                            '4' => $apiLogProcessingTime,
                            '5' => $apiLogResponseSize,
                            '6' => $apiLogUserIsPrime,
                            '7' => $apiLogUserSubAccountType,
                            '8' => $apiLogUserName,
                            '9' => $apiLogUserAbb,
                            'a' => $apiLogUserHasImage,
                            'b' => $apiLogUserImageLink,
                            'c' => $apiLogDateCreatedTag,
                            'd' => $apiLogDateModified,
                            'e' => $apiLogDateCreated,
                            'f' => $parent
                        ));
                    }
                }
            }

            if (count($responseListOfApiLogs) > 0 ||
                count($responseListOfApiParents) > 0
            ) {
                $json = array('1' => $responseListOfApiParents,
                    '2' => $responseListOfApiLogs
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

    public function apiLogSortedByParentNameSchoolId($schoolId)
    {
        try {
            $queryListOfApi = "SELECT DISTINCT api_parent FROM prime_api_log WHERE school_id = $schoolId ORDER BY api_parent ASC;";
            $responseListOfApiParents = array();
            $responseListOfApiLogs = array();
            $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
            while ($row = mysqli_fetch_array($resultListOfApi)) {
                $parent = $row['api_parent'];
                array_push($responseListOfApiParents, array(
                    '1' => $parent
                ));

                $queryListOfPrimeApi = "SELECT api_log_id FROM prime_api_log WHERE school_id = $schoolId and api_parent = '$parent'
                ORDER BY prime_api_log_id DESC LIMIT 10;";
                $resultListOfPrimeApi = mysqli_query($this->con, $queryListOfPrimeApi);
                while ($row = mysqli_fetch_array($resultListOfPrimeApi)) {
                    $apiLogId = $row['api_log_id'];

                    $queryListOfApiLogs = "SELECT api_name,verification_successful,api_processing_time,
                    api_response_size,user_id, is_prime, date_created, date_modified FROM api_log WHERE api_log_id = $apiLogId;";
                    $resultListOfApiLogs = mysqli_query($this->con, $queryListOfApiLogs);
                    while ($row = mysqli_fetch_array($resultListOfApiLogs)) {
                        $apiLogName = $row['api_name'];
                        $apiLogVerificationSuccessful = $row['verification_successful'];
                        $apiLogProcessingTime = $row['api_processing_time'];
                        $apiLogResponseSize = $row['api_response_size'];
                        $apiLogUserId = $row['user_id'];
                        $apiLogUserIsPrime = $row['is_prime'];
                        $apiLogDateCreated = $row['date_created'];
                        $apiLogDateModified = $row['date_modified'];

                        $timestamp = strtotime($apiLogDateCreated);
                        $apiLogDateCreatedTag = date('Y-m-d H:i:s', $timestamp);
                        $apiLogDateCreatedTag = getTimeAgo($apiLogDateCreatedTag);

                        if ($apiLogUserIsPrime > 0) {
                            $apiLogUserPrimeId = $this->getUserPrimeIdFromApiLogId($apiLogId);
                            $apiLogUserAccountId = $this->getUserAccountIdFromApiLogId($apiLogId);
                            $apiLogUserSubAccountType = $this->getUserSubAccountTypeFromApiLogId($apiLogId);
                            $apiLogUserName = $this->getOfficialUserName($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                            $apiLogUserAbb = $this->getOfficialUserAbb($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                            $apiLogUserHasImage = $this->getOfficialUserHasPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                            $apiLogUserImageLink = $this->getOfficialUserPic($apiLogUserPrimeId, $apiLogUserAccountId, $apiLogUserSubAccountType);
                        } else {
                            $apiLogUserSubAccountType = "guest";
                            $apiLogUserName = $this->getUserNameFromUserId($apiLogUserId);
                            $apiLogUserAbb = "";
                            $apiLogUserHasImage = 1;
                            $apiLogUserImageLink = $this->getGoogleProfilePicFromUserId($apiLogUserId);
                        }

                        if ($apiLogUserSubAccountType == null) {
                            $apiLogUserSubAccountType = "guest";
                        }

                        if ($apiLogUserAbb == null) {
                            $apiLogUserAbb = "NULL";
                        }

                        if ($apiLogUserHasImage == null) {
                            $apiLogUserHasImage = 0;
                        }

                        if ($apiLogUserImageLink == null) {
                            $apiLogUserImageLink = "";
                        }


                        if ($apiLogResponseSize == null or $apiLogProcessingTime == null) {

                        } else {
                            array_push($responseListOfApiLogs, array(
                                '1' => $apiLogId,
                                '2' => $apiLogName,
                                '3' => $apiLogVerificationSuccessful,
                                '4' => $apiLogProcessingTime,
                                '5' => $apiLogResponseSize,
                                '6' => $apiLogUserIsPrime,
                                '7' => $apiLogUserSubAccountType,
                                '8' => $apiLogUserName,
                                '9' => $apiLogUserAbb,
                                'a' => $apiLogUserHasImage,
                                'b' => $apiLogUserImageLink,
                                'c' => $apiLogDateCreatedTag,
                                'd' => $apiLogDateModified,
                                'e' => $apiLogDateCreated,
                                'f' => $parent
                            ));
                        }
                    }
                }
            }

            if (count($responseListOfApiLogs) > 0 ||
                count($responseListOfApiParents) > 0
            ) {
                $json = array('1' => $responseListOfApiParents,
                    '2' => $responseListOfApiLogs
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

    public function apiPerformance()
    {
        try {
            $user = new user();
            $responseListOfApi = array();
            $responseListOfApiParents = array();

            $queryListOfApi = "SELECT DISTINCT parent FROM api_log ORDER BY parent ASC;";
            $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
            while ($row = mysqli_fetch_array($resultListOfApi)) {
                $parent = $row['parent'];
                array_push($responseListOfApiParents, array(
                    '1' => $parent
                ));
            }

            $queryListOfApiLogs = "SELECT DISTINCT api_name FROM api_performance_log ORDER BY used_count DESC LIMIT 50;";
            $resultListOfApiLogs = mysqli_query($this->con, $queryListOfApiLogs);
            while ($row = mysqli_fetch_array($resultListOfApiLogs)) {
                $apiName = $row['api_name'];

                $parent = $user->getApiParentNameFromApiName($apiName);

                $averageResponseSize = $user->calculateAverageResponseSizeFromApiName($apiName);
                $highestResponseSize = $user->calculateHighestResponseSizeFromApiName($apiName);
                $lowestResponseSize = $user->calculateLowestResponseSizeFromApiName($apiName);

                $averageProcessingTime = $user->calculateAverageProcessingTimeFromApiName($apiName);
                $highestProcessingTime = $user->calculateHighestProcessingTimeFromApiName($apiName);
                $lowestProcessingTime = $user->calculateLowestProcessingTimeFromApiName($apiName);

                $averageResponseSizeLast30Days = $user->calculateAverageResponseSizeLast30DaysFromApiName($apiName);
                $highestResponseSizeLast30Days = $user->calculateHighestResponseSizeLast30DaysFromApiName($apiName);
                $lowestResponseSizeLast30Days = $user->calculateLowestResponseSizeLast30DaysFromApiName($apiName);

                $averageProcessingTimeLast30Days = $user->calculateAverageProcessingTimeLast30DaysFromApiName($apiName);
                $highestProcessingTimeLast30Days = $user->calculateHighestProcessingTimeLast30DaysFromApiName($apiName);
                $lowestProcessingTimeLast30Days = $user->calculateLowestProcessingTimeLast30DaysFromApiName($apiName);

                $averageResponseSizeLast7Days = $user->calculateAverageResponseSizeLast7DaysFromApiName($apiName);
                $highestResponseSizeLast7Days = $user->calculateHighestResponseSizeLast7DaysFromApiName($apiName);
                $lowestResponseSizeLast7Days = $user->calculateLowestResponseSizeLast7DaysFromApiName($apiName);

                $averageProcessingTimeLast7Days = $user->calculateAverageProcessingTimeLast7DaysFromApiName($apiName);
                $highestProcessingTimeLast7Days = $user->calculateHighestProcessingTimeLast7DaysFromApiName($apiName);
                $lowestProcessingTimeLast7Days = $user->calculateLowestProcessingTimeLast7DaysFromApiName($apiName);

                $averageResponseSizeToday = $user->calculateAverageResponseSizeTodayFromApiName($apiName);
                $highestResponseSizeToday = $user->calculateHighestResponseSizeTodayFromApiName($apiName);
                $lowestResponseSizeToday = $user->calculateLowestResponseSizeTodayFromApiName($apiName);

                $averageProcessingTimeToday = $user->calculateAverageProcessingTimeTodayFromApiName($apiName);
                $highestProcessingTimeToday = $user->calculateHighestProcessingTimeTodayFromApiName($apiName);
                $lowestProcessingTimeToday = $user->calculateLowestProcessingTimeTodayFromApiName($apiName);

                $totalResponseSize = $user->calculateTotalResponseSizeFromApiName($apiName);
                $totalProcessingTime = $user->calculateTotalProcessingTimeFromApiName($apiName);
                $totalResponseSizeLast30Days = $user->calculateTotalResponseSizeLast30DaysFromApiName($apiName);
                $totalProcessingTimeLast30Days = $user->calculateTotalProcessingTimeLast30DaysFromApiName($apiName);
                $totalResponseSizeLast7Days = $user->calculateTotalResponseSizeLast7DaysFromApiName($apiName);
                $totalProcessingTimeLast7Days = $user->calculateTotalProcessingTimeLast7DaysFromApiName($apiName);
                $totalResponseSizeToday = $user->calculateTotalResponseSizeTodayFromApiName($apiName);
                $totalProcessingTimeToday = $user->calculateTotalProcessingTimeTodayFromApiName($apiName);

                $apiUsedCountTotal = $user->getApiUsedCountTotalFromApiName($apiName);
                $apiUsedCountLast30Days = $user->getApiUsedCountLast30DaysFromApiName($apiName);
                $apiUsedCountLast7Days = $user->getApiUsedCountLast7DaysFromApiName($apiName);
                $apiUsedCountToday = $user->getApiUsedCountTodayFromApiName($apiName);

                array_push($responseListOfApi, array(
                    '1' => $apiName,
                    '2' => $parent,

                    '3' => $averageResponseSize,
                    '4' => $highestResponseSize,
                    '5' => $lowestResponseSize,
                    '6' => $averageProcessingTime,
                    '7' => $highestProcessingTime,
                    '8' => $lowestProcessingTime,

                    '9' => $averageResponseSizeLast30Days,
                    'a' => $highestResponseSizeLast30Days,
                    'b' => $lowestResponseSizeLast30Days,
                    'c' => $averageProcessingTimeLast30Days,
                    'd' => $highestProcessingTimeLast30Days,
                    'e' => $lowestProcessingTimeLast30Days,

                    'f' => $averageResponseSizeLast7Days,
                    'g' => $highestResponseSizeLast7Days,
                    'h' => $lowestResponseSizeLast7Days,
                    'i' => $averageProcessingTimeLast7Days,
                    'j' => $highestProcessingTimeLast7Days,
                    'k' => $lowestProcessingTimeLast7Days,

                    'l' => $averageResponseSizeToday,
                    'm' => $highestResponseSizeToday,
                    'n' => $lowestResponseSizeToday,
                    'o' => $averageProcessingTimeToday,
                    'p' => $highestProcessingTimeToday,
                    'q' => $lowestProcessingTimeToday,

                    'r' => $totalResponseSize,
                    's' => $totalProcessingTime,

                    't' => $totalResponseSizeLast30Days,
                    'u' => $totalProcessingTimeLast30Days,

                    'v' => $totalResponseSizeLast7Days,
                    'w' => $totalProcessingTimeLast7Days,

                    'x' => $totalResponseSizeToday,
                    'y' => $totalProcessingTimeToday,

                    'z' => $apiUsedCountTotal,
                    'a1' => $apiUsedCountLast30Days,
                    'a2' => $apiUsedCountLast7Days,
                    'a3' => $apiUsedCountToday
                ));
            }

            if (count($responseListOfApi) > 0 ||
                count($responseListOfApiParents) > 0
            ) {
                $json = array('1' => $responseListOfApiParents,
                    '2' => $responseListOfApi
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

    public function apiHealth()
    {
        $user = new user();
        $responseListOfApiUsers = array();

        $queryListOfApi = "SELECT DISTINCT user_account_type FROM api_log ORDER BY user_account_type ASC;";
        $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
        while ($row = mysqli_fetch_array($resultListOfApi)) {
            $userAccountType = $row['user_account_type'];
            $averageResponseSize = $user->calculateAverageResponseSizeFromUserAccountType($userAccountType);
            $highestResponseSize = $user->calculateHighestResponseSizeFromUserAccountType($userAccountType);
            $lowestResponseSize = $user->calculateLowestResponseSizeFromUserAccountType($userAccountType);

            $averageProcessingTime = $user->calculateAverageProcessingTimeFromUserAccountType($userAccountType);
            $highestProcessingTime = $user->calculateHighestProcessingTimeFromUserAccountType($userAccountType);
            $lowestProcessingTime = $user->calculateLowestProcessingTimeFromUserAccountType($userAccountType);

            $averageResponseSizeLast30Days = $user->calculateAverageResponseSizeLast30DaysFromUserAccountType($userAccountType);
            $highestResponseSizeLast30Days = $user->calculateHighestResponseSizeLast30DaysFromUserAccountType($userAccountType);
            $lowestResponseSizeLast30Days = $user->calculateLowestResponseSizeLast30DaysFromUserAccountType($userAccountType);

            $averageProcessingTimeLast30Days = $user->calculateAverageProcessingTimeLast30DaysFromUserAccountType($userAccountType);
            $highestProcessingTimeLast30Days = $user->calculateHighestProcessingTimeLast30DaysFromUserAccountType($userAccountType);
            $lowestProcessingTimeLast30Days = $user->calculateLowestProcessingTimeLast30DaysFromUserAccountType($userAccountType);

            $averageResponseSizeLast7Days = $user->calculateAverageResponseSizeLast7DaysFromUserAccountType($userAccountType);
            $highestResponseSizeLast7Days = $user->calculateHighestResponseSizeLast7DaysFromUserAccountType($userAccountType);
            $lowestResponseSizeLast7Days = $user->calculateLowestResponseSizeLast7DaysFromUserAccountType($userAccountType);

            $averageProcessingTimeLast7Days = $user->calculateAverageProcessingTimeLast7DaysFromUserAccountType($userAccountType);
            $highestProcessingTimeLast7Days = $user->calculateHighestProcessingTimeLast7DaysFromUserAccountType($userAccountType);
            $lowestProcessingTimeLast7Days = $user->calculateLowestProcessingTimeLast7DaysFromUserAccountType($userAccountType);

            $averageResponseSizeToday = $user->calculateAverageResponseSizeTodayFromUserAccountType($userAccountType);
            $highestResponseSizeToday = $user->calculateHighestResponseSizeTodayFromUserAccountType($userAccountType);
            $lowestResponseSizeToday = $user->calculateLowestResponseSizeTodayFromUserAccountType($userAccountType);

            $averageProcessingTimeToday = $user->calculateAverageProcessingTimeTodayFromUserAccountType($userAccountType);
            $highestProcessingTimeToday = $user->calculateHighestProcessingTimeTodayFromUserAccountType($userAccountType);
            $lowestProcessingTimeToday = $user->calculateLowestProcessingTimeTodayFromUserAccountType($userAccountType);

            $totalResponseSize = $user->calculateTotalResponseSizeFromUserAccountType($userAccountType);
            $totalProcessingTime = $user->calculateTotalProcessingTimeFromUserAccountType($userAccountType);
            $totalResponseSizeLast30Days = $user->calculateTotalResponseSizeLast30DaysFromUserAccountType($userAccountType);
            $totalProcessingTimeLast30Days = $user->calculateTotalProcessingTimeLast30DaysFromUserAccountType($userAccountType);
            $totalResponseSizeLast7Days = $user->calculateTotalResponseSizeLast7DaysFromUserAccountType($userAccountType);
            $totalProcessingTimeLast7Days = $user->calculateTotalProcessingTimeLast7DaysFromUserAccountType($userAccountType);
            $totalResponseSizeToday = $user->calculateTotalResponseSizeTodayFromUserAccountType($userAccountType);
            $totalProcessingTimeToday = $user->calculateTotalProcessingTimeTodayFromUserAccountType($userAccountType);

            $apiUsedCountTotal = $user->getApiUsedCountTotalFromUserAccountType($userAccountType);
            $apiUsedCountLast30Days = $user->getApiUsedCountLast30DaysFromUserAccountType($userAccountType);
            $apiUsedCountLast7Days = $user->getApiUsedCountLast7DaysFromUserAccountType($userAccountType);
            $apiUsedCountToday = $user->getApiUsedCountTodayFromUserAccountType($userAccountType);

            array_push($responseListOfApiUsers, array(
                '1' => $userAccountType,

                '3' => $averageResponseSize,
                '4' => $highestResponseSize,
                '5' => $lowestResponseSize,

                '6' => $averageProcessingTime,
                '7' => $highestProcessingTime,
                '8' => $lowestProcessingTime,

                '9' => $averageResponseSizeLast30Days,
                'a' => $highestResponseSizeLast30Days,
                'b' => $lowestResponseSizeLast30Days,

                'c' => $averageProcessingTimeLast30Days,
                'd' => $highestProcessingTimeLast30Days,
                'e' => $lowestProcessingTimeLast30Days,

                'f' => $averageResponseSizeLast7Days,
                'g' => $highestResponseSizeLast7Days,
                'h' => $lowestResponseSizeLast7Days,

                'i' => $averageProcessingTimeLast7Days,
                'j' => $highestProcessingTimeLast7Days,
                'k' => $lowestProcessingTimeLast7Days,

                'l' => $averageResponseSizeToday,
                'm' => $highestResponseSizeToday,
                'n' => $lowestResponseSizeToday,

                'o' => $averageProcessingTimeToday,
                'p' => $highestProcessingTimeToday,
                'q' => $lowestProcessingTimeToday,

                'r' => $totalResponseSize,
                's' => $totalProcessingTime,

                't' => $totalResponseSizeLast30Days,
                'u' => $totalProcessingTimeLast30Days,

                'v' => $totalResponseSizeLast7Days,
                'w' => $totalProcessingTimeLast7Days,

                'x' => $totalResponseSizeToday,
                'y' => $totalProcessingTimeToday,

                'z' => $apiUsedCountTotal,
                'a1' => $apiUsedCountLast30Days,
                'a2' => $apiUsedCountLast7Days,
                'a3' => $apiUsedCountToday
            ));
        }

        if (count($responseListOfApiUsers) > 0) {
            return $responseListOfApiUsers;
        } else {
            return false;
        }
    }

    public function apiStats()
    {
        $user = new user();
        $responseListOfApiUsers = array();
        $responseListOfApiUsersHeaders = array();

        $queryListOfApi = "SELECT DISTINCT user_account_type FROM api_log ORDER BY user_account_type ASC;";
        $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
        while ($row = mysqli_fetch_array($resultListOfApi)) {
            $userAccountType = $row['user_account_type'];
            array_push($responseListOfApiUsersHeaders, array(
                '1' => $userAccountType
            ));

            for ($x = 3; $x >= 1; $x--) {
                $apiMostUsedApiDetails = $user->getMostUserApiDetailsFromUserAccountTypeAndRank($userAccountType, $x);
                $apiNameMostUsedApiNumber = $apiMostUsedApiDetails['api_name'];
                $apiUsedCountMostUsedApiNumber = $apiMostUsedApiDetails['count'];
                $averageResponseSizeMostUsedApiNumber = $user->calculateAverageResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestResponseSizeMostUsedApiNumber = $user->calculateHighestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestResponseSizeMostUsedApiNumber = $user->calculateLowestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageProcessingTimeMostUsedApiNumber = $user->calculateAverageProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestProcessingTimeMostUsedApiNumber = $user->calculateHighestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestProcessingTimeMostUsedApiNumber = $user->calculateLowestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageResponseSizeLast30DaysMostUsedApiNumber = $user->calculateAverageResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestResponseSizeLast30DaysMostUsedApiNumber = $user->calculateHighestResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestResponseSizeLast30DaysMostUsedApiNumber = $user->calculateLowestResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageProcessingTimeLast30DaysMostUsedApiNumber = $user->calculateAverageProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestProcessingTimeLast30DaysMostUsedApiNumber = $user->calculateHighestProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestProcessingTimeLast30DaysMostUsedApiNumber = $user->calculateLowestProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageResponseSizeLast7DaysMostUsedApiNumber = $user->calculateAverageResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestResponseSizeLast7DaysMostUsedApiNumber = $user->calculateHighestResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestResponseSizeLast7DaysMostUsedApiNumber = $user->calculateLowestResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageProcessingTimeLast7DaysMostUsedApiNumber = $user->calculateAverageProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestProcessingTimeLast7DaysMostUsedApiNumber = $user->calculateHighestProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestProcessingTimeLast7DaysMostUsedApiNumber = $user->calculateLowestProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageResponseSizeTodayMostUsedApiNumber = $user->calculateAverageResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestResponseSizeTodayMostUsedApiNumber = $user->calculateHighestResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestResponseSizeTodayMostUsedApiNumber = $user->calculateLowestResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $averageProcessingTimeTodayMostUsedApiNumber = $user->calculateAverageProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $highestProcessingTimeTodayMostUsedApiNumber = $user->calculateHighestProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $lowestProcessingTimeTodayMostUsedApiNumber = $user->calculateLowestProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $totalResponseSizeMostUsedApiNumber = $user->calculateTotalResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalProcessingTimeMostUsedApiNumber = $user->calculateTotalProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalResponseSizeLast30DaysMostUsedApiNumber = $user->calculateTotalResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalProcessingTimeLast30DaysMostUsedApiNumber = $user->calculateTotalProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalResponseSizeLast7DaysMostUsedApiNumber = $user->calculateTotalResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalProcessingTimeLast7DaysMostUsedApiNumber = $user->calculateTotalProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalResponseSizeTodayMostUsedApiNumber = $user->calculateTotalResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $totalProcessingTimeTodayMostUsedApiNumber = $user->calculateTotalProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                $apiUsedCountLast30Days = $user->getApiUsedCountLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $apiUsedCountLast7Days = $user->getApiUsedCountLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);
                $apiUsedCountToday = $user->getApiUsedCountTodayFromUserAccountTypeAndApiName($userAccountType, $apiNameMostUsedApiNumber);

                array_push($responseListOfApiUsers, array(
                    '0' => $userAccountType,

                    '1' => $apiNameMostUsedApiNumber,
                    '2' => $apiUsedCountMostUsedApiNumber,

                    '3' => $averageResponseSizeMostUsedApiNumber,
                    '4' => $highestResponseSizeMostUsedApiNumber,
                    '5' => $lowestResponseSizeMostUsedApiNumber,

                    '6' => $averageProcessingTimeMostUsedApiNumber,
                    '7' => $highestProcessingTimeMostUsedApiNumber,
                    '8' => $lowestProcessingTimeMostUsedApiNumber,

                    '9' => $averageResponseSizeLast30DaysMostUsedApiNumber,
                    'a' => $highestResponseSizeLast30DaysMostUsedApiNumber,
                    'b' => $lowestResponseSizeLast30DaysMostUsedApiNumber,

                    'c' => $averageProcessingTimeLast30DaysMostUsedApiNumber,
                    'd' => $highestProcessingTimeLast30DaysMostUsedApiNumber,
                    'e' => $lowestProcessingTimeLast30DaysMostUsedApiNumber,

                    'f' => $averageResponseSizeLast7DaysMostUsedApiNumber,
                    'g' => $highestResponseSizeLast7DaysMostUsedApiNumber,
                    'h' => $lowestResponseSizeLast7DaysMostUsedApiNumber,

                    'i' => $averageProcessingTimeLast7DaysMostUsedApiNumber,
                    'j' => $highestProcessingTimeLast7DaysMostUsedApiNumber,
                    'k' => $lowestProcessingTimeLast7DaysMostUsedApiNumber,

                    'l' => $averageResponseSizeTodayMostUsedApiNumber,
                    'm' => $highestResponseSizeTodayMostUsedApiNumber,
                    'n' => $lowestResponseSizeTodayMostUsedApiNumber,

                    'o' => $averageProcessingTimeTodayMostUsedApiNumber,
                    'p' => $highestProcessingTimeTodayMostUsedApiNumber,
                    'q' => $lowestProcessingTimeTodayMostUsedApiNumber,

                    'r' => $totalResponseSizeMostUsedApiNumber,
                    's' => $totalProcessingTimeMostUsedApiNumber,

                    't' => $totalResponseSizeLast30DaysMostUsedApiNumber,
                    'u' => $totalProcessingTimeLast30DaysMostUsedApiNumber,

                    'v' => $totalResponseSizeLast7DaysMostUsedApiNumber,
                    'w' => $totalProcessingTimeLast7DaysMostUsedApiNumber,

                    'x' => $totalResponseSizeTodayMostUsedApiNumber,
                    'y' => $totalProcessingTimeTodayMostUsedApiNumber,

                    'z' => $x,

                    'a1' => $apiUsedCountLast30Days,
                    'a2' => $apiUsedCountLast7Days,
                    'a3' => $apiUsedCountToday
                ));
            }
        }

        if (count($responseListOfApiUsersHeaders) > 0) {
            $json = array('1' => $responseListOfApiUsersHeaders,
                '2' => $responseListOfApiUsers
            );
            return $json;
        } else {
            return false;
        }
    }

    private function calculateAverageResponseSizeFromApiName($apiName)
    {
        try {
            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where api_name = '$apiName' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }

            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeFromApiName($apiName)
    {
        try {
            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where api_name = '$apiName' 
            order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeFromApiName($apiName)
    {
        try {
            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where api_name = '$apiName' 
            order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeFromApiName($apiName)
    {
        try {
            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where api_name = '$apiName' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeFromApiName($apiName)
    {
        try {
            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where api_name = '$apiName' 
            order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeFromApiName($apiName)
    {
        try {
            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where api_name = '$apiName' 
            order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['api_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['api_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['api_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['api_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeFromApiName($apiName)
    {
        try {
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where api_name = '$apiName';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeFromApiName($apiName)
    {
        try {
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where api_name = '$apiName';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where api_name = '$apiName' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeTodayFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where api_name = '$apiName' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeFromUserAccountType($userAccountType)
    {
        try {
            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where user_account_type = '$userAccountType';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeFromUserAccountType($userAccountType)
    {
        try {
            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['api_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeFromUserAccountType($userAccountType)
    {
        try {
            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeFromUserAccountType($userAccountType)
    {
        try {
            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where user_account_type = '$userAccountType';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeFromUserAccountType($userAccountType)
    {
        try {
            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeFromUserAccountType($userAccountType)
    {
        try {
            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = round($totalApiProcessingTime / $incrementer);
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }

            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['api_response_size'];
            }

            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate'
            order by api_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['api_response_size'];
            }

            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['api_processing_time'];
            }

            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' 
            order by api_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['api_processing_time'];
            }

            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeFromUserAccountType($userAccountType)
    {
        try {
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log 
            where user_account_type = '$userAccountType';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeFromUserAccountType($userAccountType)
    {
        try {
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log 
            where user_account_type = '$userAccountType';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeTodayFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate';";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMostUserApiDetailsFromUserAccountTypeAndRank($userAccountType, $rank)
    {
        try {
            $verificationSuccessful = 1;
            $incrementer = 0;
            $required = array();

            $queryListOfUsers = "SELECT count(api_name) AS count, api_name
            FROM api_log WHERE user_account_type = '$userAccountType' AND verification_successful = $verificationSuccessful
            GROUP BY api_name ORDER BY count DESC LIMIT $rank;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiName = $row['api_name'];
                $count = $row['count'];
                $incrementer++;
                if ($incrementer == $rank) {
                    $required['api_name'] = $apiName;
                    $required['count'] = $count;
                }
            }

            return $required;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayAverageResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $incrementer = 0;
            $totalApiResponseSize = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName' 
            and date_created < '$todayDate' and date_created > '$yesterdayDate'
            order by date_created desc;";

            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayHighestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $highestApiResponseSize = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName' and date_created < '$todayDate' 
            and date_created > '$yesterdayDate' order by api_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['api_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayLowestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $lowestApiResponseSize = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName'
            and date_created < '$todayDate' and date_created > '$yesterdayDate' 
            order by api_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['api_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayAverageProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $incrementer = 0;
            $totalApiProcessingTime = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName' 
            and date_created < '$todayDate' and date_created > '$yesterdayDate'
            order by date_created desc;";

            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $incrementer = 0;
            $totalApiProcessingTime = 0;

            $queryListOfUsers = "select average_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayHighestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $highestApiProcessingTime = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName' 
            and date_created < '$todayDate' and date_created > '$yesterdayDate' order by api_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['api_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayLowestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $lowestApiProcessingTime = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName'
            and date_created < '$todayDate' and date_created > '$yesterdayDate' order by api_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['api_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName'
            order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }
            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select average_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['average_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }

            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select highest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by highest_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['highest_response_size'];
            }
            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select lowest_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by lowest_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['lowest_response_size'];
            }
            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select average_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['average_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select highest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by highest_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['highest_processing_time'];
            }
            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select lowest_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by lowest_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['lowest_processing_time'];
            }

            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;

            $incrementer = 0;
            $totalApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
                $incrementer++;
            }
            if ($totalApiResponseSize > 0) {
                $averageResponseSize = round($totalApiResponseSize / $incrementer);
                return $averageResponseSize;
            } else {
                return $totalApiResponseSize;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;

            $highestApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName'
            order by api_response_size desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiResponseSize = $row['api_response_size'];
            }

            return $highestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;

            $lowestApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by api_response_size asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiResponseSize = $row['api_response_size'];
            }

            return $lowestApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateAverageProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;

            $incrementer = 0;
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
                $incrementer++;
            }
            if ($totalApiProcessingTime > 0) {
                $averageProcessingTime = $totalApiProcessingTime / $incrementer;
                return $averageProcessingTime;
            } else {
                return $totalApiProcessingTime;
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateHighestProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;

            $highestApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by api_processing_time desc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $highestApiProcessingTime = $row['api_processing_time'];
            }

            return $highestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateLowestProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;

            $lowestApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by api_processing_time asc limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $lowestApiProcessingTime = $row['api_processing_time'];
            }

            return $lowestApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $totalApiResponseSize = 0;

            $queryListOfUsers = "select total_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayTotalResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $totalApiResponseSize = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName'
            and date_created < '$todayDate' and date_created > '$yesterdayDate' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateYesterdayTotalProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;
            $totalApiProcessingTime = 0;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName'
            and date_created < '$todayDate' and date_created > '$yesterdayDate' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select total_response_size from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['total_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select total_processing_time from api_performance_log where user_account_type = '$userAccountType' 
            and date_created > '$todayDate' and api_name = '$apiName' order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['total_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalResponseSizeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiResponseSize = 0;
            $queryListOfUsers = "select api_response_size from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiResponseSize = $row['api_response_size'];
                $totalApiResponseSize = $apiResponseSize + $totalApiResponseSize;
            }

            return $totalApiResponseSize;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function calculateTotalProcessingTimeTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $totalApiProcessingTime = 0;
            $queryListOfUsers = "select api_processing_time from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and date_created > '$todayDate' and api_name = '$apiName' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiProcessingTime = $row['api_processing_time'];
                $totalApiProcessingTime = $apiProcessingTime + $totalApiProcessingTime;
            }

            return $totalApiProcessingTime;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountTotalFromApiName($apiName)
    {
        try {
            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE api_name = '$apiName' AND verification_successful = $verificationSuccessful  
            order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountLast30DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE api_name = '$apiName' AND verification_successful = $verificationSuccessful
            and date_created > '$todayDate' order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountLast7DaysFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE api_name = '$apiName' AND verification_successful = $verificationSuccessful
            and date_created > '$todayDate' order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountTodayFromApiName($apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE api_name = '$apiName' AND verification_successful = $verificationSuccessful
            and date_created > '$todayDate' order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountTotalFromUserAccountType($userAccountType)
    {
        try {
            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(user_account_type) AS count
            FROM api_log WHERE user_account_type = '$userAccountType' 
            AND verification_successful = $verificationSuccessful order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountLast30DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(user_account_type) AS count
            FROM api_log WHERE user_account_type = '$userAccountType' 
            AND verification_successful = $verificationSuccessful 
            AND date_created > '$todayDate' order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountLast7DaysFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(user_account_type) AS count
            FROM api_log WHERE user_account_type = '$userAccountType' 
            AND verification_successful = $verificationSuccessful 
            AND date_created > '$todayDate' order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountTodayFromUserAccountType($userAccountType)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(user_account_type) AS count
            FROM api_log WHERE user_account_type = '$userAccountType' 
            AND verification_successful = $verificationSuccessful 
            AND date_created > '$todayDate' order by date_created desc;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountLast30DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 30 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE user_account_type = '$userAccountType'
            AND api_name = '$apiName' 
            AND verification_successful = $verificationSuccessful 
            AND date_created > '$todayDate' order by date_created desc limit 100;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountLast7DaysFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate->modify('-' . 7 . ' day');
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE user_account_type = '$userAccountType'
            AND api_name = '$apiName' 
            AND verification_successful = $verificationSuccessful 
            AND date_created > '$todayDate' order by date_created desc limit 100;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiUsedCountTodayFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $verificationSuccessful = 1;
            $count = 0;

            $queryApiUsedCount = "SELECT count(api_name) AS count
            FROM api_log WHERE user_account_type = '$userAccountType'
            AND api_name = '$apiName' 
            AND verification_successful = $verificationSuccessful 
            AND date_created > '$todayDate' order by date_created desc limit 100;";
            $resultApiUsedCount = mysqli_query($this->con, $queryApiUsedCount);
            while ($row = mysqli_fetch_array($resultApiUsedCount)) {
                $count = $row['count'];
            }

            return $count;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function logDailyApiPerformance()
    {
        $user = new user();

        $todayDate = getTodayDate();

        $yesterdayDate = new DateTime($todayDate);
        $yesterdayDate->modify('-1 day');
        $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

        $yesterdayDateFixed = new DateTime($todayDate);
        $yesterdayDateFixed->modify('-1 day');
        $yesterdayDateFixed = $yesterdayDateFixed->format('Y-m-d');

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format('Y-m-d H:i:s.u');

        $verificationSuccessful = 1;

        $queryListOfApi = "SELECT DISTINCT api_name,user_account_type FROM api_log
        WHERE date_created < '$todayDate' AND date_created > '$yesterdayDate' 
        AND verification_successful = $verificationSuccessful ORDER BY api_name ASC;";
        $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
        while ($row = mysqli_fetch_array($resultListOfApi)) {
            $apiName = $row['api_name'];
            $userAccountType = $row['user_account_type'];
            $user->createUpdateApiPerformance($userAccountType, $apiName, $yesterdayDateFixed);
        }
    }

    public function createUpdateApiPerformance($userAccountType, $apiName, $yesterdayDate)
    {
        $user = new user();

        $averageResponseSize = $user->calculateYesterdayAverageResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName);
        $averageProcessingTime = $user->calculateYesterdayAverageProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName);

        $highestProcessingTime = $user->calculateYesterdayHighestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName);
        $lowestProcessingTime = $user->calculateYesterdayLowestProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName);

        $highestResponseSize = $user->calculateYesterdayHighestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName);
        $lowestResponseSize = $user->calculateYesterdayLowestResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName);

        $totalResponseSize = $user->calculateYesterdayTotalResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName);
        $totalProcessingTime = $user->calculateYesterdayTotalProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName);

        $totalUsedCount = $user->calculateYesterdayTotalUsedCountFromUserAccountTypeAndApiName($userAccountType, $apiName);

        if ($user->checkIfUserAccountTypeAndApiNameExistsInApiPerformanceLog($userAccountType, $apiName, $yesterdayDate)) {
            $apiPerformanceLogId = $user->getApiPerformanceLogIdFromUserAccountTypeAndApiName($userAccountType, $apiName);
            $user->updateApiPerformanceLogEntry($apiPerformanceLogId, $averageResponseSize, $averageProcessingTime,
                $highestProcessingTime, $lowestProcessingTime, $highestResponseSize,
                $lowestResponseSize, $totalResponseSize, $totalProcessingTime, $totalUsedCount);
            return true;
        } else {
            if ($user->createApiPerformanceLogEntry($userAccountType, $apiName, $averageResponseSize, $averageProcessingTime,
                $highestProcessingTime, $lowestProcessingTime, $highestResponseSize,
                $lowestResponseSize, $totalResponseSize, $totalProcessingTime, $yesterdayDate, $totalUsedCount)
            ) {
                return true;
            } else {
                return false;
            }
        }
    }

    private function checkIfUserAccountTypeAndApiNameExistsInApiPerformanceLog($userAccountType, $apiName, $yesterdayDate)
    {
        try {
            $stmt = $this->con->prepare("SELECT api_performance_log_id FROM api_performance_log 
            WHERE api_name = ? AND user_account_type = ? AND log_date = ?;");
            $stmt->bind_param("sss", $apiName, $userAccountType, $yesterdayDate);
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

    private function getApiPerformanceLogIdFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $stmt = $this->con->prepare("SELECT api_performance_log_id FROM api_performance_log 
            WHERE api_name = ? AND user_account_type = ?;");
            $stmt->bind_param("ss", $apiName, $userAccountType);
            if ($stmt->execute()) {
                $apiPerformanceLogId = null;
                $stmt->bind_result($apiPerformanceLogId);
                $stmt->fetch();
                $stmt->close();
                return $apiPerformanceLogId;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getHighestResponseSizeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT highest_response_size FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $highestResponseSize = null;
                $stmt->bind_result($highestResponseSize);
                $stmt->fetch();
                $stmt->close();
                return $highestResponseSize;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getLowestResponseSizeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lowest_response_size FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $lowestResponseSize = null;
                $stmt->bind_result($lowestResponseSize);
                $stmt->fetch();
                $stmt->close();
                return $lowestResponseSize;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getHighestProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT highest_processing_time FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $highestProcessingTime = null;
                $stmt->bind_result($highestProcessingTime);
                $stmt->fetch();
                $stmt->close();
                return $highestProcessingTime;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getLowestProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lowest_processing_time FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $lowestProcessingTime = null;
                $stmt->bind_result($lowestProcessingTime);
                $stmt->fetch();
                $stmt->close();
                return $lowestProcessingTime;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getUsedCountFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT used_count FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $usedCount = null;
                $stmt->bind_result($usedCount);
                $stmt->fetch();
                $stmt->close();
                return $usedCount;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getTotalResponseSizeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_response_size FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $totalResponseSize = null;
                $stmt->bind_result($totalResponseSize);
                $stmt->fetch();
                $stmt->close();
                return $totalResponseSize;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getTotalProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_processing_time FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $totalProcessingTime = null;
                $stmt->bind_result($totalProcessingTime);
                $stmt->fetch();
                $stmt->close();
                return $totalProcessingTime;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getAverageResponseSizeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT average_response_size FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $averageResponseSize = null;
                $stmt->bind_result($averageResponseSize);
                $stmt->fetch();
                $stmt->close();
                return $averageResponseSize;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getAverageProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId)
    {
        try {
            $stmt = $this->con->prepare("SELECT average_processing_time FROM api_performance_log 
            WHERE api_performance_log_id = ?;");
            $stmt->bind_param("i", $apiPerformanceLogId);
            if ($stmt->execute()) {
                $averageProcessingTime = null;
                $stmt->bind_result($averageProcessingTime);
                $stmt->fetch();
                $stmt->close();
                return $averageProcessingTime;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getUserHomeRectangleImageSetFromUserPrimeId($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_home_rectangle_image_set FROM prime_users 
            WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $userHomeRectangleImageSet = null;
                $stmt->bind_result($userHomeRectangleImageSet);
                $stmt->fetch();
                $stmt->close();
                return $userHomeRectangleImageSet;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function updateApiPerformanceLogEntry($apiPerformanceLogId, $averageResponseSize, $averageProcessingTime,
                                                  $highestProcessingTime, $lowestProcessingTime, $highestResponseSize,
                                                  $lowestResponseSize, $totalResponseSize, $totalProcessingTime,
                                                  $totalUsedCount)
    {
        try {
            $user = new user();

            $currentAverageResponseSize = $user->getAverageResponseSizeFromApiPerformanceLogId($apiPerformanceLogId);
            $currentAverageProcessingTime = $user->getAverageProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId);

            $currentHighestResponseSize = $user->getHighestResponseSizeFromApiPerformanceLogId($apiPerformanceLogId);
            $currentHighestProcessingTime = $user->getHighestProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId);

            $currentLowestResponseSize = $user->getLowestResponseSizeFromApiPerformanceLogId($apiPerformanceLogId);
            $currentLowestProcessingTime = $user->getLowestProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId);

            $currentTotalResponseSize = $user->getTotalResponseSizeFromApiPerformanceLogId($apiPerformanceLogId);
            $currentTotalProcessingTime = $user->getTotalProcessingTimeFromApiPerformanceLogId($apiPerformanceLogId);

            $currentUsedCount = $user->getUsedCountFromApiPerformanceLogId($apiPerformanceLogId);

            $averageResponseSize = ($averageResponseSize + $currentAverageResponseSize) / 2;
            $averageProcessingTime = ($averageProcessingTime + $currentAverageProcessingTime) / 2;

            $totalResponseSize = $totalResponseSize + $currentTotalResponseSize;
            $totalProcessingTime = $totalProcessingTime + $currentTotalProcessingTime;

            $totalUsedCount = $totalUsedCount + $currentUsedCount;

            if ($currentHighestResponseSize > $highestResponseSize) {
                $highestResponseSize = $currentHighestResponseSize;
            }

            if ($currentHighestProcessingTime > $highestProcessingTime) {
                $highestProcessingTime = $currentHighestProcessingTime;
            }

            if ($currentLowestResponseSize < $lowestResponseSize) {
                $lowestResponseSize = $currentLowestResponseSize;
            }

            if ($currentLowestProcessingTime < $lowestProcessingTime) {
                $lowestProcessingTime = $currentLowestProcessingTime;
            }

            $stmt = $this->con->prepare("UPDATE api_performance_log SET average_response_size = ? AND average_processing_time = ?
            AND date_modified = ? AND total_response_size = ? AND highest_response_size = ? AND lowest_response_size = ? 
            AND total_processing_time = ? AND highest_processing_time = ? AND lowest_processing_time = ? AND used_count = ?
            WHERE api_performance_log.api_performance_log_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("idsiiidddii", $averageResponseSize, $averageProcessingTime, $dateModified,
                $totalResponseSize, $highestResponseSize, $lowestResponseSize, $totalProcessingTime, $highestProcessingTime,
                $lowestProcessingTime, $totalUsedCount, $apiPerformanceLogId);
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

    private function createApiPerformanceLogEntry($userAccountType, $apiName, $averageResponseSize, $averageProcessingTime,
                                                  $highestProcessingTime, $lowestProcessingTime, $highestResponseSize,
                                                  $lowestResponseSize, $totalResponseSize, $totalProcessingTime, $yesterdayDate,
                                                  $totalUsedCount)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO api_performance_log (average_response_size, average_processing_time, 
            date_created, date_modified, api_name, user_account_type,log_date,
            highest_processing_time,lowest_processing_time,total_processing_time,
            highest_response_size,lowest_response_size,total_response_size,used_count
            ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("idsssssdddiiii", $averageResponseSize, $averageProcessingTime,
                $dateCreated, $dateCreated, $apiName, $userAccountType, $yesterdayDate,
                $highestProcessingTime, $lowestProcessingTime, $totalProcessingTime,
                $highestResponseSize, $lowestResponseSize, $totalResponseSize, $totalUsedCount);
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
            return 0;
        }
    }


    private function getAverageResponseSizeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $stmt = $this->con->prepare("SELECT average_response_size FROM api_performance_log 
            WHERE api_name = ? AND user_account_type = ?;");
            $stmt->bind_param("ss", $apiName, $userAccountType);
            if ($stmt->execute()) {
                $averageResponseSize = null;
                $stmt->bind_result($averageResponseSize);
                $stmt->fetch();
                $stmt->close();
                return $averageResponseSize;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getAverageProcessingTimeFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $stmt = $this->con->prepare("SELECT average_processing_time FROM api_performance_log 
            WHERE api_name = ? AND user_account_type = ?;");
            $stmt->bind_param("ss", $apiName, $userAccountType);
            if ($stmt->execute()) {
                $averageProcessingTime = null;
                $stmt->bind_result($averageProcessingTime);
                $stmt->fetch();
                $stmt->close();
                return $averageProcessingTime;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function removeNullValuesFromApiLogTable()
    {
        //
        $user = new user();
        //$dateModified = getServerTimeComplete();
        $queryListOfApi = "SELECT api_log_id FROM api_log WHERE is_prime IS NULL ORDER BY date_created DESC;";
        $resultListOfApi = mysqli_query($this->con, $queryListOfApi);
        while ($row = mysqli_fetch_array($resultListOfApi)) {
            $apiLogId = $row['api_log_id'];
            /*$user->setApiProcessingTimeFromApiLogId($apiLogId,1);
            $user->setApiResponseSizeFromApiLogId($apiLogId,1);
            $user->setDateModifiedFromApiLogId($apiLogId,$dateModified);*/
            $user->setIsPrimeValueFromApiLogId($apiLogId, 0);
        }
    }

    public function listOfHelp($isDeleted, $userAccountType)
    {
        try {
            $responseListOfHelp = array();
            $responseListOfHelpHeaders = array();

            if (strcasecmp($userAccountType, 'main') == 0) {
                $queryListOfHelpHeaders = "SELECT DISTINCT for_user_account_type FROM help ORDER BY parent ASC;";
                $resultListOfHelpHeaders = mysqli_query($this->con, $queryListOfHelpHeaders);
                while ($row = mysqli_fetch_array($resultListOfHelpHeaders)) {
                    $parent = $row['for_user_account_type'];
                    array_push($responseListOfHelpHeaders, array(
                        '1' => $parent
                    ));
                }

                $queryListOfHelp = "select help_id, video_link, title, description, youtube_id, 
                image_link, click_count, parent, for_user_account_type from help where is_deleted = $isDeleted 
                order by parent asc;";

                $resultListOfHelp = mysqli_query($this->con, $queryListOfHelp);
                while ($row = mysqli_fetch_array($resultListOfHelp)) {
                    array_push($responseListOfHelp, array(
                        '1' => $row['help_id'],
                        '2' => $row['video_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['youtube_id'],
                        '6' => $row['image_link'],
                        '7' => $row['click_count'],
                        '8' => $row['parent'],
                        '9' => $row['for_user_account_type']
                    ));
                }

                if (count($responseListOfHelp) > 0 ||
                    count($responseListOfHelpHeaders) > 0
                ) {
                    $json = array('1' => $responseListOfHelpHeaders,
                        '2' => $responseListOfHelp
                    );
                    return $json;
                } else {
                    return false;
                }
            } else {
                $queryListOfHelpHeaders = "SELECT DISTINCT parent FROM help ORDER BY parent ASC;";
                $resultListOfHelpHeaders = mysqli_query($this->con, $queryListOfHelpHeaders);
                while ($row = mysqli_fetch_array($resultListOfHelpHeaders)) {
                    $parent = $row['parent'];
                    array_push($responseListOfHelpHeaders, array(
                        '1' => $parent
                    ));
                }

                $queryListOfHelp = "select help_id, video_link, title, description, youtube_id, 
                image_link, click_count, parent, for_user_account_type from help where is_deleted = $isDeleted 
                and for_user_account_type = '$userAccountType' order by parent asc;";

                $resultListOfHelp = mysqli_query($this->con, $queryListOfHelp);
                while ($row = mysqli_fetch_array($resultListOfHelp)) {
                    array_push($responseListOfHelp, array(
                        '1' => $row['help_id'],
                        '2' => $row['video_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['youtube_id'],
                        '6' => $row['image_link'],
                        '7' => $row['click_count'],
                        '8' => $row['parent'],
                        '9' => $row['for_user_account_type']
                    ));
                }

                if (count($responseListOfHelp) > 0 ||
                    count($responseListOfHelpHeaders) > 0
                ) {
                    $json = array('1' => $responseListOfHelpHeaders,
                        '2' => $responseListOfHelp
                    );
                    return $json;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function helpClickCount($helpId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE help SET click_count = (click_count + 1),date_modified = ? 
                    WHERE help.help_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $helpId);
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

    public function updateUserStatusAndImages($firstName, $middleName, $lastName, $userStatus,
                                              $userProfileImage, $userRectangleImage, $userPrimeId)
    {
        try {
            if (strcasecmp($userProfileImage, '') == 0) {
                $userProfilePicSet = 0;
            } else {
                $userProfilePicSet = 1;
            }

            if (strcasecmp($userRectangleImage, '') == 0) {
                $userHomeRectangleImageSet = 0;
            } else {
                $userHomeRectangleImageSet = 1;
            }

            $stmt = $this->con->prepare("UPDATE prime_users SET user_status = ?,first_name = ?, middle_name = ?,
            last_name = ?, user_profile_pic_set = ?, user_home_square_image = ?, user_home_rectangle_image_set = ?,
            user_home_rectangle_image = ?,date_modified = ? WHERE prime_users.user_prime_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssssisissi", $userStatus, $firstName, $middleName, $lastName, $userProfilePicSet, $userProfileImage,
                $userHomeRectangleImageSet, $userRectangleImage, $dateModified, $userPrimeId);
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

    public function notifyMainUserOfPotentialClients($iterator)
    {
        try {
            /*Notifications*/
            $user = new user();
            $school = new school();
            $typeId = "potential_clients_found";

            $imageLink = "";

            $contentTitle = "Found " . $iterator . " potential clients - Potential Clients found";
            $contentText = "";

            $messageHasImage = 0;
            $messageImageLink = "";

            $sendSms = false;
            $smsText = "";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $isDeleted = 0;
            $queryListOfSchoolMain = "select user_prime_id, main_id, user_sub_account_type 
            from prime_main where is_deleted = $isDeleted 
            order by date_created;";
            $resultListOfSchoolMain = mysqli_query($this->con, $queryListOfSchoolMain);
            while ($row = mysqli_fetch_array($resultListOfSchoolMain)) {
                $mainUserPrimeId = $row['user_prime_id'];
                $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $mainUserAccountId = $row['main_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
                $userIsPrime = true;

                $this->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                    $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserUserId,
                    $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                    $mainUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyMainUserOfFailedTask($taskName,$dateCompleted)
    {
        try {
            /*Notifications*/
            $user = new user();
            $school = new school();
            $typeId = "failed_task";

            $imageLink = "";

            $dateCompleted = new DateTime($dateCompleted);
            $dateCompleted = $dateCompleted->format("jS F l, g:i A");

            $contentTitle = "Failed task - " . $taskName . " failed at ".$dateCompleted;
            $contentText = "";

            $messageHasImage = 0;
            $messageImageLink = "";

            $sendSms = true;
            $smsText = $contentTitle." - Sent from Aya app";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $isDeleted = 0;
            $queryListOfSchoolMain = "select user_prime_id, main_id, user_sub_account_type 
            from prime_main where is_deleted = $isDeleted 
            order by date_created;";
            $resultListOfSchoolMain = mysqli_query($this->con, $queryListOfSchoolMain);
            while ($row = mysqli_fetch_array($resultListOfSchoolMain)) {
                $mainUserPrimeId = $row['user_prime_id'];
                $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $mainUserAccountId = $row['main_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
                $userIsPrime = true;

                $this->sendMainUserNotificationSimple($typeId, $sendSms, $smsText,
                    $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserUserId,
                    $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                    $mainUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setUserAccountTypeFromApiLogId($apiLogId, $userAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE api_log SET user_account_type = ? WHERE api_log_id = ?;");
            $stmt->bind_param("si", $userAccountType, $apiLogId);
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

    public function setIsPrimeValueFromApiLogId($apiLogId, $isPrime)
    {
        try {
            $stmt = $this->con->prepare("UPDATE api_log SET is_prime = ?, date_modified = ? WHERE api_log.api_log_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPrime, $dateModified, $apiLogId);
            //Executing the statement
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

    private function calculateYesterdayTotalUsedCountFromUserAccountTypeAndApiName($userAccountType, $apiName)
    {
        try {
            $verificationSuccessful = 1;

            $todayDate = getTodayDate();

            $yesterdayDate = new DateTime($todayDate);
            $yesterdayDate->modify('-1 day');
            $yesterdayDate = $yesterdayDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $iterator = 0;

            $queryListOfUsers = "select api_log_id from api_log where user_account_type = '$userAccountType' 
            and verification_successful = $verificationSuccessful and api_name = '$apiName'
            and date_created < '$todayDate' and date_created > '$yesterdayDate' 
            order by date_created desc;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getApiParentNameFromApiName($apiName)
    {
        try {
            $apiParentName = "";
            $queryListOfUsers = "select parent from api_log where api_name = '$apiName' limit 1;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $apiParentName = $row['parent'];
            }
            return $apiParentName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addToStorageSizeFromUserId($size, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET storage_size = (storage_size + ?),
            date_modified = ? WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $size, $dateModified, $userId);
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

    public function addToApiSizeFromUserId($size, $userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET api_size = (api_size + ?),
            date_modified = ? WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $size, $dateModified, $userId);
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

    public function addToApiCallsFromUserId($userId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE users SET api_calls = (api_calls + 1),
            date_modified = ? WHERE users.user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $userId);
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

    public function getPdo(): PDO
    {
        if ($this->pdo_con instanceof PDO) {
            return $this->pdo_con;
        }
        $this->pdo_con = (new dbconnect())->pdoConnect();
        return $this->pdo_con;
    }

    public function authenticateBearerToken(string $rawToken): \Aya\Security\AuthenticatedSession
    {
        return $this->authContextService()->authenticateBearerToken($rawToken);
    }

    public function assertSchoolMembership(int $userId, int $schoolId): int
    {
        return $this->authContextService()->assertSchoolMember($userId, $schoolId);
    }

    public function assertRoleInSchool(int $primeId, int $schoolId, string $role): int
    {
        return $this->authContextService()->assertRoleInSchool($primeId, $schoolId, $role);
    }

    public function assertGuardianChildLink(int $primeId, int $schoolId, int $studentId): void
    {
        $this->authContextService()->assertGuardianChildLink($primeId, $schoolId, $studentId);
    }

    /**
     * @return array{school_div_id: int, school_id: int, school_class_id: int, div_name: string}
     */
    public function assertDivisionInSchool(int $schoolDivId, int $schoolId): array
    {
        return $this->authContextService()->assertDivisionInSchool($schoolDivId, $schoolId);
    }

    /**
     * @return array{student_id: int, school_id: int, school_class_id: int, school_div_id: int, full_name: string, roll_number: int|null}
     */
    public function assertStudentInSchool(int $studentId, int $schoolId): array
    {
        return $this->authContextService()->assertStudentInSchool($studentId, $schoolId);
    }

    private function authContextService(): \Aya\Security\AuthContextService
    {
        return new \Aya\Security\AuthContextService(
            $this->getPdo(),
            \Aya\Config\AppConfig::fromEnv()
        );
    }
}
