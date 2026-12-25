<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class hr
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'staff.php';
        require_once 'school.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createHrRequest($schoolId, $title, $description,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO request_hr (school_id, title, description,is_replied,is_approved,
            reply_title,reply_description,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_replied,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $replyTitle = "";
            $replyDescription = "";
            $isReplied = 0;
            $isApproved = 0;


            $stmt->bind_param("issiissiiissss", $schoolId, $title, $description, $isReplied, $isApproved, $replyTitle, $replyDescription,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyHrsOfRequest($schoolId, $title, $description,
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

    public function cancelHrRequest($schoolId, $hrRequestId, $isDeleted,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromHrRequestId($hrRequestId) > 0) {
                return true;
            } else {
                if ($this->getIsRepliedFromHrRequestId($hrRequestId) > 0) {
                    return false;
                } else {
                    $stmt = $this->con->prepare("UPDATE request_hr SET  is_deleted = ?,
                date_modified = ? WHERE request_hr.hr_request_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isDeleted, $dateModified, $hrRequestId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if ($isDeleted > 0) {
                            $this->notifyHrsOfCanceledRequest($schoolId, $hrRequestId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                        }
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

    public function replyHrRequest($schoolId, $hrRequestId, $replyTitle,
                                   $replyDescription, $isApproved, $userPrimeId,
                                   $userAccountId, $userSubAccountType)
    {
        try {
            $isReplied = $this->getIsRepliedFromHrRequestId($hrRequestId);
            if ($isReplied > 0) {
                return false;
            } else {
                $isDeleted = $this->getIsDeletedFromHrRequestId($hrRequestId);
                if ($isDeleted > 0) {
                    return false;
                } else {
                    $stmt = $this->con->prepare("UPDATE request_hr SET reply_title = ?, reply_description = ?, 
                    is_approved = ?, is_replied = ?, replied_by_hr_id = ?,date_modified = ? 
                    WHERE request_hr.hr_request_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReplied = 1;
                    $stmt->bind_param("ssiiisi", $replyTitle, $replyDescription, $isApproved,
                        $isReplied, $userAccountId, $dateModified, $hrRequestId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if ($isApproved > 0) {
                            $this->notifyUserOfRequestApproved($schoolId, $hrRequestId, $replyTitle,
                                $replyDescription, $userPrimeId,
                                $userAccountId, $userSubAccountType);
                        } else {
                            $this->notifyUserOfRequestDisapproved($schoolId, $hrRequestId, $replyTitle,
                                $replyDescription, $userPrimeId,
                                $userAccountId, $userSubAccountType);
                        }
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

    public function getIndividualHrRequest($hrRequestId, $userPrimeId,
                                           $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();

            $queryHrRequest = "SELECT title, description, is_replied, is_approved,
            replied_by_hr_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created 
            FROM request_hr where hr_request_id = $hrRequestId LIMIT 1;";
            $responseHrRequest = array();

            $resultHrRequest = mysqli_query($this->con, $queryHrRequest);
            while ($row = mysqli_fetch_array($resultHrRequest)) {
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByHrId = $row['replied_by_hr_id'];
                $replyTitle = $row['reply_title'];
                $replyDescription = $row['reply_description'];
                $dateReplied = $row['date_replied'];

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = 0;
                $leaveStartDate = "";
                $leaveEndDate = "";

                if ($isReplied > 0) {
                    $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByHrId);
                    $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByHrId);
                    $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByHrId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    if ($requestReplyUserHasImage > 0) {
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    } else {
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserImageLink = "";
                    }

                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    $repliedByDateTag = getTimeAgo($dateReplied);
                } else {
                    $requestReplyUserSubAccountType = "";
                    $replyTitle = "";
                    $replyDescription = "";
                    $repliedByDate = "";
                    $repliedByDateTag = "";

                    $requestReplyUserName = "";
                    $requestReplyUserHasImage = 0;
                    $requestReplyUserImageLink = "";
                    $requestReplyUserAbb = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $createdByDate = new DateTime($dateCreated);
                $createdByDate = $createdByDate->format('g:i a, jS F l');

                $createdByDateTag = getTimeAgo($dateCreated);

                $requestType = "hr";

                $isCreator = 0;
                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $responseHrRequest = array(
                    '1' => $hrRequestId,
                    '2' => $requestType,

                    '3' => $requestTitle,
                    '4' => $requestDescription,
                    '5' => $isLeaveApplication,
                    '6' => $leaveStartDate,
                    '7' => $leaveEndDate,

                    '8' => $createdByUserName,
                    '9' => $createdByUserHasImage,
                    'a' => $createdByUserImageLink,
                    'b' => $createdByUserAbb,
                    'c' => $createdByUserSubAccountType,
                    'd' => $createdByDate,
                    'e' => $createdByDateTag,

                    'f' => $isReplied,
                    'g' => $isApproved,

                    'h' => $replyTitle,
                    'i' => $replyDescription,

                    'j' => $requestReplyUserName,
                    'k' => $requestReplyUserHasImage,
                    'l' => $requestReplyUserImageLink,
                    'm' => $requestReplyUserAbb,
                    'n' => $requestReplyUserSubAccountType,
                    'o' => $repliedByDate,
                    'p' => $repliedByDateTag,

                    'q' => $isCreator,
                    'r' => $isDeleted
                );
            }

            if (isset($responseHrRequest)) {
                return $responseHrRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllHrRequests($isDeleted,$userPrimeId,$userAccountId,
                                        $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();
            $responseListOfHrRequest = array();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfHrRequest = "SELECT hr_request_id, title, description, 
            is_replied, is_approved, replied_by_hr_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created
            FROM request_hr where is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $resultListOfHrRequest = mysqli_query($this->con, $queryListOfHrRequest);
            while ($row = mysqli_fetch_array($resultListOfHrRequest)) {
                $requestHrId = $row['hr_request_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByHrId = $row['replied_by_hr_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = 0;
                $leaveStartDate = "";
                $leaveEndDate = "";
                $leaveNumberOfDays = "";

                if ($isReplied > 0) {
                    $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByHrId);
                    $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByHrId);
                    $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByHrId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    if ($requestReplyUserHasImage > 0) {
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    } else {
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserImageLink = "";
                    }

                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                } else {
                    $requestReplyUserSubAccountType = "";
                    $replyTitle = "";
                    $repliedByDate = "";

                    $requestReplyUserName = "";
                    $requestReplyUserHasImage = 0;
                    $requestReplyUserImageLink = "";
                    $requestReplyUserAbb = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $createdByDate = $dateCreated->format('g:i a, jS F l');

                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $isOnline = $user->getUserOnlineFromUserId($createdByUserId);

                $isCreator = 0;
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                if($userPrimeId == $createdByUserPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                            $isCreator = 1;
                        }
                    }
                }

                array_push($responseListOfHrRequest, array(
                    '1' => $requestHrId,
                    '2' => $requestTitle,
                    '3' => $requestDescription,
                    '4' => $isApproved,
                    '5' => $isReplied,
                    '6' => $isOnline,
                    '7' => $requestReplyUserName,
                    '8' => $requestReplyUserHasImage,
                    '9' => $requestReplyUserImageLink,
                    'a' => $requestReplyUserAbb,
                    'b' => $requestReplyUserSubAccountType,

                    'c' => $replyTitle,
                    'd' => $repliedByDate,
                    'e' => $createdByUserName,
                    'f' => $createdByUserHasImage,
                    'g' => $createdByUserAbb,
                    'h' => $createdByUserImageLink,
                    'i' => $createdByUserSubAccountType,
                    'j' => $createdByDate,

                    'k' => $isLeaveApplication,
                    'l' => $leaveStartDate,
                    'm' => $leaveEndDate,
                    'n' => $leaveNumberOfDays,
                    'o' => $isCreator
                ));
            }

            if (isset($responseListOfHrRequest)) {
                return $responseListOfHrRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolHrRequests($isDeleted,$schoolId,$userPrimeId,
                                           $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();
            $responseListOfHrRequest = array();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfHrRequest = "SELECT hr_request_id, title, description, 
            is_replied, is_approved, replied_by_hr_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created
            FROM request_hr where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";

            $resultListOfHrRequest = mysqli_query($this->con, $queryListOfHrRequest);
            while ($row = mysqli_fetch_array($resultListOfHrRequest)) {
                $requestHrId = $row['hr_request_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByHrId = $row['replied_by_hr_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = 0;
                $leaveStartDate = "";
                $leaveEndDate = "";
                $leaveNumberOfDays = "";

                if ($isReplied > 0) {
                    $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByHrId);
                    $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByHrId);
                    $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByHrId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    if ($requestReplyUserHasImage > 0) {
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    } else {
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserImageLink = "";
                    }

                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                } else {
                    $requestReplyUserSubAccountType = "";
                    $replyTitle = "";
                    $repliedByDate = "";

                    $requestReplyUserName = "";
                    $requestReplyUserHasImage = 0;
                    $requestReplyUserImageLink = "";
                    $requestReplyUserAbb = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $createdByDate = $dateCreated->format('g:i a, jS F l');

                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $isOnline = $user->getUserOnlineFromUserId($createdByUserId);

                $isCreator = 0;
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                if($userPrimeId == $createdByUserPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                            $isCreator = 1;
                        }
                    }
                }

                array_push($responseListOfHrRequest, array(
                    '1' => $requestHrId,
                    '2' => $requestTitle,
                    '3' => $requestDescription,
                    '4' => $isApproved,
                    '5' => $isReplied,
                    '6' => $isOnline,
                    '7' => $requestReplyUserName,
                    '8' => $requestReplyUserHasImage,
                    '9' => $requestReplyUserImageLink,
                    'a' => $requestReplyUserAbb,
                    'b' => $requestReplyUserSubAccountType,

                    'c' => $replyTitle,
                    'd' => $repliedByDate,
                    'e' => $createdByUserName,
                    'f' => $createdByUserHasImage,
                    'g' => $createdByUserAbb,
                    'h' => $createdByUserImageLink,
                    'i' => $createdByUserSubAccountType,
                    'j' => $createdByDate,

                    'k' => $isLeaveApplication,
                    'l' => $leaveStartDate,
                    'm' => $leaveEndDate,
                    'n' => $leaveNumberOfDays,
                    'o' => $isCreator
                ));
            }

            if (isset($responseListOfHrRequest)) {
                return $responseListOfHrRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfHrRequests($isDeleted, $schoolId, $staffId,
                                     $userPrimeId,$userAccountId,
                                     $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();

            if ($hr->checkIfStaffIdExistsNonDeletedInHr($staffId)) {
                $hrId = $hr->getNonDeletedHrIdFromStaffId($staffId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

                $responseListOfHrRequest = array();

                $queryListOfHrRequest = "SELECT hr_request_id, title, description, 
                is_replied, is_approved, replied_by_hr_id, reply_title, date_replied,
                is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                created_by_user_sub_account_type, date_created
                FROM request_hr where is_deleted = $isDeleted and school_id = $schoolId
                and replied_by_hr_id = $hrId ORDER BY date_created DESC;";

                $resultListOfHrRequest = mysqli_query($this->con, $queryListOfHrRequest);
                while ($row = mysqli_fetch_array($resultListOfHrRequest)) {
                    $requestHrId = $row['hr_request_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];

                    $repliedByHrId = $row['replied_by_hr_id'];
                    $replyTitle = $row['reply_title'];
                    $dateReplied = $row['date_replied'];

                    $createdByUserPrimeId = $row['created_by_user_prime_id'];
                    $createdByUserAccountId = $row['created_by_user_account_id'];
                    $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                    $dateCreated = $row['date_created'];

                    $isLeaveApplication = 0;
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                    $leaveNumberOfDays = "";

                    if ($isReplied > 0) {
                        $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByHrId);
                        $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByHrId);
                        $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByHrId);
                        $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        if ($requestReplyUserHasImage > 0) {
                            $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserAbb = "";
                        } else {
                            $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserImageLink = "";
                        }

                        $dateReplied = new DateTime($dateReplied);
                        $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    } else {
                        $requestReplyUserSubAccountType = "";
                        $replyTitle = "";
                        $repliedByDate = "";

                        $requestReplyUserName = "";
                        $requestReplyUserHasImage = 0;
                        $requestReplyUserImageLink = "";
                        $requestReplyUserAbb = "";
                    }

                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    if ($createdByUserHasImage > 0) {
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                            $createdByUserSubAccountType);
                        $createdByUserAbb = "";
                    } else {
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                            $createdByUserSubAccountType);
                        $createdByUserImageLink = "";
                    }

                    $dateCreated = new DateTime($dateCreated);
                    $createdByDate = $dateCreated->format('g:i a, jS F l');

                    $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                    $isOnline = $user->getUserOnlineFromUserId($createdByUserId);

                    $isCreator = 0;
                    $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                    if($userPrimeId == $createdByUserPrimeId){
                        if($userAccountId == $createdByUserAccountId){
                            if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                                $isCreator = 1;
                            }
                        }
                    }

                    array_push($responseListOfHrRequest, array(
                        '1' => $requestHrId,
                        '2' => $requestTitle,
                        '3' => $requestDescription,
                        '4' => $isApproved,
                        '5' => $isReplied,
                        '6' => $isOnline,
                        '7' => $requestReplyUserName,
                        '8' => $requestReplyUserHasImage,
                        '9' => $requestReplyUserImageLink,
                        'a' => $requestReplyUserAbb,
                        'b' => $requestReplyUserSubAccountType,

                        'c' => $replyTitle,
                        'd' => $repliedByDate,
                        'e' => $createdByUserName,
                        'f' => $createdByUserHasImage,
                        'g' => $createdByUserAbb,
                        'h' => $createdByUserImageLink,
                        'i' => $createdByUserSubAccountType,
                        'j' => $createdByDate,

                        'k' => $isLeaveApplication,
                        'l' => $leaveStartDate,
                        'm' => $leaveEndDate,
                        'n' => $leaveNumberOfDays,
                        'o' => $isCreator
                    ));
                }

                if (isset($responseListOfHrRequest)) {
                    return $responseListOfHrRequest;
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

    public function listOfMyHrRequests($isDeleted, $schoolId, $userPrimeId,
                                       $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();
            $responseListOfHrRequest = array();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfHrRequest = "SELECT hr_request_id, title, description, 
                is_replied, is_approved, replied_by_hr_id, reply_title,date_replied,
                is_deleted, date_created, created_by_user_sub_account_type 
                FROM request_hr where is_deleted = $isDeleted and school_id = $schoolId
                and created_by_user_prime_id = $userPrimeId and created_by_user_account_id = $userAccountId 
                ORDER BY date_created DESC;";

            $resultListOfHrRequest = mysqli_query($this->con, $queryListOfHrRequest);
            while ($row = mysqli_fetch_array($resultListOfHrRequest)) {
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                    $requestHrId = $row['hr_request_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];

                    $repliedByHrId = $row['replied_by_hr_id'];
                    $replyTitle = $row['reply_title'];
                    $dateReplied = $row['date_replied'];

                    $createdByUserSubAccountType = $userSubAccountType;

                    $dateCreated = $row['date_created'];

                    $isLeaveApplication = 0;
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                    $leaveNumberOfDays = "";

                    if ($isReplied > 0) {
                        $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByHrId);
                        $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByHrId);
                        $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByHrId);
                        $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        if ($requestReplyUserHasImage > 0) {
                            $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserAbb = "";
                        } else {
                            $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserImageLink = "";
                        }

                        $dateReplied = new DateTime($dateReplied);
                        $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    } else {
                        $requestReplyUserSubAccountType = "";
                        $replyTitle = "";
                        $repliedByDate = "";

                        $requestReplyUserName = "";
                        $requestReplyUserHasImage = 0;
                        $requestReplyUserImageLink = "";
                        $requestReplyUserAbb = "";
                    }

                    $createdByUserName = "";
                    $createdByUserHasImage = 0;
                    $createdByUserImageLink = "";
                    $createdByUserAbb = "";

                    $dateCreated = new DateTime($dateCreated);
                    $createdByDate = $dateCreated->format('g:i a, jS F l');
                    
                    $isOnline = 0;
                    $isCreator = 1;

                    array_push($responseListOfHrRequest, array(
                        '1' => $requestHrId,
                        '2' => $requestTitle,
                        '3' => $requestDescription,
                        '4' => $isApproved,
                        '5' => $isReplied,
                        '6' => $isOnline,
                        '7' => $requestReplyUserName,
                        '8' => $requestReplyUserHasImage,
                        '9' => $requestReplyUserImageLink,
                        'a' => $requestReplyUserAbb,
                        'b' => $requestReplyUserSubAccountType,

                        'c' => $replyTitle,
                        'd' => $repliedByDate,
                        'e' => $createdByUserName,
                        'f' => $createdByUserHasImage,
                        'g' => $createdByUserAbb,
                        'h' => $createdByUserImageLink,
                        'i' => $createdByUserSubAccountType,
                        'j' => $createdByDate,

                        'k' => $isLeaveApplication,
                        'l' => $leaveStartDate,
                        'm' => $leaveEndDate,
                        'n' => $leaveNumberOfDays,
                        'o' => $isCreator
                    ));
                }
            }

            if (isset($responseListOfHrRequest)) {
                return $responseListOfHrRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserAccountIdByHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM request_hr 
            WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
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

    private function getCreatedByUserPrimeIdByHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM request_hr 
            WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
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

    private function getCreatedByUserSubAccountTypeByHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM request_hr WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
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

    private function getDescriptionFromHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM request_hr WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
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

    private function getTitleFromHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM request_hr WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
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

    private function getIsDeletedFromHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM request_hr WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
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

    private function getIsRepliedFromHrRequestId($hrRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_replied FROM request_hr WHERE hr_request_id = ?;");
            $stmt->bind_param("i", $hrRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($isReplied);
                $stmt->fetch();
                $stmt->close();
                return $isReplied;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserAccountIdFromHrId($hrId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM hr WHERE hr_id = ?;");
            $stmt->bind_param("i", $hrId);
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

    public function getUserPrimeIdFromHrId($hrId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM hr WHERE hr_id = ?;");
            $stmt->bind_param("i", $hrId);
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

    public function getUserSubAccountTypeFromHrId($hrId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM hr WHERE hr_id = ?;");
            $stmt->bind_param("i", $hrId);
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

    private function notifyHrsOfRequest($schoolId, $title, $description,
                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "new_hr_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "New HR request - " . $title;
        $contentText = $userName . " has made a HR request. Description - " . $description;

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfHrs = "SELECT * FROM prime_staff where is_deleted = $isDeleted and school_id = $schoolId
            and (user_sub_account_type = 'StaffTypeA' or user_sub_account_type = 'StaffTypeD') and staff_activate_app = $appActivated 
            ORDER BY date_created DESC;";
        $resultListOfHrs = mysqli_query($this->con, $queryListOfHrs);
        while ($row = mysqli_fetch_array($resultListOfHrs)) {
            $staffId = $row['staff_id'];
            $staffUserPrimeId = $row['prime_id'];
            $staffUserSubAccountType = $row['user_sub_account_type'];
            $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $staffUserId,
                $userIsPrime, $staffUserPrimeId, $staffId,
                $staffUserSubAccountType);
        }
    }

    private function notifyHrsOfCanceledRequest($schoolId, $hrRequestId,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "hr_request_cancelled";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromHrRequestId($hrRequestId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "HR request cancelled - " . $title;
        $contentText = $userName . " has cancelled the HR request.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfHrs = "SELECT * FROM prime_staff where is_deleted = $isDeleted and school_id = $schoolId
            and (user_sub_account_type = 'StaffTypeA' or user_sub_account_type = 'StaffTypeD') and staff_activate_app = $appActivated 
            ORDER BY date_created DESC;";
        $resultListOfHrs = mysqli_query($this->con, $queryListOfHrs);
        while ($row = mysqli_fetch_array($resultListOfHrs)) {
            $staffId = $row['staff_id'];
            $staffUserPrimeId = $row['prime_id'];
            $staffUserSubAccountType = $row['user_sub_account_type'];
            $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $staffUserId,
                $userIsPrime, $staffUserPrimeId, $staffId,
                $staffUserSubAccountType);
        }
    }

    private function notifyUserOfRequestApproved($schoolId, $hrRequestId, $replyTitle,
                                                 $replyDescription, $userPrimeId,
                                                 $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "hr_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromHrRequestId($hrRequestId);
        $requestDescription = $this->getDescriptionFromHrRequestId($hrRequestId);

        $contentTitle = "HR request approved - " . $requestTitle;
        $contentText = $userName . " has approved your HR request.";

        $lines = array();
        $lines[0] = "Reply title - " . $replyTitle;
        $lines[1] = "Reply description - " . $replyDescription;
        $lines[2] = "Request title - " . $requestTitle;
        $lines[3] = "Request description - " . $requestDescription;
        $lines[4] = "Replied by - " . $userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $staffId = $this->getCreatedByUserAccountIdByHrRequestId($hrRequestId);
        $staffUserPrimeId = $this->getCreatedByUserPrimeIdByHrRequestId($hrRequestId);
        $staffUserSubAccountType = $this->getCreatedByUserSubAccountTypeByHrRequestId($hrRequestId);
        $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $staffUserId, $userIsPrime,
            $staffUserPrimeId, $staffId, $staffUserSubAccountType);
    }

    private function notifyUserOfRequestDisapproved($schoolId, $hrRequestId, $replyTitle,
                                                    $replyDescription, $userPrimeId,
                                                    $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "hr_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromHrRequestId($hrRequestId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromHrRequestId($hrRequestId);
        $requestDescription = $this->getDescriptionFromHrRequestId($hrRequestId);

        $contentTitle = "HR request disapproved - " . $title;
        $contentText = $userName . " has disapproved your HR request.";

        $lines = array();
        $lines[0] = "Reply title - " . $replyTitle;
        $lines[1] = "Reply description - " . $replyDescription;
        $lines[2] = "Request title - " . $requestTitle;
        $lines[3] = "Request description - " . $requestDescription;
        $lines[4] = "Replied by - " . $userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $staffId = $this->getCreatedByUserAccountIdByHrRequestId($hrRequestId);
        $staffUserPrimeId = $this->getCreatedByUserPrimeIdByHrRequestId($hrRequestId);
        $staffUserSubAccountType = $this->getCreatedByUserSubAccountTypeByHrRequestId($hrRequestId);
        $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $staffUserId, $userIsPrime,
            $staffUserPrimeId, $staffId, $staffUserSubAccountType);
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
        $largeIconAbb = "HR";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "hr";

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

    public function sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                          $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "HR";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "hr";
            $notificationType = 3; // inbox-style
            $imageLink = "";
            $bigText = "";
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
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

    public function checkIfStaffIdExistsNonDeletedInHr($staffId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT hr_id FROM hr WHERE user_account_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $staffId, $isDeleted);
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

    public function getNonDeletedHrIdFromStaffId($staffId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT hr_id FROM hr WHERE user_account_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $staffId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($hrId);
                $stmt->fetch();
                $stmt->close();
                return $hrId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}

