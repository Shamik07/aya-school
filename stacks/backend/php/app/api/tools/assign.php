<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class assign
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'employees.php';
        require_once 'subscription.php';
        require_once 'school.php';
        require_once 'notifications.php';
        require_once 'contacts.php';
        require_once 'attendance.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createAssign($schoolId, $title, $description, $abb, $startDate, $expiryDate,
                                 $hasSteps, $room, $hasImage, $imageLink, 
                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO assign_task (school_id,title,description,abb,has_image,image_link,start_date,
            expiry_date,has_steps,room,is_closed,is_deleted,is_expired,is_live,total_message_count,
            last_message,task_expiry_warning_sent,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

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
            $taskExpiryWarningSent = 0;

            $employee = new employees();
            $assign = new assign();

            $startTime = strtotime($startDate);
            $now = strtotime($dateCreated);

            if ($startTime < $now) {
                $isLive = 1;
            } else {
                $isLive = 0;
            }

            $stmt->bind_param("isssisssisiiiiisiss", $schoolId, $title, $description, $abb, $hasImage, $imageLink, $startDate,
                $expiryDate, $hasSteps, $room, $isClosed, $isDeleted, $isExpired, $isLive, $totalMessageCount,
                $lastMessage, $taskExpiryWarningSent, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $assignTaskId = mysqli_insert_id($this->con);
                $stmt->close();

                $isCreator = 1;
                $muteByUser = 0;
                $messageReadCount = 0;
                $isDeleted = 0;
                $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);

                $stmt = $this->con->prepare("INSERT INTO assign_task_people (assign_task_id,employee_id,mute_by_user,
                is_creator,is_deleted,messages_read_count,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiiiiss", $assignTaskId, $employeeId, $muteByUser,
                    $isCreator, $isDeleted, $messageReadCount, $dateCreated, $dateCreated);
                $stmt->execute();
                $assignTaskPeopleId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("UPDATE assign_task SET created_by_assign_task_people_id = ? 
                WHERE assign_task_id = ?;");
                $stmt->bind_param("ii", $assignTaskPeopleId, $assignTaskId);
                $stmt->execute();
                $stmt->close();

                $message = "Title - " . $title . " Description - " . $description;
                $messageType = "text";

                $assign->createAssignTaskChatMessage($schoolId, $assignTaskId, $assignTaskPeopleId,
                    $employeeId, $message, $messageType);

                return $assignTaskId;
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

    public function updateAssign($assignTaskId, $title, $description,
                                 $abb, $startDate, $expiryDate,
                                 $hasSteps, $hasImage, $imageLink, $isDeleted, $schoolId,
                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
            return false;
        } else {
            if ($this->getIsExpiredFromAssignTaskId($assignTaskId) > 0) {
                return false;
            } else {
                try {
                    $stmt = $this->con->prepare("UPDATE assign_task SET title = ?, description = ?, abb = ?,has_image = ?,
                    image_link = ?,start_date = ?,expiry_date = ?,has_steps = ?,is_deleted = ?,date_modified = ? WHERE assign_task_id= ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("sssisssiisi", $title, $description, $abb, $hasImage, $imageLink, $startDate, $expiryDate, $hasSteps,
                        $isDeleted, $dateModified, $assignTaskId);
                    if ($stmt->execute()) {
                        $stmt->close();
                        if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                            if ($isDeleted > 0) {
                                $this->notifyAssignUsersAssignDeleted($assignTaskId, $title, $schoolId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                            } elseif ($hasSteps > 0) {
                                $this->deleteAllAssignSteps($assignTaskId, $schoolId,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                                $this->notifyAssignUsersAssignChanged($assignTaskId, $title, $schoolId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                            } else {
                                $this->notifyAssignUsersAssignChanged($assignTaskId, $title, $schoolId, $userPrimeId,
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
        }
    }

    public function chatMessageAssign($schoolId, $assignTaskId, $message, $messageType,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
            return false;
        } else {
            if ($this->getIsExpiredFromAssignTaskId($assignTaskId) > 0) {
                return false;
            } else {
                $employee = new employees();
                $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
                if ($this->userExistsAssignTaskPeopleNotDeleted($assignTaskId, $employeeId)) {
                    $assignTaskPeopleId = $this->getNonDeletedAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                    if ($this->createAssignTaskChatMessage($schoolId, $assignTaskId, $assignTaskPeopleId,
                        $employeeId, $message, $messageType)
                    ) {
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

    private function addTotalMessageCountAssignTask($assignTaskId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task SET total_message_count = (total_message_count + 1),last_message = ?,date_modified = ? 
            WHERE assign_task.assign_task_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $assignTaskId);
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

    private function setMessageReadCountAssignTaskPeople($assignTaskPeopleId)
    {
        try {
            $assignTaskId = $this->getAssignTaskIdFromAssignTaskPeopleId($assignTaskPeopleId);
            $totalMessageCount = $this->getTotalMessageCountFromAssignTaskId($assignTaskId);

            $stmt = $this->con->prepare("UPDATE assign_task_people SET messages_read_count = ?,date_modified = ? 
            WHERE assign_task_people.assign_task_people_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $assignTaskPeopleId);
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

    public function userExistsAssignTaskPeople($assignTaskId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assign_task_people_id FROM assign_task_people WHERE assign_task_id = ? AND employee_id = ?;");
            $stmt->bind_param("ii", $assignTaskId, $employeeId);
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

    public function userExistsAssignTaskPeopleNotDeleted($assignTaskId, $employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT assign_task_people_id FROM assign_task_people 
            WHERE assign_task_id = ? AND employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $assignTaskId, $employeeId, $isDeleted);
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

    public function userExistsAssignSubordinates($subEmployeeId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assign_subordinate_id FROM assign_subordinates WHERE employee_id = ? AND sub_employee_id = ?;");
            $stmt->bind_param("ii", $employeeId, $subEmployeeId);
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

    public function userExistsAssignSubordinatesNotDeleted($subEmployeeId, $employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT assign_subordinate_id FROM assign_subordinates WHERE employee_id = ? AND sub_employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $subEmployeeId, $isDeleted);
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

    private function createAssignTaskPeople($assignTaskId, $employeeId)
    {
        $isCreator = 0;
        $muteByUser = 0;
        $isDeleted = 0;
        $messageReadCount = 0;
        $dateCreated = getServerTimeComplete();

        try {
            $stmt = $this->con->prepare("INSERT INTO assign_task_people (assign_task_id,employee_id,mute_by_user,
            is_creator,is_deleted,messages_read_count,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
            $stmt->bind_param("iiiiiiss", $assignTaskId, $employeeId, $muteByUser, $isCreator, $isDeleted,
                $messageReadCount, $dateCreated, $dateCreated);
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

    private function createAssignSubordinate($subEmployeeId, $employeeId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isDeleted = 0;
        $dateCreated = getServerTimeComplete();

        try {
            $stmt = $this->con->prepare("INSERT INTO assign_subordinates (sub_employee_id,employee_id,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
            $stmt->bind_param("iiiiisss", $subEmployeeId, $employeeId, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function listOfUnAssignedEmployees($schoolId,$userPrimeId,
                                              $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $employee = new employees();
            $users = new user();
            $contacts = new contacts();

            $queryListOfSchoolEmployees = "select employee_id,user_prime_id,user_account_id,user_sub_account_type 
            from employees where school_id = $schoolId and is_deleted = $isDeleted;";
            $resultListOfSchoolEmployees = mysqli_query($this->con, $queryListOfSchoolEmployees);
            $responseListOfSchoolEmployees = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolEmployees)) {
                $employeeId = $row['employee_id'];
                $employeeUserPrimeId = $row['user_prime_id'];
                $employeeUserAccountId = $row['user_account_id'];
                $employeeUserSubAccountType = $row['user_sub_account_type'];

                if ($this->getTotalNumberOfEmployeeActiveTasksFromEmployeeId($employeeId) > 0) {
                    /*Do nothing*/
                } else {
                    $userName = $users->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);

                    if($userHasImage > 0){
                        $userImageLink = $users->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId,
                            $employeeUserSubAccountType);
                        $userAbb = "";
                    }else{
                        $userAbb = $users->getOfficialUserAbb($employeeUserPrimeId, $employeeUserAccountId,
                            $employeeUserSubAccountType);
                        $userImageLink = "";
                    }

                    $userId = $users->getUserIdFromPrimeId($employeeUserPrimeId);
                    if ($users->isUserOnline($userId)) {
                        $userIsOnline = 1;
                        $userLastSeen = "";
                    } else {
                        $userIsOnline = 0;
                        $userLastSeen = $users->getUserLastSeen($userId);
                        $userLastSeen = getTimeAgo($userLastSeen);
                    }

                    $employeeIsPresentToday = $employee->getEmployeeIsPresentTodayText($employeeId,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $jobTitle = $employee->getJobTitleFromEmployeeUserDetails($employeeUserAccountId,
                        $employeeUserSubAccountType);

                    if($contacts->contactExists($userPrimeId,
                        $userAccountId, $userSubAccountType,
                        $employeeUserPrimeId,$employeeUserAccountId, $employeeUserSubAccountType)){
                        $contactId = $contacts->getContactIdFromDetails($userPrimeId, $userAccountId, $userSubAccountType,
                            $employeeUserPrimeId,$employeeUserAccountId, $employeeUserSubAccountType);
                        $contactExists = 1;
                    }else{
                        $contactExists = 0;
                        $contactId = 0;
                    }

                    array_push($responseListOfSchoolEmployees, array(
                        '1' => $employeeId,
                        '2' => $userName,
                        '3' => $userAbb,
                        '4' => $userLastSeen,
                        '5' => $employeeUserSubAccountType,
                        '6' => $userHasImage,
                        '7' => $userImageLink,
                        '8' => $userIsOnline,
                        '9' => $employeeIsPresentToday,
                        'a' => $jobTitle,

                        'c' => $contactExists,
                        'd' => $contactId,
                        'e' => $employeeUserPrimeId,
                        'f' => $employeeUserAccountId
                    ));
                }
            }

            if (isset($responseListOfSchoolEmployees)) {
                return $responseListOfSchoolEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllAssign($schoolId)
    {
        /* Who is doing what */
        try {
            $users = new user();
            $employee = new employees();
            $assign = new assign();

            $responseListOfAssign = array();
            $isCreator = 0;

            /*
             * assignState = 0 - Live
             * assignState = 1 - Proposed
             * assignState = 2 - Expired
             * assignState = 3 - Closed
             * */

            /* Task currently live */
            {
                $isDeleted = 0;
                $isLive = 1;
                $queryListOfSchoolLiveAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_live = $isLive;";
                $resultListOfSchoolLiveAssignTask = mysqli_query($this->con, $queryListOfSchoolLiveAssignTask);
                $assignTaskState = 0;
                while ($row = mysqli_fetch_array($resultListOfSchoolLiveAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    $assignTaskTitle = $row['title'];
                    $assignTaskDescription = $row['description'];
                    $assignTaskAbb = $row['abb'];
                    $assignTaskHasImage = $row['has_image'];
                    $assignTaskImageLink = $row['image_link'];
                    $assignTaskStartDate = getTimeAgo($row['start_date']);
                    $assignTaskExpiryDate = getInTime($row['expiry_date']);
                    $assignTaskHasSteps = $row['has_steps'];
                    $assignTaskRoom = $row['room'];
                    $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                    $assignTaskTotalMessageCount = $row['total_message_count'];
                    $assignTaskLastMessage = $row['last_message'];

                    if ($assignTaskHasSteps > 0) {
                        $assignTaskTotalNumberOfSteps = $assign->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        $assignTaskTotalNumberOfCompletedSteps = $assign->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    } else {
                        $assignTaskTotalNumberOfSteps = 0;
                        $assignTaskTotalNumberOfCompletedSteps = 0;
                    }

                    $employeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                    array_push($responseListOfAssign, array(
                        '1' => $assignTaskId,
                        '2' => $assignTaskTitle,
                        '3' => $assignTaskAbb,
                        '4' => $assignTaskHasImage,
                        '5' => $assignTaskImageLink,
                        '6' => $assignTaskStartDate,
                        '7' => $assignTaskExpiryDate,
                        '8' => $assignTaskHasSteps,
                        '9' => $assignTaskTotalNumberOfSteps,
                        'a' => $assignTaskTotalNumberOfCompletedSteps,
                        'b' => $assignTaskRoom,
                        'c' => $assignTaskState,
                        'd' => $assignTaskTotalMessageCount,
                        'e' => $assignTaskLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeopleAssignTask,
                        'k' => $userSubAccountType,
                        'l' => $assignTaskDescription,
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
                $queryListOfSchoolProposedAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed and is_expired = $isExpired;";
                $resultListOfSchoolProposedAssignTask = mysqli_query($this->con, $queryListOfSchoolProposedAssignTask);
                $assignTaskState = 1;

                while ($row = mysqli_fetch_array($resultListOfSchoolProposedAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    $assignTaskTitle = $row['title'];
                    $assignTaskDescription = $row['description'];
                    $assignTaskAbb = $row['abb'];
                    $assignTaskHasImage = $row['has_image'];
                    $assignTaskImageLink = $row['image_link'];
                    $assignTaskStartDate = getTimeAgo($row['start_date']);
                    $assignTaskExpiryDate = getInTime($row['expiry_date']);
                    $assignTaskHasSteps = $row['has_steps'];
                    $assignTaskRoom = $row['room'];
                    $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                    $assignTaskTotalMessageCount = $row['total_message_count'];
                    $assignTaskLastMessage = $row['last_message'];

                    if ($assignTaskHasSteps > 0) {
                        $assignTaskTotalNumberOfSteps = $assign->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        $assignTaskTotalNumberOfCompletedSteps = $assign->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    } else {
                        $assignTaskTotalNumberOfSteps = 0;
                        $assignTaskTotalNumberOfCompletedSteps = 0;
                    }

                    $employeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                    array_push($responseListOfAssign, array(
                        '1' => $assignTaskId,
                        '2' => $assignTaskTitle,
                        '3' => $assignTaskAbb,
                        '4' => $assignTaskHasImage,
                        '5' => $assignTaskImageLink,
                        '6' => $assignTaskStartDate,
                        '7' => $assignTaskExpiryDate,
                        '8' => $assignTaskHasSteps,
                        '9' => $assignTaskTotalNumberOfSteps,
                        'a' => $assignTaskTotalNumberOfCompletedSteps,
                        'b' => $assignTaskRoom,
                        'c' => $assignTaskState,
                        'd' => $assignTaskTotalMessageCount,
                        'e' => $assignTaskLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeopleAssignTask,
                        'k' => $userSubAccountType,
                        'l' => $assignTaskDescription,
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
                $queryListOfSchoolExpiredAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_closed = $isClosed and is_expired = $isExpired and 
                is_live = $isLive;";
                $resultListOfSchoolExpiredAssignTask = mysqli_query($this->con, $queryListOfSchoolExpiredAssignTask);
                $assignTaskState = 2;
                while ($row = mysqli_fetch_array($resultListOfSchoolExpiredAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    $assignTaskTitle = $row['title'];
                    $assignTaskDescription = $row['description'];
                    $assignTaskAbb = $row['abb'];
                    $assignTaskHasImage = $row['has_image'];
                    $assignTaskImageLink = $row['image_link'];
                    $assignTaskStartDate = getTimeAgo($row['start_date']);
                    $assignTaskExpiryDate = getTimeAgo($row['expiry_date']);
                    $assignTaskHasSteps = $row['has_steps'];
                    $assignTaskRoom = $row['room'];
                    $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                    $assignTaskTotalMessageCount = $row['total_message_count'];
                    $assignTaskLastMessage = $row['last_message'];

                    if ($assignTaskHasSteps > 0) {
                        $assignTaskTotalNumberOfSteps = $assign->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        $assignTaskTotalNumberOfCompletedSteps = $assign->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    } else {
                        $assignTaskTotalNumberOfSteps = 0;
                        $assignTaskTotalNumberOfCompletedSteps = 0;
                    }

                    $employeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                    array_push($responseListOfAssign, array(
                        '1' => $assignTaskId,
                        '2' => $assignTaskTitle,
                        '3' => $assignTaskAbb,
                        '4' => $assignTaskHasImage,
                        '5' => $assignTaskImageLink,
                        '6' => $assignTaskStartDate,
                        '7' => $assignTaskExpiryDate,
                        '8' => $assignTaskHasSteps,
                        '9' => $assignTaskTotalNumberOfSteps,
                        'a' => $assignTaskTotalNumberOfCompletedSteps,
                        'b' => $assignTaskRoom,
                        'c' => $assignTaskState,
                        'd' => $assignTaskTotalMessageCount,
                        'e' => $assignTaskLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeopleAssignTask,
                        'k' => $userSubAccountType,
                        'l' => $assignTaskDescription,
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
                $queryListOfSchoolClosedAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed 
                and is_expired = $isExpired;";
                $resultListOfSchoolClosedAssignTask = mysqli_query($this->con, $queryListOfSchoolClosedAssignTask);
                $assignTaskState = 3;
                while ($row = mysqli_fetch_array($resultListOfSchoolClosedAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    $assignTaskTitle = $row['title'];
                    $assignTaskDescription = $row['description'];
                    $assignTaskAbb = $row['abb'];
                    $assignTaskHasImage = $row['has_image'];
                    $assignTaskImageLink = $row['image_link'];
                    $assignTaskStartDate = getTimeAgo($row['start_date']);
                    $assignTaskExpiryDate = getTimeAgo($row['expiry_date']);
                    $assignTaskHasSteps = $row['has_steps'];
                    $assignTaskRoom = $row['room'];
                    $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                    $assignTaskTotalMessageCount = $row['total_message_count'];
                    $assignTaskLastMessage = $row['last_message'];

                    if ($assignTaskHasSteps > 0) {
                        $assignTaskTotalNumberOfSteps = $assign->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        $assignTaskTotalNumberOfCompletedSteps = $assign->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    } else {
                        $assignTaskTotalNumberOfSteps = 0;
                        $assignTaskTotalNumberOfCompletedSteps = 0;
                    }

                    $employeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                    $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                    array_push($responseListOfAssign, array(
                        '1' => $assignTaskId,
                        '2' => $assignTaskTitle,
                        '3' => $assignTaskAbb,
                        '4' => $assignTaskHasImage,
                        '5' => $assignTaskImageLink,
                        '6' => $assignTaskStartDate,
                        '7' => $assignTaskExpiryDate,
                        '8' => $assignTaskHasSteps,
                        '9' => $assignTaskTotalNumberOfSteps,
                        'a' => $assignTaskTotalNumberOfCompletedSteps,
                        'b' => $assignTaskRoom,
                        'c' => $assignTaskState,
                        'd' => $assignTaskTotalMessageCount,
                        'e' => $assignTaskLastMessage,
                        'f' => $userName,
                        'g' => $userHasImage,
                        'h' => $userImageLink,
                        'i' => $userAbb,
                        'j' => $numberOfPeopleAssignTask,
                        'k' => $userSubAccountType,
                        'l' => $assignTaskDescription,
                        'm' => $isCreator,
                        'n' => 0
                    ));
                }
            }

            if (isset($responseListOfAssign)) {
                return $responseListOfAssign;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId)
    {
        $isDeleted = 0;
        $numberOfSteps = 0;
        $queryListOfTotalStepsAssignTask = "select assign_step_id from assign_steps 
        where assign_task_id = $assignTaskId and is_deleted = $isDeleted;";
        $resultListOfTotalStepsAssignTask = mysqli_query($this->con, $queryListOfTotalStepsAssignTask);
        while ($row = mysqli_fetch_array($resultListOfTotalStepsAssignTask)) {
            $numberOfSteps++;
        }
        return $numberOfSteps;
    }

    public
    function getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId)
    {
        $isDeleted = 0;
        $isStepCompleted = 1;
        $numberOfCompletedSteps = 0;
        $queryListOfCompletedStepsAssignTask = "select assign_step_id from assign_steps 
        where assign_task_id = $assignTaskId and is_deleted = $isDeleted and is_step_completed = $isStepCompleted;";
        $resultListOfCompletedStepsAssignTask = mysqli_query($this->con, $queryListOfCompletedStepsAssignTask);
        while ($row = mysqli_fetch_array($resultListOfCompletedStepsAssignTask)) {
            $numberOfCompletedSteps++;
        }
        return $numberOfCompletedSteps;
    }

    public
    function getTotalNumberOfUnfinishedStepsOfAssignTaskFromAssignTaskId($assignTaskId)
    {
        $isDeleted = 0;
        $isStepCompleted = 0;
        $numberOfUnfinishedSteps = 0;
        $queryListOfUnfinishedStepsAssignTask = "select assign_step_id from assign_steps 
        where assign_task_id = $assignTaskId and is_deleted = $isDeleted and is_step_completed = $isStepCompleted;";
        $resultListOfUnfinishedStepsAssignTask = mysqli_query($this->con, $queryListOfUnfinishedStepsAssignTask);
        while ($row = mysqli_fetch_array($resultListOfUnfinishedStepsAssignTask)) {
            $numberOfUnfinishedSteps++;
        }
        return $numberOfUnfinishedSteps;
    }

    public
    function getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId)
    {
        $isDeleted = 0;
        $numberOfPeople = 0;
        $queryListOfPeopleAssignTask = "select assign_task_people_id from assign_task_people 
        where assign_task_id = $assignTaskId and is_deleted = $isDeleted;";
        $resultListOfPeopleAssignTask = mysqli_query($this->con, $queryListOfPeopleAssignTask);
        while ($row = mysqli_fetch_array($resultListOfPeopleAssignTask)) {
            $numberOfPeople++;
        }
        return $numberOfPeople;
    }

    public
    function getTotalNumberOfEmployeeActiveTasksFromEmployeeId($employeeId)
    {
        $isDeleted = 0;
        $numberOfActiveTasks = 0;
        $queryListOfPeopleAssignTask = "select assign_task_id from assign_task_people 
        where employee_id = $employeeId and is_deleted = $isDeleted;";
        $resultListOfPeopleAssignTask = mysqli_query($this->con, $queryListOfPeopleAssignTask);
        while ($row = mysqli_fetch_array($resultListOfPeopleAssignTask)) {
            $assignTaskId = $row['assign_task_id'];
            if ($this->getIsClosedFromAssignTaskId($assignTaskId) < 1) {
                $numberOfActiveTasks++;
            }
        }
        return $numberOfActiveTasks;
    }

    public
    function listOfMyAssign($schoolId, $employeeId)
    {
        try {
            $users = new user();
            $employee = new employees();
            $assign = new assign();

            $responseListOfAssign = array();

            /*
             * assignState = 0 - Live
             * assignState = 1 - Proposed
             * assignState = 2 - Expired
             * assignState = 3 - Closed
             * */

            /* Task currently live */
            {
                $isDeleted = 0;
                $isLive = 1;
                $queryListOfSchoolLiveAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_live = $isLive;";
                $resultListOfSchoolLiveAssignTask = mysqli_query($this->con, $queryListOfSchoolLiveAssignTask);
                $assignTaskState = 0;
                while ($row = mysqli_fetch_array($resultListOfSchoolLiveAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    if($assign->userExistsAssignTaskPeopleNotDeleted($assignTaskId,$employeeId)){
                        $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                        $assignTaskTitle = $row['title'];
                        $assignTaskDescription = $row['description'];
                        $assignTaskAbb = $row['abb'];
                        $assignTaskHasImage = $row['has_image'];
                        $assignTaskImageLink = $row['image_link'];
                        $assignTaskStartDate = getTimeAgo($row['start_date']);
                        $assignTaskExpiryDate = getInTime($row['expiry_date']);
                        $assignTaskHasSteps = $row['has_steps'];
                        $assignTaskRoom = $row['room'];

                        $assignTaskTotalMessageCount = $row['total_message_count'];
                        $assignTaskLastMessage = $row['last_message'];

                        $assignTaskEmployeeId = $assign->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        if($employeeId == $assignTaskEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";
                            $messageReadCount = $assign->getMessageReadCountFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);

                            $messageUnReadCount = $assignTaskTotalMessageCount - $messageReadCount;

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        }else{
                            $isCreator = 0;
                            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($assignTaskEmployeeId);
                            $userAccountId = $employee->getUserAccountIdFromEmployeeId($assignTaskEmployeeId);
                            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($assignTaskEmployeeId);
                            $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                            $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                            $assignTaskPeopleId = $assign->getAssignTaskPeopleIdFromEmployeeId($assignTaskId,$employeeId);
                            $messageReadCount = $assign->getMessageReadCountFromAssignTaskPeopleId($assignTaskPeopleId);

                            $messageUnReadCount = $assignTaskTotalMessageCount - $messageReadCount;

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskPeopleId);
                        }

                        if ($assignTaskHasSteps > 0) {
                            $assignTaskTotalNumberOfSteps = $this->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                            $assignTaskTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        } else {
                            $assignTaskTotalNumberOfSteps = 0;
                            $assignTaskTotalNumberOfCompletedSteps = 0;
                        }

                        $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                        array_push($responseListOfAssign, array(
                            '1' => $assignTaskId,
                            '2' => $assignTaskTitle,
                            '3' => $assignTaskAbb,
                            '4' => $assignTaskHasImage,
                            '5' => $assignTaskImageLink,
                            '6' => $assignTaskStartDate,
                            '7' => $assignTaskExpiryDate,
                            '8' => $assignTaskHasSteps,
                            '9' => $assignTaskTotalNumberOfSteps,
                            'a' => $assignTaskTotalNumberOfCompletedSteps,
                            'b' => $assignTaskRoom,
                            'c' => $assignTaskState,
                            'd' => $messageUnReadCount,
                            'e' => $assignTaskLastMessage,
                            'f' => $userName,
                            'g' => $userHasImage,
                            'h' => $userImageLink,
                            'i' => $userAbb,
                            'j' => $numberOfPeopleAssignTask,
                            'k' => $userSubAccountType,
                            'l' => $assignTaskDescription,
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
                $queryListOfSchoolProposedAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_live = $isLive and is_closed = $isClosed 
                and is_expired = $isExpired;";
                $resultListOfSchoolProposedAssignTask = mysqli_query($this->con, $queryListOfSchoolProposedAssignTask);
                $assignTaskState = 1;
                while ($row = mysqli_fetch_array($resultListOfSchoolProposedAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    if($assign->userExistsAssignTaskPeopleNotDeleted($assignTaskId,$employeeId)){
                        $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                        $assignTaskTitle = $row['title'];
                        $assignTaskDescription = $row['description'];
                        $assignTaskAbb = $row['abb'];
                        $assignTaskHasImage = $row['has_image'];
                        $assignTaskImageLink = $row['image_link'];
                        $assignTaskStartDate = getTimeAgo($row['start_date']);
                        $assignTaskExpiryDate = getInTime($row['expiry_date']);
                        $assignTaskHasSteps = $row['has_steps'];
                        $assignTaskRoom = $row['room'];

                        $assignTaskLastMessage = $row['last_message'];

                        $assignTaskEmployeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        if($employeeId == $assignTaskEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);

                            if ($assignTaskHasSteps > 0) {
                                $assignTaskTotalNumberOfSteps = $this->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                                $assignTaskTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                            } else {
                                $assignTaskTotalNumberOfSteps = 0;
                                $assignTaskTotalNumberOfCompletedSteps = 0;
                            }

                            $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                            array_push($responseListOfAssign, array(
                                '1' => $assignTaskId,
                                '2' => $assignTaskTitle,
                                '3' => $assignTaskAbb,
                                '4' => $assignTaskHasImage,
                                '5' => $assignTaskImageLink,
                                '6' => $assignTaskStartDate,
                                '7' => $assignTaskExpiryDate,
                                '8' => $assignTaskHasSteps,
                                '9' => $assignTaskTotalNumberOfSteps,
                                'a' => $assignTaskTotalNumberOfCompletedSteps,
                                'b' => $assignTaskRoom,
                                'c' => $assignTaskState,
                                'd' => 0,
                                'e' => $assignTaskLastMessage,
                                'f' => $userName,
                                'g' => $userHasImage,
                                'h' => $userImageLink,
                                'i' => $userAbb,
                                'j' => $numberOfPeopleAssignTask,
                                'k' => $userSubAccountType,
                                'l' => $assignTaskDescription,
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
                $queryListOfSchoolExpiredAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_closed = $isClosed and is_expired = $isExpired and 
                is_live = $isLive;";
                $resultListOfSchoolExpiredAssignTask = mysqli_query($this->con, $queryListOfSchoolExpiredAssignTask);
                $assignTaskState = 2;
                while ($row = mysqli_fetch_array($resultListOfSchoolExpiredAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    if($assign->userExistsAssignTaskPeopleNotDeleted($assignTaskId,$employeeId)){
                        $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                        $assignTaskTitle = $row['title'];
                        $assignTaskDescription = $row['description'];
                        $assignTaskAbb = $row['abb'];
                        $assignTaskHasImage = $row['has_image'];
                        $assignTaskImageLink = $row['image_link'];
                        $assignTaskStartDate = getTimeAgo($row['start_date']);
                        $assignTaskExpiryDate = getTimeAgo($row['expiry_date']);
                        $assignTaskHasSteps = $row['has_steps'];
                        $assignTaskRoom = $row['room'];

                        $assignTaskTotalMessageCount = $row['total_message_count'];
                        $assignTaskLastMessage = $row['last_message'];

                        $assignTaskEmployeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        if($employeeId == $assignTaskEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";
                            $messageReadCount = $assign->getMessageReadCountFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);

                            $messageUnReadCount = $assignTaskTotalMessageCount - $messageReadCount;

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        }else{
                            $isCreator = 0;
                            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($assignTaskEmployeeId);
                            $userAccountId = $employee->getUserAccountIdFromEmployeeId($assignTaskEmployeeId);
                            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($assignTaskEmployeeId);
                            $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                            $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                            $assignTaskPeopleId = $assign->getAssignTaskPeopleIdFromEmployeeId($assignTaskId,$employeeId);
                            $messageReadCount = $assign->getMessageReadCountFromAssignTaskPeopleId($assignTaskPeopleId);

                            $messageUnReadCount = $assignTaskTotalMessageCount - $messageReadCount;

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskPeopleId);
                        }

                        if ($assignTaskHasSteps > 0) {
                            $assignTaskTotalNumberOfSteps = $this->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                            $assignTaskTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        } else {
                            $assignTaskTotalNumberOfSteps = 0;
                            $assignTaskTotalNumberOfCompletedSteps = 0;
                        }

                        $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                        array_push($responseListOfAssign, array(
                            '1' => $assignTaskId,
                            '2' => $assignTaskTitle,
                            '3' => $assignTaskAbb,
                            '4' => $assignTaskHasImage,
                            '5' => $assignTaskImageLink,
                            '6' => $assignTaskStartDate,
                            '7' => $assignTaskExpiryDate,
                            '8' => $assignTaskHasSteps,
                            '9' => $assignTaskTotalNumberOfSteps,
                            'a' => $assignTaskTotalNumberOfCompletedSteps,
                            'b' => $assignTaskRoom,
                            'c' => $assignTaskState,
                            'd' => $messageUnReadCount,
                            'e' => $assignTaskLastMessage,
                            'f' => $userName,
                            'g' => $userHasImage,
                            'h' => $userImageLink,
                            'i' => $userAbb,
                            'j' => $numberOfPeopleAssignTask,
                            'k' => $userSubAccountType,
                            'l' => $assignTaskDescription,
                            'm' => $isCreator,
                            'n' => $isMute
                        ));
                    }
                }
            }

            /* Closed tasks */
            {
                $isDeleted = 0;
                $isClosed = 1;
                $queryListOfSchoolClosedAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted and is_closed = $isClosed;";
                $resultListOfSchoolClosedAssignTask = mysqli_query($this->con, $queryListOfSchoolClosedAssignTask);
                $assignTaskState = 3;
                while ($row = mysqli_fetch_array($resultListOfSchoolClosedAssignTask)) {
                    $assignTaskId = $row['assign_task_id'];
                    if($assign->userExistsAssignTaskPeopleNotDeleted($assignTaskId,$employeeId)){
                        $assignTaskCreatedByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                        $assignTaskTitle = $row['title'];
                        $assignTaskDescription = $row['description'];
                        $assignTaskAbb = $row['abb'];
                        $assignTaskHasImage = $row['has_image'];
                        $assignTaskImageLink = $row['image_link'];
                        $assignTaskStartDate = getTimeAgo($row['start_date']);
                        $assignTaskExpiryDate = getTimeAgo($row['expiry_date']);
                        $assignTaskHasSteps = $row['has_steps'];
                        $assignTaskRoom = $row['room'];

                        $assignTaskTotalMessageCount = $row['total_message_count'];
                        $assignTaskLastMessage = $row['last_message'];

                        $assignTaskEmployeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        if($employeeId == $assignTaskEmployeeId){
                            $isCreator = 1;
                            $userName = "";
                            $userHasImage = 0;
                            $userImageLink = "";
                            $userAbb = "";
                            $userSubAccountType = "";
                            $messageReadCount = $assign->getMessageReadCountFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);

                            $messageUnReadCount = $assignTaskTotalMessageCount - $messageReadCount;

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                        }else{
                            $isCreator = 0;
                            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($assignTaskEmployeeId);
                            $userAccountId = $employee->getUserAccountIdFromEmployeeId($assignTaskEmployeeId);
                            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($assignTaskEmployeeId);
                            $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                            $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                            $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                            $assignTaskPeopleId = $assign->getAssignTaskPeopleIdFromEmployeeId($assignTaskId,$employeeId);
                            $messageReadCount = $assign->getMessageReadCountFromAssignTaskPeopleId($assignTaskPeopleId);

                            $messageUnReadCount = $assignTaskTotalMessageCount - $messageReadCount;

                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($assignTaskPeopleId);
                        }

                        if ($assignTaskHasSteps > 0) {
                            $assignTaskTotalNumberOfSteps = $this->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                            $assignTaskTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                        } else {
                            $assignTaskTotalNumberOfSteps = 0;
                            $assignTaskTotalNumberOfCompletedSteps = 0;
                        }

                        $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                        array_push($responseListOfAssign, array(
                            '1' => $assignTaskId,
                            '2' => $assignTaskTitle,
                            '3' => $assignTaskAbb,
                            '4' => $assignTaskHasImage,
                            '5' => $assignTaskImageLink,
                            '6' => $assignTaskStartDate,
                            '7' => $assignTaskExpiryDate,
                            '8' => $assignTaskHasSteps,
                            '9' => $assignTaskTotalNumberOfSteps,
                            'a' => $assignTaskTotalNumberOfCompletedSteps,
                            'b' => $assignTaskRoom,
                            'c' => $assignTaskState,
                            'd' => $messageUnReadCount,
                            'e' => $assignTaskLastMessage,
                            'f' => $userName,
                            'g' => $userHasImage,
                            'h' => $userImageLink,
                            'i' => $userAbb,
                            'j' => $numberOfPeopleAssignTask,
                            'k' => $userSubAccountType,
                            'l' => $assignTaskDescription,
                            'm' => $isCreator,
                            'n' => $isMute
                        ));
                    }
                }
            }

            if (isset($responseListOfAssign)) {
                return $responseListOfAssign;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function listOfStepsAssign($assignTaskId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $employee = new employees();
            $assign = new assign();

            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            $isCreator = $this->isAssignTaskCreator($assignTaskId, $employeeId);

            $queryListOfStepsAssign = "select assign_step_id, step_number, step_title,
            is_step_completed, date_created, date_completed, completed_by_assign_task_people_id
            from assign_steps where assign_task_id = $assignTaskId 
            and is_deleted = $isDeleted order by step_number asc;";
            $resultListOfStepsAssign = mysqli_query($this->con, $queryListOfStepsAssign);
            $responseListOfStepsAssign = array();
            while ($row = mysqli_fetch_array($resultListOfStepsAssign)) {
                $assignStepId = $row['assign_step_id'];
                $stepNumber = $row['step_number'];
                $stepTitle = $row['step_title'];
                $isStepCompleted = $row['is_step_completed'];
                $dateCreated = $row['date_created'];
                $dateCompleted = $row['date_completed'];
                $completedByAssignTaskPeopleId = $row['completed_by_assign_task_people_id'];

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');

                if ($isStepCompleted > 0) {
                    $completedByEmployeeId = $assign->getEmployeeIdFromAssignTaskPeopleId($completedByAssignTaskPeopleId);
                    $completedByUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($completedByEmployeeId);
                    $completedByUserAccountId = $employee->getUserAccountIdFromEmployeeId($completedByEmployeeId);
                    $completedByUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($completedByEmployeeId);
                    $completedByUserName = $users->getOfficialUserName($completedByUserPrimeId, $completedByUserAccountId,
                        $completedByUserSubAccountType);
                    $completedByUserHasImage = $users->getOfficialUserHasPic($completedByUserPrimeId, $completedByUserAccountId,
                        $completedByUserSubAccountType);
                    $completedByUserImageLink = $users->getOfficialUserPic($completedByUserPrimeId, $completedByUserAccountId,
                        $completedByUserSubAccountType);
                    $completedByUserAbb = $users->getOfficialUserAbb($completedByUserPrimeId, $completedByUserAccountId,
                        $completedByUserSubAccountType);

                    $dateCompleted = new DateTime($dateCompleted);
                    $dateCompleted = $dateCompleted->format('g i a, jS F l');
                    $dateCompletedTag = getTimeAgo($dateCompleted);
                } else {
                    $dateCompleted = "";
                    $completedByUserPrimeId = 0;
                    $completedByUserAccountId = 0;
                    $completedByUserSubAccountType = "";
                    $completedByUserName = "";
                    $completedByUserHasImage = 0;
                    $completedByUserImageLink = "";
                    $completedByUserAbb = "";
                    $dateCompletedTag = "";
                }

                $createdByUserPrimeId = 0;
                $createdByUserAccountId = 0;
                $createdByUserSubAccountType = "";
                $dateCreatedTag = "";
                $createdByUserName = "";
                $createdByUserHasImage = 0;
                $createdByUserImageLink = "";
                $createdByUserAbb = "";

                array_push($responseListOfStepsAssign, array(
                    '1' => $assignStepId,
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

            if (isset($responseListOfStepsAssign)) {
                return $responseListOfStepsAssign;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function listOfSubordinates($employeeId)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $employee = new employees();

            $queryListOfSubordinates = "select sub_employee_id,assign_subordinate_id from assign_subordinates 
            where employee_id = $employeeId and is_deleted = $isDeleted;";
            $resultListOfSubordinates = mysqli_query($this->con, $queryListOfSubordinates);
            $responseListOfSubordinates = array();
            while ($row = mysqli_fetch_array($resultListOfSubordinates)) {
                $assignSubordinateId = $row['assign_subordinate_id'];
                $subEmployeeId = $row['sub_employee_id'];
                $subEmployeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($subEmployeeId);
                $subEmployeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($subEmployeeId);
                $subEmployeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
                $subEmployeeUserName = $users->getOfficialUserName($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserHasImage = $users->getOfficialUserHasPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserImageLink = $users->getOfficialUserPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserAbb = $users->getOfficialUserAbb($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserId = $users->getUserIdFromPrimeId($subEmployeeUserPrimeId);
                if ($users->isUserOnline($subEmployeeUserId)) {
                    $subEmployeeUserIsOnline = 1;
                } else {
                    $subEmployeeUserIsOnline = 0;
                }
                $subEmployeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeIsPresentTodayText = $employee->getEmployeeIsPresentTodayText($subEmployeeId, $subEmployeeUserPrimeId,
                    $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);

                array_push($responseListOfSubordinates, array(
                    '1' => $assignSubordinateId,
                    '2' => $subEmployeeUserName,
                    '3' => $subEmployeeJobTitle,
                    '4' => $subEmployeeUserHasImage,
                    '5' => $subEmployeeUserImageLink,
                    '6' => $subEmployeeUserAbb,
                    '7' => $subEmployeeUserSubAccountType,
                    '8' => $subEmployeeUserIsOnline,
                    '9' => $subEmployeeIsPresentTodayText
                ));
            }

            if (isset($responseListOfSubordinates)) {
                return $responseListOfSubordinates;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function listOfPeopleOfAssign($assignTaskId)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $employee = new employees();

            $responseListOfAssignTaskPeople = array();
            $queryListOfAssignTaskPeople = "select assign_task_people_id, employee_id, 
            is_creator from assign_task_people where assign_task_id = $assignTaskId 
            and is_deleted = $isDeleted;";
            $resultListOfAssignTaskPeople = mysqli_query($this->con, $queryListOfAssignTaskPeople);
            while ($row = mysqli_fetch_array($resultListOfAssignTaskPeople)) {
                $assignTaskPeopleId = $row['assign_task_people_id'];
                $employeeId = $row['employee_id'];
                $isCreator = $row['is_creator'];
                $assignTaskUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $assignTaskUserAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $assignTaskUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                $assignTaskUserName = $users->getOfficialUserName($assignTaskUserPrimeId, $assignTaskUserAccountId, $assignTaskUserSubAccountType);
                $assignTaskUserHasImage = $users->getOfficialUserHasPic($assignTaskUserPrimeId, $assignTaskUserAccountId, $assignTaskUserSubAccountType);
                if ($assignTaskUserHasImage > 0) {
                    $assignTaskUserImageLink = $users->getOfficialUserPic($assignTaskUserPrimeId, $assignTaskUserAccountId, $assignTaskUserSubAccountType);
                    $assignTaskUserAbb = "";
                } else {
                    $assignTaskUserImageLink = "";
                    $assignTaskUserAbb = $users->getOfficialUserAbb($assignTaskUserPrimeId, $assignTaskUserAccountId, $assignTaskUserSubAccountType);
                }


                $userId = $users->getUserIdFromPrimeId($assignTaskUserPrimeId);
                $isUserOnline = $users->isUserOnline($userId);
                if ($isUserOnline) {
                    $isUserOnline = 1;
                    $lastSeen = "Online";
                } else {
                    $isUserOnline = 0;
                    $lastSeen = $users->getUserLastSeen($userId);
                    $lastSeen = getTimeAgo($lastSeen);
                }

                $jobTitle = $employee->getJobTitleFromEmployeeUserDetails($assignTaskUserAccountId, $assignTaskUserSubAccountType);

                $employeeIsPresentTodayText = $employee->getEmployeeIsPresentTodayText($employeeId, $assignTaskUserPrimeId,
                    $assignTaskUserAccountId, $assignTaskUserSubAccountType);

                /*$currentUserIsCreator = 0;
                if ($assignTaskUserPrimeId == $userPrimeId) {
                    if ($assignTaskUserAccountId == $userAccountId) {
                        if ($assignTaskUserSubAccountType == $userSubAccountType) {
                            $currentUserIsCreator = 0;
                        }
                    }
                }*/

                array_push($responseListOfAssignTaskPeople, array(
                    '1' => $assignTaskPeopleId,
                    '2' => $isCreator,
                    '3' => $assignTaskUserName,
                    '4' => $assignTaskUserHasImage,
                    '5' => $assignTaskUserImageLink,
                    '6' => $assignTaskUserAbb,
                    '7' => $isUserOnline,
                    '8' => $lastSeen,
                    '9' => $jobTitle,
                    'a' => $employeeIsPresentTodayText,
                    'b' => $assignTaskUserPrimeId,
                    'c' => $assignTaskUserAccountId,
                    'd' => $assignTaskUserSubAccountType
                ));
            }

            if (isset($responseListOfAssignTaskPeople)) {
                return $responseListOfAssignTaskPeople;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function addSubordinateToAssign($schoolId, $assignTaskId, $employeeId,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
            return false;
        } else {
            if ($this->getIsExpiredFromAssignTaskId($assignTaskId) > 0) {
                return false;
            } else {
                if ($this->userExistsAssignTaskPeople($assignTaskId, $employeeId)) {
                    $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                    $isDeleted = 0;
                    if ($this->setIsDeletedFromAssignTaskPeopleId($assignTaskPeopleId, $isDeleted)) {
                        if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                            $this->notifyAssignUsersNewUserAdded($schoolId, $assignTaskId, $assignTaskPeopleId,
                                $employeeId, $userPrimeId, $userAccountId, $userSubAccountType);
                        }
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    if ($this->createAssignTaskPeople($assignTaskId, $employeeId)) {
                        $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                        if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                            $this->notifyAssignUsersNewUserAdded($schoolId, $assignTaskId, $assignTaskPeopleId,
                                $employeeId, $userPrimeId, $userAccountId, $userSubAccountType);
                        }
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public
    function removeSubordinateOfAssign($schoolId, $assignTaskPeopleId,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $assignTaskId = $this->getAssignTaskIdFromAssignTaskPeopleId($assignTaskPeopleId);
        if ($employees->userExistsNonDeletedInEmployeeFromUserDetails($userPrimeId, $userAccountId, $userSubAccountType)) {
            $employeeId = $employees->getNonDeletedEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->userExistsAssignTaskPeople($assignTaskId, $employeeId)) {
                $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);
                $thisAssignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                if ($thisAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                    if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
                        return false;
                    } else {
                        if ($this->getIsExpiredFromAssignTaskId($assignTaskId) > 0) {
                            return false;
                        } else {
                            $isDeleted = 1;
                            if ($this->setIsDeletedFromAssignTaskPeopleId($assignTaskPeopleId, $isDeleted)) {
                                if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                                    $this->notifyAssignUsersUserRemoved($schoolId, $assignTaskId, $assignTaskPeopleId,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }
                                return true;
                            } else {
                                return false;
                            }
                        }
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public
    function addSubordinate($schoolId, $subEmployeeId, $employeeId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->userExistsAssignSubordinates($subEmployeeId, $employeeId)) {
            $assignSubordinateId = $this->getAssignSubordinateIdFromSubEmployeeId($subEmployeeId, $employeeId);
            $isDeleted = 0;
            if ($this->setIsDeletedFromAssignSubordinateId($assignSubordinateId, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $this->notifyNewSubordinateAddition($schoolId, $subEmployeeId, $employeeId);
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->createAssignSubordinate($subEmployeeId, $employeeId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $this->notifyNewSubordinateAddition($schoolId, $subEmployeeId, $employeeId);
                return true;
            } else {
                return false;
            }
        }
    }

    public
    function deleteSubordinate($schoolId, $assignSubordinateId, $userPrimeId,
                               $userAccountId, $userSubAccountType)
    {
        $isDeleted = 1;
        if ($this->setIsDeletedFromAssignSubordinateId($assignSubordinateId, $isDeleted,
            $userPrimeId, $userAccountId, $userSubAccountType)) {
            $this->notifyAssignSubordinatesUserRemoved($schoolId, $assignSubordinateId);
            return true;
        } else {
            return false;
        }
    }

    public
    function closeAssign($schoolId, $assignTaskId, $userPrimeId,
                         $userAccountId, $userSubAccountType)
    {
        if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
            return false;
        } else {
            $employee = new employees();
            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->isAssignTaskCreator($assignTaskId, $employeeId) > 0) {
                $isClosed = 1;
                if ($this->setIsClosedFromAssignTaskId($assignTaskId, $isClosed)) {
                    $this->setTaskExpiryWarningSentFromAssignTaskId($assignTaskId, $isClosed);
                    $this->notifyAssignUsersAssignClosed($assignTaskId, $schoolId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                    $isLive = 0;
                    $isExpired = 1;
                    $this->setIsLiveFromAssignTaskId($assignTaskId, $isLive);
                    $this->setIsExpiredFromAssignTaskId($assignTaskId, $isExpired);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public
    function completeAssignStep($schoolId, $assignStepId, $assignTaskId,
                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
        if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
            return false;
        } else {
            if ($this->getIsDeletedFromAssignTaskPeopleId($assignTaskPeopleId) > 0) {
                return false;
            } else {
                if ($this->getIsStepDeletedFromAssignStepId($assignStepId) > 0) {
                    return false;
                } else {
                    if ($this->getIsStepCompletedFromAssignStepId($assignStepId) > 0) {
                        return false;
                    } else {
                        if ($this->setStepCompletedByAssignTaskPeopleIdFromAssignTaskId($assignStepId, $assignTaskPeopleId)) {
                            $isStepCompleted = 1;
                            if ($this->setIsStepCompletedFromAssignTaskId($assignStepId, $isStepCompleted)) {
                                $this->notifyAssignUsersStepCompletedByUser($schoolId, $assignTaskId, $assignStepId, $assignTaskPeopleId,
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
    }

    public
    function undoCompleteAssignStepId($schoolId, $assignStepId, $assignTaskId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
        if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
            return false;
        } else {
            if ($this->getIsDeletedFromAssignTaskPeopleId($assignTaskPeopleId) > 0) {
                return false;
            } else {
                if ($this->getIsStepDeletedFromAssignStepId($assignStepId) > 0) {
                    return false;
                } else {
                    if ($this->getIsStepCompletedFromAssignStepId($assignStepId) > 0) {
                        $isStepCompleted = 0;
                        if ($this->setIsStepCompletedFromAssignTaskId($assignStepId, $isStepCompleted)) {
                            $this->notifyAssignUsersStepUndoCompletedByUser($schoolId, $assignTaskId, $assignStepId, $assignTaskPeopleId,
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

    private
    function deleteAllAssignSteps($assignTaskId, $schoolId, $userPrimeId,
                                  $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfAssignTaskSteps = "select assign_step_id, step_title, step_number from assign_steps 
            where assign_task_id = $assignTaskId and is_deleted = $isDeleted;";
            $resultListOfAssignTaskSteps = mysqli_query($this->con, $queryListOfAssignTaskSteps);
            while ($row = mysqli_fetch_array($resultListOfAssignTaskSteps)) {
                $isDeleted = 1;
                $assignStepId = $row['assign_step_id'];
                $stepTitle = $row['step_title'];
                $stepNumber = $row['step_number'];
                if ($this->setIsStepDeletedFromAssignTaskId($assignStepId, $isDeleted)) {
                    $this->notifyAssignUsersStepDeleted($assignTaskId, $stepTitle,
                        $stepNumber, $schoolId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private
    function getDateCreatedFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private function getEmployeeIdFromAssignSubordinateId($assignSubordinateId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM assign_subordinates WHERE assign_subordinate_id = ?;");
            $stmt->bind_param("i", $assignSubordinateId);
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

    private function getSubEmployeeIdFromAssignSubordinateId($assignSubordinateId)
    {
        try {
            $stmt = $this->con->prepare("SELECT sub_employee_id FROM assign_subordinates WHERE assign_subordinate_id = ?;");
            $stmt->bind_param("i", $assignSubordinateId);
            if ($stmt->execute()) {
                $stmt->bind_result($subEmployeeId);
                $stmt->fetch();
                $stmt->close();
                return $subEmployeeId;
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
    function getTitleFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getDescriptionFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getRoomFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT room FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getAbbFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT abb FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getHasImageFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_image FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getImageLinkFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getStartDateFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_date FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getExpiryDateFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT expiry_date FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getHasStepsFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_steps FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    public
    function getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_assign_task_people_id FROM assign_task WHERE assign_task_id = ?;");
            $stmt->bind_param("i", $assignTaskId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByAssignTaskPeopleId);
                $stmt->fetch();
                $stmt->close();
                return $createdByAssignTaskPeopleId;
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
    function getTotalMessageCountFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getLastMessageFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getIsLiveFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_live FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getIsDeletedFromAssignTaskPeopleId($assignTaskPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM assign_task_people WHERE assign_task_people_id= ?;");
            $stmt->bind_param("i", $assignTaskPeopleId);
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

    private
    function getIsClosedFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getStepTitleFromAssignStepId($assignStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT step_title FROM assign_steps WHERE assign_step_id = ?;");
            $stmt->bind_param("i", $assignStepId);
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

    private
    function getStepNumberFromAssignStepId($assignStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT step_number FROM assign_steps WHERE assign_step_id = ?;");
            $stmt->bind_param("i", $assignStepId);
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

    public function selectSubordinatesToAddToAssign($assignTaskId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;

            $assign = new assign();
            $employee = new employees();
            $users = new user();
            $attendance = new attendance();

            $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);

            $queryListOfEmployeeSubordinates = "select sub_employee_id from assign_subordinates where employee_id = $employeeId 
            and is_deleted = $isDeleted;";
            $responseListOfEmployeeSubordinates = array();
            $resultListOfEmployeeSubordinates = mysqli_query($this->con, $queryListOfEmployeeSubordinates);
            while ($row = mysqli_fetch_array($resultListOfEmployeeSubordinates)) {
                $subEmployeeId = $row['sub_employee_id'];
                if ($assign->userExistsAssignTaskPeopleNotDeleted($assignTaskId, $subEmployeeId)) {
                    //$alreadyAdded = 1;
                    //$assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $subEmployeeId);
                } else {
                    $subEmployeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($subEmployeeId);
                    $subEmployeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($subEmployeeId);
                    $subEmployeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
                    $subEmployeeUserName = $users->getOfficialUserName($subEmployeeUserPrimeId, $subEmployeeUserAccountId,
                        $subEmployeeUserSubAccountType);
                    $subEmployeeUserHasImage = $users->getOfficialUserHasPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId,
                        $subEmployeeUserSubAccountType);
                    $subEmployeeUserImageLink = $users->getOfficialUserPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId,
                        $subEmployeeUserSubAccountType);
                    $subEmployeeUserAbb = $users->getOfficialUserAbb($subEmployeeUserPrimeId, $subEmployeeUserAccountId,
                        $subEmployeeUserSubAccountType);
                    //$subEmployeeActiveTaskNumber = $this->getTotalNumberOfEmployeeActiveTasksFromEmployeeId($subEmployeeId);
                    $subEmployeeUserId = $users->getUserIdFromPrimeId($subEmployeeUserPrimeId);
                    //$subEmployeeUserLastSeen = $users->getUserLastSeen($subEmployeeUserId);
                    //$isCreator = $this->isAssignTaskCreator($assignTaskId, $subEmployeeId);
                    if ($users->isUserOnline($subEmployeeUserId)) {
                        $subEmployeeUserIsOnline = 1;
                    } else {
                        $subEmployeeUserIsOnline = 0;
                    }
                    $subEmployeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($subEmployeeUserAccountId,
                        $subEmployeeUserSubAccountType);
                    $subEmployeeIsPresentToday = $attendance->employeeDailyAttendanceForToday($subEmployeeId);

                    array_push($responseListOfEmployeeSubordinates, array(
                        '1' => $subEmployeeId,
                        '2' => $subEmployeeUserName,
                        '3' => $subEmployeeJobTitle,
                        '4' => $subEmployeeUserHasImage,
                        '5' => $subEmployeeUserImageLink,
                        '6' => $subEmployeeUserAbb,
                        '7' => $subEmployeeUserSubAccountType,
                        '8' => $subEmployeeUserIsOnline,
                        '9' => $subEmployeeIsPresentToday
                    ));
                }
            }

            if (isset($responseListOfEmployeeSubordinates)) {
                return $responseListOfEmployeeSubordinates;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getIsExpiredFromAssignTaskId($assignTaskId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_expired FROM assign_task WHERE assign_task_id= ?;");
            $stmt->bind_param("i", $assignTaskId);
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

    private
    function getEmployeeIdFromAssignTaskPeopleId($assignTaskPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM assign_task_people WHERE assign_task_people_id= ?;");
            $stmt->bind_param("i", $assignTaskPeopleId);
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

    private
    function getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assign_task_people_id FROM assign_task_people WHERE assign_task_id= ? AND employee_id = ?;");
            $stmt->bind_param("ii", $assignTaskId, $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($assignTaskPeopleId);
                $stmt->fetch();
                $stmt->close();
                return $assignTaskPeopleId;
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
    function getNonDeletedAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT assign_task_people_id FROM assign_task_people WHERE assign_task_id= ? AND employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $assignTaskId, $employeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($assignTaskPeopleId);
                $stmt->fetch();
                $stmt->close();
                return $assignTaskPeopleId;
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
    function getAssignSubordinateIdFromSubEmployeeId($subEmployeeId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assign_subordinate_id FROM assign_subordinates WHERE sub_employee_id= ? AND employee_id = ?;");
            $stmt->bind_param("ii", $subEmployeeId, $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($assignSubordinateId);
                $stmt->fetch();
                $stmt->close();
                return $assignSubordinateId;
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
    function createAssignTaskChatMessage($schoolId, $assignTaskId, $assignTaskPeopleId,
                                         $employeeId, $message, $messageType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO assign_chat_messages (assign_task_people_id,assign_task_id,message,
                message_type,date_created,date_modified) VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iissss", $assignTaskPeopleId, $assignTaskId, $message, $messageType, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
                $user = new user();
                $employee = new employees();
                $lastMessage = $user->getLastMessage($message, $messageType);
                $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $lastMessage = $userName . " - " . $lastMessage;
                $this->addTotalMessageCountAssignTask($assignTaskId, $lastMessage);
                $this->setMessageReadCountAssignTaskPeople($assignTaskPeopleId);
                $this->notifyAssignUsersAssignChatMessage($schoolId, $assignTaskId, $assignTaskPeopleId, $messageType, $message,
                    $lastMessage, $userPrimeId, $userAccountId, $userSubAccountType);
                $this->iAmInThisAssignChat($assignTaskId, $userId);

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
    function getMessageReadCountFromAssignTaskPeopleId($assignTaskPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT messages_read_count FROM assign_task_people 
            WHERE assign_task_people_id = ?;");
            $stmt->bind_param("i", $assignTaskPeopleId);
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

    private
    function getAssignTaskIdFromAssignTaskPeopleId($assignTaskPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assign_task_id FROM assign_task_people WHERE assign_task_people_id= ?;");
            $stmt->bind_param("i", $assignTaskPeopleId);
            if ($stmt->execute()) {
                $stmt->bind_result($assignTaskId);
                $stmt->fetch();
                $stmt->close();
                return $assignTaskId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function isAssignTaskCreator($assignTaskId, $employeeId)
    {
        try {
            $isCreator = 1;
            $stmt = $this->con->prepare("SELECT employee_id FROM assign_task_people WHERE assign_task_id = ? AND is_creator = ?;");
            $stmt->bind_param("ii", $assignTaskId, $isCreator);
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

    private function setIsDeletedFromAssignTaskPeopleId($assignTaskPeopleId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task_people SET is_deleted = ?,date_modified = ? 
            WHERE assign_task_people.assign_task_people_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $assignTaskPeopleId);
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

    public function selectSubordinatesToAddToEmployee($employeeId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $employee = new employees();
            $users = new user();
            $attendance = new attendance();

            $queryListOfEmployeeSubordinates = "select employee_id from employees where school_id = $schoolId and is_deleted = $isDeleted;";
            $responseListOfEmployeeSubordinates = array();
            $resultListOfEmployeeSubordinates = mysqli_query($this->con, $queryListOfEmployeeSubordinates);
            while ($row = mysqli_fetch_array($resultListOfEmployeeSubordinates)) {
                $subEmployeeId = $row['employee_id'];
                if ($this->userExistsAssignSubordinatesNotDeleted($subEmployeeId, $employeeId)) {
                    /*Do nothing*/
                } else if ($employeeId == $subEmployeeId) {
                    /*Do nothing*/
                } else {
                    $subEmployeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($subEmployeeId);
                    $subEmployeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($subEmployeeId);
                    $subEmployeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
                    $subEmployeeUserName = $users->getOfficialUserName($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeUserHasImage = $users->getOfficialUserHasPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeUserImageLink = $users->getOfficialUserPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeUserAbb = $users->getOfficialUserAbb($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeUserId = $users->getUserIdFromPrimeId($subEmployeeUserPrimeId);
                    if ($users->isUserOnline($subEmployeeUserId)) {
                        $subEmployeeUserIsOnline = 1;
                    } else {
                        $subEmployeeUserIsOnline = 0;
                    }
                    $subEmployeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeIsPresentToday = $attendance->employeeDailyAttendanceForToday($subEmployeeId);

                    array_push($responseListOfEmployeeSubordinates, array(
                        '1' => $subEmployeeId,
                        '2' => $subEmployeeUserName,
                        '3' => $subEmployeeJobTitle,
                        '4' => $subEmployeeUserHasImage,
                        '5' => $subEmployeeUserImageLink,
                        '6' => $subEmployeeUserAbb,
                        '7' => $subEmployeeUserSubAccountType,
                        '8' => $subEmployeeUserIsOnline,
                        '9' => $subEmployeeIsPresentToday
                    ));
                }
            }

            if (isset($responseListOfEmployeeSubordinates)) {
                return $responseListOfEmployeeSubordinates;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createStepAssign($assignTaskId, $stepNumber, $stepTitle,
                                     $schoolId, $userPrimeId, $userAccountId,
                                     $userSubAccountType)
    {
        $employees = new employees();
        if ($employees->userExistsNonDeletedInEmployeeFromUserDetails($userPrimeId, $userAccountId, $userSubAccountType)) {
            $employeeId = $employees->getNonDeletedEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->userExistsAssignTaskPeople($assignTaskId, $employeeId)) {
                $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);
                $thisAssignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                if ($thisAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                    if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
                        return false;
                    } else {
                        if ($this->getIsExpiredFromAssignTaskId($assignTaskId) > 0) {
                            return false;
                        } else {
                            try {
                                $isDeleted = 0;
                                $stepIsCompleted = 0;

                                $stmt = $this->con->prepare("INSERT INTO assign_steps (assign_task_id,step_number,step_title,is_step_completed,
                                is_deleted,date_completed,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
                                $dateCreated = getServerTimeComplete();
                                $stmt->bind_param("iisiisss", $assignTaskId, $stepNumber, $stepTitle, $stepIsCompleted, $isDeleted, $dateCreated, $dateCreated, $dateCreated);
                                if ($stmt->execute()) {
                                    $stmt->close();

                                    if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                                        $this->notifyAssignUsersNewStepAdded($assignTaskId, $stepTitle,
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
                        }
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public function updateStepAssign($assignStepId, $assignTaskId, $stepNumber, $stepTitle, $isDeleted,
                                     $schoolId, $userPrimeId, $userAccountId,
                                     $userSubAccountType)
    {
        $employees = new employees();
        if ($employees->userExistsNonDeletedInEmployeeFromUserDetails($userPrimeId, $userAccountId, $userSubAccountType)) {
            $employeeId = $employees->getNonDeletedEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->userExistsAssignTaskPeople($assignTaskId, $employeeId)) {
                $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);
                $thisAssignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                if ($thisAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                    if ($this->getIsClosedFromAssignTaskId($assignTaskId) > 0) {
                        return false;
                    } else {
                        if ($this->getIsExpiredFromAssignTaskId($assignTaskId) > 0) {
                            return false;
                        } else {
                            if ($this->getIsStepCompletedFromAssignStepId($assignStepId) > 0) {
                                return false;
                            } else {
                                if ($this->getIsStepDeletedFromAssignStepId($assignStepId) > 0 && $isDeleted > 0) {
                                    return false;
                                } else {
                                    if ($isDeleted > 0) {
                                        if ($this->setIsStepDeletedFromAssignTaskId($assignStepId, $isDeleted)) {
                                            if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                                                $this->notifyAssignUsersStepDeleted($assignTaskId, $stepTitle,
                                                    $stepNumber, $schoolId, $userPrimeId,
                                                    $userAccountId, $userSubAccountType);
                                            }
                                            return true;
                                        } else {
                                            return false;
                                        }
                                    } else {
                                        try {
                                            $stmt = $this->con->prepare("UPDATE assign_steps SET step_number = ?,step_title = ?,date_modified = ? 
                                            WHERE assign_steps.assign_step_id = ?;");
                                            $dateModified = getServerTimeComplete();
                                            $stmt->bind_param("issi", $stepNumber, $stepTitle, $dateModified, $assignStepId);
                                            if ($stmt->execute()) {
                                                $stmt->bind_result($result);
                                                $stmt->fetch();
                                                $stmt->close();
                                                if ($this->getIsLiveFromAssignTaskId($assignTaskId) > 0) {
                                                    $this->notifyAssignUsersStepChanged($assignTaskId, $stepTitle,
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
                                    }
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public function listOfDeletedAssign($schoolId)
    {
        try {
            $isDeleted = 1;
            $users = new user();
            $employee = new employees();

            $queryListOfDeletedAssignTask = "select assign_task_id,title,description,abb,has_image,image_link,start_date,
                expiry_date, has_steps, room, created_by_assign_task_people_id, total_message_count, last_message from assign_task 
                where school_id = $schoolId and is_deleted = $isDeleted;";
            $resultListOfDeletedAssignTask = mysqli_query($this->con, $queryListOfDeletedAssignTask);
            $responseListOfDeletedAssignTask = array();
            while ($row = mysqli_fetch_array($resultListOfDeletedAssignTask)) {
                $assignTaskId = $row['assign_task_id'];
                $assignTaskTitle = $this->getTitleFromAssignTaskId($assignTaskId);
                $assignTaskDescription = $this->getDescriptionFromAssignTaskId($assignTaskId);
                $assignTaskAbb = $this->getAbbFromAssignTaskId($assignTaskId);
                $assignTaskHasImage = $this->getHasImageFromAssignTaskId($assignTaskId);
                $assignTaskImageLink = $this->getImageLinkFromAssignTaskId($assignTaskId);
                $assignTaskStartDate = $this->getStartDateFromAssignTaskId($assignTaskId);
                $assignTaskExpiryDate = $this->getExpiryDateFromAssignTaskId($assignTaskId);
                $assignTaskHasSteps = $this->getHasStepsFromAssignTaskId($assignTaskId);
                if ($assignTaskHasSteps > 0) {
                    $assignTaskTotalNumberOfSteps = $this->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    $assignTaskTotalNumberOfCompletedSteps = $this->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                } else {
                    $assignTaskTotalNumberOfSteps = 0;
                    $assignTaskTotalNumberOfCompletedSteps = 0;
                }

                $assignTaskRoom = $this->getRoomFromAssignTaskId($assignTaskId);
                $assignTaskCreatedByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);
                $assignTaskDateCreated = getTimeAgo($this->getDateCreatedFromAssignTaskId($assignTaskId));
                $assignTaskTotalMessageCount = $this->getTotalMessageCountFromAssignTaskId($assignTaskId);
                $assignTaskLastMessage = $this->getLastMessageFromAssignTaskId($assignTaskId);
                $employeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskCreatedByAssignTaskPeopleId);
                $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasImage = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userImageLink = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                $numberOfPeopleAssignTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

                array_push($responseListOfDeletedAssignTask, array(
                    'assign_task_id' => $assignTaskId,
                    'assign_task_title' => $assignTaskTitle,
                    'assign_task_description' => $assignTaskDescription,
                    'assign_task_abb' => $assignTaskAbb,
                    'assign_task_has_image' => $assignTaskHasImage,
                    'assign_task_image_link' => $assignTaskImageLink,
                    'assign_task_start_date' => $assignTaskStartDate,
                    'assign_task_expiry_date' => $assignTaskExpiryDate,
                    'assign_task_has_steps' => $assignTaskHasSteps,
                    'assign_task_total_number_of_steps' => $assignTaskTotalNumberOfSteps,
                    'assign_task_number_of_completed_steps' => $assignTaskTotalNumberOfCompletedSteps,
                    'assign_task_room' => $assignTaskRoom,
                    'assign_task_date_created' => $assignTaskDateCreated,
                    'assign_task_total_message_count' => $assignTaskTotalMessageCount,
                    'assign_task_last_message' => $assignTaskLastMessage,
                    'assign_task_created_by_assign_task_people_id' => $assignTaskCreatedByAssignTaskPeopleId,
                    'assign_task_created_by_employee_id' => $employeeId,
                    'assign_task_created_by_user_prime_id' => $userPrimeId,
                    'assign_task_created_by_user_name' => $userName,
                    'assign_task_created_by_user_has_image' => $userHasImage,
                    'assign_task_created_by_user_image_link' => $userImageLink,
                    'assign_task_created_by_user_abb' => $userAbb,
                    'assign_task_is_live' => $row['is_live'],
                    'assign_task_is_closed' => $row['is_closed'],
                    'assign_task_is_expired' => $row['is_expired'],
                    'assign_task_number_of_people_assign_task' => $numberOfPeopleAssignTask
                ));
            }

            if (isset($responseListOfDeletedAssignTask)) {
                $json = array('list_of_deleted_assign' => $responseListOfDeletedAssignTask);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function muteChatAssign($assignTaskId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        if ($this->userExistsAssignTaskPeople($assignTaskId, $employeeId)) {
            $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
            $isMuteByUser = $this->getMuteByUserFromAssignTaskPeopleId($assignTaskPeopleId);
            if ($isMuteByUser > 0) {
                $isMuteByUser = 0;
                if ($this->setMuteByUserFromAssignTaskId($assignTaskPeopleId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $isMuteByUser = 1;
                if ($this->setMuteByUserFromAssignTaskId($assignTaskPeopleId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            if ($this->createAssignTaskPeople($assignTaskId, $employeeId)) {
                $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                $isMuteByUser = 1;
                if ($this->setMuteByUserFromAssignTaskId($assignTaskPeopleId, $isMuteByUser)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    private
    function getMuteByUserFromAssignTaskPeopleId($assignTaskPeopleId)
    {
        try {
            $stmt = $this->con->prepare("SELECT mute_by_user FROM assign_task_people WHERE assign_task_people_id= ?;");
            $stmt->bind_param("i", $assignTaskPeopleId);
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

    private function setMuteByUserFromAssignTaskId($assignTaskPeopleId, $muteByUser)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task_people SET mute_by_user = ?,date_modified = ? 
            WHERE assign_task_people.assign_task_people_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $muteByUser, $dateModified, $assignTaskPeopleId);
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

    public function setMessageReadCountChatAssign($assignTaskId, $userId, $userPrimeId,
                                                  $userAccountId, $userSubAccountType)
    {
        $this->iAmInThisAssignChat($assignTaskId, $userId);
        $employee = new employees();
        $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        if ($this->userExistsAssignTaskPeople($assignTaskId, $employeeId)) {
            $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
            if ($this->setMessageReadCountAssignTaskPeople($assignTaskPeopleId)) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->createAssignTaskPeople($assignTaskId, $employeeId)) {
                $assignTaskPeopleId = $this->getAssignTaskPeopleIdFromEmployeeId($assignTaskId, $employeeId);
                if ($this->setMessageReadCountAssignTaskPeople($assignTaskPeopleId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function iAmInThisAssignChat($assignTaskId, $userId)
    {
        $user = new user();

        $userOnline = true;
        $activityTag = "assign_task_activity";
        $activitySubTag = "assign_task_id_" . $assignTaskId;
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    private function setIsStepCompletedFromAssignTaskId($assignStepId, $isStepCompleted)
    {
        if ($isStepCompleted > 0) {
            try {
                $stmt = $this->con->prepare("UPDATE assign_steps SET is_step_completed = ?,date_modified = ?,date_completed = ?  
            WHERE assign_steps.assign_step_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isii", $isStepCompleted, $dateModified, $dateModified, $assignStepId);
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
                $stmt = $this->con->prepare("UPDATE assign_steps SET is_step_completed = ?,date_modified = ?
            WHERE assign_steps.assign_step_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $isStepCompleted, $dateModified, $assignStepId);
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

    private
    function getIsStepCompletedFromAssignStepId($assignStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_step_completed FROM assign_steps WHERE assign_step_id= ?;");
            $stmt->bind_param("i", $assignStepId);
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

    private function setIsStepDeletedFromAssignTaskId($assignStepId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_steps SET is_deleted = ?,date_modified = ? 
            WHERE assign_steps.assign_step_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $assignStepId);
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
    function getIsStepDeletedFromAssignStepId($assignStepId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM assign_steps WHERE assign_step_id= ?;");
            $stmt->bind_param("i", $assignStepId);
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

    private function setStepCompletedByAssignTaskPeopleIdFromAssignTaskId($assignStepId, $assignTaskPeopleId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_steps SET completed_by_assign_task_people_id = ?,date_modified = ? 
            WHERE assign_steps.assign_step_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $assignTaskPeopleId, $dateModified, $assignStepId);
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

    private function setTaskExpiryWarningSentFromAssignTaskId($assignTaskId, $taskExpiryWarningSent)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task SET task_expiry_warning_sent = ?,date_modified = ? 
            WHERE assign_task.assign_task_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $taskExpiryWarningSent, $dateModified, $assignTaskId);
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

    private function setIsLiveFromAssignTaskId($assignTaskId, $isLive)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task SET is_live = ?,date_modified = ? 
            WHERE assign_task.assign_task_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isLive, $dateModified, $assignTaskId);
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

    private function setIsExpiredFromAssignTaskId($assignTaskId, $isExpired)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task SET is_expired = ?,date_modified = ? 
            WHERE assign_task.assign_task_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isExpired, $dateModified, $assignTaskId);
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

    private function setIsClosedFromAssignTaskId($assignTaskId, $isClosed)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_task SET is_closed = ?,date_modified = ? 
            , date_closed = ? WHERE assign_task.assign_task_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("issi", $isClosed, $dateModified, $dateModified, $assignTaskId);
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

    private function setIsDeletedFromAssignSubordinateId($assignSubordinateId, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assign_subordinates SET is_deleted = ?,date_modified = ?,created_by_user_prime_id = ?,
            created_by_user_account_id = ?,created_by_user_sub_account_type = ? WHERE assign_subordinates.assign_subordinate_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isiisi", $isDeleted, $dateModified, $userPrimeId,
                $userAccountId, $userSubAccountType, $assignSubordinateId);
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

    public function assignManager()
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
                $queryListOfExpiringAssignTasks = "select assign_task_id, task_expiry_warning_sent, created_by_assign_task_people_id, 
                title, has_image, image_link, is_closed, expiry_date from assign_task where school_id = $schoolId and is_deleted = $isDeleted 
                and is_expired = $isExpired and is_live = $isLive and expiry_date <= '$timeRightNowPre10minutes';";
                $resultListOfExpiringAssignTasks = mysqli_query($this->con, $queryListOfExpiringAssignTasks);
                while ($row = mysqli_fetch_array($resultListOfExpiringAssignTasks)) {
                    $assignTaskId = $row['assign_task_id'];
                    $taskExpiryWarningSent = $row['task_expiry_warning_sent'];
                    $createdByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                    $title = $row['title'];
                    $hasImage = $row['has_image'];
                    $imageLink = $row['image_link'];
                    $isClosed = $row['is_closed'];
                    $expiryDate = $row['expiry_date'];
                    if ($taskExpiryWarningSent > 0) {
                        $tempExpiryDate = strtotime($expiryDate);
                        $tempTimeRightNow = strtotime($timeRightNow);
                        if ($tempExpiryDate >= $tempTimeRightNow) {
                            $isExpired = 1;
                            $isLive = 0;
                            if ($this->setIsExpiredFromAssignTaskId($assignTaskId, $isExpired)) {
                                $this->notifyPeopleOfAssignTaskExpiry($schoolId, $assignTaskId, $hasImage, $imageLink,
                                    $title, $createdByAssignTaskPeopleId);
                                $this->setIsLiveFromAssignTaskId($assignTaskId, $isLive);
                            }
                        }
                    } else {
                        if ($isClosed > 0) {
                            $taskExpiryWarningSent = 1;
                            $this->setTaskExpiryWarningSentFromAssignTaskId($assignTaskId, $taskExpiryWarningSent);
                        } else {
                            $taskExpiryWarningSent = 1;
                            if ($this->setTaskExpiryWarningSentFromAssignTaskId($assignTaskId, $taskExpiryWarningSent)) {
                                $this->notifyPeopleOfTaskExpiringIn10minutes($schoolId, $assignTaskId, $hasImage, $imageLink,
                                    $title, $createdByAssignTaskPeopleId);
                            }
                        }
                    }
                }
            }

            $isExpired = 0;
            $isLive = 0;
            $isDeleted = 0;
            $isClosed = 0;
            $queryListOfCommencingAssignTasks = "select assign_task_id, created_by_assign_task_people_id, title, has_image, 
            image_link, expiry_date from assign_task where school_id = $schoolId and is_deleted = $isDeleted 
            and is_closed = $isClosed and is_expired = $isExpired and is_live = $isLive and start_date <= '$timeRightNow';";
            $resultListOfCommencingAssignTasks = mysqli_query($this->con, $queryListOfCommencingAssignTasks);
            while ($row = mysqli_fetch_array($resultListOfCommencingAssignTasks)) {
                $assignTaskId = $row['assign_task_id'];
                $title = $row['title'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $expiryDate = $row['expiry_date'];
                $createdByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];
                $numberOfPeopleAssignedToTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);
                $isLive = 1;
                if ($this->setIsLiveFromAssignTaskId($assignTaskId, $isLive)) {
                    $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
                    where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
                    $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
                    while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
                        $assignTaskPeopleId = $row['assign_task_people_id'];
                        $employeeId = $row['employee_id'];
                        if ($assignTaskPeopleId == $createdByAssignTaskPeopleId) {
                            $this->notifyAssignTaskCreatorTaskIsNowLive($schoolId, $employeeId, $title,
                                $hasImage, $imageLink, $expiryDate, $numberOfPeopleAssignedToTask);
                        } else {
                            $this->notifyEmployeeOfNewAssignTask($schoolId, $employeeId, $title,
                                $hasImage, $imageLink, $expiryDate,
                                $numberOfPeopleAssignedToTask, $createdByAssignTaskPeopleId);
                        }
                    }
                }
            }
        }
    }

    private function notifyAssignTaskCreatorTaskIsNowLive($schoolId, $employeeId, $title,
                                                          $hasImage, $imageLink, $expiryDate,
                                                          $numberOfPeopleAssignedToTask)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "your_assign_task_is_live";

        $userIsPrime = true;

        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format('l, F jS Y g:i a');

        $contentTitle = "Your assign task, Titled '" . $title . "' is now live.";
        if ($numberOfPeopleAssignedToTask > 1) {
            $contentText = "A total of " . $numberOfPeopleAssignedToTask . " person has been assigned to this task. 
            This task will end at " . $expiryDate;
        } else {
            $contentText = "A total of " . $numberOfPeopleAssignedToTask . " persons has been assigned to this task. 
            This task will end at " . $expiryDate;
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

    private function notifyEmployeeOfNewAssignTask($schoolId, $employeeId, $title,
                                                   $hasImage, $imageLink, $expiryDate,
                                                   $numberOfPeopleAssignedToTask, $createdByAssignTaskPeopleId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_task_assigned";

        $userIsPrime = true;

        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

        $createdByEmployeeId = $this->getEmployeeIdFromAssignTaskPeopleId($createdByAssignTaskPeopleId);
        $createdByEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($createdByEmployeeId);
        $createdByEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($createdByEmployeeId);
        $createdByEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($createdByEmployeeId);

        $createdByEmployeeUserName = $user->getOfficialUserName($createdByEmployeeUserPrimeId, $createdByEmployeeUserAccountId,
            $createdByEmployeeUserSubAccountType);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format('l, F jS Y g:i a');

        $contentTitle = "A new task has been assigned to you, Titled - " . $title . ".";
        if ($numberOfPeopleAssignedToTask > 1) {
            $contentText = $createdByEmployeeUserName . " has assigned this task to you. " . "A total of " . $numberOfPeopleAssignedToTask . " person has been assigned to this task. 
            This task will end at " . $expiryDate;
        } else {
            $contentText = $createdByEmployeeUserName . " has assigned this task to you. " . "A total of " . $numberOfPeopleAssignedToTask . " persons has been assigned to this task. 
            This task will end at " . $expiryDate;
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

    private function notifyPeopleOfAssignTaskExpiry($schoolId, $assignTaskId, $hasImage, $imageLink,
                                                    $title, $createdByAssignTaskPeopleId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "assign_task_has_expired";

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $assignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            if ($assignTaskPeopleId == $createdByAssignTaskPeopleId) {
                $contentTitle = "Your assign task titled - '" . $title . "' has expired.";
                $contentText = "";
            } else {
                $contentTitle = "Task assigned to you titled - '" . $title . "' has expired.";
                $contentText = "";
            }

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $employeeUserId,
                $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                $employeeUserSubAccountType);
        }
    }

    private function notifyPeopleOfTaskExpiringIn10minutes($schoolId, $assignTaskId, $hasImage, $imageLink,
                                                           $title, $createdByAssignTaskPeopleId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "assign_task_is_expiring";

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $assignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

            if ($assignTaskPeopleId == $createdByAssignTaskPeopleId) {
                $contentTitle = "Your assign task titled - '" . $title . "' will expire in the next 10 minutes.";
                $contentText = "";
            } else {
                $contentTitle = "Task assigned to you titled - '" . $title . "' will expire in the next 10 minutes.";
                $contentText = "";
            }

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $employeeUserId,
                $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                $employeeUserSubAccountType);
        }
    }

    private function notifyAssignUsersNewUserAdded($schoolId, $assignTaskId, $assignTaskPeopleId,
                                                   $newEmployeeId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_user_added_assign_task";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);
        $createdByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $newEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($newEmployeeId);
        $newEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($newEmployeeId);
        $newEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($newEmployeeId);

        $newEmployeeUserName = $user->getOfficialUserName($newEmployeeUserPrimeId, $newEmployeeUserAccountId, $newEmployeeUserSubAccountType);

        $newEmployeeUserHasImage = $user->getOfficialUserHasPic($newEmployeeUserPrimeId, $newEmployeeUserAccountId, $newEmployeeUserSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);
        $hasImage = $this->getHasImageFromAssignTaskId($assignTaskId);
        if ($hasImage > 0) {
            $imageLink = $this->getImageLinkFromAssignTaskId($assignTaskId);
        } else {
            $imageLink = "";
        }

        $expiryDate = $this->getExpiryDateFromAssignTaskId($assignTaskId);

        $numberOfPeopleAssignedToTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                if ($currentAssignTaskPeopleId == $assignTaskPeopleId) {
                    $this->notifyEmployeeOfNewAssignTask($schoolId, $employeeId, $title,
                        $hasImage, $imageLink, $expiryDate,
                        $numberOfPeopleAssignedToTask, $createdByAssignTaskPeopleId);
                } else {
                    $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                    $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                    $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                    $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                    $contentTitle = $newEmployeeUserName . " has been added to assign task titled - '" . $title . "'.";
                    $contentText = $createdByUserName . " has added " . $newEmployeeUserName . " to the task. The task now has a total of " . $numberOfPeopleAssignedToTask . " persons.";

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $employeeUserId,
                        $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                }
            }
        }
    }

    private function notifyAssignUsersUserRemoved($schoolId, $assignTaskId, $assignTaskPeopleId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "user_removed_from_assign_task";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);
        $createdByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $removedEmployeeId = $this->getEmployeeIdFromAssignTaskPeopleId($assignTaskPeopleId);
        $removedEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($removedEmployeeId);
        $removedEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($removedEmployeeId);
        $removedEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($removedEmployeeId);

        $removedEmployeeUserName = $user->getOfficialUserName($removedEmployeeUserPrimeId, $removedEmployeeUserAccountId, $removedEmployeeUserSubAccountType);

        $removedEmployeeUserHasImage = $user->getOfficialUserHasPic($removedEmployeeUserPrimeId, $removedEmployeeUserAccountId, $removedEmployeeUserSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);

        $numberOfPeopleAssignedToTask = $this->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                if ($currentAssignTaskPeopleId == $assignTaskPeopleId) {
                    $contentTitle = "You have been removed from assign task titled - '" . $title . "'.";
                    $contentText = $createdByUserName . " has removed you from the task.";

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $employeeUserId,
                        $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                } else {
                    $contentTitle = $removedEmployeeUserName . " has been removed from assign task titled - '" . $title . "'.";
                    $contentText = $createdByUserName . " has removed " . $removedEmployeeUserName . " from the task. The task now has a total of " . $numberOfPeopleAssignedToTask . " persons.";

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $employeeUserId,
                        $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                        $employeeUserSubAccountType);
                }
            }
        }
    }

    private function notifyAssignUsersStepCompletedByUser($schoolId, $assignTaskId, $assignStepId, $assignTaskPeopleId,
                                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_completed_in_assign_task";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepCompletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepCompletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepCompletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $assignStepTitle = $this->getStepTitleFromAssignStepId($assignStepId);
        $assignStepNumber = $this->getStepNumberFromAssignStepId($assignStepId);

        $isDeleted = 0;
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $assignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepCompletedByUserName . " has completed step number " . $assignStepNumber . " titled - '" . $assignStepTitle . "'.";
                $contentText = $stepCompletedByUserName . " has completed a step in the task titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyAssignUsersStepUndoCompletedByUser($schoolId, $assignTaskId, $assignStepId, $assignTaskPeopleId,
                                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_undo_in_assign_task";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepCompletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepCompletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($stepCompletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $assignStepTitle = $this->getStepTitleFromAssignStepId($assignStepId);
        $assignStepNumber = $this->getStepNumberFromAssignStepId($assignStepId);

        $isDeleted = 0;
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $assignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepCompletedByUserName . " has now marked step number " . $assignStepNumber . " titled - '" . $assignStepTitle . "' from completed to in-completed.";
                $contentText = $stepCompletedByUserName . " had mistakenly marked a step as completed in the task titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyAssignUsersNewStepAdded($assignTaskId, $stepTitle,
                                                   $stepNumber, $schoolId, $userPrimeId,
                                                   $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_step_added_in_assign";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepAddedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepAddedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);

        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepAddedByUserName . " has added a new step in the task. Step number - " . $stepNumber . ", Title - '" . $stepTitle . "'.";
                $contentText = $stepAddedByUserName . " has added a new step in the task titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyAssignUsersStepDeleted($assignTaskId, $stepTitle,
                                                  $stepNumber, $schoolId, $userPrimeId,
                                                  $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_deleted_in_assign";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepDeletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepDeletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);

        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepDeletedByUserName . " has deleted a step in the task. Step number - " . $stepNumber . ", Title - '" . $stepTitle . "' has been deleted.";
                $contentText = $stepDeletedByUserName . " has deleted a step in the task titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private function notifyAssignUsersStepChanged($assignTaskId, $stepTitle,
                                                  $stepNumber, $schoolId, $userPrimeId,
                                                  $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "step_changed_in_assign";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $stepAddedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $stepAddedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $title = $this->getTitleFromAssignTaskId($assignTaskId);

        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);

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
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $stepAddedByUserName . " has changed a step in the task. Step number - " . $stepNumber . ", Title - '" . $stepTitle . "' was changed. Please have a look.";
                $contentText = $stepAddedByUserName . " has changed a step in the task titled - " . $title;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private
    function notifyAssignUsersAssignDeleted($assignTaskId, $title, $schoolId, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "assign_deleted";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $assignDeletedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $assignDeletedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($assignDeletedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $assignDeletedByUserName . " has deleted the task titled - " . $title;
                $contentText = "";

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private
    function notifyAssignUsersAssignChanged($assignTaskId, $title, $schoolId, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "assign_changes";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $assignChangedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $assignChangedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($assignChangedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $assignChangedByUserName . " has made some changes to the task titled - " . $title;
                $contentText = "";

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    public function notifyAssignUsersAssignClosed($assignTaskId, $schoolId, $userPrimeId,
                                                   $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();
        $assign = new assign();

        $typeId = "assign_closed";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $assignClosedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $assignClosedByUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $createdByAssignTaskPeopleId = $this->getCreatedByAssignTaskPeopleIdFromAssignTaskId($assignTaskId);

        $messageHasImage = 0;
        $messageImageLink = "";

        $title = $assign->getTitleFromAssignTaskId($assignTaskId);
        $description = $assign->getDescriptionFromAssignTaskId($assignTaskId);

        if ($assignClosedByUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfAssignTasksPeople = "select assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId;";
        $resultListOfAssignTasksPeople = mysqli_query($this->con, $queryListOfAssignTasksPeople);
        while ($row = mysqli_fetch_array($resultListOfAssignTasksPeople)) {
            $currentAssignTaskPeopleId = $row['assign_task_people_id'];
            $employeeId = $row['employee_id'];

            if ($currentAssignTaskPeopleId == $createdByAssignTaskPeopleId) {
                /*Do nothing*/
            } else {
                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

                $contentTitle = $assignClosedByUserName . " has closed the task titled - " . $title;
                $contentText = "Description - ".$description;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $employeeUserId,
                    $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
                    $employeeUserSubAccountType);
            }
        }
    }

    private
    function notifyAssignUsersAssignChatMessage($schoolId, $assignTaskId, $assignTaskPeopleId,
                                                $messageType, $message, $lastMessage,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $employees = new employees();

        $typeId = "new_assign_message";

        $userIsPrime = true;

        $activitySubTag = "assign_task_id_" . $assignTaskId;
        $title = $this->getTitleFromAssignTaskId($assignTaskId);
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
        $queryListOfChatUsers = "select is_deleted, mute_by_user, assign_task_people_id, employee_id from assign_task_people 
        where is_deleted = $isDeleted and assign_task_id = $assignTaskId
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
                    $currentAssignTaskPeopleId = $row['assign_task_people_id'];
                    if ($assignTaskPeopleId == $currentAssignTaskPeopleId) {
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

    private function notifyNewSubordinateAddition($schoolId, $subEmployeeId, $employeeId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "new_teammate_addition";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

        $employeeUserName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
        $employeeUserHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

        $subEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($subEmployeeId);
        $subEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($subEmployeeId);
        $subEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
        $subEmployeeUserId = $user->getUserIdFromPrimeId($subEmployeeUserPrimeId);

        $subEmployeeUserName = $user->getOfficialUserName($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
        $subEmployeeUserHasImage = $user->getOfficialUserHasPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($subEmployeeUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $subEmployeeUserName . " has been added to your list of teammates - New teammate addition";
        $contentText = "You can now assign tasks to " . $subEmployeeUserName . " through your assign task tab.";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $employeeUserId,
            $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
            $employeeUserSubAccountType);

        $typeId = "new_team_leader_addition";

        if ($employeeUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = "You have been added to " . $employeeUserName . "'s team - New team addition";
        $contentText = $employeeUserName . " is now one of your team leaders and will be able to assign you tasks to complete.";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $subEmployeeUserId,
            $userIsPrime, $subEmployeeUserPrimeId, $subEmployeeUserAccountId,
            $subEmployeeUserSubAccountType);
    }

    private function notifyAssignSubordinatesUserRemoved($schoolId, $assignSubordinateId)
    {
        $employees = new employees();
        $user = new user();
        $school = new school();

        $typeId = "team_mate_removal";

        $employeeId = $this->getEmployeeIdFromAssignSubordinateId($assignSubordinateId);
        $subEmployeeId = $this->getSubEmployeeIdFromAssignSubordinateId($assignSubordinateId);

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
        $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
        $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
        $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);

        $employeeUserName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
        $employeeUserHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

        $subEmployeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($subEmployeeId);
        $subEmployeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($subEmployeeId);
        $subEmployeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
        $subEmployeeUserId = $user->getUserIdFromPrimeId($subEmployeeUserPrimeId);

        $subEmployeeUserName = $user->getOfficialUserName($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
        $subEmployeeUserHasImage = $user->getOfficialUserHasPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($subEmployeeUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($subEmployeeUserPrimeId, $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = $subEmployeeUserName . " has been removed from your list of teammates - Teammate removal";
        $contentText = "You can no longer assign tasks to " . $subEmployeeUserName . " through your assign task tab.";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $employeeUserId,
            $userIsPrime, $employeeUserPrimeId, $employeeUserAccountId,
            $employeeUserSubAccountType);

        $typeId = "team_leader_removal";

        if ($employeeUserHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = "You have been removed from " . $employeeUserName . "'s team - Team removal";
        $contentText = $employeeUserName . " is no longer one of your team leaders and will not be able to assign you tasks to complete.";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $subEmployeeUserId,
            $userIsPrime, $subEmployeeUserPrimeId, $subEmployeeUserAccountId,
            $subEmployeeUserSubAccountType);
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
        $largeIconAbb = "As";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "critical";
        $lines = array();
        $groupTag = "assign";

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

    public function getIndividualAssign($assignTaskId, $userPrimeId,
                                        $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualAssignTask = "select has_image, image_link, abb, is_deleted,
            title, description, has_steps, is_expired, is_live,is_closed,
            start_date, expiry_date, is_expired, created_by_assign_task_people_id, 
            date_created, date_modified from assign_task where assign_task_id = $assignTaskId limit 1;";
            $responseIndividualAssignTask = array();
            $user = new user();
            $assign = new assign();
            $employees = new employees();

            $resultIndividualAssignTask = mysqli_query($this->con, $queryIndividualAssignTask);
            while ($row = mysqli_fetch_array($resultIndividualAssignTask)) {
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

                $createdByAssignTaskPeopleId = $row['created_by_assign_task_people_id'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                if ($hasSteps > 0) {
                    $numberOfSteps = $assign->getTotalNumberOfStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    $numberOfCompletedSteps = $assign->getTotalNumberOfCompletedStepsOfAssignTaskFromAssignTaskId($assignTaskId);
                    $numberOfPeople = $assign->getTotalNumberOfAssignTaskPeopleFromAssignTaskId($assignTaskId);
                } else {
                    $numberOfSteps = 0;
                    $numberOfCompletedSteps = 0;
                    $numberOfPeople = 0;
                }

                $assignTaskStartDate = new DateTime($startDate);
                $assignTaskStartDate = $assignTaskStartDate->format('d-m-Y');

                $assignTaskStartTime = new DateTime($startDate);
                $assignTaskStartTime = $assignTaskStartTime->format('H:i');

                $assignTaskExpiryDate = new DateTime($expiryDate);
                $assignTaskExpiryDate = $assignTaskExpiryDate->format('d-m-Y');

                $assignTaskExpiryTime = new DateTime($expiryDate);
                $assignTaskExpiryTime = $assignTaskExpiryTime->format('H:i');

                $employeeId = $assign->getEmployeeIdFromAssignTaskPeopleId($createdByAssignTaskPeopleId);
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
                    $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($createdByAssignTaskPeopleId);
                }else{
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                        $isMute = 0;
                    }elseif (strcasecmp($userAccountType, 'trustee') == 0) {
                        $isMute = 0;
                    }else{
                        $currentEmployeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
                        if($assign->userExistsAssignTaskPeopleNotDeleted($assignTaskId,$employeeId)){
                            $currentByAssignTaskPeopleId = $assign->getAssignTaskPeopleIdFromEmployeeId($assignTaskId,$currentEmployeeId);
                            $isMute = $assign->getMuteByUserFromAssignTaskPeopleId($currentByAssignTaskPeopleId);
                        }else{
                            $isMute = 0;
                        }
                    }
                }

                $responseIndividualAssignTask = array(
                    '1' => $assignTaskId,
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
                    'c' => $assignTaskStartDate,
                    'd' => $assignTaskStartTime,
                    'e' => $assignTaskExpiryDate,

                    'f' => $assignTaskExpiryTime,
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

            if (isset($responseIndividualAssignTask)) {
                return $responseIndividualAssignTask;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMySubordinates($employeeId,$userPrimeId,
                                         $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $employee = new employees();
            $contacts = new contacts();

            $queryListOfSubordinates = "select sub_employee_id from assign_subordinates 
            where employee_id = $employeeId and is_deleted = $isDeleted;";
            $resultListOfSubordinates = mysqli_query($this->con, $queryListOfSubordinates);
            $responseListOfSubordinates = array();
            while ($row = mysqli_fetch_array($resultListOfSubordinates)) {
                $subEmployeeId = $row['sub_employee_id'];
                $subEmployeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($subEmployeeId);
                $subEmployeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($subEmployeeId);
                $subEmployeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($subEmployeeId);
                $subEmployeeUserName = $users->getOfficialUserName($subEmployeeUserPrimeId,
                    $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                $subEmployeeUserHasImage = $users->getOfficialUserHasPic($subEmployeeUserPrimeId,
                    $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                if($subEmployeeUserHasImage > 0){
                    $subEmployeeUserImageLink = $users->getOfficialUserPic($subEmployeeUserPrimeId,
                        $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeUserAbb = "";
                }else{
                    $subEmployeeUserAbb = $users->getOfficialUserAbb($subEmployeeUserPrimeId,
                        $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $subEmployeeUserImageLink = "";
                }


                $subEmployeeUserId = $users->getUserIdFromPrimeId($subEmployeeUserPrimeId);
                if ($users->isUserOnline($subEmployeeUserId)) {
                    $subEmployeeUserIsOnline = 1;
                    $userLastSeen = "";
                } else {
                    $subEmployeeUserIsOnline = 0;
                    $userLastSeen = $users->getUserLastSeen($subEmployeeUserId);
                    $userLastSeen = getTimeAgo($userLastSeen);
                }

                $subEmployeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($subEmployeeUserAccountId,
                    $subEmployeeUserSubAccountType);
                $subEmployeeIsPresentTodayText = $employee->getEmployeeIsPresentTodayText($subEmployeeId,
                    $subEmployeeUserPrimeId,
                    $subEmployeeUserAccountId, $subEmployeeUserSubAccountType);

                $numberOfActiveTasks = $this->getTotalNumberOfEmployeeActiveTasksFromEmployeeId($subEmployeeId);

                if($contacts->contactExists($userPrimeId,
                    $userAccountId, $userSubAccountType,
                    $subEmployeeUserPrimeId,$subEmployeeUserAccountId, $subEmployeeUserSubAccountType)){
                    $contactId = $contacts->getContactIdFromDetails($userPrimeId, $userAccountId, $userSubAccountType,
                        $subEmployeeUserPrimeId,$subEmployeeUserAccountId, $subEmployeeUserSubAccountType);
                    $contactExists = 1;
                }else{
                    $contactExists = 0;
                    $contactId = 0;
                }

                array_push($responseListOfSubordinates, array(
                    '1' => $subEmployeeId,
                    '2' => $subEmployeeUserName,
                    '3' => $subEmployeeUserAbb,
                    '4' => $userLastSeen,
                    '5' => $subEmployeeUserSubAccountType,
                    '6' => $subEmployeeUserHasImage,
                    '7' => $subEmployeeUserImageLink,
                    '8' => $subEmployeeUserIsOnline,
                    '9' => $subEmployeeIsPresentTodayText,
                    'a' => $subEmployeeJobTitle,
                    'b' => $numberOfActiveTasks,

                    'c' => $contactExists,
                    'd' => $contactId,
                    'e' => $subEmployeeUserPrimeId,
                    'f' => $subEmployeeUserAccountId
                ));
            }

            if (isset($responseListOfSubordinates)) {
                return $responseListOfSubordinates;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTasksActiveFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfAssignTasks = "select assign_task_id from assign_task where school_id = $schoolId and 
            is_deleted = 0 and is_closed = 0;";
            $resultListOfAssignTasks = mysqli_query($this->con, $queryListOfAssignTasks);
            while ($row = mysqli_fetch_array($resultListOfAssignTasks)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTasksCompletedTodayFromSchoolId($schoolId)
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
            $queryListOfAssignTasks = "select assign_task_id from assign_task where school_id = $schoolId and 
            is_deleted = 0 and date_closed >= '$todayDate' and date_closed < '$tomorrowDate' and is_closed = 1;";
            $resultListOfAssignTasks = mysqli_query($this->con, $queryListOfAssignTasks);
            while ($row = mysqli_fetch_array($resultListOfAssignTasks)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTasksCompletedFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfAssignTasks = "select assign_task_id from assign_task where school_id = $schoolId and 
            is_deleted = 0 and is_closed = 1;";
            $resultListOfAssignTasks = mysqli_query($this->con, $queryListOfAssignTasks);
            while ($row = mysqli_fetch_array($resultListOfAssignTasks)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}

