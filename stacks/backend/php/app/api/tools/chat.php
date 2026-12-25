<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class chat
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'contacts.php';
        require_once 'classes.php';
        require_once 'division.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'school.php';
        require_once 'teacher.php';
        require_once 'staff.php';
        require_once 'principal.php';
        require_once 'exStudent.php';
        require_once 'notifications.php';
        require_once 'general.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    /* Chat type
    fixed_student_class
    fixed_student_division
    fixed_guardians_class
    fixed_guardians_division
    fixed_teachers
    fixed_employees
    fixed_staff
    fixed_ex_student_school
    fixed_ex_student_class
    fixed_ex_student_division
    contact
    group
    */

    public function createChat($schoolId, $chatRoom, $chatTitle,
                               $chatDescription, $chatImageLink, $chatType,
                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();

            $result = array();
            $result['error'] = true;
            $result['error_message'] = "";

            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $chatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();
                $isCreator = 1;
                $chatUserId = $this->createChatUserFromChatIdAndUserDetailsAndReturnChatUserId($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if (is_bool($chatUserId)) {
                    $result['error'] = true;
                    $result['error_message'] = "Error while creating chat user";
                } else {
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    if (strcasecmp($userAccountType, 'student') == 0) {
                        $chatIsActive = $this->checkIfChatIsActiveFromStudentId($userAccountId);
                    } else {
                        $chatIsActive = 1;
                    }

                    $result['error'] = false;
                    $result['chat_user_id'] = $chatUserId;
                    $result['chat_id'] = $chatId;
                    $result['chat_is_active'] = $chatIsActive;
                }

                return $result;
            } else {
                $result['error'] = true;
                $result['error_message'] = $stmt->error;
                $stmt->close();
                return $result;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateChat($chatId, $chatTitle, $chatDescription, $chatImageLink,
                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $result = array();
            $result['error'] = true;
            $result['error_message'] = "";

            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                $result['error'] = true;
                $result['error_message'] = "Chat deleted";
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        $result['error'] = true;
                        $result['error_message'] = "Chat user deleted";
                    } else {
                        $stmt = $this->con->prepare("UPDATE chat SET title = ?, description = ?, chat_image_link = ?,
                        date_modified = ? WHERE chat.chat_id = ?;");
                        $dateModified = getServerTimeComplete();
                        $stmt->bind_param("ssssi", $chatTitle, $chatDescription, $chatImageLink, $dateModified, $chatId);
                        if ($stmt->execute()) {
                            $stmt->close();
                            $this->notifyChatChangesMadeMyUser($chatId, $chatUserId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $result['error'] = false;
                            $result['chat_user_id'] = $chatUserId;
                            $result['chat_id'] = $chatId;
                        } else {
                            $stmt->close();
                            $result['error'] = true;
                            $result['error_message'] = "Server error";
                        }
                    }
                } else {
                    $result['error'] = true;
                    $result['error_message'] = "User does not exists";
                }
            }
            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfChats($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $contacts = new contacts();
        $general = new general();
        $timeRightNow = getServerTimeComplete();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        $leftByUser = 0;
        $queryListOfChats = "SELECT chat_user_id, chat_id, is_admin, blocked_by_user, mute_by_user, message_read_count, is_creator 
        FROM chat_users where user_prime_id = $userPrimeId  and left_by_user = $leftByUser and user_account_id = $userAccountId 
        and user_account_type = '$userAccountType' order by date_modified desc;";
        $resultListOfChats = mysqli_query($this->con, $queryListOfChats);
        $responseListOfFixedChats = array();
        $responseListOfOtherChats = array();
        while ($row = mysqli_fetch_array($resultListOfChats)) {
            $chatUserId = $row['chat_user_id'];
            $chatId = $row['chat_id'];
            $isAdmin = $row['is_admin'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            $messageReadCount = $row['message_read_count'];
            $isCreator = $row['is_creator'];

            $chatType = $this->getChatTypeFromChatId($chatId);
            $totalMessageReadCount = $this->getTotalMessageCountFromChatId($chatId);
            $unReadMessageCount = $totalMessageReadCount - $messageReadCount;
            $lastMessage = $this->getLastMessageFromChatId($chatId);
            $chatRoom = $this->getRoomFromChatId($chatId);

            $chatDateModifiedTemp = $this->getDateModifiedFromChatId($chatId);

            $chatDateModified = strtotime($chatDateModifiedTemp);

            $timeRightNow = strtotime($timeRightNow);
            $lastUpdateTime = $timeRightNow - $chatDateModified;

            if ($this->isChatTypeContactFromChatId($chatId)) {
                $description = "";
                $contactId = $this->getContactIdFromChatId($chatId);
                $contactUserPrimeId = $contacts->getMirrorUserPrimeIdFromUserPrimeId($contactId, $userPrimeId);
                $contactUserAccountId = $contacts->getMirrorUserAccountIdFromUserAccountId($contactId, $userAccountId, $userAccountType);
                $contactUserAccountType = $contacts->getMirrorUserAccountTypeFromUserAccountType($contactId, $userAccountId, $userAccountType);
                $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);
                $chatHasImage = $user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                $chatImageLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                $chatAbb = $user->getOfficialUserAbb($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
                $chatOnline = $user->getUserOnlineFromUserId($contactUserId);

                $title = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);

                if ($chatOnline > 0) {
                    $chatLastSeen = "Online";
                } else {
                    $chatLastSeen = $user->getUserLastSeen($contactUserId);
                    $chatLastSeen = getTimeAgo($chatLastSeen);
                }

                $chatUserSubAccountType = $contactUserSubAccountType;

                if ($isCreator > 0) {
                    $createdBy = "You";
                } else {
                    $createdBy = $title;
                }
            } else {
                $title = $this->getTitleFromChatId($chatId);
                $description = $this->getDescriptionFromChatId($chatId);
                $chatHasImage = 1;
                $chatImageLink = $this->getChatImageLinkFromChatId($chatId);
                $chatAbb = "Cha";

                if ($lastUpdateTime < 10) {
                    $chatOnline = 1;
                    $chatLastSeen = "Online";
                } else {
                    $chatOnline = 0;
                    $chatLastSeen = getTimeAgo($chatDateModifiedTemp);
                }

                if ($this->isChatTypeFixedFromChatId($chatId)) {
                    $chatUserSubAccountType = "Main";
                    $createdBy = $school->getPrimeSchoolTitle($schoolId);
                } else {
                    if ($isCreator > 0) {
                        $chatUserSubAccountType = $userSubAccountType;
                        $createdBy = "You";
                    } else {
                        $chatUserSubAccountType = $this->getCreatedByUserSubAccountTypeFromChatId($chatId);
                        $chatUserPrimeId = $this->getCreatedByUserPrimeIdFromChatId($chatId);
                        $chatUserAccountId = $this->getCreatedByUserAccountIdFromChatId($chatId);

                        $createdBy = $user->getOfficialUserName($chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                    }
                }
            }

            if (strcasecmp($userAccountType, 'student') == 0) {
                $chatIsActive = $this->checkIfChatIsActiveFromStudentId($userAccountId);
            } else {
                $chatIsActive = 1;
            }

            if ($this->isChatTypeFixedFromChatId($chatId)) {
                array_push($responseListOfFixedChats, array(
                    '1' => $chatUserId, // chat_user_id
                    '2' => $chatId, // chat_id
                    '3' => $isAdmin, // is_admin
                    '4' => $blockedByUser, // blocked_by_user
                    '5' => $muteByUser, // mute_by_user
                    '6' => $unReadMessageCount, // un_read_message_count
                    '7' => $lastMessage, // last_message
                    '8' => $chatRoom, // chat_room
                    '9' => $chatIsActive, // chat_is_active
                    'a' => $title, // title
                    'b' => $description, // description
                    'c' => $chatHasImage, // chat_has_image
                    'd' => $chatImageLink, // chat_image_link
                    'e' => $chatAbb, // chat_abb
                    'f' => $chatType, // chat_type
                    'g' => $chatLastSeen, // chat_last_seen
                    'h' => $chatOnline, // chat_online
                    'chat_date_modified' => $chatDateModified, // chat_date_modified
                    'i' => $chatUserSubAccountType, // chat_circle_color
                    'j' => $createdBy
                ));
            } else {
                array_push($responseListOfOtherChats, array(
                    '1' => $chatUserId, // chat_user_id
                    '2' => $chatId, // chat_id
                    '3' => $isAdmin, // is_admin
                    '4' => $blockedByUser, // blocked_by_user
                    '5' => $muteByUser, // mute_by_user
                    '6' => $unReadMessageCount, // un_read_message_count
                    '7' => $lastMessage, // last_message
                    '8' => $chatRoom, // chat_room
                    '9' => $chatIsActive, // chat_is_active
                    'a' => $title, // title
                    'b' => $description, // description
                    'c' => $chatHasImage, // chat_has_image
                    'd' => $chatImageLink, // chat_image_link
                    'e' => $chatAbb, // chat_abb
                    'f' => $chatType, // chat_type
                    'g' => $chatLastSeen, // chat_last_seen
                    'h' => $chatOnline, // chat_online
                    'chat_date_modified' => $chatDateModified, // chat_date_modified
                    'i' => $chatUserSubAccountType, // chat_circle_color
                    'j' => $createdBy
                ));
            }
        }

        if (isset($responseListOfFixedChats) &&
            isset($responseListOfOtherChats)
        ) {
            $responseListOfFixedChats = $general->valSortDes($responseListOfFixedChats, 'chat_date_modified');
            $responseListOfOtherChats = $general->valSortDes($responseListOfOtherChats, 'chat_date_modified');

            foreach ($responseListOfFixedChats as $key => $subArr) {
                unset($subArr['chat_date_modified']);
                $responseListOfFixedChats[$key] = $subArr;
            }

            foreach ($responseListOfOtherChats as $key => $subArr) {
                unset($subArr['chat_date_modified']);
                $responseListOfOtherChats[$key] = $subArr;
            }

            $json = array(
                '1' => $responseListOfFixedChats,
                '2' => $responseListOfOtherChats
            );
            return $json;
        } else {
            return false;
        }
    }

    public function listOfChatUsers($chatId)
    {
        try {
            $users = new user();
            $responseListOfChatUsers = array();

            $leftByUser = 0;
            $isDeleted = 0;
            $blockedByUser = 0;
            $queryListOfChatUsers = "SELECT chat_user_id, is_admin, is_creator, user_prime_id, 
            user_account_id, user_sub_account_type, date_created FROM chat_users 
            where chat_id = $chatId and left_by_user = $leftByUser and is_deleted = $isDeleted 
            and blocked_by_user = $blockedByUser order by date_created desc;";
            $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
            while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
                $chatUserId = $row['chat_user_id'];
                $isAdmin = $row['is_admin'];
                $isCreator = $row['is_creator'];
                $chatUserPrimeId = $row['user_prime_id'];
                $chatUserAccountId = $row['user_account_id'];
                $chatUserSubAccountType = $row['user_sub_account_type'];
                $dateCreated = $row['date_created'];

                $joinedAgo = getTimeAgo($dateCreated);

                $userName = $users->getOfficialUserName($chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                $userStatus = $users->getPrimeUserStatus($chatUserPrimeId);
                $userHasProfilePic = $users->getOfficialUserHasPic($chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                $userProfilePic = $users->getOfficialUserPic($chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                $userAbb = $users->getOfficialUserAbb($chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                $userId = $users->getUserIdFromPrimeId($chatUserPrimeId);
                $isUserOnline = $users->isUserOnline($userId);
                if ($isUserOnline) {
                    $isUserOnline = 1;
                    $lastSeen = "Online";
                } else {
                    $isUserOnline = 0;
                    $lastSeen = $users->getUserLastSeen($userId);
                    $lastSeen = getTimeAgo($lastSeen);
                }

                array_push($responseListOfChatUsers, array(
                    '1' => $chatUserId,
                    '2' => $isCreator,
                    '3' => $isAdmin,
                    '5' => $userName,
                    '6' => $userStatus,
                    '7' => $userHasProfilePic,
                    '8' => $userProfilePic,
                    '9' => $userAbb,
                    'a' => $isUserOnline,
                    'b' => $lastSeen,
                    'c' => $joinedAgo,
                    'd' => $chatUserPrimeId,
                    'e' => $chatUserAccountId,
                    'f' => $chatUserSubAccountType
                ));
            }

            if (isset($responseListOfChatUsers)) {
                return $responseListOfChatUsers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                                $schoolId, $userId, $userPrimeId,
                                $userAccountId, $userSubAccountType)
    {
        try {
            // echo "Reached chatMessage"."\r\n";

            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                // echo "Reached getIsDeletedFromChatId 1"."\r\n";
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    // echo "Reached checkIfUserExistsInChatFromUserDetails 1"."\r\n";
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $leftByUser = $this->getLeftByUserFromChatUserId($chatUserId);
                        if ($leftByUser > 0) {
                            return false;
                        } else {
                            $isBlockedByUser = $this->getIsBlockedByUserFromChatUserId($chatUserId);
                            if ($isBlockedByUser > 0) {
                                return false;
                            } else {
                                $stmt = $this->con->prepare("INSERT INTO chat_messages (chat_id, chat_user_id, message, message_type, 
                                message_firebase_id,date_created,school_id) VALUES (?,?,?,?,?,?,?);");
                                $dateCreated = getServerTimeComplete();
                                $stmt->bind_param("iissssi", $chatId, $chatUserId, $messageText, $messageType, $messageFirebaseId,
                                    $dateCreated, $schoolId);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                    $user = new user();
                                    $chat = new chat();
                                    $lastMessage = $user->getLastMessage($messageText, $messageType);
                                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                                    $lastMessage = $userName . " - " . $lastMessage;

                                    $chat->addTotalMessageCountAndSetLastMessageFromChatId($chatId, $lastMessage);
                                    $chat->setMessageReadCountFromChatId($chatId, $chatUserId);

                                    $chat->iAmInThisChat($chatId, $userId, $userPrimeId,
                                        $userAccountId, $userSubAccountType);

                                    $chat->notifyChatUserOfNewChatMessage($schoolId, $chatId, $chatUserId, $messageType, $messageText,
                                        $lastMessage, $userPrimeId, $userAccountId, $userSubAccountType);
                                    return true;
                                } else {
                                    $stmt->close();
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addChatUser($chatId, $contactId,
                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $leftByUser = $this->getLeftByUserFromChatUserId($chatUserId);
                        if ($leftByUser > 0) {
                            return false;
                        } else {
                            $isBlockedByUser = $this->getIsBlockedByUserFromChatUserId($chatUserId);
                            if ($isBlockedByUser > 0) {
                                return false;
                            } else {
                                $isAdmin = $this->getIsAdminFromChatUserId($chatUserId);
                                if ($isAdmin > 0) {
                                    $contacts = new contacts();
                                    $user = new user();
                                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                                    $contactUserPrimeId = $contacts->getMirrorUserPrimeIdFromUserPrimeId($contactId, $userPrimeId);
                                    $contactUserAccountId = $contacts->getMirrorUserAccountIdFromUserAccountId($contactId, $userAccountId, $userAccountType);
                                    $contactUserAccountType = $contacts->getMirrorUserAccountTypeFromUserAccountType($contactId, $userAccountId, $userAccountType);
                                    $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);
                                    if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType)) {
                                        $contactChatUserId = $this->getChatUserIdFromUserDetails($chatId, $contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
                                        $contactLeftByUser = $this->getLeftByUserFromChatUserId($contactChatUserId);
                                        if ($contactLeftByUser > 0) {
                                            $contactBlockedByUser = $this->getIsBlockedByUserFromChatUserId($contactChatUserId);
                                            if ($contactBlockedByUser > 0) {
                                                return false;
                                            } else {
                                                $contactLeftByUser = 0;
                                                if ($this->setLeftByUserFromChatUserId($contactLeftByUser, $contactChatUserId)) {
                                                    $this->notifyChatOfNewUserAddition($chatId, $chatUserId, $contactChatUserId,
                                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                                    return true;
                                                } else {
                                                    return false;
                                                }
                                            }
                                        } else {
                                            return false;
                                        }
                                    } else {
                                        $isCreator = 0;
                                        $isAdmin = 0;
                                        $leftByUser = 0;
                                        $blockedByUser = 0;
                                        $muteByUser = 0;
                                        $messageReadCount = $this->getTotalMessageCountFromChatId($chatId);
                                        $isDeleted = 0;

                                        $stmt = $this->con->prepare("INSERT INTO chat_users (chat_id, user_prime_id, user_account_id, user_account_type, 
                                        user_sub_account_type,is_creator,is_admin,left_by_user,blocked_by_user,mute_by_user,message_read_count,
                                        date_created,is_deleted,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                        $dateCreated = getServerTimeComplete();
                                        $stmt->bind_param("iiissiiiiiisis", $chatId, $contactUserPrimeId, $contactUserAccountId, $contactUserAccountType,
                                            $contactUserSubAccountType, $isCreator, $isAdmin, $leftByUser, $blockedByUser, $muteByUser, $messageReadCount,
                                            $dateCreated, $isDeleted, $dateCreated);
                                        if ($stmt->execute()) {
                                            $contactChatUserId = mysqli_insert_id($this->con);
                                            $stmt->close();
                                            $this->notifyChatOfNewUserAddition($chatId, $chatUserId, $contactChatUserId,
                                                $userPrimeId, $userAccountId, $userSubAccountType);
                                            return true;
                                        } else {
                                            $stmt->close();
                                            return false;
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeChatUser($chatId, $removedChatUserId,
                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $leftByUser = $this->getLeftByUserFromChatUserId($chatUserId);
                        if ($leftByUser > 0) {
                            return false;
                        } else {
                            $isBlockedByUser = $this->getIsBlockedByUserFromChatUserId($chatUserId);
                            if ($isBlockedByUser > 0) {
                                return false;
                            } else {
                                $isAdmin = $this->getIsAdminFromChatUserId($chatUserId);
                                if ($isAdmin > 0) {
                                    $removedChatUserLeftByUser = $this->getLeftByUserFromChatUserId($removedChatUserId);
                                    if ($removedChatUserLeftByUser > 0) {
                                        return true;
                                    } else {
                                        $leftByUser = 1;
                                        if ($this->setLeftByUserFromChatUserId($leftByUser, $removedChatUserId)) {
                                            $this->notifyChatUsersOfUserRemoval($chatId, $chatUserId, $removedChatUserId,
                                                $userPrimeId, $userAccountId, $userSubAccountType);
                                            return true;
                                        } else {
                                            return false;
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeChatUserAdmin($chatId, $adminChatUserId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $leftByUser = $this->getLeftByUserFromChatUserId($chatUserId);
                        if ($leftByUser > 0) {
                            return false;
                        } else {
                            $isBlockedByUser = $this->getIsBlockedByUserFromChatUserId($chatUserId);
                            if ($isBlockedByUser > 0) {
                                return false;
                            } else {
                                $isAdmin = $this->getIsAdminFromChatUserId($chatUserId);
                                if ($isAdmin > 0) {
                                    $adminChatUserLeftByUser = $this->getLeftByUserFromChatUserId($adminChatUserId);
                                    if ($adminChatUserLeftByUser > 0) {
                                        return false;
                                    } else {
                                        $adminChatUserIsAdmin = $this->getIsAdminFromChatUserId($adminChatUserId);
                                        if ($adminChatUserIsAdmin > 0) {
                                            return true;
                                        } else {
                                            $adminChatUserIsAdmin = 1;
                                            if ($this->setIsAdminFromChatUserId($adminChatUserIsAdmin, $adminChatUserId)) {
                                                $this->notifyChatUsersOfUserAdminCreation($chatId, $chatUserId, $adminChatUserId,
                                                    $userPrimeId, $userAccountId, $userSubAccountType);
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeChatUserAdmin($chatId, $adminChatUserId,
                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $leftByUser = $this->getLeftByUserFromChatUserId($chatUserId);
                        if ($leftByUser > 0) {
                            return false;
                        } else {
                            $isBlockedByUser = $this->getIsBlockedByUserFromChatUserId($chatUserId);
                            if ($isBlockedByUser > 0) {
                                return false;
                            } else {
                                $isAdmin = $this->getIsAdminFromChatUserId($chatUserId);
                                if ($isAdmin > 0) {
                                    $adminChatUserLeftByUser = $this->getLeftByUserFromChatUserId($adminChatUserId);
                                    if ($adminChatUserLeftByUser > 0) {
                                        return false;
                                    } else {
                                        $adminChatUserIsAdmin = $this->getIsAdminFromChatUserId($adminChatUserId);
                                        if ($adminChatUserIsAdmin > 0) {
                                            $adminChatUserIsAdmin = 0;
                                            if ($this->setIsAdminFromChatUserId($adminChatUserIsAdmin, $adminChatUserId)) {
                                                $this->notifyChatUsersOfUserAdminRemoval($chatId, $chatUserId, $adminChatUserId,
                                                    $userPrimeId, $userAccountId, $userSubAccountType);
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        } else {
                                            return true;
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function leaveChat($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $leftByUser = 1;
                        if ($this->setLeftByUserFromChatUserId($leftByUser, $chatUserId)) {
                            if ($this->chatHasActiveUsersFromChatId($chatId)) {
                                /* Do nothing */
                            } else {
                                $isDeleted = 1;
                                $this->setIsDeletedFromChatId($isDeleted, $chatId);
                            }
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function blockChat($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $currentIsBlockedByUser = $this->getIsBlockedByUserFromChatUserId($chatUserId);
                        if ($currentIsBlockedByUser > 0) {
                            $isBlockedByUser = 0;
                        } else {
                            $isBlockedByUser = 1;
                        }

                        if ($this->setIsBlockedByUserFromChatUserId($isBlockedByUser, $chatUserId)) {
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function muteChat($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromChatId($chatId) > 0) {
                return false;
            } else {
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        $currentMuteByUser = $this->getMuteByUserFromChatUserId($chatUserId);
                        if ($currentMuteByUser > 0) {
                            $muteByUser = 0;
                        } else {
                            $muteByUser = 1;
                        }

                        if ($this->setMuteByUserFromChatUserId($muteByUser, $chatUserId)) {
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($isCreator > 0) {
                $isAdmin = 1;
            } else {
                $isAdmin = 0;
            }


            $leftByUser = 0;
            $blockedByUser = 0;
            $muteByUser = 0;
            $totalMessageCount = $this->getTotalMessageCountFromChatId($chatId);
            $isDeleted = 0;

            $stmt = $this->con->prepare("INSERT INTO chat_users (chat_id, is_creator, is_admin, left_by_user, 
            blocked_by_user,mute_by_user,message_read_count,
            user_prime_id, user_account_id, user_account_type,
            user_sub_account_type,date_created,date_modified,is_deleted) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiiissssi", $chatId, $isCreator, $isAdmin, $leftByUser, $blockedByUser,
                $muteByUser, $totalMessageCount, $userPrimeId,
                $userAccountId, $userAccountType, $userSubAccountType, $dateCreated, $dateCreated, $isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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


    private function createChatUserFromChatIdAndUserDetailsAndReturnChatUserId($chatId, $isCreator, $userPrimeId,
                                                                               $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($isCreator > 0) {
                $isAdmin = 1;
            } else {
                $isAdmin = 0;
            }


            $leftByUser = 0;
            $blockedByUser = 0;
            $muteByUser = 0;
            $totalMessageCount = $this->getTotalMessageCountFromChatId($chatId);
            $isDeleted = 0;

            $stmt = $this->con->prepare("INSERT INTO chat_users (chat_id, is_creator, is_admin, left_by_user, 
            blocked_by_user,mute_by_user,message_read_count,
            user_prime_id, user_account_id, user_account_type,
            user_sub_account_type,date_created,date_modified,is_deleted) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiiissssi", $chatId, $isCreator, $isAdmin, $leftByUser, $blockedByUser,
                $muteByUser, $totalMessageCount, $userPrimeId,
                $userAccountId, $userAccountType, $userSubAccountType, $dateCreated, $dateCreated, $isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatUserId = mysqli_insert_id($this->con);
                $stmt->close();
                return $chatUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function addTotalMessageCountAndSetLastMessageFromChatId($chatId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat SET total_message_count = (total_message_count + 1),last_message = ?,date_modified = ? 
            WHERE chat.chat_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                echo 'reached addTotalMessageCountAndSetLastMessageFromChatId error ' . $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setMessageReadCountFromChatId($chatId, $chatUserId)
    {
        try {
            $totalMessageCount = $this->getTotalMessageCountFromChatId($chatId);
            $stmt = $this->con->prepare("UPDATE chat_users SET message_read_count = ?,date_modified = ? 
            WHERE chat_users.chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $chatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                echo 'reached addTotalMessageCountAndSetLastMessageFromChatId error ' . $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addFixedChatsStudent($studentId, $schoolClassId, $schoolDivId)
    {
        try {
            $classes = new classes();
            $division = new division();
            $student = new student();

            $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            if ($classes->getHasStudentChatRoomFromSchoolClassId($schoolClassId) > 0) {
                $chatType = "fixed_student_class";
                $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $studentId, $userSubAccountType);
            }

            if ($division->getHasStudentChatRoomFromSchoolDivId($schoolDivId) > 0) {
                $chatType = "fixed_student_division";
                $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $studentId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addFixedChatsGuardian($guardianId, $schoolClassId, $schoolDivId)
    {
        try {
            $classes = new classes();
            $division = new division();
            $guardian = new guardian();

            $userPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
            $userSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianId);

            if ($classes->getHasGuardianChatRoomFromSchoolClassId($schoolClassId)) {
                $chatType = "fixed_guardians_class";
                $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $guardianId, $userSubAccountType);
            }

            if ($division->getHasGuardianChatRoomFromSchoolDivId($schoolDivId)) {
                $chatType = "fixed_guardians_division";
                $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $guardianId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addFixedChatsTeacher($teacherId, $schoolId)
    {
        try {
            $school = new school();
            $teacher = new teacher();
            $userPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $userSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

            if ($school->getHasTeacherChatRoomFromSchoolId($schoolId) > 0) {
                $chatType = "fixed_teachers";
                $chatId = $this->getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $teacherId, $userSubAccountType);
            }

            if ($school->getHasEmployeeChatRoomFromSchoolId($schoolId)) {
                $chatType = "fixed_employees";
                $chatId = $this->getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $teacherId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addFixedChatsStaff($staffId, $schoolId)
    {
        try {
            $school = new school();
            $staff = new staff();
            $chat = new chat();

            $userPrimeId = $staff->getUserPrimeIdFromStaffId($staffId);
            $userSubAccountType = $staff->getUserSubAccountTypeFromStaffId($staffId);

            if ($school->getHasStaffChatRoomFromSchoolId($schoolId) > 0) {
                $chatType = "fixed_staff";
                $chatId = $chat->getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                $chat->addUserToFixedChat($chatId, $userPrimeId, $staffId, $userSubAccountType);
            }

            if ($school->getHasEmployeeChatRoomFromSchoolId($schoolId)) {
                $chatType = "fixed_employees";
                $chatId = $chat->getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                $chat->addUserToFixedChat($chatId, $userPrimeId, $staffId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addFixedChatsPrincipal($principalId, $schoolId)
    {
        try {
            $school = new school();
            $principal = new principal();
            $userPrimeId = $principal->getUserPrimeIdFromPrincipalId($principalId);
            $userSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($principalId);

            if ($school->getHasEmployeeChatRoomFromSchoolId($schoolId)) {
                $chatType = "fixed_employees";
                $chatId = $this->getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $principalId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addFixedChatsExStudent($exStudentId, $schoolId)
    {
        try {
            $school = new school();
            $exStudent = new exStudent();
            $userPrimeId = $exStudent->getUserPrimeIdFromExStudentId($exStudentId);
            $userSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($exStudentId);
            $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentId($exStudentId);
            $exStudentDivisionId = $exStudent->getExStudentDivisionIdFromExStudentId($exStudentId);

            if ($school->getHasExStudentChatRoomFromSchoolId($schoolId) > 0) {
                $chatType = "fixed_ex_student_school";
                $chatId = $this->getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
            }

            if ($exStudent->getHasExStudentChatRoomFromExStudentClassId($exStudentClassId) > 0) {
                $chatType = "fixed_ex_student_class";
                $chatId = $this->getChatIdOfFixedChatFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
            }

            if ($exStudent->getHasExStudentChatRoomFromExStudentDivisionId($exStudentDivisionId) > 0) {
                $chatType = "fixed_ex_student_division";
                $chatId = $this->getChatIdOfFixedChatFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeSchoolClassFixedChatsStudent($studentId, $currentStudentSchoolClassId)
    {
        $student = new student();
        $guardian = new guardian();
        $classes = new classes();

        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $chatType = "fixed_student_class";
        if ($classes->getHasStudentChatRoomFromSchoolClassId($currentStudentSchoolClassId) > 0) {
            if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType)) {
                $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType);
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $leftByUser = 1;
                        $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                    }
                }
            }
        }

        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        switch ($numberOfGuardians) {
            case 0: {

            }
                break;

            case 1: {
                $chatType = "fixed_guardians_class";

                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($currentStudentSchoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType);
                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }
                    }
                }
            }
                break;

            case 2: {
                $chatType = "fixed_guardians_class";

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($currentStudentSchoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                    }
                }
            }
                break;

            case 3: {
                $chatType = "fixed_guardians_class";

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($currentStudentSchoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                    }
                }
            }
                break;

            case 4: {
                $chatType = "fixed_guardians_class";

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($currentStudentSchoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($currentStudentSchoolClassId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                        $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                        $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                    }
                }
            }
                break;
        }
    }

    public function addSchoolClassFixedChatsStudent($studentId, $schoolClassId)
    {
        $student = new student();
        $guardian = new guardian();
        $classes = new classes();

        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $chatType = "fixed_student_class";
        if ($classes->getHasStudentChatRoomFromSchoolClassId($schoolClassId) > 0) {
            if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId, $chatType)) {
                $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        $leftByUser = 0;
                        $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                    } else {
                        /*Do nothing*/
                    }
                } else {
                    $this->addUserToFixedChat($chatId, $userPrimeId, $studentId, $userSubAccountType);
                }
            }
        }

        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        switch ($numberOfGuardians) {
            case 0: {

            }
                break;

            case 1: {
                $chatType = "fixed_guardians_class";

                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($schoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);
                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }
                    }
                }
            }
                break;

            case 2: {
                $chatType = "fixed_guardians_class";

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($schoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                        }

                    }
                }
            }
                break;

            case 3: {
                $chatType = "fixed_guardians_class";

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($schoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                        }

                    }
                }
            }
                break;

            case 4: {
                $chatType = "fixed_guardians_class";

                if ($classes->getHasGuardianChatRoomFromSchoolClassId($schoolClassId) > 0) {
                    if ($this->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                        }

                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                        $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                        $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType);
                        }

                    }
                }
            }
                break;
        }
    }

    public function removeSchoolDivFixedChatsStudent($studentId, $currentStudentSchoolDivId)
    {
        $student = new student();
        $guardian = new guardian();
        $division = new division();

        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $chatType = "fixed_student_division";
        if ($division->getHasStudentChatRoomFromSchoolDivId($currentStudentSchoolDivId) > 0) {
            if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType)) {
                $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType);
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $leftByUser = 1;
                        $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                    }
                }
            }
        }

        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        switch ($numberOfGuardians) {
            case 0: {

            }
                break;

            case 1: {
                $chatType = "fixed_guardians_division";

                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                if ($division->getHasGuardianChatRoomFromSchoolDivId($currentStudentSchoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType);
                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }
                    }
                }
            }
                break;

            case 2: {
                $chatType = "fixed_guardians_division";

                if ($division->getHasGuardianChatRoomFromSchoolDivId($currentStudentSchoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                    }
                }
            }
                break;

            case 3: {
                $chatType = "fixed_guardians_division";

                if ($division->getHasGuardianChatRoomFromSchoolDivId($currentStudentSchoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                    }
                }
            }
                break;

            case 4: {
                $chatType = "fixed_guardians_division";

                if ($division->getHasGuardianChatRoomFromSchoolDivId($currentStudentSchoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($currentStudentSchoolDivId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                        $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                        $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                $leftByUser = 1;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            }
                        }

                    }
                }
            }
                break;
        }
    }

    public function addSchoolDivFixedChatsStudent($studentId, $schoolDivId)
    {
        $student = new student();
        $guardian = new guardian();
        $division = new division();

        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $chatType = "fixed_student_division";
        if ($division->getHasStudentChatRoomFromSchoolDivId($schoolDivId) > 0) {
            if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $studentId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        $leftByUser = 0;
                        $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                    } else {
                        /*Do nothing*/
                    }
                } else {
                    $this->addUserToFixedChat($chatId, $userPrimeId, $studentId, $userSubAccountType);
                }
            }
        }

        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        switch ($numberOfGuardians) {
            case 0: {

            }
                break;

            case 1: {
                $chatType = "fixed_guardians_division";

                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                if ($division->getHasGuardianChatRoomFromSchoolDivId($schoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }
                    }
                }
            }
                break;

            case 2: {
                $chatType = "fixed_guardians_division";

                if ($division->getHasGuardianChatRoomFromSchoolDivId($schoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                        }

                    }
                }
            }
                break;

            case 3: {
                $chatType = "fixed_guardians_division";

                if ($division->getHasGuardianChatRoomFromSchoolDivId($schoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                        }

                    }
                }
            }
                break;

            case 4: {
                $chatType = "fixed_guardians_division";

                if ($division->getHasGuardianChatRoomFromSchoolDivId($schoolDivId) > 0) {
                    if ($this->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                        $chatId = $this->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);

                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType);
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType);
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType);
                        }

                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                        $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                        $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                        if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType)) {
                            $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType);
                            $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                            if ($isDeleted > 0) {
                                $leftByUser = 0;
                                $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->addUserToFixedChat($chatId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType);
                        }

                    }
                }
            }
                break;
        }
    }

    public function checkIfChatIsActiveFromStudentId($userAccountId)
    {
        try {
            $student = new student();
            $classes = new classes();

            $schoolClassId = $student->getSchoolClassIdFromStudentId($userAccountId);
            $chatHasTimeLimit = $classes->getChatHasTimeLimitFromSchoolClassId($schoolClassId);

            if ($chatHasTimeLimit > 0) {
                $timeRightNow = getServerTimeComplete();
                $timeRightNowStrt = strtotime($timeRightNow);

                $todayDate = getTodayDate();

                $chatTimeStart = $classes->getChatTimeStartFromSchoolClassId($schoolClassId);
                $chatTimeStart = $todayDate . " " . $chatTimeStart;
                $chatTimeStart = strtotime($chatTimeStart);

                $chatTimeEnd = $classes->getChatTimeEndFromSchoolClassId($schoolClassId);
                $chatTimeEnd = $todayDate . " " . $chatTimeEnd;
                $chatTimeEnd = strtotime($chatTimeEnd);

                if ($timeRightNowStrt > $chatTimeStart && $timeRightNowStrt < $chatTimeEnd) {
                    return 1;
                } else {
                    return 0;
                }
            } else {
                return 1;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 1;
        }
    }

    public function checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId,
                                                           $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_user_id FROM chat_users WHERE chat_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $chatId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function checkIfUserCanBeAddedToChatFromUserDetails($chatId, $userPrimeId,
                                                               $userAccountId, $userSubAccountType)
    {
        try {
            $isBlocked = 0;
            $leftByUser = 1;
            $stmt = $this->con->prepare("SELECT chat_user_id FROM chat_users WHERE chat_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ? AND blocked_by_user = ? AND left_by_user = ?;");
            $stmt->bind_param("iiisii", $chatId, $userPrimeId,
                $userAccountId, $userSubAccountType, $isBlocked, $leftByUser);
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

    private function getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_user_id FROM chat_users WHERE chat_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $chatId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($chatUserId);
                $stmt->fetch();
                $stmt->close();
                return $chatUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromChatUserId($chatUserId)
    {
        /* LeftByUser = IsDeleted */
        try {
            $stmt = $this->con->prepare("SELECT left_by_user FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($leftByUser);
                $stmt->fetch();
                $stmt->close();
                return $leftByUser;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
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

    private function getMuteByUserFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT mute_by_user FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($muteByUser);
                $stmt->fetch();
                $stmt->close();
                return $muteByUser;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateModifiedFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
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

    private function setMuteByUserFromChatUserId($muteByUser, $chatUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat_users SET mute_by_user = ?, date_modified = ? WHERE chat_users.chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $muteByUser, $dateModified, $chatUserId);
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

    private function getIsBlockedByUserFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT blocked_by_user FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($blockedByUser);
                $stmt->fetch();
                $stmt->close();
                return $blockedByUser;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsBlockedByUserFromChatUserId($isBlockedByUser, $chatUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat_users SET blocked_by_user = ?, date_modified = ? 
            WHERE chat_users.chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isBlockedByUser, $dateModified, $chatUserId);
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

    private function setLeftByUserFromChatUserId($leftByUser, $chatUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat_users SET left_by_user = ?, date_modified = ? 
WHERE chat_users.chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $leftByUser, $dateModified, $chatUserId);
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

    private function chatHasActiveUsersFromChatId($chatId)
    {
        try {
            $leftByUser = 0;
            $stmt = $this->con->prepare("SELECT chat_user_id FROM chat_users WHERE chat_id = ? 
            AND left_by_user = ?;");
            $stmt->bind_param("ii", $chatId, $leftByUser);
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

    public function setIsDeletedFromChatId($isDeleted, $chatId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat SET is_deleted = ?, date_modified = ? 
            WHERE chat.chat_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $chatId);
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

    public function setIsDeletedFromChatUserId($isDeleted, $chatUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat_users SET is_deleted = ?, date_modified = ? 
            WHERE chat_users.chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $chatUserId);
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

    private function getTotalMessageCountFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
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

    private function getCreatedByUserSubAccountTypeFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getChatTypeFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_type FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($chatType);
                $stmt->fetch();
                $stmt->close();
                return $chatType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastMessageFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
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

    public function getRoomFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT room FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($room);
                $stmt->fetch();
                $stmt->close();
                return $room;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfContactHasChatFromContactId($contactId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contact_chat_id FROM contact_chat WHERE contact_id = ?;");
            $stmt->bind_param("i", $contactId);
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

    public function getContactChatIdFromContactId($contactId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contact_chat_id FROM contact_chat WHERE contact_id = ?;");
            $stmt->bind_param("i", $contactId);
            if ($stmt->execute()) {
                $stmt->bind_result($contactChatId);
                $stmt->fetch();
                $stmt->close();
                return $contactChatId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatIdFromContactChatId($contactChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_id FROM contact_chat WHERE contact_chat_id = ?;");
            $stmt->bind_param("i", $contactChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($chatId);
                $stmt->fetch();
                $stmt->close();
                return $chatId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function isChatTypeContactFromChatId($chatId)
    {
        try {
            $chatType = "contact";
            $stmt = $this->con->prepare("SELECT chat_id FROM chat WHERE chat_id = ? AND chat_type = ?;");
            $stmt->bind_param("is", $chatId, $chatType);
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

    private function getContactIdFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contact_id FROM contact_chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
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

    private function getTitleFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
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

    private function getDescriptionFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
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

    private function getChatImageLinkFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_image_link FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($chatImageLink);
                $stmt->fetch();
                $stmt->close();
                return $chatImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function isChatTypeFixedFromChatId($chatId)
    {
        $chatType = $this->getChatTypeFromChatId($chatId);
        switch ($chatType) {
            case "contact":
            case "fixed_student_class":
            case "fixed_student_division":
            case "fixed_guardians_class":
            case "fixed_guardians_division":
            case "fixed_teachers":
            case "fixed_employees":
            case "fixed_staff":
            case "fixed_ex_student_school":
            case "fixed_ex_student_class":
            case "fixed_ex_student_division": {
                return true;
            }

            default: {
                return false;
            }
        }
    }

    private function getIsAdminFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_admin FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isAdmin);
                $stmt->fetch();
                $stmt->close();
                return $isAdmin;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getLeftByUserFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT left_by_user FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($leftByUser);
                $stmt->fetch();
                $stmt->close();
                return $leftByUser;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsAdminFromChatUserId($adminChatUserIsAdmin, $adminChatUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chat_users SET is_admin = ?, date_modified = ? 
            WHERE chat_users.chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $adminChatUserIsAdmin, $dateModified, $adminChatUserId);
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

    public function createFixedSchoolClassChat($schoolId, $schoolClassId, $studentChatRoom, $chatTitle,
                                               $chatType, $chatDescription, $chatImageLink, $addUsers,
                                               $userPrimeId, $userAccountId, $userSubAccountType,
                                               $firstMessageFirebaseId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $studentChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_class (school_class_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $schoolClassId, $chatId);
                $stmt->execute();

                $chat = new chat();
                $user = new user();
                $classes = new classes();
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);

                /*Create first user*/
                $isCreator = 0;
                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $messageType = "text";
                $messageFirebaseId = $firstMessageFirebaseId;
                if (strcasecmp($chatType, 'fixed_student_class') == 0) {
                    $messageText = "Hi ! This is an auto generated group consisting of all the students in your class " . $className .
                        " .Please follow all the social media guidelines laid out by your institute. " .
                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                        " Thank you !";
                } else {
                    $messageText = "Hi ! This is an auto generated group consisting of all the parents/guardians in your wards class " . $className .
                        " .Please follow all the social media guidelines laid out by your institute. " .
                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                        " Thank you !";
                }

                $chat->chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                    $schoolId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if ($addUsers) {
                    if (strcasecmp($chatType, 'fixed_student_class') == 0) {
                        $isDeleted = 0;
                        $queryListOfSchoolClassStudents = "SELECT student_id,prime_id,user_sub_account_type FROM prime_students where is_deleted = $isDeleted 
                        and school_class_id = $schoolClassId order by student_first_name and student_last_name asc;";
                        $resultListOfSchoolClassStudents = mysqli_query($this->con, $queryListOfSchoolClassStudents);
                        while ($row = mysqli_fetch_array($resultListOfSchoolClassStudents)) {
                            $studentId = $row['student_id'];
                            $studentUserPrimeId = $row['prime_id'];
                            $studentUserSubAccountType = $row['user_sub_account_type'];
                            $isCreator = 0;
                            if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $studentUserPrimeId,
                                $studentId, $userSubAccountType)
                            ) {
                                $studentChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $studentUserPrimeId,
                                    $studentId, $userSubAccountType);
                                $studentChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($studentChatUserId);
                                if ($studentChatUserIdIsDeleted > 0) {
                                    $studentChatUserIdIsDeleted = 0;
                                    $chat->setIsDeletedFromChatUserId($studentChatUserIdIsDeleted, $studentChatUserId);
                                } else {
                                    /*Do nothing*/
                                }
                            } else {
                                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $studentUserPrimeId,
                                    $studentId, $studentUserSubAccountType);
                            }
                        }
                        $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                    } else {
                        $isDeleted = 0;
                        $queryListOfSchoolClassStudents = "SELECT student_id FROM prime_students where is_deleted = $isDeleted 
                        and school_class_id = $schoolClassId order by student_first_name and student_last_name asc;";
                        $resultListOfSchoolClassStudents = mysqli_query($this->con, $queryListOfSchoolClassStudents);
                        while ($row = mysqli_fetch_array($resultListOfSchoolClassStudents)) {
                            $studentId = $row['student_id'];
                            $isDeleted = 0;
                            $queryListOfStudentGuardians = "SELECT guardian_id, prime_id, user_sub_account_type FROM prime_guardians 
                            where is_deleted = $isDeleted and student_id = $studentId order by date_created;";
                            $resultListOfStudentGuardians = mysqli_query($this->con, $queryListOfStudentGuardians);
                            while ($row = mysqli_fetch_array($resultListOfStudentGuardians)) {
                                $guardianId = $row['guardian_id'];
                                $guardianUserPrimeId = $row['prime_id'];
                                $guardianUserSubAccountType = $row['user_sub_account_type'];
                                $isCreator = 0;
                                if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $guardianUserPrimeId,
                                    $guardianId, $userSubAccountType)
                                ) {
                                    $guardianChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $guardianUserPrimeId,
                                        $guardianId, $userSubAccountType);
                                    $guardianChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($guardianChatUserId);
                                    if ($guardianChatUserIdIsDeleted > 0) {
                                        $guardianChatUserIdIsDeleted = 0;
                                        $chat->setIsDeletedFromChatUserId($guardianChatUserIdIsDeleted, $guardianChatUserId);
                                    } else {
                                        /*Do nothing*/
                                    }
                                } else {
                                    $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $guardianUserPrimeId,
                                        $guardianId, $guardianUserSubAccountType);
                                }
                            }
                        }
                        $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                    }
                }

                return true;
            } else {
                /*echo 'reached createFixedSchoolClassChat '.$stmt->error;*/
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createFixedSchoolDivisionChat($schoolId, $schoolDivId, $studentChatRoom, $chatTitle,
                                                  $chatType, $chatDescription, $chatImageLink, $addUsers,
                                                  $userPrimeId, $userAccountId, $userSubAccountType,
                                                  $firstMessageFirebaseId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $studentChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_division (school_div_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $schoolDivId, $chatId);
                $stmt->execute();

                $chat = new chat();
                $user = new user();
                $division = new division();
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                /*Create first user*/
                $isCreator = 0;
                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $messageType = "text";
                $messageFirebaseId = $firstMessageFirebaseId;
                if (strcasecmp($chatType, 'fixed_student_division') == 0) {
                    $messageText = "Hi ! This is an auto generated group consisting of all the students in your division " . $divisionName .
                        " .Please follow all the social media guidelines laid out by your institute. " .
                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                        " Thank you !";
                } else {
                    $messageText = "Hi ! This is an auto generated group consisting of all the parents/guardians in your wards division " . $divisionName .
                        " .Please follow all the social media guidelines laid out by your institute. " .
                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                        " Thank you !";
                }

                $chat->chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                    $schoolId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if ($addUsers) {
                    if (strcasecmp($chatType, 'fixed_student_division') == 0) {
                        $isDeleted = 0;
                        $queryListOfSchoolDivisionStudents = "SELECT student_id, prime_id, user_sub_account_type FROM prime_students where is_deleted = $isDeleted 
                        and school_div_id = $schoolDivId order by student_first_name and student_last_name asc;";
                        $resultListOfSchoolDivisionStudents = mysqli_query($this->con, $queryListOfSchoolDivisionStudents);
                        while ($row = mysqli_fetch_array($resultListOfSchoolDivisionStudents)) {
                            $studentId = $row['student_id'];
                            $studentUserPrimeId = $row['prime_id'];
                            $studentUserSubAccountType = $row['user_sub_account_type'];
                            $isCreator = 0;
                            if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $studentUserPrimeId,
                                $studentId, $userSubAccountType)
                            ) {
                                $studentChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $studentUserPrimeId,
                                    $studentId, $userSubAccountType);
                                $studentChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($studentChatUserId);
                                if ($studentChatUserIdIsDeleted > 0) {
                                    $studentChatUserIdIsDeleted = 0;
                                    $chat->setIsDeletedFromChatUserId($studentChatUserIdIsDeleted, $studentChatUserId);
                                } else {
                                    /*Do nothing*/
                                }
                            } else {
                                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $studentUserPrimeId,
                                    $studentId, $studentUserSubAccountType);
                            }
                        }
                        $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                    } else {
                        $isDeleted = 0;
                        $queryListOfSchoolDivisionStudents = "SELECT student_id FROM prime_students where is_deleted = $isDeleted 
                        and school_div_id = $schoolDivId order by student_first_name and student_last_name asc;";
                        $resultListOfSchoolDivisionStudents = mysqli_query($this->con, $queryListOfSchoolDivisionStudents);
                        while ($row = mysqli_fetch_array($resultListOfSchoolDivisionStudents)) {
                            $studentId = $row['student_id'];
                            $isDeleted = 0;
                            $queryListOfStudentGuardians = "SELECT guardian_id,prime_id,user_sub_account_type FROM prime_guardians 
                            where is_deleted = $isDeleted and student_id = $studentId order by date_created;";
                            $resultListOfStudentGuardians = mysqli_query($this->con, $queryListOfStudentGuardians);
                            while ($row = mysqli_fetch_array($resultListOfStudentGuardians)) {
                                $guardianId = $row['guardian_id'];
                                $guardianUserPrimeId = $row['prime_id'];
                                $guardianUserSubAccountType = $row['user_sub_account_type'];
                                $isCreator = 0;
                                if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $guardianUserPrimeId,
                                    $guardianId, $userSubAccountType)
                                ) {
                                    $guardianChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $guardianUserPrimeId,
                                        $guardianId, $userSubAccountType);
                                    $guardianChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($guardianChatUserId);
                                    if ($guardianChatUserIdIsDeleted > 0) {
                                        $guardianChatUserIdIsDeleted = 0;
                                        $chat->setIsDeletedFromChatUserId($guardianChatUserIdIsDeleted, $guardianChatUserId);
                                    } else {
                                        /*Do nothing*/
                                    }
                                } else {
                                    $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $guardianUserPrimeId,
                                        $guardianId, $guardianUserSubAccountType);
                                }
                            }
                        }
                        $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    public function getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId, $chatType)
    {
        try {
            $chatId = 0;
            $queryListOfSchoolClassChat = "SELECT chat_id FROM fixed_chat_class where school_class_id = $schoolClassId;";
            $resultListOfSchoolClassChat = mysqli_query($this->con, $queryListOfSchoolClassChat);
            while ($row = mysqli_fetch_array($resultListOfSchoolClassChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $chatId = $currentChatId;
                }
            }
            return $chatId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId, $chatType)
    {
        try {
            $return = false;
            $queryListOfSchoolClassChat = "SELECT chat_id FROM fixed_chat_class where school_class_id = $schoolClassId;";
            $resultListOfSchoolClassChat = mysqli_query($this->con, $queryListOfSchoolClassChat);
            while ($row = mysqli_fetch_array($resultListOfSchoolClassChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $return = true;
                }
            }
            return $return;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType)
    {
        try {
            $chatId = 0;
            $queryListOfSchoolDivisionChat = "SELECT chat_id FROM fixed_chat_division where school_div_id = $schoolDivId;";
            $resultListOfSchoolDivisionChat = mysqli_query($this->con, $queryListOfSchoolDivisionChat);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $chatId = $currentChatId;
                }
            }
            return $chatId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)
    {
        try {
            $return = false;
            $queryListOfSchoolDivisionChat = "SELECT chat_id FROM fixed_chat_division where school_div_id = $schoolDivId;";
            $resultListOfSchoolDivisionChat = mysqli_query($this->con, $queryListOfSchoolDivisionChat);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $return = true;
                }
            }
            return $return;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)
    {
        try {
            $return = false;
            $queryListOfFixedSchoolChat = "SELECT chat_id FROM fixed_chat_school where school_id = $schoolId;";
            $resultListOfFixedSchoolChat = mysqli_query($this->con, $queryListOfFixedSchoolChat);
            while ($row = mysqli_fetch_array($resultListOfFixedSchoolChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $return = true;
                }
            }
            return $return;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType)
    {
        try {
            $chatId = 0;
            $queryListOfFixedSchoolChat = "SELECT chat_id FROM fixed_chat_school where school_id = $schoolId;";
            $resultListOfFixedSchoolChat = mysqli_query($this->con, $queryListOfFixedSchoolChat);
            while ($row = mysqli_fetch_array($resultListOfFixedSchoolChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $chatId = $currentChatId;
                }
            }
            return $chatId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addUserToFixedChat($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType);
                $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                if ($isDeleted > 0) {
                    $newIsDeleted = 0;
                    if ($this->setIsDeletedFromChatUserId($newIsDeleted, $chatUserId)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return true;
                }
            } else {
                $user = new user();
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                $isAdmin = 0;
                $leftByUser = 0;
                $blockedByUser = 0;
                $muteByUser = 0;
                $totalMessageCount = $this->getTotalMessageCountFromChatId($chatId);
                $isDeleted = 0;
                $isCreator = 0;

                $stmt = $this->con->prepare("INSERT INTO chat_users (chat_id, is_creator, is_admin, left_by_user, 
                blocked_by_user,mute_by_user,message_read_count,
                user_prime_id, user_account_id, user_account_type,
                user_sub_account_type,date_created,date_modified,is_deleted) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("iiiiiiiiissssi", $chatId, $isCreator, $isAdmin, $leftByUser, $blockedByUser,
                    $muteByUser, $totalMessageCount, $userPrimeId,
                    $userAccountId, $userAccountType, $userSubAccountType, $dateCreated, $dateCreated, $isDeleted);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if ($stmt->execute()) {
                    $chatUserId = mysqli_insert_id($this->con);
                    $stmt->close();
                    $this->notifyFixedChatOfNewUserAddition($chatId, $chatUserId, $userPrimeId, $userAccountId, $userSubAccountType);
                    return true;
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

    public function createFixedSchoolEmployeesChat($schoolId, $employeeChatRoom, $chatTitle,
                                                   $chatType, $chatDescription, $chatImageLink, $addUsers,
                                                   $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageEmployeeChatId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $employeeChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                // echo "Reached createFixedSchoolEmployeesChat created"."\r\n";

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_school (school_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $schoolId, $chatId);
                $stmt->execute();

                $chat = new chat();
                $user = new user();

                /*Create first user*/
                $isCreator = 0;
                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $messageType = "text";
                $messageFirebaseId = $firebaseFirstMessageEmployeeChatId;
                $messageText = "Hi ! This is an auto generated group consisting of all the employees in your institutes. " .
                    "Please follow all the social media guidelines laid out by your institute. " .
                    "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                    " Thank you !";

                $chat->chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                    $schoolId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if ($addUsers) {
                    $isDeleted = 0;
                    $queryListOfEmployees = "SELECT user_account_id,user_prime_id,user_sub_account_type FROM employees 
                    where is_deleted = $isDeleted and school_id = $schoolId order by date_created asc;";
                    $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
                    while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                        $employeeUserAccountId = $row['user_account_id'];
                        $employeeUserPrimeId = $row['user_prime_id'];
                        $employeeUserSubAccountType = $row['user_sub_account_type'];
                        $isCreator = 0;
                        if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $employeeUserPrimeId,
                            $employeeUserAccountId, $userSubAccountType)
                        ) {
                            $employeeChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $employeeUserPrimeId,
                                $employeeUserAccountId, $userSubAccountType);
                            $employeeChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($employeeChatUserId);
                            if ($employeeChatUserIdIsDeleted > 0) {
                                $employeeChatUserIdIsDeleted = 0;
                                $chat->setIsDeletedFromChatUserId($employeeChatUserIdIsDeleted, $employeeChatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $employeeUserPrimeId,
                                $employeeUserAccountId, $employeeUserSubAccountType);
                        }
                    }
                    $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    public function createFixedSchoolTeachersChat($schoolId, $teacherChatRoom, $chatTitle,
                                                  $chatType, $chatDescription, $chatImageLink, $addUsers,
                                                  $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageTeacherChatId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $teacherChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                // echo "Reached createFixedSchoolTeachersChat created"."\r\n";

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_school (school_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $schoolId, $chatId);
                $stmt->execute();

                $chat = new chat();
                $user = new user();

                /*Create first user*/
                $isCreator = 0;
                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $messageType = "text";
                $messageFirebaseId = $firebaseFirstMessageTeacherChatId;
                $messageText = "Hi ! This is an auto generated group consisting of all the teachers in your institutes. " .
                    "Please follow all the social media guidelines laid out by your institute. " .
                    "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                    " Thank you !";

                $chat->chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                    $schoolId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if ($addUsers) {
                    $isDeleted = 0;
                    $queryListOfTeachers = "SELECT teacher_id,prime_id,user_sub_account_type FROM prime_teachers 
                    where is_deleted = $isDeleted and school_id = $schoolId order by date_created asc;";
                    $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                    while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                        $teacherUserAccountId = $row['teacher_id'];
                        $teacherUserPrimeId = $row['prime_id'];
                        $teacherUserSubAccountType = $row['user_sub_account_type'];
                        $isCreator = 0;
                        if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $teacherUserPrimeId,
                            $teacherUserAccountId, $userSubAccountType)
                        ) {
                            $teacherChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $teacherUserPrimeId,
                                $teacherUserAccountId, $userSubAccountType);
                            $teacherChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($teacherChatUserId);
                            if ($teacherChatUserIdIsDeleted > 0) {
                                $teacherChatUserIdIsDeleted = 0;
                                $chat->setIsDeletedFromChatUserId($teacherChatUserIdIsDeleted, $teacherChatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $teacherUserPrimeId,
                                $teacherUserAccountId, $teacherUserSubAccountType);
                        }
                    }
                    $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    public function createFixedSchoolStaffChat($schoolId, $staffChatRoom, $chatTitle,
                                               $chatType, $chatDescription, $chatImageLink, $addUsers,
                                               $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageStaffChatId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $staffChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                // echo "Reached createFixedSchoolStaffChat created"."\r\n";

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_school (school_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $schoolId, $chatId);
                $stmt->execute();

                $chat = new chat();
                $user = new user();

                /*Create first user*/
                $isCreator = 0;
                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $messageType = "text";
                $messageFirebaseId = $firebaseFirstMessageStaffChatId;
                $messageText = "Hi ! This is an auto generated group consisting of all the staff in your institutes. " .
                    "Please follow all the social media guidelines laid out by your institute. " .
                    "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                    " Thank you !";

                $chat->chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                    $schoolId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if ($addUsers) {
                    $isDeleted = 0;
                    $queryListOfStaff = "SELECT staff_id,prime_id,user_sub_account_type FROM prime_staff where is_deleted = $isDeleted 
                        and school_id = $schoolId order by date_created asc;";
                    $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
                    while ($row = mysqli_fetch_array($resultListOfStaff)) {
                        $staffUserAccountId = $row['staff_id'];
                        $staffUserPrimeId = $row['prime_id'];
                        $staffUserSubAccountType = $row['user_sub_account_type'];
                        $isCreator = 0;
                        if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $staffUserPrimeId,
                            $staffUserAccountId, $userSubAccountType)
                        ) {
                            $staffChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $staffUserPrimeId,
                                $staffUserAccountId, $userSubAccountType);
                            $staffChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($staffChatUserId);
                            if ($staffChatUserIdIsDeleted > 0) {
                                $staffChatUserIdIsDeleted = 0;
                                $chat->setIsDeletedFromChatUserId($staffChatUserIdIsDeleted, $staffChatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $staffUserPrimeId,
                                $staffUserAccountId, $staffUserSubAccountType);
                        }
                    }
                    $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    public function createFixedSchoolExStudentsChat($schoolId, $exStudentChatRoom, $chatTitle,
                                                    $chatType, $chatDescription, $chatImageLink, $addUsers,
                                                    $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageExStudentChatId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $exStudentChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_school (school_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $schoolId, $chatId);
                $stmt->execute();

                $chat = new chat();
                $user = new user();

                /*Create first user*/
                $isCreator = 0;
                $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $messageType = "text";
                $messageFirebaseId = $firebaseFirstMessageExStudentChatId;
                $messageText = "Hi ! This is an auto generated group consisting of all the ex-students in your institutes. " .
                    "Please follow all the social media guidelines laid out by your institute. " .
                    "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." .
                    " Thank you !";

                $chat->chatMessage($chatId, $messageType, $messageText, $messageFirebaseId,
                    $schoolId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                if ($addUsers) {
                    $isDeleted = 0;
                    $queryListOfExStudents = "SELECT ex_student_id,user_prime_id,user_sub_account_type FROM prime_ex_students 
                    where is_deleted = $isDeleted and school_id = $schoolId order by date_created asc;";
                    $resultListOfExStudents = mysqli_query($this->con, $queryListOfExStudents);
                    while ($row = mysqli_fetch_array($resultListOfExStudents)) {
                        $exStudentUserAccountId = $row['ex_student_id'];
                        $exStudentUserPrimeId = $row['user_prime_id'];
                        $exStudentUserSubAccountType = $row['user_sub_account_type'];
                        $isCreator = 0;
                        if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $exStudentUserPrimeId,
                            $exStudentUserAccountId, $userSubAccountType)
                        ) {
                            $exStudentChatUserId = $chat->getChatUserIdFromUserDetails($chatId, $exStudentUserPrimeId,
                                $exStudentUserAccountId, $userSubAccountType);
                            $exStudentChatUserIdIsDeleted = $chat->getIsDeletedFromChatUserId($exStudentChatUserId);
                            if ($exStudentChatUserIdIsDeleted > 0) {
                                $exStudentChatUserIdIsDeleted = 0;
                                $chat->setIsDeletedFromChatUserId($exStudentChatUserIdIsDeleted, $exStudentChatUserId);
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $exStudentUserPrimeId,
                                $exStudentUserAccountId, $exStudentUserSubAccountType);
                        }
                    }
                    $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    public function createFixedSchoolClassExStudentsChat($schoolId, $exStudentSchoolClassId, $exStudentClassChatRoom, $chatTitle,
                                                         $chatType, $chatDescription, $chatImageLink, $addUsers,
                                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $exStudentClassChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_ex_student_class (ex_student_class_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $exStudentSchoolClassId, $chatId);
                $stmt->execute();

                if ($addUsers) {
                    $isDeleted = 0;
                    $queryListOfSchoolClassExStudents = "SELECT ex_student_id, user_prime_id, user_sub_account_type FROM prime_ex_students where is_deleted = $isDeleted 
                    and school_id = $schoolId and ex_student_class_id = $exStudentSchoolClassId order by date_created asc;";
                    $resultListOfSchoolClassExStudents = mysqli_query($this->con, $queryListOfSchoolClassExStudents);
                    while ($row = mysqli_fetch_array($resultListOfSchoolClassExStudents)) {
                        $exStudentId = $row['ex_student_id'];
                        $primeId = $row['user_prime_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $isCreator = 0;
                        $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $primeId,
                            $exStudentId, $userSubAccountType);
                    }
                    $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    public function createFixedSchoolDivisionExStudentsChat($schoolId, $exStudentSchoolDivisionId, $exStudentDivisionChatRoom, $chatTitle,
                                                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
            chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $lastMessage = "";
            $totalMessageCount = 0;
            $stmt->bind_param("isssssisiiisss", $schoolId, $exStudentDivisionChatRoom, $chatTitle, $chatDescription,
                $chatImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $chatId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO fixed_chat_ex_student_division (ex_student_division_id, chat_id) VALUES (?,?);");
                $stmt->bind_param("ii", $exStudentSchoolDivisionId, $chatId);
                $stmt->execute();

                if ($addUsers) {
                    $isDeleted = 0;
                    $queryListOfSchoolDivisionExStudents = "SELECT ex_student_id, user_prime_id, user_sub_account_type FROM prime_ex_students where is_deleted = $isDeleted 
                    and school_id = $schoolId and ex_student_division_id = $exStudentSchoolDivisionId order by date_created asc;";
                    $resultListOfSchoolDivisionExStudents = mysqli_query($this->con, $queryListOfSchoolDivisionExStudents);
                    while ($row = mysqli_fetch_array($resultListOfSchoolDivisionExStudents)) {
                        $exStudentId = $row['ex_student_id'];
                        $primeId = $row['user_prime_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $isCreator = 0;
                        $this->createChatUserFromChatIdAndUserDetails($chatId, $isCreator, $primeId,
                            $exStudentId, $userSubAccountType);
                    }
                    $this->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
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

    private function getChatIdOfFixedChatFromSchoolIdAndChatType($schoolId, $chatType)
    {
        try {
            $chatId = 0;
            $queryListOfFixedSchoolChat = "SELECT chat_id FROM fixed_chat_school where school_id = $schoolId;";
            $resultListOfFixedSchoolChat = mysqli_query($this->con, $queryListOfFixedSchoolChat);
            while ($row = mysqli_fetch_array($resultListOfFixedSchoolChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $chatId = $currentChatId;
                }
            }
            return $chatId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatIdOfFixedChatFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType)
    {
        try {
            $chatId = 0;
            $queryListOfFixedExStudentSchoolClassChat = "SELECT chat_id FROM fixed_chat_ex_student_class where ex_student_class_id = $exStudentClassId;";
            $resultListOfFixedExStudentSchoolClassChat = mysqli_query($this->con, $queryListOfFixedExStudentSchoolClassChat);
            while ($row = mysqli_fetch_array($resultListOfFixedExStudentSchoolClassChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $chatId = $currentChatId;
                }
            }
            return $chatId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatIdOfFixedChatFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType)
    {
        try {
            $chatId = 0;
            $queryListOfFixedExStudentSchoolDivisionChat = "SELECT chat_id FROM fixed_chat_ex_student_division where ex_student_division_id = $exStudentDivisionId;";
            $resultListOfFixedExStudentSchoolDivisionChat = mysqli_query($this->con, $queryListOfFixedExStudentSchoolDivisionChat);
            while ($row = mysqli_fetch_array($resultListOfFixedExStudentSchoolDivisionChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $chatId = $currentChatId;
                }
            }
            return $chatId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfExStudentSchoolClassChatExistsFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType)
    {
        try {
            $return = false;
            $queryListOfFixedExStudentSchoolClassChat = "SELECT chat_id FROM fixed_chat_ex_student_class where ex_student_class_id = $exStudentClassId;";
            $resultListOfFixedExStudentSchoolClassChat = mysqli_query($this->con, $queryListOfFixedExStudentSchoolClassChat);
            while ($row = mysqli_fetch_array($resultListOfFixedExStudentSchoolClassChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $return = true;
                }
            }
            return $return;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfExStudentSchoolDivisionChatExistsFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType)
    {
        try {
            $return = false;
            $queryListOfFixedExStudentSchoolDivisionChat = "SELECT chat_id FROM fixed_chat_ex_student_division where ex_student_division_id = $exStudentDivisionId;";
            $resultListOfFixedExStudentSchoolDivisionChat = mysqli_query($this->con, $queryListOfFixedExStudentSchoolDivisionChat);
            while ($row = mysqli_fetch_array($resultListOfFixedExStudentSchoolDivisionChat)) {
                $currentChatId = $row['chat_id'];
                $currentChatType = $this->getChatTypeFromChatId($currentChatId);

                if (strcasecmp($chatType, $currentChatType) == 0) {
                    $return = true;
                }
            }
            return $return;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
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

    private function getUserAccountIdFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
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

    private function getUserAccountTypeFromChatUserId($chatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_type FROM chat_users WHERE chat_user_id = ?;");
            $stmt->bind_param("i", $chatUserId);
            if ($stmt->execute()) {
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

    public function iAmInThisChat($chatId, $userId, $userPrimeId,
                                  $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();

            $userOnline = true;
            $activityTag = "chat_activity";
            $activitySubTag = "chat_id_" . $chatId;
            if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId,
                $userAccountId, $userSubAccountType)
            ) {
                $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
                $this->setMessageReadCountFromChatId($chatId, $chatUserId);
            }
            $user->setActivitySubTagFromUserId($activitySubTag, $userId);
            $user->setActivityTagFromUserId($activityTag, $userId);
            $user->setUserOnline($userId, $userOnline);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyChatUserOfNewChatMessage($schoolId, $chatId, $chatUserId,
                                                    $messageType, $messageText, $lastMessage,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $leftByUser = 0;
        $activitySubTag = "chat_id_" . $chatId;
        $chatTitle = $this->getTitleFromChatId($chatId);
        $contentTitle = $chatTitle . " - New message";
        $contentText = $lastMessage;
        if (strcasecmp($messageType, 'image') == 0) {
            $messageHasImage = 1;
            $messageImageLink = $messageText;
        } else {
            $messageHasImage = 0;
            $messageImageLink = "";
        }

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id,
        user_account_id, user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                        } else {
                            $chatUserPrimeId = $row['user_prime_id'];
                            $chatUserAccountId = $row['user_account_id'];
                            $chatUserAccountType = $row['user_account_type'];
                            $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                            $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($chatUserUserId);
                            $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                            $currentUserIsPrime = true;

                            if ($user->isUserOnline($chatUserUserId)) {
                                if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                                    /*Do nothing*/
                                } else {
                                    $this->sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                        $hasLargeIcon, $largeIconLink, $messageHasImage, $messageImageLink, $chatUserUserId,
                                        $currentUserIsPrime, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                                }
                            } else {
                                $this->sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                    $hasLargeIcon, $largeIconLink, $messageHasImage, $messageImageLink, $chatUserUserId,
                                    $currentUserIsPrime, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            }
                        }
                    }
                }
            }
        }
    }

    private function notifyChatUsersOfUserAdminCreation($chatId, $chatUserId, $adminChatUserId,
                                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);

        $adminChatUserUserPrimeId = $this->getUserPrimeIdFromChatUserId($adminChatUserId);
        $adminChatUserUserAccountId = $this->getUserAccountIdFromChatUserId($adminChatUserId);
        $adminChatUserUserAccountType = $this->getUserAccountTypeFromChatUserId($adminChatUserId);
        $adminChatUserUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($adminChatUserUserAccountType, $adminChatUserUserAccountId);
        $adminChatUserUserName = $user->getOfficialUserName($adminChatUserUserPrimeId, $adminChatUserUserAccountId, $adminChatUserUserSubAccountType);

        $personWhoMadeAdmin = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitleTypeA = $chatTitle . " - New admin created";
        $contentTextTypeA = $personWhoMadeAdmin . " made " . $adminChatUserUserName . " an admin of the ' " . $chatTitle . " '' chat.";

        $contentTitleTypeB = $chatTitle . " - You are an admin now";
        $contentTextTypeB = $personWhoMadeAdmin . " made you an admin of the ' " . $chatTitle . " '' chat.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getOfficialUserHasPic($adminChatUserUserPrimeId, $adminChatUserUserAccountId, $adminChatUserUserSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($adminChatUserUserPrimeId, $adminChatUserUserAccountId, $adminChatUserUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                        } else {
                            $chatUserPrimeId = $row['user_prime_id'];
                            $chatUserAccountId = $row['user_account_id'];
                            $chatUserAccountType = $row['user_account_type'];
                            $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                            $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                            $currentUserIsPrime = true;

                            if ($chatCurrentUserId == $adminChatUserId) {
                                $this->sendNotificationNewAdmin($contentTitleTypeB, $contentTextTypeB, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            } else {
                                $this->sendNotificationNewAdmin($contentTitleTypeA, $contentTextTypeA, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            }
                        }
                    }
                }
            }
        }
    }

    private function notifyChatUsersOfUserRemoval($chatId, $chatUserId, $removedChatUserId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);

        $removedChatUserUserPrimeId = $this->getUserPrimeIdFromChatUserId($removedChatUserId);
        $removedChatUserUserAccountId = $this->getUserAccountIdFromChatUserId($removedChatUserId);
        $removedChatUserUserAccountType = $this->getUserAccountTypeFromChatUserId($removedChatUserId);
        $removedChatUserUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($removedChatUserUserAccountType, $removedChatUserUserAccountId);
        $removedChatUserUserName = $user->getOfficialUserName($removedChatUserUserPrimeId, $removedChatUserUserAccountId, $removedChatUserUserSubAccountType);

        $personWhoMadeAdmin = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitleTypeA = $chatTitle . " - User removed from the chat";
        $contentTextTypeA = $personWhoMadeAdmin . " has removed " . $removedChatUserUserName . " from ' " . $chatTitle . " '' chat.";

        $contentTitleTypeB = $chatTitle . " - You have been removed from the chat";
        $contentTextTypeB = $personWhoMadeAdmin . " has removed from ' " . $chatTitle . " '' chat.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getOfficialUserHasPic($removedChatUserUserPrimeId, $removedChatUserUserAccountId, $removedChatUserUserSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($removedChatUserUserPrimeId, $removedChatUserUserAccountId, $removedChatUserUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                        } else {
                            $chatUserPrimeId = $row['user_prime_id'];
                            $chatUserAccountId = $row['user_account_id'];
                            $chatUserAccountType = $row['user_account_type'];
                            $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                            $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                            $currentUserIsPrime = true;

                            if ($chatCurrentUserId == $removedChatUserId) {
                                $this->sendNotificationUserRemovedFromChat($contentTitleTypeB, $contentTextTypeB, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            } else {
                                $this->sendNotificationUserRemovedFromChat($contentTitleTypeA, $contentTextTypeA, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            }
                        }
                    }
                }
            }
        }
    }

    private function notifyChatOfNewUserAddition($chatId, $chatUserId, $contactChatUserId,
                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);

        $contactChatUserUserPrimeId = $this->getUserPrimeIdFromChatUserId($contactChatUserId);
        $contactChatUserUserAccountId = $this->getUserAccountIdFromChatUserId($contactChatUserId);
        $contactChatUserUserAccountType = $this->getUserAccountTypeFromChatUserId($contactChatUserId);
        $contactChatUserUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactChatUserUserAccountType, $contactChatUserUserAccountId);
        $contactChatUserUserName = $user->getOfficialUserName($contactChatUserUserPrimeId, $contactChatUserUserAccountId, $contactChatUserUserSubAccountType);

        $personWhoMadeAdmin = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitleTypeA = $chatTitle . " - New user added";
        $contentTextTypeA = $personWhoMadeAdmin . " has added " . $contactChatUserUserName . " to the ' " . $chatTitle . " '' chat.";

        $contentTitleTypeB = $chatTitle . " - You were added to this chat";
        $contentTextTypeB = $personWhoMadeAdmin . " has added you to the ' " . $chatTitle . " '' chat.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getOfficialUserHasPic($contactChatUserUserPrimeId, $contactChatUserUserAccountId, $contactChatUserUserSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($contactChatUserUserPrimeId, $contactChatUserUserAccountId, $contactChatUserUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                        } else {
                            $chatUserPrimeId = $row['user_prime_id'];
                            $chatUserAccountId = $row['user_account_id'];
                            $chatUserAccountType = $row['user_account_type'];
                            $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                            $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                            $currentUserIsPrime = true;

                            if ($chatCurrentUserId == $contactChatUserId) {
                                $this->sendNotificationNewUserAddition($schoolId, $schoolTitle, $contentTitleTypeB, $contentTextTypeB, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            } else {
                                $this->sendNotificationNewUserAddition($schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            }
                        }
                    }
                }
            }
        }
    }


    private function notifyChatUsersOfUserAdminRemoval($chatId, $chatUserId, $adminChatUserId,
                                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);

        $adminChatUserUserPrimeId = $this->getUserPrimeIdFromChatUserId($adminChatUserId);
        $adminChatUserUserAccountId = $this->getUserAccountIdFromChatUserId($adminChatUserId);
        $adminChatUserUserAccountType = $this->getUserAccountTypeFromChatUserId($adminChatUserId);
        $adminChatUserUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($adminChatUserUserAccountType, $adminChatUserUserAccountId);
        $adminChatUserUserName = $user->getOfficialUserName($adminChatUserUserPrimeId, $adminChatUserUserAccountId, $adminChatUserUserSubAccountType);

        $personWhoMadeAdmin = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitleTypeA = $chatTitle . " - Admin removed";
        $contentTextTypeA = $personWhoMadeAdmin . " has removed " . $adminChatUserUserName . " as an admin of the ' " . $chatTitle . " '' chat.";

        $contentTitleTypeB = $chatTitle . " - Removed as an admin";
        $contentTextTypeB = $personWhoMadeAdmin . " has removed you as an admin of the ' " . $chatTitle . " '' chat.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getOfficialUserHasPic($adminChatUserUserPrimeId, $adminChatUserUserAccountId, $adminChatUserUserSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($adminChatUserUserPrimeId, $adminChatUserUserAccountId, $adminChatUserUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                        } else {
                            $chatUserPrimeId = $row['user_prime_id'];
                            $chatUserAccountId = $row['user_account_id'];
                            $chatUserAccountType = $row['user_account_type'];
                            $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                            $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                            $currentUserIsPrime = true;

                            if ($chatCurrentUserId == $adminChatUserId) {
                                $this->sendNotificationAdminRemoved($contentTitleTypeB, $contentTextTypeB, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            } else {
                                $this->sendNotificationAdminRemoved($contentTitleTypeA, $contentTextTypeA, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                    $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                            }
                        }
                    }
                }
            }
        }
    }

    private function notifyChatChangesMadeMyUser($chatId, $chatUserId,
                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $leftByUser = 0;
        $personWhoMadeAdmin = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $chatTitle = $this->getTitleFromChatId($chatId);
        $contentTitle = $chatTitle . " - New message";
        $contentText = $personWhoMadeAdmin . " has made changes to the chat.";
        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                        } else {
                            $chatUserPrimeId = $row['user_prime_id'];
                            $chatUserAccountId = $row['user_account_id'];
                            $chatUserAccountType = $row['user_account_type'];
                            $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                            $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                            $currentUserIsPrime = true;

                            $this->sendNotificationChangesMadeToTheChat($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                        }
                    }
                }
            }
        }
    }

    public function notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId)
    {
        $user = new user();
        $school = new school();

        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);


        $contentTitle = $chatTitle . " - Chat deleted";
        $contentText = "School has deleted the chat.";
        $messageHasImage = 0;
        $messageImageLink = "";

        if ($school->getPrimeSchoolHasImage($schoolId)) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatUserPrimeId = $row['user_prime_id'];
                        $chatUserAccountId = $row['user_account_id'];
                        $chatUserAccountType = $row['user_account_type'];
                        $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                        $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                        $currentUserIsPrime = true;

                        $this->sendNotificationChatDeleted($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                            $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                    }
                }
            }
        }
    }

    public function notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId)
    {
        $user = new user();
        $school = new school();

        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);

        $contentTitle = $chatTitle . " - Chat created";
        $contentText = "School has created a chat.";
        $messageHasImage = 0;
        $messageImageLink = "";

        if ($school->getPrimeSchoolHasImage($schoolId)) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatUserPrimeId = $row['user_prime_id'];
                        $chatUserAccountId = $row['user_account_id'];
                        $chatUserAccountType = $row['user_account_type'];
                        $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                        $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                        $currentUserIsPrime = true;

                        $this->sendNotificationChatCreated($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                            $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                    }
                }
            }
        }
    }

    private function notifyFixedChatOfNewUserAddition($chatId, $chatUserId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $newAddedUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $newAddedUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $newAddedUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

        $chatImageLink = $this->getChatImageLinkFromChatId($chatId);
        if (strcasecmp($chatImageLink, '') == 0) {
            $chatHasImage = 0;
        } else {
            $chatHasImage = 1;
        }

        $leftByUser = 0;
        $chatTitle = $this->getTitleFromChatId($chatId);

        $contentTitleTypeA = $chatTitle . " - New user added";
        $contentTextTypeA = "School added " . $newAddedUserName . " to the ' " . $chatTitle . " '' chat.";

        $contentTitleTypeB = $chatTitle . " - You were added to this chat";
        $contentTextTypeB = "School added you to the ' " . $chatTitle . " '' chat.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $queryListOfChatUsers = "select is_deleted, blocked_by_user, mute_by_user, chat_user_id, user_prime_id, user_account_id,
        user_account_type from chat_users where left_by_user = $leftByUser and chat_id = $chatId
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $blockedByUser = $row['blocked_by_user'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($blockedByUser > 0) {
                    /*Do nothing*/
                } else {
                    if ($muteByUser > 0) {
                        /*Do nothing*/
                    } else {
                        $chatCurrentUserId = $row['chat_user_id'];
                        $chatUserPrimeId = $row['user_prime_id'];
                        $chatUserAccountId = $row['user_account_id'];
                        $chatUserAccountType = $row['user_account_type'];
                        $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                        $chatUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($chatUserAccountType, $chatUserAccountId);
                        $currentUserIsPrime = true;

                        if ($chatUserId == $chatCurrentUserId) {
                            /*Do nothing */
                            if ($chatHasImage > 0) {
                                $hasLargeIcon = true;
                                $largeIconLink = $chatImageLink;
                            } else {
                                $hasLargeIcon = false;
                                $largeIconLink = "";
                            }

                            $this->sendNotificationNewUserAddition($schoolId, $schoolTitle, $contentTitleTypeB, $contentTextTypeB, $hasLargeIcon, $largeIconLink,
                                $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                        } else {
                            if ($newAddedUserHasImage > 0) {
                                $hasLargeIcon = true;
                                $largeIconLink = $newAddedUserImageLink;
                            } else {
                                $hasLargeIcon = false;
                                $largeIconLink = "";
                            }

                            $this->sendNotificationNewUserAddition($schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA, $hasLargeIcon, $largeIconLink,
                                $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                        }
                    }
                }
            }
        }
    }

    private function sendNotificationNewMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                $hasLargeIcon, $largeIconLink, $messageHasImage,
                                                $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                                $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "new_chat_message";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationNewAdmin($contentTitle, $contentText, $hasLargeIcon,
                                              $largeIconLink, $messageHasImage, $messageImageLink,
                                              $chatUserUserId, $currentUserIsPrime, $chatUserPrimeId,
                                              $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "new_chat_admin";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationUserRemovedFromChat($contentTitle, $contentText, $hasLargeIcon,
                                                         $largeIconLink, $messageHasImage, $messageImageLink,
                                                         $chatUserUserId, $currentUserIsPrime, $chatUserPrimeId,
                                                         $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "chat_user_removed";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationNewUserAddition($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon,
                                                     $largeIconLink, $messageHasImage, $messageImageLink,
                                                     $chatUserUserId, $currentUserIsPrime, $chatUserPrimeId,
                                                     $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "chat_new_user_addition";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationAdminRemoved($contentTitle, $contentText, $hasLargeIcon,
                                                  $largeIconLink, $messageHasImage, $messageImageLink,
                                                  $chatUserUserId, $currentUserIsPrime, $chatUserPrimeId,
                                                  $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "chat_admin_removed";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationChangesMadeToTheChat($contentTitle, $contentText, $hasLargeIcon,
                                                          $largeIconLink, $messageHasImage, $messageImageLink,
                                                          $chatUserUserId, $currentUserIsPrime, $chatUserPrimeId,
                                                          $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "changes_made_to_chat";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationChatDeleted($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                                 $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                                 $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "chat_deleted";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationChatCreated($contentTitle, $contentText, $hasLargeIcon,
                                                 $largeIconLink, $messageHasImage, $messageImageLink,
                                                 $chatUserUserId, $currentUserIsPrime, $chatUserPrimeId,
                                                 $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "new_chat_created";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Ch";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "chat";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function removeClassFixedChatsExStudent($exStudentId, $currentExStudentSchoolClassId)
    {
        $exStudent = new exStudent();

        $userPrimeId = $exStudent->getUserPrimeIdFromExStudentId($exStudentId);
        $userSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($exStudentId);

        $chatType = "fixed_ex_student_class";
        if ($exStudent->getHasExStudentChatRoomFromExStudentClassId($currentExStudentSchoolClassId)) {
            if ($this->checkIfExStudentSchoolClassChatExistsFromExStudentSchoolClassIdAndChatType($currentExStudentSchoolClassId, $chatType)) {
                $chatId = $this->getChatIdOfFixedChatFromExStudentSchoolClassIdAndChatType($currentExStudentSchoolClassId, $chatType);
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $exStudentId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $leftByUser = 1;
                        $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                    }
                }
            }
        }
    }

    public function addFixedClassChatsExStudent($exStudentId, $exStudentClassId)
    {
        try {
            $exStudent = new exStudent();

            $userPrimeId = $exStudent->getUserPrimeIdFromExStudentId($exStudentId);
            $userSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($exStudentId);

            if ($exStudent->getHasExStudentChatRoomFromExStudentClassId($exStudentClassId)) {
                $chatType = "fixed_ex_student_class";
                $chatId = $this->getChatIdOfFixedChatFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeDivFixedChatsExStudent($exStudentId, $currentExStudentSchoolDivisionId)
    {
        $exStudent = new exStudent();

        $userPrimeId = $exStudent->getUserPrimeIdFromExStudentId($exStudentId);
        $userSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($exStudentId);

        $chatType = "fixed_ex_student_division";
        if ($exStudent->getHasExStudentChatRoomFromExStudentDivisionId($currentExStudentSchoolDivisionId) > 0) {
            if ($this->checkIfExStudentSchoolDivisionChatExistsFromExStudentSchoolDivisionIdAndChatType($currentExStudentSchoolDivisionId, $chatType)) {
                $chatId = $this->getChatIdOfFixedChatFromExStudentSchoolDivisionIdAndChatType($currentExStudentSchoolDivisionId, $chatType);
                if ($this->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $exStudentId, $userSubAccountType)) {
                    $chatUserId = $this->getChatUserIdFromUserDetails($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromChatUserId($chatUserId);
                    if ($isDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $leftByUser = 1;
                        $this->setLeftByUserFromChatUserId($leftByUser, $chatUserId);
                    }
                }
            }
        }
    }

    public function addDivFixedChatsExStudent($exStudentId, $exStudentDivisionId)
    {
        try {
            $exStudent = new exStudent();

            $userPrimeId = $exStudent->getUserPrimeIdFromExStudentId($exStudentId);
            $userSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($exStudentId);

            if ($exStudent->getHasExStudentChatRoomFromExStudentDivisionId($exStudentDivisionId)) {
                $chatType = "fixed_ex_student_division";
                $chatId = $this->getChatIdOfFixedChatFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType);
                $this->addUserToFixedChat($chatId, $userPrimeId, $exStudentId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserPrimeIdFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserAccountIdFromChatId($chatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM chat WHERE chat_id = ?;");
            $stmt->bind_param("i", $chatId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function individualChat($chatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualChat = "select title, room, chat_image_link, description, 
            is_deleted, created_by_user_account_id, created_by_user_prime_id,
            created_by_user_sub_account_type, date_created from chat where chat_id = $chatId;";
            $responseIndividualChat = array();
            $user = new user();
            $chat = new chat();

            $resultIndividualChat = mysqli_query($this->con, $queryIndividualChat);
            while ($row = mysqli_fetch_array($resultIndividualChat)) {
                $chatTitle = $row['title'];
                $chatImageLink = $row['chat_image_link'];
                $description = $row['description'];

                $isDeleted = $row['is_deleted'];

                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $createdByAdminName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreatedTag = getTimeAgo($dateCreated);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');

                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

                $isCreator = 0;
                if ($userPrimeId == $createdByUserPrimeId) {
                    if ($userAccountId == $createdByUserAccountId) {
                        if ($userAccountType == $createdByUserAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                if ($chat->checkIfUserExistsInChatFromUserDetails($chatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $chatUserId = $chat->getChatUserIdFromUserDetails($chatId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                    $isAdmin = $chat->getIsAdminFromChatUserId($chatUserId);
                } else {
                    $isAdmin = 0;
                }

                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                if (strcasecmp($userAccountType, 'student') == 0) {
                    $chatIsActive = $this->checkIfChatIsActiveFromStudentId($userAccountId);
                } else {
                    $chatIsActive = 1;
                }

                $responseIndividualChat = array(
                    '1' => $chatTitle,
                    '2' => $isCreator,
                    '3' => $isAdmin,
                    '4' => $chatImageLink,
                    '5' => $description,
                    '6' => $isDeleted,

                    '7' => $createdByAdminName,
                    '8' => $createdByAdminHasImage,
                    '9' => $createdByAdminImageLink,
                    'a' => $createdByAdminAbb,
                    'b' => $createdByUserSubAccountType,

                    'c' => $dateCreated,
                    'd' => $dateCreatedTag,
                    'e' => $chatIsActive
                );
            }

            if (isset($responseIndividualChat)) {
                return $responseIndividualChat;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfChatsMessagesSentTodayFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            $tomorrowDate = $todayDate;

            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');


            $iterator = 0;
            $queryListOfChatMessages = "select chat_id from chat_messages where school_id = $schoolId and 
            date_created >= '$todayDate' and date_created < '$tomorrowDate';";
            $resultListOfChatMessages = mysqli_query($this->con, $queryListOfChatMessages);
            while ($row = mysqli_fetch_array($resultListOfChatMessages)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createContactChat($contactId, $chatRoom, $userPrimeId,
                                      $userAccountId, $userSubAccountType)
    {
        try {
            $result = array();
            $result['error'] = true;
            $result['error_message'] = "";

            $chat = new chat();
            $user = new user();

            if ($chat->checkIfContactHasChatFromContactId($contactId)) {
                $contactChatId = $chat->getContactChatIdFromContactId($contactId);
                $chatId = $chat->getChatIdFromContactChatId($contactChatId);

                if($chat->checkIfUserExistsInChatFromUserDetails($chatId,$userPrimeId,
                    $userAccountId, $userSubAccountType)){
                    $chatUserId = $chat->getChatUserIdFromUserDetails($chatId,$userPrimeId,
                        $userAccountId, $userSubAccountType);
                }else{
                    $isCreator = 0;
                    $chatUserId = $chat->createChatUserFromChatIdAndUserDetailsAndReturnChatUserId($chatId, $isCreator, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                }

                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                if (strcasecmp($userAccountType, 'student') == 0) {
                    $chatIsActive = $this->checkIfChatIsActiveFromStudentId($userAccountId);
                } else {
                    $chatIsActive = 1;
                }

                $result['error'] = false;
                $result['chat_user_id'] = $chatUserId;
                $result['chat_id'] = $chatId;
                $result['chat_is_active'] = $chatIsActive;
                return $result;
            } else {
                $userName = $user->getOfficialUserName($userPrimeId,
                    $userAccountId, $userSubAccountType);
                $userStatus = $user->getPrimeUserStatus($userPrimeId);
                $userHasPic = $user->getOfficialUserHasPic($userPrimeId,
                    $userAccountId, $userSubAccountType);
                if($userHasPic > 0){
                    $userImageLink = $user->getOfficialUserPic($userPrimeId,
                        $userAccountId, $userSubAccountType);
                }else{
                    $userImageLink = "";
                }


                $chatType = "contact";

                $stmt = $this->con->prepare("INSERT INTO chat (school_id, room, title, description,
                chat_image_link,chat_type,is_deleted, last_message,total_message_count,created_by_user_prime_id, 
                created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $lastMessage = "";
                $totalMessageCount = 0;
                $stmt->bind_param("isssssisiiisss", $schoolId, $chatRoom, $userName, $userStatus,
                    $userImageLink, $chatType, $isDeleted, $lastMessage, $totalMessageCount, $userPrimeId, $userAccountId,
                    $userSubAccountType, $dateCreated, $dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if ($stmt->execute()) {
                    $chatId = mysqli_insert_id($this->con);
                    $stmt->close();
                    $isCreator = 1;
                    $chatUserId = $chat->createChatUserFromChatIdAndUserDetailsAndReturnChatUserId($chatId, $isCreator, $userPrimeId,
                        $userAccountId, $userSubAccountType);

                    $stmt = $this->con->prepare("INSERT INTO contact_chat (chat_id, contact_id) VALUES (?,?);");
                    $stmt->bind_param("ii", $chatId, $contactId);
                    $stmt->execute();

                    if (is_bool($chatUserId)) {
                        $result['error'] = true;
                        $result['error_message'] = "Error while creating chat user";
                    } else {
                        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                        if (strcasecmp($userAccountType, 'student') == 0) {
                            $chatIsActive = $this->checkIfChatIsActiveFromStudentId($userAccountId);
                        } else {
                            $chatIsActive = 1;
                        }

                        $result['error'] = false;
                        $result['chat_user_id'] = $chatUserId;
                        $result['chat_id'] = $chatId;
                        $result['chat_is_active'] = $chatIsActive;
                    }

                    return $result;
                } else {
                    $result['error'] = true;
                    $result['error_message'] = $stmt->error;
                    $stmt->close();
                    return $result;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

