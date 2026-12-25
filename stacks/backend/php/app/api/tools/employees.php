<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class employees
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'time.php';
        require_once 'school.php';
        require_once 'teacher.php';
        require_once 'staff.php';
        require_once 'principal.php';
        require_once 'schoolAdmin.php';
        require_once 'user.php';
        require_once 'trustee.php';
        require_once 'main.php';
        require_once 'subscription.php';
        require_once 'attendance.php';
        require_once 'holiday.php';
        require_once 'notifications.php';
        require_once 'schoolBus.php';
        require_once 'salary.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_id FROM employees WHERE user_prime_id = ? AND user_account_id = ?
            AND user_sub_account_type = ? and is_deleted = ?;");
            $stmt->bind_param("iisi", $userPrimeId,$userAccountId,$userSubAccountType,$isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_id FROM employees WHERE user_prime_id = ? AND user_account_id = ?
            AND user_sub_account_type = ? and is_deleted = ?");
            $stmt->bind_param("iisi", $userPrimeId,$userAccountId,$userSubAccountType,$isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedEmployeeIdFromOnlyUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_id FROM employees WHERE user_account_id = ?
            AND user_sub_account_type = ? and is_deleted = ?");
            $stmt->bind_param("isi", $userAccountId,$userSubAccountType,$isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedEmployeeIdFromOnlyUserAccountIdAndUserAccountType($userAccountId, $userAccountType)
    {
        try {
            switch($userAccountType){
                case "teacher":{
                    $teacher = new teacher();
                    $employees = new employees();

                    $userSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);
                    $employeeId = $employees->getNonDeletedEmployeeIdFromOnlyUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);
                    return $employeeId;
                }break;

                case "staff":{
                    $staff = new staff();
                    $employees = new employees();

                    $userSubAccountType = $staff->getUserSubAccountTypeFromStaffId($userAccountId);
                    $employeeId = $employees->getNonDeletedEmployeeIdFromOnlyUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);
                    return $employeeId;
                }break;

                case "principal":{
                    $principal = new principal();
                    $employees = new employees();

                    $userSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($userAccountId);
                    $employeeId = $employees->getNonDeletedEmployeeIdFromOnlyUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);
                    return $employeeId;
                }break;
            }
            return false;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function submitPerformanceReview($schoolId,$employeePerformanceReviewId,$reviewTitle,$reviewDescription,
                                            $attendanceAndPunctuality,$communicationSkill,$appearance,$productivity,
                                            $workQuantity,$workQuality,$workConsistency,$knowledgeOfJob,$attitude,$judgement)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_performance_review SET review_title = ?, review_description = ?, attendance_and_punctuality = ?,
            communication_skill = ?,appearance = ?,productivity = ?,work_quantity = ?,
            work_quality = ?, work_consistency = ?, knowledge_of_job = ?, attitude = ?, judgement = ?, date_modified = ? 
            WHERE employee_performance_review.employee_performance_review_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssiiiiiiiiiisi", $reviewTitle, $reviewDescription, $attendanceAndPunctuality, $communicationSkill, $appearance, $productivity, $workQuantity,
                $workQuality, $workConsistency, $knowledgeOfJob, $attitude, $judgement, $dateModified, $employeePerformanceReviewId);

            if ($stmt->execute()) {
                $stmt->close();
                $subscription = new subscription();
                $employees = new employees();

                $employeeMonthlyReviewId = $this->getEmployeeMonthlyReviewIdFromEmployeePerformanceReviewId($employeePerformanceReviewId);
                $subscriptionClientId = $this->getSubscriptionClientIdFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);
                $employeeReviewShow = $subscription->getEmployeeReviewShowFromSubscriptionId($subscriptionClientId);
                $employeeId = $this->getEmployeeIdFromEmployeePerformanceReviewId($employeePerformanceReviewId);
                $currentSupervisorEmployeeId = $this->getSupervisorEmployeeIdFromEmployeePerformanceReviewId($employeePerformanceReviewId);
                $employeePerformanceReviewShowScores = $subscription->getEmployeePerformanceReviewShowScoresFromSubscriptionClientId($subscriptionClientId);
                if($employeeReviewShow > 0){
                    $employees->notifyEmployeeOfPerformanceReview($schoolId,$employeePerformanceReviewId,
                        $employeeId,$currentSupervisorEmployeeId,$reviewTitle,
                        $attendanceAndPunctuality,$communicationSkill,$appearance,$productivity,
                        $workQuantity,$workQuality,$workConsistency,$knowledgeOfJob,$attitude,$judgement
                        ,$employeePerformanceReviewShowScores,$reviewDescription);
                }

                if($this->checkIfAllReviewsAreSubmittedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)){
                    $isCompleted = 1;
                    if($employees->setIsCompletedFromEmployeeMonthlyReviewId($isCompleted,$employeeMonthlyReviewId)){
                        $this->notifyTrusteesOfMonthlyReviewSubmitted($schoolId,$employeeMonthlyReviewId);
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

    public function listOfAllEmployees($isDeleted)
    {
        try {
            $queryListOfEmployees = "select * from employees where is_deleted = $isDeleted
            order by date_created desc;";
            $responseListOfEmployees = array();
            $user = new user();
            $school = new school();

            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];
                $userPrimeId = $row['user_prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
                $userAccountId = $row['user_account_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userIsOnline = $user->isUserOnline($userId);

                array_push($responseListOfEmployees, array(
                    'employee_id' => $employeeId,
                    'user_name' => $userName,
                    'user_has_image' => $userHasImage,
                    'user_image_link' => $userImageLink,
                    'user_abb' => $userAbb,
                    'job_title' => $jobTitle,
                    'user_is_online' => $userIsOnline,
                    'school_title' => $schoolTitle
                ));
            }

            if (isset($responseListOfEmployees)) {
                return $responseListOfEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolEmployees($schoolId, $isDeleted)
    {
        try {
            $users = new user();
            $employee = new employees();

            $queryListOfEmployees = "select employee_id, user_prime_id, user_account_id, user_sub_account_type 
            from employees where is_deleted = $isDeleted and school_id = $schoolId order by date_created desc;";
            $responseListOfEmployees = array();
            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];
                $employeeUserPrimeId = $row['user_prime_id'];
                $employeeUserAccountId = $row['user_account_id'];
                $employeeUserSubAccountType = $row['user_sub_account_type'];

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

                array_push($responseListOfEmployees, array(
                    '1' => $employeeId,
                    '2' => $userName,
                    '3' => $userAbb,
                    '4' => $userLastSeen,
                    '5' => $employeeUserSubAccountType,
                    '6' => $userHasImage,
                    '7' => $userImageLink,
                    '8' => $userIsOnline,
                    '9' => $employeeIsPresentToday,
                    'a' => $jobTitle
                ));
            }

            if (isset($responseListOfEmployees)) {
                return $responseListOfEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllSchoolEmployees($schoolId)
    {
        try {
            $isDeleted = 0;
            $queryListOfEmployees = "select employee_id,user_prime_id,user_account_id,user_sub_account_type 
            from employees where is_deleted = $isDeleted and school_id = $schoolId order by date_created desc;";
            $responseListOfEmployees = array();
            $user = new user();
            $attendance = new attendance();

            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];
                $userPrimeId = $row['user_prime_id'];
                $userAccountId = $row['user_account_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);

                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                $userIsOnline = $user->isUserOnline($userId);
                if($userIsOnline){
                    $userIsOnline = 1;
                }else{
                    $userIsOnline = 0;
                }

                array_push($responseListOfEmployees, array(
                    '1' => $employeeId,
                    '2' => $userName,
                    '3' => $jobTitle,
                    '4' => $userHasImage,
                    '5' => $userImageLink,
                    '6' => $userAbb,
                    '7' => $userSubAccountType,
                    '8' => $userIsOnline,
                    '9' => $attendanceToday
                ));
            }

            if (isset($responseListOfEmployees)) {
                return $responseListOfEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSupervisorPerformanceReviews($schoolId,$employeeId,$isMy)
    {
        try {
            $user = new user();
            $employees = new employees();
            $attendance = new attendance();
            $subscription = new subscription();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);

            if($hasEmployeePerformanceReviews > 0){
                $responseListOfEmployeesReviews = array();

                $queryListOfEmployeesReviews = "select employee_performance_review_id, supervisor_employee_id,
                employee_id, employee_monthly_review_id, review_title, is_submitted,
                review_date, attendance_and_punctuality, communication_skill, appearance,
                productivity, work_quantity, work_quality, work_consistency, knowledge_of_job, attitude, judgement, review_description
                from employee_performance_review where supervisor_employee_id = $employeeId and school_id = $schoolId
                order by date_created desc;";

                $resultListOfEmployeesReviews = mysqli_query($this->con, $queryListOfEmployeesReviews);
                while ($row = mysqli_fetch_array($resultListOfEmployeesReviews)) {
                    $employeePerformanceReviewId = $row['employee_performance_review_id'];
                    $currentSupervisorEmployeeId = $row['supervisor_employee_id'];
                    $employeeId = $row['employee_id'];
                    $employeeMonthlyReviewId = $row['employee_monthly_review_id'];
                    $reviewTitle = $row['review_title'];
                    $reviewDescription = $row['review_description'];
                    $isSubmitted = $row['is_submitted'];
                    $reviewDate = $row['review_date'];

                    $attendanceAndPunctuality = $row['attendance_and_punctuality'];
                    $communicationSkill = $row['communication_skill'];
                    $appearance = $row['appearance'];
                    $productivity = $row['productivity'];
                    $workQuantity = $row['work_quantity'];
                    $workQuality = $row['work_quality'];
                    $workConsistency = $row['work_consistency'];
                    $knowledgeOfJob = $row['knowledge_of_job'];
                    $attitude = $row['attitude'];
                    $judgement = $row['judgement'];

                    $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorImageLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorAbb = $user->getOfficialUserAbb($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

                    $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                    $employeeMonthlyReviewTitle = $this->getTitleFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                    $monthlyReviewDate = $employees->getDateCreatedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                    $date = $monthlyReviewDate;
                    $date = new DateTime($date);
                    $dateYear = $date->format('Y');
                    $dateMonth = $date->format('m');
                    if($dateMonth > 1){
                        $dateMonth = $dateMonth - 1;
                        $attendanceStartDate = $dateYear."-".$dateMonth."-01";
                    }else{
                        $dateYear = $dateYear - 1;
                        $attendanceStartDate = $dateYear."-01-01";
                    }

                    $attendanceEndDate = new DateTime($date);
                    $attendanceEndDate = $attendanceEndDate->format("Y-m-d");

                    $attendanceTotal = $attendance->getEmployeeAttendanceTotalBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);
                    $attendancePresent = $attendance->getEmployeeAttendancePresentBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);

                    $reviewDate = new DateTime($reviewDate);
                    $reviewDate = $reviewDate->format('jS F l');

                    $reviewDateTag = getTimeAgo($reviewDate);
                    $showScores = 1;

                    if($isMy > 0){
                        array_push($responseListOfEmployeesReviews, array(
                            '1' => $employeePerformanceReviewId,
                            '2' => $userName,
                            '3' => $userHasImage,
                            '4' => $userImageLink,
                            '5' => $userAbb,
                            '6' => $userSubAccountType,
                            'c' => $jobTitle,
                            'd' => $employeeMonthlyReviewTitle,
                            'e' => $reviewTitle,
                            'f' => $isSubmitted,
                            'g' => $attendanceAndPunctuality,
                            'h' => $communicationSkill,
                            'i' => $appearance,
                            'j' => $productivity,
                            'k' => $workQuantity,
                            'l' => $workQuality,
                            'm' => $workConsistency,
                            'n' => $knowledgeOfJob,
                            'o' => $attitude,
                            'p' => $judgement,
                            'r' => $reviewDate,
                            's' => $reviewDateTag,
                            't' => $attendanceTotal,
                            'u' => $attendancePresent,
                            'v' => $showScores,
                            'w' => $reviewDescription
                        ));
                    }else{
                        array_push($responseListOfEmployeesReviews, array(
                            '1' => $employeePerformanceReviewId,
                            '2' => $userName,
                            '3' => $userHasImage,
                            '4' => $userImageLink,
                            '5' => $userAbb,
                            '6' => $userSubAccountType,
                            '7' => $userSupervisorName,
                            '8' => $userSupervisorHasImage,
                            '9' => $userSupervisorImageLink,
                            'a' => $userSupervisorAbb,
                            'b' => $userSupervisorSubAccountType,
                            'c' => $jobTitle,
                            'd' => $employeeMonthlyReviewTitle,
                            'e' => $reviewTitle,
                            'f' => $isSubmitted,
                            'g' => $attendanceAndPunctuality,
                            'h' => $communicationSkill,
                            'i' => $appearance,
                            'j' => $productivity,
                            'k' => $workQuantity,
                            'l' => $workQuality,
                            'm' => $workConsistency,
                            'n' => $knowledgeOfJob,
                            'o' => $attitude,
                            'p' => $judgement,
                            'r' => $reviewDate,
                            's' => $reviewDateTag,
                            't' => $attendanceTotal,
                            'u' => $attendancePresent,
                            'v' => $showScores,
                            'w' => $reviewDescription
                        ));
                    }
                }

                if (isset($responseListOfEmployeesReviews)) {
                    return $responseListOfEmployeesReviews;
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

    public function listOfIndividualEmployeePerformanceReviews($schoolId,$employeeId,$isMy)
    {
        try {
            $user = new user();
            $employees = new employees();
            $attendance = new attendance();
            $subscription = new subscription();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);
            $employeePerformanceReviewShow = $subscription->getEmployeePerformanceReviewShowFromSubscriptionClientId($subscriptionClientId);
            $employeePerformanceReviewShowScores = $subscription->getEmployeePerformanceReviewShowScoresFromSubscriptionClientId($subscriptionClientId);

            if($hasEmployeePerformanceReviews > 0){
                $responseListOfEmployeesReviews = array();

                if($isMy > 0 && $employeePerformanceReviewShow == 0){
                    return false;
                }else{
                    $queryListOfEmployeesReviews = "select employee_performance_review_id, supervisor_employee_id,
                    employee_id, employee_monthly_review_id, review_title, is_submitted,
                    review_date, attendance_and_punctuality, communication_skill, appearance,
                    productivity, work_quantity, work_quality, work_consistency, knowledge_of_job, attitude, judgement, review_description
                    from employee_performance_review where employee_id = $employeeId order by date_created desc;";

                    $resultListOfEmployeesReviews = mysqli_query($this->con, $queryListOfEmployeesReviews);
                    while ($row = mysqli_fetch_array($resultListOfEmployeesReviews)) {
                        $employeePerformanceReviewId = $row['employee_performance_review_id'];
                        $currentSupervisorEmployeeId = $row['supervisor_employee_id'];
                        $employeeId = $row['employee_id'];
                        $employeeMonthlyReviewId = $row['employee_monthly_review_id'];
                        $reviewTitle = $row['review_title'];
                        $reviewDescription = $row['review_description'];
                        $isSubmitted = $row['is_submitted'];
                        $reviewDate = $row['review_date'];

                        $attendanceAndPunctuality = $row['attendance_and_punctuality'];
                        $communicationSkill = $row['communication_skill'];
                        $appearance = $row['appearance'];
                        $productivity = $row['productivity'];
                        $workQuantity = $row['work_quantity'];
                        $workQuality = $row['work_quality'];
                        $workConsistency = $row['work_consistency'];
                        $knowledgeOfJob = $row['knowledge_of_job'];
                        $attitude = $row['attitude'];
                        $judgement = $row['judgement'];

                        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
                        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
                        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
                        $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                        $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                        $userSupervisorImageLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                        $userSupervisorAbb = $user->getOfficialUserAbb($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

                        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
                        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
                        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

                        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                        $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                        $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                        $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                        $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                        $employeeMonthlyReviewTitle = $this->getTitleFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                        $monthlyReviewDate = $employees->getDateCreatedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                        $date = $monthlyReviewDate;
                        $date = new DateTime($date);
                        $dateYear = $date->format('Y');
                        $dateMonth = $date->format('m');
                        if($dateMonth > 1){
                            $dateMonth = $dateMonth - 1;
                            $attendanceStartDate = $dateYear."-".$dateMonth."-01";
                        }else{
                            $dateYear = $dateYear - 1;
                            $attendanceStartDate = $dateYear."-01-01";
                        }

                        $attendanceEndDate = new DateTime($date);
                        $attendanceEndDate = $attendanceEndDate->format("Y-m-d");

                        $attendanceTotal = $attendance->getEmployeeAttendanceTotalBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);
                        $attendancePresent = $attendance->getEmployeeAttendancePresentBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);

                        $reviewDate = new DateTime($reviewDate);
                        $reviewDate = $reviewDate->format('jS F l');

                        $reviewDateTag = getTimeAgo($reviewDate);

                        if($isMy > 0 && $employeePerformanceReviewShowScores == 0){
                            $showScores = 0;
                            array_push($responseListOfEmployeesReviews, array(
                                '1' => $employeePerformanceReviewId,
                                '7' => $userSupervisorName,
                                '8' => $userSupervisorHasImage,
                                '9' => $userSupervisorImageLink,
                                'a' => $userSupervisorAbb,
                                'b' => $userSupervisorSubAccountType,
                                'd' => $employeeMonthlyReviewTitle,
                                'e' => $reviewTitle,
                                'f' => $isSubmitted,
                                'r' => $reviewDate,
                                's' => $reviewDateTag,
                                't' => $attendanceTotal,
                                'u' => $attendancePresent,
                                'v' => $showScores,
                                'w' => $reviewDescription
                            ));
                        }else{
                            $showScores = 1;
                            array_push($responseListOfEmployeesReviews, array(
                                '1' => $employeePerformanceReviewId,
                                '2' => $userName,
                                '3' => $userHasImage,
                                '4' => $userImageLink,
                                '5' => $userAbb,
                                '6' => $userSubAccountType,
                                '7' => $userSupervisorName,
                                '8' => $userSupervisorHasImage,
                                '9' => $userSupervisorImageLink,
                                'a' => $userSupervisorAbb,
                                'b' => $userSupervisorSubAccountType,
                                'c' => $jobTitle,
                                'd' => $employeeMonthlyReviewTitle,
                                'e' => $reviewTitle,
                                'f' => $isSubmitted,
                                'g' => $attendanceAndPunctuality,
                                'h' => $communicationSkill,
                                'i' => $appearance,
                                'j' => $productivity,
                                'k' => $workQuantity,
                                'l' => $workQuality,
                                'm' => $workConsistency,
                                'n' => $knowledgeOfJob,
                                'o' => $attitude,
                                'p' => $judgement,
                                'r' => $reviewDate,
                                's' => $reviewDateTag,
                                't' => $attendanceTotal,
                                'u' => $attendancePresent,
                                'v' => $showScores,
                                'w' => $reviewDescription
                            ));
                        }
                    }

                    if (isset($responseListOfEmployeesReviews)) {
                        return $responseListOfEmployeesReviews;
                    } else {
                        return false;
                    }
                }
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEmployeesPerformanceReviews($schoolId,$employeeMonthlyReviewId)
    {
        try {
            $user = new user();
            $employees = new employees();
            $attendance = new attendance();
            $subscription = new subscription();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);

            if($hasEmployeePerformanceReviews > 0){
                $responseListOfEmployeesReviews = array();

                $queryListOfEmployeesReviews = "select employee_performance_review_id, supervisor_employee_id,
                employee_id, review_title, is_submitted, review_date, attendance_and_punctuality, communication_skill, appearance,
                productivity, work_quantity, work_quality, work_consistency, knowledge_of_job, attitude, judgement, review_description
                from employee_performance_review where employee_monthly_review_id = $employeeMonthlyReviewId order by date_created desc;";

                $resultListOfEmployeesReviews = mysqli_query($this->con, $queryListOfEmployeesReviews);
                while ($row = mysqli_fetch_array($resultListOfEmployeesReviews)) {
                    $employeePerformanceReviewId = $row['employee_performance_review_id'];
                    $currentSupervisorEmployeeId = $row['supervisor_employee_id'];
                    $employeeId = $row['employee_id'];;
                    $reviewTitle = $row['review_title'];
                    $reviewDescription = $row['review_description'];
                    $isSubmitted = $row['is_submitted'];
                    $reviewDate = $row['review_date'];

                    $attendanceAndPunctuality = $row['attendance_and_punctuality'];
                    $communicationSkill = $row['communication_skill'];
                    $appearance = $row['appearance'];
                    $productivity = $row['productivity'];
                    $workQuantity = $row['work_quantity'];
                    $workQuality = $row['work_quality'];
                    $workConsistency = $row['work_consistency'];
                    $knowledgeOfJob = $row['knowledge_of_job'];
                    $attitude = $row['attitude'];
                    $judgement = $row['judgement'];

                    $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorImageLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorAbb = $user->getOfficialUserAbb($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

                    $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                    $employeeMonthlyReviewTitle = "";

                    $monthlyReviewDate = $employees->getDateCreatedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                    $date = $monthlyReviewDate;
                    $date = new DateTime($date);
                    $dateYear = $date->format('Y');
                    $dateMonth = $date->format('m');
                    if($dateMonth > 1){
                        $dateMonth = $dateMonth - 1;
                        $attendanceStartDate = $dateYear."-".$dateMonth."-01";
                    }else{
                        $dateYear = $dateYear - 1;
                        $attendanceStartDate = $dateYear."-01-01";
                    }

                    $attendanceEndDate = new DateTime($date);
                    $attendanceEndDate = $attendanceEndDate->format("Y-m-d");

                    $attendanceTotal = $attendance->getEmployeeAttendanceTotalBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);
                    $attendancePresent = $attendance->getEmployeeAttendancePresentBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);

                    $reviewDate = new DateTime($reviewDate);
                    $reviewDate = $reviewDate->format('jS F l');

                    $reviewDateTag = getTimeAgo($reviewDate);

                    $showScores = 1;
                    array_push($responseListOfEmployeesReviews, array(
                        '1' => $employeePerformanceReviewId,
                        '2' => $userName,
                        '3' => $userHasImage,
                        '4' => $userImageLink,
                        '5' => $userAbb,
                        '6' => $userSubAccountType,
                        '7' => $userSupervisorName,
                        '8' => $userSupervisorHasImage,
                        '9' => $userSupervisorImageLink,
                        'a' => $userSupervisorAbb,
                        'b' => $userSupervisorSubAccountType,
                        'c' => $jobTitle,
                        'd' => $employeeMonthlyReviewTitle,
                        'e' => $reviewTitle,
                        'f' => $isSubmitted,
                        'g' => $attendanceAndPunctuality,
                        'h' => $communicationSkill,
                        'i' => $appearance,
                        'j' => $productivity,
                        'k' => $workQuantity,
                        'l' => $workQuality,
                        'm' => $workConsistency,
                        'n' => $knowledgeOfJob,
                        'o' => $attitude,
                        'p' => $judgement,
                        'r' => $reviewDate,
                        's' => $reviewDateTag,
                        't' => $attendanceTotal,
                        'u' => $attendancePresent,
                        'v' => $showScores,
                        'w' => $reviewDescription
                    ));
                }

                if (isset($responseListOfEmployeesReviews)) {
                    return $responseListOfEmployeesReviews;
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

    public function listOfSchoolEmployeesMonthlyPerformanceReviews($schoolId)
    {
        try {
            $user = new user();
            $employees = new employees();
            $attendance = new attendance();
            $subscription = new subscription();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);

            if($hasEmployeePerformanceReviews > 0){
                $responseListOfEmployeesReviews = array();

                $queryListOfEmployeesReviews = "select employee_performance_review_id, supervisor_employee_id,
                employee_id, employee_monthly_review_id, review_title, is_submitted,
                review_date, attendance_and_punctuality, communication_skill, appearance,
                productivity, work_quantity, work_quality, work_consistency, knowledge_of_job, attitude, judgement,review_description
                from employee_performance_review where school_id = $schoolId order by date_created desc;";

                $resultListOfEmployeesReviews = mysqli_query($this->con, $queryListOfEmployeesReviews);
                while ($row = mysqli_fetch_array($resultListOfEmployeesReviews)) {
                    $employeePerformanceReviewId = $row['employee_performance_review_id'];
                    $currentSupervisorEmployeeId = $row['supervisor_employee_id'];
                    $employeeId = $row['employee_id'];
                    $employeeMonthlyReviewId = $row['employee_monthly_review_id'];
                    $reviewTitle = $row['review_title'];
                    $reviewDescription = $row['review_description'];
                    $isSubmitted = $row['is_submitted'];
                    $reviewDate = $row['review_date'];

                    $attendanceAndPunctuality = $row['attendance_and_punctuality'];
                    $communicationSkill = $row['communication_skill'];
                    $appearance = $row['appearance'];
                    $productivity = $row['productivity'];
                    $workQuantity = $row['work_quantity'];
                    $workQuality = $row['work_quality'];
                    $workConsistency = $row['work_consistency'];
                    $knowledgeOfJob = $row['knowledge_of_job'];
                    $attitude = $row['attitude'];
                    $judgement = $row['judgement'];

                    $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
                    $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorImageLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
                    $userSupervisorAbb = $user->getOfficialUserAbb($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

                    $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
                    $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
                    $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                    $employeeMonthlyReviewTitle = $this->getTitleFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                    $monthlyReviewDate = $employees->getDateCreatedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

                    $date = $monthlyReviewDate;
                    $date = new DateTime($date);
                    $dateYear = $date->format('Y');
                    $dateMonth = $date->format('m');
                    if($dateMonth > 1){
                        $dateMonth = $dateMonth - 1;
                        $attendanceStartDate = $dateYear."-".$dateMonth."-01";
                    }else{
                        $dateYear = $dateYear - 1;
                        $attendanceStartDate = $dateYear."-01-01";
                    }

                    $attendanceEndDate = new DateTime($date);
                    $attendanceEndDate = $attendanceEndDate->format("Y-m-d");

                    $attendanceTotal = $attendance->getEmployeeAttendanceTotalBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);
                    $attendancePresent = $attendance->getEmployeeAttendancePresentBetweenTwoDates($attendanceStartDate,$attendanceEndDate,$employeeId);

                    $reviewDate = new DateTime($reviewDate);
                    $reviewDate = $reviewDate->format('jS F l');

                    $reviewDateTag = getTimeAgo($reviewDate);

                    $showScores = 1;
                    array_push($responseListOfEmployeesReviews, array(
                        '1' => $employeePerformanceReviewId,
                        '2' => $userName,
                        '3' => $userHasImage,
                        '4' => $userImageLink,
                        '5' => $userAbb,
                        '6' => $userSubAccountType,
                        '7' => $userSupervisorName,
                        '8' => $userSupervisorHasImage,
                        '9' => $userSupervisorImageLink,
                        'a' => $userSupervisorAbb,
                        'b' => $userSupervisorSubAccountType,
                        'c' => $jobTitle,
                        'd' => $employeeMonthlyReviewTitle,
                        'e' => $reviewTitle,
                        'f' => $isSubmitted,
                        'g' => $attendanceAndPunctuality,
                        'h' => $communicationSkill,
                        'i' => $appearance,
                        'j' => $productivity,
                        'k' => $workQuantity,
                        'l' => $workQuality,
                        'm' => $workConsistency,
                        'n' => $knowledgeOfJob,
                        'o' => $attitude,
                        'p' => $judgement,
                        'r' => $reviewDate,
                        's' => $reviewDateTag,
                        't' => $attendanceTotal,
                        'u' => $attendancePresent,
                        'v' => $showScores,
                        'w' => $reviewDescription
                    ));
                }

                if (isset($responseListOfEmployeesReviews)) {
                    return $responseListOfEmployeesReviews;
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

    public function getTitleFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM employee_monthly_reviews WHERE employee_monthly_review_id = ?;");
            $stmt->bind_param("i", $employeeMonthlyReviewId);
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

    public function getEmployeeRegIdFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_reg_id FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeRegId);
                $stmt->fetch();
                $stmt->close();
                return $employeeRegId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmployeeAutoAttendanceFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enable_auto_attendance FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeAutoAttendance);
                $stmt->fetch();
                $stmt->close();
                return $employeeAutoAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasHourlyAttendanceFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_hourly_attendance FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasHourlyAttendance);
                $stmt->fetch();
                $stmt->close();
                return $hasHourlyAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasPerformanceReviewsFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_performance_reviews FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasPerformanceReviews);
                $stmt->fetch();
                $stmt->close();
                return $hasPerformanceReviews;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmployeeSexFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_sex FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeSex);
                $stmt->fetch();
                $stmt->close();
                return $employeeSex;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEnableAutoAttendanceFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT enable_auto_attendance FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($enableAutoAttendance);
                $stmt->fetch();
                $stmt->close();
                return $enableAutoAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAltHasSupervisorFromEmployeeId($employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_supervisor_id FROM employee_supervisors 
            WHERE employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $employeeId,$isDeleted);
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

    public function getHasSupervisorFromEmployeeId($employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_supervisor_id FROM employee_supervisors 
            WHERE employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $employeeId,$isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return 1;
                } else {
                    // user not existed
                    $stmt->close();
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

    public function getSupervisorEmployeeIdFromEmployeeId($employeeId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT supervisor_employee_id FROM employee_supervisors 
            WHERE employee_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $employeeId,$isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($currentSupervisorEmployeeId);
                $stmt->fetch();
                $stmt->close();
                return $currentSupervisorEmployeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmployeeIdFromSupervisorEmployeeId($employeeSupervisorId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM employee_supervisors 
            WHERE supervisor_employee_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $employeeSupervisorId,$isDeleted);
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

    public function createEmployee($staffUserPrimeId, $staffId, $staffUserSubAccountType, $schoolId, $employeeRegId,
                                   $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                   $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $dateOfBirth)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO employees (school_id, user_prime_id, user_account_id,user_sub_account_type,employee_reg_id,
            shift_start_time,shift_end_time,number_of_working_hours,enable_auto_attendance,has_hourly_attendance,has_performance_reviews,employee_sex,
            date_of_birth,is_deleted, date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("iiissssiiiississ", $schoolId, $staffUserPrimeId, $staffId,$staffUserSubAccountType,$employeeRegId,$shiftStartTime,$shiftEndTime,
                $numberOfWorkingHours,$enableAutoAttendance,$hasHourlyAttendance,$hasPerformanceReviews,$employeeSex,$dateOfBirth, $isDeleted,
                $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $employeeId = mysqli_insert_id($this->con);
                $user = new user();
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($staffUserSubAccountType);

                switch($userAccountType) {
                    case "teacher": {
                        $teacher = new teacher();
                        $teacher->setEmployeeIdFromTeacherId($staffId, $employeeId);
                    }break;

                    case "staff": {
                        $staff = new staff();
                        $staff->setEmployeeIdFromStaffId($staffId, $employeeId);
                    }break;

                    case "principal": {
                        $principal = new principal();
                        $principal->setEmployeeIdFromPrincipalId($staffId, $employeeId);
                    }break;
                }

                $salary = new salary();
                $salary->createBlankEmployeeSalaryTemplate($schoolId, $employeeId);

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

    public function createUpdateEmployeeSupervisor($schoolId, $employeeId, $currentSupervisorEmployeeId,$isDeleted)
    {
        try {
            if($this->employeeExistsInEmployeeSupervisor($employeeId)){
                $employeeSupervisorId = $this->getEmployeeSupervisorIdFromEmployeeId($employeeId);
                /* Update */
                try {
                    $stmt = $this->con->prepare("UPDATE employee_supervisors SET employee_id = ?, supervisor_employee_id = ?, is_deleted = ?,
                    date_modified = ? WHERE employee_supervisors.employee_supervisor_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("iiisi", $employeeId, $currentSupervisorEmployeeId, $isDeleted,
                        $dateModified, $employeeSupervisorId);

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
            }else{
                /* Create */
                try {
                    $stmt = $this->con->prepare("INSERT INTO employee_supervisors (employee_id, supervisor_employee_id, 
                    school_id,is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $isDeleted = 0;
                    $stmt->bind_param("iiiiss",$employeeId, $currentSupervisorEmployeeId, $schoolId,
                        $isDeleted , $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateEmployee($employeeId,$employeeUserAccountId, $employeeUserPrimeId, $employeeUserSubAccountType, $employeeRegId,
                                   $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                   $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $dateOfBirth)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employees SET user_account_id = ?, user_prime_id = ?, user_sub_account_type = ?,
            employee_reg_id = ?,shift_start_time = ?,shift_end_time = ?,number_of_working_hours = ?,
            enable_auto_attendance = ?, has_hourly_attendance = ?, has_performance_reviews = ?, employee_sex = ?, 
            date_of_birth = ?,date_modified = ? WHERE employees.employee_id = ?;");
            $dateModified = getServerTimeComplete();

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $shiftStartTime = new DateTime($shiftStartTime);
            $shiftStartTime = $shiftStartTime->format('H:i:s.u');

            $shiftEndTime = new DateTime($shiftEndTime);
            $shiftEndTime = $shiftEndTime->format('H:i:s.u');

            $stmt->bind_param("iissssiiiisssi", $employeeUserAccountId, $employeeUserPrimeId, $employeeUserSubAccountType, $employeeRegId,
                $shiftStartTime, $shiftEndTime, $numberOfWorkingHours,
                $enableAutoAttendance, $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,$dateOfBirth, $dateModified, $employeeId);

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

    public function setIsDeletedFromEmployeeId($isDeleted, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employees SET is_deleted = ?, date_modified = ? WHERE employee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $employeeId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPrimeIdFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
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

    public function getUserAccountIdFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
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

    public function getUserSubAccountTypeFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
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

    public function getEmployeeIsPresentTodayText($employeeId,$employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType)
    {
        $holiday = new holiday();
        $attendance = new attendance();
        $todayDate = getTodayDate();
        $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);

        if ($isHoliday) {
            $holidayId = $holiday->getHolidayIdFromDate($todayDate, $employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
            $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
            $attendanceText = "On holiday - ".$holidayTitle;
        } else {
            switch($attendance->employeeDailyAttendanceForToday($employeeId)){
                case 0:{
                    $attendanceText = "Absent";
                }break;

                case 1:{
                    $attendanceText = "Present";
                }break;

                case 2:{
                    $attendanceText = "Late";
                }break;

                case 3:{
                    $attendanceText = "Attendance pending";
                }break;

                case 4:{
                    $attendanceText = "Holiday";
                }break;

                case 5:{
                    $attendanceText = "NA";
                }break;

                default:{
                    $attendanceText = "NA";
                }break;
            }
        }
        return $attendanceText;
    }

    public function getNumberOfShiftHoursFromEmployeeId($employeeId)
    {
        try {
            $shiftStartTime = $this->getShiftStartTimeFromEmployeeId($employeeId);
            $shiftEndTime = $this->getShiftEndTimeFromEmployeeId($employeeId);
            $shiftNumberOfHours = round((strtotime($shiftEndTime) - strtotime($shiftStartTime)) / (60 * 60));
            return $shiftNumberOfHours;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getShiftEndTimeFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT shift_end_time FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($shiftEndTime);
                $stmt->fetch();
                $stmt->close();
                return $shiftEndTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getShiftStartTimeFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT shift_start_time FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($shiftStartTime);
                $stmt->fetch();
                $stmt->close();
                return $shiftStartTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function monthlyEmployeePerformanceReviewCreationCheck()
    {
        /* Run on the First of every month*/
        try {
            $queryListOfClients = "SELECT subscription_client_id, school_id, date_created, employee_review_interval 
            FROM subscription_clients where is_active = 1 and has_employee_performance_reviews = 1 ORDER BY date_created DESC;";
            $resultListOfClients = mysqli_query($this->con, $queryListOfClients);
            while ($row = mysqli_fetch_array($resultListOfClients)) {
                $subscriptionClientId = $row['subscription_client_id'];
                $schoolId = $row['school_id'];
                $dateCreated = $row['date_created'];
                $employeeReviewInterval = $row['employee_review_interval'];
                if($this->clientExistsInEmployeeMonthlyReview($subscriptionClientId)){
                    $dateCreatedLastEmployeeMonthlyReview = $this->getDateCreatedLastEmployeeMonthlyReviewFromSubscriptionClientId($subscriptionClientId);
                    $remadeDateCreated = new DateTime($dateCreatedLastEmployeeMonthlyReview);
                    $reviewIntervalDate = $remadeDateCreated->modify('+'.$employeeReviewInterval.' month');
                    $todayDate = getTodayDate();
                    $todayDate = new DateTime($todayDate);
                    if(strtotime($todayDate) > strtotime($reviewIntervalDate)){
                        /* Create entry*/
                        $title = date("F", strtotime($todayDate))."'s "."performance reviews";
                        try {
                            $stmt = $this->con->prepare("INSERT INTO employee_monthly_reviews (subscription_client_id, title, 
                            school_id, date_created,is_completed) VALUES (?,?,?,?,?);");
                            $dateCreated = getServerTimeComplete();
                            $isCompleted = 0;
                            $stmt->bind_param("isisi", $subscriptionClientId, $title, $schoolId,$dateCreated,$isCompleted);
                            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                            if ($stmt->execute()) {
                                $employeeMonthlyReviewsId = mysqli_insert_id($this->con);
                                $stmt->close();

                                $this->initializeEmployeePerformanceReviews($employeeMonthlyReviewsId,$schoolId,$title);
                            } else {
                                $stmt->close();
                            }
                        } catch (Exception $e) {
                            echo 'Caught exception: ', $e->getMessage(), "\n";
                        }
                    }
                }else{
                    $remadeDateCreated = new DateTime($dateCreated);
                    $firstOfMonthDateCreated = $remadeDateCreated->format('Y-m-01');
                    $firstOfMonthDateCreated = new DateTime($firstOfMonthDateCreated);
                    $reviewIntervalDate = $firstOfMonthDateCreated->modify('+'.$employeeReviewInterval.' month');
                    $todayDate = getTodayDate();
                    $todayDate = new DateTime($todayDate);
                    if(strtotime($todayDate) > strtotime($reviewIntervalDate)){
                        /* Create entry*/
                        $title = date("F", strtotime($todayDate))."'s "."performance reviews";
                        try {
                            $stmt = $this->con->prepare("INSERT INTO employee_monthly_reviews (subscription_client_id, title, 
                            school_id, date_created,is_completed) VALUES (?,?,?,?,?);");
                            $dateCreated = getServerTimeComplete();
                            $isCompleted = 0;
                            $stmt->bind_param("isisi", $subscriptionClientId, $title, $schoolId,$dateCreated,$isCompleted);
                            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                            if ($stmt->execute()) {
                                $employeeMonthlyReviewsId = mysqli_insert_id($this->con);
                                $stmt->close();
                                $this->initializeEmployeePerformanceReviews($employeeMonthlyReviewsId,$schoolId,$title);
                            } else {
                                $stmt->close();
                            }
                        } catch (Exception $e) {
                            echo 'Caught exception: ', $e->getMessage(), "\n";
                        }
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private function initializeEmployeePerformanceReviews($employeeMonthlyReviewsId, $schoolId,$title)
    {
        $isDeleted = 0;
        $hasPerformanceReviews = 1;
        $queryListOfEmployees = "SELECT employee_id, user_prime_id, user_account_id, user_sub_account_type FROM employees 
        where is_deleted = $isDeleted and school_id = $schoolId and has_performance_reviews = $hasPerformanceReviews 
        ORDER BY date_created DESC;";
        $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
        while ($row = mysqli_fetch_array($resultListOfEmployees)) {
            $employeeId = $row['employee_id'];
            $hasSupervisor = $this->getHasSupervisorFromEmployeeId($employeeId);
            if($hasSupervisor > 1){
                $employeeSupervisorId = $this->getNonDeletedEmployeeSupervisorIdFromEmployeeId($employeeId);
                $currentSupervisorEmployeeId = $this->getSupervisorEmployeeIdFromEmployeeSupervisorId($employeeSupervisorId);
                $employeeUserPrimeId = $row['user_prime_id'];
                $employeeUserAccountId = $row['user_account_id'];
                $employeeUserSubAccountType = $row['user_sub_account_type'];

                try {
                    $stmt = $this->con->prepare("INSERT INTO employee_performance_review (employee_supervisor_id,supervisor_employee_id,employee_id,
                    employee_monthly_review_id,school_id,review_date,is_submitted,review_title,review_description,attendance_and_punctuality,communication_skill,
                    appearance,productivity,work_quantity,work_quality,work_consistency,knowledge_of_job,attitude,judgement,date_created,date_modified) 
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $isSubmitted = 0;
                    $reviewTitle = "";
                    $reviewDescription = "";
                    $attendanceAndPunctuality = 0;
                    $communicationSkill = 0;
                    $appearance = 0;
                    $productivity = 0;
                    $workQuantity = 0;
                    $workQuality = 0;
                    $workConsistency = 0;
                    $knowledgeOfJob = 0;
                    $attitude = 0;
                    $judgement = 0;

                    $stmt->bind_param("iiiiisissiiiiiiiiiiss", $employeeSupervisorId, $currentSupervisorEmployeeId,$employeeId,$employeeMonthlyReviewsId,
                        $schoolId,$dateCreated,$isSubmitted,$reviewTitle,$reviewDescription,$attendanceAndPunctuality,$communicationSkill,
                        $appearance,$productivity,$workQuantity,$workQuality,$workConsistency,$knowledgeOfJob,$attitude,$judgement,$dateCreated,$dateCreated);
                    // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    if ($stmt->execute()) {
                        $stmt->close();

                        $supervisorEmployeeUserPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
                        $supervisorEmployeeUserAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
                        $supervisorEmployeeUserSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);

                        $this->notifySupervisorOfActiveEmployeePerformanceReview($schoolId,$title,$supervisorEmployeeUserPrimeId,$supervisorEmployeeUserAccountId,
                            $supervisorEmployeeUserSubAccountType,$employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);

                    } else {
                        $stmt->close();
                    }
                } catch (Exception $e) {
                    echo 'Caught exception: ', $e->getMessage(), "\n";
                }
            }
        }
    }

    private function getNonDeletedEmployeeSupervisorIdFromEmployeeId($employeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_supervisor_id FROM employee_supervisors
            WHERE employee_id = ? and is_deleted = ?;");
            $stmt->bind_param("i", $employeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeSupervisorId);
                $stmt->fetch();
                $stmt->close();
                return $employeeSupervisorId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function clientExistsInEmployeeMonthlyReview($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_monthly_review_id FROM employee_monthly_reviews 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if($stmt->execute()){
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
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function userExistsNonDeletedInEmployeeFromUserDetails($userPrimeId,$userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_id FROM employees WHERE user_prime_id= ? AND 
            user_account_id = ? and user_sub_account_type = ? and is_deleted = ?;");
            $stmt->bind_param("iisi", $userPrimeId,$userAccountId, $userSubAccountType,$isDeleted);
            if($stmt->execute()){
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
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCreatedLastEmployeeMonthlyReviewFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $dateCreated = "";
            $queryListOfEmployeeMonthlyReviews = "SELECT date_created FROM employee_monthly_reviews 
            where subscription_client_id = $subscriptionClientId ORDER BY date_created DESC limit 1;";
            $resultListOfEmployeeMonthlyReviews = mysqli_query($this->con, $queryListOfEmployeeMonthlyReviews);
            while ($row = mysqli_fetch_array($resultListOfEmployeeMonthlyReviews)) {
                $dateCreated = $row['date_created'];
            }

            return $dateCreated;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSupervisorEmployeeIdFromEmployeeSupervisorId($employeeSupervisorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT supervisor_employee_id FROM employee_supervisors 
            WHERE employee_supervisor_id = ?;");
            $stmt->bind_param("i", $employeeSupervisorId);
            if ($stmt->execute()) {
                $stmt->bind_result($currentSupervisorEmployeeId);
                $stmt->fetch();
                $stmt->close();
                return $currentSupervisorEmployeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function employeeExistsInEmployeeSupervisor($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_supervisor_id FROM employee_supervisors 
            WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            $stmt->execute();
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEmployeeSupervisorIdFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_supervisor_id FROM employee_supervisors 
            WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeSupervisorId);
                $stmt->fetch();
                $stmt->close();
                return $employeeSupervisorId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEmployeeMonthlyReviewIdFromEmployeePerformanceReviewId($employeePerformanceReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_monthly_review_id 
            FROM employee_performance_review WHERE employee_performance_review_id = ?;");
            $stmt->bind_param("i", $employeePerformanceReviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeMonthlyReviewId);
                $stmt->fetch();
                $stmt->close();
                return $employeeMonthlyReviewId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSubscriptionClientIdFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_client_id 
            FROM employee_monthly_reviews WHERE employee_monthly_review_id = ?;");
            $stmt->bind_param("i", $employeeMonthlyReviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($subscriptionClientId);
                $stmt->fetch();
                $stmt->close();
                return $subscriptionClientId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEmployeeIdFromEmployeePerformanceReviewId($employeePerformanceReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id 
            FROM employee_performance_review WHERE employee_performance_review_id = ?;");
            $stmt->bind_param("i", $employeePerformanceReviewId);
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

    private function getSupervisorEmployeeIdFromEmployeePerformanceReviewId($employeePerformanceReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT supervisor_employee_id 
            FROM employee_performance_review WHERE employee_performance_review_id = ?;");
            $stmt->bind_param("i", $employeePerformanceReviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($currentSupervisorEmployeeId);
                $stmt->fetch();
                $stmt->close();
                return $currentSupervisorEmployeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfAllReviewsAreSubmittedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)
    {
        try {
            $incrementer = 0;
            $queryListOfEmployeePerformanceReviews = "SELECT is_submitted FROM employee_performance_review 
            where employee_monthly_review_id = $employeeMonthlyReviewId ORDER BY date_created DESC;";
            $resultListOfEmployeePerformanceReviews = mysqli_query($this->con, $queryListOfEmployeePerformanceReviews);
            while ($row = mysqli_fetch_array($resultListOfEmployeePerformanceReviews)) {
                $isSubmitted = $row['is_submitted'];
                if($isSubmitted > 0){
                    /* Do nothing */
                }else{
                    $incrementer = $incrementer + 1;
                }
            }

            if($incrementer > 0){
                return false;
            }else{
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsCompletedFromEmployeeMonthlyReviewId($isCompleted, $employeeMonthlyReviewId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_monthly_reviews SET is_completed = ? WHERE employee_monthly_review_id = ?;");
            $stmt->bind_param("ii", $isCompleted, $employeeMonthlyReviewId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType)
    {
        $user = new user();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch($userAccountType){
            case "teacher":{
                $jobTitle = $teacher->getTeacherJobTitleFromTeacherId($userAccountId);
            }break;

            case "staff":{
                $jobTitle = $staff->getStaffJobTitleFromStaffId($userAccountId);
            }break;

            case "principal":{
                $jobTitle = $principal->getPrincipalJobTitleFromPrincipalId($userAccountId);
            }break;

            default:{
                $jobTitle = $staff->getStaffJobTitleFromStaffId($userAccountId);
            }break;
        }

        return $jobTitle;
    }

    private function notifyTrusteesOfMonthlyReviewSubmitted($schoolId,$employeeMonthlyReviewId)
    {
        $user = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $title = $this->getTitleFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

        $typeId = "monthly_employees_reviews_submitted";

        $userIsPrime = true;

        $contentTitle = "All employee monthly reviews of ' ".$title." ' have been submitted - Monthly reviews submitted";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($school->getPrimeSchoolHasImage($schoolId)) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfEmployeePerformanceReviews = "SELECT trustee_id, user_prime_id, user_sub_account_type 
        FROM prime_trustee where school_id = $schoolId and is_deleted = $isDeleted ORDER BY date_created DESC;";
        $resultListOfEmployeePerformanceReviews = mysqli_query($this->con, $queryListOfEmployeePerformanceReviews);
        while ($row = mysqli_fetch_array($resultListOfEmployeePerformanceReviews)) {
            $trusteeId = $row['trustee_id'];
            $trusteeUserPrimeId = $row['user_prime_id'];
            $trusteeUserSubAccountType = $row['user_sub_account_type'];
            $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $trusteeUserId,
                $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                $trusteeUserSubAccountType);
        }
    }

    private function notifyEmployeeOfPerformanceReview($schoolId,$employeePerformanceReviewId,
                                                       $employeeId,$currentSupervisorEmployeeId,$reviewTitle,
                                                       $attendanceAndPunctuality,$communicationSkill,$appearance,$productivity,
                                                       $workQuantity,$workQuality,$workConsistency,$knowledgeOfJob,$attitude,
                                                       $judgement,$employeePerformanceReviewShowScores,$reviewDescription)
    {
        $user = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $employeeMonthlyReviewId = $this->getEmployeeMonthlyReviewIdFromEmployeePerformanceReviewId($employeePerformanceReviewId);
        $title = $this->getTitleFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);

        $typeId = "your_monthly_performance_review_submitted";

        $userIsPrime = true;

        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);

        $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
        $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

        $contentTitle = "Your performance review title ' ".$reviewTitle."' ' has been submitted by your supervisor - Periodic performance review submitted";
        $contentText = "Performance review is for the time period - ".$title.". The review was submitted by ".$userSupervisorName;

        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

        if ($userSupervisorHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $lines = array();

        if($employeePerformanceReviewShowScores > 0){
            $lines[0] = "Title - " . $reviewTitle;
            $lines[1] = "Attendance and Punctuality - " . $attendanceAndPunctuality."/10";
            $lines[2] = "Communication Skill - " . $communicationSkill."/10";
            $lines[3] = "Appearance - " . $appearance."/10";
            $lines[4] = "Productivity - " . $productivity."/10";
            $lines[5] = "Work quantity - " . $workQuantity."/10";
            $lines[6] = "Work quality - " . $workQuality."/10";
            $lines[7] = "Work consistency - " . $workConsistency."/10";
            $lines[8] = "Knowledge of job - " . $knowledgeOfJob."/10";
            $lines[9] = "Attitude - " . $attitude."/10";
            $lines[10] = "Judgement - " . $judgement."/10";
        }else{
            $lines[0] = "Title - " . $reviewTitle;
            $lines[1] = "Description - " . $reviewDescription;
        }

        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
            $userPrimeId, $userAccountId, $userSubAccountType);
    }

    private function notifySupervisorOfActiveEmployeePerformanceReview($schoolId,$title,$supervisorEmployeeUserPrimeId,
                                                                       $supervisorEmployeeUserAccountId, $supervisorEmployeeUserSubAccountType,
                                                                       $employeeUserPrimeId, $employeeUserAccountId,$employeeUserSubAccountType)
    {
        $user = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        
        $typeId = "review_employee_performance";

        $userIsPrime = true;

        $userEmployeeName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId,$employeeUserSubAccountType);
        $userEmployeeHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId,$employeeUserSubAccountType);

        $contentTitle = "The performance review of ".$userEmployeeName." for the time period of ' ".$title."' ' is now active. - Periodic performance review active";
        $contentText = "Kindly review and submit it as soon as possible";

        $supervisorEmployeeUserId = $user->getUserIdFromPrimeId($supervisorEmployeeUserPrimeId);

        if ($userEmployeeHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId,$employeeUserSubAccountType);;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $supervisorEmployeeUserId,
            $userIsPrime, $supervisorEmployeeUserPrimeId, $supervisorEmployeeUserAccountId,
            $supervisorEmployeeUserSubAccountType);
    }

    public function notifyEmployeeOfSupervisor($employeeId, $currentSupervisorEmployeeId)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_appointment";

        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
        
        $schoolId = $user->getSchoolIdFromUserPrimeId($userSupervisorPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        
        $userIsPrime = true;
        
        $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
        $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

        $contentTitle = $userSupervisorName." has been appointed as your supervisor - Supervisor appointed";
        $contentText = "Your supervisor will be able to periodically review your performance.";

        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

        if ($userSupervisorHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $userId,
            $userIsPrime, $userPrimeId, $userAccountId,
            $userSubAccountType);
    }

    public function notifySupervisorOfEmployee($currentSupervisorEmployeeId, $employeeId)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_appointment";

        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $userIsPrime = true;

        $userEmployeeName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $userEmployeeHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "You have been appointed as ".$userEmployeeName."' supervisor - Supervisor appointed";
        $contentText = "You will now be able to supervise ".$userEmployeeName."'s performance periodically.'";

        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorUserId = $user->getUserIdFromPrimeId($userSupervisorPrimeId);

        if ($userEmployeeHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $userSupervisorUserId,
            $userIsPrime, $userSupervisorPrimeId, $userSupervisorAccountId,
            $userSupervisorSubAccountType);
    }

    public function notifyOldSupervisorOfEmployeeSupervisionChange($currentSupervisorEmployeeId, $employeeId)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_appointment";

        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $userIsPrime = true;

        $userEmployeeName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $userEmployeeHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "You have been removed as ".$userEmployeeName."' supervisor - Supervisor removal";
        $contentText = "You will no longer be able to supervise ".$userEmployeeName."'s performance.'";

        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorUserId = $user->getUserIdFromPrimeId($userSupervisorPrimeId);

        if ($userEmployeeHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $userSupervisorUserId,
            $userIsPrime, $userSupervisorPrimeId, $userSupervisorAccountId,
            $userSupervisorSubAccountType);
    }

    public function notifyEmployeeOfSupervisorSupervisionRemoved($employeeId, $currentSupervisorEmployeeId)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_appointment";

        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($userSupervisorPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $userIsPrime = true;

        $userSupervisorName = $user->getOfficialUserName($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
        $userSupervisorHasImage = $user->getOfficialUserHasPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);

        $contentTitle = $userSupervisorName." is no longer your supervisor - Supervisor changed";
        $contentText = "";

        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

        if ($userSupervisorHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userSupervisorPrimeId, $userSupervisorAccountId, $userSupervisorSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $userId,
            $userIsPrime, $userPrimeId, $userAccountId,
            $userSubAccountType);
    }

    public function notifySupervisorOfEmployeeSupervisionRemoved($currentSupervisorEmployeeId, $employeeId)
    {
        $user = new user();
        $school = new school();

        $typeId = "supervisor_appointment";

        $userPrimeId = $this->getUserPrimeIdFromEmployeeId($employeeId);
        $userAccountId = $this->getUserAccountIdFromEmployeeId($employeeId);
        $userSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($employeeId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $userIsPrime = true;

        $userEmployeeName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
        $userEmployeeHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "You have been removed as ".$userEmployeeName."' supervisor - Supervisor removal";
        $contentText = "You will no longer be able to supervise ".$userEmployeeName."'s performance.'";

        $userSupervisorPrimeId = $this->getUserPrimeIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorAccountId = $this->getUserAccountIdFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorSubAccountType = $this->getUserSubAccountTypeFromEmployeeId($currentSupervisorEmployeeId);
        $userSupervisorUserId = $user->getUserIdFromPrimeId($userSupervisorPrimeId);

        if ($userEmployeeHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $userSupervisorUserId,
            $userIsPrime, $userSupervisorPrimeId, $userSupervisorAccountId,
            $userSupervisorSubAccountType);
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
        $largeIconAbb = "Em";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "employees";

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
            $largeIconAbb = "Em";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "employees";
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

    public function getJobTitleFromEmployeeUserDetails($employeeUserAccountId, $employeeUserSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);
        $jobTitle = "";
        switch($userAccountType){
            case "teacher":{
                $teacher = new teacher();
                $jobTitle = $teacher->getTeacherJobTitleFromTeacherId($employeeUserAccountId);
            }break;

            case "staff":{
                $staff = new staff();
                $jobTitle = $staff->getStaffJobTitleFromStaffId($employeeUserAccountId);
            }break;

            case "principal":{
                $principal = new principal();
                $jobTitle = $principal->getPrincipalJobTitleFromPrincipalId($employeeUserAccountId);
            }break;
        }

        return $jobTitle;
    }

    public function getDateOfBirthFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_of_birth FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateOfBirth);
                $stmt->fetch();
                $stmt->close();
                return $dateOfBirth;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setEmployeeSexFromEmployeeId($employeeSex, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employees SET employee_sex = ?,date_modified = ? WHERE employees.employee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $employeeSex, $dateModified, $employeeId);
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

    public function selectAllEmployees()
    {
        try {
            $isDeleted = 0;
            $queryListOfEmployees = "select employee_id,user_prime_id,user_account_id,user_sub_account_type 
            from employees where is_deleted = $isDeleted order by date_created desc;";
            $responseListOfEmployees = array();
            $user = new user();
            $attendance = new attendance();

            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];
                $userPrimeId = $row['user_prime_id'];
                $userAccountId = $row['user_account_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);

                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                $userIsOnline = $user->isUserOnline($userId);
                if($userIsOnline){
                    $userIsOnline = 1;
                }else{
                    $userIsOnline = 0;
                }

                array_push($responseListOfEmployees, array(
                    '1' => $employeeId,
                    '2' => $userName,
                    '3' => $jobTitle,
                    '4' => $userHasImage,
                    '5' => $userImageLink,
                    '6' => $userAbb,
                    '7' => $userSubAccountType,
                    '8' => $userIsOnline,
                    '9' => $attendanceToday
                ));
            }

            if (isset($responseListOfEmployees)) {
                return $responseListOfEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectEmployeesForSupervisor($subEmployeeId,$schoolId)
    {
        try {
            $isDeleted = 0;
            $queryListOfEmployees = "select employee_id,user_prime_id,user_account_id,user_sub_account_type 
            from employees where is_deleted = $isDeleted and school_id = $schoolId order by date_created desc;";
            $responseListOfEmployees = array();
            $user = new user();
            $attendance = new attendance();

            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];
                if($subEmployeeId == $employeeId){
                    /*Do nothing*/
                }else{
                    $userPrimeId = $row['user_prime_id'];
                    $userAccountId = $row['user_account_id'];
                    $userSubAccountType = $row['user_sub_account_type'];

                    $userId = $user->getUserIdFromPrimeId($userPrimeId);

                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                    $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                    $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                    $userIsOnline = $user->isUserOnline($userId);
                    if($userIsOnline){
                        $userIsOnline = 1;
                    }else{
                        $userIsOnline = 0;
                    }

                    array_push($responseListOfEmployees, array(
                        '1' => $employeeId,
                        '2' => $userName,
                        '3' => $jobTitle,
                        '4' => $userHasImage,
                        '5' => $userImageLink,
                        '6' => $userAbb,
                        '7' => $userSubAccountType,
                        '8' => $userIsOnline,
                        '9' => $attendanceToday
                    ));
                }
            }

            if (isset($responseListOfEmployees)) {
                return $responseListOfEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectStaffDriversForSchoolBus($selectId,$schoolId)
    {
        try {
            $isDeleted = 0;
            $queryListOfEmployees = "select employee_id,user_prime_id,user_account_id,user_sub_account_type 
            from employees where is_deleted = $isDeleted and school_id = $schoolId order by date_created desc;";
            $responseListOfEmployees = array();
            $user = new user();
            $attendance = new attendance();
            $schoolBus = new schoolBus();

            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                $employeeId = $row['employee_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

                if (strcasecmp($userAccountType, 'staff') == 0) {
                    $userPrimeId = $row['user_prime_id'];
                    $userAccountId = $row['user_account_id'];

                    if($selectId > 0){
                        if($schoolBus->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($selectId)){
                            $schoolBusDriveId = $schoolBus->getNonDeletedSchoolBusDriverIdFromSchoolBusId($selectId);
                            $currentSchoolBusDriverStaffId = $schoolBus->getStaffIdFromSchoolBusDriverId($schoolBusDriveId);
                            if($currentSchoolBusDriverStaffId == $userAccountId){
                                /*Do nothing*/
                            }else{
                                $userId = $user->getUserIdFromPrimeId($userPrimeId);

                                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                                $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                                $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                                $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                                $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                                $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                                $userIsOnline = $user->isUserOnline($userId);
                                if($userIsOnline){
                                    $userIsOnline = 1;
                                }else{
                                    $userIsOnline = 0;
                                }

                                array_push($responseListOfEmployees, array(
                                    '1' => $userAccountId,
                                    '2' => $userName,
                                    '3' => $jobTitle,
                                    '4' => $userHasImage,
                                    '5' => $userImageLink,
                                    '6' => $userAbb,
                                    '7' => $userSubAccountType,
                                    '8' => $userIsOnline,
                                    '9' => $attendanceToday
                                ));
                            }
                        }
                    }else{
                        $userId = $user->getUserIdFromPrimeId($userPrimeId);

                        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                        $userHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                        $userImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                        $userAbb = $user->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                        $jobTitle = $this->getJobTitleFromUserAccountIdAndUserSubAccountType($userAccountId,$userSubAccountType);

                        $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                        $userIsOnline = $user->isUserOnline($userId);
                        if($userIsOnline){
                            $userIsOnline = 1;
                        }else{
                            $userIsOnline = 0;
                        }

                        array_push($responseListOfEmployees, array(
                            '1' => $userAccountId,
                            '2' => $userName,
                            '3' => $jobTitle,
                            '4' => $userHasImage,
                            '5' => $userImageLink,
                            '6' => $userAbb,
                            '7' => $userSubAccountType,
                            '8' => $userIsOnline,
                            '9' => $attendanceToday
                        ));
                    }
                }
            }

            if (isset($responseListOfEmployees)) {
                return $responseListOfEmployees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCreatedFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM employee_monthly_reviews WHERE employee_monthly_review_id = ?;");
            $stmt->bind_param("i", $employeeMonthlyReviewId);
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

    public function listOfSchoolEmployeePerformanceReviewsMonths($schoolId)
    {
        try {
            $employees = new employees();
            $subscription = new subscription();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);

            if($hasEmployeePerformanceReviews > 0) {
                $responseListOfSchoolEmployeePerformanceReviewsMonths = array();

                $queryListOfEmployeesReviews = "select employee_monthly_review_id, is_completed, title,date_created 
                    from employee_monthly_reviews where school_id = $schoolId 
                    order by date_created desc;";

                $resultListOfEmployeesReviews = mysqli_query($this->con, $queryListOfEmployeesReviews);
                while ($row = mysqli_fetch_array($resultListOfEmployeesReviews)) {
                    $employeeMonthlyReviewId = $row['employee_monthly_review_id'];
                    $isCompleted = $row['is_completed'];
                    $title = $row['title'];
                    $dateCreated = $row['date_created'];

                    $dateCreated = new DateTime($dateCreated);
                    $monthTag = $dateCreated->format('M');

                    $totalNumberOfReview = $employees->getTotalNumberOfReviewsFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);
                    if($isCompleted > 0){
                        $totalNumberOfReviewPending = 0;
                    }else{
                        $totalNumberOfReviewPending = $employees->getTotalNumberOfReviewsPendingFromEmployeeMonthlyReviewId($employeeMonthlyReviewId);
                    }

                    array_push($responseListOfSchoolEmployeePerformanceReviewsMonths, array(
                        '1' => $employeeMonthlyReviewId,
                        '2' => $isCompleted,
                        '3' => $title,
                        '4' => $totalNumberOfReview,
                        '5' => $totalNumberOfReviewPending,
                        '6' => $monthTag
                    ));
                }

                if (isset($responseListOfSchoolEmployeePerformanceReviewsMonths)) {
                    return $responseListOfSchoolEmployeePerformanceReviewsMonths;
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

    private function getTotalNumberOfReviewsFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)
    {
        $incrementer = 0;

        $queryListOfEmployeePerformanceReviews = "SELECT employee_performance_review_id FROM employee_performance_review 
            where employee_monthly_review_id = $employeeMonthlyReviewId ORDER BY date_created DESC;";
        $resultListOfEmployeePerformanceReviews = mysqli_query($this->con, $queryListOfEmployeePerformanceReviews);
        while ($row = mysqli_fetch_array($resultListOfEmployeePerformanceReviews)) {
            $incrementer++;
        }

        return $incrementer;
    }

    private function getTotalNumberOfReviewsPendingFromEmployeeMonthlyReviewId($employeeMonthlyReviewId)
    {
        $incrementer = 0;
        $reviewSubmitted = 0;

        $queryListOfEmployeePerformanceReviews = "SELECT employee_performance_review_id FROM employee_performance_review 
            where employee_monthly_review_id = $employeeMonthlyReviewId and is_submitted = $reviewSubmitted ORDER BY date_created DESC;";
        $resultListOfEmployeePerformanceReviews = mysqli_query($this->con, $queryListOfEmployeePerformanceReviews);
        while ($row = mysqli_fetch_array($resultListOfEmployeePerformanceReviews)) {
            $incrementer++;
        }

        return $incrementer;
    }

    public function getIsDeletedFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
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

    public function listOfEmployeeDocuments($isDeleted, $employeeId)
    {
        try {
            $responseListOfEmployeeDocuments = array();
            $queryListOfEmployeeDocuments = "SELECT employee_document_id, has_image, image_link,
            has_text, text, is_deleted, date_created, has_document, document_link FROM employee_documents 
            where employee_id = $employeeId and is_deleted = $isDeleted;";
            $resultListOfEmployeeDocuments = mysqli_query($this->con, $queryListOfEmployeeDocuments);
            while ($row = mysqli_fetch_array($resultListOfEmployeeDocuments)) {
                $employeeDocumentId = $row['employee_document_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $hasText = $row['has_text'];
                $text = $row['text'];
                $hasDocument = $row['has_document'];
                $documentLink = $row['document_link'];
                $isDeleted = $row['is_deleted'];
                $dateCreated = $row['date_created'];
                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfEmployeeDocuments, array(
                    '1' => $employeeDocumentId,
                    '2' => $hasImage,
                    '3' => $imageLink,
                    '4' => $hasText,
                    '5' => $text,
                    '6' => $isDeleted,
                    '7' => $dateCreatedTag,
                    '8' => $hasDocument,
                    '9' => $documentLink,
                ));
            }

            if (isset($responseListOfEmployeeDocuments)) {
                return $responseListOfEmployeeDocuments;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createEmployeeDocument($employeeId, $hasText, $text, $hasImage,
                                           $imageLink, $hasDocument, $documentLink)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO employee_documents (employee_id, has_text, text,
            has_image,image_link,is_deleted,date_created,date_modified, has_document, document_link) 
            VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iisisissis", $employeeId, $hasText, $text, $hasImage, $imageLink,
                $isDeleted, $dateCreated, $dateCreated, $hasDocument, $documentLink);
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

    public function updateEmployeeDocument($employeeDocumentId, $hasText, $text, $hasImage, 
                                           $imageLink, $isDeleted, $hasDocument, $documentLink)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_documents SET has_text = ?, text = ?, 
            has_image = ?, image_link = ?, is_deleted = ?,date_modified = ?, has_document = ?, 
            document_link = ? WHERE employee_documents.employee_document_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isisisisi", $hasText, $text, $hasImage, $imageLink, $isDeleted,
                $dateModified,  $hasDocument, $documentLink, $employeeDocumentId);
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
}

