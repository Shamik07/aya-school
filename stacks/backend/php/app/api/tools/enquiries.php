<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class enquiries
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

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getListOfAllGuestSchoolEnquiries($isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();
            
            $enquiryType = "guestschool";
            $isSchoolPrime = 0;
            
            $queryListOfEnquiries = "SELECT enquiry_id, enquiry_type, enquiry_title, enquiry_is_closed, enquiry_room, enquiry_user_account_type,
            enquiry_has_image, enquiry_image_link, guest_school_id, created_by_enquiry_user_id, total_message_count, last_message, date_created,
            date_closed FROM enquiries where enquiry_type = $enquiryType and is_deleted = $isDeleted and is_school_prime = $isSchoolPrime;";
            
            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $enquiryType = $row['enquiry_type'];
                $enquiryTitle = $row['enquiry_title'];
                $isClosed = $row['enquiry_is_closed'];
                $enquiryRoom = $row['enquiry_room'];
                $enquiryUserAccountType = $row['enquiry_user_account_type'];
                $enquiryHasImage = $row['enquiry_has_image'];
                $enquiryImageLink = $row['enquiry_image_link'];
                $schoolId = $row['guest_school_id'];
                $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                $totalMessageCount = $row['total_message_count'];
                $lastMessage = $row['last_message'];
                
                $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                if ($createdByUserIsPrime > 0) {
                    $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                } else {
                    $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                    $createdByUserHasImage = 1;
                    $createdByUserImageLink = $user->getUserPic($createdByUserId);
                    $createdByUserAbb = "NA";
                }

                

                if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                    $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                    $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                } else {
                    $unreadMessageCount = $totalMessageCount;
                    $isMuteByUser = 0;
                }

                
                if ($isClosed > 0) {
                    $dateClosed = getTimeAgo($row['date_closed']);
                } else {
                    $dateClosed = "";
                }

                $dateCreated = getTimeAgo($row['date_created']);

                array_push($responseListOfEnquiries, array(
                    '1' => $enquiryId,
                    '2' => $enquiryType,

                    '3' => $enquiryTitle,
                    '4' => $enquiryHasImage,
                    '5' => $enquiryImageLink,
                    '6' => $enquiryUserAccountType,

                    '7' => $isClosed,
                    '8' => $enquiryRoom,

                    '9' => $schoolName,

                    'a' => $createdByUserIsOnline,
                    'b' => $createdByUserName,
                    'c' => $createdByUserAbb,
                    'd' => $createdByUserHasImage,
                    'e' => $createdByUserImageLink,

                    'f' => $unreadMessageCount,
                    'g' => $isMuteByUser,
                    'h' => $lastMessage,

                    'i' => $dateClosed,
                    'j' => $dateCreated
                ));
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserIdFromEnquiryUserId($createdByEnquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM enquiry_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $createdByEnquiryUserId);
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

    public function getIsPrimeFromEnquiryUserId($createdByEnquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_prime FROM enquiry_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $createdByEnquiryUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPrime);
                $stmt->fetch();
                $stmt->close();
                return $isPrime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createEnquiry($guestSchoolId, $enquiryTitle, $enquiryDescription, $enquiryRoom,
                                  $enquiryHasImage, $enquiryImageLink, $enquiryType, $messageFirebaseId,
                                  $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO enquiries (enquiry_title, enquiry_description, enquiry_room,
            enquiry_has_image, enquiry_image_link,  enquiry_type, guest_school_id,
            is_school_prime,is_deleted,last_message,total_message_count,enquiry_is_closed,enquiry_user_account_type,
            date_created,date_modified,date_closed) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $user = new user();
            $school = new school();
            $isSchoolPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
            $dateCreated = getServerTimeComplete();
            $enquiryUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $isDeleted = 0;
            $enquiryIsClosed = 0;
            if ($isPrime) {
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $userName = $user->getUserNameFromUserId($userId);
            }
            $lastMessage = $userName . " - " . $enquiryTitle . " : " . $enquiryDescription;
            $totalMessagesCount = 1;
            $stmt->bind_param("sssisiiiisiissss", $enquiryTitle, $enquiryDescription, $enquiryRoom,
                $enquiryHasImage, $enquiryImageLink, $enquiryType, $guestSchoolId,
                $isSchoolPrime, $isDeleted, $lastMessage, $totalMessagesCount, $enquiryIsClosed, $enquiryUserAccountType,
                $dateCreated, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $enquiryId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO enquiry_users (enquiry_id,user_id,is_prime,is_mute,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
                $muteByUser = 0;
                $isCreator = 1;
                $messageReadCount = 1;

                $stmt->bind_param("iiiiiis", $enquiryId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $enquiryUserId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO enquiries_prime_users (enquiry_id,enquiry_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?,?);");
                    $stmt->bind_param("iiiis", $enquiryId, $enquiryUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                }

                $stmt = $this->con->prepare("UPDATE enquiries SET created_by_enquiry_user_id = ?, closed_by_enquiry_user_id = ? 
                WHERE enquiries.enquiry_id = ?;");
                $stmt->bind_param("iii", $enquiryUserId, $enquiryUserId, $enquiryId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();

                $messageText = $enquiryTitle . " - " . $enquiryDescription;
                $messageType = "text";

                $stmt = $this->con->prepare("INSERT INTO enquiry_chat_messages (enquiry_id,enquiry_user_id,
                firebase_message_id,message,message_type,date_created) 
                VALUES (?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("iissss", $enquiryId, $enquiryUserId, $messageFirebaseId, $messageText, $messageType, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $stmt->close();
                }

                if ($isSchoolPrime > 0) {
                    $this->notifySchoolOfNewEnquiry($guestSchoolId, $enquiryTitle,
                        $enquiryType, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $this->notifyMainUsersOfNewSchoolEnquiry($guestSchoolId, $enquiryTitle, $enquiryType, $userId,
                        $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function closeEnquiry($enquiryId, $userId, $isPrime,
                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $currentEnquiryIsClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
        if ($currentEnquiryIsClosed > 0) {
            $enquiryIsClosed = 0;
            if ($this->userExistsEnquiryUsers($enquiryId, $userId, $isPrime)) {
                if ($isPrime > 0) {
                    $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $enquiryUserId = $this->getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime);
                }
            } else {
                $stmt = $this->con->prepare("INSERT INTO enquiry_users (enquiry_id,user_id,is_prime,is_mute,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
                $muteByUser = 0;
                $isCreator = 0;
                $messageReadCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("iiiiiis", $enquiryId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $enquiryUserId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO enquiries_prime_users (enquiry_id,enquiry_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?,?);");
                    $stmt->bind_param("iiiis", $enquiryId, $enquiryUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                }
            }

            $stmt = $this->con->prepare("UPDATE enquiries SET
            enquiry_is_closed = ?,date_closed = ? , closed_by_enquiry_user_id = ?
            WHERE enquiries.enquiry_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isii", $enquiryIsClosed, $dateModified, $enquiryUserId, $enquiryId);
            if ($stmt->execute()) {
                $stmt->close();

                $this->notifyEnquiryUsersOfEnquiryReopened($enquiryId, $enquiryUserId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } else {
            $enquiryIsClosed = 1;
            if ($this->userExistsEnquiryUsers($enquiryId, $userId, $isPrime)) {
                if ($isPrime > 0) {
                    $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $enquiryUserId = $this->getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime);
                }
            } else {
                $stmt = $this->con->prepare("INSERT INTO enquiry_users (enquiry_id,user_id,is_prime,is_mute,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
                $muteByUser = 0;
                $isCreator = 0;
                $messageReadCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("iiiiiis", $enquiryId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $enquiryUserId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO enquiries_prime_users (enquiry_id,enquiry_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?,?);");
                    $stmt->bind_param("iiiis", $enquiryId, $enquiryUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                }
            }

            $stmt = $this->con->prepare("UPDATE enquiries SET
            enquiry_is_closed = ?,date_closed = ? , closed_by_enquiry_user_id = ?
            WHERE enquiries.enquiry_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isii", $enquiryIsClosed, $dateModified, $enquiryUserId, $enquiryId);
            if ($stmt->execute()) {
                $stmt->close();

                $this->notifyEnquiryUsersOfEnquiryClosed($enquiryId, $enquiryUserId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function getListOfMyEnquiries($isDeleted, $userId,
                                         $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($isPrime > 0) {
                $queryListOfPrimeUserEnquiries = "SELECT enquiries_prime_user_id FROM enquiries_prime_users 
                where user_prime_id = $userPrimeId and user_account_id = $userAccountId and user_sub_account_type = $userSubAccountType;";
                $responseListOfPrimeUserEnquiries = array();
                $user = new user();
                $school = new school();

                $resultListOfPrimeUserEnquiries = mysqli_query($this->con, $queryListOfPrimeUserEnquiries);
                while ($row = mysqli_fetch_array($resultListOfPrimeUserEnquiries)) {
                    $enquiryPrimeUserId = $row['enquiries_prime_user_id'];
                    $enquiryUserId = $this->getEnquiryIdFromEnquiryPrimeUserId($enquiryPrimeUserId);
                    $isCreator = $this->getIsCreatorFromEnquiryUserId($enquiryUserId);
                    if ($isCreator > 0) {
                        $enquiryId = $this->getEnquiryIdFromEnquiryUserId($enquiryUserId);
                        $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                        if ($isDeleted == $isEnquiryDeleted) {
                            $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                            $enquiryType = $this->getEnquiryTypeFromEnquiryId($enquiryId);
                            $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
                            $isClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
                            $enquiryRoom = $this->getEnquiryRoomFromEnquiryId($enquiryId);

                            $enquiryHasImage = $this->getEnquiryHasImageFromEnquiryId($enquiryId);
                            $enquiryImageLink = $this->getEnquiryImageLinkFromEnquiryId($enquiryId);

                            $schoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);
                            $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                            $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                            $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                            $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                            if ($isClosed > 0) {
                                $closedByEnquiryUserId = $this->getClosedByEnquiryUserIdFromEnquiryId($enquiryId);
                                $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                                $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);;
                                if ($closedByUserIsPrime > 0) {
                                    $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                } else {
                                    $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                                }
                            } else {
                                $closedByUserName = "";
                            }

                            $totalMessageCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
                            $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                            $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                            $lastMessage = $this->getLastMessageFromEnquiryId($enquiryId);

                            if ($isClosed > 0) {
                                $dateClosed = getTimeAgo($this->getDateClosedFromEnquiryId($enquiryId));
                            } else {
                                $dateClosed = "";
                            }

                            $dateCreated = getTimeAgo($this->getDateCreatedFromEnquiryId($enquiryId));

                            array_push($responseListOfPrimeUserEnquiries, array(
                                '1' => $enquiryId,
                                '2' => $enquiryType,

                                '3' => $enquiryTitle,
                                '4' => $enquiryHasImage,
                                '5' => $enquiryImageLink,
                                '6' => $userSubAccountType,

                                '7' => $isClosed,
                                '8' => $enquiryRoom,

                                '9' => $schoolName,

                                'a' => 0,
                                'b' => $closedByUserName,
                                'c' => $schoolAbb,
                                'd' => $schoolHasImage,
                                'e' => $schoolImageLink,

                                'f' => $unreadMessageCount,
                                'g' => $isMuteByUser,
                                'h' => $lastMessage,

                                'i' => $dateClosed,
                                'j' => $dateCreated
                            ));
                        }
                    }
                }

                if (isset($responseListOfPrimeUserEnquiries)) {
                    return $responseListOfPrimeUserEnquiries;
                } else {
                    return false;
                }
            } else {
                $queryListOfUserEnquiries = "SELECT enquiry_user_id FROM enquiry_users where user_id = $userId and is_prime = $isPrime;";
                $responseListOfUserEnquiries = array();
                $user = new user();
                $school = new school();

                $resultListOfUserEnquiries = mysqli_query($this->con, $queryListOfUserEnquiries);
                while ($row = mysqli_fetch_array($resultListOfUserEnquiries)) {
                    $enquiryUserId = $row['enquiry_user_id'];
                    $isCreator = $this->getIsCreatorFromEnquiryUserId($enquiryUserId);
                    if ($isCreator > 0) {
                        $enquiryId = $this->getEnquiryIdFromEnquiryUserId($enquiryUserId);
                        $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                        if ($isDeleted == $isEnquiryDeleted) {
                            $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                            $enquiryType = $this->getEnquiryTypeFromEnquiryId($enquiryId);
                            $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
                            $isClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
                            $enquiryRoom = $this->getEnquiryRoomFromEnquiryId($enquiryId);

                            $enquiryHasImage = $this->getEnquiryHasImageFromEnquiryId($enquiryId);
                            $enquiryImageLink = $this->getEnquiryImageLinkFromEnquiryId($enquiryId);

                            $schoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);
                            $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                            $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                            $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                            $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                            if ($isClosed > 0) {
                                $closedByEnquiryUserId = $this->getClosedByEnquiryUserIdFromEnquiryId($enquiryId);
                                $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                                $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                                if ($closedByUserIsPrime > 0) {
                                    $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                } else {
                                    $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                                }
                            } else {
                                $closedByUserName = "";
                            }

                            $totalMessageCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
                            $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                            $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                            $lastMessage = $this->getLastMessageFromEnquiryId($enquiryId);

                            if ($isClosed > 0) {
                                $dateClosed = getTimeAgo($this->getDateClosedFromEnquiryId($enquiryId));
                            } else {
                                $dateClosed = "";
                            }

                            $dateCreated = getTimeAgo($this->getDateCreatedFromEnquiryId($enquiryId));

                            array_push($responseListOfUserEnquiries, array(
                                '1' => $enquiryId,
                                '2' => $enquiryType,

                                '3' => $enquiryTitle,
                                '4' => $enquiryHasImage,
                                '5' => $enquiryImageLink,
                                '6' => $userSubAccountType,

                                '7' => $isClosed,
                                '8' => $enquiryRoom,

                                '9' => $schoolName,

                                'a' => 0,
                                'b' => $closedByUserName,
                                'c' => $schoolAbb,
                                'd' => $schoolHasImage,
                                'e' => $schoolImageLink,

                                'f' => $unreadMessageCount,
                                'g' => $isMuteByUser,
                                'h' => $lastMessage,

                                'i' => $dateClosed,
                                'j' => $dateCreated
                            ));
                        }
                    }
                }

                if (isset($responseListOfUserEnquiries)) {
                    return $responseListOfUserEnquiries;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfMySchoolEnquiries($isDeleted, $guestSchoolId, $userId,
                                               $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($isPrime > 0) {
                $queryListOfPrimeUserEnquiries = "SELECT enquiries_prime_user_id FROM enquiries_prime_users where 
                user_prime_id = $userPrimeId and user_account_id = $userAccountId and user_sub_account_type = $userSubAccountType;";
                $responseListOfPrimeUserEnquiries = array();
                $user = new user();
                $school = new school();

                $resultListOfPrimeUserEnquiries = mysqli_query($this->con, $queryListOfPrimeUserEnquiries);
                while ($row = mysqli_fetch_array($resultListOfPrimeUserEnquiries)) {
                    $enquiryPrimeUserId = $row['enquiry_prime_user_id'];
                    $enquiryUserId = $this->getEnquiryIdFromEnquiryPrimeUserId($enquiryPrimeUserId);
                    $isCreator = $this->getIsCreatorFromEnquiryUserId($enquiryUserId);
                    if ($isCreator > 0) {
                        $enquiryId = $this->getEnquiryIdFromEnquiryUserId($enquiryUserId);
                        $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                        if ($isDeleted == $isEnquiryDeleted) {
                            $enquiryGuestSchoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);
                            if ($enquiryGuestSchoolId == $guestSchoolId) {
                                $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                                $enquiryType = $this->getEnquiryTypeFromEnquiryId($enquiryId);
                                $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
                                $enquiryDescription = $this->getEnquiryDescriptionFromEnquiryId($enquiryId);
                                $isClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
                                $enquiryRoom = $this->getEnquiryRoomFromEnquiryId($enquiryId);

                                $enquiryHasImage = $this->getEnquiryHasImageFromEnquiryId($enquiryId);
                                $enquiryImageLink = $this->getEnquiryImageLinkFromEnquiryId($enquiryId);

                                $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                                $schoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                                $schoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                                $schoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                                $createdByEnquiryUserId = $this->getCreatedByEnquiryUserIdFromEnquiryId($enquiryId);
                                $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                                $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                                $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                                if ($createdByUserIsPrime > 0) {
                                    $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                                    $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                                    $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                    $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                } else {
                                    $createdByUserSubAccountType = "Guest";
                                    $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                                    $createdByUserHasImage = 1;
                                    $createdByUserImageLink = $user->getUserPic($createdByUserId);
                                    $createdByUserAbb = "NA";
                                }

                                if ($isClosed > 0) {
                                    $closedByEnquiryUserId = $this->getClosedByEnquiryUserIdFromEnquiryId($enquiryId);
                                    $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);;
                                    $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                                    if ($closedByUserIsPrime > 0) {
                                        $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                                        $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                                        $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                                        $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                        $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                        $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                        $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                    } else {
                                        $closedByUserSubAccountType = "Guest";
                                        $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                                        $closedByUserHasImage = 1;
                                        $closedByUserImageLink = $user->getUserPic($closedByUserId);
                                        $closedByUserAbb = "NA";
                                    }
                                } else {
                                    $closedByUserIsOnline = 0;
                                    $closedByUserSubAccountType = "Guest";
                                    $closedByUserName = "";
                                    $closedByUserHasImage = 1;
                                    $closedByUserImageLink = "";
                                    $closedByUserAbb = "";
                                }

                                $totalMessageCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
                                $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                                $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                                $lastMessage = $this->getLastMessageFromEnquiryId($enquiryId);

                                $dateClosed = $this->getDateClosedFromEnquiryId($enquiryId);
                                $dateCreated = $this->getDateCreatedFromEnquiryId($enquiryId);

                                array_push($responseListOfPrimeUserEnquiries, array(
                                    'enquiry_id' => $enquiryId,
                                    'enquiry_type' => $enquiryType,
                                    'enquiry_title' => $enquiryTitle,
                                    'enquiry_description' => $enquiryDescription,
                                    'enquiry_has_image' => $enquiryHasImage,
                                    'enquiry_image_link' => $enquiryImageLink,
                                    'unread_message_count' => $unreadMessageCount,
                                    'is_mute_by_user' => $isMuteByUser,

                                    'enquiry_is_closed' => $isClosed,
                                    'enquiry_room' => $enquiryRoom,

                                    'school_name' => $schoolName,
                                    'school_abb' => $schoolAbb,
                                    'school_has_image' => $schoolHasImage,
                                    'school_image_link' => $schoolImageLink,

                                    'created_by_user_is_online' => $createdByUserIsOnline,
                                    'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                                    'created_by_user_name' => $createdByUserName,
                                    'created_by_user_abb' => $createdByUserAbb,
                                    'created_by_user_has_image' => $createdByUserHasImage,
                                    'created_by_user_image_link' => $createdByUserImageLink,

                                    'closed_by_user_is_online' => $closedByUserIsOnline,
                                    'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                                    'closed_by_user_name' => $closedByUserName,
                                    'closed_by_user_abb' => $closedByUserAbb,
                                    'closed_by_user_has_image' => $closedByUserHasImage,
                                    'closed_by_user_image_link' => $closedByUserImageLink,

                                    'un_read_message_count' => $unreadMessageCount,
                                    'last_message' => $lastMessage,

                                    'is_deleted' => $isDeleted,
                                    'date_closed' => $dateClosed,
                                    'date_created' => $dateCreated
                                ));
                            }
                        }
                    }
                }

                if (isset($responseListOfPrimeUserEnquiries)) {
                    return $responseListOfPrimeUserEnquiries;
                } else {
                    return false;
                }
            } else {
                $queryListOfUserEnquiries = "SELECT enquiry_user_id FROM enquiry_users where user_id = $userId and is_prime = $isPrime;";
                $responseListOfUserEnquiries = array();
                $user = new user();
                $school = new school();

                $resultListOfUserEnquiries = mysqli_query($this->con, $queryListOfUserEnquiries);
                while ($row = mysqli_fetch_array($resultListOfUserEnquiries)) {
                    $enquiryUserId = $row['enquiry_user_id'];
                    $isCreator = $this->getIsCreatorFromEnquiryUserId($enquiryUserId);
                    if ($isCreator > 0) {
                        $enquiryId = $this->getEnquiryIdFromEnquiryUserId($enquiryUserId);
                        $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                        if ($isDeleted == $isEnquiryDeleted) {
                            $enquiryGuestSchoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);
                            if ($enquiryGuestSchoolId == $guestSchoolId) {
                                $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                                $enquiryType = $this->getEnquiryTypeFromEnquiryId($enquiryId);
                                $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
                                $enquiryDescription = $this->getEnquiryDescriptionFromEnquiryId($enquiryId);
                                $isClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
                                $enquiryRoom = $this->getEnquiryRoomFromEnquiryId($enquiryId);

                                $enquiryHasImage = $this->getEnquiryHasImageFromEnquiryId($enquiryId);
                                $enquiryImageLink = $this->getEnquiryImageLinkFromEnquiryId($enquiryId);

                                $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                                $schoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                                $schoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                                $schoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                                $createdByEnquiryUserId = $this->getCreatedByEnquiryUserIdFromEnquiryId($enquiryId);
                                $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                                $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                                $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                                if ($createdByUserIsPrime > 0) {
                                    $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                                    $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                                    $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                    $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                                } else {
                                    $createdByUserSubAccountType = "Guest";
                                    $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                                    $createdByUserHasImage = 1;
                                    $createdByUserImageLink = $user->getUserPic($createdByUserId);
                                    $createdByUserAbb = "NA";
                                }

                                if ($isClosed > 0) {
                                    $closedByEnquiryUserId = $this->getClosedByEnquiryUserIdFromEnquiryId($enquiryId);
                                    $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                                    $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);;
                                    $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                                    if ($closedByUserIsPrime > 0) {
                                        $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                                        $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                                        $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                                        $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                        $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                        $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                        $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                                    } else {
                                        $closedByUserSubAccountType = "Guest";
                                        $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                                        $closedByUserHasImage = 1;
                                        $closedByUserImageLink = $user->getUserPic($closedByUserId);
                                        $closedByUserAbb = "NA";
                                    }
                                } else {
                                    $closedByUserIsOnline = 0;
                                    $closedByUserSubAccountType = "Guest";
                                    $closedByUserName = "";
                                    $closedByUserHasImage = 1;
                                    $closedByUserImageLink = "";
                                    $closedByUserAbb = "";
                                }

                                $totalMessageCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
                                $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                                $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                                $lastMessage = $this->getLastMessageFromEnquiryId($enquiryId);

                                $dateClosed = $this->getDateClosedFromEnquiryId($enquiryId);
                                $dateCreated = $this->getDateCreatedFromEnquiryId($enquiryId);

                                array_push($responseListOfUserEnquiries, array(
                                    'enquiry_id' => $enquiryId,
                                    'enquiry_type' => $enquiryType,
                                    'enquiry_title' => $enquiryTitle,
                                    'enquiry_description' => $enquiryDescription,
                                    'enquiry_has_image' => $enquiryHasImage,
                                    'enquiry_image_link' => $enquiryImageLink,
                                    'unread_message_count' => $unreadMessageCount,
                                    'is_mute_by_user' => $isMuteByUser,

                                    'enquiry_is_closed' => $isClosed,
                                    'enquiry_room' => $enquiryRoom,

                                    'school_name' => $schoolName,
                                    'school_abb' => $schoolAbb,
                                    'school_has_image' => $schoolHasImage,
                                    'school_image_link' => $schoolImageLink,

                                    'created_by_user_is_online' => $createdByUserIsOnline,
                                    'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                                    'created_by_user_name' => $createdByUserName,
                                    'created_by_user_abb' => $createdByUserAbb,
                                    'created_by_user_has_image' => $createdByUserHasImage,
                                    'created_by_user_image_link' => $createdByUserImageLink,

                                    'closed_by_user_is_online' => $closedByUserIsOnline,
                                    'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                                    'closed_by_user_name' => $closedByUserName,
                                    'closed_by_user_abb' => $closedByUserAbb,
                                    'closed_by_user_has_image' => $closedByUserHasImage,
                                    'closed_by_user_image_link' => $closedByUserImageLink,

                                    'un_read_message_count' => $unreadMessageCount,
                                    'last_message' => $lastMessage,

                                    'is_deleted' => $isDeleted,
                                    'date_closed' => $dateClosed,
                                    'date_created' => $dateCreated
                                ));
                            }
                        }
                    }
                }

                if (isset($responseListOfUserEnquiries)) {
                    return $responseListOfUserEnquiries;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfAllEnquiries($isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfSchoolEnquiries($isDeleted, $guestSchoolId,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfStudentsEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "student";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfTeachersEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "teacher";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfGuardiansEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "guardian";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfStaffEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "staff";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfPrincipalsEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "principal";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfTrusteesEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "trustee";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfExStudentsEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "exstudent";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getListOfGuestsEnquiries($isDeleted, $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $enquiryUserAccountType = "guest";
            $queryListOfEnquiries = "SELECT * FROM enquiries where is_deleted = $isDeleted and guest_school_id = $guestSchoolId 
            and enquiry_user_account_type = $enquiryUserAccountType;";
            $responseListOfEnquiries = array();
            $user = new user();
            $school = new school();

            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $isEnquiryDeleted = $this->getIsDeletedFromEnquiryId($enquiryId);
                if ($isDeleted == $isEnquiryDeleted) {
                    $enquiryType = $row['enquiry_type'];
                    $enquiryTitle = $row['enquiry_title'];
                    $enquiryDescription = $row['enquiry_description'];
                    $isClosed = $row['enquiry_is_closed'];
                    $enquiryRoom = $row['enquiry_room'];
                    $enquiryUserAccountType = $row['enquiry_user_account_type'];

                    $enquiryHasImage = $row['enquiry_has_image'];
                    $enquiryImageLink = $row['enquiry_image_link'];

                    $schoolId = $row['guest_school_id'];
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($schoolId);
                    $schoolAbb = $school->getGuestSchoolAbb($schoolId);
                    $schoolHasImage = $school->getGuestSchoolHasImage($schoolId);
                    $schoolImageLink = $school->getGuestSchoolImage($schoolId);

                    $createdByEnquiryUserId = $row['created_by_enquiry_user_id'];
                    $createdByUserId = $this->getUserIdFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($createdByEnquiryUserId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsPrime > 0) {
                        $createdByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId);
                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserSubAccountType = "Guest";
                        $createdByUserName = $user->getUserNameFromUserId($createdByUserId);
                        $createdByUserHasImage = 1;
                        $createdByUserImageLink = $user->getUserPic($createdByUserId);
                        $createdByUserAbb = "NA";
                    }

                    if ($isClosed > 0) {
                        $closedByEnquiryUserId = $row['closed_by_enquiry_user_id'];
                        $closedByUserId = $this->getUserIdFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsPrime = $this->getIsPrimeFromEnquiryUserId($closedByEnquiryUserId);
                        $closedByUserIsOnline = $user->isUserOnline($closedByUserId);
                        if ($closedByUserIsPrime > 0) {
                            $closedByUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserAccountId = $this->getUserAccountIdFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($closedByEnquiryUserId);
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                            $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        } else {
                            $closedByUserSubAccountType = "Guest";
                            $closedByUserName = $user->getUserNameFromUserId($closedByUserId);
                            $closedByUserHasImage = 1;
                            $closedByUserImageLink = $user->getUserPic($closedByUserId);
                            $closedByUserAbb = "NA";
                        }
                    } else {
                        $closedByUserIsOnline = 0;
                        $closedByUserSubAccountType = "Guest";
                        $closedByUserName = "";
                        $closedByUserHasImage = 1;
                        $closedByUserImageLink = "";
                        $closedByUserAbb = "";
                    }

                    $totalMessageCount = $row['total_message_count'];

                    if ($this->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $isMuteByUser = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
                        $lastReadMessageCount = $this->getMessageReadCountFromEnquiryUserId($enquiryUserId);
                        $unreadMessageCount = $totalMessageCount - $lastReadMessageCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                        $isMuteByUser = 0;
                    }

                    $lastMessage = $row['last_message'];
                    $dateClosed = $row['date_closed'];
                    $dateCreated = $row['date_created'];

                    array_push($responseListOfEnquiries, array(
                        'enquiry_id' => $enquiryId,
                        'enquiry_type' => $enquiryType,
                        'enquiry_title' => $enquiryTitle,
                        'enquiry_description' => $enquiryDescription,
                        'enquiry_has_image' => $enquiryHasImage,
                        'enquiry_image_link' => $enquiryImageLink,
                        'unread_message_count' => $unreadMessageCount,
                        'is_mute_by_user' => $isMuteByUser,
                        'enquiry_user_account_type' => $enquiryUserAccountType,

                        'enquiry_is_closed' => $isClosed,
                        'enquiry_room' => $enquiryRoom,

                        'school_id' => $schoolId,
                        'school_name' => $schoolName,
                        'school_abb' => $schoolAbb,
                        'school_has_image' => $schoolHasImage,
                        'school_image_link' => $schoolImageLink,

                        'created_by_user_is_online' => $createdByUserIsOnline,
                        'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                        'created_by_user_name' => $createdByUserName,
                        'created_by_user_abb' => $createdByUserAbb,
                        'created_by_user_has_image' => $createdByUserHasImage,
                        'created_by_user_image_link' => $createdByUserImageLink,

                        'closed_by_user_is_online' => $closedByUserIsOnline,
                        'closed_by_user_sub_account_type' => $closedByUserSubAccountType,
                        'closed_by_user_name' => $closedByUserName,
                        'closed_by_user_abb' => $closedByUserAbb,
                        'closed_by_user_has_image' => $closedByUserHasImage,
                        'closed_by_user_image_link' => $closedByUserImageLink,

                        'un_read_message_count' => $unreadMessageCount,
                        'last_message' => $lastMessage,

                        'is_deleted' => $isDeleted,
                        'date_closed' => $dateClosed,
                        'date_created' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfEnquiries)) {
                return $responseListOfEnquiries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function chatMessageEnquiry($enquiryId, $messageFirebaseId, $messageText, $messageType,
                                       $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->userExistsEnquiryUsers($enquiryId, $userId, $isPrime)) {
            if ($isPrime > 0) {
                $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $enquiryUserId = $this->getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime);
            }
        } else {
            $stmt = $this->con->prepare("INSERT INTO enquiry_users (enquiry_id,user_id,is_prime,is_mute,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
            $muteByUser = 0;
            $isCreator = 0;
            $messageReadCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiiiis", $enquiryId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            $stmt->execute();
            $enquiryUserId = mysqli_insert_id($this->con);
            $stmt->close();

            if ($isPrime > 0) {
                $stmt = $this->con->prepare("INSERT INTO enquiries_prime_users (enquiry_id,enquiry_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?,?);");
                $stmt->bind_param("iiiis", $enquiryId, $enquiryUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();
            }
        }

        $stmt = $this->con->prepare("INSERT INTO enquiry_chat_messages (enquiry_id,enquiry_user_id,
                firebase_message_id,message,message_type,date_created) 
                VALUES (?,?,?,?,?,?);");
        $dateCreated = getServerTimeComplete();
        $stmt->bind_param("iissss", $enquiryId, $enquiryUserId, $messageFirebaseId, $messageText, $messageType, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

            $this->addTotalMessageCountEnquiryChat($enquiryId, $lastMessage);
            $this->setMessageReadCountFromEnquiryUserId($enquiryUserId);
            $this->notifyEnquiryUsersNewMessage($enquiryId, $enquiryUserId, $messageText, $messageType,
                $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);

            return true;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function muteEnquiry($enquiryId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->userExistsEnquiryUsers($enquiryId, $userId, $isPrime)) {
            if ($isPrime > 0) {
                $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $enquiryUserId = $this->getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime);
            }
            $currentIsMute = $this->getIsMuteFromEnquiryUserId($enquiryUserId);
            if ($currentIsMute > 0) {
                $isMute = 0;
                if ($this->setIsMuteFromEnquiryUserId($isMute, $enquiryUserId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $isMute = 1;
                if ($this->setIsMuteFromEnquiryUserId($isMute, $enquiryUserId)) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            $stmt = $this->con->prepare("INSERT INTO enquiry_users (enquiry_id,user_id,is_prime,is_mute,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
            $muteByUser = 1;
            $isCreator = 0;
            $messageReadCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiiiis", $enquiryId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $enquiryUserId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO enquiries_prime_users (enquiry_id,enquiry_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?,?);");
                    $stmt->bind_param("iiiis", $enquiryId, $enquiryUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                }
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    private function getEnquiryIsClosedFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_is_closed FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryIsClosed);
                $stmt->fetch();
                $stmt->close();
                return $enquiryIsClosed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userExistsEnquiryUsers($enquiryId, $userId, $isPrime)
    {
        $stmt = $this->con->prepare("SELECT enquiry_user_id FROM enquiry_users WHERE enquiry_id = ? AND user_id = ? AND is_prime = ?");
        $stmt->bind_param("iii", $enquiryId, $userId, $isPrime);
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
    }

    private function getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, 
                                                                                                $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_user_id FROM enquiries_prime_users WHERE enquiry_id = ? AND user_prime_id = ? AND user_account_id = ? 
            AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryUserId);
                $stmt->fetch();
                $stmt->close();
                return $enquiryUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_user_id FROM enquiry_users WHERE enquiry_id = ? AND user_id = ? AND is_prime = ?");
            $stmt->bind_param("iii", $enquiryId, $userId, $isPrime);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryUserId);
                $stmt->fetch();
                $stmt->close();
                return $enquiryUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalMessageCountFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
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

    private function addTotalMessageCountEnquiryChat($enquiryId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE enquiries SET total_message_count = (total_message_count + 1),last_message = ?,date_modified = ? 
            WHERE enquiries.enquiry_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $enquiryId);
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

    private function setMessageReadCountFromEnquiryUserId($enquiryUserId)
    {
        try {
            $enquiryId = $this->getEnquiryIdFromEnquiryUserId($enquiryUserId);
            $totalMessageCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);

            $stmt = $this->con->prepare("UPDATE enquiry_users SET message_read_count = ?,date_modified = ? 
            WHERE enquiry_users.enquiry_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $enquiryUserId);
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

    private function getEnquiryIdFromEnquiryUserId($enquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_id FROM enquiry_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $enquiryUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryId);
                $stmt->fetch();
                $stmt->close();
                return $enquiryId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getIsMuteFromEnquiryUserId($enquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_mute FROM enquiry_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $enquiryUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isMute);
                $stmt->fetch();
                $stmt->close();
                return $isMute;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsMuteFromEnquiryUserId($isMute, $enquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE enquiry_users SET is_mute = ?,date_modified = ? 
            WHERE enquiry_users.enquiry_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isMute, $dateModified, $enquiryUserId);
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

    private function getEnquiryIdFromEnquiryPrimeUserId($enquiryPrimeUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_user_id FROM enquiries_prime_users WHERE enquiries_prime_user_id = ?;");
            $stmt->bind_param("i", $enquiryPrimeUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryUserId);
                $stmt->fetch();
                $stmt->close();
                return $enquiryUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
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

    private function getIsCreatorFromEnquiryUserId($enquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_creator FROM enquiry_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $enquiryUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isCreator);
                $stmt->fetch();
                $stmt->close();
                return $isCreator;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryTypeFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_type FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryType);
                $stmt->fetch();
                $stmt->close();
                return $enquiryType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryTitleFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_title FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryTitle);
                $stmt->fetch();
                $stmt->close();
                return $enquiryTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryDescriptionFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_description FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryDescription);
                $stmt->fetch();
                $stmt->close();
                return $enquiryDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryRoomFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_room FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryRoom);
                $stmt->fetch();
                $stmt->close();
                return $enquiryRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryHasImageFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_has_image FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryHasImage);
                $stmt->fetch();
                $stmt->close();
                return $enquiryHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiryImageLinkFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enquiry_image_link FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($enquiryImageLink);
                $stmt->fetch();
                $stmt->close();
                return $enquiryImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGuestSchoolIdFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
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

    private function getCreatedByEnquiryUserIdFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_enquiry_user_id FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByEnquiryUserId);
                $stmt->fetch();
                $stmt->close();
                return $createdByEnquiryUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromEnquiryUserId($createdByEnquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM enquiries_prime_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $createdByEnquiryUserId);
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

    private function getUserAccountIdFromEnquiryUserId($createdByEnquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM enquiries_prime_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $createdByEnquiryUserId);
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

    private function getUserSubAccountTypeFromEnquiryUserId($createdByEnquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM enquiries_prime_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $createdByEnquiryUserId);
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

    private function getClosedByEnquiryUserIdFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT closed_by_enquiry_user_id FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($closedByEnquiryUserId);
                $stmt->fetch();
                $stmt->close();
                return $closedByEnquiryUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMessageReadCountFromEnquiryUserId($enquiryUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT message_read_count FROM enquiry_users WHERE enquiry_user_id = ?;");
            $stmt->bind_param("i", $enquiryUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($messageReadCount);
                $stmt->fetch();
                $stmt->close();
                return $messageReadCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastMessageFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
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

    private function getDateClosedFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_closed FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateClosed);
                $stmt->fetch();
                $stmt->close();
                return $dateClosed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCreatedFromEnquiryId($enquiryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM enquiries WHERE enquiry_id = ?;");
            $stmt->bind_param("i", $enquiryId);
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

    private function userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT enquiries_prime_user_id FROM enquiries_prime_users WHERE enquiry_id = ? 
        AND user_prime_id = ? AND user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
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
    }

    public function checkForActiveEnquiry($guestSchoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($isPrime) {
            $response = false;
            $queryListOfEnquiries = "select enquiry_user_id, enquiry_id from enquiries_prime_users where user_prime_id = $userPrimeId 
            and user_account_id = $userAccountId and user_sub_account_type = $userSubAccountType;";
            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryUserId = $row['enquiry_user_id'];
                $enquiryId = $row['enquiry_id'];
                $isCreator = $this->getIsCreatorFromEnquiryUserId($enquiryUserId);
                if ($isCreator > 0) {
                    $enquiryIsClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
                    if ($enquiryIsClosed == 0) {
                        $currentGuestSchoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);
                        if ($guestSchoolId == $currentGuestSchoolId) {
                            $response = true;
                        }
                    }
                }
            }
        } else {
            $response = false;
            $isPrime = 0;
            $isCreator = 1;
            $queryListOfEnquiries = "select enquiry_id from enquiry_users where is_creator = $isCreator 
            and user_id = $userId and is_prime = $isPrime;";
            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $enquiryId = $row['enquiry_id'];
                $enquiryIsClosed = $this->getEnquiryIsClosedFromEnquiryId($enquiryId);
                if ($enquiryIsClosed == 0) {
                    $currentGuestSchoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);
                    if ($guestSchoolId == $currentGuestSchoolId) {
                        $response = true;
                    }
                }
            }
        }
        return $response;
    }

    public function setMessageReadCountChatEnquiry($enquiryId, $isPrime, $userId,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $this->iAmInThisEnquiryChat($enquiryId, $userId,$isPrime,
            $userPrimeId,$userAccountId,$userSubAccountType);

        if ($this->userExistsEnquiryUsers($enquiryId, $userId, $isPrime)) {
            if ($isPrime > 0) {
                $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $enquiryUserId = $this->getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime);
            }
            if ($this->setMessageReadCountFromEnquiryUserId($enquiryUserId)) {
                return true;
            } else {
                return false;
            }
        } else {
            $stmt = $this->con->prepare("INSERT INTO enquiry_users (enquiry_id,user_id,is_prime,is_mute,is_creator,message_read_count,date_created) 
                VALUES (?,?,?,?,?,?,?);");
            $muteByUser = 0;
            $isCreator = 0;
            $messageReadCount = $this->getTotalMessageCountFromEnquiryId($enquiryId);
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiiiis", $enquiryId, $userId, $isPrime, $muteByUser, $isCreator, $messageReadCount, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $enquiryUserId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO enquiries_prime_users (enquiry_id,enquiry_user_id,user_prime_id,user_account_id,user_sub_account_type) 
                    VALUES (?,?,?,?,?);");
                    $stmt->bind_param("iiiis", $enquiryId, $enquiryUserId, $userPrimeId, $userAccountId, $userSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                }

                if ($this->setMessageReadCountFromEnquiryUserId($enquiryUserId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function iAmInThisEnquiryChat($enquiryId, $userId, $isPrime,
                                         $userPrimeId,$userAccountId,$userSubAccountType)
    {
        $user = new user();
        $enquiries = new enquiries();

        $userOnline = true;
        $activityTag = "enquiry_chat_activity";
        $activitySubTag = "enquiry_chat_id_" . $enquiryId;
        
        if($isPrime){
            if ($enquiries->userExistsEnquiryPrimeUsers($enquiryId, $userPrimeId, 
                $userAccountId, $userSubAccountType)) {
                $enquiryUserId = $this->getEnquiryUserIdFromUserPrimeIdUserAccountIdUserSubAccountTypeAndEnquiryId($enquiryId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
                $enquiries->setMessageReadCountFromEnquiryUserId($enquiryUserId);
            }
        }else{
            if ($enquiries->userExistsEnquiryUsers($enquiryId, $userId, $isPrime)) {
                $enquiryUserId = $this->getEnquiryUserIdFromUserIdIsPrimeAndEnquiryId($enquiryId, $userId, $isPrime);
                $enquiries->setMessageReadCountFromEnquiryUserId($enquiryUserId);
            }
        }
        
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    private function getEnquiryTypeTextFromEnquiryType($enquiryType)
    {
        switch ($enquiryType) {
            case 0: {
            }return "Admission";

            case 1: {
            }return "Business";

            case 2: {
            }return "Job Openings";

            case 3: {
            }return "Other";

            default: {
            }return "Other";
        }
    }

    private function notifySchoolOfNewEnquiry($guestSchoolId, $enquiryTitle,
                                              $enquiryType, $userId, $isPrime,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_enquiry";

        $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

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

        $contentTitle = $enquiryTitle . " - New Enquiry";
        $contentText = $userName . " has an enquiry. Enquiry type - " . strtolower($this->getEnquiryTypeTextFromEnquiryType($enquiryType))
            . "User type - " . strtolower($userAccountType);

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
        $appActivated = 0;
        $staffUserSubAccountType = "StaffTypeD";
        $queryListOfSchoolEnquiryStaff = "select prime_id, staff_id, user_sub_account_type from prime_staff 
        where user_sub_account_type = $staffUserSubAccountType and school_id = $schoolId and is_deleted = $isDeleted 
        and staff_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolEnquiryStaff = mysqli_query($this->con, $queryListOfSchoolEnquiryStaff);
        while ($row = mysqli_fetch_array($resultListOfSchoolEnquiryStaff)) {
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

        $queryListOfSchoolEnquirySchoolAdmin = "select prime_id, school_admin_id, user_sub_account_type from prime_school_admin 
        where school_id = $schoolId and is_deleted = $isDeleted and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolEnquirySchoolAdmin = mysqli_query($this->con, $queryListOfSchoolEnquirySchoolAdmin);
        while ($row = mysqli_fetch_array($resultListOfSchoolEnquirySchoolAdmin)) {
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

    private function notifyMainUsersOfNewSchoolEnquiry($guestSchoolId, $enquiryTitle, $enquiryType, $userId,
                                                       $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_enquiry";

        $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);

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

        $contentTitle = $enquiryTitle . " - New Enquiry";
        $contentText = $userName . " has an enquiry. Enquiry type - " . strtolower($this->getEnquiryTypeTextFromEnquiryType($enquiryType))
            . "User type - " . strtolower($userAccountType);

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
        $queryListOfSchoolEnquiryMain = "select user_prime_id, main_id, user_sub_account_type from prime_main where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolEnquiryMain = mysqli_query($this->con, $queryListOfSchoolEnquiryMain);
        while ($row = mysqli_fetch_array($resultListOfSchoolEnquiryMain)) {
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserAccountId = $row['main_id'];
            $schoolId = 1;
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

    private function notifyEnquiryUsersOfEnquiryReopened($enquiryId, $enquiryUserId, $userId, $isPrime,
                                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $typeId = "enquiry_re_opened";

        $guestSchoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);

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
        $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
        $enquiryType = $this->getEnquiryTypeFromEnquiryId($enquiryId);

        $contentTitle = $userName . " has reopened the enquiry titled : " . $enquiryTitle . " - Enquiry reopened";
        $contentText = "Enquiry type - " . strtolower($this->getEnquiryTypeTextFromEnquiryType($enquiryType))
            . "User type - " . strtolower($userAccountType);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfEnquiryUsers = "select enquiry_user_id, user_id, is_prime from enquiry_users where enquiry_id = $enquiryId;";
        $resultListOfEnquiryUsers = mysqli_query($this->con, $queryListOfEnquiryUsers);
        while ($row = mysqli_fetch_array($resultListOfEnquiryUsers)) {
            $currentEnquiryUserId = $row['enquiry_user_id'];
            if ($enquiryUserId == $currentEnquiryUserId) {
                /* Do nothing */
            } else {
                $currentUserId = $row['user_id'];
                $currentIsPrime = $row['is_prime'];
                if ($currentIsPrime > 0) {
                    $currentUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($currentEnquiryUserId);
                    $currentUserAccountId = $this->getUserAccountIdFromEnquiryUserId($currentEnquiryUserId);
                    $currentUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($currentEnquiryUserId);
                    $currentSchoolId = $user->getSchoolIdFromUserPrimeId($currentUserPrimeId);
                    $schoolTitle = $school->getPrimeSchoolTitle($currentSchoolId);
                } else {
                    $currentUserPrimeId = 0;
                    $currentUserAccountId = 0;
                    $currentUserSubAccountType = "";
                    $currentSchoolId = 0;
                    $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                }

                $this->sendNotificationSimple($typeId, $currentSchoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $currentUserId,
                    $currentIsPrime, $currentUserPrimeId, $currentUserAccountId,
                    $currentUserSubAccountType);
            }
        }
    }

    private function notifyEnquiryUsersOfEnquiryClosed($enquiryId, $enquiryUserId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $typeId = "enquiry_closed";

        $guestSchoolId = $this->getGuestSchoolIdFromEnquiryId($enquiryId);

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
        $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
        $enquiryType = $this->getEnquiryTypeFromEnquiryId($enquiryId);

        $contentTitle = $userName . " has closed the enquiry titled : " . $enquiryTitle . " - Enquiry closed";
        $contentText = "Enquiry type - " . strtolower($this->getEnquiryTypeTextFromEnquiryType($enquiryType))
            . "User type - " . strtolower($userAccountType);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfEnquiryUsers = "select enquiry_user_id, user_id, is_prime from enquiry_users where enquiry_id = $enquiryId;";
        $resultListOfEnquiryUsers = mysqli_query($this->con, $queryListOfEnquiryUsers);
        while ($row = mysqli_fetch_array($resultListOfEnquiryUsers)) {
            $currentEnquiryUserId = $row['enquiry_user_id'];
            if ($enquiryUserId == $currentEnquiryUserId) {
                /* Do nothing */
            } else {
                $currentUserId = $row['user_id'];
                $currentIsPrime = $row['is_prime'];
                if ($currentIsPrime > 0) {
                    $currentUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($currentEnquiryUserId);
                    $currentUserAccountId = $this->getUserAccountIdFromEnquiryUserId($currentEnquiryUserId);
                    $currentUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($currentEnquiryUserId);
                    $currentSchoolId = $user->getSchoolIdFromUserPrimeId($currentUserPrimeId);
                    $schoolTitle = $school->getPrimeSchoolTitle($currentSchoolId);
                } else {
                    $currentUserPrimeId = 0;
                    $currentUserAccountId = 0;
                    $currentUserSubAccountType = "";
                    $currentSchoolId = 0;
                    $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                }

                $this->sendNotificationSimple($typeId, $currentSchoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $currentUserId,
                    $currentIsPrime, $currentUserPrimeId, $currentUserAccountId,
                    $currentUserSubAccountType);
            }
        }
    }

    private function notifyEnquiryUsersNewMessage($enquiryId, $enquiryUserId, $messageText, $messageType,
                                                  $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $activitySubTag = "enquiry_id_" . $enquiryId;

        $enquiryTitle = $this->getEnquiryTitleFromEnquiryId($enquiryId);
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

        $isMute = 0;
        $queryListOfEnquiryUsers = "select enquiry_user_id, user_id, is_prime from enquiry_users where enquiry_id = $enquiryId and is_mute = $isMute;";
        $resultListOfEnquiryUsers = mysqli_query($this->con, $queryListOfEnquiryUsers);
        while ($row = mysqli_fetch_array($resultListOfEnquiryUsers)) {
            $currentEnquiryUserId = $row['enquiry_user_id'];
            if ($enquiryUserId == $currentEnquiryUserId) {
                /* Do nothing */
            } else {
                $currentUserId = $row['user_id'];
                $currentIsPrime = $row['is_prime'];
                if ($currentIsPrime > 0) {
                    $currentUserPrimeId = $this->getUserPrimeIdFromEnquiryUserId($currentEnquiryUserId);
                    $currentUserAccountId = $this->getUserAccountIdFromEnquiryUserId($currentEnquiryUserId);
                    $currentUserSubAccountType = $this->getUserSubAccountTypeFromEnquiryUserId($currentEnquiryUserId);
                } else {
                    $currentUserPrimeId = 0;
                    $currentUserAccountId = 0;
                    $currentUserSubAccountType = "";
                }

                if ($messageByUserHasPic > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $messageByUserPicLink;
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }
                if (strcasecmp($messageType, 'text') == 0) {
                    $contentTitle = "New message in - " . $enquiryTitle;
                    $contentText = $messageByUserName . " - " . $messageText;
                    $clientSupportRequestHasImage = 0;
                    $clientSupportRequestImageLink = "";
                } else {
                    $contentTitle = "New image in - " . $enquiryTitle;
                    $contentText = $messageByUserName . " posted an image";
                    $clientSupportRequestHasImage = 1;
                    $clientSupportRequestImageLink = $messageText;
                }

                $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($currentUserId);

                if ($user->isUserOnline($currentUserId)) {
                    if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                        /*Do nothing*/
                    } else {
                        $this->sendNotificationEnquiryNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                            $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
                    }
                } else {
                    $this->sendNotificationEnquiryNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $clientSupportRequestHasImage, $clientSupportRequestImageLink, $currentUserId, $currentIsPrime,
                        $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
                }
            }
        }
    }

    private function sendNotificationEnquiryNewMessage($contentTitle, $contentText, $hasLargeIcon,
                                                       $largeIconLink, $clientSupportRequestHasImage, $clientSupportRequestImageLink,
                                                       $currentUserId, $currentIsPrime, $currentUserPrimeId,
                                                       $currentUserAccountId, $currentUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "enquiry_new_message";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Eq";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $lines = array();
        $groupTag = "enquiry";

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
        $largeIconAbb = "Eq";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "enquiry";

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

    public function getNumberOfActiveEnquiriesFromSchoolId($schoolId)
    {
        try {
            $school = new school();
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            
            $iterator = 0;
            $queryListOfEnquiries = "select enquiry_id from enquiries where guest_school_id = $guestSchoolId and 
            is_deleted = 0 and enquiry_is_closed = 0;";
            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTotalEnquiriesFromSchoolId($schoolId)
    {
        try {
            $school = new school();
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

            $iterator = 0;
            $queryListOfEnquiries = "select enquiry_id from enquiries where guest_school_id = $guestSchoolId and 
            is_deleted = 0 and enquiry_is_closed = 1;";
            $resultListOfEnquiries = mysqli_query($this->con, $queryListOfEnquiries);
            while ($row = mysqli_fetch_array($resultListOfEnquiries)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}

