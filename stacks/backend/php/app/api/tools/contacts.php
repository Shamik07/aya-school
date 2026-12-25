<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class contacts
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'chat.php';
        require_once 'division.php';
        require_once 'teacher.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'classTeacher.php';
        require_once 'employees.php';
        require_once 'staff.php';
        require_once 'exStudent.php';
        require_once 'principal.php';
        require_once 'school.php';
        require_once 'conversations.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    /**
     * @param $userPrimeId
     * @param $userAccountId
     * @param $userSubAccountType
     * @return array|bool
     */
    public function listOfMyContacts($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $chat = new chat();

            $isDeleted = 0;
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfFixedContacts = "select contact_id, contact_user_prime_id, contact_user_account_id, contact_user_account_type 
            from contacts where user_prime_id = $userPrimeId and user_account_id = $userAccountId 
            and user_account_type = '$userAccountType' and is_contact_fixed = 1 and is_deleted = 0;";
            $resultListOfFixedContacts = mysqli_query($this->con, $queryListOfFixedContacts);
            $responseFixedContacts = array();

            $queryListOfUserContacts = "select contact_id, contact_user_prime_id, contact_user_account_id, contact_user_account_type 
            from contacts where user_prime_id = $userPrimeId and user_account_id = $userAccountId and user_account_type = '$userAccountType' 
            and is_contact_fixed = 0 and is_deleted = $isDeleted;";
            $resultListOfUserContacts = mysqli_query($this->con, $queryListOfUserContacts);
            $responseUserContacts = array();

            $queryListOfUserReverseContacts = "select contact_id, user_prime_id, user_account_id, user_account_type 
            from contacts where contact_user_prime_id = $userPrimeId and contact_user_account_id = $userAccountId 
            and contact_user_account_type = '$userAccountType' and is_contact_fixed = 0 and is_deleted = $isDeleted;";
            $resultListOfUserReverseContacts = mysqli_query($this->con, $queryListOfUserReverseContacts);

            $queryListOfRequestsContacts = "select connection_request_id, connection_user_prime_id, connection_user_account_id, 
            connection_user_account_type from connection_request where user_prime_id = $userPrimeId and 
            user_account_id = $userAccountId and user_account_type = '$userAccountType' 
            and request_pending = 1 and is_deleted = 0;";
            $resultListOfRequestsContacts = mysqli_query($this->con, $queryListOfRequestsContacts);
            $responseRequestsContacts = array();

            while ($row = mysqli_fetch_array($resultListOfFixedContacts)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['contact_user_prime_id'];
                $contactUserAccountId = $row['contact_user_account_id'];
                $contactUserAccountType = $row['contact_user_account_type'];
                if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                    $hasChat = 1;
                    $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                    $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                    $chatRoom = $chat->getRoomFromChatId($chatId);
                } else {
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";
                }

                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                if ($contactUserOnline > 0) {
                    $contactUserLastSeen = "Online";
                } else {
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                }

                $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                switch ($userAccountType) {
                    case "student": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "teacher": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "staff": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "principal": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "schooladmin": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "exstudent": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "guardian": {
                        switch ($contactUserAccountType) {
                            case "guardian":
                            case "exstudent": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "main": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "trustee": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    default: {
                        $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;
                }

                array_push($responseFixedContacts, array(
                    '1' => $contactId,
                    '2' => 1,
                    '3' => $hasChat,
                    '4' => $chatId,
                    '5' => $chatRoom,
                    '6' => $contactUserSubAccountType,
                    '7' => $contactUserName,
                    '8' => $contactUserEmail,
                    '9' => $contactUserStatus,
                    'a' => $contactUserAbb,
                    'b' => $contactUserHasProfilePic,
                    'c' => $contactUserProfilePicLink,
                    'd' => $contactUserRectanglePicLink,
                    'e' => $contactUserOnline,
                    'f' => $contactUserLastSeen,
                    'g' => $contactUserPrimeId,
                    'h' => $contactUserAccountId
                ));
            }

            while ($row = mysqli_fetch_array($resultListOfUserContacts)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['contact_user_prime_id'];
                $contactUserAccountId = $row['contact_user_account_id'];
                $contactUserAccountType = $row['contact_user_account_type'];

                if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                    $hasChat = 1;
                    $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                    $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                    $chatRoom = $chat->getRoomFromChatId($chatId);
                } else {
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";
                }

                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                if ($contactUserOnline > 0) {
                    $contactUserLastSeen = "Online";
                } else {
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                }
                $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                switch ($userAccountType) {
                    case "student": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "teacher": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "staff": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "principal": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "schooladmin": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "exstudent": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "guardian": {
                        switch ($contactUserAccountType) {
                            case "guardian":
                            case "exstudent": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "main": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "trustee": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    default: {
                        $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;
                }

                array_push($responseUserContacts, array(
                    '1' => $contactId,
                    '2' => 0,
                    '3' => $hasChat,
                    '4' => $chatId,
                    '5' => $chatRoom,
                    '6' => $contactUserSubAccountType,
                    '7' => $contactUserName,
                    '8' => $contactUserEmail,
                    '9' => $contactUserStatus,
                    'a' => $contactUserAbb,
                    'b' => $contactUserHasProfilePic,
                    'c' => $contactUserProfilePicLink,
                    'd' => $contactUserRectanglePicLink,
                    'e' => $contactUserOnline,
                    'f' => $contactUserLastSeen,
                    'g' => $contactUserPrimeId,
                    'h' => $contactUserAccountId
                ));
            }

            while ($row = mysqli_fetch_array($resultListOfUserReverseContacts)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['user_prime_id'];
                $contactUserAccountId = $row['user_account_id'];
                $contactUserAccountType = $row['user_account_type'];

                if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                    $hasChat = 1;
                    $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                    $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                    $chatRoom = $chat->getRoomFromChatId($chatId);
                } else {
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";
                }

                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                if ($contactUserOnline > 0) {
                    $contactUserLastSeen = "Online";
                } else {
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                }
                $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                switch ($userAccountType) {
                    case "student": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "teacher": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "staff": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "principal": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "schooladmin": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "exstudent": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "guardian": {
                        switch ($contactUserAccountType) {
                            case "guardian":
                            case "exstudent": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "main": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "trustee": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    default: {
                        $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;
                }

                array_push($responseUserContacts, array(
                    '1' => $contactId,
                    '2' => 0,
                    '3' => $hasChat,
                    '4' => $chatId,
                    '5' => $chatRoom,
                    '6' => $contactUserSubAccountType,
                    '7' => $contactUserName,
                    '8' => $contactUserEmail,
                    '9' => $contactUserStatus,
                    'a' => $contactUserAbb,
                    'b' => $contactUserHasProfilePic,
                    'c' => $contactUserProfilePicLink,
                    'd' => $contactUserRectanglePicLink,
                    'e' => $contactUserOnline,
                    'f' => $contactUserLastSeen,
                    'g' => $contactUserPrimeId,
                    'h' => $contactUserAccountId
                ));
            }

            while ($row = mysqli_fetch_array($resultListOfRequestsContacts)) {
                $contactId = $row['connection_request_id'];
                $contactUserPrimeId = $row['connection_user_prime_id'];
                $contactUserAccountId = $row['connection_user_account_id'];
                $contactUserSubAccountType = $row['connection_user_account_type'];
                $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserSubAccountType);

                $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                if ($contactUserOnline > 0) {
                    $contactUserLastSeen = "Online";
                } else {
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                }
                $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                switch ($userAccountType) {
                    case "student": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "teacher": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "staff": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "principal": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "schooladmin": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "exstudent": {
                        switch ($contactUserAccountType) {
                            case "student":
                            case "exstudent":
                            case "guardian": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "guardian": {
                        switch ($contactUserAccountType) {
                            case "guardian":
                            case "exstudent": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "teacher":
                            case "staff":
                            case "principal":
                            case "schooladmin":
                            case "main":
                            case "trustee": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "main": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    case "trustee": {
                        switch ($contactUserAccountType) {
                            case "teacher":
                            case "schooladmin":
                            case "exstudent":
                            case "principal":
                            case "staff":
                            case "trustee": {
                                $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                $contactUserHasProfilePic = 1;
                                $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            case "student":
                            case "guardian":
                            case "main": {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;

                            default: {
                                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                                break;
                        }
                    }
                        break;

                    default: {
                        $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;
                }

                array_push($responseRequestsContacts, array(
                    '1' => $contactId,
                    '2' => $contactUserSubAccountType,
                    '3' => $contactUserName,
                    '4' => $contactUserEmail,
                    '5' => $contactUserStatus,
                    '6' => $contactUserAbb,
                    '7' => $contactUserHasProfilePic,
                    '8' => $contactUserProfilePicLink,
                    '9' => $contactUserRectanglePicLink,
                    'a' => $contactUserOnline,
                    'b' => $contactUserLastSeen,
                    'c' => $contactUserPrimeId,
                    'd' => $contactUserAccountId
                ));
            }

            function compareByName($a, $b)
            {
                return strcmp($a["7"], $b["7"]);
            }

            function compareByNameRequests($a, $b)
            {
                return strcmp($a["3"], $b["3"]);
            }

            if (isset($responseFixedContacts)
                && isset($responseUserContacts)
                && isset($responseRequestsContacts)
            ) {

                usort($responseFixedContacts, 'compareByName');
                usort($responseUserContacts, 'compareByName');
                usort($responseRequestsContacts, 'compareByNameRequests');

                $json = array('1' => $responseFixedContacts,
                    '2' => $responseUserContacts,
                    '3' => $responseRequestsContacts);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalContactList($userAccountId, $userSubAccountType, $type)
    {
        $user = new user();
        $chat = new chat();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if (!strcasecmp($userAccountType, 'principal') == 0) {
            $isDeleted = 0;
            $responseListOfUserContacts = array();
            $queryListOfUserContacts = "select contact_id,contact_user_prime_id,contact_user_account_id,contact_user_account_type 
            from contacts where is_deleted = $isDeleted and user_account_type = '$userAccountType' and user_account_id = $userAccountId 
            and contact_user_account_type = '$type' order by date_created desc;";

            $resultListOfUserContacts = mysqli_query($this->con, $queryListOfUserContacts);
            while ($row = mysqli_fetch_array($resultListOfUserContacts)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['contact_user_prime_id'];
                $contactUserAccountId = $row['contact_user_account_id'];
                $contactUserAccountType = $row['contact_user_account_type'];

                if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                    $hasChat = 1;
                    $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                    $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                    $chatRoom = $chat->getRoomFromChatId($chatId);
                } else {
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";
                }

                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                switch ($contactUserAccountType) {
                    case "teacher":
                    case "schooladmin":
                    case "exstudent":
                    case "principal":
                    case "staff":
                    case "trustee": {
                        $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                        $contactUserHasProfilePic = 1;
                        $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;

                    case "student":
                    case "guardian":
                    case "main": {
                        $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;

                    default: {
                        $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    }
                        break;
                }


                array_push($responseListOfUserContacts, array(
                    'contact_id' => $contactId,
                    'has_chat' => $hasChat,
                    'chat_id' => $chatId,
                    'chat_room' => $chatRoom,
                    'user_prime_id' => $contactUserPrimeId,
                    'user_account_id' => $contactUserAccountId,
                    'user_sub_account_type' => $contactUserSubAccountType,
                    'user_name' => $contactUserName,
                    'user_email' => $contactUserEmail,
                    'user_status' => $contactUserStatus,
                    'user_abb' => $contactUserAbb,
                    'user_has_profile_pic' => $contactUserHasProfilePic,
                    'user_profile_pic' => $contactUserProfilePicLink,
                    'user_profile_pic_rectangle' => $contactUserRectanglePicLink,
                    'user_online' => $contactUserOnline,
                    'user_last_seen' => $contactUserLastSeen
                ));
            }

            function compareByName($a, $b)
            {
                return strcmp($a["user_name"], $b["user_name"]);
            }

            if (isset($responseListOfUserContacts)) {
                usort($responseListOfUserContacts, 'compareByName');
                return $responseListOfUserContacts;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public function removeOldContacts($userAccountId, $userPrimeId, $userSubAccountType)
    {
        try {
            $user = new user();
            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $isDeleted = 0;
            $autoConnected = 1;
            $queryListOfUserContacts = "SELECT contact_id FROM contacts where is_deleted = $isDeleted 
            and auto_connected = $autoConnected and user_prime_id = $userPrimeId and user_account_type = '$studentUserAccountType' 
            and user_account_id = $userAccountId ORDER BY date_created DESC;";

            $resultListOfUserContacts = mysqli_query($this->con, $queryListOfUserContacts);
            while ($row = mysqli_fetch_array($resultListOfUserContacts)) {
                $contactId = $row['contact_id'];
                $newIsDeleted = 1;
                $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
            }

            $queryListOfContactUsers = "SELECT contact_id FROM contacts where is_deleted = $isDeleted 
            and auto_connected = $autoConnected and contact_user_prime_id = $userPrimeId 
            and contact_user_account_type = '$studentUserAccountType' and contact_user_account_id = $userAccountId 
            ORDER BY date_created DESC;";

            $resultListOfContactUsers = mysqli_query($this->con, $queryListOfContactUsers);
            while ($row = mysqli_fetch_array($resultListOfContactUsers)) {
                $contactId = $row['contact_id'];
                $newIsDeleted = 1;
                $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeStudentContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType, $schoolDivId)
    {
        try {
            $isDeleted = 0;
            $autoConnected = 1;
            $isDeletedByStudent = 0;
            $isContactFixed = 0;

            $user = new user();
            $division = new division();
            $teacher = new teacher();

            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserSubAccountType);

            /* Make student - student contacts */
            $queryListOfStudents = "SELECT student_id, prime_id, user_sub_account_type FROM prime_students 
            where is_deleted = $isDeleted and school_div_id = $schoolDivId ORDER BY date_created DESC;";
            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $newStudentId = $row['student_id'];
                if ($studentId == $newStudentId) {
                    /* Do nothing */
                } else {
                    $newStudentUserPrimeId = $row['prime_id'];
                    $newStudentUserSubAccountType = $row['user_sub_account_type'];
                    $newStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStudentUserSubAccountType);

                    if ($this->contactExists($studentUserPrimeId, $studentId, $studentUserAccountType,
                        $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType)
                    ) {
                        if ($this->contactExistsNonDeleted($studentUserPrimeId, $studentId, $studentUserAccountType,
                            $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType)
                        ) {
                            /*Do nothing*/
                        } else {
                            $contactId = $this->getContactIdFromDetails($studentUserPrimeId, $studentId, $studentUserAccountType,
                                $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType);
                            $newIsDeleted = 0;
                            $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                        }
                    } else {
                        $this->createContact($isContactFixed, $studentUserPrimeId, $studentId, $studentUserAccountType, $autoConnected,
                            $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType);
                    }
                }
            }

            /* Make student - teacher contacts */
            $isContactFixed = 1;
            $queryListOfTeachers = "SELECT subject_id FROM subject_students where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and student_id = $studentId 
            and is_deleted_by_student = $isDeletedByStudent ORDER BY date_created DESC;";
            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $subjectId = $row['subject_id'];
                $teacherId = $division->getNonDeletedTeacherIdFromSubjectIdAndSchoolDivId($subjectId, $schoolDivId);
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($teacherUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $studentUserPrimeId, $studentId, $studentUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $studentUserPrimeId, $studentId, $studentUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $studentUserPrimeId, $studentId, $studentUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $studentUserPrimeId, $studentId, $studentUserAccountType);
                }
            }

            /* Make student - principal contacts */
            $isContactFixed = 1;
            $schoolId = $division->getSchoolIdFromSchoolDivId($schoolDivId);
            $queryListOfPrincipals = "SELECT principal_id, prime_id, user_sub_account_type FROM prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                $principalId = $row['principal_id'];
                $principalUserPrimeId = $row['prime_id'];
                $principalUserSubAccountType = $row['user_sub_account_type'];
                $principalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($principalUserSubAccountType);

                if ($this->contactExists($studentUserPrimeId, $studentId, $studentUserAccountType,
                    $principalUserPrimeId, $principalId, $principalUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($studentUserPrimeId, $studentId, $studentUserAccountType,
                        $principalUserPrimeId, $principalId, $principalUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($studentUserPrimeId, $studentId, $studentUserAccountType,
                            $principalUserPrimeId, $principalId, $principalUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $studentUserPrimeId, $studentId, $studentUserAccountType, $autoConnected,
                        $principalUserPrimeId, $principalId, $principalUserAccountType);
                }
            }

            /* Make student - guardian contacts */
            $isContactFixed = 1;
            $queryListOfGuardians = "SELECT guardian_id, prime_id, user_sub_account_type FROM prime_guardians 
            where is_deleted = $isDeleted and student_id = $studentId ORDER BY date_created DESC;";
            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                $guardianId = $row['guardian_id'];
                $guardianUserPrimeId = $row['prime_id'];
                $guardianUserSubAccountType = $row['user_sub_account_type'];
                $guardianUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($guardianUserSubAccountType);

                if ($this->contactExists($studentUserPrimeId, $studentId, $studentUserAccountType,
                    $guardianUserPrimeId, $guardianId, $guardianUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($studentUserPrimeId, $studentId, $studentUserAccountType,
                        $guardianUserPrimeId, $guardianId, $guardianUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($studentUserPrimeId, $studentId, $studentUserAccountType,
                            $guardianUserPrimeId, $guardianId, $guardianUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $studentUserPrimeId, $studentId, $studentUserAccountType, $autoConnected,
                        $guardianUserPrimeId, $guardianId, $guardianUserAccountType);
                }
            }

            /* Class Teacher */
            $isContactFixed = 1;
            $queryListOfClassTeachers = "SELECT teacher_id FROM class_teacher where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId ORDER BY date_created DESC;";
            $resultListOfClassTeachers = mysqli_query($this->con, $queryListOfClassTeachers);
            while ($row = mysqli_fetch_array($resultListOfClassTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($teacherUserSubAccountType);

                if ($this->contactExists($studentUserPrimeId, $studentId, $studentUserAccountType,
                    $teacherUserPrimeId, $teacherId, $teacherUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($studentUserPrimeId, $studentId, $studentUserAccountType,
                        $teacherUserPrimeId, $teacherId, $teacherUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($studentUserPrimeId, $studentId, $studentUserAccountType,
                            $teacherUserPrimeId, $teacherId, $teacherUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $studentUserPrimeId, $studentId, $studentUserAccountType, $autoConnected,
                        $teacherUserPrimeId, $teacherId, $teacherUserAccountType);
                }
            }

            $student = new student();
            $contactsSet = 1;
            $student->setContactsSetFromStudentId($contactsSet, $studentId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeGuardianContacts($guardianUserPrimeId, $guardianId, $guardianUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $autoConnected = 1;
            $isDeletedByStudent = 0;

            $user = new user();
            $division = new division();
            $teacher = new teacher();
            $guardian = new guardian();
            $student = new student();

            $studentId = $guardian->getStudentIdFromGuardianId($guardianId);
            $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

            $guardianUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($guardianUserSubAccountType);

            $isContactFixed = 0;
            $queryListOfStudents = "SELECT student_id FROM prime_students where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId ORDER BY date_created DESC;";
            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $newStudentId = $row['student_id'];
                /* Make guardian - guardian contacts */
                $queryListOfGuardians = "SELECT guardian_id, prime_id, user_sub_account_type FROM prime_guardians 
                where is_deleted = $isDeleted and student_id = $newStudentId ORDER BY date_created DESC;";
                $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
                while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                    $newGuardianId = $row['guardian_id'];
                    if ($guardianId == $newGuardianId) {
                        /* Do nothing */
                    } else {
                        $newGuardianUserPrimeId = $row['prime_id'];
                        $newGuardianUserSubAccountType = $row['user_sub_account_type'];
                        $newGuardianUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newGuardianUserSubAccountType);

                        if ($this->contactExists($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                            $newGuardianUserPrimeId, $newGuardianId, $newGuardianUserAccountType)
                        ) {
                            /*Do nothing*/
                            if ($this->contactExistsNonDeleted($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                                $newGuardianUserPrimeId, $newGuardianId, $newGuardianUserAccountType)
                            ) {
                                /*Do nothing*/
                            } else {
                                $contactId = $this->getContactIdFromDetails($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                                    $newGuardianUserPrimeId, $newGuardianId, $newGuardianUserAccountType);
                                $newIsDeleted = 0;
                                $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                            }
                        } else {
                            $this->createContact($isContactFixed, $guardianUserPrimeId, $guardianId, $guardianUserAccountType, $autoConnected,
                                $newGuardianUserPrimeId, $newGuardianId, $newGuardianUserAccountType);
                        }
                    }
                }
            }

            /* Make guardian - teacher contacts */
            $isContactFixed = 1;
            $queryListOfTeachers = "SELECT subject_id FROM subject_students where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and student_id = $studentId 
            and is_deleted_by_student = $isDeletedByStudent ORDER BY date_created DESC;";
            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $subjectId = $row['subject_id'];
                $teacherId = $division->getNonDeletedTeacherIdFromSubjectIdAndSchoolDivId($subjectId, $schoolDivId);
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($teacherUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $guardianUserPrimeId, $guardianId, $guardianUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $guardianUserPrimeId, $guardianId, $guardianUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $guardianUserPrimeId, $guardianId, $guardianUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $guardianUserPrimeId, $guardianId, $guardianUserAccountType);
                }
            }

            /* Make guardian - principal contacts */
            $isContactFixed = 1;
            $schoolId = $division->getSchoolIdFromSchoolDivId($schoolDivId);
            $queryListOfPrincipals = "SELECT principal_id, prime_id, user_sub_account_type FROM prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                $principalId = $row['principal_id'];
                $principalUserPrimeId = $row['prime_id'];
                $principalUserSubAccountType = $row['user_sub_account_type'];
                $principalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($principalUserSubAccountType);

                if ($this->contactExists($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                    $principalUserPrimeId, $principalId, $principalUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                        $principalUserPrimeId, $principalId, $principalUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                            $principalUserPrimeId, $principalId, $principalUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $guardianUserPrimeId, $guardianId, $guardianUserAccountType, $autoConnected,
                        $principalUserPrimeId, $principalId, $principalUserAccountType);
                }
            }

            /* Make guardian - student contact */
            $isContactFixed = 1;
            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserSubAccountType);
            if ($this->contactExists($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                $studentUserPrimeId, $studentId, $studentUserAccountType)
            ) {
                /*Do nothing*/
                if ($this->contactExistsNonDeleted($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                    $studentUserPrimeId, $studentId, $studentUserAccountType)
                ) {
                    /*Do nothing*/
                } else {
                    $contactId = $this->getContactIdFromDetails($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                        $studentUserPrimeId, $studentId, $studentUserAccountType);
                    $newIsDeleted = 0;
                    $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                }
            } else {
                $this->createContact($isContactFixed, $guardianUserPrimeId, $guardianId, $guardianUserAccountType, $autoConnected,
                    $studentUserPrimeId, $studentId, $studentUserAccountType);
            }

            /* Class Teacher */
            $isContactFixed = 1;
            $queryListOfClassTeachers = "SELECT teacher_id FROM class_teacher where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId ORDER BY date_created DESC;";
            $resultListOfClassTeachers = mysqli_query($this->con, $queryListOfClassTeachers);
            while ($row = mysqli_fetch_array($resultListOfClassTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($teacherUserSubAccountType);

                if ($this->contactExists($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                    $teacherUserPrimeId, $teacherId, $teacherUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                        $teacherUserPrimeId, $teacherId, $teacherUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($guardianUserPrimeId, $guardianId, $guardianUserAccountType,
                            $teacherUserPrimeId, $teacherId, $teacherUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $guardianUserPrimeId, $guardianId, $guardianUserAccountType, $autoConnected,
                        $teacherUserPrimeId, $teacherId, $teacherUserAccountType);
                }
            }

            $guardian = new guardian();
            $contactsSet = 1;
            $guardian->setContactsSetFromGuardianId($contactsSet, $guardianId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeTeacherContacts($teacherId, $teacherUserPrimeId, $teacherUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $autoConnected = 1;
            $user = new user();
            $teacher = new teacher();
            $classTeacher = new classTeacher();
            $employee = new employees();

            $teacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($teacherUserSubAccountType);
            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);

            if ($classTeacher->checkTeacherIsClassTeacher($teacherId) > 0) {
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($teacherId);
                $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                /* Make school div teacher - teacher contacts */
                $isContactFixed = 1;
                $queryListOfTeachers = "SELECT teacher_id FROM school_div_teachers where is_deleted = $isDeleted 
                and school_div_id = $schoolDivId ORDER BY date_created DESC;";
                $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                    $newTeacherId = $row['teacher_id'];
                    $newTeacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $newTeacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $newTeacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newTeacherUserSubAccountType);

                    if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                    ) {
                        /*Do nothing*/
                        if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                        ) {
                            /*Do nothing*/
                        } else {
                            $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                                $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                            $newIsDeleted = 0;
                            $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                        }
                    } else {
                        $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                            $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                    }
                }
            }

            /* Make subject teacher - teacher contacts */
            $isContactFixed = 1;
            $queryListOfTeachers = "SELECT teacher_id FROM subject_teachers where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $newTeacherId = $row['teacher_id'];
                $newTeacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $newTeacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $newTeacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newTeacherUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                }
            }

            /* Make teacher - principal contacts */
            $isContactFixed = 1;
            $queryListOfPrincipals = "SELECT principal_id, prime_id, user_sub_account_type FROM prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                $principalId = $row['principal_id'];
                $principalUserPrimeId = $row['prime_id'];
                $principalUserSubAccountType = $row['user_sub_account_type'];
                $principalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($principalUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $principalUserPrimeId, $principalId, $principalUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $principalUserPrimeId, $principalId, $principalUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $principalUserPrimeId, $principalId, $principalUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $principalUserPrimeId, $principalId, $principalUserAccountType);
                }
            }

            /* Make teacher - staff contacts */
            $isContactFixed = 0;
            $queryListOfStaff = "SELECT staff_id, prime_id, user_sub_account_type FROM prime_staff 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
            while ($row = mysqli_fetch_array($resultListOfStaff)) {
                $staffId = $row['staff_id'];
                $staffUserPrimeId = $row['prime_id'];
                $staffUserSubAccountType = $row['user_sub_account_type'];
                $staffUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($staffUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $staffUserPrimeId, $staffId, $staffUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $staffUserPrimeId, $staffId, $staffUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $staffUserPrimeId, $staffId, $staffUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $staffUserPrimeId, $staffId, $staffUserAccountType);
                }
            }

            /* Make teacher - teacher contacts */
            $isContactFixed = 0;
            $queryListOfTeachers = "SELECT teacher_id, prime_id, user_sub_account_type FROM prime_teachers 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $newTeacherId = $row['teacher_id'];
                $newTeacherUserPrimeId = $row['prime_id'];
                $newTeacherUserSubAccountType = $row['user_sub_account_type'];
                $newTeacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newTeacherUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                }
            }

            /* Make supervisor - employee contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT supervisor_employee_id FROM employee_supervisors where is_deleted = $isDeleted 
            and school_id = $schoolId and employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['supervisor_employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make employee - employee supervisor contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT employee_id FROM employee_supervisors where is_deleted = $isDeleted 
            and school_id = $schoolId and supervisor_employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make assign_subordinates - employee contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT sub_employee_id FROM assign_subordinates where is_deleted = $isDeleted
            and employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['sub_employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make employee - assign_subordinates contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT employee_id FROM assign_subordinates where is_deleted = $isDeleted and sub_employee_id = $employeeId
            ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($teacherUserPrimeId, $teacherId, $teacherUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $teacherUserPrimeId, $teacherId, $teacherUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            $teacher = new teacher();
            $contactsSet = 1;
            $teacher->setContactsSetFromTeacherId($contactsSet, $teacherId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeStaffContacts($staffId, $staffUserPrimeId, $staffUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $autoConnected = 1;
            $user = new user();
            $staff = new staff();
            $employee = new employees();

            $staffUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($staffUserSubAccountType);
            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($staffUserPrimeId, $staffId, $staffUserSubAccountType);
            $schoolId = $user->getSchoolIdFromUserPrimeId($staffUserPrimeId);

            /* Make staff - principal contacts */
            $isContactFixed = 1;
            $queryListOfPrincipals = "SELECT principal_id, prime_id, user_sub_account_type FROM prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                $principalId = $row['principal_id'];
                $principalUserPrimeId = $row['prime_id'];
                $principalUserSubAccountType = $row['user_sub_account_type'];
                $principalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($principalUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $principalUserPrimeId, $principalId, $principalUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $principalUserPrimeId, $principalId, $principalUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $principalUserPrimeId, $principalId, $principalUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $principalUserPrimeId, $principalId, $principalUserAccountType);
                }
            }

            /* Make staff - staff contacts */
            $isContactFixed = 0;
            $queryListOfStaff = "SELECT staff_id, prime_id, user_sub_account_type FROM prime_staff 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
            while ($row = mysqli_fetch_array($resultListOfStaff)) {
                $newStaffId = $row['staff_id'];
                $newStaffUserPrimeId = $row['prime_id'];
                $newStaffUserSubAccountType = $row['user_sub_account_type'];
                $newStaffUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStaffUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType);
                }
            }

            /* Make staff - teacher contacts */
            $isContactFixed = 0;
            $queryListOfTeachers = "SELECT teacher_id, prime_id, user_sub_account_type FROM prime_teachers 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $newTeacherId = $row['teacher_id'];
                $newTeacherUserPrimeId = $row['prime_id'];
                $newTeacherUserSubAccountType = $row['user_sub_account_type'];
                $newTeacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newTeacherUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                }
            }

            /* Make supervisor - employee contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT supervisor_employee_id FROM employee_supervisors where is_deleted = $isDeleted 
            and school_id = $schoolId and employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['supervisor_employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make employee - employee supervisor contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT employee_id FROM employee_supervisors where is_deleted = $isDeleted 
            and school_id = $schoolId and supervisor_employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make assign_subordinates - employee contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT sub_employee_id FROM assign_subordinates where is_deleted = $isDeleted 
            and employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['sub_employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make employee - assign_subordinates contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT employee_id FROM assign_subordinates where is_deleted = $isDeleted 
            and sub_employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($staffUserPrimeId, $staffId, $staffUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($staffUserPrimeId, $staffId, $staffUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($staffUserPrimeId, $staffId, $staffUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $staffUserPrimeId, $staffId, $staffUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            $contactsSet = 1;
            $staff->setContactsSetFromStaffId($contactsSet, $staffId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeExStudentContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $autoConnected = 1;
            $user = new user();
            $exStudent = new exStudent();
            $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentId($exStudentId);
            $exStudentDivisionId = $exStudent->getExStudentDivisionIdFromExStudentId($exStudentId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($exStudentUserPrimeId);

            $exStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($exStudentUserSubAccountType);

            /* Make exStudent - principal contacts */
            $isContactFixed = 1;
            $queryListOfPrincipals = "SELECT principal_id, prime_id, user_sub_account_type FROM prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                $principalId = $row['principal_id'];
                $principalUserPrimeId = $row['prime_id'];
                $principalUserSubAccountType = $row['user_sub_account_type'];
                $principalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($principalUserSubAccountType);

                if ($this->contactExists($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                    $principalUserPrimeId, $principalId, $principalUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                        $principalUserPrimeId, $principalId, $principalUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                            $principalUserPrimeId, $principalId, $principalUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType, $autoConnected,
                        $principalUserPrimeId, $principalId, $principalUserAccountType);
                }
            }

            /* Make ex_students - ex_students class contacts */
            $isContactFixed = 0;
            $queryListOfStaff = "SELECT ex_student_id, user_prime_id, user_sub_account_type FROM prime_ex_students 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and ex_student_class_id = $exStudentClassId ORDER BY date_created DESC;";
            $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
            while ($row = mysqli_fetch_array($resultListOfStaff)) {
                $newExStudentId = $row['ex_student_id'];
                $newExStudentUserPrimeId = $row['user_prime_id'];
                $newExStudentUserSubAccountType = $row['user_sub_account_type'];
                $newExStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newExStudentUserSubAccountType);

                if ($this->contactExists($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                    $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                        $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                            $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType, $autoConnected,
                        $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType);
                }
            }

            /* Make ex_students - ex_students division contacts */
            $isContactFixed = 0;
            $queryListOfStaff = "SELECT ex_student_id, user_prime_id, user_sub_account_type FROM prime_ex_students 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and ex_student_division_id = $exStudentDivisionId ORDER BY date_created DESC;";
            $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
            while ($row = mysqli_fetch_array($resultListOfStaff)) {
                $newExStudentId = $row['ex_student_id'];
                $newExStudentUserPrimeId = $row['user_prime_id'];
                $newExStudentUserSubAccountType = $row['user_sub_account_type'];
                $newExStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newExStudentUserSubAccountType);

                if ($this->contactExists($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                    $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                        $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType,
                            $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $exStudentUserPrimeId, $exStudentId, $exStudentUserAccountType, $autoConnected,
                        $newExStudentUserPrimeId, $newExStudentId, $newExStudentUserAccountType);
                }
            }

            $contactsSet = 1;
            $exStudent->setContactsSetFromExStudentId($contactsSet, $exStudentId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makePrincipalContacts($principalId, $principalUserPrimeId, $principalUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $autoConnected = 1;
            $user = new user();
            $principal = new principal();
            $employee = new employees();

            $principalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($principalUserSubAccountType);
            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($principalUserPrimeId,
                $principalId, $principalUserSubAccountType);

            $schoolId = $user->getSchoolIdFromUserPrimeId($principalUserPrimeId);

            /* Make staff - principal contacts */
            $isContactFixed = 1;
            $queryListOfPrincipals = "SELECT principal_id, prime_id, user_sub_account_type FROM prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                $newPrincipalId = $row['principal_id'];
                $newPrincipalUserPrimeId = $row['prime_id'];
                $newPrincipalUserSubAccountType = $row['user_sub_account_type'];
                $newPrincipalUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newPrincipalUserSubAccountType);

                if ($this->contactExists($newPrincipalUserPrimeId, $newPrincipalId, $newPrincipalUserAccountType,
                    $principalUserPrimeId, $principalId, $principalUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($newPrincipalUserPrimeId, $newPrincipalId, $newPrincipalUserAccountType,
                        $principalUserPrimeId, $principalId, $principalUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($newPrincipalUserPrimeId, $newPrincipalId, $newPrincipalUserAccountType,
                            $principalUserPrimeId, $principalId, $principalUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $newPrincipalUserPrimeId, $newPrincipalId, $newPrincipalUserAccountType, $autoConnected,
                        $principalUserPrimeId, $principalId, $principalUserAccountType);
                }
            }

            /* Make staff - staff contacts */
            $isContactFixed = 0;
            $queryListOfStaff = "SELECT staff_id, prime_id, user_sub_account_type FROM prime_staff 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
            while ($row = mysqli_fetch_array($resultListOfStaff)) {
                $newStaffId = $row['staff_id'];
                $newStaffUserPrimeId = $row['prime_id'];
                $newStaffUserSubAccountType = $row['user_sub_account_type'];
                $newStaffUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStaffUserSubAccountType);

                if ($this->contactExists($principalUserPrimeId, $principalId, $principalUserAccountType,
                    $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($principalUserPrimeId, $principalId, $principalUserAccountType,
                        $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($principalUserPrimeId, $principalId, $principalUserAccountType,
                            $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $principalUserPrimeId, $principalId, $principalUserAccountType, $autoConnected,
                        $newStaffUserPrimeId, $newStaffId, $newStaffUserAccountType);
                }
            }

            /* Make staff - teacher contacts */
            $isContactFixed = 0;
            $queryListOfTeachers = "SELECT teacher_id, prime_id, user_sub_account_type FROM prime_teachers 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $newTeacherId = $row['teacher_id'];
                $newTeacherUserPrimeId = $row['prime_id'];
                $newTeacherUserSubAccountType = $row['user_sub_account_type'];
                $newTeacherUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newTeacherUserSubAccountType);

                if ($this->contactExists($principalUserPrimeId, $principalId, $principalUserAccountType,
                    $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($principalUserPrimeId, $principalId, $principalUserAccountType,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($principalUserPrimeId, $principalId, $principalUserAccountType,
                            $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $principalUserPrimeId, $principalId, $principalUserAccountType, $autoConnected,
                        $newTeacherUserPrimeId, $newTeacherId, $newTeacherUserAccountType);
                }
            }

            /* Make supervisor - employee contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT supervisor_employee_id FROM employee_supervisors where is_deleted = $isDeleted 
            and school_id = $schoolId and employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['supervisor_employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($principalUserPrimeId, $principalId, $principalUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($principalUserPrimeId, $principalId, $principalUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($principalUserPrimeId, $principalId, $principalUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $principalUserPrimeId, $principalId, $principalUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make employee - employee supervisor contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT employee_id FROM employee_supervisors where is_deleted = $isDeleted 
            and school_id = $schoolId and supervisor_employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($principalUserPrimeId, $principalId, $principalUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($principalUserPrimeId, $principalId, $principalUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($principalUserPrimeId, $principalId, $principalUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $principalUserPrimeId, $principalId, $principalUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make assign_subordinates - employee contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT sub_employee_id FROM assign_subordinates where is_deleted = $isDeleted 
            and employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['sub_employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($principalUserPrimeId, $principalId, $principalUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($principalUserPrimeId, $principalId, $principalUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($principalUserPrimeId, $principalId, $principalUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $principalUserPrimeId, $principalId, $principalUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            /* Make employee - assign_subordinates contacts */
            $isContactFixed = 1;
            $queryListOfEmployees = "SELECT employee_id FROM assign_subordinates where is_deleted = $isDeleted 
            and sub_employee_id = $employeeId ORDER BY date_created DESC;";
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $supervisorEmployeeId = $row['employee_id'];
                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                if ($this->contactExists($principalUserPrimeId, $principalId, $principalUserAccountType,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                ) {
                    /*Do nothing*/
                    if ($this->contactExistsNonDeleted($principalUserPrimeId, $principalId, $principalUserAccountType,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType)
                    ) {
                        /*Do nothing*/
                    } else {
                        $contactId = $this->getContactIdFromDetails($principalUserPrimeId, $principalId, $principalUserAccountType,
                            $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    }
                } else {
                    $this->createContact($isContactFixed, $principalUserPrimeId, $principalId, $principalUserAccountType, $autoConnected,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserAccountType);
                }
            }

            $contactsSet = 1;
            $principal->setContactsSetFromPrincipalId($contactsSet, $principalId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromContactId($newIsDeleted, $contactId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE contacts SET is_deleted = ?, date_modified = ? WHERE contact_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $contactId);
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

    private function createContact($isContactFixed, $studentUserPrimeId, $studentId, $studentUserAccountType,
                                   $autoConnected, $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType)
    {
        try {
            $isBlocked = 0;
            $isDeleted = 0;

            $user = new user();
            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserAccountType);
            $newStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStudentUserAccountType);

            $stmt = $this->con->prepare("INSERT INTO contacts (is_contact_fixed,is_blocked_one, user_prime_id, 
            user_account_id,user_account_type,contact_user_prime_id,contact_user_account_id,
            contact_user_account_type,auto_connected,is_deleted,date_created,date_modified,is_blocked_two) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiisiisiissi", $isContactFixed, $isBlocked, $studentUserPrimeId,
                $studentId, $studentUserAccountType, $newStudentUserPrimeId, $newStudentId,
                $newStudentUserAccountType, $autoConnected, $isDeleted, $dateCreated, $dateCreated,
                $isBlocked); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function contactExistsNonDeleted($studentUserPrimeId, $studentId, $studentUserAccountType,
                                            $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType)
    {
        try {
            $isDeleted = 0;

            $user = new user();
            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserAccountType);
            $newStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStudentUserAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
            AND user_account_id = ? AND user_account_type = ? AND contact_user_prime_id = ? 
            AND contact_user_account_id = ? AND contact_user_account_type = ?
            AND is_deleted = ?;");
            $stmt->bind_param("iisiisi", $studentUserPrimeId, $studentId, $studentUserAccountType,
                $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user not existed
                    $stmt->close();
                    /*Check for reverse*/
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
                    AND user_account_id = ? AND user_account_type = ? AND contact_user_prime_id = ? 
                    AND contact_user_account_id = ? AND contact_user_account_type = ?
                    AND is_deleted = ?;");
                    $stmt->bind_param("iisiisi", $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType,
                        $studentUserPrimeId, $studentId, $studentUserAccountType, $isDeleted);
                    if ($stmt->execute()) {
                        $stmt->store_result();
                        if ($stmt->num_rows > 0) {
                            // user existed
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
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function contactExists($studentUserPrimeId, $studentId, $studentUserAccountType,
                                  $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType)
    {
        try {
            $user = new user();
            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserAccountType);
            $newStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStudentUserAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
            AND user_account_id = ? AND user_account_type = ?
            AND contact_user_prime_id = ? AND contact_user_account_id = ? AND contact_user_account_type = ?;");
            $stmt->bind_param("iisiis", $studentUserPrimeId, $studentId, $studentUserAccountType,
                $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user not existed
                    $stmt->close();
                    /*Check for reverse*/
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
                    AND user_account_id = ? AND user_account_type = ?
                    AND contact_user_prime_id = ? AND contact_user_account_id = ? AND contact_user_account_type = ?;");
                    $stmt->bind_param("iisiis", $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType,
                        $studentUserPrimeId, $studentId, $studentUserAccountType);
                    if ($stmt->execute()) {
                        $stmt->store_result();
                        if ($stmt->num_rows > 0) {
                            // user existed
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
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getContactIdFromDetails($studentUserPrimeId, $studentId, $studentUserAccountType,
                                            $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType)
    {
        try {
            $user = new user();
            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserAccountType);
            $newStudentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($newStudentUserAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? AND user_account_id = ? 
            AND user_account_type = ? AND contact_user_prime_id = ? AND contact_user_account_id = ? AND contact_user_account_type = ?;");
            $stmt->bind_param("iisiis", $studentUserPrimeId, $studentId, $studentUserAccountType,
                $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
                    AND user_account_id = ? AND user_account_type = ? AND contact_user_prime_id = ? AND contact_user_account_id = ? 
                    AND contact_user_account_type = ?;");
                    $stmt->bind_param("iisiis", $studentUserPrimeId, $studentId, $studentUserAccountType,
                        $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType);
                    if ($stmt->execute()) {
                        $stmt->bind_result($contactId);
                        $stmt->fetch();
                        $stmt->close();
                        return $contactId;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else {
                    // user not existed
                    $stmt->close();

                    /*Check for reverse*/
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
                    AND user_account_id = ? AND user_account_type = ? AND contact_user_prime_id = ? AND contact_user_account_id = ? 
                    AND contact_user_account_type = ?;");
                    $stmt->bind_param("iisiis", $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType,
                        $studentUserPrimeId, $studentId, $studentUserAccountType);
                    if ($stmt->execute()) {
                        $stmt->store_result();
                        if ($stmt->num_rows > 0) {
                            // user existed
                            $stmt->close();
                            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
                            AND user_account_id = ? AND user_account_type = ? AND contact_user_prime_id = ? AND contact_user_account_id = ? 
                            AND contact_user_account_type = ?;");
                            $stmt->bind_param("iisiis", $newStudentUserPrimeId, $newStudentId, $newStudentUserAccountType,
                                $studentUserPrimeId, $studentId, $studentUserAccountType);
                            if ($stmt->execute()) {
                                $stmt->bind_result($contactId);
                                $stmt->fetch();
                                $stmt->close();
                                return $contactId;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    } else {
                        $stmt->close();
                        return false;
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

    public function getContactIdFromUserDetails($userPrimeId, $userAccountId, $userAccountType,
                                                $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userAccountType);
            $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? 
            AND user_account_id = ? AND user_account_type = ? AND contact_user_prime_id  = ? 
            AND contact_user_account_id = ? AND contact_user_account_type = ?;");
            $stmt->bind_param("iisiis", $userPrimeId, $userAccountId, $userAccountType,
                $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($contactId);
                $stmt->fetch();
                $stmt->close();
                return $contactId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMirrorUserPrimeIdFromUserPrimeId($contactId, $userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ? AND contact_id = ?;");
            $stmt->bind_param("ii", $userPrimeId, $contactId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();

                    $stmt = $this->con->prepare("SELECT contact_user_prime_id FROM contacts WHERE contact_id = ?;");
                    $stmt->bind_param("i", $contactId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($contactUserPrimeId);
                        $stmt->fetch();
                        $stmt->close();
                        return $contactUserPrimeId;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else {
                    $stmt->close();

                    /*Check for reverse*/
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE contact_user_prime_id = ? AND contact_id = ?;");
                    $stmt->bind_param("ii", $userPrimeId, $contactId);
                    if ($stmt->execute()) {
                        $stmt->store_result();
                        if ($stmt->num_rows > 0) {
                            $stmt->close();

                            $stmt = $this->con->prepare("SELECT user_prime_id FROM contacts WHERE contact_id = ?;");
                            $stmt->bind_param("i", $contactId);
                            if ($stmt->execute()) {
                                $stmt->bind_result($contactUserPrimeId);
                                $stmt->fetch();
                                $stmt->close();
                                return $contactUserPrimeId;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    } else {
                        $stmt->close();
                        return false;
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

    public function getMirrorUserAccountIdFromUserAccountId($contactId, $userAccountId, $userAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_account_id = ? 
            AND contact_id = ? AND user_account_type = ?;");
            $stmt->bind_param("iis", $userAccountId, $contactId, $userAccountType);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    $stmt = $this->con->prepare("SELECT contact_user_account_id FROM contacts WHERE contact_id = ?;");
                    $stmt->bind_param("i", $contactId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($contactUserAccountId);
                        $stmt->fetch();
                        $stmt->close();
                        return $contactUserAccountId;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else {
                    $stmt->close();

                    /*Check for reverse*/
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE contact_user_account_id = ? 
                    AND contact_id = ? AND contact_user_account_type = ?;");
                    $stmt->bind_param("iis", $userPrimeId, $contactId, $userAccountType);
                    if ($stmt->execute()) {
                        $stmt->store_result();
                        if ($stmt->num_rows > 0) {
                            $stmt->close();
                            $stmt = $this->con->prepare("SELECT user_account_id FROM contacts WHERE contact_id = ?;");
                            $stmt->bind_param("i", $contactId);
                            if ($stmt->execute()) {
                                $stmt->bind_result($contactUserAccountId);
                                $stmt->fetch();
                                $stmt->close();
                                return $contactUserAccountId;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    } else {
                        $stmt->close();
                        return false;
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

    public function getMirrorUserAccountTypeFromUserAccountType($contactId, $userAccountId, $userAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_account_id = ? 
            AND contact_id = ? AND user_account_type = ?;");
            $stmt->bind_param("iis", $userAccountId, $contactId, $userAccountType);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    $stmt = $this->con->prepare("SELECT contact_user_account_type FROM contacts WHERE contact_id = ?;");
                    $stmt->bind_param("i", $contactId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($contactUserAccountType);
                        $stmt->fetch();
                        $stmt->close();
                        return $contactUserAccountType;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else {
                    $stmt->close();
                    /*Check for reverse*/
                    $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE contact_user_account_id = ? 
                    AND contact_id = ? AND contact_user_account_type = ?;");
                    $stmt->bind_param("iis", $userPrimeId, $contactId, $userAccountType);
                    if ($stmt->execute()) {
                        $stmt->store_result();
                        if ($stmt->num_rows > 0) {
                            $stmt->close();
                            $stmt = $this->con->prepare("SELECT contact_user_account_type FROM contacts WHERE contact_id = ?;");
                            $stmt->bind_param("i", $contactId);
                            if ($stmt->execute()) {
                                $stmt->bind_result($contactUserAccountType);
                                $stmt->fetch();
                                $stmt->close();
                                return $contactUserAccountType;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    } else {
                        $stmt->close();
                        return false;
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

    public function listOfBirthdaysToday($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $chat = new chat();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $isDeleted = 0;
            $iterator = 0;
            $responseListOfUserBirthdays = array();
            $queryListOfUserBirthdays = "select contact_id, contact_user_prime_id ,contact_user_account_id,
            contact_user_account_type from contacts where is_deleted = $isDeleted and
            and user_account_type = '$userAccountType' and user_account_id = $userAccountId and 
            user_prime_id = $userPrimeId order by date_created desc;";
            $resultListOfUserBirthdays = mysqli_query($this->con, $queryListOfUserBirthdays);
            while ($row = mysqli_fetch_array($resultListOfUserBirthdays)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['contact_user_prime_id'];
                $contactUserAccountId = $row['contact_user_account_id'];
                $contactUserAccountType = $row['contact_user_account_type'];

                if ($user->getIsDeletedFromUserAccountIdAndUserAccountType($contactUserAccountId, $contactUserAccountType) > 0) {
                    /*Do nothing*/
                } else {
                    $contactDateOfBirth = $user->getDateOfBirthFromUserPrimeId($contactUserPrimeId);

                    $current_month = date("n");
                    $current_day = date("j");

                    // date of birth
                    $dob = strtotime($contactDateOfBirth);
                    $dob_month = date("n", $dob);
                    $dob_day = date("j", $dob);

                    if ($current_month == $dob_month) {
                        if ($current_day == $dob_day) {
                            if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                                $hasChat = 1;
                                $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                                $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                                $chatRoom = $chat->getRoomFromChatId($chatId);
                            } else {
                                $hasChat = 0;
                                $chatId = 0;
                                $chatRoom = "";
                            }

                            $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                            $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                            $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                            $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                            $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                            $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                            $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                }
                                    break;
                            }


                            array_push($responseListOfUserBirthdays, array(
                                '1' => $contactId, // contact_id
                                '2' => $hasChat, // has_chat
                                '3' => $chatId, // chat_id
                                '4' => $chatRoom, // chat_room
                                '5' => $contactUserPrimeId, // user_prime_id
                                '6' => $contactUserAccountId, // user_account_id
                                '7' => $contactUserSubAccountType, // user_sub_account_type
                                '8' => $contactUserName, // user_name
                                '9' => $contactUserEmail, // user_email
                                'a' => $contactUserStatus, // user_status
                                'b' => $contactUserAbb, // user_abb
                                'c' => $contactUserHasProfilePic, // user_has_profile_pic
                                'd' => $contactUserProfilePicLink, // user_profile_pic
                                'e' => $contactUserRectanglePicLink, // user_profile_pic_rectangle
                                'f' => $contactUserOnline, // user_online
                                'g' => $contactUserLastSeen // user_last_seen
                            ));
                            $iterator++;
                        }
                    }
                }
            }

            $queryListOfUserBirthdays = "select contact_id, contact_user_prime_id ,contact_user_account_id,
            contact_user_account_type from contacts where is_deleted = $isDeleted and
            and contact_user_account_type = '$userAccountType' and contact_user_account_id = $userAccountId and 
            contact_user_prime_id = $userPrimeId order by date_created desc;";
            $resultListOfUserBirthdays = mysqli_query($this->con, $queryListOfUserBirthdays);
            while ($row = mysqli_fetch_array($resultListOfUserBirthdays)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['contact_user_prime_id'];
                $contactUserAccountId = $row['contact_user_account_id'];
                $contactUserAccountType = $row['contact_user_account_type'];

                if ($user->getIsDeletedFromUserAccountIdAndUserAccountType($contactUserAccountId, $contactUserAccountType) > 0) {
                    /*Do nothing*/
                } else {
                    $contactDateOfBirth = $user->getDateOfBirthFromUserPrimeId($contactUserPrimeId);

                    $current_month = date("n");
                    $current_day = date("j");

                    // date of birth
                    $dob = strtotime($contactDateOfBirth);
                    $dob_month = date("n", $dob);
                    $dob_day = date("j", $dob);

                    if ($current_month == $dob_month) {
                        if ($current_day == $dob_day) {
                            if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                                $hasChat = 1;
                                $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                                $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                                $chatRoom = $chat->getRoomFromChatId($chatId);
                            } else {
                                $hasChat = 0;
                                $chatId = 0;
                                $chatRoom = "";
                            }

                            $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                            $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                            $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                            $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                            $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                            $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                            $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                }
                                    break;
                            }


                            array_push($responseListOfUserBirthdays, array(
                                '1' => $contactId, // contact_id
                                '2' => $hasChat, // has_chat
                                '3' => $chatId, // chat_id
                                '4' => $chatRoom, // chat_room
                                '5' => $contactUserPrimeId, // user_prime_id
                                '6' => $contactUserAccountId, // user_account_id
                                '7' => $contactUserSubAccountType, // user_sub_account_type
                                '8' => $contactUserName, // user_name
                                '9' => $contactUserEmail, // user_email
                                'a' => $contactUserStatus, // user_status
                                'b' => $contactUserAbb, // user_abb
                                'c' => $contactUserHasProfilePic, // user_has_profile_pic
                                'd' => $contactUserProfilePicLink, // user_profile_pic
                                'e' => $contactUserRectanglePicLink, // user_profile_pic_rectangle
                                'f' => $contactUserOnline, // user_online
                                'g' => $contactUserLastSeen // user_last_seen
                            ));
                            $iterator++;
                        }
                    }
                }
            }

            function compareByName($a, $b)
            {
                return strcmp($a["user_name"], $b["user_name"]);
            }

            if (isset($responseListOfUserBirthdays)) {
                usort($responseListOfUserBirthdays, 'compareByName');
                return $responseListOfUserBirthdays;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addContact($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                               $userPrimeId, $userAccountId, $userSubAccountType)
    {

        try {
            if ($this->contactExists($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                if ($this->contactExistsNonDeleted($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    return false;
                } else {
                    $contactId = $this->getContactIdFromDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $newIsDeleted = 0;
                    $this->setIsDeletedFromContactId($newIsDeleted, $contactId);
                    return true;
                }
            } else {
                if ($this->checkIfConnectionRequestExistsFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $connectionRequestId = $this->getConnectionRequestIdFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromConnectionRequestId($connectionRequestId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $requestPending = $this->getRequestPendingFromConnectionRequestId($connectionRequestId);
                        if ($requestPending > 0) {
                            return false;
                        } else {
                            $requestAccepted = $this->getRequestAcceptedFromConnectionRequestId($connectionRequestId);
                            if ($requestAccepted > 0) {
                                return false;
                            } else {
                                $requestPending = 1;
                                if ($this->setRequestPendingFromConnectionRequestId($requestPending, $connectionRequestId)) {
                                    $this->notifyUserOfContactConnectionRequest($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    $requestAccepted = 0;
                    $requestPending = 1;
                    $isDeleted = 0;
                    $stmt = $this->con->prepare("INSERT INTO connection_request (request_accepted, request_pending,
                    user_prime_id, user_account_id,user_account_type,
                    connection_user_prime_id,connection_user_account_id,connection_user_account_type,
                    is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
                    $user = new user();
                    $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserSubAccountType);
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    $dateCreated = getServerTimeComplete();

                    $stmt->bind_param("iiiisiisiss", $requestAccepted, $requestPending,
                        $userPrimeId, $userAccountId, $userAccountType,
                        $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType,
                        $isDeleted, $dateCreated, $dateCreated);
                    // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                    if ($stmt->execute()) {
                        $stmt->close();
                        $this->notifyUserOfContactConnectionRequest($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function connectionRequest($connectionRequestId, $requestApproved, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getRequestPendingFromConnectionRequestId($connectionRequestId) > 0) {
                $requestPending = 0;
                $stmt = $this->con->prepare("UPDATE connection_request SET request_pending = ?,request_accepted = ?, 
                date_modified = ? WHERE connection_request.connection_user_account_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisi", $requestPending, $requestApproved, $dateModified, $connectionRequestId);
                if ($stmt->execute()) {
                    $stmt->fetch();
                    $stmt->close();
                    $this->notifyUserOfContactConnectionRequestResult($requestApproved, $connectionRequestId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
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

    private function checkIfConnectionRequestExistsFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserSubAccountType);
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT connection_request_id FROM connection_request WHERE connection_user_prime_id = ? AND 
            connection_user_account_id = ? AND connection_user_account_type = ? AND user_prime_id = ? AND user_account_id = ? AND 
            user_account_type = ? AND is_deleted = ?;");
            $stmt->bind_param("iisiisi", $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType,
                $userPrimeId, $userAccountId, $userAccountType, $isDeleted);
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

    private function checkIfActiveConnectionRequestExistsFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserSubAccountType);
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $requestPending = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT connection_request_id FROM connection_request WHERE connection_user_prime_id = ? AND 
            connection_user_account_id = ? AND connection_user_account_type = ? AND user_prime_id = ? AND user_account_id = ? AND 
            user_account_type = ? AND is_deleted = ? AND request_pending = ?;");
            $stmt->bind_param("iisiisii", $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType,
                $userPrimeId, $userAccountId, $userAccountType, $isDeleted, $requestPending);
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

    private function getConnectionRequestIdFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserSubAccountType);
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT connection_request_id FROM connection_request WHERE connection_user_prime_id = ? AND 
            connection_user_account_id = ? AND connection_user_account_type = ? AND user_prime_id = ? AND user_account_id = ? AND 
            user_account_type = ? AND is_deleted = ?;");
            $stmt->bind_param("iisiisi", $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType,
                $userPrimeId, $userAccountId, $userAccountType, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($connectionRequestId);
                $stmt->fetch();
                $stmt->close();
                return $connectionRequestId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getActiveConnectionRequestIdFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $contactUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($contactUserSubAccountType);
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $isDeleted = 0;
            $requestPending = 1;
            $stmt = $this->con->prepare("SELECT connection_request_id FROM connection_request WHERE connection_user_prime_id = ? AND 
            connection_user_account_id = ? AND connection_user_account_type = ? AND user_prime_id = ? AND user_account_id = ? AND 
            user_account_type = ? AND is_deleted = ? AND request_pending = ?;");
            $stmt->bind_param("iisiisii", $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType,
                $userPrimeId, $userAccountId, $userAccountType, $isDeleted, $requestPending);
            if ($stmt->execute()) {
                $stmt->bind_result($connectionRequestId);
                $stmt->fetch();
                $stmt->close();
                return $connectionRequestId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRequestPendingFromConnectionRequestId($connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT request_pending FROM connection_request WHERE connection_request_id = ?;");
            $stmt->bind_param("i", $connectionRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($requestPending);
                $stmt->fetch();
                $stmt->close();
                return $requestPending;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRequestAcceptedFromConnectionRequestId($connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT request_accepted FROM connection_request WHERE connection_request_id = ?;");
            $stmt->bind_param("i", $connectionRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($requestAccepted);
                $stmt->fetch();
                $stmt->close();
                return $requestAccepted;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setRequestPendingFromConnectionRequestId($requestPending, $connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE connection_request SET request_pending = ?, date_modified = ? 
            WHERE connection_request_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $requestPending, $dateModified, $connectionRequestId);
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

    public function getIndividualContact($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $chat = new chat();
            $user = new user();
            $contacts = new contacts();

            if ($this->contactExistsNonDeleted($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                $hasConnectionRequest = 0;
                $isConnected = 1;
                $connectionIsPending = 0;
                $contactId = $this->getContactIdFromDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                    $hasChat = 1;
                    $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                    $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                    $chatRoom = $chat->getRoomFromChatId($chatId);
                } else {
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";
                }

                $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);

                $contactNumber = $contacts->isContactOneOrTwoFromContactId($contactId, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($contactNumber == 1) {
                    $currentUserHasBlocked = $contacts->getIsBlockedOneFromContactId($contactId);
                    $currentUserHasBeenBlocked = $contacts->getIsBlockedTwoFromContactId($contactId);
                } else {
                    $currentUserHasBlocked = $contacts->getIsBlockedTwoFromContactId($contactId);
                    $currentUserHasBeenBlocked = $contacts->getIsBlockedOneFromContactId($contactId);
                }

                $individualContact = array(
                    '1' => $contactId,
                    '2' => $isConnected,
                    '3' => $hasConnectionRequest,
                    '4' => $connectionIsPending,
                    '5' => $hasChat,
                    '6' => $chatId,
                    '7' => $chatRoom,
                    '8' => $contactUserPrimeId,
                    '9' => $contactUserAccountId,
                    'a' => $contactUserSubAccountType,
                    'b' => $contactUserName,
                    'c' => $contactUserEmail,
                    'd' => $contactUserStatus,
                    'e' => $contactUserAbb,
                    'f' => $contactUserHasProfilePic,
                    'g' => $contactUserProfilePicLink,
                    'h' => $contactUserRectanglePicLink,
                    'i' => $contactUserOnline,
                    'j' => $contactUserLastSeen,
                    'k' => $currentUserHasBlocked,
                    'l' => $currentUserHasBeenBlocked
                );
                return $individualContact;
            } else {
                if ($this->checkIfActiveConnectionRequestExistsFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    /*Connection request sent*/
                    $hasConnectionRequest = 0;
                    $isConnected = 0;
                    $connectionIsPending = 1;
                    $contactId = $this->getContactIdFromDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";

                    $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                    $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                    $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                    $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);

                    $individualContact = array(
                        '1' => $contactId,
                        '2' => $isConnected,
                        '3' => $hasConnectionRequest,
                        '4' => $connectionIsPending,
                        '5' => $hasChat,
                        '6' => $chatId,
                        '7' => $chatRoom,
                        '8' => $contactUserPrimeId,
                        '9' => $contactUserAccountId,
                        'a' => $contactUserSubAccountType,
                        'b' => $contactUserName,
                        'c' => $contactUserEmail,
                        'd' => $contactUserStatus,
                        'e' => $contactUserAbb,
                        'f' => $contactUserHasProfilePic,
                        'g' => $contactUserProfilePicLink,
                        'h' => $contactUserRectanglePicLink,
                        'i' => $contactUserOnline,
                        'j' => $contactUserLastSeen,
                        'k' => 0,
                        'l' => 0
                    );
                    return $individualContact;
                } else if ($this->checkIfActiveConnectionRequestExistsFromUserDetails($userPrimeId, $userAccountId, $userSubAccountType,
                    /*Connection request pending - You have a connection request*/

                    $contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType)
                ) {
                    $connectionRequestId = $this->getActiveConnectionRequestIdFromUserDetails($userPrimeId, $userAccountId, $userSubAccountType,
                        $contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $hasConnectionRequest = 1;
                    $isConnected = 0;
                    $connectionIsPending = 0;
                    $contactId = $this->getContactIdFromDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";

                    $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                    $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                    $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                    $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);

                    $individualContact = array(
                        '1' => $contactId,
                        '2' => $isConnected,
                        '3' => $hasConnectionRequest,
                        '4' => $connectionIsPending,
                        '5' => $hasChat,
                        '6' => $chatId,
                        '7' => $chatRoom,
                        '8' => $contactUserPrimeId,
                        '9' => $contactUserAccountId,
                        'a' => $contactUserSubAccountType,
                        'b' => $contactUserName,
                        'c' => $contactUserEmail,
                        'd' => $contactUserStatus,
                        'e' => $contactUserAbb,
                        'f' => $contactUserHasProfilePic,
                        'g' => $contactUserProfilePicLink,
                        'h' => $contactUserRectanglePicLink,
                        'i' => $contactUserOnline,
                        'j' => $contactUserLastSeen,
                        'k' => 0,
                        'l' => 0,
                        'm' => $connectionRequestId
                    );
                    return $individualContact;
                } else {
                    $hasConnectionRequest = 0;
                    $isConnected = 0;
                    $connectionIsPending = 0;
                    $contactId = 0;
                    $hasChat = 0;
                    $chatId = 0;
                    $chatRoom = "";

                    $contactUserEmail = $user->getEmailIdFromUserId($user->getUserIdFromPrimeId($contactUserPrimeId));
                    $contactUserStatus = $user->getPrimeUserStatus($contactUserPrimeId);
                    $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                    $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                    $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                    $contactUserRectanglePicLink = $user->getPrimeUserRectanglePic($contactUserPrimeId);

                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                    $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);

                    $individualContact = array(
                        '1' => $contactId,
                        '2' => $isConnected,
                        '3' => $hasConnectionRequest,
                        '4' => $connectionIsPending,
                        '5' => $hasChat,
                        '6' => $chatId,
                        '7' => $chatRoom,
                        '8' => $contactUserPrimeId,
                        '9' => $contactUserAccountId,
                        'a' => $contactUserSubAccountType,
                        'b' => $contactUserName,
                        'c' => $contactUserEmail,
                        'd' => $contactUserStatus,
                        'e' => $contactUserAbb,
                        'f' => $contactUserHasProfilePic,
                        'g' => $contactUserProfilePicLink,
                        'h' => $contactUserRectanglePicLink,
                        'i' => $contactUserOnline,
                        'j' => $contactUserLastSeen,
                        'k' => 0,
                        'l' => 0
                    );
                    return $individualContact;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyUserOfContactConnectionRequest($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $notification = new notifications();

            $approverUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $userPrimeId = $contactUserPrimeId;
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userAccountId = $contactUserAccountId;
            $userSubAccountType = $contactUserSubAccountType;

            $contentTitle = "Connection request - New request";
            $contentText = $approverUserName . " has made a connection request.";

            $messageHasImage = 0;
            $messageImageLink = "";
            $currentUserIsPrime = 1;

            /* SMS NOT SENT */
            $typeId = "new_connection_request";

            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Co";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "contacts";

            if ($messageHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $messageImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            if ($currentUserIsPrime > 0) {
                $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            } else {
                $schoolId = 0;
                $schoolTitle = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyUserOfContactConnectionRequestResult($requestApproved, $connectionRequestId,
                                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $notification = new notifications();

            $approverUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $userPrimeId = $this->getUserPrimeIdFromConnectionRequestId($connectionRequestId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userAccountId = $this->getUserAccountIdFromConnectionRequestId($connectionRequestId);
            $userAccountType = $this->getUserAccountTypeFromConnectionRequestId($connectionRequestId);
            $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);

            if ($requestApproved > 0) {
                $contentTitle = "Connection request - Has been accepted";
                $contentText = $approverUserName . " has accepted your connection request." . $approverUserName . "'s contact details has been added in your contacts.'";
            } else {
                $contentTitle = "Connection request - Has been denied";
                $contentText = $approverUserName . " has denied your connection request.";
            }

            $messageHasImage = 0;
            $messageImageLink = "";
            $currentUserIsPrime = 1;

            /* SMS NOT SENT */
            $typeId = "connection_request_result";

            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Co";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "contacts";

            if ($messageHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $messageImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            if ($currentUserIsPrime > 0) {
                $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            } else {
                $schoolId = 0;
                $schoolTitle = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromConnectionRequestId($connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM connection_request WHERE connection_request_id = ?;");
            $stmt->bind_param("i", $connectionRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromConnectionRequestId($connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM connection_request WHERE connection_request_id = ?;");
            $stmt->bind_param("i", $connectionRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($userPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $userPrimeId;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserAccountIdFromConnectionRequestId($connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM connection_request WHERE connection_request_id = ?;");
            $stmt->bind_param("i", $connectionRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($userAccountId);
                $stmt->fetch();
                $stmt->close();
                return $userAccountId;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserAccountTypeFromConnectionRequestId($connectionRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_type FROM connection_request 
            WHERE connection_request_id = ?;");
            $stmt->bind_param("i", $connectionRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($userAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userAccountType;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function isContactOneOrTwoFromContactId($contactId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $stmt = $this->con->prepare("SELECT contact_id FROM contacts WHERE user_prime_id = ?
            AND user_account_id = ? AND user_account_type = ? AND contact_id = ?;");
            $stmt->bind_param("iisi", $userPrimeId, $userAccountId, $userAccountType,
                $contactId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return 1;
                } else {
                    $stmt->close();
                    return 2;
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

    private function getIsBlockedOneFromContactId($contactId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_blocked_one FROM contacts WHERE contact_id = ?;");
            $stmt->bind_param("i", $contactId);
            if ($stmt->execute()) {
                $stmt->bind_result($isBlockedOne);
                $stmt->fetch();
                $stmt->close();
                return $isBlockedOne;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsBlockedTwoFromContactId($contactId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_blocked_two FROM contacts WHERE contact_id = ?;");
            $stmt->bind_param("i", $contactId);
            if ($stmt->execute()) {
                $stmt->bind_result($isBlockedTwo);
                $stmt->fetch();
                $stmt->close();
                return $isBlockedTwo;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsBlockedOneFromContactId($isBlocked, $contactId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE contacts SET is_blocked_one = ?, date_modified = ? WHERE contact_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isBlocked, $dateModified, $contactId);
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

    public function setIsBlockedTwoFromContactId($isBlocked, $contactId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE contacts SET is_blocked_two = ?, date_modified = ? WHERE contact_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isBlocked, $dateModified, $contactId);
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


    public function blockUser($contactId, $isBlocked, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($isBlocked > 0) {
                $isBlocked = 0;
            } else {
                $isBlocked = 1;
            }

            $contacts = new contacts();
            $contactNumber = $contacts->isContactOneOrTwoFromContactId($contactId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($contactNumber == 1) {
                return $contacts->setIsBlockedOneFromContactId($isBlocked, $contactId);
            } else {
                return $contacts->setIsBlockedTwoFromContactId($isBlocked, $contactId);
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectContactToAddToChat($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $chat = new chat();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $responseContacts = array();

            $isDeleted = 0;

            $queryListOfUserContacts = "select contact_id, contact_user_prime_id, contact_user_account_id, contact_user_account_type 
            from contacts where user_prime_id = $userPrimeId and user_account_id = $userAccountId and user_account_type = '$userAccountType' 
            and is_deleted = $isDeleted;";
            $resultListOfUserContacts = mysqli_query($this->con, $queryListOfUserContacts);


            $queryListOfUserReverseContacts = "select contact_id, user_prime_id, user_account_id, user_account_type 
            from contacts where contact_user_prime_id = $userPrimeId and contact_user_account_id = $userAccountId 
            and contact_user_account_type = '$userAccountType' and is_deleted = $isDeleted;";
            $resultListOfUserReverseContacts = mysqli_query($this->con, $queryListOfUserReverseContacts);

            while ($row = mysqli_fetch_array($resultListOfUserContacts)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['contact_user_prime_id'];
                $contactUserAccountId = $row['contact_user_account_id'];
                $contactUserAccountType = $row['contact_user_account_type'];
                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);
                if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType)) {
                    if ($chat->checkIfUserCanBeAddedToChatFromUserDetails($chatId, $userPrimeId,
                        $userAccountId, $userSubAccountType)
                    ) {
                        $canAdd = 1;
                    } else {
                        $canAdd = 0;
                    }
                } else {
                    $canAdd = 1;
                }

                if ($canAdd > 0) {
                    $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                    $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                    if ($contactUserOnline > 0) {
                        $contactUserLastSeen = "Online";
                    } else {
                        $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                        $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                    }
                    $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                    switch ($userAccountType) {
                        case "student": {
                            switch ($contactUserAccountType) {
                                case "student":
                                case "exstudent":
                                case "guardian": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "teacher":
                                case "staff":
                                case "principal":
                                case "schooladmin":
                                case "main":
                                case "trustee": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "teacher": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "staff": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "principal": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "schooladmin": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "exstudent": {
                            switch ($contactUserAccountType) {
                                case "student":
                                case "exstudent":
                                case "guardian": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "teacher":
                                case "staff":
                                case "principal":
                                case "schooladmin":
                                case "main":
                                case "trustee": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "guardian": {
                            switch ($contactUserAccountType) {
                                case "guardian":
                                case "exstudent": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "teacher":
                                case "staff":
                                case "principal":
                                case "schooladmin":
                                case "main":
                                case "trustee": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "main": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "trustee": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        default: {
                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            if ($contactUserHasProfilePic > 0) {
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = "";
                            } else {
                                $contactUserProfilePicLink = "";
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                        }
                            break;
                    }

                    array_push($responseContacts, array(
                        '1' => $contactId,
                        '2' => $contactUserName,
                        '3' => $contactUserLastSeen,
                        '4' => $contactUserHasProfilePic,
                        '5' => $contactUserProfilePicLink,
                        '6' => $contactUserAbb,
                        '7' => $contactUserSubAccountType,
                        '8' => $contactUserOnline,
                        '9' => 6
                    ));
                }
            }

            while ($row = mysqli_fetch_array($resultListOfUserReverseContacts)) {
                $contactId = $row['contact_id'];
                $contactUserPrimeId = $row['user_prime_id'];
                $contactUserAccountId = $row['user_account_id'];
                $contactUserAccountType = $row['user_account_type'];
                if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType)) {
                    /*Do nothing*/
                } else {
                    $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                    $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                    if ($contactUserOnline > 0) {
                        $contactUserLastSeen = "Online";
                    } else {
                        $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                        $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                    }
                    $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                    switch ($userAccountType) {
                        case "student": {
                            switch ($contactUserAccountType) {
                                case "student":
                                case "exstudent":
                                case "guardian": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "teacher":
                                case "staff":
                                case "principal":
                                case "schooladmin":
                                case "main":
                                case "trustee": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "teacher": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "staff": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "principal": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "schooladmin": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "exstudent": {
                            switch ($contactUserAccountType) {
                                case "student":
                                case "exstudent":
                                case "guardian": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "teacher":
                                case "staff":
                                case "principal":
                                case "schooladmin":
                                case "main":
                                case "trustee": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "guardian": {
                            switch ($contactUserAccountType) {
                                case "guardian":
                                case "exstudent": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "teacher":
                                case "staff":
                                case "principal":
                                case "schooladmin":
                                case "main":
                                case "trustee": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "main": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        case "trustee": {
                            switch ($contactUserAccountType) {
                                case "teacher":
                                case "schooladmin":
                                case "exstudent":
                                case "principal":
                                case "staff":
                                case "trustee": {
                                    $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                    $contactUserHasProfilePic = 1;
                                    $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                    $contactUserAbb = "";
                                }
                                    break;

                                case "student":
                                case "guardian":
                                case "main": {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }
                        }
                            break;

                        default: {
                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            if ($contactUserHasProfilePic > 0) {
                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                $contactUserAbb = "";
                            } else {
                                $contactUserProfilePicLink = "";
                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                            }
                        }
                            break;
                    }

                    array_push($responseContacts, array(
                        '1' => $contactId,
                        '2' => $contactUserName,
                        '3' => $contactUserLastSeen,
                        '4' => $contactUserHasProfilePic,
                        '5' => $contactUserProfilePicLink,
                        '6' => $contactUserAbb,
                        '7' => $contactUserSubAccountType,
                        '8' => $contactUserOnline,
                        '9' => 6
                    ));
                }
            }

            function compareByName($a, $b)
            {
                return strcmp($a["2"], $b["2"]);
            }

            usort($responseContacts, 'compareByName');

            if (isset($responseContacts)) {
                return $responseContacts;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectContactToAddToConversationGame($conversationGameId, $userPrimeId,
                                                         $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $conversations = new conversations();

            if ($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                $userAccountId, $userSubAccountType)
            ) {
                $conversationPlayerId = $conversations->getNonDeletedConversationPlayerIdFromConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $conversationCreatorPlayerId = $conversations->getCreatorConversationPlayerIdFromConversationGameId($conversationGameId);

                if ($conversationPlayerId === $conversationCreatorPlayerId) {
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    $responseContacts = array();

                    $isDeleted = 0;

                    $queryListOfUserContacts = "select contact_id, contact_user_prime_id, contact_user_account_id, contact_user_account_type 
                    from contacts where user_prime_id = $userPrimeId and user_account_id = $userAccountId and user_account_type = '$userAccountType' 
                    and is_deleted = $isDeleted;";
                    $resultListOfUserContacts = mysqli_query($this->con, $queryListOfUserContacts);

                    $queryListOfUserReverseContacts = "select contact_id, user_prime_id, user_account_id, user_account_type 
                    from contacts where contact_user_prime_id = $userPrimeId and contact_user_account_id = $userAccountId 
                    and contact_user_account_type = '$userAccountType' and is_deleted = $isDeleted;";
                    $resultListOfUserReverseContacts = mysqli_query($this->con, $queryListOfUserReverseContacts);

                    while ($row = mysqli_fetch_array($resultListOfUserContacts)) {
                        $contactId = $row['contact_id'];
                        $contactUserPrimeId = $row['contact_user_prime_id'];
                        $contactUserAccountId = $row['contact_user_account_id'];
                        $contactUserAccountType = $row['contact_user_account_type'];
                        $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);
                        if ($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $contactUserPrimeId,
                            $contactUserAccountId, $contactUserSubAccountType)
                        ) {
                            /*Do nothing*/
                        } else {
                            $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                            $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                            if ($contactUserOnline > 0) {
                                $contactUserLastSeen = "Online";
                            } else {
                                $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                                $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                            }
                            $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                            switch ($userAccountType) {
                                case "student": {
                                    switch ($contactUserAccountType) {
                                        case "student":
                                        case "exstudent":
                                        case "guardian": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "teacher":
                                        case "staff":
                                        case "principal":
                                        case "schooladmin":
                                        case "main":
                                        case "trustee": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "teacher": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "staff": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "principal": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "schooladmin": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "exstudent": {
                                    switch ($contactUserAccountType) {
                                        case "student":
                                        case "exstudent":
                                        case "guardian": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "teacher":
                                        case "staff":
                                        case "principal":
                                        case "schooladmin":
                                        case "main":
                                        case "trustee": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "guardian": {
                                    switch ($contactUserAccountType) {
                                        case "guardian":
                                        case "exstudent": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "teacher":
                                        case "staff":
                                        case "principal":
                                        case "schooladmin":
                                        case "main":
                                        case "trustee": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "main": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "trustee": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }

                            array_push($responseContacts, array(
                                '1' => $contactId,
                                '2' => $contactUserName,
                                '3' => $contactUserLastSeen,
                                '4' => $contactUserHasProfilePic,
                                '5' => $contactUserProfilePicLink,
                                '6' => $contactUserAbb,
                                '7' => $contactUserSubAccountType,
                                '8' => $contactUserOnline,
                                '9' => 6
                            ));
                        }
                    }

                    while ($row = mysqli_fetch_array($resultListOfUserReverseContacts)) {
                        $contactId = $row['contact_id'];
                        $contactUserPrimeId = $row['user_prime_id'];
                        $contactUserAccountId = $row['user_account_id'];
                        $contactUserAccountType = $row['user_account_type'];
                        $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);
                        if ($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $contactUserPrimeId,
                            $contactUserAccountId, $contactUserSubAccountType)
                        ) {
                            /*Do nothing*/
                        } else {
                            $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                            $contactUserOnline = $user->getUserOnlineFromUserId($contactUserId);
                            if ($contactUserOnline > 0) {
                                $contactUserLastSeen = "Online";
                            } else {
                                $contactUserLastSeen = $user->getUserLastSeen($contactUserId);
                                $contactUserLastSeen = getTimeAgo($contactUserLastSeen);
                            }
                            $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

                            switch ($userAccountType) {
                                case "student": {
                                    switch ($contactUserAccountType) {
                                        case "student":
                                        case "exstudent":
                                        case "guardian": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "teacher":
                                        case "staff":
                                        case "principal":
                                        case "schooladmin":
                                        case "main":
                                        case "trustee": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "teacher": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "staff": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "principal": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "schooladmin": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "exstudent": {
                                    switch ($contactUserAccountType) {
                                        case "student":
                                        case "exstudent":
                                        case "guardian": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "teacher":
                                        case "staff":
                                        case "principal":
                                        case "schooladmin":
                                        case "main":
                                        case "trustee": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "guardian": {
                                    switch ($contactUserAccountType) {
                                        case "guardian":
                                        case "exstudent": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "teacher":
                                        case "staff":
                                        case "principal":
                                        case "schooladmin":
                                        case "main":
                                        case "trustee": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "main": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                case "trustee": {
                                    switch ($contactUserAccountType) {
                                        case "teacher":
                                        case "schooladmin":
                                        case "exstudent":
                                        case "principal":
                                        case "staff":
                                        case "trustee": {
                                            $contactUserName = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                                            $contactUserHasProfilePic = 1;
                                            $contactUserProfilePicLink = $user->getPrimeUserSquarePic($contactUserPrimeId);
                                            $contactUserAbb = "";
                                        }
                                            break;

                                        case "student":
                                        case "guardian":
                                        case "main": {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;

                                        default: {
                                            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            if ($contactUserHasProfilePic > 0) {
                                                $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                                $contactUserAbb = "";
                                            } else {
                                                $contactUserProfilePicLink = "";
                                                $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                            }
                                        }
                                            break;
                                    }
                                }
                                    break;

                                default: {
                                    $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    $contactUserHasProfilePic = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    if ($contactUserHasProfilePic > 0) {
                                        $contactUserProfilePicLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactUserAbb = "";
                                    } else {
                                        $contactUserProfilePicLink = "";
                                        $contactUserAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                    }
                                }
                                    break;
                            }

                            array_push($responseContacts, array(
                                '1' => $contactId,
                                '2' => $contactUserName,
                                '3' => $contactUserLastSeen,
                                '4' => $contactUserHasProfilePic,
                                '5' => $contactUserProfilePicLink,
                                '6' => $contactUserAbb,
                                '7' => $contactUserSubAccountType,
                                '8' => $contactUserOnline,
                                '9' => 6
                            ));
                        }
                    }

                    function compareByName($a, $b)
                    {
                        return strcmp($a["2"], $b["2"]);
                    }

                    usort($responseContacts, 'compareByName');

                    if (isset($responseContacts)) {
                        return $responseContacts;
                    } else {
                        return false;
                    }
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

    public function viewContactWithContactId($contactId, $userPrimeId, $userAccountId,
                                             $userSubAccountType)
    {
        try {
            $contacts = new contacts();
            $chat = new chat();
            $user = new user();

            $response = array();
            $response['2'] = 0; // has contact request
            $response['3'] = 0; // has active contact request
            $response['5'] = 0; // connectionRequestId
            $response['6'] = 0; // activeConnectionRequestId

            $response['7'] = ""; // user_status
            $response['a'] = ""; // user_name
            $response['b'] = 0; // user_has_square_pic
            $response['c'] = 0; // user_has_rectangle_pic
            $response['d'] = ""; // user_square_pic_link
            $response['e'] = ""; // user_rectangle_pic_link
            $response['f'] = ""; // user_abb

            $response['g'] = 0; // is_blocked
            $response['h'] = 0; // email
            $response['i'] = 0; // contactIdExistsInChat
            $response['j'] = 0; // chatId
            $response['k'] = "";
            $response['o'] = 0; //  $isBlockedByContactUser

            $response['1'] = 1; // contact exists
            $response['4'] = $contactId; // contactId

            $contactUserPrimeId = $contacts->getMirrorUserPrimeIdFromUserPrimeId($contactId,$userPrimeId);
            $contactUserAccountId = $contacts->getMirrorUserAccountIdFromUserAccountId($contactId,$userAccountId,$userSubAccountType);
            $contactUserAccountType = $contacts->getMirrorUserAccountTypeFromUserAccountType($contactId,$userAccountId,$userSubAccountType);
            $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType,$userAccountId);

            $response['l'] = $contactUserPrimeId;
            $response['m'] = $contactUserAccountId;
            $response['n'] = $contactUserSubAccountType;

            $contactNumber = $contacts->isContactOneOrTwoFromContactId($contactId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($contactNumber > 1) {
                $isBlocked = $contacts->getIsBlockedTwoFromContactId($contactId);
                $isBlockedByContactUser = $contacts->getIsBlockedOneFromContactId($contactId);
            } else {
                $isBlocked = $contacts->getIsBlockedOneFromContactId($contactId);
                $isBlockedByContactUser = $contacts->getIsBlockedTwoFromContactId($contactId);
            }

            if (is_bool($isBlocked)) {
                $response['g'] = 0;
            } else {
                $response['g'] = $isBlocked;
            }

            if (is_bool($isBlockedByContactUser)) {
                $response['o'] = 0;
            } else {
                $response['o'] = $isBlockedByContactUser;
            }

            $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);

            $response['h'] = $user->getEmailIdFromUserId($contactUserId);

            $response['7'] = $user->getPrimeUserStatus($contactUserPrimeId);
            $userHasSquarePic = $user->getPrimeUserHasImageFromPrimeUserId($contactUserPrimeId);
            $response['b'] = $userHasSquarePic;
            if ($userHasSquarePic > 0) {
                $userSquarePic = $user->getPrimeUserSquarePic($contactUserPrimeId);
            } else {
                $userSquarePic = "";
            }

            $response['d'] = $userSquarePic;

            $response['a'] = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
            $response['f'] = $user->getPrimeUserAbbFromPrimeUserId($contactUserPrimeId);

            $userHasRectanglePic = $user->getUserHomeRectangleImageSetFromUserPrimeId($contactUserPrimeId);
            $response['c'] = $userHasRectanglePic;

            if ($userHasRectanglePic > 0) {
                $userRectanglePic = $user->getPrimeUserRectanglePic($contactUserPrimeId);
            } else {
                $userRectanglePic = "";
            }

            $response['e'] = $userRectanglePic;

            if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                $chatId = $chat->getChatIdFromContactChatId($contactChatId);

                $chatRoom = $chat->getRoomFromChatId($chatId);

                $response['i'] = 1;
                $response['j'] = $chatId;
                $response['k'] = $chatRoom;
            } else {
                $response['i'] = 0;
                $response['j'] = 0;
            }

            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function viewContactWithoutContactId($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $contacts = new contacts();
            $chat = new chat();
            $user = new user();

            $response = array();
            $response['1'] = 0; // contact exists
            $response['2'] = 0; // has contact request
            $response['3'] = 0; // has active contact request
            $response['4'] = 0; // contactId
            $response['5'] = 0; // connectionRequestId
            $response['6'] = 0; // activeConnectionRequestId

            $response['7'] = ""; // user_status
            $response['a'] = ""; // user_name
            $response['b'] = 0; // user_has_square_pic
            $response['c'] = 0; // user_has_rectangle_pic
            $response['d'] = ""; // user_square_pic_link
            $response['e'] = ""; // user_rectangle_pic_link
            $response['f'] = ""; // user_abb

            $response['g'] = 0; // is_blocked
            $response['h'] = 0; // email
            $response['i'] = 0; // contactIdExistsInChat
            $response['j'] = 0; // chatId
            $response['k'] = ""; // chatRoom
            $response['o'] = 0; //  $isBlockedByContactUser

            $response['l'] = $contactUserPrimeId;
            $response['m'] = $contactUserAccountId;
            $response['n'] = $contactUserSubAccountType;

            if ($contacts->contactExists($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                $contactId = $contacts->getContactIdFromDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType);

                $response['1'] = 1;
                $response['4'] = $contactId;

                $contactNumber = $contacts->isContactOneOrTwoFromContactId($contactId, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($contactNumber > 1) {
                    $isBlocked = $contacts->getIsBlockedTwoFromContactId($contactId);
                    $isBlockedByContactUser = $contacts->getIsBlockedOneFromContactId($contactId);
                } else {
                    $isBlocked = $contacts->getIsBlockedOneFromContactId($contactId);
                    $isBlockedByContactUser = $contacts->getIsBlockedTwoFromContactId($contactId);
                }

                if (is_bool($isBlocked)) {
                    $response['g'] = 0;
                } else {
                    $response['g'] = $isBlocked;
                }

                if (is_bool($isBlockedByContactUser)) {
                    $response['o'] = 0;
                } else {
                    $response['o'] = $isBlockedByContactUser;
                }

                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);

                $response['h'] = $user->getEmailIdFromUserId($contactUserId);

                $response['7'] = $user->getPrimeUserStatus($contactUserPrimeId);
                $userHasSquarePic = $user->getPrimeUserHasImageFromPrimeUserId($contactUserPrimeId);
                $response['b'] = $userHasSquarePic;
                if ($userHasSquarePic > 0) {
                    $userSquarePic = $user->getPrimeUserSquarePic($contactUserPrimeId);
                } else {
                    $userSquarePic = "";
                }

                $response['d'] = $userSquarePic;

                $response['a'] = $user->getUserNameFromUserPrimeId($contactUserPrimeId);
                $response['f'] = $user->getPrimeUserAbbFromPrimeUserId($contactUserPrimeId);

                $userHasRectanglePic = $user->getUserHomeRectangleImageSetFromUserPrimeId($contactUserPrimeId);
                $response['c'] = $userHasRectanglePic;

                if ($userHasRectanglePic > 0) {
                    $userRectanglePic = $user->getPrimeUserRectanglePic($contactUserPrimeId);
                } else {
                    $userRectanglePic = "";
                }

                $response['e'] = $userRectanglePic;

                if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                    $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                    $chatId = $chat->getChatIdFromContactChatId($contactChatId);
                    $chatRoom = $chat->getRoomFromChatId($chatId);

                    $response['i'] = 1;
                    $response['j'] = $chatId;
                    $response['k'] = $chatRoom;
                } else {
                    $response['i'] = 0;
                    $response['j'] = 0;
                }

                $contactUserPrimeId = $contacts->getMirrorUserPrimeIdFromUserPrimeId($contactId,$userPrimeId);
                $contactUserAccountId = $contacts->getMirrorUserAccountIdFromUserAccountId($contactId,$userAccountId,$userSubAccountType);
                $contactUserAccountType = $contacts->getMirrorUserAccountTypeFromUserAccountType($contactId,$userAccountId,$userSubAccountType);
                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType,$userAccountId);

                $response['l'] = $contactUserPrimeId;
                $response['m'] = $contactUserAccountId;
                $response['n'] = $contactUserSubAccountType;

            } else {
                $response['1'] = 0;
                $response['4'] = 0;

                if ($contacts->checkIfConnectionRequestExistsFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $connectionRequestId = $contacts->getConnectionRequestIdFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    $requestPending = $contacts->getRequestPendingFromConnectionRequestId($connectionRequestId);
                    if ($requestPending > 0) {
                        $response['2'] = 1;
                        $response['5'] = $connectionRequestId;
                    } else {
                        $response['2'] = 0;
                        $response['5'] = 0;
                    }
                }

                if ($contacts->checkIfActiveConnectionRequestExistsFromUserDetails($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $activeConnectionRequestId = $contacts->getActiveConnectionRequestIdFromUserDetails($contactUserPrimeId, $contactUserAccountId,
                        $contactUserSubAccountType, $userPrimeId, $userAccountId, $userSubAccountType);

                    $requestPending = $contacts->getRequestPendingFromConnectionRequestId($activeConnectionRequestId);
                    if ($requestPending > 0) {
                        $response['3'] = 1;
                        $response['6'] = $activeConnectionRequestId;
                    } else {
                        $response['3'] = 0;
                        $response['6'] = 0;
                    }
                }
            }

            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

}
