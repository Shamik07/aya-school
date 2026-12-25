<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class club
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

    public function createClub($schoolId, $hasImage, $imageLink, $title, $description, $clubAbb,
                               $hasTitleImage, $titleImageLink, $room,
                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO club (school_id, title, description, has_image, image_link, club_abb, room,
            last_message,number_of_members,total_messages_count,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,has_title_image,title_image) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $totalMessagesCount = 0;
            $numberOfClubMembers = 1;
            $lastMessage = "";

            $stmt->bind_param("ississssiiiiisssis", $schoolId, $title, $description, $hasImage, $imageLink, $clubAbb, $room,
                $lastMessage, $numberOfClubMembers, $totalMessagesCount, $isDeleted, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated,$hasTitleImage,$titleImageLink);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $clubId = mysqli_insert_id($this->con);
                $stmt->close();

                $isDeleted = 0;
                $isApproved = 1;
                $stmt = $this->con->prepare("INSERT INTO club_pending_members (club_id,is_approved,is_deleted,
                user_prime_id,user_account_id,user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiiisss", $clubId, $isApproved, $isDeleted, $userPrimeId, $userAccountId,
                    $userSubAccountType, $dateCreated, $dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $clubPendingMemberId = mysqli_insert_id($this->con);
                $stmt->close();

                $isMute = 0;
                $isAdmin = 1;
                $lastReadMessageCount = 0;
                $stmt = $this->con->prepare("INSERT INTO club_members (club_pending_member_id,club_id,is_mute,
                last_read_messages_count,is_deleted,user_prime_id,user_account_id,user_sub_account_type,
                date_created,date_modified,is_admin) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiiiiisssi", $clubPendingMemberId, $clubId, $isMute, $lastReadMessageCount,
                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,$isAdmin);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $clubMemberId = mysqli_insert_id($this->con);
                $stmt->close();

                $isDeleted = 0;
                $stmt = $this->con->prepare("INSERT INTO club_admins (club_id,is_deleted,club_member_id,
                date_created,date_modified) VALUES (?,?,?,?,?);");
                $stmt->bind_param("iiiss", $clubId, $isDeleted, $clubMemberId, $dateCreated, $dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $clubAdminId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("UPDATE club_members SET approved_by_admin_id = ?,date_modified = ? 
                WHERE club_members.club_member_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $clubAdminId, $dateModified, $clubMemberId);
                $stmt->execute();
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

    public function updateClub($clubId, $hasImage, $imageLink, $title, $description, $clubAbb,
                               $hasTitleImage, $titleImageLink, $userPrimeId,
                               $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                if ($userIsAClubAdmin > 0) {
                    $stmt = $this->con->prepare("UPDATE club SET has_image = ?,image_link = ?,title = ?,description = ?,
                    club_abb = ?,date_modified = ?,has_title_image = ?,title_image = ? 
                    WHERE club.club_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isssssisi", $hasImage, $imageLink, $title, $description, $clubAbb, $dateModified,
                        $hasTitleImage, $titleImageLink,$clubId);
                    if ($stmt->execute()) {
                        $stmt->close();
                        $this->notifyClubMembersOfChangesToClub($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        $stmt->close();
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

    public function listOfClubs($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();
            $queryListOfClubs = "select * from club where is_deleted = $isDeleted order by date_created desc;";
            $resultListOfClubs = mysqli_query($this->con, $queryListOfClubs);
            $responseListOfClubs = array();
            while ($row = mysqli_fetch_array($resultListOfClubs)) {
                $clubId = $row['club_id'];
                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $title = $row['title'];
                $description = $row['description'];
                $clubAbb = $row['club_abb'];
                $room = $row['room'];
                $lastMessage = $row['last_message'];
                $numberOfMembers = $row['number_of_members'];
                $totalMessagesCount = $row['total_messages_count'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $clubCreatedSince = getTimeAgo($dateCreated);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfClubs, array(
                    'club_id' => $clubId,
                    'club_school_id' => $schoolId,
                    'club_school_title' => $schoolTitle,
                    'club_has_image' => $hasImage,
                    'club_image_link' => $imageLink,
                    'club_abb' => $clubAbb,
                    'club_title' => $title,
                    'club_description' => $description,
                    'club_room' => $room,
                    'club_last_message' => $lastMessage,
                    'club_number_of_members' => $numberOfMembers,
                    'club_total_messages_count' => $totalMessagesCount,
                    'club_created_by_user_prime_id' => $createdByUserPrimeId,
                    'club_created_by_user_account_id' => $createdByUserAccountId,
                    'club_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'club_created_by_user_name' => $createdByUserName,
                    'club_created_by_user_has_image' => $createdByUserHasImage,
                    'club_created_by_user_image_link' => $createdByUserImageLink,
                    'club_created_by_user_abb' => $createdByUserAbb,
                    'club_created_since' => $clubCreatedSince
                ));
            }

            if (isset($responseListOfClubs)) {
                $json = array('list_of_clubs' => $responseListOfClubs);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolClubs($isDeleted, $schoolId)
    {
        try {
            $responseListOfMyClubs = array();
            $responseListOfSchoolClubs = array();

            $queryListOfClubs = "select club_id, has_image, image_link, title, has_title_image, title_image,
            description, club_abb, last_message, number_of_members, total_messages_count, date_created 
            from club where school_id = $schoolId and is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfClubs = mysqli_query($this->con, $queryListOfClubs);

            while ($row = mysqli_fetch_array($resultListOfClubs)) {
                $clubId = $row['club_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $title = $row['title'];
                $hasTitleImage = $row['has_title_image'];
                $titleImage = $row['title_image'];
                $description = $row['description'];
                $clubAbb = $row['club_abb'];
                $lastMessage = $row['last_message'];
                $numberOfMembers = $row['number_of_members'];
                $totalMessagesCount = $row['total_messages_count'];
                $dateCreated = $row['date_created'];
                $clubCreatedSince = getTimeAgo($dateCreated);

                array_push($responseListOfSchoolClubs, array(
                    '1' => $clubId,
                    '2' => $title,
                    '3' => $hasTitleImage,
                    '4' => $titleImage,
                    '5' => $description,
                    '6' => $numberOfMembers,
                    '7' => $clubAbb,
                    '8' => $hasImage,
                    '9' => $imageLink,
                    'a' => 0,
                    'b' => $clubCreatedSince
                ));
            }

            if (isset($responseListOfMyClubs) && (isset($responseListOfSchoolClubs))) {
                $json = array('1' => $responseListOfMyClubs,
                    '2' => $responseListOfSchoolClubs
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

    public function listOfMySchoolClubs($isDeleted, $schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryListOfClubs = "select club_id, has_image, image_link, title, has_title_image, title_image, 
            description, club_abb, last_message, number_of_members, total_messages_count, date_created 
            from club where school_id = $schoolId and is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfClubs = mysqli_query($this->con, $queryListOfClubs);
            $responseListOfMyClubs = array();
            $responseListOfSchoolClubs = array();
            while ($row = mysqli_fetch_array($resultListOfClubs)) {
                $clubId = $row['club_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $title = $row['title'];
                $hasTitleImage = $row['has_title_image'];
                $titleImage = $row['title_image'];
                $description = $row['description'];
                $clubAbb = $row['club_abb'];
                $lastMessage = $row['last_message'];
                $numberOfMembers = $row['number_of_members'];
                $totalMessagesCount = $row['total_messages_count'];
                $dateCreated = $row['date_created'];
                $clubCreatedSince = getTimeAgo($dateCreated);

                if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $isAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);

                    $lastReadMessagesCount = $this->getLastReadMessagesCountFromClubMemberId($clubMemberId);
                    $unreadMessagesCount = $totalMessagesCount - $lastReadMessagesCount;

                    array_push($responseListOfMyClubs, array(
                        '1' => $clubId,
                        '2' => $title,
                        '3' => $hasImage,
                        '4' => $imageLink,
                        '5' => $clubAbb,
                        '6' => $unreadMessagesCount,
                        '7' => $lastMessage,
                        '8' => $numberOfMembers,
                        '9' => $isAdmin,
                        'a' => $hasTitleImage,
                        'b' => $titleImage,
                        'c' => $description
                    ));
                } else {
                    if($this->userExistsUnDeletedInClubPendingMembers($clubId, $userPrimeId, $userAccountId, $userSubAccountType)){
                        $userHasApplied = 1;
                    }else{
                        $userHasApplied = 0;
                    }

                    array_push($responseListOfSchoolClubs, array(
                        '1' => $clubId,
                        '2' => $title,
                        '3' => $hasTitleImage,
                        '4' => $titleImage,
                        '5' => $description,
                        '6' => $numberOfMembers,
                        '7' => $clubAbb,
                        '8' => $hasImage,
                        '9' => $imageLink,
                        'a' => $userHasApplied,
                        'b' => $clubCreatedSince
                    ));
                }
            }

            if (isset($responseListOfMyClubs) ||
                (isset($responseListOfSchoolClubs))) {
                $json = array('1' => $responseListOfMyClubs,
                    '2' => $responseListOfSchoolClubs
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

    public function listOfMembersClub($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $isDeleted = 0;

            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $userIsAClubMember = 1;
                $userClubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($userClubMemberId);
            } else {
                $userIsAClubMember = 0;
                $userIsAClubAdmin = 0;
            }

            $responseListOfMembersClub = array();

            $queryListOfMembersClub = "select club_member_id, is_admin, approved_by_admin_id, user_prime_id,
            user_prime_id, user_account_id, user_sub_account_type, date_created
            from club_members where club_id = $clubId and is_deleted = $isDeleted 
            order by date_created desc;";
            $resultListOfMembersClub = mysqli_query($this->con, $queryListOfMembersClub);
            while ($row = mysqli_fetch_array($resultListOfMembersClub)) {
                $clubMemberId = $row['club_member_id'];
                $isAdmin = $row['is_admin'];
                $approvedByAdminId = $row['approved_by_admin_id'];
                $clubMemberUserPrimeId = $row['user_prime_id'];
                $clubMemberUserAccountId = $row['user_account_id'];
                $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                $dateCreated = $row['date_created'];

                $isPending = 0;

                $approvedByAdminClubMemberId = $this->getClubMemberIdFromClubAdminId($approvedByAdminId);
                $approvedByAdminUserPrimeId = $this->getUserPrimeIdFromClubMemberId($approvedByAdminClubMemberId);
                $approvedByAdminUserAccountId = $this->getUserAccountIdFromClubMemberId($approvedByAdminClubMemberId);
                $approvedByAdminUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($approvedByAdminClubMemberId);
                $approvedByAdminUserName = $user->getOfficialUserName($approvedByAdminUserPrimeId, $approvedByAdminUserAccountId,
                    $approvedByAdminUserSubAccountType);

                $clubMemberUserName = $user->getOfficialUserName($clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                $clubMemberUserHasImage = $user->getOfficialUserHasPic($clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                $clubMemberUserImageLink = $user->getOfficialUserPic($clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                $clubMemberUserAbb = $user->getOfficialUserAbb($clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);

                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                $clubMemberUserIsOnline = $user->getUserOnlineFromUserId($clubMemberUserId);

                $memberSince = getTimeAgo($dateCreated);

                array_push($responseListOfMembersClub, array(
                    '1' => $clubMemberId,
                    '2' => $isAdmin,
                    '3' => $approvedByAdminUserName,
                    '4' => $clubMemberUserPrimeId,
                    '5' => $clubMemberUserAccountId,
                    '6' => $clubMemberUserSubAccountType,
                    '7' => $clubMemberUserName,
                    '8' => $clubMemberUserHasImage,
                    '9' => $clubMemberUserImageLink,
                    'a' => $clubMemberUserAbb,
                    'b' => $memberSince,
                    'c' => $clubMemberUserIsOnline,
                    'd' => $userIsAClubMember,
                    'e' => $userIsAClubAdmin,
                    'f' => $isPending
                ));
            }

            $isApproved = 0;
            $queryListOfPendingClub = "select club_pending_member_id, user_prime_id, user_account_id, user_sub_account_type,
            date_modified from club_pending_members where club_id = $clubId and is_approved = $isApproved
            and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfPendingMembersClub = mysqli_query($this->con, $queryListOfPendingClub);
            while ($row = mysqli_fetch_array($resultListOfPendingMembersClub)) {
                $clubPendingMemberId = $row['club_pending_member_id'];
                $clubPendingMemberUserPrimeId = $row['user_prime_id'];
                $clubPendingMemberUserAccountId = $row['user_account_id'];
                $clubPendingMemberUserSubAccountType = $row['user_sub_account_type'];
                $dateModified = $row['date_modified'];

                $isPending = 1;

                $clubPendingMemberUserName = $user->getOfficialUserName($clubPendingMemberUserPrimeId,
                    $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType);
                $clubPendingMemberUserHasImage = $user->getOfficialUserHasPic($clubPendingMemberUserPrimeId,
                    $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType);
                $clubPendingMemberUserImageLink = $user->getOfficialUserPic($clubPendingMemberUserPrimeId,
                    $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType);
                $clubPendingMemberUserAbb = $user->getOfficialUserAbb($clubPendingMemberUserPrimeId,
                    $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType);

                $clubMemberUserId = $user->getUserIdFromPrimeId($clubPendingMemberUserPrimeId);
                $clubMemberUserIsOnline = $user->getUserOnlineFromUserId($clubMemberUserId);

                $memberAppliedSince = getTimeAgo($dateModified);

                array_push($responseListOfMembersClub, array(
                    '1' => $clubPendingMemberId,
                    '2' => 0,
                    '3' => "",
                    '4' => $clubPendingMemberUserPrimeId,
                    '5' => $clubPendingMemberUserAccountId,
                    '6' => $clubPendingMemberUserSubAccountType,
                    '7' => $clubPendingMemberUserName,
                    '8' => $clubPendingMemberUserHasImage,
                    '9' => $clubPendingMemberUserImageLink,
                    'a' => $clubPendingMemberUserAbb,
                    'b' => $memberAppliedSince,
                    'c' => $clubMemberUserIsOnline,
                    'd' => $userIsAClubMember,
                    'e' => $userIsAClubAdmin,
                    'f' => $isPending
                ));
            }

            if (isset($responseListOfMembersClub)) {
                return $responseListOfMembersClub;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addMemberClub($clubPendingMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $club = new club();
            $clubId = $club->getClubIdFromClubPendingMemberId($clubPendingMemberId);
            if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $club->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $userIsAClubAdmin = $club->getIsAdminFromClubMemberId($clubMemberId);
                if ($userIsAClubAdmin > 0) {
                    $clubAdminMemberId = $club->getClubAdminMemberIdFromClubMemberId($clubMemberId);
                    $isAdmin = 0;
                    $isMute = 0;
                    $isDeleted = 0;
                    $lastReadMessagesCount = 0;
                    $clubPendingMemberUserPrimeId = $club->getUserPrimeIdFromClubPendingMemberId($clubPendingMemberId);
                    $clubPendingMemberUserAccountId = $club->getUserAccountIdFromClubPendingMemberId($clubPendingMemberId);
                    $clubPendingMemberUserSubAccountType = $club->getUserSubAccountTypeFromClubPendingMemberId($clubPendingMemberId);
                    if ($club->createClubMemberFromUserDetails($clubPendingMemberId, $clubId, $clubAdminMemberId, $isAdmin, $isMute, $lastReadMessagesCount,
                        $isDeleted, $clubPendingMemberUserPrimeId, $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType)
                    ) {
                        $isDeleted = 1;
                        $isApproved = 1;
                        $requestResult = true;
                        $club->setIsDeletedFromClubPendingMemberId($isDeleted, $clubPendingMemberId);
                        $club->setIsApprovedFromClubPendingMemberId($isApproved, $clubPendingMemberId);
                        $club->notifyClubPendingMemberOfClubJoinRequestResult($requestResult, $clubPendingMemberId, $clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $club->notifyClubMembersOfNewClubMember($clubPendingMemberId, $clubId, $clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function rejectMemberClub($clubPendingMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $clubId = $this->getClubIdFromClubPendingMemberId($clubPendingMemberId);
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                if ($userIsAClubAdmin > 0) {
                    $isDeleted = 1;
                    $isApproved = 0;
                    $requestResult = false;
                    $this->setIsDeletedFromClubPendingMemberId($isDeleted, $clubPendingMemberId);
                    $this->setIsApprovedFromClubPendingMemberId($isApproved, $clubPendingMemberId);
                    $this->notifyClubPendingMemberOfClubJoinRequestResult($requestResult, $clubPendingMemberId, $clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $this->notifyClubMembersOfPendingClubMemberRejected($clubPendingMemberId, $clubId, $clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType);
                    return true;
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

    public function removeMemberClub($clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $clubId = $this->getClubIdFromClubMemberId($clubMemberId);
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $userClubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($userClubMemberId);
                if ($userIsAClubAdmin > 0) {
                    $isDeleted = 1;
                    $this->setIsDeletedFromClubMemberId($isDeleted, $clubMemberId);
                    $this->notifyClubMemberOfRemovalFromClub($clubMemberId, $clubId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                    $this->notifyClubMembersOfClubMemberRemoved($clubMemberId, $clubId, $userClubMemberId, $userPrimeId, $userAccountId, $userSubAccountType);

                    $removedUserIsAClubAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                    if ($removedUserIsAClubAdmin > 0) {
                        $removedUserClubAdminMemberId = $this->getClubAdminMemberIdFromClubMemberId($clubMemberId);
                        $isAdmin = 0;
                        $isDeleted = 1;
                        $this->setIsAdminFromClubMemberId($isAdmin, $clubMemberId);
                        $this->setIsDeletedFromClubAdminId($isDeleted, $removedUserClubAdminMemberId);
                    }
                    return true;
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

    public function addAdminMemberClub($clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $clubId = $this->getClubIdFromClubMemberId($clubMemberId);
            $userClubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
            $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($userClubMemberId);
            if ($userIsAClubAdmin > 0) {
                $isAdmin = 1;
                if ($this->userExistsInClubAdmins($clubId, $clubMemberId)) {
                    $clubAdminId = $this->getClubAdminMemberIdFromClubMemberId($clubMemberId);
                    $isDeleted = 0;
                    $this->setIsDeletedFromClubAdminId($isDeleted, $clubAdminId);
                    $this->setIsAdminFromClubMemberId($isAdmin, $clubMemberId);
                    $this->notifyClubMemberOfNewAdminAddition($clubMemberId, $clubId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $this->notifyAllClubMembersOfNewAdminAddition($clubMemberId, $clubId, $userClubMemberId, 
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    return true;
                } else {
                    $isDeleted = 0;
                    if ($this->createClubAdminFromUserDetails($clubId, $isDeleted, $clubMemberId)) {
                        $this->setIsAdminFromClubMemberId($isAdmin, $clubMemberId);
                        $this->notifyClubMemberOfNewAdminAddition($clubMemberId, $clubId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $this->notifyAllClubMembersOfNewAdminAddition($clubMemberId, $clubId, $userClubMemberId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeAdminMemberClub($clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $clubAdminId = $this->getClubAdminIdFromClubMemberId($clubMemberId);
            $clubId = $this->getClubIdFromClubAdminId($clubAdminId);
            $userClubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
            $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($userClubMemberId);
            if ($userIsAClubAdmin > 0) {
                $isAdmin = 0;
                $isDeleted = 1;
                $clubMemberId = $this->getClubMemberIdFromClubAdminId($clubAdminId);
                $this->setIsAdminFromClubMemberId($isAdmin, $clubMemberId);
                $this->setIsDeletedFromClubAdminId($isDeleted, $clubAdminId);
                $this->notifyClubMemberOfAdminRemoval($clubMemberId, $clubId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $this->notifyAllClubMembersOfAdminRemoval($clubMemberId, $clubId, $userClubMemberId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function applyToJoinMemberClub($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->userExistsInClubPendingMembers($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberPendingId = $this->getClubPendingMemberIdFromUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $isDeleted = 0;
                $isApproved = 0;
                $this->setIsDeletedFromClubPendingMemberId($isDeleted, $clubMemberPendingId);
                $this->setIsApprovedFromClubPendingMemberId($isApproved, $clubMemberPendingId);
                $this->notifyAllClubAdminsNewPendingMemberRequest($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                return true;
            } else {
                $isApproved = 0;
                $isDeleted = 0;
                if ($this->createClubPendingMemberFromDetails($clubId, $isApproved, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $this->notifyAllClubAdminsNewPendingMemberRequest($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function leaveMemberClub($clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 1;
            $isApproved = 0;
            $clubId = $this->getClubIdFromClubMemberId($clubMemberId);
            $clubMemberPendingId = $this->getClubPendingMemberIdFromUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->setIsDeletedFromClubMemberId($isDeleted, $clubMemberId)) {
                $this->setIsDeletedFromClubPendingMemberId($isDeleted, $clubMemberPendingId);
                $this->setIsApprovedFromClubPendingMemberId($isApproved, $clubMemberPendingId);
                $userIsAClubAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                if ($userIsAClubAdmin > 0) {
                    $isAdmin = 0;
                    $clubAdminId = $this->getClubAdminMemberIdFromClubMemberId($clubMemberId);
                    $this->setIsAdminFromClubMemberId($isAdmin, $clubMemberId);
                    $this->setIsDeletedFromClubAdminId($isDeleted, $clubAdminId);
                }
                $this->notifyAllClubMembersOfMemberLeft($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function chatMessageClub($clubId, $message, $messageType, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($this->getIsDeletedFromClubMemberId($clubMemberId) > 0) {
                    return false;
                } else {
                    if ($this->createClubMemberChatMessage($clubId, $clubMemberId, $message, $messageType, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function muteCommentClub($isMute, $clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($this->getIsDeletedFromClubMemberId($clubMemberId) > 0) {
                    return false;
                } else {
                    if ($this->setIsMuteFromClubMemberId($isMute, $clubMemberId)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addImageClub($clubId, $clubAdminId, $clubImageTitle, $clubImageLink,
                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $isAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                if ($isAdmin > 0) {
                    $isDeleted = 0;
                    $stmt = $this->con->prepare("INSERT INTO club_images (club_id, image_title, image_link, is_deleted, created_by_club_admin_id,
                    date_created,date_modified) VALUES (?,?,?,?,?,?,?)");
                    $dateCreated = getServerTimeComplete();
                    $stmt->bind_param("issiiss", $clubId, $clubImageTitle, $clubImageLink, $isDeleted, $clubAdminId, $dateCreated, $dateCreated);
                    // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    if ($stmt->execute()) {
                        $stmt->close();
                        $this->notifyAllClubUsersImageAdded($clubId, $clubImageTitle, $clubImageLink, $clubMemberId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        $stmt->close();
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

    public function removeImageClub($clubImageId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $clubId = $this->getClubIdFromClubImageId($clubImageId);
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $isAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                if ($isAdmin > 0) {
                    $isDeleted = 1;
                    if ($this->setIsDeletedFromClubImageId($isDeleted, $clubImageId)) {
                        $this->notifyAllClubAdminsImageRemoved($clubId,$clubImageId, $clubMemberId,$userPrimeId, $userAccountId, $userSubAccountType);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfImagesClub($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $club = new club();
            
            if ($this->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
                $isAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);
                if ($isAdmin > 0) {
                    $clubImageCanEdit = 1;
                } else {
                    $clubImageCanEdit = 0;
                }
            } else {
                $clubImageCanEdit = 0;
            }
            
            $queryListOfClubImages = "select club_image_id, image_title, image_link,
            created_by_club_admin_id, date_created from club_images where club_id = $clubId 
            and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfClubImages = mysqli_query($this->con, $queryListOfClubImages);
            $responseListOfClubImages = array();
            while ($row = mysqli_fetch_array($resultListOfClubImages)) {
                $clubImageId = $row['club_image_id'];
                $clubImageTitle = $row['image_title'];
                $clubImageLink = $row['image_link'];
                $createdByClubAdminId = $row['created_by_club_admin_id'];
                $dateCreated = $row['date_created'];
                
                $clubMemberId = $club->getClubMemberIdFromClubAdminId($createdByClubAdminId);
                $createdByUserPrimeId = $club->getUserPrimeIdFromClubMemberId($clubMemberId);
                $createdByUserAccountId = $club->getUserAccountIdFromClubMemberId($clubMemberId);
                $createdByUserSubAccountType = $club->getUserSubAccountTypeFromClubMemberId($clubMemberId);
                
                $userName = $users->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $userHasImage = $users->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if($userHasImage > 0){
                    $userImageLink = $users->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $userAbb = "";
                }else{
                    $userImageLink = "";
                    $userAbb = $users->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfClubImages, array(
                    '1' => $clubImageId,
                    '2' => $clubImageTitle,
                    '3' => $clubImageCanEdit,
                    '4' => $clubImageLink,
                    '5' => $dateCreated,
                    '6' => $userName,
                    '7' => $userHasImage,
                    '8' => $userImageLink,
                    '9' => $userAbb,
                    'a' => $createdByUserPrimeId,
                    'b' => $createdByUserAccountId,
                    'c' => $createdByUserSubAccountType
                ));
            }
            if (isset($responseListOfClubImages)) {
                return $responseListOfClubImages;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClubNameFromClubId($clubId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM club WHERE club_id = ?");
            $stmt->bind_param("i", $clubId);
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

    private function getLastReadMessagesCountFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_read_messages_count FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastReadMessagesCount);
                $stmt->fetch();
                $stmt->close();
                return $lastReadMessagesCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasImageFromClubId($clubId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_image FROM club WHERE club_id = ?;");
            $stmt->bind_param("i", $clubId);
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

    public function userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            /*$stmt = $this->con->prepare("SELECT club_member_id FROM club_members WHERE club_id = ?
            AND user_prime_id = ? AND user_account_id = ? AND user_sub_account_type = ? AND is_deleted = ?;");
            $stmt->bind_param("iiisi", $clubId, $userPrimeId, $userAccountId, $userSubAccountType, $isDeleted);
            if ($stmt->execute()) {
                $stmt->close();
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
            }*/

            $iterator = 0;
            $queryListOfMembersClub = "SELECT club_member_id
            FROM club_members WHERE club_id = $clubId AND is_deleted = $isDeleted
            AND user_prime_id = $userPrimeId AND user_account_id = $userAccountId 
            AND user_sub_account_type = '$userSubAccountType' 
            order by date_created desc;";
            $resultListOfMembersClub = mysqli_query($this->con, $queryListOfMembersClub);
            while ($row = mysqli_fetch_array($resultListOfMembersClub)) {
                $clubMemberId = $row['club_member_id'];
                $iterator++;
            }

            if($iterator > 0){
                return true;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteClub($clubId, $userPrimeId)
    {
        try {
            $isDeleted = 1;
            if ($this->setIsDeletedFromClubId($isDeleted, $clubId)) {
                $this->notifyClubMembersOfClubDeleted($clubId, $userPrimeId);
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromClubId($isDeleted, $clubId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club SET is_deleted = ?,date_modified = ? WHERE club.club_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $clubId);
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

    public function getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_member_id FROM club_members WHERE club_id = ? AND user_prime_id = ?
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $clubId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($clubMemberId);
                $stmt->fetch();
                $stmt->close();
                return $clubMemberId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsAdminFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_admin FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($isAdmin);
                $stmt->fetch();
                $stmt->close();
                return $isAdmin;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getImageLinkFromClubImageId($clubImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM club_images WHERE club_image_id = ?;");
            $stmt->bind_param("i", $clubImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($imageLink);
                $stmt->fetch();
                $stmt->close();
                return $imageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getImageTitleFromClubImageId($clubImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_title FROM club_images WHERE club_image_id = ?;");
            $stmt->bind_param("i", $clubImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($imageTitle);
                $stmt->fetch();
                $stmt->close();
                return $imageTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getClubMemberIdFromClubAdminId($clubAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_member_id FROM club_admins WHERE club_admin_id = ?;");
            $stmt->bind_param("i", $clubAdminId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubMemberId);
                $stmt->fetch();
                $stmt->close();
                return $clubMemberId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClubAdminIdFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_admin_id FROM club_admins WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubAdminId);
                $stmt->fetch();
                $stmt->close();
                return $clubAdminId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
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

    private function getUserAccountIdFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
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

    private function getUserSubAccountTypeFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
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

    private function getClubIdFromClubPendingMemberId($clubPendingMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_id FROM club_pending_members WHERE club_pending_member_id = ?;");
            $stmt->bind_param("i", $clubPendingMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubId);
                $stmt->fetch();
                $stmt->close();
                return $clubId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getClubAdminMemberIdFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_admin_id FROM club_admins WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubAdminId);
                $stmt->fetch();
                $stmt->close();
                return $clubAdminId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromClubPendingMemberId($clubPendingMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM club_pending_members WHERE club_pending_member_id = ?;");
            $stmt->bind_param("i", $clubPendingMemberId);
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

    private function getUserAccountIdFromClubPendingMemberId($clubPendingMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM club_pending_members WHERE club_pending_member_id = ?;");
            $stmt->bind_param("i", $clubPendingMemberId);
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

    private function getUserSubAccountTypeFromClubPendingMemberId($clubPendingMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM club_pending_members WHERE club_pending_member_id = ?;");
            $stmt->bind_param("i", $clubPendingMemberId);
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

    private function createClubMemberFromUserDetails($clubPendingMemberId, $clubId, $clubAdminMemberId, $isAdmin,
                                                     $isMute, $lastReadMessagesCount, $isDeleted, $clubPendingMemberUserPrimeId,
                                                     $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO club_members (club_id, club_pending_member_id,approved_by_admin_id,is_admin,is_mute,
            last_read_messages_count,is_deleted,user_prime_id,user_account_id,
            user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiiisss", $clubId, $clubPendingMemberId, $clubAdminMemberId, $isAdmin,
                $isMute, $lastReadMessagesCount, $isDeleted, $clubPendingMemberUserPrimeId,
                $clubPendingMemberUserAccountId, $clubPendingMemberUserSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromClubPendingMemberId($isDeleted, $clubPendingMemberId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_pending_members SET is_deleted = ?,date_modified = ? WHERE club_pending_members.club_pending_member_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $clubPendingMemberId);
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

    private function setIsApprovedFromClubPendingMemberId($isApproved, $clubPendingMemberId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_pending_members SET is_approved = ?,date_modified = ? WHERE club_pending_members.club_pending_member_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isApproved, $dateModified, $clubPendingMemberId);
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


    private function getClubIdFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_id FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubId);
                $stmt->fetch();
                $stmt->close();
                return $clubId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromClubMemberId($isDeleted, $clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_members SET is_deleted = ?,date_modified = ? WHERE club_members.club_member_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $clubMemberId);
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

    private function setIsAdminFromClubMemberId($isAdmin, $clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_members SET is_admin = ?,date_modified = ? WHERE club_members.club_member_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isAdmin, $dateModified, $clubMemberId);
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

    private function setIsDeletedFromClubAdminId($isDeleted, $removedUserClubAdminMemberId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_admins SET is_deleted = ?,date_modified = ? WHERE club_admins.club_admin_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $removedUserClubAdminMemberId);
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

    private function userExistsInClubAdmins($clubId, $clubMemberId)
    {
        $stmt = $this->con->prepare("SELECT club_admin_id FROM club_admins WHERE club_member_id = ? AND club_id = ?;");
        $stmt->bind_param("ii", $clubMemberId, $clubId);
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


    private function createClubAdminFromUserDetails($clubId, $isDeleted, $clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO club_admins (club_id, is_deleted, club_member_id
            ,date_created,date_modified) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiss", $clubId, $isDeleted, $clubMemberId, $dateCreated, $dateCreated);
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

    private function getClubIdFromClubAdminId($clubAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_id FROM club_admins WHERE club_admin_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubAdminId);
                $stmt->fetch();
                $stmt->close();
                return $clubAdminId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userExistsInClubPendingMembers($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT club_pending_member_id FROM club_pending_members WHERE club_id = ? AND user_prime_id = ?
            AND user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $clubId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    private function userExistsUnDeletedInClubPendingMembers($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT club_pending_member_id FROM club_pending_members WHERE club_id = ? AND user_prime_id = ?
            AND user_account_id = ? AND user_sub_account_type = ? AND is_deleted = ?;");
        $stmt->bind_param("iiisi", $clubId, $userPrimeId, $userAccountId, $userSubAccountType, $isDeleted);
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

    private function getClubPendingMemberIdFromUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_pending_member_id FROM club_pending_members WHERE club_id = ? AND user_prime_id = ?
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $clubId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($clubMemberId);
                $stmt->fetch();
                $stmt->close();
                return $clubMemberId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createClubPendingMemberFromDetails($clubId, $isApproved, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO club_pending_members (club_id, is_approved, is_deleted, user_prime_id,user_account_id,
            user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiisss", $clubId, $isApproved, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    private function createClubMemberChatMessage($clubId, $clubMemberId, $message, $messageType, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO club_chat_messages (club_id, chat_club_member_id, message, message_type,
            date_created,date_modified) VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iissss", $clubId, $clubMemberId, $message, $messageType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $stmt->close();

                $user = new user();
                $lastMessage = $user->getLastMessage($message, $messageType);
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $lastMessage = $userName . " - " . $lastMessage;
                $this->addTotalMessageCountFromClubId($clubId, $lastMessage);
                $this->setMessageReadCountFromClubMemberId($clubMemberId);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $this->iAmInThisClub($clubId, $userId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $this->notifyClubMembersOfNewChatMessage($lastMessage, $messageType, $message,
                    $clubId, $clubMemberId, $userName,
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

    private function addTotalMessageCountFromClubId($clubId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club SET total_messages_count = (total_messages_count + 1),last_message = ?,date_modified = ? 
            WHERE club.club_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $clubId);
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

    private function setMessageReadCountFromClubMemberId($clubMemberId)
    {
        try {
            $clubMemberId = $this->getClubIdFromClubMemberId($clubMemberId);
            $totalMessageCount = $this->getTotalMessageCountFromClubId($clubMemberId);

            $stmt = $this->con->prepare("UPDATE club_members SET last_read_messages_count = ?,date_modified = ? 
            WHERE club_members.club_member_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $clubMemberId);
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

    private function getTotalMessageCountFromClubId($clubId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_messages_count FROM club WHERE club_id = ?;");
            $stmt->bind_param("i", $clubId);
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

    private function getIsDeletedFromClubMemberId($clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM club_members WHERE club_member_id = ?;");
            $stmt->bind_param("i", $clubMemberId);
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

    private function setIsMuteFromClubMemberId($isMute, $clubMemberId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_members SET is_mute = ?,date_modified = ? WHERE club_members.club_member_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isMute, $dateModified, $clubMemberId);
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

    public function getImageLinkFromClubId($clubId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM club WHERE club_id = ?;");
            $stmt->bind_param("i", $clubId);
            if ($stmt->execute()) {
                $stmt->bind_result($imageLink);
                $stmt->fetch();
                $stmt->close();
                return $imageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClubAbbFromClubId($clubId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_abb FROM club WHERE club_id = ?;");
            $stmt->bind_param("i", $clubId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubAbb);
                $stmt->fetch();
                $stmt->close();
                return $clubAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromClubImageId($isDeleted, $clubImageId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE club_images SET is_deleted = ?,date_modified = ? WHERE club_images.club_image_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $clubImageId);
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

    private function getClubIdFromClubImageId($clubImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_id FROM club_images WHERE club_image_id = ?;");
            $stmt->bind_param("i", $clubImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubId);
                $stmt->fetch();
                $stmt->close();
                return $clubId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubPendingMemberOfClubJoinRequestResult($requestResult, $clubPendingMemberId, $clubId,
                                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $currentUserIsPrime = 1;

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $newMemberUserPrimeId = $this->getUserPrimeIdFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserId = $user->getUserIdFromPrimeId($userPrimeId);
            $newMemberUserAccountId = $this->getUserAccountIdFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubPendingMemberId($clubPendingMemberId);

            $clubTitle = $this->getClubNameFromClubId($clubId);
            $clubImageLink = $this->getImageLinkFromClubId($clubId);
            $clubHasImage = $this->getHasImageFromClubId($clubId);

            if ($requestResult) {
                $contentTitle = $clubTitle . " - Club request accepted";
                $contentText = "Admin " . $adminUserName . " has approved your request and has added you to the club ' " . $clubTitle . " '. \n
                You can now view the details of the club and take part in its activities and events";
            } else {
                $contentTitle = $clubTitle . " - Club request rejected";
                $contentText = "Admin " . $adminUserName . " has rejected your request to join the club ' " . $clubTitle . " '";
            }

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($clubHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $clubImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendNotificationClubJoinRequestResult($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $notificationHasImage, $notificationImageLink, $newMemberUserId, $currentUserIsPrime,
                $newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMembersOfNewClubMember($clubPendingMemberId, $clubId, $clubMemberId,
                                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $newMemberUserPrimeId = $this->getUserPrimeIdFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserAccountId = $this->getUserAccountIdFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserHasImage = $user->getOfficialUserHasPic($newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);
            $newMemberUserImageLink = $user->getOfficialUserPic($newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);

            $newMemberClubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);

            $newMemberUserName = $user->getOfficialUserName($newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - New member added to club";
            $contentText = "Admin " . $adminUserName . " has added " . $newMemberUserName . " to the club ' " . $clubTitle . " '";

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($newMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $newMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type  
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                $clubMemberPrimeId = $row['user_prime_id'];
                $clubMemberAccountId = $row['user_account_id'];
                $clubMemberSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberPrimeId);
                $currentUserIsPrime = 1;

                if ($clubMemberId == $currentClubMemberId || $newMemberClubMemberId == $currentClubMemberId) {
                    /*Do nothing */
                } else {
                    $this->sendNotificationClubNewMember($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType);
                }

            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function notifyClubMembersOfPendingClubMemberRejected($clubPendingMemberId, $clubId, $clubMemberId,
                                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $newMemberUserPrimeId = $this->getUserPrimeIdFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserAccountId = $this->getUserAccountIdFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubPendingMemberId($clubPendingMemberId);
            $newMemberUserHasImage = $user->getOfficialUserHasPic($newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);
            $newMemberUserImageLink = $user->getOfficialUserPic($newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);

            $newMemberUserName = $user->getOfficialUserName($newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Member application denied";
            $contentText = "Admin " . $adminUserName . " has denied " . $newMemberUserName . "'s club membership application to the club ' " . $clubTitle . " '";

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($newMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $newMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                $clubMemberPrimeId = $row['user_prime_id'];
                $clubMemberAccountId = $row['user_account_id'];
                $clubMemberSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberPrimeId);
                $currentUserIsPrime = 1;

                if ($clubMemberId == $currentClubMemberId) {
                    /*Do nothing */
                } else {
                    $this->sendNotificationClubNewMemberApplicationDenied($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType);
                }

            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMemberOfRemovalFromClub($clubMemberId, $clubId, $userPrimeId,
                                                       $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $currentUserIsPrime = 1;

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $adminUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $adminUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $removedMemberUserPrimeId = $this->getUserPrimeIdFromClubMemberId($clubMemberId);
            $removedMemberUserId = $user->getUserIdFromPrimeId($userPrimeId);
            $removedMemberUserAccountId = $this->getUserAccountIdFromClubMemberId($clubMemberId);
            $removedMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($clubMemberId);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club member removed";
            $contentText = "Admin " . $adminUserName . " has removed you from the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($adminUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $adminUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendNotificationClubMemberRemovalFromClub($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $notificationHasImage, $notificationImageLink, $removedMemberUserId, $currentUserIsPrime,
                $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMembersOfClubMemberRemoved($clubMemberId, $clubId, $userClubMemberId,
                                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $removedMemberUserPrimeId = $this->getUserPrimeIdFromClubMemberId($clubMemberId);
            $removedMemberUserAccountId = $this->getUserAccountIdFromClubMemberId($clubMemberId);
            $removedMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($clubMemberId);
            $removedMemberUserHasImage = $user->getOfficialUserHasPic($removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType);
            $removedMemberUserImageLink = $user->getOfficialUserPic($removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType);

            $newMemberUserName = $user->getOfficialUserName($removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club member removed";
            $contentText = "Admin " . $adminUserName . " has removed " . $newMemberUserName . " from the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($removedMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $removedMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                $clubMemberPrimeId = $row['user_prime_id'];
                $clubMemberAccountId = $row['user_account_id'];
                $clubMemberSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberPrimeId);
                $currentUserIsPrime = 1;

                if ($clubMemberId == $currentClubMemberId || $userClubMemberId == $currentClubMemberId) {
                    /*Do nothing */
                } else {
                    $this->sendNotificationClubMemberRemovalFromClub($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMemberOfNewAdminAddition($clubMemberId, $clubId, 
                                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $currentUserIsPrime = 1;

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $adminUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $adminUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $removedMemberUserPrimeId = $this->getUserPrimeIdFromClubMemberId($clubMemberId);
            $removedMemberUserId = $user->getUserIdFromPrimeId($userPrimeId);
            $removedMemberUserAccountId = $this->getUserAccountIdFromClubMemberId($clubMemberId);
            $removedMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($clubMemberId);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club new admin assigned";
            $contentText = "Admin " . $adminUserName . " has made you an admin for the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($adminUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $adminUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendNotificationClubMemberOfNewAdminAddition($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $notificationHasImage, $notificationImageLink, $removedMemberUserId, $currentUserIsPrime,
                $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllClubMembersOfNewAdminAddition($clubMemberId, $clubId, $userClubMemberId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $newAdminClubMemberUserPrimeId = $this->getUserPrimeIdFromClubMemberId($clubMemberId);
            $newAdminClubMemberUserAccountId = $this->getUserAccountIdFromClubMemberId($clubMemberId);
            $newAdminClubMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($clubMemberId);
            $newAdminClubMemberUserHasImage = $user->getOfficialUserHasPic($newAdminClubMemberUserPrimeId, $newAdminClubMemberUserAccountId, $newAdminClubMemberUserSubAccountType);
            $newAdminClubMemberUserImageLink = $user->getOfficialUserPic($newAdminClubMemberUserPrimeId, $newAdminClubMemberUserAccountId, $newAdminClubMemberUserSubAccountType);

            $newMemberUserName = $user->getOfficialUserName($newAdminClubMemberUserPrimeId, $newAdminClubMemberUserAccountId, $newAdminClubMemberUserSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club new admin assigned";
            $contentText = "Admin " . $adminUserName . " has made " . $newMemberUserName . " an admin in the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($newAdminClubMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $newAdminClubMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                $clubMemberPrimeId = $row['user_prime_id'];
                $clubMemberAccountId = $row['user_account_id'];
                $clubMemberSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberPrimeId);
                $currentUserIsPrime = 1;

                if ($clubMemberId == $currentClubMemberId || $userClubMemberId == $currentClubMemberId) {
                    /*Do nothing */
                } else {
                    $this->sendNotificationClubMemberOfNewAdminAddition($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMemberOfAdminRemoval($clubMemberId, $clubId,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $currentUserIsPrime = 1;

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $adminUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $adminUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $removedMemberUserPrimeId = $this->getUserPrimeIdFromClubMemberId($clubMemberId);
            $removedMemberUserId = $user->getUserIdFromPrimeId($userPrimeId);
            $removedMemberUserAccountId = $this->getUserAccountIdFromClubMemberId($clubMemberId);
            $removedMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($clubMemberId);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club admin removed";
            $contentText = "Admin " . $adminUserName . " has removed you from being an admin for the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($adminUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $adminUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendNotificationClubMemberOfAdminRemoved($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $notificationHasImage, $notificationImageLink, $removedMemberUserId, $currentUserIsPrime,
                $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllClubMembersOfAdminRemoval($clubMemberId, $clubId, $userClubMemberId,
                                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $adminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $newAdminClubMemberUserPrimeId = $this->getUserPrimeIdFromClubMemberId($clubMemberId);
            $newAdminClubMemberUserAccountId = $this->getUserAccountIdFromClubMemberId($clubMemberId);
            $newAdminClubMemberUserSubAccountType = $this->getUserSubAccountTypeFromClubMemberId($clubMemberId);
            $newAdminClubMemberUserHasImage = $user->getOfficialUserHasPic($newAdminClubMemberUserPrimeId, $newAdminClubMemberUserAccountId, $newAdminClubMemberUserSubAccountType);
            $newAdminClubMemberUserImageLink = $user->getOfficialUserPic($newAdminClubMemberUserPrimeId, $newAdminClubMemberUserAccountId, $newAdminClubMemberUserSubAccountType);

            $newMemberUserName = $user->getOfficialUserName($newAdminClubMemberUserPrimeId, $newAdminClubMemberUserAccountId, $newAdminClubMemberUserSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

           $contentTitle = $clubTitle . " - Club admin removed";
           $contentText = "Admin " . $adminUserName . " has removed " . $newMemberUserName . " from being an admin in the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($newAdminClubMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $newAdminClubMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                $clubMemberPrimeId = $row['user_prime_id'];
                $clubMemberAccountId = $row['user_account_id'];
                $clubMemberSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberPrimeId);
                $currentUserIsPrime = 1;

                if ($clubMemberId == $currentClubMemberId || $userClubMemberId == $currentClubMemberId) {
                    /*Do nothing */
                } else {
                    $this->sendNotificationClubMemberOfAdminRemoved($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllClubAdminsNewPendingMemberRequest($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $newClubJoinRequestUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $newClubJoinRequestUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $newClubJoinRequestUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club new membership request";
            $contentText = $newClubJoinRequestUserName . " has requested to join the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($newClubJoinRequestUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $newClubJoinRequestUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $isAdmin = 1;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and is_admin = $isAdmin and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $clubMemberUserPrimeId = $row['user_prime_id'];
                $clubMemberUserAccountId = $row['user_account_id'];
                $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                $currentUserIsPrime = 1;

                $this->sendNotificationClubMemberOfNewClubMembershipRequest($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                    $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                    $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllClubMembersOfMemberLeft($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $leftClubMemberUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $leftClubMemberUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $leftClubMemberUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - A member has left the club";
            $contentText = $leftClubMemberUserName . " has left the club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($leftClubMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $leftClubMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $clubMemberUserPrimeId = $row['user_prime_id'];
                $clubMemberUserAccountId = $row['user_account_id'];
                $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                $currentUserIsPrime = 1;

                $this->sendNotificationClubMembersOfMemberLeavingClub($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                    $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                    $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMembersOfChangesToClub($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $changesClubMemberUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $changesClubMemberUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $changesClubMemberUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Changes made to the club";
            $contentText = $changesClubMemberUserName . " has has made some changes to club ' " . $clubTitle . " '";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($changesClubMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $changesClubMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $clubMemberUserPrimeId = $row['user_prime_id'];
                $clubMemberUserAccountId = $row['user_account_id'];
                $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                $currentUserIsPrime = 1;

                $this->sendNotificationClubMembersOfChangesMadeToTheClub($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                    $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                    $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMembersOfClubDeleted($clubId, $userPrimeId)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $clubHasImage = $this->getHasImageFromClubId($clubId);
            if($clubHasImage > 0){
                $clubImageLink = $this->getImageLinkFromClubId($clubId);
            }else{
                $clubImageLink = "";
            }

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club has been deleted by the school";
            $contentText = "School has deleted the club ' " . $clubTitle . " '. Contact school for more information.";

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($clubHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $clubImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $clubMemberUserPrimeId = $row['user_prime_id'];
                $clubMemberUserAccountId = $row['user_account_id'];
                $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                $currentUserIsPrime = 1;

                $this->sendNotificationClubMembersOfClubDeleted($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                    $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                    $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllClubAdminsImageRemoved($clubId,$clubImageId, $clubMemberId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $clubImageLink = $this->getImageLinkFromClubImageId($clubImageId);
            $clubImageTitle = $this->getImageTitleFromClubImageId($clubImageId);

            $changesClubMemberUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $changesClubMemberUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $changesClubMemberUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club image removed";
            $contentText = $changesClubMemberUserName . " has removed an image titled ".$clubImageTitle." from the club ' " . $clubTitle . " '";

            $notificationHasImage = 1;
            $notificationImageLink = $clubImageLink;

            if ($changesClubMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $changesClubMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $isAdmin = 1;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId  
            and is_admin = $isAdmin order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                if($currentClubMemberId == $clubMemberId){
                    /*Do nothing*/
                }else{
                    $clubMemberUserPrimeId = $row['user_prime_id'];
                    $clubMemberUserAccountId = $row['user_account_id'];
                    $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                    $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                    $currentUserIsPrime = 1;

                    $this->sendNotificationClubMembersOfImageRemoved($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllClubUsersImageAdded($clubId, $clubImageTitle, $clubImageLink, $clubMemberId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $changesClubMemberUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $changesClubMemberUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);

            $changesClubMemberUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $clubTitle = $this->getClubNameFromClubId($clubId);

            $contentTitle = $clubTitle . " - Club new image added";
            $contentText = $changesClubMemberUserName . " has added an image titled ".$clubImageTitle." in the club ' " . $clubTitle . " '";

            $notificationHasImage = 1;
            $notificationImageLink = $clubImageLink;

            if ($changesClubMemberUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $changesClubMemberUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                if($currentClubMemberId == $clubMemberId){
                    /*Do nothing*/
                }else{
                    $clubMemberUserPrimeId = $row['user_prime_id'];
                    $clubMemberUserAccountId = $row['user_account_id'];
                    $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                    $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                    $currentUserIsPrime = 1;

                    $this->sendNotificationClubMembersOfNewImageAdded($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                        $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                        $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMembersOfNewChatMessage($lastMessage, $messageType,$message,$clubId, $clubMemberId, $userName,
                                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $activitySubTag = "club_id_" . $clubId;
            $clubTitle = $this->getClubNameFromClubId($clubId);
            $contentTitle = $clubTitle . " - New club message by ".$userName;
            $contentText = $lastMessage;
            if (strcasecmp($messageType, 'image') == 0) {
                $notificationHasImage = 1;
                $notificationImageLink = $message;
            } else {
                $notificationHasImage = 0;
                $notificationImageLink = "";
            }

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $isMute = 0;
            $queryListOfClubUsers = "select club_member_id, user_prime_id, user_account_id, user_sub_account_type 
            from club_members where is_deleted = $isDeleted and club_id = $clubId and is_mute = $isMute 
            order by date_created;";
            $resultListOfClubUsers = mysqli_query($this->con, $queryListOfClubUsers);
            while ($row = mysqli_fetch_array($resultListOfClubUsers)) {
                $currentClubMemberId = $row['club_member_id'];
                if($currentClubMemberId == $clubMemberId){
                    /*Do nothing*/
                }else{
                    $clubMemberUserPrimeId = $row['user_prime_id'];
                    $clubMemberUserAccountId = $row['user_account_id'];
                    $clubMemberUserSubAccountType = $row['user_sub_account_type'];
                    $clubMemberUserId = $user->getUserIdFromPrimeId($clubMemberUserPrimeId);
                    $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($clubMemberUserId);
                    $currentUserIsPrime = 1;

                    if ($user->isUserOnline($clubMemberUserId)) {
                        if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                            /*Do nothing*/
                        } else {
                            $this->sendNotificationClubMembersOfNewClubMessage($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                        }
                    } else {
                        $this->sendNotificationClubMembersOfNewClubMessage($schoolId, $schoolTitle, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $notificationHasImage, $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                            $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType);
                    }
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationClubJoinRequestResult($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                           $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                           $notificationImageLink, $newMemberUserId, $currentUserIsPrime,
                                                           $newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_join_request_result";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $newMemberUserId, $newMemberUserPrimeId, $newMemberUserAccountId, $newMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubNewMember($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                   $hasLargeIcon, $largeIconLink, $notificationHasImage, $notificationImageLink,
                                                   $clubMemberUserId, $currentUserIsPrime, $clubMemberPrimeId,
                                                   $clubMemberAccountId, $clubMemberSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_new_member_joined";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubNewMemberApplicationDenied($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                                    $hasLargeIcon, $largeIconLink, $messageHasImage,
                                                                    $messageImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                                    $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_new_member_application_denied";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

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
            $clubMemberUserId, $clubMemberPrimeId, $clubMemberAccountId, $clubMemberSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMemberRemovalFromClub($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                               $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                               $notificationImageLink, $removedMemberUserId, $currentUserIsPrime,
                                                               $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_member_removal_from_club";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $removedMemberUserId, $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMemberOfNewAdminAddition($schoolId, $schoolTitle, $contentTitle, $contentText, 
                                                                  $hasLargeIcon, $largeIconLink, $notificationHasImage, 
                                                                  $notificationImageLink, $clubMemberUserId, $currentUserIsPrime, 
                                                                  $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_new_admin_creation";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMemberOfAdminRemoved($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                              $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                              $notificationImageLink, $removedMemberUserId, $currentUserIsPrime,
                                                              $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_admin_removal";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $removedMemberUserId, $removedMemberUserPrimeId, $removedMemberUserAccountId, $removedMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMemberOfNewClubMembershipRequest($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                                          $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                                          $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                                          $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_new_membership_request";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMembersOfMemberLeavingClub($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                                    $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                                    $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_member_has_left";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMembersOfChangesMadeToTheClub($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                                       $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                                       $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                                       $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_changes_made";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMembersOfClubDeleted($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                              $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                              $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                              $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_deleted";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMembersOfImageRemoved($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                               $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                               $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                               $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_image_removed";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMembersOfNewImageAdded($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                                $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                                $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_new_image_added";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationClubMembersOfNewClubMessage($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                                 $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                                 $notificationImageLink, $clubMemberUserId, $currentUserIsPrime,
                                                                 $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "club_new_message";

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Cl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "social";
        $lines = array();
        $groupTag = "club";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $clubMemberUserId, $clubMemberUserPrimeId, $clubMemberUserAccountId, $clubMemberUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function iAmInThisClub($clubId, $userId, $userPrimeId,
                                  $userAccountId, $userSubAccountType)
    {
        $user = new user();

        $userOnline = true;
        $activityTag = "club_activity";
        $activitySubTag = "club_id_" . $clubId;

        $clubMemberId = $this->getClubMemberIdFromClubIdAndUserDetails($clubId, $userPrimeId, $userAccountId, $userSubAccountType);
        $this->setMessageReadCountFromClubMemberId($clubMemberId);

        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    public function getIndividualClub($clubId)
    {
        try {
            $queryListOfClubs = "select school_id, title, club_abb, has_image, image_link, description, 
            has_title_image, title_image, number_of_members, is_deleted, created_by_user_account_id, created_by_user_prime_id,
            created_by_user_sub_account_type, date_created, date_modified from club where club_id = $clubId;";
            $responseListOfClubs = array();
            $user = new user();
            $school = new school();

            $resultListOfClubs = mysqli_query($this->con, $queryListOfClubs);
            while ($row = mysqli_fetch_array($resultListOfClubs)) {
                $schoolId = $row['school_id'];

                $clubTitle = $row['title'];
                $clubAbb = $row['club_abb'];
                $clubHasImage = $row['has_image'];
                $clubImageLink = $row['image_link'];
                $description = $row['description'];

                $clubHasTitleImage = $row['has_title_image'];
                $clubTitleImage = $row['title_image'];

                $clubNumberOfMembers = $row['number_of_members'];

                $isDeleted = $row['is_deleted'];

                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $createdByAdminName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);


                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfClubs = array(
                    '1' => $clubTitle,
                    '2' => $clubAbb,
                    '3' => $clubHasImage,
                    '4' => $clubImageLink,
                    '5' => $description,
                    '6' => $clubHasTitleImage,
                    '7' => $clubTitleImage,
                    '8' => $clubNumberOfMembers,

                    '9' => $schoolTitle,
                    'a' => $schoolAbb,
                    'b' => $schoolHasImage,
                    'c' => $schoolImageLink,

                    'd' => $isDeleted,

                    'e' => $createdByAdminName,
                    'f' => $createdByAdminHasImage,
                    'g' => $createdByAdminImageLink,
                    'h' => $createdByAdminAbb,
                    'i' => $createdByUserSubAccountType,

                    'j' => $dateCreated,
                    'k' => $dateModified
                );
            }

            if (isset($responseListOfClubs)) {
                return $responseListOfClubs;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectClub($schoolId)
    {
        try {
            $isDeleted = 0;
            $queryListOfClub = "SELECT club_id, title, has_image,
            image_link, club_abb, description
            FROM club where school_id = $schoolId and
            is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfClub = array();

            $resultListOfClub = mysqli_query($this->con, $queryListOfClub);
            while ($row = mysqli_fetch_array($resultListOfClub)) {
                $clubId = $row['club_id'];
                $clubTitle = $row['title'];
                $description = $row['description'];
                $clubHasImage = $row['has_image'];
                if($clubHasImage > 0){
                    $clubImageLink = $row['image_link'];
                    $clubAbb = "";
                }else{
                    $clubImageLink = "";
                    $clubAbb = $row['club_abb'];
                }

                array_push($responseListOfClub, array(
                    '1' => $clubId,
                    '2' => $clubTitle,
                    '3' => $description,
                    '4' => $clubHasImage,
                    '5' => $clubImageLink,
                    '6' => $clubAbb,
                    '7' => "SchoolAdmin",
                    '8' => 0,
                    '9' => 0
                ));
            }

            if (isset($responseListOfClub)) {
                return $responseListOfClub;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addPendingMemberToClub($clubId,$clubPendingMemberId,
                                           $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $isMute = 0;
            $lastReadMessageCount = 0;
            $isDeleted = 0;
            $dateCreated = getServerTimeComplete();
            $isAdmin = 0;
            $stmt = $this->con->prepare("INSERT INTO club_members (club_pending_member_id,club_id,is_mute,
                last_read_messages_count,is_deleted,user_prime_id,user_account_id,user_sub_account_type,
                date_created,date_modified,is_admin) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $stmt->bind_param("iiiiiiisssi", $clubPendingMemberId, $clubId, $isMute, $lastReadMessageCount,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,$isAdmin);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if($stmt->execute()){
                $clubMemberId = mysqli_insert_id($this->con);
                $stmt->close();
                return $clubMemberId;
            }else{
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addAdminMemberToClub($clubId,$clubMemberId)
    {
        try {
            $isDeleted = 0;
            $dateCreated = getServerTimeComplete();
            $stmt = $this->con->prepare("INSERT INTO club_admins (club_id,is_deleted,club_member_id,
                date_created,date_modified) VALUES (?,?,?,?,?);");
            $stmt->bind_param("iiiss", $clubId, $isDeleted, $clubMemberId, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attack
            if($stmt->execute()){
                $clubAdminId = mysqli_insert_id($this->con);
                $stmt->close();
                return $clubAdminId;
            }else{
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfChatsClub($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $users = new user();
            $club = new club();

            $responseListOfClubChat = array();
            
            $queryListOfClubChat = "select message, message_type, chat_club_member_id,
            date_created from club_chat_messages where club_id = $clubId 
            order by date_created desc;";
            $resultListOfClubChat = mysqli_query($this->con, $queryListOfClubChat);
           
            while ($row = mysqli_fetch_array($resultListOfClubChat)) {
                $message = $row['message'];
                $messageType = $row['message_type'];
                $clubMemberId = $row['chat_club_member_id'];
                $dateCreated = $row['date_created'];

                $createdByUserPrimeId = $club->getUserPrimeIdFromClubMemberId($clubMemberId);
                $createdByUserAccountId = $club->getUserAccountIdFromClubMemberId($clubMemberId);
                $createdByUserSubAccountType = $club->getUserSubAccountTypeFromClubMemberId($clubMemberId);

                $isAdmin = $this->getIsAdminFromClubMemberId($clubMemberId);

                $isCreator = 0;
                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                if($isCreator > 0){
                    $userName = "";
                    $userImageLink = "";
                }else{
                    $userName = $users->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    if($userHasImage > 0){
                        $userImageLink = $users->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                            $createdByUserSubAccountType);
                    }else{
                        $userId = $users->getUserIdFromPrimeId($userPrimeId);
                        $userImageLink = $users->getUserPic($userId);
                    }
                }

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfClubChat, array(
                    '1' => $clubMemberId,
                    '2' => $message,
                    '3' => $messageType,
                    '4' => $isCreator,
                    '5' => $dateCreated,
                    '6' => $userName,
                    '7' => $userImageLink,
                    '8' => $isAdmin,
                    '9' => $createdByUserPrimeId,
                    'a' => $createdByUserAccountId,
                    'b' => $createdByUserSubAccountType
                ));
            }
            
            if (isset($responseListOfClubChat)) {
                return $responseListOfClubChat;
            } else {
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolAdminSchoolClubs($isDeleted, $schoolId, $userPrimeId,
                                                 $userAccountId, $userSubAccountType)
    {
        try {
            $queryListOfClubs = "select club_id, has_image, image_link, title, has_title_image, title_image, 
            description, club_abb, last_message, number_of_members, total_messages_count, date_created 
            from club where school_id = $schoolId and is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfClubs = mysqli_query($this->con, $queryListOfClubs);
            $responseListOfMyClubs = array();
            $responseListOfSchoolClubs = array();
            while ($row = mysqli_fetch_array($resultListOfClubs)) {
                $clubId = $row['club_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $title = $row['title'];
                $hasTitleImage = $row['has_title_image'];
                $titleImage = $row['title_image'];
                $description = $row['description'];
                $clubAbb = $row['club_abb'];
                $lastMessage = $row['last_message'];
                $numberOfMembers = $row['number_of_members'];
                $totalMessagesCount = $row['total_messages_count'];
                $dateCreated = $row['date_created'];
                $clubCreatedSince = getTimeAgo($dateCreated);

                $userHasApplied = 0;
                array_push($responseListOfSchoolClubs, array(
                    '1' => $clubId,
                    '2' => $title,
                    '3' => $hasTitleImage,
                    '4' => $titleImage,
                    '5' => $description,
                    '6' => $numberOfMembers,
                    '7' => $clubAbb,
                    '8' => $hasImage,
                    '9' => $imageLink,
                    'a' => $userHasApplied,
                    'b' => $clubCreatedSince
                ));
            }

            if (isset($responseListOfMyClubs)
                || (isset($responseListOfSchoolClubs))) {
                $json = array('1' => $responseListOfMyClubs,
                    '2' => $responseListOfSchoolClubs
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
}

