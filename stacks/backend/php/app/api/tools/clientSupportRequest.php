<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class clientSupportRequest
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'subscription.php';
        require_once 'school.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createClientSupportRequest($clientSupportTitle, $clientSupportDescription, $clientSupportRoom,
                                               $clientSupportHasImage, $clientSupportImageLink, $clientSupportUrgencyLevel, $messageFirebaseId,
                                               $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if (strcasecmp($userAccountType, 'guest') == 0) {
                $isPrime = 0;
                $userName = $user->getUserNameFromUserId($userId);
            }else{
                $isPrime = 1;
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            }

            $stmt = $this->con->prepare("INSERT INTO client_support (client_support_title, client_support_description, client_support_room,
            client_support_has_image, client_support_image_link,  client_support_urgency_level, user_account_type,
            client_support_is_closed,is_deleted,is_prime,last_message,total_message_count,
            client_support_date_created,client_support_date_modified,client_support_date_closed) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $clientSupportIsClosed = 0;
            $lastMessage = $userName . " - " . $clientSupportTitle . " : " . $clientSupportDescription;
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $totalMessagesCount = 1;

            $stmt->bind_param("sssisisiiisisss", $clientSupportTitle, $clientSupportDescription, $clientSupportRoom,
                $clientSupportHasImage, $clientSupportImageLink, $clientSupportUrgencyLevel, $userAccountType,
                $clientSupportIsClosed, $isDeleted, $isPrime, $lastMessage, $totalMessagesCount,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $clientSupportId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO client_support_users (client_support_id,user_id,is_prime,mute_by_user,is_creator,message_read_count,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?);");
                $muteByUser = 0;
                $isCreator = 1;
                $messageReadCount = 1;

                $stmt->bind_param("iiiiiiss", $clientSupportId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated,$dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $clientSupportUserId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO client_support_prime_users (client_support_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?);");
                    $stmt->bind_param("iiis", $clientSupportUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                }

                $stmt = $this->con->prepare("UPDATE client_support SET created_by_client_support_user_id = ?, closed_by_client_support_user_id = ? 
                WHERE client_support.client_support_id = ?;");
                $stmt->bind_param("iii", $clientSupportUserId, $clientSupportUserId, $clientSupportId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();

                $messageText = $clientSupportTitle . " - " . $clientSupportDescription;
                $messageType = "text";

                $stmt = $this->con->prepare("INSERT INTO client_support_messages (client_support_id,client_support_user_id,
                message_firebase_id,message_text,message_type,date_created) 
                VALUES (?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("iissss", $clientSupportId, $clientSupportUserId, $messageFirebaseId, $messageText, $messageType, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $stmt->close();
                }

                $this->notifyClientSupportUsersRequestCreated($clientSupportId,$clientSupportTitle, $clientSupportDescription,
                    $clientSupportHasImage, $clientSupportImageLink, 
                    $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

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

    public function userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if(is_bool($isPrime)){
                if($isPrime){
                    $tempIsPrime = 1;
                }else{
                    $tempIsPrime = 0;
                }
            }else{
                $tempIsPrime = $isPrime;
                if($isPrime > 0){
                    $isPrime = true;
                }else{
                    $isPrime = false;
                }
            }

            $stmt = $this->con->prepare("SELECT client_support_user_id FROM client_support_users WHERE client_support_id = ? AND user_id = ? AND is_prime = ?;");
            $stmt->bind_param("iii", $clientSupportId, $userId, $tempIsPrime);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    if ($isPrime) {
                        $stmt = $this->con->prepare("SELECT client_support_user_id FROM client_support_prime_users WHERE client_support_id = ? 
                        AND user_prime_id = ? AND user_account_id = ? AND user_sub_account_type = ?;");
                        $stmt->bind_param("iiis", $clientSupportId, $userPrimeId, $userAccountId, $userSubAccountType);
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
                    } else {
                        return true;
                    }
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

    public function getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if(is_bool($isPrime)){
                /*Do nothing*/
            }else{
                if($isPrime > 0){
                    $isPrime = true;
                }else{
                    $isPrime = false;
                }
            }

            if ($isPrime) {
                $stmt = $this->con->prepare("SELECT client_support_user_id FROM client_support_prime_users WHERE client_support_id = ? 
                AND user_prime_id = ? AND user_account_id = ? AND user_sub_account_type = ?;");
                $stmt->bind_param("iiis", $clientSupportId, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($stmt->execute()) {
                    $stmt->bind_result($clientSupportUserId);
                    $stmt->fetch();
                    $stmt->close();
                    return $clientSupportUserId;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                $isPrime = 0;
                $stmt = $this->con->prepare("SELECT client_support_user_id FROM client_support_users WHERE client_support_id = ? AND user_id = ? AND is_prime = ?;");
                $stmt->bind_param("iii", $clientSupportId, $userId, $isPrime);
                if ($stmt->execute()) {
                    $stmt->bind_result($clientSupportUserId);
                    $stmt->fetch();
                    $stmt->close();
                    return $clientSupportUserId;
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

    public function chatMessageSupportRequest($clientSupportId, $messageFirebaseId, $messageText,
                                              $messageType, $isPrime, $userId,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
            $userPrimeId, $userAccountId, $userSubAccountType)
        ) {
            $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            if($isPrime){
                $tempIsPrime = 1;
            }else{
                $tempIsPrime = 0;
            }
            $stmt = $this->con->prepare("INSERT INTO client_support_users (client_support_id,user_id,is_prime,mute_by_user,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
            $muteByUser = 0;
            $dateCreated = getServerTimeComplete();
            $isCreator = 0;
            $messageReadCount = $this->getTotalMessageReadCountFromClientSupportId($clientSupportId);

            $stmt->bind_param("iiiiiis", $clientSupportId, $userId, $tempIsPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated);

            $stmt->execute();
            $clientSupportUserId = mysqli_insert_id($this->con);
            $stmt->close();

            if ($isPrime) {
                $stmt = $this->con->prepare("INSERT INTO client_support_prime_users (client_support_id,client_support_user_id,user_prime_id,
                user_account_id,user_sub_account_type) VALUES (?,?,?,?,?);");
                $stmt->bind_param("iiiis",$clientSupportId, $clientSupportUserId, $userPrimeId, $userAccountId, $userSubAccountType);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if($stmt->execute()){
                    /*Do nothing*/
                }else{
                    /*Do nothing*/
                }
                $stmt->close();
            }
        }

        try {
            $stmt = $this->con->prepare("INSERT INTO client_support_messages (client_support_id,client_support_user_id,
            message_firebase_id,message_text,message_type,date_created) 
            VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iissss", $clientSupportId, $clientSupportUserId, $messageFirebaseId, $messageText, $messageType, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $stmt->close();

                $user = new user();
                $lastMessage = $user->getLastMessage($messageText, $messageType);
                if ($isPrime) {
                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $userName = $user->getUserNameFromUserId($userId);
                }
                $lastMessage = $userName . " - " . $lastMessage;
                $this->addTotalMessageCountClientSupportChat($clientSupportId, $lastMessage);
                $this->setMessageReadCountFromClientSupportUserId($clientSupportId, $clientSupportUserId);
                $this->iAmInThisClientSupportChat($clientSupportId, $userId,$isPrime,
                    $userPrimeId,$userAccountId,$userSubAccountType);
                $this->notifyClientSupportUsersNewMessage($clientSupportId, $clientSupportUserId, $messageText, $messageType,
                    $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function getUserPrimeIdClientSupportUserId($clientSupportUserId)
    {
        $stmt = $this->con->prepare("SELECT user_prime_id FROM client_support_prime_users WHERE client_support_user_id = ?;");
        $stmt->bind_param("i", $clientSupportUserId);
        if ($stmt->execute()) {
            $stmt->bind_result($userPrimeId);
            $stmt->fetch();
            $stmt->close();
            return $userPrimeId;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function getUserAccountIdClientSupportUserId($clientSupportUserId)
    {
        $stmt = $this->con->prepare("SELECT user_account_id FROM client_support_prime_users WHERE client_support_user_id = ?;");
        $stmt->bind_param("i", $clientSupportUserId);
        if ($stmt->execute()) {
            $stmt->bind_result($userAccountId);
            $stmt->fetch();
            $stmt->close();
            return $userAccountId;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function getUserSubAccountTypeClientSupportUserId($clientSupportUserId)
    {
        $stmt = $this->con->prepare("SELECT user_sub_account_type FROM client_support_prime_users WHERE client_support_user_id = ?;");
        $stmt->bind_param("i", $clientSupportUserId);
        if ($stmt->execute()) {
            $stmt->bind_result($userSubAccountType);
            $stmt->fetch();
            $stmt->close();
            return $userSubAccountType;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function getIsPrimeFromClientSupportUserId($clientSupportUserId)
    {
        $stmt = $this->con->prepare("SELECT is_prime FROM client_support_users WHERE client_support_user_id = ?;");
        $stmt->bind_param("i", $clientSupportUserId);
        if ($stmt->execute()) {
            $stmt->bind_result($isPrime);
            $stmt->fetch();
            $stmt->close();
            return $isPrime;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function getUserIdFromClientSupportUserId($clientSupportUserId)
    {
        $stmt = $this->con->prepare("SELECT user_id FROM client_support_users WHERE client_support_user_id = ?;");
        $stmt->bind_param("i", $clientSupportUserId);
        if ($stmt->execute()) {
            $stmt->bind_result($userId);
            $stmt->fetch();
            $stmt->close();
            return $userId;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function getMainClientSupportRequestList($type, $isPrime, $userId, $userPrimeId,
                                                    $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            if($isPrime){
                $isPrime = 1;
            }else{
                $isPrime = 0;
            }

            $isDeleted = 0;
            $closedSupportRequest = 1;
            $openSupportRequest = 0;
            $rocket = strtolower($type);
            
            switch($rocket) {
                case "student": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'student' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'student' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "teacher": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'teacher' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'teacher' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "staff": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'staff' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'staff' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "principal": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'principal' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'principal' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "schooladmin": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'schooladmin' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'schooladmin' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "exstudent": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'exstudent' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'exstudent' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "guardian": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'guardian' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'guardian' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "main": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'main' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'main' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "trustee": {
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'trustee' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'trustee' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                case "guest":{
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'guest' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'guest' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;

                default:{
                    $queryListOfOpenClientSupportRequest = "select client_support_id, created_by_client_support_user_id, client_support_title, client_support_description,
                    client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, client_support_is_closed,
                    client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'guest' 
                    and client_support_is_closed = $openSupportRequest order by client_support_date_created desc, client_support_urgency_level desc;";

                    $queryListOfClosedClientSupportRequest = "select client_support_id, created_by_client_support_user_id, closed_by_client_support_user_id, client_support_title,
                    client_support_description, client_support_room, last_message, client_support_has_image, client_support_image_link, client_support_urgency_level, 
                    client_support_is_closed, client_support_date_created, client_support_date_closed from client_support where is_deleted = $isDeleted and user_account_type = 'guest' 
                    and client_support_is_closed = $closedSupportRequest order by client_support_date_created desc, client_support_urgency_level desc limit 50;";
                }break;
            }

            $resultListOfOpenClientSupportRequest = mysqli_query($this->con, $queryListOfOpenClientSupportRequest);
            $resultListOfClosedClientSupportRequest = mysqli_query($this->con, $queryListOfClosedClientSupportRequest);

            $responseListOfClientSupportRequest = array();

            while ($row = mysqli_fetch_array($resultListOfOpenClientSupportRequest)) {
                $clientSupportId = $row['client_support_id'];
                $isPrimeCreatedByClientSupportUser = $this->getIsPrimeFromClientSupportUserId($row['created_by_client_support_user_id']);
                if ($isPrimeCreatedByClientSupportUser > 0) {
                    $userPrimeIdCreatedByClientSupportUser = $this->getUserPrimeIdClientSupportUserId($row['created_by_client_support_user_id']);
                    $userAccountIdCreatedByClientSupportUser = $this->getUserAccountIdClientSupportUserId($row['created_by_client_support_user_id']);
                    $userSubAccountTypeCreatedByClientSupportUser = $this->getUserSubAccountTypeClientSupportUserId($row['created_by_client_support_user_id']);

                    $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeIdCreatedByClientSupportUser);
                    $schoolName = $school->getPrimeSchoolTitle($schoolId);

                    $userIdCreatedByClientSupportUser = $user->getUserIdFromPrimeId($userPrimeIdCreatedByClientSupportUser);
                    $isOnline = $user->getUserOnlineFromUserId($userIdCreatedByClientSupportUser);

                    $createdByUserName = $user->getOfficialUserName($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserHasPic = $user->getOfficialUserHasPic($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserPic = $user->getOfficialUserPic($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserAbb = $user->getOfficialUserAbb($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);

                } else {
                    $userIdCreatedByClientSupportUser = $this->getUserIdFromClientSupportUserId($row['created_by_client_support_user_id']);
                    $isOnline = $user->getUserOnlineFromUserId($userIdCreatedByClientSupportUser);
                    $schoolId = 0;
                    $schoolName = "";
                    $createdByUserName = $user->getUserNameFromUserId($userIdCreatedByClientSupportUser);
                    $createdByUserHasPic = 1;
                    $createdByUserPic = $user->getGoogleProfilePicFromUserId($userIdCreatedByClientSupportUser);
                    $createdByUserAbb = "NAA";
                    $userSubAccountTypeCreatedByClientSupportUser = "Guest";
                }

                if ($this->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $totalMessageCount = $this->getTotalMessageCountFromClientSupportId($clientSupportId);
                    $messagesReadCount = $this->getMessageReadCountFromClientSupportUserId($clientSupportUserId);
                    $unReadMessagesCount = $totalMessageCount - $messagesReadCount;
                }else{
                    $unReadMessagesCount = 0;
                }

                array_push($responseListOfClientSupportRequest, array(
                    '1' => $clientSupportId,
                    '2' => $row['client_support_title'],
                    '3' => $row['client_support_description'],
                    '4' => $row['client_support_room'],
                    '5' => $unReadMessagesCount,
                    '6' => $row['last_message'],
                    '7' => $row['client_support_has_image'],
                    '8' => $row['client_support_image_link'],
                    '9' => $row['client_support_urgency_level'],
                    'a' => $row['client_support_is_closed'],
                    'b' => getTimeAgo($row['client_support_date_created']),
                    'c' => getTimeAgo($row['client_support_date_closed']),
                    'd' => $createdByUserName,
                    'e' => $userSubAccountTypeCreatedByClientSupportUser,
                    'f' => $createdByUserAbb,
                    'g' => $createdByUserHasPic,
                    'h' => $createdByUserPic,
                    'i' => $isOnline,
                    'j' => $schoolName,
                    'z' => $schoolId
                ));
            }

            while ($row = mysqli_fetch_array($resultListOfClosedClientSupportRequest)) {
                $clientSupportId = $row['client_support_id'];

                $isPrimeCreatedByClientSupportUser = $this->getIsPrimeFromClientSupportUserId($row['created_by_client_support_user_id']);
                if ($isPrimeCreatedByClientSupportUser > 0) {
                    $userPrimeIdCreatedByClientSupportUser = $this->getUserPrimeIdClientSupportUserId($row['created_by_client_support_user_id']);
                    $userAccountIdCreatedByClientSupportUser = $this->getUserAccountIdClientSupportUserId($row['created_by_client_support_user_id']);
                    $userSubAccountTypeCreatedByClientSupportUser = $this->getUserSubAccountTypeClientSupportUserId($row['created_by_client_support_user_id']);

                    $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeIdCreatedByClientSupportUser);
                    $schoolName = $school->getPrimeSchoolTitle($schoolId);

                    $createdByUserName = $user->getOfficialUserName($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserHasPic = $user->getOfficialUserHasPic($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserPic = $user->getOfficialUserPic($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserAbb = $user->getOfficialUserAbb($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);

                    $userIdCreatedByClientSupportUser = $user->getUserIdFromPrimeId($userPrimeIdCreatedByClientSupportUser);
                    $isOnline = $user->getUserOnlineFromUserId($userIdCreatedByClientSupportUser);

                } else {
                    $userIdCreatedByClientSupportUser = $this->getUserIdFromClientSupportUserId($row['created_by_client_support_user_id']);
                    $isOnline = $user->getUserOnlineFromUserId($userIdCreatedByClientSupportUser);
                    $schoolId = 0;
                    $schoolName = "";
                    $createdByUserName = $user->getUserNameFromUserId($userIdCreatedByClientSupportUser);
                    $createdByUserHasPic = 1;
                    $createdByUserPic = $user->getGoogleProfilePicFromUserId($userIdCreatedByClientSupportUser);
                    $createdByUserAbb = "NAA";
                    $userSubAccountTypeCreatedByClientSupportUser = "Guest";
                }

                $isPrimeClosedByClientSupportUser = $this->getIsPrimeFromClientSupportUserId($row['closed_by_client_support_user_id']);
                if ($isPrimeClosedByClientSupportUser > 0) {
                    $userPrimeIdClosedByClientSupportUser = $this->getUserPrimeIdClientSupportUserId($row['closed_by_client_support_user_id']);
                    $userAccountIdClosedByClientSupportUser = $this->getUserAccountIdClientSupportUserId($row['closed_by_client_support_user_id']);
                    $userSubAccountTypeClosedByClientSupportUser = $this->getUserSubAccountTypeClientSupportUserId($row['closed_by_client_support_user_id']);

                    $closedByUserName = $user->getOfficialUserName($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                    $closedByUserHasPic = $user->getOfficialUserHasPic($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                    $closedByUserPic = $user->getOfficialUserPic($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                    $closedByUserAbb = $user->getOfficialUserAbb($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);

                } else {
                    $userIdClosedByClientSupportUser = $this->getUserIdFromClientSupportUserId($row['closed_by_client_support_user_id']);
                    $closedByUserName = $user->getUserNameFromUserId($userIdClosedByClientSupportUser);
                    $closedByUserHasPic = 1;
                    $closedByUserPic = $user->getGoogleProfilePicFromUserId($userIdClosedByClientSupportUser);
                    $closedByUserAbb = "NAA";
                    $userSubAccountTypeClosedByClientSupportUser = "Guest";
                }

                if ($this->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $totalMessageCount = $this->getTotalMessageCountFromClientSupportId($clientSupportId);
                    $messagesReadCount = $this->getMessageReadCountFromClientSupportUserId($clientSupportUserId);
                    $unReadMessagesCount = $totalMessageCount - $messagesReadCount;
                }else{
                    $unReadMessagesCount = 0;
                }

                array_push($responseListOfClientSupportRequest, array(
                    '1' => $clientSupportId,
                    '2' => $row['client_support_title'],
                    '3' => $row['client_support_description'],
                    '4' => $row['client_support_room'],
                    '5' => $unReadMessagesCount,
                    '6' => $row['last_message'],
                    '7' => $row['client_support_has_image'],
                    '8' => $row['client_support_image_link'],
                    '9' => $row['client_support_urgency_level'],
                    'a' => $row['client_support_is_closed'],
                    'b' => getTimeAgo($row['client_support_date_created']),
                    'c' => getTimeAgo($row['client_support_date_closed']),
                    'd' => $createdByUserName,
                    'e' => $userSubAccountTypeCreatedByClientSupportUser,
                    'f' => $createdByUserAbb,
                    'g' => $createdByUserHasPic,
                    'h' => $createdByUserPic,
                    'i' => $isOnline,
                    'j' => $schoolName,
                    'k' => $closedByUserName,
                    'l' => $userSubAccountTypeClosedByClientSupportUser,
                    'm' => $closedByUserAbb,
                    'n' => $closedByUserHasPic,
                    'o' => $closedByUserPic,
                    'z' => $schoolId
                ));
            }

            if (isset($responseListOfClientSupportRequest)) {
                return $responseListOfClientSupportRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function closeClientSupportRequest($clientSupportId, $clientSupportIsClosed, $userId, $isPrime,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE client_support SET
            client_support_is_closed = ?,client_support_date_modified = ? 
            WHERE client_support.client_support_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $clientSupportIsClosed, $dateModified, $clientSupportId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();

                if ($clientSupportIsClosed > 0) {
                    /// inform support request is closed ... notify all users in client support users table
                    // check if user exists
                    if ($this->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        if(is_bool($isPrime)){
                            if($isPrime){
                                $isPrime = 1;
                            }else{
                                $isPrime = 0;
                            }
                        }

                        $stmt = $this->con->prepare("INSERT INTO client_support_users (client_support_id,user_id,is_prime,mute_by_user,date_created) 
                        VALUES (?,?,?,?,?);");
                        $muteByUser = 0;
                        $dateCreated = getServerTimeComplete();
                        $stmt->bind_param("iiiis", $clientSupportId, $userId, $isPrime, $muteByUser, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                        $stmt->execute();
                        $clientSupportUserId = mysqli_insert_id($this->con);
                        $stmt->close();

                        if ($isPrime > 0) {
                            $stmt = $this->con->prepare("INSERT INTO client_support_prime_users (client_support_id,client_support_user_id,user_prime_id,
                            user_account_id,user_sub_account_type) 
                            VALUES (?,?,?,?,?);");
                            $stmt->bind_param("iiiis",$clientSupportId, $clientSupportUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                            $stmt->execute();
                            $stmt->close();
                        }
                    }

                    $dateModified = getServerTimeComplete();

                    $stmt = $this->con->prepare("UPDATE client_support SET closed_by_client_support_user_id = ?,client_support_date_modified = ?,
                    client_support_date_closed = ? WHERE client_support.client_support_id = ?;");
                    $stmt->bind_param("issi", $clientSupportUserId, $dateModified, $dateModified, $clientSupportId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();

                    /* Notify client support users request is closed*/
                    $this->notifyClientSupportUsersRequestIsClosed($clientSupportId, $clientSupportUserId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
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

    private function notifyClientSupportUsersRequestIsClosed($clientSupportId, $clientSupportUserId, $userId, $isPrime,
                                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $clientSupportRequestTitle = $this->getTitleFromClientSupportId($clientSupportId);
        $clientSupportRequestDescription = $this->getDescriptionFromClientSupportId($clientSupportId);
        $clientSupportRequestHasImage = $this->getHasImageFromClientSupportId($clientSupportId);
        $clientSupportRequestImageLink = $this->getImageLinkFromClientSupportId($clientSupportId);

        $user = new user();
        if ($isPrime > 0) {
            $closedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $closedByUserHasPic = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            if ($closedByUserHasPic > 0) {
                $closedByUserPicLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $closedByUserPicLink = "";
            }
        } else {
            $closedByUserName = $user->getUserNameFromUserId($userId);
            $closedByUserHasPic = 1;
            $closedByUserPicLink = $user->getGoogleProfilePicFromUserId($userId);
        }

        $queryListOfClientSupportUsers = "select client_support_user_id, user_id, is_prime from client_support_users 
        where client_support_id = $clientSupportId;";
        $resultListOfClientSupportUsers = mysqli_query($this->con, $queryListOfClientSupportUsers);
        while ($row = mysqli_fetch_array($resultListOfClientSupportUsers)) {
            $currentClientSupportUserId = $row['client_support_user_id'];
            if ($clientSupportUserId == $currentClientSupportUserId) {
                /* Do nothing */
            } else {
                $currentUserId = $row['user_id'];
                $currentIsPrime = $row['is_prime'];
                if ($currentIsPrime > 0) {
                    $currentUserPrimeId = $this->getUserPrimeIdClientSupportUserId($currentClientSupportUserId);
                    $currentUserAccountId = $this->getUserAccountIdClientSupportUserId($currentClientSupportUserId);
                    $currentUserSubAccountType = $this->getUserSubAccountTypeClientSupportUserId($currentClientSupportUserId);
                } else {
                    $currentUserPrimeId = 0;
                    $currentUserAccountId = 0;
                    $currentUserSubAccountType = "";
                }

                $contentTitle = "Support request closed." . "Title - " . $clientSupportRequestTitle . " By - " . $closedByUserName;
                $contentText = "Title - " . $clientSupportRequestTitle . "\n Description - " . $clientSupportRequestDescription;
                if ($closedByUserHasPic > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $closedByUserPicLink;
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $this->sendNotificationSupportRequestClosed($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                    $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                    $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
            }
        }
    }

    private function notifyClientSupportUsersNewMessage($clientSupportId, $clientSupportUserId, $messageText, $messageType, $isPrime,
                                                        $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $activitySubTag = "client_support_id_" . $clientSupportId;
        $clientSupportRequestTitle = $this->getTitleFromClientSupportId($clientSupportId);
        if(is_bool($isPrime)){
            if($isPrime){
                $isPrime = 1;
            }else{
                $isPrime = 0;
            }
        }

        if ($isPrime > 0) {
            $messageByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $messageByUserHasPic = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            if ($messageByUserHasPic > 0) {
                $messageByUserPicLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $messageByUserPicLink = "";
            }
        } else {
            $messageByUserName = $user->getUserNameFromUserId($userId);
            $messageByUserHasPic = 1;
            $messageByUserPicLink = $user->getGoogleProfilePicFromUserId($userId);
        }

        $queryListOfClientSupportUsers = "select client_support_user_id, user_id, is_prime from client_support_users
        where client_support_id = $clientSupportId;";
        $resultListOfClientSupportUsers = mysqli_query($this->con, $queryListOfClientSupportUsers);
        while ($row = mysqli_fetch_array($resultListOfClientSupportUsers)) {
            $currentClientSupportUserId = $row['client_support_user_id'];
            if ($clientSupportUserId == $currentClientSupportUserId) {
                /* Do nothing */
            } else {
                $currentUserId = $row['user_id'];
                $currentIsPrime = $row['is_prime'];
                if ($currentIsPrime > 0) {
                    $currentUserPrimeId = $this->getUserPrimeIdClientSupportUserId($currentClientSupportUserId);
                    $currentUserAccountId = $this->getUserAccountIdClientSupportUserId($currentClientSupportUserId);
                    $currentUserSubAccountType = $this->getUserSubAccountTypeClientSupportUserId($currentClientSupportUserId);
                } else {
                    $currentUserPrimeId = 0;
                    $currentUserAccountId = 0;
                    $currentUserSubAccountType = "Guest";
                }

                if ($messageByUserHasPic > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $messageByUserPicLink;
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }
                if (strcasecmp($messageType, 'text') == 0) {
                    $contentTitle = "New message in - " . $clientSupportRequestTitle;
                    $contentText = $messageByUserName . " - " . $messageText;
                    $clientSupportRequestHasImage = 0;
                    $clientSupportRequestImageLink = "";
                } else {
                    $contentTitle = "New image in - " . $clientSupportRequestTitle;
                    $contentText = $messageByUserName . " posted an image";
                    $clientSupportRequestHasImage = 1;
                    $clientSupportRequestImageLink = $messageText;
                }

                $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($currentUserId);

                if ($user->isUserOnline($currentUserId)) {
                    if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                        /*Do nothing*/
                    } else {
                        $this->sendNotificationSupportRequestNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                            $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
                    }
                } else {
                    $this->sendNotificationSupportRequestNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                        $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
                }
            }
        }
    }

    private function notifyClientSupportUsersRequestCreated($clientSupportId,$clientSupportTitle, $clientSupportDescription,
                                                            $clientSupportHasImage, $clientSupportImageLink,
                                                            $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $clientSupportRequestTitle = $clientSupportTitle;
        $clientSupportRequestDescription = $clientSupportDescription;
        $clientSupportRequestHasImage = $clientSupportHasImage;
        $clientSupportRequestImageLink = $clientSupportImageLink;

        $user = new user();
        $subscription = new subscription();
        if ($isPrime > 0) {
            $createdByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $createdByUserHasPic = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $hasHandler = true;
            $handlerMainId = $subscription->getHandlerMainIdFromSubscriptionClientId($subscriptionClientId);
            if ($createdByUserHasPic > 0) {
                $createdByUserPicLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $createdByUserPicLink = "";
            }
        } else {
            $createdByUserName = $user->getUserNameFromUserId($userId);
            $createdByUserHasPic = 1;
            $createdByUserPicLink = $user->getGoogleProfilePicFromUserId($userId);
            $hasHandler = false;
            $handlerMainId = 0;
        }

        $isDeleted = 0;
        $queryListOfPrimeMainUsers = "select main_id, user_prime_id, user_sub_account_type from prime_main
        where is_deleted = $isDeleted;";
        $resultListOfPrimeMainUsers = mysqli_query($this->con, $queryListOfPrimeMainUsers);
        while ($row = mysqli_fetch_array($resultListOfPrimeMainUsers)) {
            $currentUserAccountId = $row['main_id'];
            $currentUserPrimeId = $row['user_prime_id'];
            $currentUserSubAccountType = $row['user_sub_account_type'];
            $currentUserId = $user->getUserIdFromPrimeId($currentUserPrimeId);
            $currentIsPrime = 1;

            if ($hasHandler) {
                if ($handlerMainId == $currentUserAccountId) {
                    $contentTitle = "Your account - New support request opened." . "Title - " . $clientSupportRequestTitle . " By - " . $createdByUserName;
                } else {
                    $contentTitle = "New support request opened." . "Title - " . $clientSupportRequestTitle . " By - " . $createdByUserName;
                }
            } else {
                $contentTitle = "New guest support request opened." . "Title - " . $clientSupportRequestTitle . " By - " . $createdByUserName;
            }

            $contentText = "Title - " . $clientSupportRequestTitle . "\n Description - " . $clientSupportRequestDescription;
            if ($createdByUserHasPic > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $createdByUserPicLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendNotificationSupportRequestOpened($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
        }
    }

    public function getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();

            $queryListOfClientSupportRequest = "select client_support_id from client_support_prime_users 
            where user_prime_id = $userPrimeId and user_sub_account_type = $userSubAccountType and user_account_id = $userAccountId;";

            $resultListOfClientSupportRequest = mysqli_query($this->con, $queryListOfClientSupportRequest);

            $responseListOfClientSupportRequest = array();

            while ($row = mysqli_fetch_array($resultListOfClientSupportRequest)) {

                $clientSupportId = $row['client_support_id'];
                if ($this->getClientSupportIsDeletedFromClientSupportId($clientSupportId) > 0) {
                    /* Do nothing */
                } else {
                    $userPrimeIdCreatedByClientSupportUser = $userPrimeId;
                    $userAccountIdCreatedByClientSupportUser = $userAccountId;
                    $userSubAccountTypeCreatedByClientSupportUser = $userSubAccountType;
                    $createdByUserName = $user->getOfficialUserName($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserHasPic = $user->getOfficialUserHasPic($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserPic = $user->getOfficialUserPic($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);
                    $createdByUserAbb = $user->getOfficialUserAbb($userPrimeIdCreatedByClientSupportUser, $userAccountIdCreatedByClientSupportUser, $userSubAccountTypeCreatedByClientSupportUser);

                    $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeIdCreatedByClientSupportUser);

                    $clientSupportTitle = $this->getTitleFromClientSupportId($clientSupportId);
                    $clientSupportDescription = $this->getDescriptionFromClientSupportId($clientSupportId);
                    $clientSupportRoom = $this->getRoomFromClientSupportId($clientSupportId);
                    $clientSupportHasImage = $this->getHasImageFromClientSupportId($clientSupportId);
                    $clientSupportImageLink = $this->getImageLinkFromClientSupportId($clientSupportId);
                    $clientSupportUrgencyLevel = $this->getUrgencyLevelFromClientSupportId($clientSupportId);
                    $clientSupportSupportIsClosed = $this->getClientSupportIsClosedFromClientSupportId($clientSupportId);
                    $clientSupportDateCreated = $this->getDateCreatedFromClientSupportId($clientSupportId);

                    $clientSupportLastMessage = $this->getLastMessageFromClientSupportId($clientSupportId);

                    if ($this->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $totalMessageCount = $this->getTotalMessageCountFromClientSupportId($clientSupportId);
                        $messagesReadCount = $this->getMessageReadCountFromClientSupportUserId($clientSupportUserId);
                        $unReadMessagesCount = $totalMessageCount - $messagesReadCount;
                    }else{
                        $unReadMessagesCount = 0;
                    }

                    $schoolName = "";
                    $isOnline = 0;

                    if ($clientSupportSupportIsClosed > 0) {
                        $closedByClientSupportUserId = $this->getClosedByClientSupportUserIdFromClientSupportId($clientSupportId);
                        $isPrimeClosedByClientSupportUser = $this->getIsPrimeFromClientSupportUserId($closedByClientSupportUserId);

                        if ($isPrimeClosedByClientSupportUser > 0) {
                            $userPrimeIdClosedByClientSupportUser = $this->getUserPrimeIdClientSupportUserId($closedByClientSupportUserId);
                            $userAccountIdClosedByClientSupportUser = $this->getUserAccountIdClientSupportUserId($closedByClientSupportUserId);
                            $userSubAccountTypeClosedByClientSupportUser = $this->getUserSubAccountTypeClientSupportUserId($closedByClientSupportUserId);

                            $closedByUserName = $user->getOfficialUserName($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                            $closedByUserHasPic = $user->getOfficialUserHasPic($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                            $closedByUserPic = $user->getOfficialUserPic($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                            $closedByUserAbb = $user->getOfficialUserAbb($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                        } else {
                            $userIdClosedByClientSupportUser = $this->getUserIdFromClientSupportUserId($closedByClientSupportUserId);
                            $closedByUserName = $user->getUserNameFromUserId($userIdClosedByClientSupportUser);
                            $closedByUserHasPic = 1;
                            $closedByUserPic = $user->getGoogleProfilePicFromUserId($userIdClosedByClientSupportUser);
                            $closedByUserAbb = "NAA";
                            $userSubAccountTypeClosedByClientSupportUser = "Guest";
                        }

                        $clientSupportDateClosed = $this->getDateClosedFromClientSupportId($clientSupportId);

                        array_push($responseListOfClientSupportRequest, array(
                            '1' => $clientSupportId,
                            '2' => $clientSupportTitle,
                            '3' => $clientSupportDescription,
                            '4' => $clientSupportRoom,
                            '5' => $unReadMessagesCount,
                            '6' => $clientSupportLastMessage,
                            '7' => $clientSupportHasImage,
                            '8' => $clientSupportImageLink,
                            '9' => $clientSupportUrgencyLevel,
                            'a' => $clientSupportSupportIsClosed,
                            'b' => getTimeAgo($clientSupportDateCreated),
                            'c' => getTimeAgo($clientSupportDateClosed),
                            'd' => $createdByUserName,
                            'e' => $userSubAccountTypeCreatedByClientSupportUser,
                            'f' => $createdByUserAbb,
                            'g' => $createdByUserHasPic,
                            'h' => $createdByUserPic,
                            'i' => $isOnline,
                            'j' => $schoolName,
                            'k' => $closedByUserName,
                            'l' => $userSubAccountTypeClosedByClientSupportUser,
                            'm' => $closedByUserAbb,
                            'n' => $closedByUserHasPic,
                            'o' => $closedByUserPic,
                            'z' => $schoolId
                        ));
                    } else {
                        array_push($responseListOfClientSupportRequest, array(
                            '1' => $clientSupportId,
                            '2' => $clientSupportTitle,
                            '3' => $clientSupportDescription,
                            '4' => $clientSupportRoom,
                            '5' => $unReadMessagesCount,
                            '6' => $clientSupportLastMessage,
                            '7' => $clientSupportHasImage,
                            '8' => $clientSupportImageLink,
                            '9' => $clientSupportUrgencyLevel,
                            'a' => $clientSupportSupportIsClosed,
                            'b' => getTimeAgo($clientSupportDateCreated),
                            'c' => getTimeAgo($clientSupportDateCreated),
                            'd' => $createdByUserName,
                            'e' => $userSubAccountTypeCreatedByClientSupportUser,
                            'f' => $createdByUserAbb,
                            'g' => $createdByUserHasPic,
                            'h' => $createdByUserPic,
                            'i' => $isOnline,
                            'j' => $schoolName,
                            'z' => $schoolId
                        ));
                    }
                }
            }

            if (isset($responseListOfClientSupportRequest)) {
                return $responseListOfClientSupportRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestClientSupportRequestList($userId, $isPrime, $userPrimeId,
                                                     $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $isPrime = 0;

            $queryListOfClientSupportRequest = "select client_support_id from client_support_users where user_id = $userId and is_prime = $isPrime;";
            $resultListOfClientSupportRequest = mysqli_query($this->con, $queryListOfClientSupportRequest);
            $responseListOfClientSupportRequest = array();

            while ($row = mysqli_fetch_array($resultListOfClientSupportRequest)) {
                $clientSupportId = $row['client_support_id'];
                if ($this->getClientSupportIsDeletedFromClientSupportId($clientSupportId) > 0) {
                    /* Do nothing */
                } else {
                    $userIdCreatedByClientSupportUser = $userId;
                    $createdByUserName = $user->getUserNameFromUserId($userIdCreatedByClientSupportUser);
                    $createdByUserHasPic = 1;
                    $createdByUserPic = $user->getGoogleProfilePicFromUserId($userIdCreatedByClientSupportUser);
                    $createdByUserAbb = "NAA";
                    $userSubAccountTypeCreatedByClientSupportUser = "Guest";
                    $schoolId = 0;

                    $clientSupportTitle = $this->getTitleFromClientSupportId($clientSupportId);
                    $clientSupportDescription = $this->getDescriptionFromClientSupportId($clientSupportId);
                    $clientSupportRoom = $this->getRoomFromClientSupportId($clientSupportId);
                    $clientSupportHasImage = $this->getHasImageFromClientSupportId($clientSupportId);
                    $clientSupportImageLink = $this->getImageLinkFromClientSupportId($clientSupportId);
                    $clientSupportUrgencyLevel = $this->getUrgencyLevelFromClientSupportId($clientSupportId);
                    $clientSupportSupportIsClosed = $this->getClientSupportIsClosedFromClientSupportId($clientSupportId);
                    $clientSupportDateCreated = $this->getDateCreatedFromClientSupportId($clientSupportId);

                    $clientSupportLastMessage = $this->getLastMessageFromClientSupportId($clientSupportId);

                    if($isPrime > 0){
                        $isPrime = true;
                    }else{
                        $isPrime = false;
                    }

                    if ($this->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $totalMessageCount = $this->getTotalMessageCountFromClientSupportId($clientSupportId);
                        $messagesReadCount = $this->getMessageReadCountFromClientSupportUserId($clientSupportUserId);
                        $unReadMessagesCount = $totalMessageCount - $messagesReadCount;
                    }else{
                        $unReadMessagesCount = 0;
                    }

                    $schoolName = "";
                    $isOnline = 0;

                    if ($clientSupportSupportIsClosed > 0) {
                        $closedByClientSupportUserId = $this->getClosedByClientSupportUserIdFromClientSupportId($clientSupportId);
                        $isPrimeClosedByClientSupportUser = $this->getIsPrimeFromClientSupportUserId($closedByClientSupportUserId);

                        if ($isPrimeClosedByClientSupportUser > 0) {
                            $userPrimeIdClosedByClientSupportUser = $this->getUserPrimeIdClientSupportUserId($closedByClientSupportUserId);
                            $userAccountIdClosedByClientSupportUser = $this->getUserAccountIdClientSupportUserId($closedByClientSupportUserId);
                            $userSubAccountTypeClosedByClientSupportUser = $this->getUserSubAccountTypeClientSupportUserId($closedByClientSupportUserId);

                            $closedByUserName = $user->getOfficialUserName($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                            $closedByUserHasPic = $user->getOfficialUserHasPic($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                            $closedByUserPic = $user->getOfficialUserPic($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                            $closedByUserAbb = $user->getOfficialUserAbb($userPrimeIdClosedByClientSupportUser, $userAccountIdClosedByClientSupportUser, $userSubAccountTypeClosedByClientSupportUser);
                        } else {
                            $userIdClosedByClientSupportUser = $this->getUserIdFromClientSupportUserId($closedByClientSupportUserId);
                            $closedByUserName = $user->getUserNameFromUserId($userIdClosedByClientSupportUser);
                            $closedByUserHasPic = 1;
                            $closedByUserPic = $user->getGoogleProfilePicFromUserId($userIdClosedByClientSupportUser);
                            $closedByUserAbb = "NAA";
                            $userSubAccountTypeClosedByClientSupportUser = "Guest";
                        }

                        $clientSupportDateClosed = $this->getDateClosedFromClientSupportId($clientSupportId);
                    } else {
                        $clientSupportDateClosed = "";
                        $closedByUserName = "";
                        $userSubAccountTypeClosedByClientSupportUser = "";
                        $closedByUserAbb = "";
                        $closedByUserHasPic = 1;
                        $closedByUserPic = "";
                    }

                    if($clientSupportSupportIsClosed == 1){
                        array_push($responseListOfClientSupportRequest, array(
                            '1' => $clientSupportId,
                            '2' => $clientSupportTitle,
                            '3' => $clientSupportDescription,
                            '4' => $clientSupportRoom,
                            '5' => $unReadMessagesCount,
                            '6' => $clientSupportLastMessage,
                            '7' => $clientSupportHasImage,
                            '8' => $clientSupportImageLink,
                            '9' => $clientSupportUrgencyLevel,
                            'a' => $clientSupportSupportIsClosed,
                            'b' => getTimeAgo($clientSupportDateCreated),
                            'c' => getTimeAgo($clientSupportDateClosed),
                            'd' => $createdByUserName,
                            'e' => $userSubAccountTypeCreatedByClientSupportUser,
                            'f' => $createdByUserAbb,
                            'g' => $createdByUserHasPic,
                            'h' => $createdByUserPic,
                            'i' => $isOnline,
                            'j' => $schoolName,
                            'k' => $closedByUserName,
                            'l' => $userSubAccountTypeClosedByClientSupportUser,
                            'm' => $closedByUserAbb,
                            'n' => $closedByUserHasPic,
                            'o' => $closedByUserPic,
                            'z' => $schoolId
                        ));
                    }else {
                        array_push($responseListOfClientSupportRequest, array(
                            '1' => $clientSupportId,
                            '2' => $clientSupportTitle,
                            '3' => $clientSupportDescription,
                            '4' => $clientSupportRoom,
                            '5' => $unReadMessagesCount,
                            '6' => $clientSupportLastMessage,
                            '7' => $clientSupportHasImage,
                            '8' => $clientSupportImageLink,
                            '9' => $clientSupportUrgencyLevel,
                            'a' => $clientSupportSupportIsClosed,
                            'b' => getTimeAgo($clientSupportDateCreated),
                            'c' => getTimeAgo($clientSupportDateCreated),
                            'd' => $createdByUserName,
                            'e' => $userSubAccountTypeCreatedByClientSupportUser,
                            'f' => $createdByUserAbb,
                            'g' => $createdByUserHasPic,
                            'h' => $createdByUserPic,
                            'i' => $isOnline,
                            'j' => $schoolName,
                            'z' => $schoolId
                        ));
                    }
                }
            }

            if (isset($responseListOfClientSupportRequest)) {
                return $responseListOfClientSupportRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getClosedByClientSupportUserIdFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT closed_by_client_support_user_id FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportIsClosed);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportIsClosed;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getClientSupportIsClosedFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_is_closed FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportIsClosed);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportIsClosed;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getClientSupportIsDeletedFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT is_deleted FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($isDeleted);
            $stmt->fetch();
            $stmt->close();
            return $isDeleted;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getDateClosedFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_date_closed FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportDateClosed);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportDateClosed;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getTitleFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_title FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportTitle);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportTitle;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getDescriptionFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_description FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportDescription);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportDescription;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getRoomFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_room FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportRoom);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportRoom;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getHasImageFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_has_image FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportHasImage);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportHasImage;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getImageLinkFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_image_link FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportImageLink);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportImageLink;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getUrgencyLevelFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_urgency_level FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportUrgencyLevel);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportUrgencyLevel;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getDateCreatedFromClientSupportId($clientSupportId)
    {
        $stmt = $this->con->prepare("SELECT client_support_date_created FROM client_support WHERE client_support_id = ?;");
        $stmt->bind_param("i", $clientSupportId);
        if ($stmt->execute()) {
            $stmt->bind_result($clientSupportDateCreated);
            $stmt->fetch();
            $stmt->close();
            return $clientSupportDateCreated;
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getTotalMessageReadCountFromClientSupportId($clientSupportId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM client_support WHERE client_support_id = ?;");
            $stmt->bind_param("i", $clientSupportId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalMessageReadCount);
                $stmt->fetch();
                $stmt->close();
                return $totalMessageReadCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function iAmInThisClientSupportChat($clientSupportId, $userId,$isPrime,
                                               $userPrimeId,$userAccountId,$userSubAccountType)
    {
        $user = new user();
        $clientSupportRequest = new clientSupportRequest();

        $userOnline = true;
        $activityTag = "client_support_chat_activity";
        $activitySubTag = "client_support_id_" . $clientSupportId;
        if ($clientSupportRequest->userExistsClientSupportRequest($clientSupportId, $userId, $isPrime,
            $userPrimeId, $userAccountId, $userSubAccountType)) {
            $clientSupportUserId = $this->getClientSupportRequestUserIdFromUserDetails($clientSupportId, $userId, $isPrime,
                $userPrimeId, $userAccountId, $userSubAccountType);
            $clientSupportRequest->setMessageReadCountFromClientSupportUserId($clientSupportId, $clientSupportUserId);
        }

        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    private function getLastMessageFromClientSupportId($clientSupportId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM client_support WHERE client_support_id = ?;");
            $stmt->bind_param("i", $clientSupportId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastMessage);
                $stmt->fetch();
                $stmt->close();
                return $lastMessage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function addTotalMessageCountClientSupportChat($clientSupportId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE client_support SET total_message_count = (total_message_count + 1),last_message = ?,client_support_date_modified = ? 
            WHERE client_support.client_support_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $clientSupportId);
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

    private function setMessageReadCountFromClientSupportUserId($clientSupportId, $clientSupportUserId)
    {
        try {
            $totalMessageCount = $this->getTotalMessageCountFromClientSupportId($clientSupportId);
            $stmt = $this->con->prepare("UPDATE client_support_users SET message_read_count = ?,date_modified = ? 
            WHERE client_support_users.client_support_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $clientSupportUserId);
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

    private function getTotalMessageCountFromClientSupportId($clientSupportId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM client_support WHERE client_support_id = ?;");
            $stmt->bind_param("i", $clientSupportId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalMessageCount);
                $stmt->fetch();
                $stmt->close();
                return $totalMessageCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMessageReadCountFromClientSupportUserId($clientSupportUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT message_read_count FROM client_support_users WHERE client_support_user_id = ?;");
            $stmt->bind_param("i", $clientSupportUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($messagesReadCount);
                $stmt->fetch();
                $stmt->close();
                return $messagesReadCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationSupportRequestOpened($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                                          $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                                                          $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "support_request_opened";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "SR";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "support_request";

        if ($clientSupportRequestHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $clientSupportRequestImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentIsPrime > 0) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($currentUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentIsPrime,
            $currentUserId, $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationSupportRequestClosed($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                                          $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                                                          $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "support_request_closed";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "SR";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $lines = array();
        $groupTag = "support_request";

        if ($clientSupportRequestHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $clientSupportRequestImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentIsPrime > 0) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($currentUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentIsPrime,
            $currentUserId, $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationSupportRequestNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                                              $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                                                              $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "support_request_new_message";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "SR";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $lines = array();
        $groupTag = "support_request";

        if ($clientSupportRequestHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $clientSupportRequestImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentIsPrime > 0) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($currentUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentIsPrime,
            $currentUserId, $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }


}

