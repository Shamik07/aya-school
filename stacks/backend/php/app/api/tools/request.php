<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class request
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'classTeacher.php';
        require_once 'principal.php';
        require_once 'teacher.php';
        require_once 'school.php';
        require_once 'notifications.php';
        require_once 'employees.php';
        require_once 'time.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createPrincipalRequest($schoolId,$title,$description,
                                           $userPrimeId,$userAccountId,$userSubAccountType){
        try {
            $stmt = $this->con->prepare("INSERT INTO request_principal (school_id, title, description,is_replied,is_approved,
            reply_title,reply_description,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_replied,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $replyTitle = "";
            $replyDescription = "";
            $isReplied = 0;
            $isApproved = 0;

            $stmt->bind_param("issiissiiissss", $schoolId, $title, $description,$isReplied,$isApproved,$replyTitle,$replyDescription,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated,$dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyPrincipalsOfRequest($schoolId,$title,$description,
                    $userPrimeId,$userAccountId,$userSubAccountType);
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

    public function cancelPrincipalRequest($schoolId, $requestPrincipalId, $isDeleted,
                                           $userPrimeId, $userAccountId, $userSubAccountType){
        try {
            if($this->getIsDeletedFromRequestPrincipalId($requestPrincipalId) > 0){
                return false;
            }else{
                if($this->getIsRepliedFromRequestPrincipalId($requestPrincipalId) > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_principal SET
                    is_deleted = ?, date_modified = ? WHERE request_principal.request_principal_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isDeleted, $dateModified, $requestPrincipalId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isDeleted > 0){
                            $this->notifyPrincipalsOfCancelledRequest($schoolId, $requestPrincipalId,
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

    public function replyPrincipalRequest($schoolId,$requestPrincipalId,$replyTitle,
                                          $replyDescription, $isApproved,
                                          $userPrimeId, $userAccountId, $userSubAccountType){
        try {
            $isReplied = $this->getIsRepliedFromRequestPrincipalId($requestPrincipalId);
            if($isReplied > 0){
                return false;
            }else{
                $isDeleted = $this->getIsDeletedFromRequestPrincipalId($requestPrincipalId);
                if($isDeleted > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_principal SET reply_title = ?, reply_description = ?, 
                    is_approved = ?, is_replied = ?, replied_by_principal_id = ?,date_modified = ? 
                    WHERE request_principal.request_principal_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReplied = 1;
                    $stmt->bind_param("ssiiisi", $replyTitle, $replyDescription,$isApproved,
                        $isReplied, $userAccountId, $dateModified, $requestPrincipalId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isApproved > 0){
                            $this->notifyUserOfPrincipalRequestApproved($schoolId,$requestPrincipalId, $replyTitle,
                                $replyDescription, $userPrimeId, $userAccountId, $userSubAccountType);
                        }else{
                            $this->notifyUserOfPrincipalRequestDisapproved($schoolId,$requestPrincipalId, $replyTitle,
                                $replyDescription, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function createClassTeacherRequest($schoolId,$title,$description,
                                              $userPrimeId,$userAccountId,$userSubAccountType){
        try {
            $user = new user();
            $student = new student();
            $guardian = new guardian();
            $classTeacher = new classTeacher();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if(strcasecmp($userAccountType, 'student') == 0) {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            }else if(strcasecmp($userAccountType, 'guardian') == 0) {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            }else{
                return false;
            }

            $stmt = $this->con->prepare("INSERT INTO request_class_teacher (school_id, class_teacher_id,title,
            description,is_replied,is_approved,reply_title,reply_description,is_deleted, created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_replied,date_created,date_modified,
            is_leave_application,start_date,end_date) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $replyTitle = "";
            $replyDescription = "";
            $isReplied = 0;
            $isApproved = 0;
            $isLeaveApplication = 0;
            $startDate = getTodayDate();
            $endDate = getTodayDate();

            $stmt->bind_param("iissiissiiissssiss", $schoolId, $classTeacherId, $title, $description,$isReplied,$isApproved,
                $replyTitle,$replyDescription, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated,
                $dateCreated, $dateCreated,$isLeaveApplication, $startDate, $endDate);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyClassTeacherOfRequest($schoolId,$classTeacherId,$title,$description,
                    $userPrimeId,$userAccountId,$userSubAccountType);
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

    public function createClassTeacherLeaveApplicationRequest($schoolId,$title,$description,
                                                              $isLeaveApplication, $startDate, $endDate,
                                                              $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $user = new user();
            $student = new student();
            $guardian = new guardian();
            $classTeacher = new classTeacher();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if(strcasecmp($userAccountType, 'student') == 0)
            {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            }else{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            }

            $stmt = $this->con->prepare("INSERT INTO request_class_teacher (school_id, class_teacher_id,title,
            description,is_replied,is_approved,reply_title,reply_description,is_deleted, created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type,date_replied,date_created,date_modified,
            is_leave_application,start_date,end_date) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $replyTitle = "";
            $replyDescription = "";
            $isReplied = 0;
            $isApproved = 0;


            $stmt->bind_param("iissiissiiissssiss", $schoolId, $classTeacherId, $title, $description,$isReplied,$isApproved,
                $replyTitle,$replyDescription, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated,
                $dateCreated, $dateCreated,$isLeaveApplication, $startDate, $endDate);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyClassTeacherOfLeaveApplication($schoolId, $classTeacherId, $title,
                    $startDate,$endDate, $userPrimeId,
                    $userAccountId, $userSubAccountType);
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

    public function cancelClassTeacherRequest($schoolId,$requestClassTeacherId, $isDeleted,
                                              $userPrimeId, $userAccountId, $userSubAccountType){
        try {
            if($this->getIsDeletedFromRequestClassTeacherId($requestClassTeacherId) > 0){
                return false;
            }else{
                if($this->getIsRepliedFromRequestClassTeacherId($requestClassTeacherId) > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_class_teacher SET
                    is_deleted = ?,date_modified = ? WHERE request_class_teacher.request_class_teacher_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isDeleted, $dateModified, $requestClassTeacherId);
                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isDeleted > 0){
                            $this->notifyClassTeacherOfCanceledRequest($schoolId, $requestClassTeacherId,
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

    public function replyClassTeacherRequest($schoolId,$requestClassTeacherId,$replyTitle,
                                             $replyDescription, $isApproved,$userPrimeId, 
                                             $userAccountId, $userSubAccountType){
        try {
            $isReplied = $this->getIsRepliedFromRequestClassTeacherId($requestClassTeacherId);
            if($isReplied > 0){
                return false;
            }else{
                $isDeleted = $this->getIsDeletedFromRequestClassTeacherId($requestClassTeacherId);
                if($isDeleted > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_class_teacher SET reply_title = ?, reply_description = ?, 
                    is_approved = ?, is_replied = ?, date_modified = ? WHERE request_class_teacher.request_class_teacher_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReplied = 1;
                    $stmt->bind_param("ssiisi", $replyTitle, $replyDescription,$isApproved,
                        $isReplied, $dateModified, $requestClassTeacherId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isApproved > 0){
                            $isLeaveApplication = $this->getIsLeaveApplicationFromRequestClassTeacherId($requestClassTeacherId);
                            if($isLeaveApplication > 0){
                                $holiday = new holiday();

                                $this->notifyUserOfClassTeacherLeaveApplicationApproved($schoolId,$requestClassTeacherId, $replyTitle,
                                    $replyDescription,$userPrimeId, $userAccountId,
                                    $userSubAccountType);

                                $individualUserPrimeId = $this->getCreatedByUserPrimeIdRequestClassTeacherId($requestClassTeacherId);
                                $individualUserAccountId = $this->getCreatedByUserAccountIdByRequestClassTeacherId($requestClassTeacherId);
                                $individualUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestClassTeacherId($requestClassTeacherId);
                                $holidayTitle = $this->getTitleFromRequestClassTeacherId($requestClassTeacherId);
                                $holidayDescription = $this->getDescriptionFromRequestClassTeacherId($requestClassTeacherId);
                                $holidayFromDate = $this->getStartDateFromRequestClassTeacherId($requestClassTeacherId);
                                $holidayToDate = $this->getEndDateFromRequestClassTeacherId($requestClassTeacherId);

                                $holidayHasImage = 0;
                                $holidayImageLink = "";
                                $isLeaveApplication = 1;

                                $date1 = new DateTime($holidayFromDate);
                                $date2 = new DateTime($holidayToDate);

                                $numberOfDays = $date2->diff($date1)->format("%a");

                                $holidayIndividualId = $holiday->createIndividualHolidayAndReturnHolidayIndividualId($individualUserPrimeId, $individualUserAccountId,
                                    $individualUserSubAccountType, $schoolId, $holidayTitle,
                                    $holidayDescription, $holidayHasImage, $holidayImageLink,
                                    $numberOfDays, $holidayFromDate, $holidayToDate,
                                    $userPrimeId, $userAccountId, $userSubAccountType, $isLeaveApplication);

                                $this->insertApprovedLeaveApplicationEntry($requestClassTeacherId,$holidayIndividualId);
                            }else{
                                $this->notifyUserOfClassTeacherRequestApproved($schoolId,$requestClassTeacherId, $replyTitle,
                                    $replyDescription,$userPrimeId, $userAccountId,
                                    $userSubAccountType);
                            }
                        }else{
                            $this->notifyUserOfClassTeacherRequestDisapproved($schoolId,$requestClassTeacherId, $replyTitle,
                                $replyDescription,$userPrimeId, $userAccountId,
                                $userSubAccountType);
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

    private function insertApprovedLeaveApplicationEntry($requestClassTeacherId, $holidayIndividualId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO approved_student_leave_applications (holiday_individual_id, request_class_teacher_id) 
            VALUES (?,?);");
            $stmt->bind_param("ii", $holidayIndividualId, $requestClassTeacherId);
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

    private function getStartDateFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_date FROM request_class_teacher WHERE request_class_teacher_id = ?;");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getEndDateFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT end_date FROM request_class_teacher WHERE request_class_teacher_id = ?;");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getIsLeaveApplicationFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_leave_application FROM request_class_teacher WHERE request_class_teacher_id = ?;");
            $stmt->bind_param("i", $requestClassTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLeaveApplication);
                $stmt->fetch();
                $stmt->close();
                return $isLeaveApplication;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsRepliedFromRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_replied FROM request_principal WHERE request_principal_id = ?;");
            $stmt->bind_param("i", $requestPrincipalId);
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

    private function getIsDeletedFromRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM request_principal WHERE request_principal_id = ?;");
            $stmt->bind_param("i", $requestPrincipalId);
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

    public function listOfAllPrincipalRequests($isDeleted,$userPrimeId,$userAccountId,
                                               $userSubAccountType)
    {
        try {
            $user = new user();
            $principal = new principal();
            $responseListOfPrincipalRequests = array();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfPrincipalRequests = "SELECT request_principal_id,title,description, is_replied, 
            is_approved, replied_by_principal_id, reply_title, date_replied,
            created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created
            FROM request_principal where is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $resultListOfPrincipalRequests = mysqli_query($this->con, $queryListOfPrincipalRequests);
            while ($row = mysqli_fetch_array($resultListOfPrincipalRequests)) {
                $requestPrincipalId = $row['request_principal_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_principal_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                if($isReplied > 0){
                    $requestReplyUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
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

                $isLeaveApplication = 0;
                $leaveStartDate = "";
                $leaveEndDate = "";
                $leaveNumberOfDays = "";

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
                
                array_push($responseListOfPrincipalRequests, array(
                    '1' => $requestPrincipalId,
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

            if (isset($responseListOfPrincipalRequests)) {
                return $responseListOfPrincipalRequests;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolPrincipalRequests($isDeleted,$schoolId,$userPrimeId,
                                                  $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $principal = new principal();
            $responseListOfPrincipalRequests = array();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfPrincipalRequests = "SELECT request_principal_id,title,description, is_replied, 
            is_approved,replied_by_principal_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created
            FROM request_principal where is_deleted = $isDeleted
            AND school_id = $schoolId ORDER BY date_created DESC;";

            $resultListOfPrincipalRequests = mysqli_query($this->con, $queryListOfPrincipalRequests);
            while ($row = mysqli_fetch_array($resultListOfPrincipalRequests)) {
                $requestPrincipalId = $row['request_principal_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_principal_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                if($isReplied > 0){
                    $requestReplyUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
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

                $isLeaveApplication = 0;
                $leaveStartDate = "";
                $leaveEndDate = "";
                $leaveNumberOfDays = "";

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

                array_push($responseListOfPrincipalRequests, array(
                    '1' => $requestPrincipalId,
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

            if (isset($responseListOfPrincipalRequests)) {
                return $responseListOfPrincipalRequests;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPrincipalRequests($isDeleted, $schoolId, $principalId,
                                            $userPrimeId,$userAccountId,
                                            $userSubAccountType)
    {
        try {
            $user = new user();
            $principal = new principal();
            $responseListOfPrincipalRequests = array();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfPrincipalRequests = "SELECT request_principal_id,title,description, is_replied, 
            is_approved, replied_by_principal_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created FROM request_principal where is_deleted = $isDeleted
            AND school_id = $schoolId AND replied_by_principal_id = $principalId ORDER BY date_created DESC;";

            $resultListOfPrincipalRequests = mysqli_query($this->con, $queryListOfPrincipalRequests);
            while ($row = mysqli_fetch_array($resultListOfPrincipalRequests)) {
                $requestPrincipalId = $row['request_principal_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_principal_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                if($isReplied > 0){
                    $requestReplyUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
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

                $isLeaveApplication = 0;
                $leaveStartDate = "";
                $leaveEndDate = "";
                $leaveNumberOfDays = "";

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

                array_push($responseListOfPrincipalRequests, array(
                    '1' => $requestPrincipalId,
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

            if (isset($responseListOfPrincipalRequests)) {
                return $responseListOfPrincipalRequests;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyPrincipalRequests($isDeleted, $schoolId, $userPrimeId,
                                              $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $principal = new principal();
            $school = new school();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfPrincipalRequests = "SELECT request_principal_id, title, description, is_replied, is_approved, 
            date_created, replied_by_principal_id, reply_title, date_replied, created_by_user_sub_account_type 
            FROM request_principal where is_deleted = $isDeleted
            AND school_id = $schoolId AND created_by_user_prime_id = $userPrimeId 
            AND created_by_user_account_id = $userAccountId ORDER BY date_created DESC;";

            $responseListOfPrincipalRequests = array();

            $resultListOfPrincipalRequests = mysqli_query($this->con, $queryListOfPrincipalRequests);
            while ($row = mysqli_fetch_array($resultListOfPrincipalRequests)) {
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                    $requestPrincipalId = $row['request_principal_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];
                    $dateCreated = $row['date_created'];

                    if($isReplied > 0){
                        $repliedByPrincipalId = $row['replied_by_principal_id'];
                        $replyTitle = $row['reply_title'];
                        $dateReplied = $row['date_replied'];
                        $dateReplied = getTimeAgo($dateReplied);
                        $principalUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($repliedByPrincipalId);
                        $principalUserSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($repliedByPrincipalId);

                        $principalUserName = $user->getOfficialUserName($principalUserPrimeId, $repliedByPrincipalId, $principalUserSubAccountType);
                        $principalUserHasImage = $user->getOfficialUserHasPic($principalUserPrimeId, $repliedByPrincipalId, $principalUserSubAccountType);
                        $principalUserImageLink = $user->getOfficialUserPic($principalUserPrimeId, $repliedByPrincipalId, $principalUserSubAccountType);
                        $principalUserAbb = $user->getOfficialUserAbb($principalUserPrimeId, $repliedByPrincipalId, $principalUserSubAccountType);
                    }else{
                        $replyTitle = "";
                        $dateReplied = "";

                        $principalUserName = $school->getPrimeSchoolTitle($schoolId);
                        $principalUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
                        if($principalUserHasImage > 0){
                            $principalUserImageLink = $school->getPrimeSchoolImage($schoolId);
                            $principalUserAbb = "";
                        }else{
                            $principalUserImageLink = "";
                            $principalUserAbb = $school->getPrimeSchoolAbb($schoolId);
                        }

                        $principalUserSubAccountType = "SchoolAdmin";
                    }

                    $isOnline = 0;
                    $isCreator = 1;

                    $isLeaveApplication = 0;
                    $leaveFromDate = "";
                    $leaveToDate = "";
                    $leaveNumberOfDays = "";

                    $createdByUserName = "";
                    $createdByUserHasImage = 0;
                    $createdByUserImageLink = "";
                    $createdByUserAbb = "";
                    $createdByUserSubAccountType = "";

                    $dateCreated = new DateTime($dateCreated);
                    $dateCreated = $dateCreated->format('g:i a, jS F l');

                    array_push($responseListOfPrincipalRequests, array(
                        '1' => $requestPrincipalId,
                        '2' => $requestTitle,
                        '3' => $requestDescription,
                        '4' => $isApproved,
                        '5' => $isReplied,
                        '6' => $isOnline,
                        '7' => $principalUserName,
                        '8' => $principalUserHasImage,
                        '9' => $principalUserImageLink,
                        'a' => $principalUserAbb,
                        'b' => $principalUserSubAccountType,

                        'c' => $replyTitle,
                        'd' => $dateReplied,
                        'e' => $createdByUserName,
                        'f' => $createdByUserHasImage,
                        'g' => $createdByUserAbb,
                        'h' => $createdByUserImageLink,
                        'i' => $createdByUserSubAccountType,
                        'j' => $dateCreated,

                        'k' => (int) $isLeaveApplication,
                        'l' => $leaveFromDate,
                        'm' => $leaveToDate,
                        'n' => $leaveNumberOfDays,
                        'o' => $isCreator
                    ));
                }
            }

            if (isset($responseListOfPrincipalRequests)) {
                return $responseListOfPrincipalRequests;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllClassTeacherRequests($isDeleted,$userPrimeId,$userAccountId,
                                                  $userSubAccountType)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classTeacher = new classTeacher();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $responseListOfClassTeacherRequest = array();
            $queryListOfClassTeacherRequest = "SELECT title, description, is_replied, is_approved,
            request_class_teacher_id,class_teacher_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, is_leave_application,
            start_date, end_date FROM request_class_teacher where is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $resultListOfClassTeacherRequest = mysqli_query($this->con, $queryListOfClassTeacherRequest);
            while ($row = mysqli_fetch_array($resultListOfClassTeacherRequest)) {
                $requestClassTeacherId = $row['request_class_teacher_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['class_teacher_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = $row['is_leave_application'];
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $classTeacher->getTeacherIdFromClassTeacherId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($repliedByUserAccountId);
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

                if($isLeaveApplication > 0){
                    $leaveStartDate = new DateTime($leaveStartDate);
                    $leaveStartDate = $leaveStartDate->format('g:i a');

                    $leaveEndDate = new DateTime($leaveEndDate);
                    $leaveEndDate = $leaveEndDate->format('g:i a');

                    $date1 = new DateTime($leaveStartDate);
                    $date2 = new DateTime($leaveEndDate);
                    $leaveNumberOfDays = $date2->diff($date1)->format("%a");
                }else{
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                    $leaveNumberOfDays = "";
                }

                array_push($responseListOfClassTeacherRequest, array(
                    '1' => $requestClassTeacherId,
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

            if (isset($responseListOfClassTeacherRequest)) {
                return $responseListOfClassTeacherRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolClassTeacherRequests($isDeleted,$schoolId,$userPrimeId,
                                                     $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classTeacher = new classTeacher();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $responseListOfClassTeacherRequest = array();
            $queryListOfClassTeacherRequest = "SELECT title, description, is_replied, is_approved,
            request_class_teacher_id,class_teacher_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, is_leave_application,
            start_date, end_date FROM request_class_teacher where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";

            $resultListOfClassTeacherRequest = mysqli_query($this->con, $queryListOfClassTeacherRequest);
            while ($row = mysqli_fetch_array($resultListOfClassTeacherRequest)) {
                $requestClassTeacherId = $row['request_class_teacher_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['class_teacher_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = $row['is_leave_application'];
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $classTeacher->getTeacherIdFromClassTeacherId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($repliedByUserAccountId);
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

                if($isLeaveApplication > 0){
                    $leaveStartDate = new DateTime($leaveStartDate);
                    $leaveStartDate = $leaveStartDate->format('g:i a');

                    $leaveEndDate = new DateTime($leaveEndDate);
                    $leaveEndDate = $leaveEndDate->format('g:i a');

                    $date1 = new DateTime($leaveStartDate);
                    $date2 = new DateTime($leaveEndDate);
                    $leaveNumberOfDays = $date2->diff($date1)->format("%a");
                }else{
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                    $leaveNumberOfDays = "";
                }

                array_push($responseListOfClassTeacherRequest, array(
                    '1' => $requestClassTeacherId,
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

            if (isset($responseListOfClassTeacherRequest)) {
                return $responseListOfClassTeacherRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyClassTeacherRequests($isDeleted, $schoolId, $userPrimeId,
                                                 $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classTeacher = new classTeacher();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $responseListOfClassTeacherRequest = array();

            $queryListOfClassTeacherRequest = "SELECT title, description, is_replied, is_approved,
            request_class_teacher_id,class_teacher_id, reply_title, date_replied,
            is_deleted,date_created, is_leave_application,start_date, end_date, created_by_user_sub_account_type 
            FROM request_class_teacher where is_deleted = $isDeleted and school_id = $schoolId
            AND created_by_user_prime_id = $userPrimeId AND created_by_user_account_id = $userAccountId
            ORDER BY date_created DESC;";

            $resultListOfClassTeacherRequest = mysqli_query($this->con, $queryListOfClassTeacherRequest);
            while ($row = mysqli_fetch_array($resultListOfClassTeacherRequest)) {
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                    $requestClassTeacherId = $row['request_class_teacher_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];

                    $repliedByUserAccountId = $row['class_teacher_id'];
                    $replyTitle = $row['reply_title'];
                    $dateReplied = $row['date_replied'];
                    $dateCreated = $row['date_created'];

                    $isLeaveApplication = $row['is_leave_application'];
                    $leaveStartDate = $row['start_date'];
                    $leaveEndDate = $row['end_date'];

                    $repliedByUserAccountId = $classTeacher->getTeacherIdFromClassTeacherId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($repliedByUserAccountId);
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

                    if($isReplied > 0){
                        $dateReplied = new DateTime($dateReplied);
                        $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    }else{
                        $replyTitle = "";
                        $repliedByDate = "";
                    }

                    $createdByUserName = "";
                    $createdByUserHasImage = 0;
                    $createdByUserAbb = "";
                    $createdByUserImageLink = "";

                    $dateCreated = new DateTime($dateCreated);
                    $createdByDate = $dateCreated->format('g:i a, jS F l');

                    $isOnline = 0;
                    $isCreator = 1;

                    if($isLeaveApplication > 0){
                        $leaveStartDate = new DateTime($leaveStartDate);
                        $leaveStartDate = $leaveStartDate->format('g:i a');

                        $leaveEndDate = new DateTime($leaveEndDate);
                        $leaveEndDate = $leaveEndDate->format('g:i a');

                        $date1 = new DateTime($leaveStartDate);
                        $date2 = new DateTime($leaveEndDate);
                        $leaveNumberOfDays = $date2->diff($date1)->format("%a");
                    }else{
                        $leaveStartDate = "";
                        $leaveEndDate = "";
                        $leaveNumberOfDays = "";
                    }

                    array_push($responseListOfClassTeacherRequest, array(
                        '1' => $requestClassTeacherId,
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

                        'k' =>  (int) $isLeaveApplication,
                        'l' => $leaveStartDate,
                        'm' => $leaveEndDate,
                        'n' => $leaveNumberOfDays,
                        'o' => $isCreator
                    ));
                }
            }

            if (isset($responseListOfClassTeacherRequest)) {
                return $responseListOfClassTeacherRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassTeacherRequests($isDeleted,$schoolId,$classTeacherId){
        try {
            $user = new user();
            $teacher = new teacher();
            $classTeacher = new classTeacher();
            $responseListOfClassTeacherRequest = array();

            $queryListOfClassTeacherRequest = "SELECT title, description, is_replied, is_approved,
            request_class_teacher_id,class_teacher_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, is_leave_application,
            start_date, end_date FROM request_class_teacher where is_deleted = $isDeleted and school_id = $schoolId
            and class_teacher_id = $classTeacherId ORDER BY date_created DESC;";

            $resultListOfClassTeacherRequest = mysqli_query($this->con, $queryListOfClassTeacherRequest);
            while ($row = mysqli_fetch_array($resultListOfClassTeacherRequest)) {
                $requestClassTeacherId = $row['request_class_teacher_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['class_teacher_id'];
                $replyTitle = $row['reply_title'];
                $dateReplied = $row['date_replied'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = $row['is_leave_application'];
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $classTeacher->getTeacherIdFromClassTeacherId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($repliedByUserAccountId);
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

                $dateCreated = new DateTime($dateCreated);
                $createdByDate = $dateCreated->format('g:i a, jS F l');

                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $isOnline = $user->getUserOnlineFromUserId($createdByUserId);


                if($isLeaveApplication > 0){
                    $leaveStartDate = new DateTime($leaveStartDate);
                    $leaveStartDate = $leaveStartDate->format('g:i a');

                    $leaveEndDate = new DateTime($leaveEndDate);
                    $leaveEndDate = $leaveEndDate->format('g:i a');

                    $date1 = new DateTime($leaveStartDate);
                    $date2 = new DateTime($leaveEndDate);
                    $leaveNumberOfDays = $date2->diff($date1)->format("%a");
                }else{
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                    $leaveNumberOfDays = "";
                }

                array_push($responseListOfClassTeacherRequest, array(
                    '1' => $requestClassTeacherId,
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
                    'n' => $leaveNumberOfDays
                ));
            }

            if (isset($responseListOfClassTeacherRequest)) {
                return $responseListOfClassTeacherRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualClassTeacherRequest($requestClassTeacherId,$userPrimeId,
                                                     $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classTeacher = new classTeacher();

            $queryIndividualClassTeacherRequest = "SELECT title, description, is_replied, is_approved,
            class_teacher_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, is_leave_application,
            start_date, end_date FROM request_class_teacher 
            where request_class_teacher_id = $requestClassTeacherId LIMIT 1;";
            $responseIndividualClassTeacherRequest = array();

            $resultIndividualClassTeacherRequest = mysqli_query($this->con, $queryIndividualClassTeacherRequest);
            while ($row = mysqli_fetch_array($resultIndividualClassTeacherRequest)) {
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['class_teacher_id'];
                $replyTitle = $row['reply_title'];
                $replyDescription = $row['reply_description'];
                $dateReplied = $row['date_replied'];

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];

                $isLeaveApplication = $row['is_leave_application'];
                $leaveStartDate = $row['start_date'];
                $leaveEndDate = $row['end_date'];

                if($isReplied > 0){
                    $repliedByUserAccountId = $classTeacher->getTeacherIdFromClassTeacherId($repliedByUserAccountId);
                    $requestReplyUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($repliedByUserAccountId);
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

                    $repliedByDate = new DateTime($dateReplied);
                    $repliedByDate = $repliedByDate->format('g:i a, jS F l');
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

                if($isLeaveApplication > 0){
                    $requestType = "student_leave_application";

                    $leaveStartDate = new DateTime($leaveStartDate);
                    $leaveStartDate = $leaveStartDate->format('g:i a');

                    $leaveEndDate = new DateTime($leaveEndDate);
                    $leaveEndDate = $leaveEndDate->format('g:i a');
                }else{
                    $requestType = "class_teacher";
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                }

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

                $responseIndividualClassTeacherRequest = array(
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

            if (isset($responseIndividualClassTeacherRequest)) {
                return $responseIndividualClassTeacherRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualPrincipalRequest($requestPrincipalId, $userPrimeId,
                                                  $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $principal = new principal();

            $queryIndividualRequest = "SELECT title, description, is_replied, is_approved,
            replied_by_principal_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created
            FROM request_principal where request_principal_id = $requestPrincipalId LIMIT 1;";
            $responseIndividualRequest = array();

            $resultIndividualRequest = mysqli_query($this->con, $queryIndividualRequest);
            while ($row = mysqli_fetch_array($resultIndividualRequest)) {
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $repliedByUserAccountId = $row['replied_by_principal_id'];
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

                if($isReplied > 0){
                    $requestReplyUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($repliedByUserAccountId);
                    $requestReplyUserName = $user->getOfficialUserName($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    $requestReplyUserHasImage = $user->getOfficialUserHasPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                    if($requestReplyUserHasImage > 0){
                        $requestReplyUserImageLink = $user->getOfficialUserPic($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
                        $requestReplyUserAbb = "";
                    }else{
                        $requestReplyUserAbb = $user->getOfficialUserAbb($requestReplyUserPrimeId, $repliedByUserAccountId, $requestReplyUserSubAccountType);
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

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                }else{
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $createdByDate = new DateTime($dateCreated);
                $createdByDate = $createdByDate->format('g:i a, jS F l');

                $createdByDateTag = getTimeAgo($dateCreated);

                $requestType = "principal";

                $isCreator = 0;
                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $responseIndividualRequest = array(
                    '1' => $requestPrincipalId,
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

            if (isset($responseIndividualRequest)) {
                return $responseIndividualRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM request_principal WHERE request_principal_id = ?");
            $stmt->bind_param("i", $requestPrincipalId);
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

    private function getDescriptionFromRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM request_principal WHERE request_principal_id = ?");
            $stmt->bind_param("i", $requestPrincipalId);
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

    private function getClassTeacherIdFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getDescriptionFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getCreatedByUserAccountIdByRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM request_principal WHERE request_principal_id = ?");
            $stmt->bind_param("i", $requestPrincipalId);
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

    private function getCreatedByUserPrimeIdRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM request_principal WHERE request_principal_id = ?");
            $stmt->bind_param("i", $requestPrincipalId);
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

    private function getCreatedByUserSubAccountTypeRequestPrincipalId($requestPrincipalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM request_principal WHERE request_principal_id = ?");
            $stmt->bind_param("i", $requestPrincipalId);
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

    private function getCreatedByUserAccountIdByRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getCreatedByUserPrimeIdRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getCreatedByUserSubAccountTypeRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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
    
    private function getIsRepliedFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_replied FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function getIsDeletedFromRequestClassTeacherId($requestClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM request_class_teacher WHERE request_class_teacher_id = ?");
            $stmt->bind_param("i", $requestClassTeacherId);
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

    private function notifyPrincipalsOfRequest($schoolId, $title, $description,
                                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "new_principal_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "New principal request - ".$title;
        $contentText = $userName." has made a principal request. Description - " . $description;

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
        $queryListOfPrincipal = "SELECT * FROM prime_principals WHERE is_deleted = $isDeleted AND school_id = $schoolId
            AND principal_activate_app = $appActivated 
            ORDER BY date_created DESC;";
        $resultListOfPrincipal = mysqli_query($this->con, $queryListOfPrincipal);
        while ($row = mysqli_fetch_array($resultListOfPrincipal)) {
            $principalId = $row['principal_id'];
            $principalUserPrimeId = $row['prime_id'];
            $principalUserSubAccountType = $row['user_sub_account_type'];
            $principalUserId = $user->getUserIdFromPrimeId($principalUserPrimeId);

            $this->sendPrincipalNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $principalUserId,
                $userIsPrime, $principalUserPrimeId, $principalId,
                $principalUserSubAccountType);
        }
    }

    private function notifyPrincipalsOfCancelledRequest($schoolId, $requestPrincipalId,
                                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "principal_request_cancelled";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromRequestPrincipalId($requestPrincipalId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Principal request cancelled - ".$title;
        $contentText = $userName." has cancelled the principal request.";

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
        $queryListOfPrincipal = "SELECT * FROM prime_principals WHERE is_deleted = $isDeleted AND school_id = $schoolId
            AND principal_activate_app = $appActivated 
            ORDER BY date_created DESC;";
        $resultListOfPrincipal = mysqli_query($this->con, $queryListOfPrincipal);
        while ($row = mysqli_fetch_array($resultListOfPrincipal)) {
            $principalId = $row['principal_id'];
            $principalUserPrimeId = $row['prime_id'];
            $principalUserSubAccountType = $row['user_sub_account_type'];
            $principalUserId = $user->getUserIdFromPrimeId($principalUserPrimeId);

            $this->sendPrincipalNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $principalUserId,
                $userIsPrime, $principalUserPrimeId, $principalId,
                $principalUserSubAccountType);
        }
    }

    private function notifyUserOfPrincipalRequestApproved($schoolId,$requestPrincipalId, $replyTitle,
                                                          $replyDescription, $userPrimeId, $userAccountId,
                                                          $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "principal_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestPrincipalId($requestPrincipalId);
        $requestDescription = $this->getDescriptionFromRequestPrincipalId($requestPrincipalId);

        $contentTitle = "Principal request approved - ".$requestTitle;
        $contentText = $userName." has approved your principal request.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestPrincipalId($requestPrincipalId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestPrincipalId($requestPrincipalId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestPrincipalId($requestPrincipalId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $this->sendPrincipalInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
            $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);
    }

    private function notifyUserOfPrincipalRequestDisapproved($schoolId,$requestPrincipalId, $replyTitle,
                                                             $replyDescription, $userPrimeId,
                                                             $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "principal_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestPrincipalId($requestPrincipalId);
        $requestDescription = $this->getDescriptionFromRequestPrincipalId($requestPrincipalId);

        $contentTitle = "Principal request disapproved - ".$requestTitle;
        $contentText = $userName." has disapproved your principal request.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestPrincipalId($requestPrincipalId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestPrincipalId($requestPrincipalId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestPrincipalId($requestPrincipalId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $this->sendPrincipalInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
            $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);
    }



    private function notifyClassTeacherOfRequest($schoolId, $classTeacherId, $title, $description,
                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $classTeacher = new classTeacher();
        $teacher = new teacher();

        $typeId = "new_class_teacher_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "New class teacher request - ".$title;
        $contentText = $userName." has made a class teacher request. Description - " . $description;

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

        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
        $teacherUserPrimeId = $teacher->getTeacherIdFromUserPrimeId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

        $this->sendClassTeacherNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);
    }

    private function notifyClassTeacherOfLeaveApplication($schoolId, $classTeacherId, $title,
                                                          $startDate,$endDate, $userPrimeId,
                                                          $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $classTeacher = new classTeacher();
        $teacher = new teacher();
        $guardian = new guardian();
        $student = new student();

        $typeId = "new_class_teacher_leave_application";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $date1 = new DateTime($startDate);
        $date2 = new DateTime($endDate);

        $numberOfDays = $date2->diff($date1)->format("%a");

        $from = $date1->format('D, F jS, Y');
        $to = $date2->format('D, F jS, Y');

        $contentTitle = "New leave request - ".$title;

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if(strcasecmp($userAccountType, 'guardian') == 0) {
            $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);

            $contentText = $userName." - Parent of ".$studentFirstName.", Has made a leave request for ".$numberOfDays." days. Starting from - " . $from." To - ".$to;
        }else{
            $contentText = $userName." has made a leave request for ".$numberOfDays." days. Starting from - " . $from." To - ".$to;
        }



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

        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
        $teacherUserPrimeId = $teacher->getTeacherIdFromUserPrimeId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

        $this->sendClassTeacherNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);
    }

    private function notifyClassTeacherOfCanceledRequest($schoolId, $requestClassTeacherId,
                                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $classTeacher = new classTeacher();
        $teacher = new teacher();

        $typeId = "class_teacher_request_cancelled";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromRequestClassTeacherId($requestClassTeacherId);
        $classTeacherId = $this->getClassTeacherIdFromRequestClassTeacherId($requestClassTeacherId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Class teacher request cancelled - ".$title;
        $contentText = $userName." has cancelled the class teacher request.";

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

        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
        $teacherUserPrimeId = $teacher->getTeacherIdFromUserPrimeId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

        $this->sendClassTeacherNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);
    }

    private function notifyUserOfClassTeacherLeaveApplicationApproved($schoolId,$requestClassTeacherId, $replyTitle,
                                                             $replyDescription,$userPrimeId, $userAccountId,
                                                             $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $guardian = new guardian();
        $student = new student();

        $typeId = "class_teacher_leave_application_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestClassTeacherId($requestClassTeacherId);
        $requestDescription = $this->getDescriptionFromRequestClassTeacherId($requestClassTeacherId);

        $startDate = $this->getStartDateFromRequestClassTeacherId($requestClassTeacherId);
        $endDate = $this->getEndDateFromRequestClassTeacherId($requestClassTeacherId);

        $date1 = new DateTime($startDate);
        $date2 = new DateTime($endDate);

        $numberOfDays = $date2->diff($date1)->format("%a");
        $from = $date1->format('D, F jS, Y');
        $to = $date2->format('D, F jS, Y');

        $contentTitle = "Leave application approved - ".$requestTitle;

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Leave application title - ".$requestTitle;
        $lines[3] = "Leave application description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;
        $lines[5] = "Number of days - ".$numberOfDays;
        $lines[6] = "From - ".$from;
        $lines[7] = "To - ".$to;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestClassTeacherId($requestClassTeacherId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestClassTeacherId($requestClassTeacherId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestClassTeacherId($requestClassTeacherId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($requesterUserSubAccountType);
        if(strcasecmp($userAccountType, 'guardian') == 0) {
            $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $guardianName = $guardian->getGuardianNameFromGuardianId($userAccountId);

            $contentText = "Class teacher ".$userName." has approved leave application made for you. This leave application was made by ".$guardianName;
            $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);

            $contentText = "Class teacher ".$userName." has approved your leave application for student ".$studentName;
            $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
                $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);

            $isDeleted = 0;
            $queryListOfPrimeGuardians = "SELECT guardian_id,user_sub_account_type,prime_id FROM prime_guardians 
            where student_id = $studentId and is_deleted = $isDeleted ORDER BY guardian_first_name ASC;";
            $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                $guardianId = $row['guardian_id'];
                $guardianUserSubAccountType = $row['user_sub_account_type'];
                $guardianUserPrimeId = $row['prime_id'];
                $guardianUserId = $user->getUserIdFromPrimeId($guardianUserPrimeId);

                $contentText = "Class teacher ".$userName." has approved leave application made for student ".$studentName.". This leave application was made by ".$guardianName;
                $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $guardianUserId, $userIsPrime,
                    $guardianUserPrimeId, $guardianId, $guardianUserSubAccountType);
            }
        }else{
            $contentText = "Class teacher ".$userName." has approved your leave application.";
            $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
                $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);

            $studentName = $student->getStudentNameFromStudentId($userAccountId);

            $isDeleted = 0;
            $queryListOfPrimeGuardians = "SELECT guardian_id,user_sub_account_type,prime_id FROM prime_guardians 
            where student_id = $userAccountId and is_deleted = $isDeleted ORDER BY guardian_first_name ASC;";
            $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                $guardianId = $row['guardian_id'];
                $guardianUserSubAccountType = $row['user_sub_account_type'];
                $guardianUserPrimeId = $row['prime_id'];
                $guardianUserId = $user->getUserIdFromPrimeId($guardianUserPrimeId);

                $contentText = "Class teacher ".$userName." has approved leave application made for student ".$studentName.". This leave application was made by the student.";
                $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $guardianUserId, $userIsPrime,
                    $guardianUserPrimeId, $guardianId, $guardianUserSubAccountType);
            }
        }


    }

    private function notifyUserOfClassTeacherRequestApproved($schoolId,$requestClassTeacherId, $replyTitle, 
                                                             $replyDescription,$userPrimeId, $userAccountId, 
                                                             $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "class_teacher_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestClassTeacherId($requestClassTeacherId);
        $requestDescription = $this->getDescriptionFromRequestClassTeacherId($requestClassTeacherId);

        $contentTitle = "Class teacher request approved - ".$requestTitle;
        $contentText = $userName." has approved your class teacher request.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestClassTeacherId($requestClassTeacherId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestClassTeacherId($requestClassTeacherId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestClassTeacherId($requestClassTeacherId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
            $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);
    }

    private function notifyUserOfClassTeacherRequestDisapproved($schoolId,$requestClassTeacherId, $replyTitle,
                                                                $replyDescription,$userPrimeId, $userAccountId,
                                                                $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "class_teacher_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestClassTeacherId($requestClassTeacherId);
        $requestDescription = $this->getDescriptionFromRequestClassTeacherId($requestClassTeacherId);

        $contentTitle = "Class teacher request disapproved - ".$requestTitle;
        $contentText = $userName." has disapproved your class teacher request.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestClassTeacherId($requestClassTeacherId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestClassTeacherId($requestClassTeacherId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestClassTeacherId($requestClassTeacherId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $this->sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
            $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);
    }


    private function sendPrincipalNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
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
        $largeIconAbb = "PR";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "pr";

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

    public function sendPrincipalInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                          $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "PR";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "pr";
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

    private function sendClassTeacherNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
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
        $largeIconAbb = "CT";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "ct";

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

    public function sendClassTeacherInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                                   $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "CT";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "ct";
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

    public function createSupervisorRequest($schoolId, $title, $description, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO request_supervisor (school_id, title, description,is_replied,is_approved,
            reply_title,reply_description,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_replied,date_created,date_modified,supervisor_employee_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $replyTitle = "";
            $replyDescription = "";
            $isReplied = 0;
            $isApproved = 0;

            $employees = new employees();
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                $userAccountId, $userSubAccountType);

            if($employees->getHasSupervisorFromEmployeeId($employeeId)){
                $supervisorEmployeeId = $employees->getSupervisorEmployeeIdFromEmployeeId($employeeId);
                $stmt->bind_param("issiissiiissssi", $schoolId, $title, $description,$isReplied,
                    $isApproved,$replyTitle,$replyDescription, $isDeleted, $userPrimeId, $userAccountId,
                    $userSubAccountType, $dateCreated,$dateCreated, $dateCreated, $supervisorEmployeeId);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if ($stmt->execute()) {
                    $stmt->close();
                    $this->notifySupervisorOfRequest($schoolId,$title,$description,
                        $userPrimeId,$userAccountId,$userSubAccountType,$supervisorEmployeeId);
                    return true;
                } else {
                    $stmt->close();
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

    public function cancelSupervisorRequest($schoolId, $requestSupervisorId, $isDeleted,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if($this->getIsDeletedFromRequestSupervisorId($requestSupervisorId) > 0){
                return false;
            }else{
                if($this->getIsRepliedFromRequestSupervisorId($requestSupervisorId) > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_supervisor SET
                    is_deleted = ?, date_modified = ? WHERE request_supervisor.request_supervisor_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isDeleted, $dateModified, $requestSupervisorId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isDeleted > 0){
                            $this->notifySupervisorOfCancelledRequest($schoolId, $requestSupervisorId,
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

    public function replySupervisorRequest($schoolId, $requestSupervisorId, $replyTitle,
                                           $replyDescription, $isApproved, $userPrimeId,
                                           $userAccountId, $userSubAccountType)
    {
        try {
            $isReplied = $this->getIsRepliedFromRequestSupervisorId($requestSupervisorId);
            if($isReplied > 0){
                return false;
            }else{
                $isDeleted = $this->getIsDeletedFromRequestSupervisorId($requestSupervisorId);
                if($isDeleted > 0){
                    return false;
                }else{
                    $stmt = $this->con->prepare("UPDATE request_supervisor SET reply_title = ?, reply_description = ?, 
                    is_approved = ?, is_replied = ?, date_modified = ? 
                    WHERE request_supervisor.request_supervisor_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $isReplied = 1;
                    $stmt->bind_param("ssiisi", $replyTitle, $replyDescription,$isApproved,
                        $isReplied, $dateModified, $requestSupervisorId);

                    if ($stmt->execute()) {
                        $stmt->close();
                        if($isApproved > 0){
                            $this->notifyUserOfSupervisorRequestApproved($schoolId,$requestSupervisorId, $replyTitle,
                                $replyDescription, $userPrimeId, $userAccountId, $userSubAccountType);
                        }else{
                            $this->notifyUserOfSupervisorRequestDisapproved($schoolId,$requestSupervisorId, $replyTitle,
                                $replyDescription, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function getIndividualSupervisorRequest($requestSupervisorId,$userPrimeId,
                                                   $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $employees = new employees();
            
            $queryIndividualRequest = "SELECT title, description, is_replied, is_approved,
            supervisor_employee_id, reply_title, reply_description, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created
            FROM request_supervisor where request_supervisor_id = $requestSupervisorId
            LIMIT 1;";
            $responseIndividualRequest = array();

            $resultIndividualRequest = mysqli_query($this->con, $queryIndividualRequest);
            while ($row = mysqli_fetch_array($resultIndividualRequest)) {
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $supervisorEmployeeId = $row['supervisor_employee_id'];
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

                if($isReplied > 0){
                    $repliedByUserAccountId = $employees->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                    $requestReplyUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                    $requestReplyUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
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

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                }else{
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $createdByDate = new DateTime($dateCreated);
                $createdByDate = $createdByDate->format('g:i a, jS F l');

                $createdByDateTag = getTimeAgo($dateCreated);

                $requestType = "supervisor";

                $isCreator = 0;
                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $responseIndividualRequest = array(
                    '1' => $requestSupervisorId,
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

            if (isset($responseIndividualRequest)) {
                return $responseIndividualRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSupervisorRequests($isDeleted,$userPrimeId,$userAccountId,
                                                $userSubAccountType)
    {
        try {
            $user = new user();
            $employees = new employees();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfSupervisorRequest = "SELECT title, description, is_replied, is_approved,
            request_supervisor_id,employee_supervisor_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created 
            FROM request_supervisor where is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $responseListOfSupervisorRequest = array();

            $resultListOfSupervisorRequest = mysqli_query($this->con, $queryListOfSupervisorRequest);
            while ($row = mysqli_fetch_array($resultListOfSupervisorRequest)) {
                $requestSupervisorId = $row['request_supervisor_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $employeeSupervisorId = $row['employee_supervisor_id'];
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

                if($isReplied > 0){
                    $employeeId = $employees->getEmployeeIdFromSupervisorEmployeeId($employeeSupervisorId);

                    $repliedByUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $requestReplyUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $requestReplyUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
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

                array_push($responseListOfSupervisorRequest, array(
                    '1' => $requestSupervisorId,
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

            if (isset($responseListOfSupervisorRequest)) {
                return $responseListOfSupervisorRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolSupervisorRequests($isDeleted,$schoolId,$userPrimeId,
                                                   $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $employees = new employees();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfSupervisorRequest = "SELECT title, description, is_replied, is_approved,
            request_supervisor_id,employee_supervisor_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created 
            FROM request_supervisor where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";

            $responseListOfSupervisorRequest = array();

            $resultListOfSupervisorRequest = mysqli_query($this->con, $queryListOfSupervisorRequest);
            while ($row = mysqli_fetch_array($resultListOfSupervisorRequest)) {
                $requestSupervisorId = $row['request_supervisor_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];

                $employeeSupervisorId = $row['employee_supervisor_id'];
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

                if($isReplied > 0){
                    $employeeId = $employees->getEmployeeIdFromSupervisorEmployeeId($employeeSupervisorId);

                    $repliedByUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $requestReplyUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $requestReplyUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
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

                array_push($responseListOfSupervisorRequest, array(
                    '1' => $requestSupervisorId,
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

            if (isset($responseListOfSupervisorRequest)) {
                return $responseListOfSupervisorRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSupervisorRequests($isDeleted,$schoolId,$employeeId,
                                             $userPrimeId,$userAccountId,
                                             $userSubAccountType)
    {
        try {
            $user = new user();
            $employees = new employees();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfSupervisorRequest = "SELECT title, description, is_replied, is_approved,
            request_supervisor_id,employee_supervisor_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created 
            FROM request_supervisor where is_deleted = $isDeleted
            and school_id = $schoolId and supervisor_employee_id = $employeeId ORDER BY date_created DESC;";

            $responseListOfSupervisorRequest = array();

            $resultListOfSupervisorRequest = mysqli_query($this->con, $queryListOfSupervisorRequest);
            while ($row = mysqli_fetch_array($resultListOfSupervisorRequest)) {
                $requestSupervisorId = $row['request_supervisor_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];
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

                $repliedByUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $requestReplyUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $requestReplyUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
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

                if($isReplied > 0){
                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                }else{
                    $requestReplyUserSubAccountType = "";
                    $replyTitle = "";
                    $repliedByDate = "";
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

                array_push($responseListOfSupervisorRequest, array(
                    '1' => $requestSupervisorId,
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

            if (isset($responseListOfSupervisorRequest)) {
                return $responseListOfSupervisorRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMySupervisorRequests($isDeleted, $schoolId, $userPrimeId,
                                               $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $employees = new employees();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $queryListOfSupervisorRequest = "SELECT title, description, is_replied, is_approved,
            request_supervisor_id,employee_supervisor_id, reply_title, date_replied,
            is_deleted, created_by_user_sub_account_type, date_created 
            FROM request_supervisor where is_deleted = $isDeleted
            and school_id = $schoolId and created_by_user_prime_id = $userPrimeId 
            and created_by_user_account_id = $userAccountId and created_by_user_sub_account_type = $userSubAccountType
            ORDER BY date_created DESC;";

            $responseListOfSupervisorRequest = array();

            $resultListOfSupervisorRequest = mysqli_query($this->con, $queryListOfSupervisorRequest);
            while ($row = mysqli_fetch_array($resultListOfSupervisorRequest)) {
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                if(strcasecmp($userAccountType, $createdByUserAccountType) == 0) {
                    $requestSupervisorId = $row['request_supervisor_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];

                    $employeeSupervisorId = $row['employee_supervisor_id'];
                    $replyTitle = $row['reply_title'];
                    $dateReplied = $row['date_replied'];

                    $createdByUserSubAccountType = $userSubAccountType;

                    $dateCreated = $row['date_created'];

                    $isLeaveApplication = 0;
                    $leaveStartDate = "";
                    $leaveEndDate = "";
                    $leaveNumberOfDays = "";

                    $employeeId = $employees->getEmployeeIdFromSupervisorEmployeeId($employeeSupervisorId);

                    $repliedByUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $requestReplyUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $requestReplyUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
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

                    if($isReplied > 0){
                        $dateReplied = new DateTime($dateReplied);
                        $repliedByDate = $dateReplied->format('g:i a, jS F l');
                    }else{
                        $requestReplyUserSubAccountType = "";
                        $replyTitle = "";
                        $repliedByDate = "";
                    }

                    $createdByUserName = "";
                    $createdByUserHasImage = 0;
                    $createdByUserAbb = "";
                    $createdByUserImageLink = "";

                    $dateCreated = new DateTime($dateCreated);
                    $createdByDate = $dateCreated->format('g:i a, jS F l');

                    $isOnline = 0;
                    $isCreator = 1;

                    array_push($responseListOfSupervisorRequest, array(
                        '1' => $requestSupervisorId,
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

            if (isset($responseListOfSupervisorRequest)) {
                return $responseListOfSupervisorRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifySupervisorOfRequest($schoolId, $title, $description, $userPrimeId,
                                               $userAccountId, $userSubAccountType, $supervisorEmployeeId)
    {
        $user = new user();
        $school = new school();
        $employees = new employees();

        $typeId = "new_supervisor_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "New supervisor request - ".$title;
        $contentText = $userName." has made a supervisor request. Description - " . $description;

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

        $supervisorUserAccountId = $employees->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
        $supervisorUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
        $supervisorUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
        $supervisorUserId = $user->getUserIdFromPrimeId($supervisorUserPrimeId);

        $this->sendSupervisorNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $supervisorUserId,
            $userIsPrime, $supervisorUserPrimeId, $supervisorUserAccountId,
            $supervisorUserSubAccountType);
    }

    private function sendSupervisorNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                                      $contentText, $hasLargeIcon, $largeIconLink, $messageHasImage,
                                                      $messageImageLink, $supervisorUserId, $userIsPrime,
                                                      $supervisorUserPrimeId, $supervisorUserAccountId,
                                                      $supervisorUserSubAccountType)
    {
        /* SMS NOT SENT */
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
        $groupTag = "sr";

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
            $supervisorUserId, $supervisorUserPrimeId, $supervisorUserAccountId, $supervisorUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function getIsDeletedFromRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM request_supervisor WHERE request_supervisor_id = ?;");
            $stmt->bind_param("i", $requestSupervisorId);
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

    private function getIsRepliedFromRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_replied FROM request_supervisor WHERE request_supervisor_id = ?;");
            $stmt->bind_param("i", $requestSupervisorId);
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

    private function notifySupervisorOfCancelledRequest($schoolId, $requestSupervisorId, $userPrimeId,
                                                        $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $employees = new employees();

        $typeId = "supervisor_request_cancelled";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromRequestSupervisorId($requestSupervisorId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Supervisor request cancelled - ".$title;
        $contentText = $userName." has cancelled the supervisor request.";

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

        $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
            $userAccountId, $userSubAccountType);
        $supervisorEmployeeId = $employees->getSupervisorEmployeeIdFromEmployeeId($employeeId);

        $supervisorUserAccountId = $employees->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
        $supervisorUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
        $supervisorUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
        $supervisorUserId = $user->getUserIdFromPrimeId($supervisorUserPrimeId);

        $this->sendSupervisorNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $supervisorUserId,
            $userIsPrime, $supervisorUserPrimeId, $supervisorUserAccountId,
            $supervisorUserSubAccountType);
    }

    private function getTitleFromRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM request_supervisor WHERE request_supervisor_id = ?");
            $stmt->bind_param("i", $requestSupervisorId);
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

    private function notifyUserOfSupervisorRequestApproved($schoolId, $requestSupervisorId, $replyTitle,
                                                           $replyDescription, $userPrimeId, $userAccountId,
                                                           $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestSupervisorId($requestSupervisorId);
        $requestDescription = $this->getDescriptionFromRequestSupervisorId($requestSupervisorId);

        $contentTitle = "Supervisor request approved - ".$requestTitle;
        $contentText = $userName." has approved your supervisor request.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestSupervisorId($requestSupervisorId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestSupervisorId($requestSupervisorId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestSupervisorId($requestSupervisorId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $this->sendPrincipalInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
            $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);
    }

    private function notifyUserOfSupervisorRequestDisapproved($schoolId, $requestSupervisorId, $replyTitle,
                                                              $replyDescription, $userPrimeId, $userAccountId,
                                                              $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_request_reply";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $requestTitle = $this->getTitleFromRequestSupervisorId($requestSupervisorId);
        $requestDescription = $this->getDescriptionFromRequestSupervisorId($requestSupervisorId);

        $contentTitle = "Supervisor request disapproved - ".$requestTitle;
        $contentText = $userName." has disapproved your supervisor request.";

        $lines = array();
        $lines[0] = "Reply title - ".$replyTitle;
        $lines[1] = "Reply description - ".$replyDescription;
        $lines[2] = "Request title - ".$requestTitle;
        $lines[3] = "Request description - ".$requestDescription;
        $lines[4] = "Replied by - ".$userName;

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userIsPrime = true;

        $requesterUserAccountId = $this->getCreatedByUserAccountIdByRequestSupervisorId($requestSupervisorId);
        $requesterUserPrimeId = $this->getCreatedByUserPrimeIdRequestSupervisorId($requestSupervisorId);
        $requesterUserSubAccountType = $this->getCreatedByUserSubAccountTypeRequestSupervisorId($requestSupervisorId);
        $requesterUserId = $user->getUserIdFromPrimeId($requesterUserPrimeId);

        $this->sendPrincipalInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $requesterUserId, $userIsPrime,
            $requesterUserPrimeId, $requesterUserAccountId, $requesterUserSubAccountType);
    }

    private function getDescriptionFromRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM request_supervisor WHERE request_supervisor_id = ?");
            $stmt->bind_param("i", $requestSupervisorId);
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

    private function getCreatedByUserAccountIdByRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM request_supervisor 
            WHERE request_supervisor_id = ?");
            $stmt->bind_param("i", $requestSupervisorId);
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

    private function getCreatedByUserPrimeIdRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM request_supervisor 
            WHERE request_supervisor_id = ?");
            $stmt->bind_param("i", $requestSupervisorId);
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

    private function getCreatedByUserSubAccountTypeRequestSupervisorId($requestSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM request_supervisor 
            WHERE request_supervisor_id = ?");
            $stmt->bind_param("i", $requestSupervisorId);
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

    public function listOfIndividualSupervisorRequests($isDeleted, $schoolId, $userPrimeId,
                                                       $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $employees = new employees();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                $userAccountId, $userSubAccountType);

            $queryListOfSupervisorRequest = "SELECT title, description, is_replied, is_approved,
            request_supervisor_id,employee_supervisor_id, reply_title, date_replied,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created 
            FROM request_supervisor where is_deleted = $isDeleted
            and school_id = $schoolId and supervisor_employee_id = $employeeId ORDER BY date_created DESC;";

            $responseListOfSupervisorRequest = array();

            $resultListOfSupervisorRequest = mysqli_query($this->con, $queryListOfSupervisorRequest);
            while ($row = mysqli_fetch_array($resultListOfSupervisorRequest)) {
                $requestSupervisorId = $row['request_supervisor_id'];
                $requestTitle = $row['title'];
                $requestDescription = $row['description'];
                $isReplied = $row['is_replied'];
                $isApproved = $row['is_approved'];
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

                $requestReplyUserName = "";
                $requestReplyUserHasImage = 0;
                $requestReplyUserAbb = "";
                $requestReplyUserImageLink = "";

                if($isReplied > 0){
                    $dateReplied = new DateTime($dateReplied);
                    $repliedByDate = $dateReplied->format('g:i a, jS F l');
                }else{
                    $replyTitle = "";
                    $repliedByDate = "";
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

                array_push($responseListOfSupervisorRequest, array(
                    '1' => $requestSupervisorId,
                    '2' => $requestTitle,
                    '3' => $requestDescription,
                    '4' => $isApproved,
                    '5' => $isReplied,
                    '6' => $isOnline,
                    '7' => $requestReplyUserName,
                    '8' => $requestReplyUserHasImage,
                    '9' => $requestReplyUserImageLink,
                    'a' => $requestReplyUserAbb,
                    'b' => $userSubAccountType,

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

            if (isset($responseListOfSupervisorRequest)) {
                return $responseListOfSupervisorRequest;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveRequestsFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfRequests = "select hr_request_id from request_hr where school_id = $schoolId and 
            is_deleted = 0 and is_replied = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            $queryListOfRequests = "select request_supervisor_id from request_supervisor where school_id = $schoolId and 
            is_deleted = 0 and is_replied = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            $queryListOfRequests = "select request_class_teacher_id from request_class_teacher where school_id = $schoolId and 
            is_deleted = 0 and is_replied = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            $queryListOfRequests = "select request_principal_id from request_principal where school_id = $schoolId and 
            is_deleted = 0 and is_replied = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTotalRequestsFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfRequests = "select hr_request_id from request_hr where school_id = $schoolId and 
            is_deleted = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            $queryListOfRequests = "select request_supervisor_id from request_supervisor where school_id = $schoolId and 
            is_deleted = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            $queryListOfRequests = "select request_class_teacher_id from request_class_teacher where school_id = $schoolId and 
            is_deleted = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            $queryListOfRequests = "select request_principal_id from request_principal where school_id = $schoolId and 
            is_deleted = 0;";
            $resultListOfRequests = mysqli_query($this->con, $queryListOfRequests);
            while ($row = mysqli_fetch_array($resultListOfRequests)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

