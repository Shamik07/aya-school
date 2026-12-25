<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class plan
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'employees.php';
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


    public function createPlan($schoolId, $title, $description, $startDate, $expiryDate, $hasSteps, $room, $hasImage, $imageLink,
                               $planAbb, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO plan (school_id,title,description,abb,has_image,image_link,start_date,
            expiry_date,has_steps,room,is_closed,is_deleted,is_expired,is_live,total_message_count,last_message,
            plan_expiry_warning_sent,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $startDate = new DateTime($startDate);
            $startDate = $startDate->format('Y-m-d H:i:s.u');

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format('Y-m-d H:i:s.u');

            $dateCreated = getServerTimeComplete();

            $isClosed = 0;
            $isExpired = 0;
            $isDeleted = 0;
            $totalMessageCount = 0;
            $lastMessage = "";
            $planExpiryWarningSent = 0;

            $employee = new employees();
            $startTime = strtotime($startDate);
            $now = strtotime($dateCreated);

            if ($startTime < $now) {
                $isLive = 1;
            } else {
                $isLive = 0;
            }

            $stmt->bind_param("isssisssisiiiiisiss", $schoolId, $title, $description, $planAbb, $hasImage, $imageLink, $startDate,
                $expiryDate, $hasSteps, $room, $isClosed, $isDeleted, $isExpired, $isLive, $totalMessageCount,
                $lastMessage, $planExpiryWarningSent, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $planId = mysqli_insert_id($this->con);
                $stmt->close();

                $isCreator = 1;
                $muteByUser = 0;
                $messageReadCount = 0;
                $isDeleted = 0;
                $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);

                $stmt = $this->con->prepare("INSERT INTO plan_people (plan_id,employee_id,mute_by_user,
                is_creator,is_deleted,message_read_count,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiiiiss", $planId, $employeeId, $muteByUser, $isCreator, $isDeleted, $messageReadCount, $dateCreated, $dateCreated);
                $stmt->execute();
                $planPeopleId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("UPDATE plan SET created_by_plan_people_id= ? WHERE plan_id= ?;");
                $stmt->bind_param("ii", $planPeopleId, $planId);
                $stmt->execute();
                $stmt->close();

                $message = "Title - " . $title . " Description - " . $description;
                $messageType = "text";

                $this->createPlanChatMessage($schoolId, $planId, $planPeopleId,
                    $employeeId, $message, $messageType);

                return $planId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updatePlan($planId, $title, $description, $startDate, $expiryDate, $hasSteps,
                               $hasImage, $imageLink, $isDeleted, $planAbb, 
                               $schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan SET title = ?, description = ?, abb = ?,has_image = ?,
            image_link = ?,start_date = ?,expiry_date = ?,has_steps = ?,is_deleted = ?,date_modified = ? WHERE plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssisssiisi", $title, $description, $planAbb, $hasImage, $imageLink, $startDate, $expiryDate, $hasSteps,
                $isDeleted, $dateModified, $planId);
            if ($stmt->execute()) {
                $stmt->close();

                if ($this->getIsLiveFromPlanId($planId) > 0) {
                    if ($isDeleted > 0) {
                        $this->notifyPlanUsersPlanDeleted($planId,$title, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType);
                    } elseif ($hasSteps > 0) {
                        $this->deleteAllPlanSteps($planId);
                        $this->notifyPlanUsersPlanChanged($planId,$title, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType);
                    } else {
                        $this->notifyPlanUsersPlanChanged($planId,$title, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType);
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

    public function createStepPlan($planId, $stepTitle, $stepNumber,
                                   $schoolId, $userPrimeId,
                                   $userAccountId, $userSubAccountType)
    {
        if($this->getIsDeletedFromPlanId($planId)){
            return false;
        }else{
            if ($this->getIsClosedFromPlanId($planId) > 0) {
                return false;
            } else {
                if ($this->getIsExpiredFromPlanId($planId) > 0) {
                    return false;
                } else {
                    $employees = new employees();
                    $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                        $userAccountId, $userSubAccountType);
                    if($this->userExistsNonDeletedPlanPeople($planId,$employeeId)){
                        try {
                            $isDeleted = 0;
                            $stepIsCompleted = 0;
                            $stmt = $this->con->prepare("INSERT INTO plan_steps (plan_id,step_number,step_title,is_step_completed,
                            is_deleted,date_completed,date_created,date_modified, created_by_user_prime_id, created_by_user_account_id,
                            created_by_user_sub_account_type) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
                            $dateCreated = getServerTimeComplete();
                            $stmt->bind_param("iisiisssiis", $planId, $stepNumber, $stepTitle, $stepIsCompleted,
                                $isDeleted, $dateCreated, $dateCreated, $dateCreated, $userPrimeId,
                                $userAccountId, $userSubAccountType);
                            if ($stmt->execute()) {
                                $stmt->close();
                                if ($this->getIsLiveFromPlanId($planId) > 0) {
                                    $this->notifyPlanUsersNewStepAdded($planId, $stepTitle,
                                        $stepNumber, $schoolId, $userPrimeId,
                                        $userAccountId, $userSubAccountType);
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
                    }else{
                        return false;
                    }
                }
            }
        }
    }

    public function updateStepPlan($planStepId, $planId, $stepTitle, $stepNumber, $isDeleted,
                                   $schoolId, $userPrimeId,
                                   $userAccountId, $userSubAccountType)
    {
        if ($this->getIsStepCompletedFromPlanStepId($planStepId) > 0) {
            return false;
        } else {
            if ($this->getIsStepDeletedFromPlanStepId($planStepId) > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    if ($this->setIsStepDeletedFromPlanStepId($planStepId, $isDeleted)) {
                        if ($this->getIsLiveFromPlanId($planId) > 0) {
                            $this->notifyPlanUsersStepDeleted($planId, $stepTitle,
                                $stepNumber, $schoolId, $userPrimeId,
                                $userAccountId, $userSubAccountType);
                        }
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    try {
                        $stmt = $this->con->prepare("UPDATE plan_steps SET step_number = ?,step_title = ?,date_modified = ? 
                        WHERE plan_steps.plan_step_id = ?;");
                        $dateModified = getServerTimeComplete();
                        $stmt->bind_param("issi", $stepNumber, $stepTitle, $dateModified, $planStepId);
                        if ($stmt->execute()) {
                            $stmt->bind_result($result);
                            $stmt->fetch();
                            $stmt->close();
                            if ($this->getIsLiveFromPlanId($planId) > 0) {
                                $this->notifyPlanUsersStepChanged($planId, $stepTitle,
                                    $stepNumber, $schoolId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                            }
                            
                            return true;
                        } else {
                            return false;
                        }
                    } catch (Exception $e) {
                        echo 'Caught exception: ', $e->getMessage(), "\n";
                        return false;
                    }
                }
            }
        }
    }

    public function chatMessagePlan($schoolId, $planId, $message, $messageType,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        if ($this->userExistsNonDeletedPlanPeople($planId, $employeeId)) {
            $planPeopleId = $this->getNonDeletedPlanPeopleIdFromEmployeeId($planId, $employeeId);
            if ($this->createPlanChatMessage($schoolId, $planId, $planPeopleId,
                $employeeId, $message, $messageType)) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public function muteChatPlan($planId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        if ($this->userExistsPlanPeople($planId, $employeeId)) {
            $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $employeeId);
            $isMuteByUser = $this->getMuteByUserFromPlanPeopleId($planPeopleId);
            if ($isMuteByUser > 0) {
                $isMuteByUser = 0;
                if ($this->setMuteByUserFromPlanPeopleId($planPeopleId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $isMuteByUser = 1;
                if ($this->setMuteByUserFromPlanPeopleId($planPeopleId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            if ($this->createPlanPeople($planId, $employeeId)) {
                $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $employeeId);
                $isMuteByUser = 1;
                if ($this->setMuteByUserFromPlanPeopleId($planPeopleId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function listOfDeletedPlans($schoolId)
    {
        try {
            $isDeleted = 1;
            $users = new user();
            $employee = new employees();

            $queryListOfDeletedPlan = "select plan_id from plan where school_id = $schoolId 
            and is_deleted = $isDeleted;";
            $resultListOfDeletedPlan = mysqli_query($this->con, $queryListOfDeletedPlan);
            $responseListOfDeletedPlan = array();
            while ($row = mysqli_fetch_array($resultListOfDeletedPlan)) {
                $planId = $row['plan_id'];
                $planTitle = $this->getTitleFromPlanId($planId);
                $planDescription = $this->getDescriptionFromPlanId($planId);
                $planAbb = $this->getAbbFromPlanId($planId);
                $planHasImage = $this->getHasImageFromPlanId($planId);
                $planImageLink = $this->getImageLinkFromPlanId($planId);
                $planStartDate = $this->getStartDateFromPlanId($planId);
                $planExpiryDate = $this->getExpiryDateFromPlanId($planId);
                $planHasSteps = $this->getHasStepsFromPlanId($planId);
                if ($planHasSteps > 0) {
                    $planTotalNumberOfSteps = $this->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                    $planTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                } else {
                    $planTotalNumberOfSteps = 0;
                    $planTotalNumberOfCompletedSteps = 0;
                }

                $planRoom = $this->getRoomFromPlanId($planId);
                $planCreatedByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);
                $planDateCreated = getTimeAgo($this->getDateCreatedFromPlanId($planId));
                $planTotalMessageCount = $this->getTotalMessageCountFromPlanId($planId);
                $planLastMessage = $this->getLastMessageFromPlanId($planId);
                $employeeId = $this->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                array_push($responseListOfDeletedPlan, array(
                    'plan_id' => $planId,
                    'plan_title' => $planTitle,
                    'plan_description' => $planDescription,
                    'plan_abb' => $planAbb,
                    'plan_has_image' => $planHasImage,
                    'plan_image_link' => $planImageLink,
                    'plan_start_date' => $planStartDate,
                    'plan_expiry_date' => $planExpiryDate,
                    'plan_has_steps' => $planHasSteps,
                    'plan_total_number_of_steps' => $planTotalNumberOfSteps,
                    'plan_number_of_completed_steps' => $planTotalNumberOfCompletedSteps,
                    'plan_room' => $planRoom,
                    'plan_date_created' => $planDateCreated,
                    'plan_total_message_count' => $planTotalMessageCount,
                    'plan_last_message' => $planLastMessage,
                    'plan_created_by_plan_people_id' => $planCreatedByPlanPeopleId,
                    'plan_created_by_employee_id' => $employeeId,
                    'plan_created_by_user_prime_id' => $userPrimeId,
                    'plan_created_by_user_name' => $userName,
                    'plan_created_by_user_has_image' => $userHasImage,
                    'plan_created_by_user_image_link' => $userImageLink,
                    'plan_created_by_user_abb' => $userAbb,
                    'plan_is_live' => $row['is_live'],
                    'plan_is_closed' => $row['is_closed'],
                    'plan_is_expired' => $row['is_expired'],
                    'plan_number_of_people_plan' => $numberOfPeoplePlan
                ));
            }

            if (isset($responseListOfDeletedPlan)) {
                $json = array('list_of_deleted_plan' => $responseListOfDeletedPlan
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

    public function listOfMyPlans($schoolId, $employeeId)
    {
        try {
            $users = new user();
            $employee = new employees();
            $plan = new plan();

            $responseListOfPlan = array();

            /*
             * planState = 0 - Live
             * planState = 1 - Proposed
             * planState = 2 - Expired
             * planState = 3 - Closed
             * */

            /* Task currently live */
            {
                $isDeleted = 0;
                $isLive = 1;
                $queryListOfSchoolLivePlan = "select plan_id,title,abb,has_image,image_link,start_date,
                expiry_date,has_steps, room, created_by_plan_people_id, total_message_count, last_message, 
                description from plan where school_id = $schoolId and is_deleted = $isDeleted 
                and is_live = $isLive;";
                $resultListOfSchoolLivePlan = mysqli_query($this->con, $queryListOfSchoolLivePlan);
                $planState = 0;
                while ($row = mysqli_fetch_array($resultListOfSchoolLivePlan)) {
                    $planId = $row['plan_id'];
                    if($plan->userExistsNonDeletedPlanPeople($planId,$employeeId)){
                        $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                        $planTitle = $row['title'];
                        $planDescription = $row['description'];
                        $planAbb = $row['abb'];
                        $planHasImage = $row['has_image'];
                        $planImageLink = $row['image_link'];
                        $planStartDate = getTimeAgo($row['start_date']);
                        $planExpiryDate = getInTime($row['expiry_date']);
                        $planHasSteps = $row['has_steps'];
                        $planRoom = $row['room'];

                        $planTotalMessageCount = $row['total_message_count'];
                        $planLastMessage = $row['last_message'];

                        $planEmployeeId = $plan->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                        if($employeeId == $planEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";
                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planCreatedByPlanPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planCreatedByPlanPeopleId);
                        }else{
                            $isCreator = 0;
                            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($planEmployeeId);
                            $userAccountId = $employee->getUserAccountIdFromEmployeeId($planEmployeeId);
                            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($planEmployeeId);
                            $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                            $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                            $planPeopleId = $plan->getPlanPeopleIdFromEmployeeId($planId,$employeeId);
                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planPeopleId);
                        }

                        if ($planHasSteps > 0) {
                            $planTotalNumberOfSteps = $plan->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                            $planTotalNumberOfCompletedSteps = $plan->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                        } else {
                            $planTotalNumberOfSteps = 0;
                            $planTotalNumberOfCompletedSteps = 0;
                        }

                        $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                        array_push($responseListOfPlan, array(
                            '1' => $planId,
                            '2' => $planTitle,
                            '3' => $planAbb,
                            '4' => $planHasImage,
                            '5' => $planImageLink,
                            '6' => $planStartDate,
                            '7' => $planExpiryDate,
                            '8' => $planHasSteps,
                            '9' => $planTotalNumberOfSteps,
                            'a' => $planTotalNumberOfCompletedSteps,
                            'b' => $planRoom,
                            'c' => $planState,
                            'd' => $messageUnReadCount,
                            'e' => $planLastMessage,
                            'f' => $userName,
                            'g' => $userHasImage,
                            'h' => $userImageLink,
                            'i' => $userAbb,
                            'j' => $numberOfPeoplePlan,
                            'k' => $userSubAccountType,
                            'l' => $planDescription,
                            'm' => $isCreator,
                            'n' => $isMute
                        ));
                    }
                }
            }

            /* Task proposed */
            {
                $isDeleted = 0;
                $isLive = 0;
                $isClosed = 0;
                $isExpired = 0;
                $queryListOfSchoolProposedPlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolProposedPlan = mysqli_query($this->con, $queryListOfSchoolProposedPlan);
                $planState = 1;
                while ($row = mysqli_fetch_array($resultListOfSchoolProposedPlan)) {
                    $planId = $row['plan_id'];
                    if($plan->userExistsNonDeletedPlanPeople($planId,$employeeId)){
                        $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                        $planTitle = $row['title'];
                        $planDescription = $row['description'];
                        $planAbb = $row['abb'];
                        $planHasImage = $row['has_image'];
                        $planImageLink = $row['image_link'];
                        $planStartDate = getInTime($row['start_date']);
                        $planExpiryDate = getInTime($row['expiry_date']);
                        $planHasSteps = $row['has_steps'];
                        $planRoom = $row['room'];

                        $planTotalMessageCount = $row['total_message_count'];
                        $planLastMessage = $row['last_message'];

                        $planEmployeeId = $plan->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                        if($employeeId == $planEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planCreatedByPlanPeopleId);

                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planCreatedByPlanPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            if ($planHasSteps > 0) {
                                $planTotalNumberOfSteps = $plan->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                                $planTotalNumberOfCompletedSteps = $plan->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                            } else {
                                $planTotalNumberOfSteps = 0;
                                $planTotalNumberOfCompletedSteps = 0;
                            }

                            $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                            array_push($responseListOfPlan, array(
                                '1' => $planId,
                                '2' => $planTitle,
                                '3' => $planAbb,
                                '4' => $planHasImage,
                                '5' => $planImageLink,
                                '6' => $planStartDate,
                                '7' => $planExpiryDate,
                                '8' => $planHasSteps,
                                '9' => $planTotalNumberOfSteps,
                                'a' => $planTotalNumberOfCompletedSteps,
                                'b' => $planRoom,
                                'c' => $planState,
                                'd' => $messageUnReadCount,
                                'e' => $planLastMessage,
                                'f' => $userName,
                                'g' => $userHasImage,
                                'h' => $userImageLink,
                                'i' => $userAbb,
                                'j' => $numberOfPeoplePlan,
                                'k' => $userSubAccountType,
                                'l' => $planDescription,
                                'm' => $isCreator,
                                'n' => $isMute
                            ));
                        }
                    }
                }
            }

            /* Task expired */
            {
                $isDeleted = 0;
                $isLive = 0;
                $isClosed = 0;
                $isExpired = 1;
                $queryListOfSchoolExpiredPlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolExpiredPlan = mysqli_query($this->con, $queryListOfSchoolExpiredPlan);
                $planState = 2;
                while ($row = mysqli_fetch_array($resultListOfSchoolExpiredPlan)) {
                    $planId = $row['plan_id'];
                    if($plan->userExistsNonDeletedPlanPeople($planId,$employeeId)){
                        $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                        $planTitle = $row['title'];
                        $planDescription = $row['description'];
                        $planAbb = $row['abb'];
                        $planHasImage = $row['has_image'];
                        $planImageLink = $row['image_link'];
                        $planStartDate = getTimeAgo($row['start_date']);
                        $planExpiryDate = getTimeAgo($row['expiry_date']);
                        $planHasSteps = $row['has_steps'];
                        $planRoom = $row['room'];

                        $planTotalMessageCount = $row['total_message_count'];
                        $planLastMessage = $row['last_message'];

                        $planEmployeeId = $plan->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                        if($employeeId == $planEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";
                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planCreatedByPlanPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planCreatedByPlanPeopleId);
                        }else{
                            $isCreator = 0;
                            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($planEmployeeId);
                            $userAccountId = $employee->getUserAccountIdFromEmployeeId($planEmployeeId);
                            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($planEmployeeId);
                            $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                            $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                            $planPeopleId = $plan->getPlanPeopleIdFromEmployeeId($planId,$employeeId);
                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planPeopleId);
                        }

                        if ($planHasSteps > 0) {
                            $planTotalNumberOfSteps = $plan->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                            $planTotalNumberOfCompletedSteps = $plan->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                        } else {
                            $planTotalNumberOfSteps = 0;
                            $planTotalNumberOfCompletedSteps = 0;
                        }

                        $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                        array_push($responseListOfPlan, array(
                            '1' => $planId,
                            '2' => $planTitle,
                            '3' => $planAbb,
                            '4' => $planHasImage,
                            '5' => $planImageLink,
                            '6' => $planStartDate,
                            '7' => $planExpiryDate,
                            '8' => $planHasSteps,
                            '9' => $planTotalNumberOfSteps,
                            'a' => $planTotalNumberOfCompletedSteps,
                            'b' => $planRoom,
                            'c' => $planState,
                            'd' => $messageUnReadCount,
                            'e' => $planLastMessage,
                            'f' => $userName,
                            'g' => $userHasImage,
                            'h' => $userImageLink,
                            'i' => $userAbb,
                            'j' => $numberOfPeoplePlan,
                            'k' => $userSubAccountType,
                            'l' => $planDescription,
                            'm' => $isCreator,
                            'n' => $isMute
                        ));
                    }
                }
            }

            /* Closed tasks */
            {
                $isDeleted = 0;
                $isLive = 0;
                $isClosed = 1;
                $isExpired = 0;
                $queryListOfSchoolClosedPlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolClosedPlan = mysqli_query($this->con, $queryListOfSchoolClosedPlan);
                $planState = 3;
                while ($row = mysqli_fetch_array($resultListOfSchoolClosedPlan)) {
                    $planId = $row['plan_id'];
                    if($plan->userExistsNonDeletedPlanPeople($planId,$employeeId)){
                        $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                        $planTitle = $row['title'];
                        $planDescription = $row['description'];
                        $planAbb = $row['abb'];
                        $planHasImage = $row['has_image'];
                        $planImageLink = $row['image_link'];
                        $planStartDate = getTimeAgo($row['start_date']);
                        $planExpiryDate = getTimeAgo($row['expiry_date']);
                        $planHasSteps = $row['has_steps'];
                        $planRoom = $row['room'];

                        $planTotalMessageCount = $row['total_message_count'];
                        $planLastMessage = $row['last_message'];

                        $planEmployeeId = $plan->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                        if($employeeId == $planEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";
                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planCreatedByPlanPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planCreatedByPlanPeopleId);
                        }else{
                            $isCreator = 0;
                            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($planEmployeeId);
                            $userAccountId = $employee->getUserAccountIdFromEmployeeId($planEmployeeId);
                            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($planEmployeeId);
                            $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                            $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                            $planPeopleId = $plan->getPlanPeopleIdFromEmployeeId($planId,$employeeId);
                            $messageReadCount = $plan->getMessageReadCountFromPlanPeopleId($planPeopleId);

                            $messageUnReadCount = $planTotalMessageCount - $messageReadCount;

                            $isMute = $plan->getMuteByUserFromPlanPeopleId($planPeopleId);
                        }

                        if ($planHasSteps > 0) {
                            $planTotalNumberOfSteps = $plan->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                            $planTotalNumberOfCompletedSteps = $plan->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                        } else {
                            $planTotalNumberOfSteps = 0;
                            $planTotalNumberOfCompletedSteps = 0;
                        }

                        $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                        array_push($responseListOfPlan, array(
                            '1' => $planId,
                            '2' => $planTitle,
                            '3' => $planAbb,
                            '4' => $planHasImage,
                            '5' => $planImageLink,
                            '6' => $planStartDate,
                            '7' => $planExpiryDate,
                            '8' => $planHasSteps,
                            '9' => $planTotalNumberOfSteps,
                            'a' => $planTotalNumberOfCompletedSteps,
                            'b' => $planRoom,
                            'c' => $planState,
                            'd' => $messageUnReadCount,
                            'e' => $planLastMessage,
                            'f' => $userName,
                            'g' => $userHasImage,
                            'h' => $userImageLink,
                            'i' => $userAbb,
                            'j' => $numberOfPeoplePlan,
                            'k' => $userSubAccountType,
                            'm' => $isCreator,
                            'n' => $isMute
                        ));
                    }
                }
            }

            if (isset($responseListOfPlan)) {
                return $responseListOfPlan;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStepsPlan($planId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $employee = new employees();

            $queryListOfStepsPlan = "select plan_step_id, plan_id, step_number, step_title, is_step_completed,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_completed, completed_by_plan_people_id from plan_steps where plan_id = $planId
            and is_deleted = $isDeleted order by step_number asc;";
            $resultListOfStepsPlan = mysqli_query($this->con, $queryListOfStepsPlan);
            $responseListOfStepsPlan = array();
            while ($row = mysqli_fetch_array($resultListOfStepsPlan)) {
                $planStepId = $row['plan_step_id'];
                $stepNumber = $row['step_number'];
                $stepTitle = $row['step_title'];
                $isStepCompleted = $row['is_step_completed'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateCompleted = $row['date_completed'];
                $completedByPlanPeopleId = $row['completed_by_plan_people_id'];

                $isCreator = 0;
                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $createdByUserName = $users->getOfficialUserName($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $users->getOfficialUserHasPic($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $users->getOfficialUserPic($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $users->getOfficialUserAbb($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreatedTag = getTimeAgo($dateCreated);
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');

                if ($isStepCompleted > 0) {
                    $completedByEmployeeId = $this->getEmployeeIdFromPlanPeopleId($completedByPlanPeopleId);
                    $completedByUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($completedByEmployeeId);
                    $completedByUserAccountId = $employee->getUserAccountIdFromEmployeeId($completedByEmployeeId);
                    $completedByUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($completedByEmployeeId);
                    $completedByUserName = $users->getOfficialUserName($completedByUserPrimeId, $completedByUserAccountId, $completedByUserSubAccountType);
                    $completedByUserHasImage = $users->getOfficialUserHasPic($completedByUserPrimeId, $completedByUserAccountId, $completedByUserSubAccountType);
                    $completedByUserImageLink = $users->getOfficialUserPic($completedByUserPrimeId, $completedByUserAccountId, $completedByUserSubAccountType);
                    $completedByUserAbb = $users->getOfficialUserAbb($completedByUserPrimeId, $completedByUserAccountId, $completedByUserSubAccountType);

                    $dateCompleted = new DateTime($dateCompleted);
                    $dateCompleted = $dateCompleted->format('g i a, jS F l');
                    $dateCompletedTag = getTimeAgo($dateCompleted);
                } else {
                    $completedByUserPrimeId = 0;
                    $completedByUserAccountId = 0;
                    $completedByUserSubAccountType = "";
                    $completedByUserName = "";
                    $completedByUserHasImage = 0;
                    $completedByUserImageLink = "";
                    $completedByUserAbb = "";
                    $dateCompleted = "";
                    $dateCompletedTag = "";
                }

                array_push($responseListOfStepsPlan, array(
                    '1' => $planStepId,
                    '2' => $stepTitle,
                    '3' => $stepNumber,
                    '4' => $isStepCompleted,
                    '5' => $isCreator,
                    '6' => $createdByUserPrimeId,
                    '7' => $createdByUserAccountId,
                    '8' => $createdByUserSubAccountType,
                    '9' => $dateCreated,
                    'a' => $dateCreatedTag,
                    'b' => $createdByUserName,
                    'c' => $createdByUserHasImage,
                    'd' => $createdByUserImageLink,
                    'e' => $createdByUserAbb,
                    'f' => $completedByUserPrimeId,
                    'g' => $completedByUserAccountId,
                    'h' => $completedByUserSubAccountType,
                    'i' => $dateCompleted,
                    'j' => $dateCompletedTag,
                    'k' => $completedByUserName,
                    'l' => $completedByUserHasImage,
                    'm' => $completedByUserImageLink,
                    'n' => $completedByUserAbb
                ));
            }

            if (isset($responseListOfStepsPlan)) {
                return $responseListOfStepsPlan;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function completeStepPlan($schoolId, $planStepId, $planId,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $employeeId);
        if ($this->getIsDeletedFromPlanPeopleId($planPeopleId) > 0) {
            return false;
        } else {
            if ($this->getIsStepDeletedFromPlanStepId($planStepId) > 0) {
                return false;
            } else {
                if ($this->getIsStepCompletedFromPlanStepId($planStepId) > 0) {
                    return false;
                } else {
                    if ($this->setStepCompletedByPlanPeopleIdFromPlanId($planStepId, $planPeopleId)) {
                        $isStepCompleted = 1;
                        if ($this->setIsStepCompletedFromPlanId($planStepId, $isStepCompleted)) {
                            $this->notifyAssignUsersStepCompletedByUser($schoolId, $planId, $planStepId, $planPeopleId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public function closePlan($planId,$schoolId, $userPrimeId, 
                              $userAccountId, $userSubAccountType)
    {
        if($this->getIsClosedFromPlanId($planId) > 0){
            return false;
        }else{
            $employee = new employees();
            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->isPlanCreator($planId, $employeeId) > 0) {
                $isClosed = 1;
                if ($this->setIsClosedFromPlanId($planId, $isClosed)) {
                    $this->setPlanExpiryWarningSentFromPlanId($planId, $isClosed);
                    $this->notifyPlanUsersPlanClosed($planId,$schoolId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                    $isLive = 0;
                    $isExpired = 1;
                    $this->setIsLiveFromPlanId($planId,$isLive);
                    $this->setIsExpiredFromPlanId($planId,$isExpired);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

    }

    public function removeFromPlan($schoolId,$planPeopleId,$userPrimeId,
                                   $userAccountId,$userSubAccountType)
    {
        $plan = new plan();
        $planId = $plan->getPlanIdFromPlanPeopleId($planPeopleId);
        if($plan->getIsClosedFromPlanId($planId)){
            return false;
        }else{
            if($plan->getIsDeletedFromPlanId($planId)){
                return false;
            }else{
                $employees = new employees();
                $currentUserEmployeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                    $userAccountId,$userSubAccountType);

                if($plan->userExistsNonDeletedPlanPeople($planId,$currentUserEmployeeId)){
                    $removedByPlanPeopleId = $this->getNonDeletedPlanPeopleIdFromEmployeeId($planId, $currentUserEmployeeId);
                    $isDeleted = 1;
                    if ($plan->setIsDeletedFromPlanPeopleId($planPeopleId, $isDeleted)) {
                        if ($plan->getIsLiveFromPlanId($planId) > 0) {
                            $plan->notifyPlanUsersUserRemoved($planId, $planPeopleId,
                                $schoolId,$removedByPlanPeopleId,$userPrimeId,
                                $userAccountId,$userSubAccountType);
                        }
                        return true;
                    } else {
                        return false;
                    }
                }else{
                    return false;
                }
            }
        }
    }

    public function addToPlan($schoolId,$planId,$newEmployeeId,$userPrimeId,
                              $userAccountId,$userSubAccountType)
    {
        $employees = new employees();
        if($employees->userExistsNonDeletedInEmployeeFromUserDetails($userPrimeId,
            $userAccountId,$userSubAccountType)){
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                $userAccountId,$userSubAccountType);
            if($this->getIsClosedFromPlanId($planId)){
                return false;
            }else{
                if($this->getIsDeletedFromPlanId($planId)){
                    return false;
                }else{
                    if($this->userExistsNonDeletedPlanPeople($planId,$employeeId)){
                        $addedByPlanPeopleId = $this->getNonDeletedPlanPeopleIdFromEmployeeId($planId, $employeeId);
                        if ($this->userExistsPlanPeople($planId, $newEmployeeId)) {
                            $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $newEmployeeId);
                            $isDeleted = 0;
                            if ($this->setIsDeletedFromPlanPeopleId($planPeopleId, $isDeleted)) {
                                if ($this->getIsLiveFromPlanId($planId) > 0) {
                                    $this->notifyPlanUsersNewUserAdded($schoolId, $planId, $planPeopleId, $newEmployeeId,
                                        $addedByPlanPeopleId, $userPrimeId, $userAccountId,
                                        $userSubAccountType);
                                }
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            if ($this->createPlanPeople($planId, $newEmployeeId)) {
                                $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $newEmployeeId);
                                if ($this->getIsLiveFromPlanId($planId) > 0) {
                                    $this->notifyPlanUsersNewUserAdded($schoolId, $planId, $planPeopleId, $newEmployeeId,
                                        $addedByPlanPeopleId, $userPrimeId, $userAccountId,
                                        $userSubAccountType);
                                }
                                return true;
                            } else {
                                return false;
                            }
                        }
                    }else{
                        return false;
                    }
                }
            }
        }else{
            return false;
        }
    }

    public function undoCompleteStepPlan($schoolId, $planStepId, $planId, 
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $employeeId);
        if ($this->getIsDeletedFromPlanPeopleId($planPeopleId) > 0) {
            return false;
        } else {
            if ($this->getIsStepDeletedFromPlanStepId($planStepId) > 0) {
                return false;
            } else {
                if ($this->getIsStepCompletedFromPlanStepId($planStepId) > 0) {
                    $isStepCompleted = 0;
                    if ($this->setIsStepCompletedFromPlanId($planStepId, $isStepCompleted)) {
                        $this->notifyAssignUsersStepUndoCompletedByUser($schoolId, $planId, $planStepId, $planPeopleId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
    }

    public function listOfEmployeesToAddToPlan($planId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $employee = new employees();
            $users = new user();
            $schoolId = $users->getSchoolIdFromUserPrimeId($userPrimeId);
            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            $queryListOfEmployeeSubordinates = "select employee_id from employees where school_id = $schoolId and is_deleted = $isDeleted;";
            $responseListOfEmployeeSubordinates = array();
            $resultListOfEmployeeSubordinates = mysqli_query($this->con, $queryListOfEmployeeSubordinates);
            while ($row = mysqli_fetch_array($resultListOfEmployeeSubordinates)) {
                $subEmployeeId = $row['employee_id'];
                if ($this->userExistsPlanPeopleNotDeleted($planId, $subEmployeeId)) {
                    $alreadyAdded = 1;
                    $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $subEmployeeId);
                } else {
                    $alreadyAdded = 0;
                    $planPeopleId = 0;
                }

                $subEmployeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($subEmployeeId);
                $subEmployeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($subEmployeeId);
                $subEmployeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
                $subEmployeeUserName = $users->getOfficialUserName($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserHasImage = $users->getOfficialUserHasPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserImageLink = $users->getOfficialUserPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserAbb = $users->getOfficialUserAbb($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeActiveTaskNumber = $this->getTotalNumberOfEmployeeActivePlansFromEmployeeId($subEmployeeId);
                $subEmployeeUserId = $users->getUserIdFromPrimeId($subEmployeeUserPrimeId);
                $subEmployeeUserLastSeen = $users->getUserLastSeen($subEmployeeUserId);
                $isCreator = $this->isPlanCreator($planId, $subEmployeeId);
                if ($users->isUserOnline($subEmployeeUserId)) {
                    $subEmployeeUserIsOnline = 1;
                } else {
                    $subEmployeeUserIsOnline = 0;
                }

                $subEmployeeIsPresentToday = $employee->getEmployeeIsPresentTodayText($subEmployeeId, $subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);

                if ($employeeId == $subEmployeeId) {
                    /* Do nothing - Same employee */
                } else {
                    array_push($responseListOfEmployeeSubordinates, array(
                        'employee_id' => $subEmployeeId,
                        'is_creator' => $isCreator,
                        'already_added' => $alreadyAdded,
                        'plan_people_id' => $planPeopleId,
                        'employee_user_name' => $subEmployeeUserName,
                        'employee_user_abb' => $subEmployeeUserAbb,
                        'employee_user_last_seen' => $subEmployeeUserLastSeen,
                        'employee_user_prime_id' => $subEmployeeUserPrimeId,
                        'employee_user_account_id' => $subEmployeeUserAccountId,
                        'employee_user_sub_account_type' => $subEmployeeUserSubAccountType,
                        'employee_user_has_image' => $subEmployeeUserHasImage,
                        'employee_user_image_link' => $subEmployeeUserImageLink,
                        'employee_user_is_online' => $subEmployeeUserIsOnline,
                        'employee_number_of_active_tasks' => $subEmployeeActiveTaskNumber,
                        'employee_is_present_today' => $subEmployeeIsPresentToday
                    ));
                }
            }

            if (isset($responseListOfEmployeeSubordinates)) {
                $json = array('list_of_employees_to_add_to_plan' => $responseListOfEmployeeSubordinates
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

    public function listOfAllPlans($schoolId)
    {
        try {
            $users = new user();
            $employee = new employees();

            $isCreator = 0;

            $responseListOfPlan = array();

            /*
             * planState = 0 - Live
             * planState = 1 - Proposed
             * planState = 2 - Expired
             * planState = 3 - Closed
             * */

            /* Task currently live */
            {
                $isDeleted = 0;
                $isLive = 1;
                $queryListOfSchoolLivePlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive;";
                $resultListOfSchoolLivePlan = mysqli_query($this->con, $queryListOfSchoolLivePlan);
                $planState = 0;
                while ($row = mysqli_fetch_array($resultListOfSchoolLivePlan)) {
                    $planId = $row['plan_id'];
                    $planTitle = $row['title'];
                    $planAbb = $row['abb'];
                    $planHasImage = $row['has_image'];
                    $planImageLink = $row['image_link'];
                    $planStartDate = getTimeAgo($row['start_date']);
                    $planExpiryDate = getInTime($row['expiry_date']);
                    $planHasSteps = $row['has_steps'];
                    $planRoom = $row['room'];
                    $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                    $planTotalMessageCount = $row['total_message_count'];
                    $planLastMessage = $row['last_message'];
                    $planDescription = $row['description'];

                    if ($planHasSteps > 0) {
                        $planTotalNumberOfSteps = $this->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                        $planTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                    } else {
                        $planTotalNumberOfSteps = 0;
                        $planTotalNumberOfCompletedSteps = 0;
                    }

                    $employeeId = $this->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                    $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                    array_push($responseListOfPlan, array(
                        '1' => $planId,
                        '2' => $planTitle,
                        '3' => $planAbb,
                        '4' => $planHasImage,
                        '5' => $planImageLink,
                        '6' => $planStartDate,
                        '7' => $planExpiryDate,
                        '8' => $planHasSteps,
                        '9' => $planTotalNumberOfSteps,
                        'a' => $planTotalNumberOfCompletedSteps,
                        'b' => $planRoom,
                        'c' => $planState,
                        'd' => $planTotalMessageCount,
                        'e' => $planLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeoplePlan,
                        'k' => $userSubAccountType,
                        'l' => $planDescription,
                        'm' => $isCreator,
                        'n' => 0
                    ));
                }
            }

            /* Task proposed */
            {
                $isDeleted = 0;
                $isLive = 0;
                $isClosed = 0;
                $isExpired = 0;
                $queryListOfSchoolProposedPlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolProposedPlan = mysqli_query($this->con, $queryListOfSchoolProposedPlan);
                $planState = 1;
                while ($row = mysqli_fetch_array($resultListOfSchoolProposedPlan)) {
                    $planId = $row['plan_id'];
                    $planTitle = $row['title'];
                    $planAbb = $row['abb'];
                    $planHasImage = $row['has_image'];
                    $planImageLink = $row['image_link'];
                    $planStartDate = getInTime($row['start_date']);
                    $planExpiryDate = getInTime($row['expiry_date']);
                    $planHasSteps = $row['has_steps'];
                    $planRoom = $row['room'];
                    $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                    $planTotalMessageCount = $row['total_message_count'];
                    $planLastMessage = $row['last_message'];
                    $planDescription = $row['description'];

                    if ($planHasSteps > 0) {
                        $planTotalNumberOfSteps = $this->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                        $planTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                    } else {
                        $planTotalNumberOfSteps = 0;
                        $planTotalNumberOfCompletedSteps = 0;
                    }

                    $employeeId = $this->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                    array_push($responseListOfPlan, array(
                        '1' => $planId,
                        '2' => $planTitle,
                        '3' => $planAbb,
                        '4' => $planHasImage,
                        '5' => $planImageLink,
                        '6' => $planStartDate,
                        '7' => $planExpiryDate,
                        '8' => $planHasSteps,
                        '9' => $planTotalNumberOfSteps,
                        'a' => $planTotalNumberOfCompletedSteps,
                        'b' => $planRoom,
                        'c' => $planState,
                        'd' => $planTotalMessageCount,
                        'e' => $planLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeoplePlan,
                        'k' => $userSubAccountType,
                        'l' => $planDescription,
                        'm' => $isCreator,
                        'n' => 0
                    ));
                }
            }

            /* Task expired */
            {
                $isDeleted = 0;
                $isLive = 0;
                $isClosed = 0;
                $isExpired = 1;
                $queryListOfSchoolExpiredPlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolExpiredPlan = mysqli_query($this->con, $queryListOfSchoolExpiredPlan);
                $planState = 2;
                while ($row = mysqli_fetch_array($resultListOfSchoolExpiredPlan)) {
                    $planId = $row['plan_id'];
                    $planTitle = $row['title'];
                    $planAbb = $row['abb'];
                    $planHasImage = $row['has_image'];
                    $planImageLink = $row['image_link'];
                    $planStartDate = getTimeAgo($row['start_date']);
                    $planExpiryDate = getInTime($row['expiry_date']);
                    $planHasSteps = $row['has_steps'];
                    $planRoom = $row['room'];
                    $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                    $planTotalMessageCount = $row['total_message_count'];
                    $planLastMessage = $row['last_message'];
                    $planDescription = $row['description'];

                    if ($planHasSteps > 0) {
                        $planTotalNumberOfSteps = $this->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                        $planTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                    } else {
                        $planTotalNumberOfSteps = 0;
                        $planTotalNumberOfCompletedSteps = 0;
                    }


                    $employeeId = $this->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                    array_push($responseListOfPlan, array(
                        '1' => $planId,
                        '2' => $planTitle,
                        '3' => $planAbb,
                        '4' => $planHasImage,
                        '5' => $planImageLink,
                        '6' => $planStartDate,
                        '7' => $planExpiryDate,
                        '8' => $planHasSteps,
                        '9' => $planTotalNumberOfSteps,
                        'a' => $planTotalNumberOfCompletedSteps,
                        'b' => $planRoom,
                        'c' => $planState,
                        'd' => $planTotalMessageCount,
                        'e' => $planLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeoplePlan,
                        'k' => $userSubAccountType,
                        'l' => $planDescription,
                        'm' => $isCreator,
                        'n' => 0
                    ));
                }
            }

            /* Closed tasks */
            {
                $isDeleted = 0;
                $isLive = 0;
                $isClosed = 1;
                $isExpired = 0;
                $queryListOfSchoolClosedPlan = "select plan_id,title,abb,has_image,image_link,start_date,expiry_date,has_steps,
                room, created_by_plan_people_id, total_message_count, last_message, description from plan where school_id = $schoolId 
                and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolClosedPlan = mysqli_query($this->con, $queryListOfSchoolClosedPlan);
                $planState = 3;
                while ($row = mysqli_fetch_array($resultListOfSchoolClosedPlan)) {
                    $planId = $row['plan_id'];
                    $planTitle = $row['title'];
                    $planAbb = $row['abb'];
                    $planHasImage = $row['has_image'];
                    $planImageLink = $row['image_link'];
                    $planStartDate = getTimeAgo($row['start_date']);
                    $planExpiryDate = getInTime($row['expiry_date']);
                    $planHasSteps = $row['has_steps'];
                    $planRoom = $row['room'];
                    $planCreatedByPlanPeopleId = $row['created_by_plan_people_id'];
                    $planTotalMessageCount = $row['total_message_count'];
                    $planLastMessage = $row['last_message'];
                    $planDescription = $row['description'];

                    if ($planHasSteps > 0) {
                        $planTotalNumberOfSteps = $this->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                        $planTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                    } else {
                        $planTotalNumberOfSteps = 0;
                        $planTotalNumberOfCompletedSteps = 0;
                    }


                    $employeeId = $this->getEmployeeIdFromPlanPeopleId($planCreatedByPlanPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeoplePlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                    array_push($responseListOfPlan, array(
                        '1' => $planId,
                        '2' => $planTitle,
                        '3' => $planAbb,
                        '4' => $planHasImage,
                        '5' => $planImageLink,
                        '6' => $planStartDate,
                        '7' => $planExpiryDate,
                        '8' => $planHasSteps,
                        '9' => $planTotalNumberOfSteps,
                        'a' => $planTotalNumberOfCompletedSteps,
                        'b' => $planRoom,
                        'c' => $planState,
                        'd' => $planTotalMessageCount,
                        'e' => $planLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeoplePlan,
                        'k' => $userSubAccountType,
                        'l' => $planDescription,
                        'm' => $isCreator,
                        'n' => 0
                    ));
                }
            }

            if (isset($responseListOfPlan)) {
                return $responseListOfPlan;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createPlanChatMessage($schoolId, $planId, $planPeopleId,
                                           $employeeId, $message, $messageType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO plan_chat_messages (plan_people_id,plan_id,message,
                message_type,date_created,date_modified) VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iissss", $planPeopleId, $planId, $message, $messageType, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
                $user = new user();
                $employee = new employees();
                $lastMessage = $user->getLastMessage($message, $messageType);
                $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $lastMessage = $userName . " - " . $lastMessage;
                $this->addTotalMessageCountPlan($planId, $lastMessage);
                $this->setMessageReadCountPlanPeople($planPeopleId);
                $this->notifyPlanUsersPlanChatMessage($schoolId, $planId, $planPeopleId,
                    $messageType, $message, $lastMessage,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $this->iAmInThisPlanChat($planId, $userId);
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

    private function addTotalMessageCountPlan($planId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan SET total_message_count = (total_message_count + 1),last_message = ?,date_modified = ? 
            WHERE plan.plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $planId);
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

    private function setMessageReadCountPlanPeople($planPeopleId)
    {
        try {
            $planId = $this->getPlanIdFromPlanPeopleId($planPeopleId);
            $totalMessageCount = $this->getTotalMessageCountFromPlanId($planId);

            $stmt = $this->con->prepare("UPDATE plan_people SET message_read_count = ?,date_modified = ? 
            WHERE plan_people.plan_people_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $planPeopleId);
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

    private function getPlanIdFromPlanPeopleId($planPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_id FROM plan_people WHERE plan_people_id= ?;");
            $stmt->bind_param("i", $planPeopleId);
            if ($stmt->execute()) {
                $stmt->bind_result($planId);
                $stmt->fetch();
                $stmt->close();
                return $planId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalMessageCountFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function isPlanCreator($planId, $employeeId)
    {
        try {
            $isCreator = 1;
            $stmt = $this->con->prepare("SELECT employee_id FROM plan_people WHERE plan_id = ? AND is_creator = ?;");
            $stmt->bind_param("ii", $planId, $isCreator);
            if ($stmt->execute()) {
                $stmt->bind_result($creatorEmployeeId);
                $stmt->fetch();
                $stmt->close();
                if ($employeeId == $creatorEmployeeId) {
                    return 1;
                } else {
                    return 0;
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

    public function userExistsPlanPeople($planId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_people_id FROM plan_people WHERE plan_id = ? AND employee_id = ?;");
            $stmt->bind_param("ii", $planId, $employeeId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user does not exist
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

    public function userExistsNonDeletedPlanPeople($planId, $employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT plan_people_id FROM plan_people WHERE plan_id = ? AND employee_id = ?
            AND is_deleted = ?;");
            $stmt->bind_param("iii", $planId, $employeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user does not exist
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

    private function getIsClosedFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($isClosed);
                $stmt->fetch();
                $stmt->close();
                return $isClosed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    public
    function getTotalNumberOfEmployeeActivePlansFromEmployeeId($employeeId)
    {
        $isDeleted = 0;
        $numberOfActivePlans = 0;
        $queryListOfPeoplePlan = "select plan_id from plan_people 
        where employee_id = $employeeId and is_deleted = $isDeleted;";
        $resultListOfPeoplePlan = mysqli_query($this->con, $queryListOfPeoplePlan);
        while ($row = mysqli_fetch_array($resultListOfPeoplePlan)) {
            $planId = $row['plan_id'];
            if ($this->getIsClosedFromPlanId($planId) < 1) {
                $numberOfActivePlans++;
            }
        }
        return $numberOfActivePlans;
    }

    private function getIsExpiredFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_expired FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($isExpired);
                $stmt->fetch();
                $stmt->close();
                return $isExpired;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsLiveFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_live FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLive);
                $stmt->fetch();
                $stmt->close();
                return $isLive;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getDescriptionFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getStartDateFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_date FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getExpiryDateFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT expiry_date FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($expiryDate);
                $stmt->fetch();
                $stmt->close();
                return $expiryDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasStepsFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_steps FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasSteps);
                $stmt->fetch();
                $stmt->close();
                return $hasSteps;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRoomFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT room FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getAbbFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT abb FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($abb);
                $stmt->fetch();
                $stmt->close();
                return $abb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasImageFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_image FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getImageLinkFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getIsStepCompletedFromPlanStepId($planStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_step_completed FROM plan_steps WHERE plan_step_id= ?;");
            $stmt->bind_param("i", $planStepId);
            if ($stmt->execute()) {
                $stmt->bind_result($isStepCompleted);
                $stmt->fetch();
                $stmt->close();
                return $isStepCompleted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsStepDeletedFromPlanStepId($planStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM plan_steps WHERE plan_step_id= ?;");
            $stmt->bind_param("i", $planStepId);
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

    private function getStepTitleFromPlanStepId($planStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT step_title FROM plan_steps WHERE plan_step_id = ?;");
            $stmt->bind_param("i", $planStepId);
            if ($stmt->execute()) {
                $stmt->bind_result($stepTitle);
                $stmt->fetch();
                $stmt->close();
                return $stepTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStepNumberFromPlanStepId($planStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT step_number FROM plan_steps WHERE plan_step_id = ?;");
            $stmt->bind_param("i", $planStepId);
            if ($stmt->execute()) {
                $stmt->bind_result($stepNumber);
                $stmt->fetch();
                $stmt->close();
                return $stepNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsStepDeletedFromPlanStepId($planStepId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan_steps SET is_deleted = ?,date_modified = ? 
            WHERE plan_steps.plan_step_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $planStepId);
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

    private
    function deleteAllPlanSteps($planId)
    {
        try {
            $isDeleted = 0;
            $queryListOfPlanSteps = "select plan_step_id from plan_steps where plan_id = $planId and is_deleted = $isDeleted;";
            $resultListOfPlanSteps = mysqli_query($this->con, $queryListOfPlanSteps);
            while ($row = mysqli_fetch_array($resultListOfPlanSteps)) {
                $isDeleted = 1;
                $planStepId = $row['plan_step_id'];
                $this->setIsStepDeletedFromPlanStepId($planStepId, $isDeleted);
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private function getPlanPeopleIdFromEmployeeId($planId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_people_id FROM plan_people WHERE plan_id= ? AND employee_id = ?;");
            $stmt->bind_param("ii", $planId, $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($planPeopleId);
                $stmt->fetch();
                $stmt->close();
                return $planPeopleId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNonDeletedPlanPeopleIdFromEmployeeId($planId, $employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT plan_people_id FROM plan_people WHERE plan_id= ? AND employee_id = ?
            AND is_deleted = ?;");
            $stmt->bind_param("iii", $planId, $employeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($planPeopleId);
                $stmt->fetch();
                $stmt->close();
                return $planPeopleId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createPlanPeople($planId, $employeeId)
    {
        $isCreator = 0;
        $muteByUser = 0;
        $isDeleted = 0;
        $messageReadCount = 0;
        $dateCreated = getServerTimeComplete();

        try {
            $stmt = $this->con->prepare("INSERT INTO plan_people (plan_id,employee_id,mute_by_user,
            is_creator,is_deleted,message_read_count,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
            $stmt->bind_param("iiiiiiss", $planId, $employeeId, $muteByUser, $isCreator,
                $isDeleted, $messageReadCount, $dateCreated, $dateCreated);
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

    private function getMuteByUserFromPlanPeopleId($planPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT mute_by_user FROM plan_people WHERE plan_people_id= ?;");
            $stmt->bind_param("i", $planPeopleId);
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

    private function setMuteByUserFromPlanPeopleId($planPeopleId, $muteByUser)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan_people SET mute_by_user = ?,date_modified = ? 
            WHERE plan_people.plan_people_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $muteByUser, $dateModified, $planPeopleId);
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

    private function getTotalNumberOfStepsOfPlanFromPlanId($planId)
    {
        try {
            $isDeleted = 0;
            $numberOfSteps = 0;
            $queryListOfTotalStepsPlan = "select plan_step_id from plan_steps where plan_id = $planId 
            and is_deleted = $isDeleted;";
            $resultListOfTotalStepsPlan = mysqli_query($this->con, $queryListOfTotalStepsPlan);
            while ($row = mysqli_fetch_array($resultListOfTotalStepsPlan)) {
                $numberOfSteps++;
            }
            return $numberOfSteps;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId)
    {
        try {
            $isDeleted = 0;
            $isStepCompleted = 1;
            $numberOfCompletedSteps = 0;
            $queryListOfCompletedStepsPlan = "select plan_step_id from plan_steps where plan_id = $planId 
            and is_deleted = $isDeleted and is_step_completed = $isStepCompleted;";
            $resultListOfCompletedStepsPlan = mysqli_query($this->con, $queryListOfCompletedStepsPlan);
            while ($row = mysqli_fetch_array($resultListOfCompletedStepsPlan)) {
                $numberOfCompletedSteps++;
            }
            return $numberOfCompletedSteps;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function getTotalNumberOfUnfinishedStepsOfPlanFromPlanId($planId)
    {
        try {
            $isDeleted = 0;
            $isStepCompleted = 0;
            $numberOfUnfinishedSteps = 0;
            $queryListOfUnfinishedStepsPlan = "select plan_step_id from plan_steps where plan_id = $planId 
            and is_deleted = $isDeleted and is_step_completed = $isStepCompleted;";
            $resultListOfUnfinishedStepsPlan = mysqli_query($this->con, $queryListOfUnfinishedStepsPlan);
            while ($row = mysqli_fetch_array($resultListOfUnfinishedStepsPlan)) {
                $numberOfUnfinishedSteps++;
            }
            return $numberOfUnfinishedSteps;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function getTotalNumberOfPlanPeopleFromPlanId($planId)
    {
        try {
            $isDeleted = 0;
            $numberOfPeople = 0;
            $queryListOfPeoplePlan = "select plan_people_id from plan_people where plan_id = $planId 
            and is_deleted = $isDeleted;";
            $resultListOfPeoplePlan = mysqli_query($this->con, $queryListOfPeoplePlan);
            while ($row = mysqli_fetch_array($resultListOfPeoplePlan)) {
                $numberOfPeople++;
            }
            return $numberOfPeople;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByPlanPeopleIdFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_plan_people_id FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByPlanPeopleId);
                $stmt->fetch();
                $stmt->close();
                return $createdByPlanPeopleId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCreatedFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getLastMessageFromPlanId($planId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM plan WHERE plan_id= ?;");
            $stmt->bind_param("i", $planId);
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

    private function getEmployeeIdFromPlanPeopleId($planPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM plan_people WHERE plan_people_id= ?;");
            $stmt->bind_param("i", $planPeopleId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMessageReadCountFromPlanPeopleId($planPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT message_read_count FROM plan_people WHERE plan_people_id= ?;");
            $stmt->bind_param("i", $planPeopleId);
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

    private function setIsClosedFromPlanId($planId, $isClosed)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan SET is_closed = ?,date_modified = ? 
            ,date_closed = ? WHERE plan.plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("issi", $isClosed, $dateModified, $dateModified, $planId);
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

    private function setIsExpiredFromPlanId($planId, $isExpired)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan SET is_expired = ?,date_modified = ? 
            WHERE plan.plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isExpired, $dateModified, $planId);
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

    private function setIsLiveFromPlanId($planId, $isLive)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan SET is_live = ?,date_modified = ? 
            WHERE plan.plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isLive, $dateModified, $planId);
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

    private function setPlanExpiryWarningSentFromPlanId($planId, $taskExpiryWarningSent)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan SET plan_expiry_warning_sent = ?,date_modified = ? 
            WHERE plan.plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $taskExpiryWarningSent, $dateModified, $planId);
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

    private function getIsDeletedFromPlanPeopleId($planPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM plan_people WHERE plan_people_id= ?;");
            $stmt->bind_param("i", $planPeopleId);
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

    private function setStepCompletedByPlanPeopleIdFromPlanId($planStepId, $planPeopleId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan_steps SET completed_by_plan_people_id = ?,date_modified = ? 
            WHERE plan_steps.plan_step_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $planPeopleId, $dateModified, $planStepId);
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

    private function setIsStepCompletedFromPlanId($planStepId, $isStepCompleted)
    {
        if ($isStepCompleted > 0) {
            try {
                $stmt = $this->con->prepare("UPDATE plan_steps SET is_step_completed = ?,date_modified = ?,date_completed = ?  
            WHERE plan_steps.plan_step_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isii", $isStepCompleted, $dateModified, $dateModified, $planStepId);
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
        } else {
            try {
                $stmt = $this->con->prepare("UPDATE plan_steps SET is_step_completed = ?,date_modified = ?
            WHERE plan_steps.plan_step_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $isStepCompleted, $dateModified, $planStepId);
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
    }

    private function setIsDeletedFromPlanPeopleId($planPeopleId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE plan_people SET is_deleted = ?,date_modified = ? 
            WHERE plan_people.plan_people_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $planPeopleId);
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

    private function userExistsPlanPeopleNotDeleted($planId, $subEmployeeId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT plan_people_id FROM plan_people 
        WHERE plan_id = ? AND employee_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $planId, $subEmployeeId, $isDeleted);
        if ($stmt->execute()) {
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return true;
            } else {
                // user does not exist
                $stmt->close();
                return false;
            }
        } else {
            $stmt->close();
            return false;
        }
    }

    public function setMessageReadCountChatPlan($planId, $userId, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        $this->iAmInThisPlanChat($planId, $userId);
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        if ($this->userExistsPlanPeople($planId, $employeeId)) {
            $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $employeeId);
            if ($this->setMessageReadCountPlanPeople($planPeopleId)) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->createPlanPeople($planId, $employeeId)) {
                $planPeopleId = $this->getPlanPeopleIdFromEmployeeId($planId, $employeeId);
                if ($this->setMessageReadCountPlanPeople($planPeopleId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function iAmInThisPlanChat($planId, $userId)
    {
        $user = new user();
        $userOnline = true;
        $activityTag = "plan_chat_activity";
        $activitySubTag = "plan_id_" . $planId;
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    public function planManager()
    {
        $timeRightNow = getServerTimeComplete();
        $timeRightNowPre10minutes = new DateTime($timeRightNow);
        $timeRightNowPre10minutes->modify('- 10 minutes');
        $timeRightNowPre10minutes = $timeRightNowPre10minutes->format('Y-m-d H:i:s.u');

        $subscription = new subscription();
        $isDeleted = 0;
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $isDeleted = 0;
                $isExpired = 0;
                $isLive = 1;
                $queryListOfExpiringPlans = "select plan_id, plan_expiry_warning_sent, created_by_plan_people_id,
                title, has_image, image_link, is_closed, expiry_date
                from plan where school_id = $schoolId and is_deleted = $isDeleted 
                and is_expired = $isExpired and is_live = $isLive and expiry_date <= '$timeRightNowPre10minutes';";
                $resultListOfExpiringPlans = mysqli_query($this->con, $queryListOfExpiringPlans);
                while ($row = mysqli_fetch_array($resultListOfExpiringPlans)) {
                    $planId = $row['plan_id'];
                    $planExpiryWarningSent = $row['plan_expiry_warning_sent'];
                    $createdByPlanPeopleId = $row['created_by_plan_people_id'];
                    $title = $row['title'];
                    $hasImage = $row['has_image'];
                    $imageLink = $row['image_link'];
                    $isClosed = $row['is_closed'];
                    $expiryDate = $row['expiry_date'];
                    if ($planExpiryWarningSent > 0) {
                        $tempExpiryDate = strtotime($expiryDate);
                        $tempTimeRightNow = strtotime($timeRightNow);
                        if ($tempExpiryDate >= $tempTimeRightNow) {
                            $isExpired = 1;
                            $isLive = 0;
                            if ($this->setIsExpiredFromPlanId($planId, $isExpired)) {
                                $this->notifyPeopleOfPlanExpiry($schoolId, $planId, $hasImage, $imageLink,
                                    $title, $createdByPlanPeopleId);
                                $this->setIsLiveFromPlanId($planId,$isLive);
                            }
                        }
                    } else {
                        if ($isClosed > 0) {
                            $planExpiryWarningSent = 1;
                            $this->setPlanExpiryWarningSentFromPlanId($planId, $planExpiryWarningSent);
                        } else {
                            $planExpiryWarningSent = 1;
                            if($this->setPlanExpiryWarningSentFromPlanId($planId, $planExpiryWarningSent)){
                                $this->notifyPeopleOfPlanExpiringIn10minutes($schoolId, $planId, $hasImage,
                                    $imageLink, $title, $createdByPlanPeopleId);
                            }
                        }
                    }
                }
            }

            $isExpired = 0;
            $isLive = 0;
            $isDeleted = 0;
            $isClosed = 0;
            $queryListOfCommencingPlans = "select plan_id, created_by_plan_people_id, title, has_image, 
            image_link, expiry_date from plan where school_id = $schoolId and is_deleted = $isDeleted 
            and is_closed = $isClosed and is_expired = $isExpired and is_live = $isLive and start_date <= '$timeRightNow';";
            $resultListOfCommencingPlans = mysqli_query($this->con, $queryListOfCommencingPlans);
            while ($row = mysqli_fetch_array($resultListOfCommencingPlans)) {
                $planId = $row['plan_id'];
                $createdByPlanPeopleId = $row['created_by_plan_people_id'];
                $title = $row['title'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $expiryDate = $row['expiry_date'];
                $numberOfPeopleInPlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

                $isLive = 1;
                if ($this->setIsLiveFromPlanId($planId, $isLive)) {
                    $queryListOfPlanPeople = "select plan_people_id, employee_id from plan_people 
                    where is_deleted = $isDeleted and plan_id = $planId;";
                    $resultListOfPlanPeople = mysqli_query($this->con, $queryListOfPlanPeople);
                    while ($row = mysqli_fetch_array($resultListOfPlanPeople)) {
                        $planPeopleId = $row['plan_people_id'];
                        $employeeId = $row['employee_id'];
                        if ($planPeopleId == $createdByPlanPeopleId) {
                            $this->notifyPlanCreatorPlanIsNowLive($schoolId, $employeeId, $title,
                                $hasImage, $imageLink, $expiryDate,
                                $numberOfPeopleInPlan);
                        } else {
                            $this->notifyEmployeeOfNewPlan($schoolId, $employeeId, $title,
                                $hasImage, $imageLink, $expiryDate,
                                $numberOfPeopleInPlan, $createdByPlanPeopleId);
                        }
                    }
                }
            }
        }
    }

    private function notifyPlanCreatorPlanIsNowLive($schoolId, $employeeId, $title,
                                                    $hasImage, $imageLink, $expiryDate,
                                                    $numberOfPeopleInPlan)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "your_plan_is_live";

        $userIsPrime = true;

        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format('l, F jS Y g:i a');

        $contentTitle = "Your plan, Titled '" . $title . "' is now live.";
        if ($numberOfPeopleInPlan > 1) {
            $contentText = "A total of " . $numberOfPeopleInPlan . " person is involved in this plan.
             This plan will end at " . $expiryDate;
        } else {
            $contentText = "A total of " . $numberOfPeopleInPlan . " persons are involved in this plan.
             This plan will end at " . $expiryDate;
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $employeeUserId,
            $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
            $employeeUserSubAccountType);
    }

    private function notifyEmployeeOfNewPlan($schoolId, $employeeId, $title,
                                             $hasImage, $imageLink, $expiryDate,
                                             $numberOfPeopleInPlan, $createdByPlanPeopleId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_plan_created";

        $userIsPrime = true;

        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

        $createdByEmployeeId = $this->getEmployeeIdFromPlanPeopleId($createdByPlanPeopleId);
        $createdByEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($createdByEmployeeId);
        $createdByEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($createdByEmployeeId);
        $createdByEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($createdByEmployeeId);

        $createdByEmployeeUserName = $user->getOfficialUserName($createdByEmployeeUserPrimeId, $createdByEmployeeUserAccountId,
            $createdByEmployeeUserSubAccountType);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format('l, F jS Y g:i a');

        $contentTitle = "A new plan has been started involving you, Titled - " . $title . ".";
        if ($numberOfPeopleInPlan > 1) {
            $contentText = $createdByEmployeeUserName . " has created this plan. " . "A total of " . $numberOfPeopleInPlan . " person is involved in this plan.
            This plan will end at " . $expiryDate;
        } else {
            $contentText = $createdByEmployeeUserName . " has created this plan. " . "A total of " . $numberOfPeopleInPlan . " persons are involved in this plan. 
            This plan will end at " . $expiryDate;
        }

        $messageHasImage = $hasImage;
        $messageImageLink = $imageLink;

        if ($user->getOfficialUserHasPic($createdByEmployeeUserPrimeId, $createdByEmployeeUserAccountId, $createdByEmployeeUserSubAccountType) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($createdByEmployeeUserPrimeId, $createdByEmployeeUserAccountId, $createdByEmployeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $employeeUserId,
            $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
            $employeeUserSubAccountType);
    }

    private function notifyPeopleOfPlanExpiry($schoolId, $planId, $hasImage,
                                              $imageLink, $title, $createdByPlanPeopleId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "plan_has_expired";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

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
        $queryListOfPlanPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlanPeople = mysqli_query($this->con, $queryListOfPlanPeople);
        while ($row = mysqli_fetch_array($resultListOfPlanPeople)) {
            $planPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            if ($planPeopleId == $createdByPlanPeopleId) {
                $contentTitle = "Your plan titled - '" . $title . "' has expired.";
                $contentText = "";
            } else {
                $contentTitle = "Plan involving you titled - '" . $title . "' has expired.";
                $contentText = "";
            }

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $employeeUserId,
                $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                $employeeUserSubAccountType);
        }
    }

    private function notifyPeopleOfPlanExpiringIn10minutes($schoolId, $planId, $hasImage,
                                                           $imageLink, $title, $createdByPlanPeopleId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "plan_is_expiring";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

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
        $queryListOfPlanPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlanPeople = mysqli_query($this->con, $queryListOfPlanPeople);
        while ($row = mysqli_fetch_array($resultListOfPlanPeople)) {
            $planPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            if ($planPeopleId == $createdByPlanPeopleId) {
                $contentTitle = "Your plan titled - '" . $title . "' will expire in the next 10 minutes.";
                $contentText = "";
            } else {
                $contentTitle = "Plan involving you titled - '" . $title . "' will expire in the next 10 minutes.";
                $contentText = "";
            }

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $employeeUserId,
                $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                $employeeUserSubAccountType);
        }
    }

    private function notifyPlanUsersNewUserAdded($schoolId, $planId, $planPeopleId, $newEmployeeId,
                                                 $addedByPlanPeopleId, $userPrimeId, $userAccountId,
                                                 $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_user_added_to_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $addedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $newEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($newEmployeeId);
        $newEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($newEmployeeId);
        $newEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($newEmployeeId);

        $newEmployeeUserName = $user->getOfficialUserName($newEmployeeUserPrimeId, $newEmployeeUserAccountId, $newEmployeeUserSubAccountType);

        $newEmployeeUserHasImage = $user->getOfficialUserHasPic($newEmployeeUserPrimeId, $newEmployeeUserAccountId, $newEmployeeUserSubAccountType);

        $title = $this->getTitleFromPlanId($planId);
        $hasImage = $this->getHasImageFromPlanId($planId);
        if ($hasImage > 0) {
            $imageLink = $this->getImageLinkFromPlanId($planId);
        } else {
            $imageLink = "";
        }

        $expiryDate = $this->getExpiryDateFromPlanId($planId);

        $numberOfPeopleInPlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($newEmployeeUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($newEmployeeUserPrimeId, $newEmployeeUserAccountId, $newEmployeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlanPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlanPeople = mysqli_query($this->con, $queryListOfPlanPeople);
        while ($row = mysqli_fetch_array($resultListOfPlanPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $addedByPlanPeopleId) {
                /*Do nothing*/
            } else {
                if ($currentPlanPeopleId == $planPeopleId) {
                    $this->notifyEmployeeOfNewPlan($schoolId, $employeeId, $title,
                        $hasImage, $imageLink, $expiryDate,
                        $numberOfPeopleInPlan, $addedByPlanPeopleId);
                } else {
                    $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                    $contentTitle = $newEmployeeUserName . " has been added to plan titled - '" . $title . "'.";
                    $contentText = $addedByUserName . " has added " . $newEmployeeUserName . " to the plan. 
                    The plan now has a total of " . $numberOfPeopleInPlan . " people.";

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $employeeUserId,
                        $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                }
            }
        }
    }

    private function notifyPlanUsersUserRemoved($planId, $planPeopleId, $schoolId,
                                                $removedByPlanPeopleId,$userPrimeId,
                                                $userAccountId,$userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "user_removed_from_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $removedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $removedEmployeeId = $this->getEmployeeIdFromPlanPeopleId($planPeopleId);
        $removedEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($removedEmployeeId);
        $removedEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($removedEmployeeId);
        $removedEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($removedEmployeeId);

        $removedEmployeeUserName = $user->getOfficialUserName($removedEmployeeUserPrimeId, $removedEmployeeUserAccountId, $removedEmployeeUserSubAccountType);

        $removedEmployeeUserHasImage = $user->getOfficialUserHasPic($removedEmployeeUserPrimeId, $removedEmployeeUserAccountId, $removedEmployeeUserSubAccountType);

        $title = $this->getTitleFromPlanId($planId);

        $numberOfPeopleInPlan = $this->getTotalNumberOfPlanPeopleFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($removedEmployeeUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($removedEmployeeUserPrimeId, $removedEmployeeUserAccountId, $removedEmployeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $removedByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                if ($currentPlanPeopleId == $planPeopleId) {
                    $contentTitle = "You have been removed from plan titled - '" . $title . "'.";
                    $contentText = $removedByUserName . " has removed you from this plan.";

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $employeeUserId,
                        $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                } else {
                    $contentTitle = $removedEmployeeUserName . " has been removed from plan titled - '" . $title . "'.";
                    $contentText = $removedByUserName . " has removed " . $removedEmployeeUserName .
                        " from the plan. The plan now involves a total of " . $numberOfPeopleInPlan . " people.";

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $employeeUserId,
                        $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                }
            }
        }
    }

    private function notifyAssignUsersStepCompletedByUser($schoolId, $planId, $planStepId, $planPeopleId,
                                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_completed_in_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepCompletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepCompletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepCompletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $planStepTitle = $this->getStepTitleFromPlanStepId($planStepId);
        $planStepNumber = $this->getStepNumberFromPlanStepId($planStepId);

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $planPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepCompletedByUserName . " has completed step number " . $planStepNumber . " titled - '" . $planStepTitle . "'.";
                $contentText = $stepCompletedByUserName . " has completed a step in the plan titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyAssignUsersStepUndoCompletedByUser($schoolId, $planId, $planStepId, $planPeopleId,
                                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_undo_in_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepCompletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepCompletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepCompletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $planStepTitle = $this->getStepTitleFromPlanStepId($planStepId);
        $planStepNumber = $this->getStepNumberFromPlanStepId($planStepId);

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $planPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepCompletedByUserName . " has now marked step number " . $planStepNumber . " titled - '" . $planStepTitle . "' from completed to in-completed.";
                $contentText = $stepCompletedByUserName . " had mistakenly marked a step as completed in the plan titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyPlanUsersNewStepAdded($planId, $stepTitle,
                                                 $stepNumber, $schoolId, $userPrimeId,
                                                 $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_step_added_in_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepAddedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepAddedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromPlanId($planId);

        $createdByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepAddedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $createdByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepAddedByUserName . " has added a new step in the plan. Step number - " . $stepNumber . ", Title - '" . $stepTitle . "'.";
                $contentText = $stepAddedByUserName . " has added a new step in the plan titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyPlanUsersStepDeleted($planId, $stepTitle,
                                                $stepNumber, $schoolId, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_deleted_in_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepDeletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepDeletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromPlanId($planId);

        $createdByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepDeletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $createdByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepDeletedByUserName . " has deleted a step in the plan. Step number - " . $stepNumber . ", Title - '" . $stepTitle . "' has been deleted.";
                $contentText = $stepDeletedByUserName . " has deleted a step in the plan titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyPlanUsersStepChanged($planId, $stepTitle,
                                                $stepNumber, $schoolId, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_changed_in_plan";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepAddedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepAddedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromPlanId($planId);

        $createdByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepAddedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $createdByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepAddedByUserName . " has changed a step in the plan. Step number - " . $stepNumber . ", Title - '" . $stepTitle . "' was changed. Please have a look.";
                $contentText = $stepAddedByUserName . " has changed a step in the plan titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyPlanUsersPlanDeleted($planId,$title, $schoolId, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "plan_deleted";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $planDeletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $planDeletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $createdByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($planDeletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $createdByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $planDeletedByUserName . " has deleted the plan titled - " . $title;
                $contentText = "";

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyPlanUsersPlanChanged($planId,$title, $schoolId, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "plan_changes";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $planChangedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $planChangedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $createdByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($planChangedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $createdByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $planChangedByUserName . " has made some changes to the plan titled - " . $title;
                $contentText = "";

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyPlanUsersPlanClosed($planId,$schoolId, $userPrimeId,
                                               $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();
        $plan = new plan();

        $typeId = "plan_closed";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $planClosedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $planClosedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $createdByPlanPeopleId = $this->getCreatedByPlanPeopleIdFromPlanId($planId);

        $messageHasImage = 0;
        $messageImageLink = "";

        $title = $plan->getTitleFromPlanId($planId);
        $description = $plan->getDescriptionFromPlanId($planId);

        if ($planClosedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfPlansPeople = "select plan_people_id, employee_id from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId;";
        $resultListOfPlansPeople = mysqli_query($this->con, $queryListOfPlansPeople);
        while ($row = mysqli_fetch_array($resultListOfPlansPeople)) {
            $currentPlanPeopleId = $row['plan_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentPlanPeopleId == $createdByPlanPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $planClosedByUserName . " has closed the plan titled - " . $title;
                $contentText = "Description - ".$description;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }
    
    private function notifyPlanUsersPlanChatMessage($schoolId, $planId, $planPeopleId,
                                                    $messageType, $message, $lastMessage,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $employees = new employees();

        $typeId = "new_plan_message";

        $userIsPrime = true;

        $activitySubTag = "plan_id_" . $planId;
        $title = $this->getTitleFromPlanId($planId);
        $contentTitle = $title . " - New message";
        $contentText = $lastMessage;
        if (strcasecmp($messageType, 'image') == 0) {
            $messageHasImage = 1;
            $messageImageLink = $message;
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
        $isDeleted = 0;
        $muteByUser = 0;
        $queryListOfChatUsers = "select plan_people_id, employee_id, is_deleted, mute_by_user from plan_people 
        where is_deleted = $isDeleted and plan_id = $planId
        and mute_by_user = $muteByUser order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $isDeleted = $row['is_deleted'];
            $muteByUser = $row['mute_by_user'];
            if ($isDeleted > 0) {
                /*Do nothing*/
            } else {
                if ($muteByUser > 0) {
                    /*Do nothing*/
                } else {
                    $currentPlanPeopleId = $row['plan_people_id'];
                    if ($planPeopleId == $currentPlanPeopleId) {
                        /*Do nothing */
                    } else {
                        $employeeId = $row['employee_id'];
                        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                        $employeeUserActivitySubTag = $user->getActivitySubTagFromUserId($employeeUserId);

                        if ($user->isUserOnline($employeeUserId)) {
                            if (strcasecmp($employeeUserActivitySubTag, $activitySubTag) == 0) {
                                /*Do nothing*/
                            } else {
                                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageHasImage, $messageImageLink, $employeeUserId,
                                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                                    $employeeUserSubAccountType);
                            }
                        } else {
                            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageHasImage, $messageImageLink, $employeeUserId,
                                $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                                $employeeUserSubAccountType);
                        }
                    }
                }
            }
        }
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
        $largeIconAbb = "Pl";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "plan";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";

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
            $largeIconAbb = "Pl";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "plan";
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

    public function getIndividualPlan($planId, $userPrimeId,
                                      $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualPlan = "select has_image, image_link, abb, is_deleted,
            title, description, has_steps, is_expired, is_live,is_closed,
            start_date, expiry_date, is_expired, created_by_plan_people_id, 
            date_created, date_modified from plan where plan_id = $planId limit 1;";
            $responseIndividualPlan = array();
            $user = new user();
            $plan = new plan();
            $employees = new employees();

            $resultIndividualPlan = mysqli_query($this->con, $queryIndividualPlan);
            while ($row = mysqli_fetch_array($resultIndividualPlan)) {
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $isDeleted = $row['is_deleted'];
                $title = $row['title'];
                $description = $row['description'];
                $abb = $row['abb'];
                $isExpired = $row['is_expired'];
                $isLive = $row['is_live'];
                $isClosed = $row['is_closed'];
                $hasSteps = $row['has_steps'];

                $startDate = $row['start_date'];
                $expiryDate = $row['expiry_date'];

                $createdByPlanPeopleId = $row['created_by_plan_people_id'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                if($hasSteps > 0){
                    $numberOfSteps = $plan->getTotalNumberOfStepsOfPlanFromPlanId($planId);
                    $numberOfCompletedSteps = $plan->getTotalNumberOfCompletedStepsOfPlanFromPlanId($planId);
                    $numberOfPeople = $plan->getTotalNumberOfPlanPeopleFromPlanId($planId);
                }else{
                    $numberOfSteps = 0;
                    $numberOfCompletedSteps = 0;
                    $numberOfPeople = 0;
                }

                $planStartDate = new DateTime($startDate);
                $planStartDate = $planStartDate->format('d-m-Y');

                $planStartTime = new DateTime($startDate);
                $planStartTime = $planStartTime->format('H:i');

                $planExpiryDate = new DateTime($expiryDate);
                $planExpiryDate = $planExpiryDate->format('d-m-Y');

                $planExpiryTime = new DateTime($expiryDate);
                $planExpiryTime = $planExpiryTime->format('H:i');

                $employeeId = $plan->getEmployeeIdFromPlanPeopleId($createdByPlanPeopleId);
                $createdByUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $createdByUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $createdByUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $isCreator = 0;

                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                if($isCreator > 0){
                    $isMute = $plan->getMuteByUserFromPlanPeopleId($createdByPlanPeopleId);
                }else{
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                        $isMute = 0;
                    }elseif (strcasecmp($userAccountType, 'trustee') == 0) {
                        $isMute = 0;
                    }else{
                        $currentEmployeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
                        if($plan->userExistsPlanPeopleNotDeleted($planId,$employeeId)){
                            $currentByPlanPeopleId = $plan->getPlanPeopleIdFromEmployeeId($planId,$currentEmployeeId);
                            $isMute = $plan->getMuteByUserFromPlanPeopleId($currentByPlanPeopleId);
                        }else{
                            $isMute = 0;
                        }
                    }
                }

                $responseIndividualPlan = array(
                    '1' => $planId,
                    '2' => $hasImage,
                    '3' => $imageLink,

                    '4' => $isDeleted,
                    '5' => $title,
                    '6' => $description,
                    '7' => $abb,
                    '8' => $isExpired,

                    '9' => $isLive,
                    'a' => $isClosed,
                    'b' => $hasSteps,
                    'c' => $planStartDate,
                    'd' => $planStartTime,
                    'e' => $planExpiryDate,

                    'f' => $planExpiryTime,
                    'g' => $createdByUserName,
                    'h' => $createdByUserHasImage,
                    'i' => $createdByUserImageLink,
                    'j' => $createdByUserAbb,
                    'k' => $createdByUserSubAccountType,

                    'l' => $isCreator,

                    'm' => $dateCreated,
                    'n' => $dateModified,

                    'o' => $numberOfSteps,
                    'p' => $numberOfCompletedSteps,
                    'q' => $numberOfPeople,
                    'r' => $isMute
                );
            }

            if (isset($responseIndividualPlan)) {
                return $responseIndividualPlan;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPlanPeople($planId)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $employee = new employees();

            $queryListOfPlanPeople = "select plan_people_id, employee_id, is_creator 
            from plan_people where plan_id = $planId and is_deleted = $isDeleted 
            order by date_created asc;";
            $resultListOfPlanPeople = mysqli_query($this->con, $queryListOfPlanPeople);
            $responseListOfPlanPeople = array();
            while ($row = mysqli_fetch_array($resultListOfPlanPeople)) {
                $planPeopleId = $row['plan_people_id'];
                $employeeId = $row['employee_id'];
                $isCreator = $row['is_creator'];
                
                $planUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $planUserAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $planUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                $planUserName = $users->getOfficialUserName($planUserPrimeId, $planUserAccountId, $planUserSubAccountType);
                $planUserHasImage = $users->getOfficialUserHasPic($planUserPrimeId, $planUserAccountId, $planUserSubAccountType);
                if($planUserHasImage > 0){
                    $planUserImageLink = $users->getOfficialUserPic($planUserPrimeId, $planUserAccountId, $planUserSubAccountType);
                    $planUserAbb = "";
                }else{
                    $planUserImageLink = "";
                    $planUserAbb = $users->getOfficialUserAbb($planUserPrimeId, $planUserAccountId, $planUserSubAccountType);
                }


                $userId = $users->getUserIdFromPrimeId($planUserPrimeId);
                $isUserOnline = $users->isUserOnline($userId);
                if ($isUserOnline) {
                    $isUserOnline = 1;
                    $lastSeen = "Online";
                } else {
                    $isUserOnline = 0;
                    $lastSeen = $users->getUserLastSeen($userId);
                    $lastSeen = getTimeAgo($lastSeen);
                }

                $jobTitle = $employee->getJobTitleFromEmployeeUserDetails($planUserAccountId, $planUserSubAccountType);

                $employeeIsPresentTodayText = $employee->getEmployeeIsPresentTodayText($employeeId, $planUserPrimeId,
                    $planUserAccountId, $planUserSubAccountType);

                array_push($responseListOfPlanPeople, array(
                    '1' => $planPeopleId,
                    '2' => $isCreator,
                    '3' => $planUserName,
                    '4' => $planUserHasImage,
                    '5' => $planUserImageLink,
                    '6' => $planUserAbb,
                    '7' => $isUserOnline,
                    '8' => $lastSeen,
                    '9' => $jobTitle,
                    'a' => $employeeIsPresentTodayText,
                    'b' => $planUserPrimeId,
                    'c' => $planUserAccountId,
                    'd' => $planUserSubAccountType
                ));
            }

            if (isset($responseListOfPlanPeople)) {
                return $responseListOfPlanPeople;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPlansActiveFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfPlans = "select plan_id from plan where school_id = $schoolId and 
            is_deleted = 0 and is_closed = 0;";
            $resultListOfPlans = mysqli_query($this->con, $queryListOfPlans);
            while ($row = mysqli_fetch_array($resultListOfPlans)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPlansCompletedTodayFromSchoolId($schoolId)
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
            $queryListOfPlans = "select plan_id from plan where school_id = $schoolId and 
            is_deleted = 0 and date_closed >= '$todayDate' and date_closed < '$tomorrowDate' and is_closed = 1;";
            $resultListOfPlans = mysqli_query($this->con, $queryListOfPlans);
            while ($row = mysqli_fetch_array($resultListOfPlans)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPlansCompletedFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfPlans = "select plan_id from plan where school_id = $schoolId and 
            is_deleted = 0 and is_closed = 1;";
            $resultListOfPlans = mysqli_query($this->con, $queryListOfPlans);
            while ($row = mysqli_fetch_array($resultListOfPlans)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}


