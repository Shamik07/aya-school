<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class leave
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'holiday.php';
        require_once 'user.php';
        require_once 'staff.php';
        require_once 'school.php';
        require_once 'notifications.php';
        require_once 'hr.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createHrLeaveApplicationRequest($schoolId, $title, $description, $startDate, $endDate,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO request_hr_leave_application (school_id, title, description,is_replied,is_approved,
            reply_title,reply_description,start_date,end_date,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_replied,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $replyTitle = "";
            $replyDescription = "";
            $isReplied = 0;
            $isApproved = 0;

            $stmt->bind_param("issiissssiiissss", $schoolId, $title, $description,$isReplied,$isApproved,$replyTitle,$replyDescription,$startDate,$endDate,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated,$dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyHrsOfLeaveRequest($schoolId, $title, $startDate, $endDate,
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

    public function cancelHrLeaveApplicationRequest($schoolId, $hrLeaveApplicationRequestId, $isDeleted,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if($this->getIsDeletedFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId) > 0){
                return false;
            }else{
                if($this->getIsRepliedFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId) > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_hr_leave_application SET is_deleted = ?,date_modified = ? 
                    WHERE request_hr_leave_application.hr_request_leave_application_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi",
                        $isDeleted, $dateModified, $hrLeaveApplicationRequestId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isDeleted > 0){
                            $this->notifyHrsOfCanceledLeaveApplicationRequest($schoolId,$hrLeaveApplicationRequestId,
                                $userPrimeId,$userAccountId,$userSubAccountType);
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

    public function replyHrLeaveApplicationRequest($schoolId,$hrLeaveApplicationRequestId, $replyTitle,
                                                   $replyDescription, $isApproved, $userPrimeId,
                                                   $userAccountId,$userSubAccountType)
    {
        $holiday = new holiday();
        try {
            $isReplied = $this->getIsRepliedFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
            if($isReplied > 0){
                return false;
            }else{
                $isDeleted = $this->getIsDeletedFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                if($isDeleted > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_hr_leave_application SET reply_title = ?, reply_description = ?, 
                    is_approved = ?, is_replied = ?, replied_by_hr_id = ?,date_modified = ? 
                    WHERE request_hr_leave_application.hr_request_leave_application_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReplied = 1;
                    $stmt->bind_param("ssiiisi", $replyTitle, $replyDescription,$isApproved,
                        $isReplied, $userAccountId, $dateModified, $hrLeaveApplicationRequestId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isApproved > 0){
                            $this->notifyUserOfLeaveApplicationRequestApproved($schoolId,$hrLeaveApplicationRequestId,$replyTitle,
                                $replyDescription, $userPrimeId,$userAccountId,$userSubAccountType);

                            $individualUserPrimeId = $this->getCreatedByUserPrimeIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $individualUserAccountId = $this->getCreatedByUserAccountIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $individualUserSubAccountType = $this->getCreatedByUserSubAccountTypeFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $schoolId = $this->getSchoolIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $holidayTitle = $this->getTitleFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $holidayDescription = $this->getDescriptionFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $holidayFromDate = $this->getStartDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
                            $holidayToDate = $this->getEndDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);

                            /*$holidayHasImage = $user->getOfficialUserHasPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                            $holidayImageLink = $user->getOfficialUserPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);*/

                            $holidayHasImage = 0;
                            $holidayImageLink = "";
                            $isLeaveApplication = 1;

                            $date1 = new DateTime($holidayFromDate);
                            $date2 = new DateTime($holidayToDate);

                            $numberOfDays = $date2->diff($date1)->format("%a");

                            $holidayIndividualId = $holiday->createIndividualHolidayAndReturnHolidayIndividualId($individualUserPrimeId, $individualUserAccountId,
                                $individualUserSubAccountType,
                                $schoolId, $holidayTitle, $holidayDescription,
                                $holidayHasImage, $holidayImageLink, $numberOfDays,
                                $holidayFromDate, $holidayToDate,
                                $userPrimeId, $userAccountId, $userSubAccountType, $isLeaveApplication);

                            $this->insertApprovedLeaveApplicationEntry($hrLeaveApplicationRequestId,$holidayIndividualId);

                            return true;
                        }else{
                            $this->notifyUserOfLeaveApplicationRequestDisapproved($schoolId,$hrLeaveApplicationRequestId,$replyTitle,
                                $replyDescription, $userPrimeId,$userAccountId,$userSubAccountType);
                            return true;
                        }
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

    public function getIndividualHrLeaveApplicationRequest($hrLeaveApplicationRequestId,$userPrimeId,
                                                           $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();

            $queryListOfHrLeaveApplicationRequest = "SELECT title, description, is_replied, is_approved,
            replied_by_hr_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, start_date, end_date 
            FROM request_hr_leave_application 
            where hr_request_leave_application_id = $hrLeaveApplicationRequestId
            LIMIT 1;";
            $responseListOfHrLeaveApplicationRequest = array();

            $resultListOfHrLeaveApplicationRequest = mysqli_query($this->con, $queryListOfHrLeaveApplicationRequest);
            while ($row = mysqli_fetch_array($resultListOfHrLeaveApplicationRequest)) {
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_hr_id'];
                $replyTitle = $row['reply_title'];
                $replyDescription = $row['reply_description'];
                $dateReplied = $row['date_replied'];

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = 1;
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserImageLink = "";
                    }

                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    $repliedByDateTag = getTimeAgo($dateReplied);
                }else{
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

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                }else{
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $requestType = "employee_leave_application";

                /*$date1 = new DateTime($leaveStartDate);
                $date2 = new DateTime($leaveEndDate);
                $numberOfDays = $date2->diff($date1)->format("%a");*/

                $leaveStartDate = new DateTime($leaveStartDate);
                $leaveStartDate = $leaveStartDate->format('g:i a');

                $leaveEndDate = new DateTime($leaveEndDate);
                $leaveEndDate = $leaveEndDate->format('g:i a');

                $createdByDate = new DateTime($dateCreated);
                $createdByDate = $createdByDate->format('g:i a, jS F l');

                $createdByDateTag = getTimeAgo($dateCreated);

                $isCreator = 0;
                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $responseListOfHrLeaveApplicationRequest = array(
                    '1' => $repliedByUserAccountId,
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

            if (isset($responseListOfHrLeaveApplicationRequest)) {
                return $responseListOfHrLeaveApplicationRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllHrLeaveApplicationRequests($isDeleted,$userPrimeId,$userAccountId,
                                                        $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfHrLeaveApplicationRequest = "SELECT hr_request_leave_application_id, title, description, 
            is_replied, is_approved, replied_by_hr_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, start_date, end_date 
            FROM request_hr_leave_application where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfHrLeaveApplicationRequest = array();

            $resultListOfHrLeaveApplicationRequest = mysqli_query($this->con, $queryListOfHrLeaveApplicationRequest);
            while ($row = mysqli_fetch_array($resultListOfHrLeaveApplicationRequest)) {
                $hrRequestLeaveApplicationId = $row['hr_request_leave_application_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_hr_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = 1;
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserImageLink = "";
                    }

                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                }else{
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
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                }else{
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }


                $date1 = new DateTime($leaveStartDate);
                $date2 = new DateTime($leaveEndDate);
                $leaveNumberOfDays = $date2->diff($date1)->format("%a");

                $leaveStartDate = new DateTime($leaveStartDate);
                $leaveStartDate = $leaveStartDate->format('g:i a');

                $leaveEndDate = new DateTime($leaveEndDate);
                $leaveEndDate = $leaveEndDate->format('g:i a');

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

                array_push($responseListOfHrLeaveApplicationRequest, array(
                    '1' => $hrRequestLeaveApplicationId,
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

            if (isset($responseListOfHrLeaveApplicationRequest)) {
                return $responseListOfHrLeaveApplicationRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolHrLeaveApplicationRequests($isDeleted,$schoolId,$userPrimeId,
                                                           $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfHrLeaveApplicationRequest = "SELECT hr_request_leave_application_id, title, description, 
            is_replied, is_approved, replied_by_hr_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, start_date, end_date  
            FROM request_hr_leave_application where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";
            $responseListOfHrLeaveApplicationRequest = array();

            $resultListOfHrLeaveApplicationRequest = mysqli_query($this->con, $queryListOfHrLeaveApplicationRequest);
            while ($row = mysqli_fetch_array($resultListOfHrLeaveApplicationRequest)) {
                $hrRequestLeaveApplicationId = $row['hr_request_leave_application_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_hr_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = 1;
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                        $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserImageLink = "";
                    }

                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                }else{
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
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                }else{
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }


                $date1 = new DateTime($leaveStartDate);
                $date2 = new DateTime($leaveEndDate);
                $leaveNumberOfDays = $date2->diff($date1)->format("%a");

                $leaveStartDate = new DateTime($leaveStartDate);
                $leaveStartDate = $leaveStartDate->format('g:i a');

                $leaveEndDate = new DateTime($leaveEndDate);
                $leaveEndDate = $leaveEndDate->format('g:i a');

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

                array_push($responseListOfHrLeaveApplicationRequest, array(
                    '1' => $hrRequestLeaveApplicationId,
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

            if (isset($responseListOfHrLeaveApplicationRequest)) {
                return $responseListOfHrLeaveApplicationRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfHrLeaveApplicationRequests($isDeleted, $schoolId, $staffId,
                                                     $userPrimeId,$userAccountId,
                                                     $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();

            if($hr->checkIfStaffIdExistsNonDeletedInHr($staffId)){
                $hrId = $hr->getNonDeletedHrIdFromStaffId($staffId);

                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

                $queryListOfHrLeaveApplicationRequest = "SELECT hr_request_leave_application_id, title, description, 
                is_replied, is_approved, replied_by_hr_id, reply_title, reply_description, date_replied,
                is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                created_by_user_sub_account_type, date_created, start_date, end_date  
                FROM request_hr_leave_application where is_deleted = $isDeleted
                and school_id = $schoolId and replied_by_hr_id = $hrId ORDER BY date_created DESC;";
                $responseListOfHrLeaveApplicationRequest = array();

                $resultListOfHrLeaveApplicationRequest = mysqli_query($this->con, $queryListOfHrLeaveApplicationRequest);
                while ($row = mysqli_fetch_array($resultListOfHrLeaveApplicationRequest)) {
                    $hrRequestLeaveApplicationId = $row['hr_request_leave_application_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];

                    $repliedByUserAccountId = $row['replied_by_hr_id'];
                    $replyTitle = $row['reply_title'];
                    $dateReplied = $row['date_replied'];

                    $createdByUserPrimeId = $row['created_by_user_prime_id'];
                    $createdByUserAccountId = $row['created_by_user_account_id'];
                    $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                    $dateCreated = $row['date_created'];

                    $isLeaveApplication = 1;
                    $leaveStartDate = $row['start_date'];
                    $leaveEndDate = $row['end_date'];

                    if($isReplied > 0){
                        $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByUserAccountId);
                        $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByUserAccountId);
                        $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByUserAccountId);
                        $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        if($requestReplyUserHasImage > 0){
                            $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserAbb = "";
                        }else{
                            $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserImageLink = "";
                        }

                        $dateReplied = new DateTime($dateReplied);
                        $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    }else{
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
                    if($createdByUserHasImage > 0){
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                            $createdByUserSubAccountType);
                        $createdByUserAbb = "";
                    }else{
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                            $createdByUserSubAccountType);
                        $createdByUserImageLink = "";
                    }


                    $date1 = new DateTime($leaveStartDate);
                    $date2 = new DateTime($leaveEndDate);
                    $leaveNumberOfDays = $date2->diff($date1)->format("%a");

                    $leaveStartDate = new DateTime($leaveStartDate);
                    $leaveStartDate = $leaveStartDate->format('g:i a');

                    $leaveEndDate = new DateTime($leaveEndDate);
                    $leaveEndDate = $leaveEndDate->format('g:i a');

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

                    array_push($responseListOfHrLeaveApplicationRequest, array(
                        '1' => $hrRequestLeaveApplicationId,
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

                if (isset($responseListOfHrLeaveApplicationRequest)) {
                    return $responseListOfHrLeaveApplicationRequest;
                } else {
                    return false;
                }
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyHrLeaveApplicationRequests($isDeleted, $schoolId, $userPrimeId,
                                                       $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $hr = new hr();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfHrLeaveApplicationRequest = "SELECT  hr_request_leave_application_id, title, description, 
            is_replied, is_approved, replied_by_hr_id, reply_title, reply_description, date_replied,
            is_deleted, date_created, start_date, end_date, created_by_user_sub_account_type 
            FROM request_hr_leave_application where is_deleted = $isDeleted
            and created_by_user_prime_id = $userPrimeId and created_by_user_account_id = $userAccountId 
            and school_id = $schoolId ORDER BY date_created DESC;";
            $responseListOfHrLeaveApplicationRequest = array();

            $resultListOfHrLeaveApplicationRequest = mysqli_query($this->con, $queryListOfHrLeaveApplicationRequest);
            while ($row = mysqli_fetch_array($resultListOfHrLeaveApplicationRequest)) {
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                    $hrRequestLeaveApplicationId = $row['hr_request_leave_application_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];

                    $repliedByUserAccountId = $row['replied_by_hr_id'];
                    $replyTitle = $row['reply_title'];
                    $dateReplied = $row['date_replied'];

                    $createdByUserSubAccountType = $userSubAccountType;

                    $dateCreated = $row['date_created'];

                    $isLeaveApplication = 1;
                    $leaveStartDate = $row['start_date'];
                    $leaveEndDate = $row['end_date'];

                    if($isReplied > 0){
                        $repliedByUserAccountId = $hr->getUserAccountIdFromHrId($repliedByUserAccountId);
                        $requestReplyUserPrimeId = $hr->getUserPrimeIdFromHrId($repliedByUserAccountId);
                        $requestReplyUserSubAccountType = $hr->getUserSubAccountTypeFromHrId($repliedByUserAccountId);
                        $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                            $requestReplyUserSubAccountType);
                        if($requestReplyUserHasImage > 0){
                            $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserAbb = "";
                        }else{
                            $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId,
                                $requestReplyUserSubAccountType);
                            $requestReplyUserImageLink = "";
                        }

                        $dateReplied = new DateTime($dateReplied);
                        $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    }else{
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
                    $createdByUserAbb = "";
                    $createdByUserImageLink = "";

                    $date1 = new DateTime($leaveStartDate);
                    $date2 = new DateTime($leaveEndDate);
                    $leaveNumberOfDays = $date2->diff($date1)->format("%a");

                    $leaveStartDate = new DateTime($leaveStartDate);
                    $leaveStartDate = $leaveStartDate->format('g:i a');

                    $leaveEndDate = new DateTime($leaveEndDate);
                    $leaveEndDate = $leaveEndDate->format('g:i a');

                    $dateCreated = new DateTime($dateCreated);
                    $createdByDate = $dateCreated->format('g:i a, jS F l');

                    $isOnline = 0;
                    $isCreator = 1;

                    array_push($responseListOfHrLeaveApplicationRequest, array(
                        '1' => $hrRequestLeaveApplicationId,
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

            if (isset($responseListOfHrLeaveApplicationRequest)) {
                return $responseListOfHrLeaveApplicationRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsRepliedFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_replied FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getIsDeletedFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getCreatedByUserPrimeIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getCreatedByUserAccountIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getCreatedByUserSubAccountTypeFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getSchoolIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getTitleFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getDescriptionFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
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

    private function getStartDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_date FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($startDate);
                $stmt->fetch();
                $stmt->close();
                return $startDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEndDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId)
    {
        try {
            $stmt = $this->con->prepare("SELECT end_date FROM request_hr_leave_application WHERE hr_request_leave_application_id = ?;");
            $stmt->bind_param("i", $hrLeaveApplicationRequestId);
            if ($stmt->execute()) {
                $stmt->bind_result($endDate);
                $stmt->fetch();
                $stmt->close();
                return $endDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function insertApprovedLeaveApplicationEntry($hrLeaveApplicationRequestId, $holidayIndividualId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO approved_leave_applications (holiday_individual_id, hr_request_leave_application_id) 
            VALUES (?,?);");

            $stmt->bind_param("ii", $holidayIndividualId, $hrLeaveApplicationRequestId);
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

    private function notifyHrsOfLeaveRequest($schoolId, $title, $startDate, $endDate,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "new_leave_application";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageHasImage = 0;
        $messageImageLink = "";

        $date1 = new DateTime($startDate);
        $date2 = new DateTime($endDate);

        $numberOfDays = $date2->diff($date1)->format("%a");

        $from = $date1->format('D, F jS, Y');
        $to = $date2->format('D, F jS, Y');

        $contentTitle = "New leave request - ".$title;
        $contentText = $userName." has made a leave request for ".$numberOfDays." days. Starting from - " . $from." To - ".$to;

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
            and (user_sub_account_type = 'StaffTypeB' or user_sub_account_type = 'StaffTypeD') and staff_activate_app = $appActivated 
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


    private function notifyHrsOfCanceledLeaveApplicationRequest($schoolId,$hrLeaveApplicationRequestId,
                                                                $userPrimeId,$userAccountId,$userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "leave_application_cancelled";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Leave application cancelled - ".$title;
        $contentText = $userName." has cancelled the leave application.";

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
            and (user_sub_account_type = 'StaffTypeB' or user_sub_account_type = 'StaffTypeD') and staff_activate_app = $appActivated 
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

    private function notifyUserOfLeaveApplicationRequestApproved($schoolId,$hrLeaveApplicationRequestId,$replyTitle,
                                                                 $replyDescription, $userPrimeId,$userAccountId,$userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "leave_application_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $requestDescription = $this->getDescriptionFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);

        $startDate = $this->getStartDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $endDate = $this->getEndDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);

        $date1 = new DateTime($startDate);
        $date2 = new DateTime($endDate);

        $numberOfDays = $date2->diff($date1)->format("%a");

        $from = $date1->format('D, F jS, Y');
        $to = $date2->format('D, F jS, Y');

        $contentTitle = "Leave application approved - ".$requestTitle;
        $contentText = $userName." has approved your leave application.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Number of days - ".$numberOfDays;
        $lines[5] = "From - ".$from;
        $lines[6] = "To - ".$to;
        $lines[7] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $staffId = $this->getCreatedByUserAccountIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $staffUserPrimeId = $this->getCreatedByUserPrimeIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $staffUserSubAccountType = $this->getCreatedByUserSubAccountTypeFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $staffUserId, $userIsPrime,
            $staffUserPrimeId, $staffId, $staffUserSubAccountType);
    }

    private function notifyUserOfLeaveApplicationRequestDisapproved($schoolId,$hrLeaveApplicationRequestId,$replyTitle,
                                                                    $replyDescription, $userPrimeId,$userAccountId,$userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "leave_application_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $requestDescription = $this->getDescriptionFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);

        $startDate = $this->getStartDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $endDate = $this->getEndDateFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);

        $date1 = new DateTime($startDate);
        $date2 = new DateTime($endDate);

        $numberOfDays = $date2->diff($date1)->format("%a");

        $from = $date1->format('D, F jS, Y');
        $to = $date2->format('D, F jS, Y');

        $contentTitle = "Leave application rejected - ".$requestTitle;
        $contentText = $userName." has rejected your leave application.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Number of days - ".$numberOfDays;
        $lines[5] = "From - ".$from;
        $lines[6] = "To - ".$to;
        $lines[7] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $staffId = $this->getCreatedByUserAccountIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $staffUserPrimeId = $this->getCreatedByUserPrimeIdFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
        $staffUserSubAccountType = $this->getCreatedByUserSubAccountTypeFromHrLeaveApplicationRequestId($hrLeaveApplicationRequestId);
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

    public function getNumberOfActiveLeavesFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');
            
            $iterator = 0;
            $queryListOfLeavesToday = "select hr_request_leave_application_id from request_hr_leave_application where school_id = $schoolId and 
            is_deleted = 0 and start_date >= '$todayDate'and is_approved = 1;";
            $resultListOfLeavesToday = mysqli_query($this->con, $queryListOfLeavesToday);
            while ($row = mysqli_fetch_array($resultListOfLeavesToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPendingLeavesFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfPendingLeaves = "select hr_request_leave_application_id from request_hr_leave_application where school_id = $schoolId and 
            is_deleted = 0 and is_approved = 0 and is_replied = 0;";
            $resultListOfPendingLeaves = mysqli_query($this->con, $queryListOfPendingLeaves);
            while ($row = mysqli_fetch_array($resultListOfPendingLeaves)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

