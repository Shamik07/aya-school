<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class fee
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'student.php';
        require_once 'division.php';
        require_once 'classes.php';
        require_once 'school.php';
        require_once 'course.php';
        require_once 'user.php';
        require_once 'subscription.php';
        require_once 'classes.php';
        require_once 'notifications.php';
        require_once 'guardian.php';
        require_once 'cashFlow.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createFeePlan($schoolId, $isPublic, $planTitle, $planDescription,
                                  $hasInstallments, $coursesOfferedId, $courseYearId, $numberOfInstallments,
                                  $numberOfDaysBetweenInstallments, $totalPreTaxCost, $taxRate,
                                  $taxTitle, $taxCost, $totalPostTax,
                                  $userPrimeId, $userAccountId, $userAccountType)
    {
        try {
            if ($this->checkIfCoursesOfferedIdAndCourseYearIdExistsInPrimeSchoolFees($coursesOfferedId, $courseYearId, $schoolId)) {
                $primeSchoolFeeId = $this->getPrimeSchoolFeeIdFromCoursesOfferedIdAndCourseYearId($coursesOfferedId, $courseYearId, $schoolId);
            } else {
                if ($this->createPrimeSchoolFeeIdFromCoursesOfferedIdAndCourseYearId($coursesOfferedId, $courseYearId, $schoolId)) {
                    $primeSchoolFeeId = $this->getPrimeSchoolFeeIdFromCoursesOfferedIdAndCourseYearId($coursesOfferedId, $courseYearId, $schoolId);
                } else {
                    return false;
                }
            }

            $stmt = $this->con->prepare("INSERT INTO prime_school_fee_plans (prime_school_fee_id, is_public, plan_title, 
                    has_installments,number_of_installments,number_of_days_between_installments,
                    total_pre_tax_cost,tax_rate,tax_title,tax_cost,total_post_tax,
                    is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                    created_by_user_account_type,date_created,date_modified,plan_description,school_id) 
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;


            $stmt->bind_param("iisiiiddsddiiissssi", $primeSchoolFeeId, $isPublic, $planTitle,
                $hasInstallments, $numberOfInstallments, $numberOfDaysBetweenInstallments,
                $totalPreTaxCost, $taxRate, $taxTitle, $taxCost, $totalPostTax,
                $isDeleted, $userPrimeId, $userAccountId, $userAccountType,
                $dateCreated, $dateCreated, $planDescription, $schoolId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifySchoolAdminsOfNewFeePlanCreated($schoolId, $isPublic, $planTitle, $hasInstallments,
                    $courseYearId, $numberOfInstallments,
                    $numberOfDaysBetweenInstallments, $totalPreTaxCost, $taxRate,
                    $taxTitle, $taxCost, $totalPostTax,
                    $userPrimeId, $userAccountId, $userAccountType);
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

    public function updateFeePlan($schoolId, $primeSchoolFeePlanId, $isPublic, $planTitle,
                                  $planDescription, $hasInstallments, $numberOfInstallments,
                                  $numberOfDaysBetweenInstallments, $totalPreTaxCost, $taxRate,
                                  $taxTitle, $taxCost, $totalPostTax,
                                  $isDeleted, $userPrimeId, $userAccountId, $userAccountType)
    {
        try {
            if ($isDeleted > 0) {
                if ($this->setIsDeletedFromPrimeSchoolFeePlanId($isDeleted, $primeSchoolFeePlanId)) {
                    $this->notifySchoolAdminsOfFeePlanDeleted($schoolId, $isPublic, $planTitle, $hasInstallments,
                        $numberOfInstallments, $numberOfDaysBetweenInstallments, $totalPreTaxCost, $taxRate,
                        $taxTitle, $taxCost, $totalPostTax,
                        $userPrimeId, $userAccountId, $userAccountType, $primeSchoolFeePlanId);
                    return true;
                } else {
                    return false;
                }
            } else {
                $stmt = $this->con->prepare("UPDATE prime_school_fee_plans SET is_public = ?, plan_title = ?, has_installments = ?, 
                number_of_installments = ?, number_of_days_between_installments = ?, total_pre_tax_cost = ?, 
                tax_rate = ?, tax_title = ?, tax_cost = ?, total_post_tax = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, created_by_user_account_type = ?,
                date_modified = ?, plan_description = ? WHERE prime_school_fee_plans.prime_school_fee_plan_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isiiiddsddiiisssi", $isPublic, $planTitle, $hasInstallments,
                    $numberOfInstallments, $numberOfDaysBetweenInstallments, $totalPreTaxCost,
                    $taxRate, $taxTitle, $taxCost, $totalPostTax,
                    $isDeleted, $userPrimeId, $userAccountId,
                    $userAccountType, $dateModified, $planDescription, $primeSchoolFeePlanId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $this->notifySchoolAdminsOfFeePlanUpdated($schoolId, $isPublic, $planTitle, $hasInstallments,
                        $numberOfInstallments, $numberOfDaysBetweenInstallments, $totalPreTaxCost, $taxRate,
                        $taxTitle, $taxCost, $totalPostTax,
                        $userPrimeId, $userAccountId, $userAccountType, $primeSchoolFeePlanId);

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

    public function createFee($schoolId, $feeUserId, $feeType, $title,
                              $description, $totalPreTax, $hasLateFee, $lateFee,
                              $taxRate, $taxTitle, $taxAmount,
                              $totalPostTax, $dateLive, $dateExpiry, $isCompulsory,
                              $userPrimeId, $userAccountId, $userAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO fees (school_id,fee_type, title, description,
            total_pre_tax, tax_rate, tax_title,
            tax_amount, total_post_tax, is_live,
            is_over_due, is_closed, date_expiry,
            date_live, one_day_notification_sent, one_hour_notification_sent,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_account_type,date_created,date_modified,is_compulsory,
            has_late_fee,late_fee) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $oneHourNotificationSent = 0;
            $oneDayNotificationSent = 0;
            $isDeleted = 0;
            $isLive = 0;
            $isOverDue = 0;
            $isClosed = 0;

            $dateLive = new DateTime($dateLive);
            $dateLive = $dateLive->format('Y-m-d H:i:s.u');

            $dateExpiry = new DateTime($dateExpiry);
            $dateExpiry = $dateExpiry->format('Y-m-d H:i:s.u');

            $stmt->bind_param("isssddsddiiissiiiiisssiid", $schoolId, $feeType, $title, $description,
                $totalPreTax, $taxRate, $taxTitle,
                $taxAmount, $totalPostTax, $isLive,
                $isOverDue, $isClosed, $dateExpiry,
                $dateLive, $oneDayNotificationSent, $oneHourNotificationSent,
                $isDeleted, $userPrimeId, $userAccountId,
                $userAccountType, $dateCreated, $dateCreated, $isCompulsory,
                $hasLateFee, $lateFee);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $feeId = mysqli_insert_id($this->con);
                $stmt->close();
                switch ($feeType) {
                    case "fee_plan": {
                        $primeSchoolFeePlanStudentId = $feeUserId;
                        $stmt = $this->con->prepare("INSERT INTO fee_plan_fee (prime_school_fee_plan_student_id, fee_id) 
                        VALUES (?,?);");
                        $stmt->bind_param("ii", $primeSchoolFeePlanStudentId, $feeId);
                        // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $stmt->close();
                            $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                            if ($this->createFeeStudent($schoolId, $feeId, $studentId,
                                $userPrimeId, $userAccountId, $userAccountType)
                            ) {
                                $this->notifySchoolAdminsOfNewFeePlanFeeCreated($schoolId, $studentId, $primeSchoolFeePlanStudentId,
                                    $title, $description, $totalPreTax,
                                    $taxRate, $taxTitle, $taxAmount, $totalPostTax,
                                    $userPrimeId, $userAccountId, $userAccountType);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    }
                        break;

                    case "fee_division": {
                        $schoolDivId = $feeUserId;
                        $stmt = $this->con->prepare("INSERT INTO fee_division (school_div_id, fee_id) 
                        VALUES (?,?);");
                        $stmt->bind_param("ii", $schoolDivId, $feeId);
                        // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $stmt->close();
                            if ($this->createSchoolDivFeeStudentList($schoolId, $feeId, $schoolDivId,
                                $userPrimeId, $userAccountId, $userAccountType)
                            ) {
                                $this->notifySchoolAdminsOfNewSchoolDivisionFeeCreated($schoolId, $schoolDivId, $title,
                                    $isCompulsory, $description, $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $dateLive, $dateExpiry,
                                    $userPrimeId, $userAccountId, $userAccountType);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    }
                        break;

                    case "fee_class": {
                        $schoolClassId = $feeUserId;
                        $stmt = $this->con->prepare("INSERT INTO fee_class (school_class_id, fee_id) 
                        VALUES (?,?);");
                        $stmt->bind_param("ii", $schoolClassId, $feeId);
                        // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $stmt->close();
                            if ($this->createSchoolClassFeeStudentList($schoolId, $feeId, $schoolClassId,
                                $userPrimeId, $userAccountId, $userAccountType)
                            ) {
                                $this->notifySchoolAdminsOfNewSchoolClassFeeCreated($schoolId, $schoolClassId, $title,
                                    $isCompulsory, $description, $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $dateLive, $dateExpiry,
                                    $userPrimeId, $userAccountId, $userAccountType);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    }
                        break;

                    case "fee_school": {
                        $stmt = $this->con->prepare("INSERT INTO fee_school (school_id, fee_id) 
                        VALUES (?,?);");
                        $stmt->bind_param("ii", $schoolId, $feeId);
                        // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $stmt->close();
                            if ($this->createSchoolFeeStudentList($feeId, $schoolId, $userPrimeId,
                                $userAccountId, $userAccountType)
                            ) {
                                $this->notifySchoolAdminsOfNewSchoolFeeCreated($schoolId, $title, $description,
                                    $isCompulsory, $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $dateLive, $dateExpiry,
                                    $userPrimeId, $userAccountId, $userAccountType);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            $stmt->close();
                            return false;
                        }
                    }
                        break;

                    case "fee_student": {
                        $studentId = $feeUserId;
                        if ($this->createFeeStudent($schoolId, $feeId, $studentId,
                            $userPrimeId, $userAccountId, $userAccountType)
                        ) {
                            $this->notifySchoolAdminsOfNewIndividualStudentFeeCreated($schoolId, $title, $studentId,
                                $isCompulsory, $description, $totalPreTax, $taxRate,
                                $taxTitle, $taxAmount, $totalPostTax, $dateLive,
                                $dateExpiry, $userPrimeId, $userAccountId, $userAccountType);
                            return true;
                        } else {
                            return false;
                        }
                    }
                        break;

                    default: {
                        return false;
                    }
                }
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

    private function getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $student = new student();
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $primeSchoolFeePlanId = $this->getPrimeSchoolFeePlanIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $planTitle = $this->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            }
                return $planTitle . " " . $studentName;

            case "fee_division": {
                $division = new division();
                $schoolDivId = $this->getSchoolDivIdFromFeeId($feeId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            }
                return "Division - " . $schoolDivName;

            case "fee_class": {
                $classes = new classes();
                $schoolClassId = $this->getSchoolClassIdFromFeeId($feeId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
            }
                return "Class - " . $schoolClassName;

            case "fee_school": {
                $schoolId = $this->getSchoolIdFromFeeId($feeId);
                $school = new school();
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
            }
                return "School - " . $schoolName;

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentName = $student->getStudentNameFromStudentId($studentId);
            }
                return "Individual student - " . $studentName;

            default: {
                return "";
            }
        }
    }

    private function getFeeTypeUserTagFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $primeSchoolFeePlanId = $this->getPrimeSchoolFeePlanIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $planTitle = $this->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            }
                return "Course yearly plan fee - " - $planTitle;

            case "fee_division": {
                $division = new division();
                $schoolDivId = $this->getSchoolDivIdFromFeeId($feeId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            }
                return "Division - " . $schoolDivName;

            case "fee_class": {
                $classes = new classes();
                $schoolClassId = $this->getSchoolClassIdFromFeeId($feeId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
            }
                return "Class - " . $schoolClassName;

            case "fee_school": {
                $schoolId = $this->getSchoolIdFromFeeId($feeId);
                $school = new school();
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
            }
                return "School - " . $schoolName;

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentName = $student->getStudentNameFromStudentId($studentId);
            }
                return "Individual student - " . $studentName;

            default: {
                return "";
            }
        }
    }

    public function listOfSchoolCourseYearFees($schoolId)
    {
        try {
            $course = new course();
            $fee = new fee();

            $isDeleted = 0;
            $iterator = 0;

            $responseListOfFees = array();
            $responseListOfHeaders = array();

            $queryListOfCourseYears = "select course_year_id,prime_school_fee_id
            from prime_school_fees where school_id = $schoolId;";
            $resultListOfCourseYears = mysqli_query($this->con, $queryListOfCourseYears);
            while ($row = mysqli_fetch_array($resultListOfCourseYears)) {
                $primeSchoolFeeId = $row['prime_school_fee_id'];
                $courseYearId = $row['course_year_id'];
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                array_push($responseListOfHeaders, array(
                    '1' => $courseYearTitle,
                    '2' => $courseTitle,
                    '3' => $iterator
                ));

                $queryListOfFees = "select prime_school_fee_plan_id, is_public, plan_title, plan_description, has_installments,
                number_of_days_between_installments, number_of_installments, total_pre_tax_cost,tax_rate,tax_title,tax_cost,total_post_tax,date_created 
                from prime_school_fee_plans where school_id = $schoolId and is_deleted = $isDeleted and prime_school_fee_id = $primeSchoolFeeId 
                order by date_created desc;";
                $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
                while ($row = mysqli_fetch_array($resultListOfFees)) {
                    $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                    $isPublic = $row['is_public'];
                    $planTitle = $row['plan_title'];
                    $planDescription = $row['plan_description'];
                    $hasInstallments = $row['has_installments'];
                    $numberOfInstallments = $row['number_of_installments'];
                    $numberOfDaysBetweenInstallments = $row['number_of_days_between_installments'];

                    $totalPreTaxCost = $row['total_pre_tax_cost'];
                    $taxRate = $row['tax_rate'];
                    $taxTitle = $row['tax_title'];
                    $taxCost = $row['tax_cost'];
                    $totalPostTax = $row['total_post_tax'];

                    $dateCreated = $row['date_created'];
                    $dateCreated = getTimeAgo($dateCreated);

                    $numberOfStudents = $fee->getTotalNumberOfStudentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                    $numberOfPaidStudents = $fee->getTotalNumberPaidOfStudentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

                    array_push($responseListOfFees, array(
                        '1' => $primeSchoolFeePlanId,
                        '2' => $isPublic,
                        '3' => $planTitle,
                        '4' => $planDescription,
                        '5' => $hasInstallments,
                        '6' => $numberOfDaysBetweenInstallments,
                        '7' => $numberOfInstallments,
                        '8' => $totalPreTaxCost,
                        '9' => $taxRate,
                        'a' => $taxTitle,
                        'b' => $taxCost,
                        'c' => $totalPostTax,
                        'd' => $dateCreated,
                        'e' => $iterator,
                        'f' => $numberOfStudents,
                        'g' => $numberOfPaidStudents
                    ));
                }
                $iterator++;
            }

            if (isset($responseListOfFees) &&
                isset($responseListOfHeaders)
            ) {
                $json = array(
                    'plans' => $responseListOfFees,
                    'headers' => $responseListOfHeaders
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

    public function getIndividualFee($feeId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualFee = "select fee_id, fee_type, has_late_fee, is_deleted,
            title, description, late_fee, total_pre_tax, tax_rate,is_closed,
            tax_title, tax_amount, total_post_tax, is_live, is_over_due, is_compulsory,
            date_expiry,date_live, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_account_type, date_created, date_modified,school_id
            from fees where fee_id = $feeId limit 1;";
            $responseIndividualFee = array();
            $user = new user();
            $fee = new fee();
            $classes = new classes();
            $division = new division();
            $school = new school();
            $student = new student();

            $resultIndividualFee = mysqli_query($this->con, $queryIndividualFee);
            while ($row = mysqli_fetch_array($resultIndividualFee)) {
                $feeId = $row['fee_id'];
                $feeType = $row['fee_type'];
                $hasLateFee = $row['has_late_fee'];
                $isDeleted = $row['is_deleted'];
                $title = $row['title'];
                $description = $row['description'];
                $lateFee = $row['late_fee'];
                $totalPreTax = $row['total_pre_tax'];
                $taxRate = $row['tax_rate'];
                $taxTitle = $row['tax_title'];
                $taxAmount = $row['tax_amount'];
                $totalPostTax = $row['total_post_tax'];
                $isLive = $row['is_live'];
                $isOverDue = $row['is_over_due'];
                $isCompulsory = $row['is_compulsory'];

                $startDate = $row['date_live'];
                $expiryDate = $row['date_expiry'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $isClosed = $row['is_closed'];

                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $isCreator = 0;
                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserAccountType == $userAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $feeStartDate = new DateTime($startDate);
                $feeStartDate = $feeStartDate->format('d-m-Y');

                $feeStartTime = new DateTime($startDate);
                $feeStartTime = $feeStartTime->format('H:i');

                $feeExpiryDate = new DateTime($expiryDate);
                $feeExpiryDate = $feeExpiryDate->format('d-m-Y');

                $feeExpiryTime = new DateTime($expiryDate);
                $feeExpiryTime = $feeExpiryTime->format('H:i');

                switch ($feeType) {
                    case "fee_plan": {
                        $primeSchoolFeePlanStudentId = $fee->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                        $primeSchoolFeePlanId = $fee->getPrimeSchoolFeePlanIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                        $planTitle = $fee->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                        $receiverId = $fee->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                        $receiverName = $student->getStudentNameFromStudentId($receiverId);
                        $receiverHasImage = $student->getStudentHasImageFromStudentId($receiverId);
                        $receiverImageLink = $student->getStudentImageLinkFromStudentId($receiverId);
                        $receiverAbb = $student->getStudentAbbFromStudentId($receiverId);
                        $receiverUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($receiverId);
                        $receiverDescription = "Course yearly fee. Plan - " . $planTitle;
                    }
                        break;

                    case "fee_division": {
                        $receiverId = $fee->getSchoolDivIdFromFeeId($feeId);
                        $receiverName = $division->getDivisionNameFromSchoolDivisionId($receiverId);
                        $receiverHasImage = $division->getDivisionHasImageFromSchoolDivisionId($receiverId);
                        $receiverImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($receiverId);
                        $receiverAbb = $division->getDivisionAbbFromSchoolDivisionId($receiverId);
                        $receiverUserSubAccountType = "";
                        $receiverDescription = "";
                    }
                        break;

                    case "fee_class": {
                        $receiverId = $fee->getSchoolClassIdFromFeeId($feeId);
                        $receiverName = $classes->getClassNameFromSchoolClassId($receiverId);
                        $receiverHasImage = $classes->getClassHasImageFromSchoolClassId($receiverId);
                        $receiverImageLink = $classes->getClassImageLinkFromSchoolClassId($receiverId);
                        $receiverAbb = $classes->getClassAbbFromSchoolClassId($receiverId);
                        $receiverUserSubAccountType = "";
                        $receiverDescription = "";
                    }
                        break;

                    case "fee_school": {
                        $receiverId = $row['school_id'];
                        $receiverName = $school->getPrimeSchoolTitle($receiverId);
                        $receiverHasImage = $school->getPrimeSchoolHasImage($receiverId);
                        $receiverImageLink = $school->getPrimeSchoolImage($receiverId);
                        $receiverAbb = $school->getPrimeSchoolAbb($receiverId);
                        $receiverUserSubAccountType = "";
                        $receiverDescription = "";
                    }
                        break;

                    case "fee_student": {
                        $receiverId = $fee->getStudentIdFromFeeId($feeId);
                        $receiverName = $student->getStudentNameFromStudentId($receiverId);
                        $receiverHasImage = $student->getStudentHasImageFromStudentId($receiverId);
                        $receiverImageLink = $student->getStudentImageLinkFromStudentId($receiverId);
                        $receiverAbb = $student->getStudentAbbFromStudentId($receiverId);
                        $receiverUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($receiverId);
                        $receiverDescription = "";
                    }
                        break;

                    default: {
                        $receiverId = 0;
                        $receiverName = "";
                        $receiverHasImage = 0;
                        $receiverImageLink = "";
                        $receiverAbb = "";
                        $receiverUserSubAccountType = "";
                        $receiverDescription = "";
                    }
                        break;
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $numberOfStudents = $fee->getTotalNumberOfStudentsFromFeeId($feeId);
                $numberOfPaidStudents = $fee->getTotalNumberOfPaidStudentsFromFeeId($feeId);
                $numberOfUnPaidStudents = $fee->getTotalNumberOfUnPaidStudentsFromFeeId($feeId);

                $responseIndividualFee = array(
                    '1' => (int)$feeId,
                    '2' => $feeType,

                    '3' => (int)$hasLateFee,
                    '4' => $title,
                    '5' => $description,
                    '6' => $lateFee,
                    '7' => $totalPreTax,
                    '8' => (int)$isDeleted,

                    '9' => $taxRate,
                    'a' => $taxTitle,
                    'b' => $taxAmount,
                    'c' => $totalPostTax,
                    'd' => (int)$isLive,
                    'e' => (int)$isOverDue,

                    'f' => (int)$isCompulsory,
                    'g' => $feeStartDate,
                    'h' => $feeStartTime,
                    'i' => $feeExpiryDate,
                    'j' => $feeExpiryTime,

                    'k' => (int)$receiverId,
                    'l' => $receiverName,
                    'm' => (int)$receiverHasImage,
                    'n' => $receiverImageLink,
                    'o' => $receiverAbb,
                    'p' => $receiverUserSubAccountType,
                    'q' => $receiverDescription,

                    'r' => $createdByUserName,
                    's' => (int)$createdByUserHasImage,
                    't' => $createdByUserImageLink,
                    'u' => $createdByUserAbb,
                    'v' => $createdByUserSubAccountType,

                    'w' => $dateCreated,
                    'x' => $dateModified,
                    'y' => (int)$isCreator,
                    'z' => (int)$isClosed,
                    'a1' => $numberOfStudents,
                    'a2' => $numberOfPaidStudents,
                    'a3' => $numberOfUnPaidStudents
                );
            }

            if (isset($responseIndividualFee)) {
                return $responseIndividualFee;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualFeePlan($primeSchoolFeePlanId, $userPrimeId,
                                         $userAccountId, $userSubAccountType,
                                         $schoolId)
    {
        try {
            $queryIndividualFeePlan = "select prime_school_fee_plan_id, is_public, number_of_installments, is_deleted,
            plan_title, plan_description, has_installments, total_pre_tax_cost, tax_rate,number_of_days_between_installments,
            tax_title, tax_cost, total_post_tax, prime_school_fee_id, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_account_type, date_created, date_modified,school_id
            from prime_school_fee_plans where prime_school_fee_plan_id = $primeSchoolFeePlanId limit 1;";
            $responseIndividualFeePlan = array();
            $user = new user();
            $fee = new fee();
            $course = new course();

            $resultIndividualFeePlan = mysqli_query($this->con, $queryIndividualFeePlan);
            while ($row = mysqli_fetch_array($resultIndividualFeePlan)) {
                $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                $isPublic = $row['is_public'];
                $numberOfInstallments = $row['number_of_installments'];
                $isDeleted = $row['is_deleted'];
                $title = $row['plan_title'];
                $description = $row['plan_description'];
                $hasInstallments = $row['has_installments'];
                $totalPreTax = $row['total_pre_tax_cost'];
                $taxRate = $row['tax_rate'];
                $taxTitle = $row['tax_title'];
                $taxAmount = $row['tax_cost'];
                $totalPostTax = $row['total_post_tax'];
                $primeSchoolFeeId = $row['prime_school_fee_id'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $numberOfDaysBetweenInstallments = $row['number_of_days_between_installments'];

                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                $coursesOfferedId = $fee->getCoursesOfferedIdFromPrimeSchoolFeeId($primeSchoolFeeId);
                $courseId = $course->getCourseIdFromCoursesOfferedId($coursesOfferedId);
                $courseYearId = $fee->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeeId);

                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $courseName = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $isCreator = 0;

                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $numberOfCurrentStudentsInFeePlan = $fee->getNumberOfCurrentStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId);
                $numberOfCurrentPaidStudentsInFeePlan = $fee->getNumberOfCurrentPaidStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId);
                $numberOfCurrentPendingStudentsInFeePlan = $fee->getNumberOfCurrentPendingStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId);
                $numberOfCurrentOverDueStudentsInFeePlan = $fee->getNumberOfCurrentOverDueStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId);

                $responseIndividualFeePlan = array(
                    '1' => $primeSchoolFeePlanId,
                    '2' => $isPublic,
                    '3' => $numberOfInstallments,
                    '4' => $title,
                    '5' => $description,
                    '6' => $hasInstallments,
                    '7' => $totalPreTax,
                    '8' => $isDeleted,

                    '9' => $taxRate,
                    'a' => $taxTitle,
                    'b' => $taxAmount,
                    'c' => $totalPostTax,
                    'd' => $numberOfDaysBetweenInstallments,
                    'e' => $courseId,

                    'f' => $courseName,
                    'g' => $courseAbb,
                    'h' => $courseHasImage,
                    'i' => $courseImageLink,
                    'j' => $courseYearId,

                    'k' => $courseYearName,
                    'l' => $courseYearAbb,
                    'm' => $courseYearHasImage,
                    'n' => $courseYearImageLink,
                    'o' => $numberOfCurrentStudentsInFeePlan,
                    'p' => $numberOfCurrentPaidStudentsInFeePlan,
                    'q' => $numberOfCurrentPendingStudentsInFeePlan,

                    'r' => $createdByUserName,
                    's' => $createdByUserHasImage,
                    't' => $createdByUserImageLink,
                    'u' => $createdByUserAbb,
                    'v' => $createdByUserSubAccountType,

                    'w' => $dateCreated,
                    'x' => $dateModified,
                    'y' => $isCreator,
                    'z' => $numberOfCurrentOverDueStudentsInFeePlan
                );
            }

            if (isset($responseIndividualFeePlan)) {
                return $responseIndividualFeePlan;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsOfFeePlan($primeSchoolFeePlanId)
    {
        /*fee_plan*/
        try {
            $user = new user();
            $student = new student();
            $subscription = new subscription();
            $fee = new fee();

            $schoolId = $fee->getSchoolIdFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

            $schoolUpiId = $subscription->getUpiIdFromSubscriptionClientId($subscriptionClientId);
            $schoolGstin = $subscription->getGstinFromSubscriptionClientId($subscriptionClientId);


            $responseListOfStudents = array();

            $timeRightNow = getServerTimeComplete();
            $canRemove = 0;

            $isDeleted = 0;
            $queryListOfPrimeSchoolFeePlanStudents = "select prime_school_fee_plan_student_id from prime_school_fee_plan_students 
            where prime_school_fee_plan_id = $primeSchoolFeePlanId and is_deleted = $isDeleted order by date_created;";
            $resultListOfPrimeSchoolFeePlanStudents = mysqli_query($this->con, $queryListOfPrimeSchoolFeePlanStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolFeePlanStudents)) {
                $primeSchoolFeePlanStudentId = $row['prime_school_fee_plan_student_id'];

                $queryListOfFeePlanFees = "select fee_id from fee_plan_fee where prime_school_fee_plan_student_id = $primeSchoolFeePlanStudentId;";
                $resultListOfFeePlanFees = mysqli_query($this->con, $queryListOfFeePlanFees);
                while ($row = mysqli_fetch_array($resultListOfFeePlanFees)) {
                    $feeId = $row['fee_id'];

                    $queryListOfFees = "select fee_id, total_pre_tax, tax_rate, has_late_fee,
                    late_fee, date_expiry, is_over_due,title,is_compulsory,tax_title 
                    from fees where fee_id = $feeId;";
                    $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
                    while ($row = mysqli_fetch_array($resultListOfFees)) {
                        $totalPreTax = $row['total_pre_tax'];
                        $taxRate = $row['tax_rate'];
                        $hasLateFee = $row['has_late_fee'];
                        $lateFee = $row['late_fee'];
                        $dateExpiry = $row['date_expiry'];
                        $isOverDue = $row['is_over_due'];
                        $feeTitle = $row['title'];
                        $isCompulsory = $row['is_compulsory'];
                        $taxTitle = $row['tax_title'];

                        if ($isOverDue > 0) {
                            $dateExpiryTag = getTimeAgo($dateExpiry);
                        } else {
                            $dateExpiryTag = getInTime($dateExpiry);
                        }

                        $dateExpiryDate = new DateTime($dateExpiry);
                        $dateExpiryDate = $dateExpiryDate->format('g:i a, jS F Y');

                        $queryListOfFeeStudents = "select fee_student_id, is_paid, amount_paid,
                        late_fee_applied, collected_by_user_account_id, collected_by_user_account_type,
                        collected_by_user_prime_id, collected_method, student_id, date_paid
                        from fee_students where is_deleted = $isDeleted and fee_id = $feeId 
                        order by date_modified desc;";
                        $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
                        while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                            $feeStudentId = $row['fee_student_id'];
                            $studentId = $row['student_id'];

                            $studentName = $student->getStudentNameFromStudentId($studentId);
                            $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                            $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                            if ($studentHasImage > 0) {
                                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                                $studentAbb = "";
                            } else {
                                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                                $studentImageLink = "";
                            }

                            $isPaid = $row['is_paid'];
                            if ($isPaid > 0) {
                                $amountPaid = $row['amount_paid'];
                                $lateFeeApplied = $row['late_fee_applied'];

                                $collectedUserAccountId = $row['collected_by_user_account_id'];
                                $collectedUserAccountType = $row['collected_by_user_account_type'];
                                $collectedUserPrimeId = $row['collected_by_user_prime_id'];
                                $collectedMethod = $row['collected_method'];
                                $datePaid = $row['date_paid'];

                                if ($lateFeeApplied > 0) {
                                    $tempTotal = $totalPreTax + $lateFee;
                                    $taxAmount = ($tempTotal * $taxRate) / 100;
                                } else {
                                    $taxAmount = ($totalPreTax * $taxRate) / 100;
                                }

                                $feePaidTimeStamp = getTimeAgo($datePaid);

                                $datePaid = new DateTime($datePaid);
                                $datePaid = $datePaid->format('g:i a, jS F Y');

                                $collectedUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($collectedUserAccountType,
                                    $collectedUserAccountId);
                                $feePaidByUserHasImage = $user->getOfficialUserHasPic($collectedUserPrimeId,
                                    $collectedUserAccountId, $collectedUserSubAccountType);
                                if ($feePaidByUserHasImage > 0) {
                                    $feePaidByUserImageLink = $user->getOfficialUserPic($collectedUserPrimeId,
                                        $collectedUserAccountId, $collectedUserSubAccountType);
                                } else {
                                    $feePaidByUserImageLink = "";
                                }
                                $feePaidByUserName = $user->getOfficialUserName($collectedUserPrimeId,
                                    $collectedUserAccountId, $collectedUserSubAccountType);
                                $feePaidByUserAbb = $user->getOfficialUserAbb($collectedUserPrimeId,
                                    $collectedUserAccountId, $collectedUserSubAccountType);

                                array_push($responseListOfStudents, array(
                                    '1' => $feeStudentId,
                                    '2' => $studentName,
                                    '3' => $studentAbb,
                                    '4' => $studentHasImage,
                                    '5' => $studentImageLink,
                                    '6' => $studentUserSubAccountType,
                                    '7' => $studentRollNumber,
                                    '8' => $isPaid,
                                    '9' => $amountPaid,
                                    'a' => $lateFeeApplied,
                                    'b' => $lateFee,
                                    'c' => $collectedMethod,
                                    'd' => $feePaidByUserName,
                                    'e' => $feePaidByUserAbb,
                                    'f' => $collectedUserSubAccountType,
                                    'g' => $feePaidByUserImageLink,
                                    'h' => $feePaidByUserHasImage,
                                    'i' => $feePaidTimeStamp,
                                    'j' => $datePaid,
                                    'l' => $feeTitle,
                                    'm' => $canRemove,
                                    'n' => $isCompulsory,
                                    'o' => $totalPreTax,
                                    'p' => $taxRate,
                                    'q' => $taxAmount,
                                    'r' => $taxTitle,
                                    's' => $dateExpiryTag,
                                    't' => $dateExpiryDate,

                                    'u' => $schoolUpiId,
                                    'v' => $schoolGstin
                                ));
                            } else {
                                $strtCurrentTimeTime = strtotime($timeRightNow);
                                $strtExpiryTime = strtotime($dateExpiry);

                                if ($hasLateFee > 0) {
                                    if ($strtCurrentTimeTime > $strtExpiryTime) {
                                        $tempTotal = $totalPreTax + $lateFee;
                                        $taxAmount = ($tempTotal * $taxRate) / 100;
                                        $totalPostTax = $totalPreTax + $taxAmount + $lateFee;
                                        $lateFeeApplied = 1;
                                    } else {
                                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                                        $totalPostTax = $totalPreTax + $taxAmount;
                                        $hasLateFee = 0;
                                        $lateFeeApplied = 0;
                                    }
                                } else {
                                    $taxAmount = ($totalPreTax * $taxRate) / 100;
                                    $totalPostTax = $totalPreTax + $taxAmount;
                                    $hasLateFee = 0;
                                    $lateFeeApplied = 0;
                                }

                                $amountPaid = $totalPostTax;

                                array_push($responseListOfStudents, array(
                                    '1' => $feeStudentId,
                                    '2' => $studentName,
                                    '3' => $studentAbb,
                                    '4' => $studentHasImage,
                                    '5' => $studentImageLink,
                                    '6' => $studentUserSubAccountType,
                                    '7' => $studentRollNumber,
                                    '8' => $isPaid,
                                    '9' => $amountPaid,
                                    'a' => $lateFeeApplied,
                                    'b' => $lateFee,
                                    'k' => $isOverDue,
                                    'l' => $feeTitle,
                                    'm' => $canRemove,
                                    'n' => $isCompulsory,
                                    'o' => $totalPreTax,
                                    'p' => $taxRate,
                                    'q' => $taxAmount,
                                    'r' => $taxTitle,
                                    's' => $dateExpiryTag,
                                    't' => $dateExpiryDate,

                                    'u' => $schoolUpiId,
                                    'v' => $schoolGstin
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseListOfStudents)) {
                function compare_name($a, $b)
                {
                    return strnatcmp($a['2'], $b['2']);
                }

                usort($responseListOfStudents, 'compare_name');

                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfFeesOverdueFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfExamsToday = "select fee_id from fees where school_id = $schoolId and 
            is_deleted = 0 and is_over_due = 1 and is_closed = 0;";
            $resultListOfExamsToday = mysqli_query($this->con, $queryListOfExamsToday);
            while ($row = mysqli_fetch_array($resultListOfExamsToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfFeesDueFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfExamsToday = "select fee_id from fees where school_id = $schoolId and 
            is_deleted = 0 and is_over_due = 0 and is_closed = 0;";
            $resultListOfExamsToday = mysqli_query($this->con, $queryListOfExamsToday);
            while ($row = mysqli_fetch_array($resultListOfExamsToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudentsWithFeesOverdueFromSchoolId($schoolId)
    {
        try {
            $fee = new fee();
            $iterator = 0;
            $queryListOfExamsToday = "select fee_id from fees where school_id = $schoolId and 
            is_deleted = 0 and is_over_due = 1 and is_closed = 0;";
            $resultListOfExamsToday = mysqli_query($this->con, $queryListOfExamsToday);
            while ($row = mysqli_fetch_array($resultListOfExamsToday)) {
                $feeId = $row['fee_id'];
                $unPaidStudents = $fee->getTotalNumberOfUnPaidStudentsFromFeeId($feeId);
                $iterator = $unPaidStudents + $iterator;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudentsWithFeesDueFromSchoolId($schoolId)
    {
        try {
            $fee = new fee();
            $iterator = 0;
            $queryListOfExamsToday = "select fee_id from fees where school_id = $schoolId and 
            is_deleted = 0 and is_over_due = 0 and is_closed = 0;";
            $resultListOfExamsToday = mysqli_query($this->con, $queryListOfExamsToday);
            while ($row = mysqli_fetch_array($resultListOfExamsToday)) {
                $feeId = $row['fee_id'];
                $unPaidStudents = $fee->getTotalNumberOfUnPaidStudentsFromFeeId($feeId);
                $iterator = $unPaidStudents + $iterator;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeStudentFromFee($schoolId, $feeStudentId, $userPrimeId,
                                         $userAccountId, $userSubAccountType)
    {
        try {
            $fee = new fee();
            $feeId = $fee->getFeeIdFromFeeStudentId($feeStudentId);
            $feeType = $fee->getFeeTypeFromFeeId($feeId);
            $dateLive = $fee->getDateLiveFromFeeId($feeId);
            $isPaid = $fee->getIsPaidFromFeeStudentId($feeStudentId);

            $timeRightNow = getServerTimeComplete();
            $strtCurrentTimeTime = strtotime($timeRightNow);

            $notify = false;
            if (strcasecmp($feeType, 'fee_plan') == 0) {
                $canRemove = 0;
            } else {
                $strtDateLive = strtotime($dateLive);
                if ($strtDateLive > $strtCurrentTimeTime) {
                    $canRemove = 1;
                } else {
                    if ($isPaid > 0) {
                        $canRemove = 0;
                    } else {
                        $notify = true;
                        $canRemove = 1;
                    }
                }
            }

            if ($canRemove > 0) {
                if ($fee->setIsDeletedFromFeeStudentId(1, $feeStudentId)) {
                    if ($notify) {
                        $fee->notifyStudentGuardiansAndSchoolAdminOfFeeCancelled($schoolId, $feeStudentId, $userPrimeId,
                            $userAccountId, $userSubAccountType,$feeId);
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

    private function getFeeTypeUserNameFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $student = new student();
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
            }
                return $studentName;

            case "fee_division": {
                $division = new division();
                $schoolDivId = $this->getSchoolDivIdFromFeeId($feeId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            }
                return $schoolDivName;

            case "fee_class": {
                $classes = new classes();
                $schoolClassId = $this->getSchoolClassIdFromFeeId($feeId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
            }
                return $schoolClassName;

            case "fee_school": {
                $schoolId = $this->getSchoolIdFromFeeId($feeId);
                $school = new school();
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
            }
                return $schoolName;

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentName = $student->getStudentNameFromStudentId($studentId);
            }
                return $studentName;

            default: {
                return "";
            }
        }
    }

    private function getFeeTypeUserAbbFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $student = new student();
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
            }
                return $studentAbb;

            case "fee_division": {
                $division = new division();
                $schoolDivId = $this->getSchoolDivIdFromFeeId($feeId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
            }
                return $schoolDivAbb;

            case "fee_class": {
                $classes = new classes();
                $schoolClassId = $this->getSchoolClassIdFromFeeId($feeId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
            }
                return $schoolClassAbb;

            case "fee_school": {
                $schoolId = $this->getSchoolIdFromFeeId($feeId);
                $school = new school();
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
            }
                return $schoolAbb;

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
            }
                return $studentAbb;

            default: {
                return "";
            }
        }
    }

    private function getFeeTypeUserSubAccountTypeFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $student = new student();
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            }
                return $studentUserSubAccountType;

            case "fee_division":
            case "fee_class":
            case "fee_school": {
            }
                return "SchoolAdmin";

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            }
                return $studentUserSubAccountType;

            default: {
                return "SchoolAdmin";
            }
        }
    }

    private function getFeeTypeUserHasImageFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $student = new student();
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
            }
                return $studentHasImage;

            case "fee_division": {
                $division = new division();
                $schoolDivId = $this->getSchoolDivIdFromFeeId($feeId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            }
                return $schoolDivHasImage;

            case "fee_class": {
                $classes = new classes();
                $schoolClassId = $this->getSchoolClassIdFromFeeId($feeId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
            }
                return $schoolClassHasImage;

            case "fee_school": {
                $schoolId = $this->getSchoolIdFromFeeId($feeId);
                $school = new school();
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            }
                return $schoolHasImage;

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
            }
                return $studentHasImage;

            default: {
                return 0;
            }
        }
    }

    private function getFeeTypeUserImageLinkFromFeeIdAndFeeType($feeId, $feeType)
    {
        switch ($feeType) {
            case "fee_plan": {
                $student = new student();
                $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                $studentId = $this->getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
            }
                return $studentImageLink;

            case "fee_division": {
                $division = new division();
                $schoolDivId = $this->getSchoolDivIdFromFeeId($feeId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            }
                return $schoolDivImageLink;

            case "fee_class": {
                $classes = new classes();
                $schoolClassId = $this->getSchoolClassIdFromFeeId($feeId);
                $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
            }
                return $schoolClassImageLink;

            case "fee_school": {
                $schoolId = $this->getSchoolIdFromFeeId($feeId);
                $school = new school();
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
            }
                return $schoolImageLink;

            case "fee_student": {
                $studentId = $this->getStudentIdFromFeeId($feeId);
                $student = new student();
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
            }
                return $studentImageLink;

            default: {
                return "";
            }
        }
    }

    public function updateFee($schoolId, $feeId, $title,
                              $description, $totalPreTax, $hasLateFee, $lateFee,
                              $taxRate, $taxTitle, $taxAmount,
                              $totalPostTax, $isCompulsory, $dateLive, $dateExpiry,
                              $isDeleted, $userPrimeId, $userAccountId, $userAccountType)
    {

        try {
            if ($this->getIsLiveFromFeeId($feeId) > 0) {
                return false;
            } else {
                if ($this->getIsOverDueFromFeeId($feeId) > 0) {
                    return false;
                } else {
                    if ($this->getIsClosedFromFeeId($feeId) > 0) {
                        return false;
                    } else {
                        if ($this->checkIfFeeIdIsTypeFeePlan($feeId)) {
                            return false;
                        } else {
                            if ($isDeleted > 0) {
                                if ($this->setIsDeletedFromFeeId($isDeleted, $feeId)) {
                                    $this->deletedAllFeeIdAssociatedStudents($feeId);
                                    $this->notifySchoolAdminsOfFeeDeleted($schoolId, $feeId, $title, $description,
                                        $totalPreTax, $taxRate, $taxTitle, $taxAmount,
                                        $totalPostTax, $isCompulsory, $userPrimeId,
                                        $userAccountId, $userAccountType);
                                    return true;
                                } else {
                                    return false;
                                }
                            } else {
                                $stmt = $this->con->prepare("UPDATE fees SET title = ?, description = ?, total_pre_tax = ?,
                                tax_rate = ?,tax_title = ?,tax_amount = ?,total_post_tax = ?,
                                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                                created_by_user_account_type = ?,date_modified = ?,is_compulsory = ?,date_live = ?,date_expiry = ?,
                                has_late_fee = ?,late_fee = ? WHERE fees.fee_id = ?;");
                                $dateModified = getServerTimeComplete();
                                $stmt->bind_param("ssddsddiiississidi", $title, $description, $totalPreTax,
                                    $taxRate, $taxTitle, $taxAmount, $totalPostTax,
                                    $isDeleted, $userPrimeId, $userAccountId,
                                    $userAccountType, $dateModified, $isCompulsory, $dateLive, $dateExpiry,
                                    $hasLateFee, $lateFee, $feeId);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                    $this->notifySchoolAdminsOfFeeChanged($schoolId, $feeId, $title, $description,
                                        $totalPreTax, $taxRate, $taxTitle, $taxAmount,
                                        $totalPostTax, $isCompulsory, $dateLive, $dateExpiry,
                                        $userPrimeId, $userAccountId, $userAccountType);
                                    return true;
                                } else {
                                    $stmt->close();
                                    return false;
                                }
                            }
                        }
                    }
                }
            }

        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function collectPaymentOfFee($schoolId, $feeStudentId, $collectedMethod,
                                        $collectedMethodDetails, $amountPaid, $lateFeeApplied,
                                        $userPrimeId, $userAccountId, $userAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fee_students SET collected_method = ?, collected_method_details = ?, 
            is_paid = ?, collected_by_user_prime_id = ?, collected_by_user_account_id = ?, 
            collected_by_user_account_type = ?,date_modified = ?,date_paid = ?, amount_paid = ?, late_fee_applied = ?
            WHERE fee_students.fee_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $isPaid = 1;
            $stmt->bind_param("ssiiisssdii", $collectedMethod, $collectedMethodDetails, $isPaid, $userPrimeId,
                $userAccountId, $userAccountType, $dateModified, $dateModified, $amountPaid, $lateFeeApplied,
                $feeStudentId);
            if ($stmt->execute()) {
                $stmt->close();

                $fee = new fee();
                $student = new student();
                $cashFlow = new cashFlow();

                $feeId = $fee->getFeeIdFromFeeStudentId($feeStudentId);
                $totalPostTax = $fee->getTotalPostTaxFromFeeId($feeId);

                $studentId = $fee->getStudentIdFromFeeStudentId($feeStudentId);
                $studentName = $student->getStudentNameFromStudentId($studentId);

                $title = $fee->getTitleFromFeeId($feeId);

                $fee->notifyStudentGuardiansAndSchoolAdminOfFeePaymentReceived($schoolId, $collectedMethod, $userPrimeId,
                    $userAccountId, $userAccountType, $totalPostTax,
                    $studentId, $studentName, $title);

                if ($this->checkIfFeeIdIsTypeFeePlan($feeId)) {
                    $primeSchoolFeePlanStudentId = $this->getPrimeSchoolFeePlanStudentIdFromFeeId($feeId);
                    $primeSchoolFeePlanId = $this->getPrimeSchoolFeePlanIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);
                    $hasInstallments = $this->getHasInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                    if ($hasInstallments > 0) {
                        if ($this->checkIfAllFeePlanFeesArePaid($primeSchoolFeePlanStudentId)) {
                            $isPaid = 1;
                            if ($this->setIsPaidFromPrimeSchoolFeePlanStudentId($isPaid, $primeSchoolFeePlanStudentId)) {
                                $this->notifySchoolAdminsAndStudentGuardiansOfInstallmentsOver($schoolId, $feeStudentId, $primeSchoolFeePlanId, $userPrimeId,
                                    $userAccountId, $userAccountType);
                            }
                        }
                    }
                } else {
                    if ($this->checkIfAllStudentsHavePaidFeeFromFeeId($feeId)) {
                        $isClosed = 1;
                        if ($this->setIsClosedFromFeeId($isClosed, $feeId)) {
                            $this->notifySchoolAdminOfFeeCompletedAndClosed($schoolId, $feeId);
                            $this->setIsLiveFromFeeId(0, $feeId);
                            $this->setIsOverDueFromFeeId(0, $feeId);
                        }
                    }
                }

                $todayDate = getTodayDate();

                $firstDayOfMonthDate = new DateTime($todayDate);
                $firstDayOfMonthDate->modify('first day of this month');
                $firstDayOfMonthDate = $firstDayOfMonthDate->format("Y-m-d");

                $cashFlowTitle = $studentName . " - " . $title;
                $cashFlowMonthlyId = $cashFlow->getCashFlowMonthlyIdFromSchoolIdAndFirstMonth($schoolId, $firstDayOfMonthDate);
                $cashFlow->createCashFlowFee($cashFlowMonthlyId, $cashFlowTitle, $userPrimeId,
                    $userAccountId, $userAccountType, $feeStudentId, $amountPaid);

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

    public function listOfStudentPendingFees($studentId, $schoolId)
    {
        try {
            /*
             * feeState = 0 is due
             * feeState = 1 is overdue
            */

            $fee = new fee();
            $subscription = new subscription();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

            $schoolUpiId = $subscription->getUpiIdFromSubscriptionClientId($subscriptionClientId);
            $schoolGstin = $subscription->getGstinFromSubscriptionClientId($subscriptionClientId);

            $timeRightNow = getServerTimeComplete();
            $todayDate = getTodayDate();

            $isDeleted = 0;
            $isPaid = 0;

            $queryListOfFees = "select fee_id,fee_student_id from fee_students where is_deleted = $isDeleted 
            and student_id = $studentId and school_id = $schoolId and is_paid = $isPaid order by date_modified desc;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $feeId = $row['fee_id'];
                $feeStudentId = $row['fee_student_id'];
                $isLive = $fee->getIsLiveFromFeeId($feeId);
                $isOverDue = $fee->getIsOverDueFromFeeId($feeId);
                $isClosed = $fee->getIsClosedFromFeeId($feeId);
                $feeType = $fee->getFeeTypeFromFeeId($feeId);
                $feeUserName = $fee->getFeeTypeUserTagFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserSubAccountType = $fee->getFeeTypeUserSubAccountTypeFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserAbb = $fee->getFeeTypeUserAbbFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserHasImage = $fee->getFeeTypeUserHasImageFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserImageLink = $fee->getFeeTypeUserImageLinkFromFeeIdAndFeeType($feeId, $feeType);

                $title = $fee->getTitleFromFeeId($feeId);
                $description = $fee->getDescriptionFromFeeId($feeId);
                $totalPreTax = $fee->getTotalPreTaxFromFeeId($feeId);
                $taxRate = $fee->getTaxRateFromFeeId($feeId);
                $taxTitle = $fee->getTaxTitleFromFeeId($feeId);
                $hasLateFee = $fee->getHasLateFeeFromFeeId($feeId);
                $lateFee = $fee->getLateFeeFromFeeId($feeId);
                $isCompulsory = $fee->getIsCompulsoryFromFeeId($feeId);

                $dateExpiry = $fee->getDateExpiryFromFeeId($feeId);

                $strtCurrentTimeTime = strtotime($timeRightNow);
                $strtExpiryTime = strtotime($dateExpiry);

                if ($hasLateFee > 0) {
                    if ($strtCurrentTimeTime > $strtExpiryTime) {
                        $tempTotal = $totalPreTax + $lateFee;
                        $taxAmount = ($tempTotal * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount + $lateFee;
                    } else {
                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount;
                        $hasLateFee = 0;
                    }
                } else {
                    $taxAmount = ($totalPreTax * $taxRate) / 100;
                    $totalPostTax = $totalPreTax + $taxAmount;
                    $hasLateFee = 0;
                }

                $feeState = 3;
                if ($isLive > 0) {
                    $dateExpiryTag = getInTime($dateExpiry);
                    $feeState = 0;

                    $date1 = new DateTime($todayDate);
                    $date2 = new DateTime($dateExpiry);
                    $daysLeft = $date2->diff($date1)->format('%a');
                } else if ($isOverDue > 0) {
                    $dateExpiryTag = getTimeAgo($dateExpiry);
                    $feeState = 1;

                    $date1 = new DateTime($dateExpiry);
                    $date2 = new DateTime($todayDate);
                    $daysLeft = $date2->diff($date1)->format('%a');
                } else if ($isClosed > 0) {
                    $feeState = 2;
                    $dateClosed = $this->getDateModifiedFromFeeId($feeId);
                    $dateExpiryTag = getTimeAgo($dateClosed);
                    $daysLeft = 0;
                } else {
                    $dateExpiryTag = "";
                    $daysLeft = 0;
                }

                $dateExpiry = new DateTime($dateExpiry);
                $dateExpiry = $dateExpiry->format('g:i a, jS F Y');

                $dateLive = $fee->getDateLiveFromFeeId($feeId);
                $dateLiveTag = getTimeAgo($dateLive);

                if ($feeState == 3) {
                    /*Do nothing*/
                } else {
                    array_push($responseListOfFees, array(
                        '1' => $title,
                        '2' => $description,
                        '3' => $totalPreTax,
                        '4' => $hasLateFee,
                        '5' => $lateFee,
                        '6' => $taxTitle,
                        '7' => $taxRate,
                        '8' => $taxAmount,
                        '9' => $totalPostTax,
                        'a' => $isCompulsory,
                        'b' => $feeType,
                        'c' => $feeState,
                        'd' => $dateExpiryTag,
                        'e' => $feeUserName,
                        'f' => $feeUserSubAccountType,
                        'g' => $feeUserAbb,
                        'h' => $feeUserHasImage,
                        'i' => $feeUserImageLink,
                        'j' => $dateExpiry,
                        'k' => $dateLive,
                        'l' => $dateLiveTag,
                        'm' => $feeStudentId,
                        'n' => $daysLeft,

                        'o' => $schoolUpiId,
                        'p' => $schoolGstin
                    ));
                }
            }

            if (isset($responseListOfFees)
            ) {
                return $responseListOfFees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentPaidFees($studentId, $schoolId)
    {
        try {
            $user = new user();
            $fee = new fee();
            $isDeleted = 0;
            $isPaid = 1;
            $queryListOfFees = "select fee_student_id,fee_id,date_paid,collected_by_user_account_id,collected_by_user_account_type,
            collected_by_user_prime_id,collected_method from fee_students where is_deleted = $isDeleted and student_id = $studentId 
            and school_id = $schoolId and is_paid = $isPaid order by date_modified desc;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfPaidFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $feeStudentId = $row['fee_student_id'];
                $feeId = $row['fee_id'];
                $datePaid = $row['date_paid'];

                $collectedUserAccountId = $row['collected_by_user_account_id'];
                $collectedUserAccountType = $row['collected_by_user_account_type'];
                $collectedUserPrimeId = $row['collected_by_user_prime_id'];
                $collectedMethod = $row['collected_method'];

                $title = $fee->getTitleFromFeeId($feeId);
                $description = $fee->getDescriptionFromFeeId($feeId);

                $totalPreTax = $fee->getTotalPreTaxFromFeeId($feeId);
                $taxRate = $fee->getTaxRateFromFeeId($feeId);
                $taxTitle = $fee->getTaxTitleFromFeeId($feeId);
                $isCompulsory = $fee->getIsCompulsoryFromFeeId($feeId);
                $hasLateFee = $fee->getHasLateFeeFromFeeId($feeId);
                $lateFee = $fee->getLateFeeFromFeeId($feeId);

                $dateExpiry = $fee->getDateExpiryFromFeeId($feeId);
                //$feeType = $fee->getFeeTypeFromFeeId($feeId);

                $strtPaidTime = strtotime($datePaid);
                $strtExpiryTime = strtotime($dateExpiry);

                if ($hasLateFee > 0) {
                    if ($strtPaidTime > $strtExpiryTime) {
                        $tempTotal = $totalPreTax + $lateFee;
                        $taxAmount = ($tempTotal * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount + $lateFee;
                    } else {
                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount;
                        $hasLateFee = 0;
                    }
                } else {
                    $taxAmount = ($totalPreTax * $taxRate) / 100;
                    $totalPostTax = $totalPreTax + $taxAmount;
                    $hasLateFee = 0;
                }

                $feePaidTimeStamp = getTimeAgo($datePaid);

                $datePaid = new DateTime($datePaid);
                $datePaid = $datePaid->format('g:i a, jS F Y');

                $dateExpiry = new DateTime($dateExpiry);
                $dateExpiry = $dateExpiry->format('g:i a, jS F Y');

                $collectedUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($collectedUserAccountType, $collectedUserAccountId);
                $feePaidByUserHasImage = $user->getOfficialUserHasPic($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);
                if ($feePaidByUserHasImage > 0) {
                    $feePaidByUserImageLink = $user->getOfficialUserPic($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);
                } else {
                    $feePaidByUserImageLink = "";
                }
                $feePaidByUserName = $user->getOfficialUserName($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);
                $feePaidByUserAbb = $user->getOfficialUserAbb($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);


                array_push($responseListOfPaidFees, array(
                    '1' => $feeStudentId,
                    '2' => $title,
                    '3' => $totalPostTax,
                    '4' => $totalPreTax,
                    '5' => $taxTitle,
                    '6' => $taxAmount,
                    '7' => $dateExpiry,
                    '8' => $datePaid,
                    '9' => $isCompulsory,
                    'a' => $feePaidByUserName,
                    'b' => $collectedMethod,
                    'c' => $description,
                    'd' => $feePaidByUserHasImage,
                    'e' => $feePaidByUserImageLink,
                    'f' => $feePaidByUserAbb,
                    'g' => $collectedUserSubAccountType,
                    'h' => $feePaidTimeStamp,
                    'i' => $taxRate,
                    'j' => $hasLateFee,
                    'k' => $lateFee
                ));
            }

            if (isset($responseListOfPaidFees)) {
                return $responseListOfPaidFees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPaymentsOfFees($schoolId)
    {
        /*3 Headers Overdue live Paid*/
        try {
            $student = new student();
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $queryListOfFees = "select * from fee_students where is_deleted = $isDeleted and school_id = $schoolId 
            order by date_modified desc;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfOverdueFees = array();
            $responseListOfLiveFees = array();
            $responseListOfPaidFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $feeId = $row['fee_id'];
                $studentId = $row['student_id'];
                $datePaid = $row['date_paid'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                } else {
                    $studentImageLink = "";
                }

                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                $isPaid = $row['is_paid'];
                if ($this->getIsDeletedFromFeeId($feeId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($isPaid > 0) {
                        $title = $this->getTitleFromFeeId($feeId);
                        $description = $this->getDescriptionFromFeeId($feeId);
                        $totalPostTax = $this->getTotalPostTaxFromFeeId($feeId);
                        $dateExpiry = $this->getDateExpiryFromFeeId($feeId);
                        $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
                        $taxRate = $this->getTaxRateFromFeeId($feeId);
                        $taxTitle = $this->getTaxTitleFromFeeId($feeId);
                        $taxAmount = $this->getTaxAmountFromFeeId($feeId);
                        $isCompulsory = $this->getIsCompulsoryFromFeeId($feeId);

                        $date1 = new DateTime($todayDate);
                        $date2 = new DateTime($dateExpiry);
                        $days = $date2->diff($date1)->format('%a');

                        array_push($responseListOfPaidFees, array(
                            'student_name' => $studentName,
                            'student_has_image' => $studentHasImage,
                            'student_image_link' => $studentImageLink,
                            'student_abb' => $studentAbb,
                            'student_user_sub_account_type' => $studentUserSubAccountType,
                            'title' => $title,
                            'description' => $description,
                            'total_pre_tax' => $totalPreTax,
                            'is_compulsory' => $isCompulsory,
                            'tax_title' => $taxTitle,
                            'tax_rate' => $taxRate,
                            'tax_amount' => $taxAmount,
                            'total_post_tax' => $totalPostTax,
                            'date_expiry' => $dateExpiry,
                            'date_paid' => $datePaid,
                            'days' => $days
                        ));
                    } else {
                        if ($this->getIsLiveFromFeeId($feeId) > 0) {
                            $title = $this->getTitleFromFeeId($feeId);
                            $description = $this->getDescriptionFromFeeId($feeId);
                            $totalPostTax = $this->getTotalPostTaxFromFeeId($feeId);
                            $dateExpiry = $this->getDateExpiryFromFeeId($feeId);
                            $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
                            $taxRate = $this->getTaxRateFromFeeId($feeId);
                            $taxTitle = $this->getTaxTitleFromFeeId($feeId);
                            $taxAmount = $this->getTaxAmountFromFeeId($feeId);
                            $isCompulsory = $this->getIsCompulsoryFromFeeId($feeId);

                            $date1 = new DateTime($todayDate);
                            $date2 = new DateTime($dateExpiry);
                            $days = $date2->diff($date1)->format('%a');

                            array_push($responseListOfLiveFees, array(
                                'student_name' => $studentName,
                                'student_has_image' => $studentHasImage,
                                'student_image_link' => $studentImageLink,
                                'student_abb' => $studentAbb,
                                'student_user_sub_account_type' => $studentUserSubAccountType,
                                'title' => $title,
                                'description' => $description,
                                'total_pre_tax' => $totalPreTax,
                                'is_compulsory' => $isCompulsory,
                                'tax_title' => $taxTitle,
                                'tax_rate' => $taxRate,
                                'tax_amount' => $taxAmount,
                                'total_post_tax' => $totalPostTax,
                                'date_expiry' => $dateExpiry,
                                'days' => $days
                            ));
                        }

                        if ($this->getIsOverDueFromFeeId($feeId) > 0) {
                            $title = $this->getTitleFromFeeId($feeId);
                            $description = $this->getDescriptionFromFeeId($feeId);
                            $totalPostTax = $this->getTotalPostTaxFromFeeId($feeId);
                            $dateExpiry = $this->getDateExpiryFromFeeId($feeId);
                            $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
                            $taxRate = $this->getTaxRateFromFeeId($feeId);
                            $taxTitle = $this->getTaxTitleFromFeeId($feeId);
                            $taxAmount = $this->getTaxAmountFromFeeId($feeId);
                            $isCompulsory = $this->getIsCompulsoryFromFeeId($feeId);

                            $date1 = new DateTime($todayDate);
                            $date2 = new DateTime($dateExpiry);
                            $days = $date2->diff($date1)->format('%a');

                            array_push($responseListOfOverdueFees, array(
                                'student_name' => $studentName,
                                'student_has_image' => $studentHasImage,
                                'student_image_link' => $studentImageLink,
                                'student_abb' => $studentAbb,
                                'student_user_sub_account_type' => $studentUserSubAccountType,
                                'title' => $title,
                                'description' => $description,
                                'total_pre_tax' => $totalPreTax,
                                'is_compulsory' => $isCompulsory,
                                'tax_title' => $taxTitle,
                                'tax_rate' => $taxRate,
                                'tax_amount' => $taxAmount,
                                'total_post_tax' => $totalPostTax,
                                'date_expiry' => $dateExpiry,
                                'days' => $days
                            ));
                        }
                    }
                }
            }

            if (isset($responseListOfPaidFees) &&
                isset($responseListOfLiveFees) &&
                isset($responseListOfOverdueFees)
            ) {
                $json = array('paid_fees' => $responseListOfPaidFees,
                    'live_fees' => $responseListOfLiveFees,
                    'over_due_fees' => $responseListOfOverdueFees);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsAllFeesPlans($schoolId)
    {
        /*List of students and their fee plans*/
        try {
            $student = new student();
            $queryListOfFees = "select * from prime_school_fee_plan_students where school_id = $schoolId order by date_created;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $studentId = $row['student_id'];
                $isPaid = $row['is_paid'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                } else {
                    $studentImageLink = "";
                }

                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $primeSchoolFeePlanStudentId = $row['prime_school_fee_plan_student_id'];
                $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                $isPublic = $this->getIsPublicFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $planTitle = $this->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $hasInstallments = $this->getHasInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $numberOfDaysBetweenInstallments = $this->getNumberOfDaysBetweenInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $totalPostTax = $this->getTotalPostTaxFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $numberOfInstallments = $this->getNumberOfInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

                array_push($responseListOfFees, array(
                    'prime_school_fee_plan_student_id' => $primeSchoolFeePlanStudentId,
                    'student_id' => $studentId,
                    'is_paid' => $isPaid,
                    'student_name' => $studentName,
                    'student_has_image' => $studentHasImage,
                    'student_image' => $studentImageLink,
                    'student_abb' => $studentAbb,
                    'user_sub_account_type' => $studentUserSubAccountType,
                    'is_public' => $isPublic,
                    'total_post_tax' => $totalPostTax,
                    'plan_title' => $planTitle,
                    'has_installments' => $hasInstallments,
                    'number_of_installments' => $numberOfInstallments,
                    'number_of_days_between_installments' => $numberOfDaysBetweenInstallments
                ));
            }

            if (isset($responseListOfFees)) {
                return $responseListOfFees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsCurrentFeesPlans($schoolId)
    {
        try {
            $isExpired = 0;
            $student = new student();
            $queryListOfFees = "select * from prime_school_fee_plan_students where school_id = $schoolId 
            and is_expired = $isExpired order by date_created;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $studentId = $row['student_id'];
                $isPaid = $row['is_paid'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                } else {
                    $studentImageLink = "";
                }

                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $primeSchoolFeePlanStudentId = $row['prime_school_fee_plan_student_id'];
                $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                $isPublic = $this->getIsPublicFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $planTitle = $this->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $hasInstallments = $this->getHasInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $numberOfDaysBetweenInstallments = $this->getNumberOfDaysBetweenInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $totalPostTax = $this->getTotalPostTaxFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $numberOfInstallments = $this->getNumberOfInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

                array_push($responseListOfFees, array(
                    'prime_school_fee_plan_student_id' => $primeSchoolFeePlanStudentId,
                    'student_id' => $studentId,
                    'is_paid' => $isPaid,
                    'student_name' => $studentName,
                    'student_has_image' => $studentHasImage,
                    'student_image' => $studentImageLink,
                    'student_abb' => $studentAbb,
                    'user_sub_account_type' => $studentUserSubAccountType,
                    'is_public' => $isPublic,
                    'total_post_tax' => $totalPostTax,
                    'plan_title' => $planTitle,
                    'has_installments' => $hasInstallments,
                    'number_of_installments' => $numberOfInstallments,
                    'number_of_days_between_installments' => $numberOfDaysBetweenInstallments
                ));
            }

            if (isset($responseListOfFees)) {
                $json = array('list_of_fees' => $responseListOfFees);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsOfFee($feeId)
    {
        /*List of students of a particular fee .. 2 headers paid and pending*/
        try {
            $user = new user();
            $fee = new fee();
            $student = new student();
            $subscription = new subscription();

            $schoolId = $fee->getSchoolIdFromFeeId($feeId);
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

            $schoolUpiId = $subscription->getUpiIdFromSubscriptionClientId($subscriptionClientId);
            $schoolGstin = $subscription->getGstinFromSubscriptionClientId($subscriptionClientId);

            $responseListOfStudents = array();

            $timeRightNow = getServerTimeComplete();

            $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
            $taxRate = $this->getTaxRateFromFeeId($feeId);
            $hasLateFee = $fee->getHasLateFeeFromFeeId($feeId);
            $lateFee = $fee->getLateFeeFromFeeId($feeId);
            $dateExpiry = $fee->getDateExpiryFromFeeId($feeId);
            $isOverDue = $fee->getIsOverDueFromFeeId($feeId);
            $feeTitle = $fee->getTitleFromFeeId($feeId);
            $feeType = $fee->getFeeTypeFromFeeId($feeId);
            $dateLive = $fee->getDateLiveFromFeeId($feeId);
            $isCompulsory = $fee->getIsCompulsoryFromFeeId($feeId);
            $taxTitle = $fee->getTaxTitleFromFeeId($feeId);

            if ($isOverDue > 0) {
                $dateExpiryTag = getTimeAgo($dateExpiry);
            } else {
                $dateExpiryTag = getInTime($dateExpiry);
            }

            $dateExpiryDate = new DateTime($dateExpiry);
            $dateExpiryDate = $dateExpiryDate->format('g:i a, jS F Y');

            $isDeleted = 0;

            $queryListOfFees = "select fee_student_id, is_paid, amount_paid,
            late_fee_applied, collected_by_user_account_id, collected_by_user_account_type,
            collected_by_user_prime_id, collected_method, student_id, date_paid
            from fee_students where is_deleted = $isDeleted and fee_id = $feeId 
            order by date_modified desc;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $feeStudentId = $row['fee_student_id'];
                $studentId = $row['student_id'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                $isPaid = $row['is_paid'];
                if ($isPaid > 0) {
                    $canRemove = 0;
                    $amountPaid = $row['amount_paid'];
                    $lateFeeApplied = $row['late_fee_applied'];

                    $collectedUserAccountId = $row['collected_by_user_account_id'];
                    $collectedUserAccountType = $row['collected_by_user_account_type'];
                    $collectedUserPrimeId = $row['collected_by_user_prime_id'];
                    $collectedMethod = $row['collected_method'];
                    $datePaid = $row['date_paid'];

                    if ($lateFeeApplied > 0) {
                        $tempTotal = $totalPreTax + $lateFee;
                        $taxAmount = ($tempTotal * $taxRate) / 100;
                    } else {
                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                    }

                    $feePaidTimeStamp = getTimeAgo($datePaid);

                    $datePaid = new DateTime($datePaid);
                    $datePaid = $datePaid->format('g:i a, jS F Y');

                    $collectedUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($collectedUserAccountType,
                        $collectedUserAccountId);
                    $feePaidByUserHasImage = $user->getOfficialUserHasPic($collectedUserPrimeId,
                        $collectedUserAccountId, $collectedUserSubAccountType);
                    if ($feePaidByUserHasImage > 0) {
                        $feePaidByUserImageLink = $user->getOfficialUserPic($collectedUserPrimeId,
                            $collectedUserAccountId, $collectedUserSubAccountType);
                    } else {
                        $feePaidByUserImageLink = "";
                    }
                    $feePaidByUserName = $user->getOfficialUserName($collectedUserPrimeId,
                        $collectedUserAccountId, $collectedUserSubAccountType);
                    $feePaidByUserAbb = $user->getOfficialUserAbb($collectedUserPrimeId,
                        $collectedUserAccountId, $collectedUserSubAccountType);

                    array_push($responseListOfStudents, array(
                        '1' => $feeStudentId,
                        '2' => $studentName,
                        '3' => $studentAbb,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentUserSubAccountType,
                        '7' => $studentRollNumber,
                        '8' => $isPaid,
                        '9' => $amountPaid,
                        'a' => $lateFeeApplied,
                        'b' => $lateFee,
                        'c' => $collectedMethod,
                        'd' => $feePaidByUserName,
                        'e' => $feePaidByUserAbb,
                        'f' => $collectedUserSubAccountType,
                        'g' => $feePaidByUserImageLink,
                        'h' => $feePaidByUserHasImage,
                        'i' => $feePaidTimeStamp,
                        'j' => $datePaid,
                        'l' => $feeTitle,
                        'm' => $canRemove,
                        'n' => $isCompulsory,
                        'o' => $totalPreTax,
                        'p' => $taxRate,
                        'q' => $taxAmount,
                        'r' => $taxTitle,
                        's' => $dateExpiryTag,
                        't' => $dateExpiryDate,

                        'u' => $schoolUpiId,
                        'v' => $schoolGstin
                    ));
                } else {
                    $strtCurrentTimeTime = strtotime($timeRightNow);
                    $strtExpiryTime = strtotime($dateExpiry);

                    if ($hasLateFee > 0) {
                        if ($strtCurrentTimeTime > $strtExpiryTime) {
                            $tempTotal = $totalPreTax + $lateFee;
                            $taxAmount = ($tempTotal * $taxRate) / 100;
                            $totalPostTax = $totalPreTax + $taxAmount + $lateFee;
                            $lateFeeApplied = 1;
                        } else {
                            $taxAmount = ($totalPreTax * $taxRate) / 100;
                            $totalPostTax = $totalPreTax + $taxAmount;
                            $hasLateFee = 0;
                            $lateFeeApplied = 0;
                        }
                    } else {
                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount;
                        $hasLateFee = 0;
                        $lateFeeApplied = 0;
                    }

                    $amountPaid = $totalPostTax;

                    if (strcasecmp($feeType, 'fee_plan') == 0) {
                        $canRemove = 0;
                    } else {
                        $strtDateLive = strtotime($dateLive);
                        if ($strtDateLive > $strtCurrentTimeTime) {
                            $canRemove = 1;
                        } else {
                            $canRemove = 0;
                        }
                    }

                    array_push($responseListOfStudents, array(
                        '1' => $feeStudentId,
                        '2' => $studentName,
                        '3' => $studentAbb,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentUserSubAccountType,
                        '7' => $studentRollNumber,
                        '8' => $isPaid,
                        '9' => $amountPaid,
                        'a' => $lateFeeApplied,
                        'b' => $lateFee,
                        'k' => $isOverDue,
                        'l' => $feeTitle,
                        'm' => $canRemove,
                        'n' => $isCompulsory,
                        'o' => $totalPreTax,
                        'p' => $taxRate,
                        'q' => $taxAmount,
                        'r' => $taxTitle,
                        's' => $dateExpiryTag,
                        't' => $dateExpiryDate,

                        'u' => $schoolUpiId,
                        'v' => $schoolGstin
                    ));
                }
            }

            if (isset($responseListOfStudents)) {
                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllCourseYearFees($schoolId, $isPublic)
    {
        try {
            $course = new course();
            $user = new user();
            if ($isPublic > 0) {
                $queryListOfFees = "select * from prime_school_fee_plans where school_id = $schoolId 
                and is_public = $isPublic order by date_created;";
            } else {
                $queryListOfFees = "select * from prime_school_fee_plans where school_id = $schoolId 
                order by date_created;";
            }

            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                $primeSchoolFeeId = $row['prime_school_fee_id'];
                $isPublic = $row['is_public'];
                $planTitle = $row['plan_title'];
                $planDescription = $row['plan_description'];
                $hasInstallments = $row['has_installments'];
                $numberOfDaysBetweenInstallments = $row['number_of_days_between_installments'];
                $numberOfInstallments = $row['number_of_installments'];

                $totalPreTaxCost = $row['total_pre_tax_cost'];
                $taxRate = $row['tax_rate'];
                $taxTitle = $row['tax_title'];
                $taxCost = $row['tax_cost'];
                $totalPostTax = $row['total_post_tax'];

                $dateCreated = $row['date_created'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserAccountType = $row['created_by_user_account_type'];
                $createdByUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($createdByUserAccountType, $createdByUserAccountId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeeId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                if ($courseHasImage > 0) {
                    $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                } else {
                    $courseImageLink = "";
                }
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);

                array_push($responseListOfFees, array(
                    'prime_school_fee_plan_id' => $primeSchoolFeePlanId,
                    'is_public' => $isPublic,
                    'plan_title' => $planTitle,
                    'plan_description' => $planDescription,
                    'has_installments' => $hasInstallments,
                    'number_of_days' => $numberOfDaysBetweenInstallments,
                    'number_of_installments' => $numberOfInstallments,
                    'total_pre_tax' => $totalPreTaxCost,
                    'tax_rate' => $taxRate,
                    'tax_title' => $taxTitle,
                    'tax_cost' => $taxCost,
                    'total_post_tax' => $totalPostTax,
                    'date_created' => $dateCreated,
                    'course_year_title' => $courseYearTitle,
                    'course_title' => $courseTitle,
                    'course_has_image' => $courseHasImage,
                    'course_image_link' => $courseImageLink,
                    'course_abb' => $courseAbb,
                    'number_of_days_between_installments' => $createdByUserName
                ));
            }

            if (isset($responseListOfFees)) {
                $json = array('list_of_fees' => $responseListOfFees);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCoursesOfferedIdCourseYearFees($schoolId, $coursesOfferedId, $isPublic)
    {
        try {
            $course = new course();
            $user = new user();
            if ($isPublic > 0) {
                $queryListOfFees = "select * from prime_school_fee_plans where school_id = $schoolId and is_public = $isPublic
                order by date_created;";
            } else {
                $queryListOfFees = "select * from prime_school_fee_plans where school_id = $schoolId order by date_created;";
            }

            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            $responseListOfFees = array();

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                $primeSchoolFeeId = $row['prime_school_fee_id'];
                $currentCoursesOfferedId = $this->getCoursesOfferedIdFromPrimeSchoolFeeId($primeSchoolFeeId);
                if ($currentCoursesOfferedId == $coursesOfferedId) {
                    $isPublic = $row['is_public'];
                    $planTitle = $row['plan_title'];
                    $planDescription = $row['plan_description'];
                    $hasInstallments = $row['has_installments'];
                    $numberOfDaysBetweenInstallments = $row['number_of_days_between_installments'];
                    $numberOfInstallments = $row['number_of_installments'];

                    $totalPreTaxCost = $row['total_pre_tax_cost'];
                    $taxRate = $row['tax_rate'];
                    $taxTitle = $row['tax_title'];
                    $taxCost = $row['tax_cost'];
                    $totalPostTax = $row['total_post_tax'];

                    $dateCreated = $row['date_created'];
                    $createdByUserPrimeId = $row['created_by_user_prime_id'];
                    $createdByUserAccountId = $row['created_by_user_account_id'];
                    $createdByUserAccountType = $row['created_by_user_account_type'];
                    $createdByUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($createdByUserAccountType, $createdByUserAccountId);
                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                    $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeeId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                    $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                    $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                    $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                    if ($courseHasImage > 0) {
                        $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                    } else {
                        $courseImageLink = "";
                    }
                    $courseAbb = $course->getCourseAbbFromCourseId($courseId);

                    array_push($responseListOfFees, array(
                        'prime_school_fee_plan_id' => $primeSchoolFeePlanId,
                        'is_public' => $isPublic,
                        'plan_title' => $planTitle,
                        'plan_description' => $planDescription,
                        'has_installments' => $hasInstallments,
                        'number_of_days' => $numberOfDaysBetweenInstallments,
                        'number_of_installments' => $numberOfInstallments,
                        'total_pre_tax' => $totalPreTaxCost,
                        'tax_rate' => $taxRate,
                        'tax_title' => $taxTitle,
                        'tax_cost' => $taxCost,
                        'total_post_tax' => $totalPostTax,
                        'date_created' => $dateCreated,
                        'course_year_title' => $courseYearTitle,
                        'course_title' => $courseTitle,
                        'course_has_image' => $courseHasImage,
                        'course_image_link' => $courseImageLink,
                        'course_abb' => $courseAbb,
                        'number_of_days_between_installments' => $createdByUserName
                    ));
                }
            }

            if (isset($responseListOfFees)) {
                $json = array('list_of_fees' => $responseListOfFees);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addStudentToFeePlan($schoolId, $studentId, $primeSchoolFeePlanId,
                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $isDeleted = 0;
            $isPaid = 0;
            $isExpired = 0;
            $stmt = $this->con->prepare("INSERT INTO prime_school_fee_plan_students (school_id,prime_school_fee_plan_id, 
            student_id, is_paid, is_expired, is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_account_type,date_created,date_completed) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiisss", $schoolId, $primeSchoolFeePlanId, $studentId,
                $isPaid, $isExpired, $isDeleted,
                $userPrimeId, $userAccountId, $createdByUserAccountType,
                $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $primeSchoolFeePlanStudentId = mysqli_insert_id($this->con);
                $stmt->close();
                $this->createFeePlanFee($schoolId, $primeSchoolFeePlanStudentId, $primeSchoolFeePlanId, $studentId,
                    $userPrimeId, $userAccountId, $createdByUserAccountType);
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

    public function createFeePlanFee($schoolId, $primeSchoolFeePlanStudentId, $primeSchoolFeePlanId, $studentId,
                                     $userPrimeId, $userAccountId, $userAccountType)
    {
        $student = new student();
        $course = new course();
        $studentName = $student->getStudentNameFromStudentId($studentId);
        $primeSchoolFeeId = $this->getPrimeSchoolFeeIdFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
        $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeeId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
        $courseTitle = $course->getCourseTitleFromCourseId($courseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
        $planTitle = $this->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

        $hasInstallments = $this->getHasInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
        if ($hasInstallments > 0) {
            $dateLive = getServerTimeComplete();
            $numberOfInstallments = $this->getNumberOfInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $numberOfDaysBetweenInstallments = $this->getNumberOfDaysBetweenInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $feeType = "fee_plan";
            $setDateExpiry = $dateLive;
            for ($loop = 0; $loop < $numberOfInstallments; $loop++) {
                $installmentNumber = $loop + 1;

                $title = "Course yearly fee of student " . $studentName . " for course " . $courseTitle . " year " . $courseYearTitle .
                    " plan " . $planTitle . " installment no - " . $installmentNumber;
                $description = $this->getPlanDescriptionFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

                $totalPreTax = $this->getTotalPreTaxCostFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $totalPreTax = round($totalPreTax / $numberOfInstallments, 2);

                $taxRate = $this->getTaxRateFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $taxTitle = $this->getTaxTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

                $taxAmount = $this->getTaxCostFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $taxAmount = round($taxAmount / $numberOfInstallments, 2);

                $totalPostTax = $this->getTotalPostTaxFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
                $totalPostTax = round($totalPostTax / $numberOfInstallments, 2);

                $dateExpiry = new DateTime($setDateExpiry);
                $dateExpiry->modify('+ ' . $numberOfDaysBetweenInstallments . ' days');
                $dateExpiry = $dateExpiry->format('Y-m-d H:i:s.u');
                $setDateExpiry = $dateExpiry;
                $isCompulsory = 1;

                $this->createFee($schoolId, $primeSchoolFeePlanStudentId, $feeType, $title,
                    $description, $totalPreTax, $taxRate, $taxTitle, $taxAmount,
                    $totalPostTax, $dateLive, $dateExpiry, $isCompulsory,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        } else {
            $feeType = "fee_plan";
            $title = "Course yearly fee of student " . $studentName . " for course " . $courseTitle . " year " . $courseYearTitle . " plan " . $planTitle;
            $description = $this->getPlanDescriptionFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $totalPreTax = $this->getTotalPreTaxCostFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $taxRate = $this->getTaxRateFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $taxTitle = $this->getTaxTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $taxAmount = $this->getTaxCostFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $totalPostTax = $this->getTotalPostTaxFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);
            $dateLive = getServerTimeComplete();
            $dateExpiry = new DateTime($dateLive);
            $dateExpiry->modify('+ 7 days');
            $dateExpiry = $dateExpiry->format('Y-m-d H:i:s.u');
            $isCompulsory = 1;
            $this->createFee($schoolId, $primeSchoolFeePlanStudentId, $feeType, $title,
                $description, $totalPreTax, $taxRate, $taxTitle, $taxAmount,
                $totalPostTax, $dateLive, $dateExpiry, $isCompulsory,
                $userPrimeId, $userAccountId, $userAccountType);
        }
    }

    private function createSchoolDivFeeStudentList($schoolId, $feeId, $schoolDivId,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentFees = "select student_id from prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId;";
            $resultListOfStudentFees = mysqli_query($this->con, $queryListOfStudentFees);

            while ($row = mysqli_fetch_array($resultListOfStudentFees)) {
                $studentId = $row['student_id'];
                $this->createFeeStudent($schoolId, $feeId, $studentId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createSchoolClassFeeStudentList($schoolId, $feeId, $schoolClassId,
                                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentFees = "select student_id from prime_students where is_deleted = $isDeleted and school_class_id = $schoolClassId;";
            $resultListOfStudentFees = mysqli_query($this->con, $queryListOfStudentFees);

            while ($row = mysqli_fetch_array($resultListOfStudentFees)) {
                $studentId = $row['student_id'];
                $this->createFeeStudent($schoolId, $feeId, $studentId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createSchoolFeeStudentList($feeId, $schoolId, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentFees = "select student_id from prime_students where is_deleted = $isDeleted and school_id = $schoolId;";
            $resultListOfStudentFees = mysqli_query($this->con, $queryListOfStudentFees);

            while ($row = mysqli_fetch_array($resultListOfStudentFees)) {
                $studentId = $row['student_id'];
                $this->createFeeStudent($schoolId, $feeId, $studentId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createFeeStudent($schoolId, $feeId, $studentId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO fee_students (fee_id, student_id, collected_method, is_paid, 
            collected_method_details, collected_by_user_prime_id, collected_by_user_account_id, 
            collected_by_user_account_type,date_created,date_modified,date_paid,is_deleted,school_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isPaid = 0;
            $collectedMethod = "";
            $collectedMethodDetails = "";
            $isDeleted = 0;

            $stmt->bind_param("iisisiissssii", $feeId, $studentId, $collectedMethod,
                $isPaid, $collectedMethodDetails, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated, $dateCreated, $isDeleted, $schoolId);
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

    private function createPrimeSchoolFeeIdFromCoursesOfferedIdAndCourseYearId($coursesOfferedId, $courseYearId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_school_fees (course_year_id, courses_offered_id, school_id) 
            VALUES (?,?,?);");
            $stmt->bind_param("iii", $coursesOfferedId, $courseYearId, $schoolId);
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

    private function getCoursesOfferedIdFromPrimeSchoolFeeId($primeSchoolFeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT courses_offered_id FROM prime_school_fees WHERE prime_school_fee_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($coursesOfferedId);
                $stmt->fetch();
                $stmt->close();
                return $coursesOfferedId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM prime_school_fee_plan_students 
            WHERE prime_school_fee_plan_student_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPrimeSchoolFeeIdFromCoursesOfferedIdAndCourseYearId($coursesOfferedId, $courseYearId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_school_fee_id FROM prime_school_fees WHERE course_year_id = ? 
            AND courses_offered_id = ? AND school_id = ?;");
            $stmt->bind_param("iii", $courseYearId, $coursesOfferedId, $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfFeeIdIsTypeFeePlan($feeId)
    {
        try {
            $feeType = "fee_plan";
            $stmt = $this->con->prepare("SELECT fee_id FROM fees WHERE fee_id = ? AND fee_type = ?;");
            $stmt->bind_param("is", $feeId, $feeType);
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

    private function getTotalNumberOfStudentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanFeeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM prime_school_fee_plan_students 
            WHERE prime_school_fee_plan_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeSchoolFeePlanFeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberPaidOfStudentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanFeeId)
    {
        try {
            $isDeleted = 0;
            $isPaid = 1;
            $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM prime_school_fee_plan_students 
            WHERE prime_school_fee_plan_id = ? AND is_deleted = ? AND is_paid = ?;");
            $stmt->bind_param("iii", $primeSchoolFeePlanFeeId, $isDeleted, $isPaid);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfStudentsFromFeeId($feeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT fee_student_id FROM fee_students WHERE fee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $feeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfPaidStudentsFromFeeId($feeId)
    {
        try {
            $isDeleted = 0;
            $isPaid = 1;
            $stmt = $this->con->prepare("SELECT fee_student_id FROM fee_students WHERE fee_id = ? AND is_deleted = ? AND is_paid =?;");
            $stmt->bind_param("iii", $feeId, $isDeleted, $isPaid);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfUnPaidStudentsFromFeeId($feeId)
    {
        try {
            $isDeleted = 0;
            $isPaid = 0;
            $stmt = $this->con->prepare("SELECT fee_student_id FROM fee_students WHERE fee_id = ? AND is_deleted = ? AND is_paid = ?;");
            $stmt->bind_param("iii", $feeId, $isDeleted, $isPaid);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfCoursesOfferedIdAndCourseYearIdExistsInPrimeSchoolFees($coursesOfferedId, $courseYearId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_school_fee_id FROM prime_school_fees WHERE courses_offered_id = ? 
            AND course_year_id = ? AND school_id = ?;");
            $stmt->bind_param("iis", $coursesOfferedId, $courseYearId, $schoolId);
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

    private function setIsClosedFromFeeId($isClosed, $feeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fees SET is_closed = ?,date_modified = ? 
            WHERE fees.fee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isClosed, $dateModified, $feeId);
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

    private function setIsDeletedFromFeeId($isDeleted, $feeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fees SET is_deleted = ?,date_modified = ? 
            WHERE fees.fee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $feeId);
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

    private function setIsDeletedFromPrimeSchoolFeePlanId($isDeleted, $primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_school_fee_plans SET is_deleted = ?,date_modified = ? 
            WHERE prime_school_fee_plans.prime_school_fee_plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $primeSchoolFeePlanId);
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

    private function setIsDeletedFromFeeStudentId($isDeleted, $feeStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fee_students SET is_deleted = ?,date_modified = ? 
            WHERE fee_students.fee_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $feeStudentId);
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

    private function deletedAllFeeIdAssociatedStudents($feeId)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentFees = "select fee_student_id from fee_students where is_deleted = $isDeleted and fee_id = $feeId;";
            $resultListOfStudentFees = mysqli_query($this->con, $queryListOfStudentFees);

            while ($row = mysqli_fetch_array($resultListOfStudentFees)) {
                $feeStudentId = $row['fee_student_id'];
                $newIsDeleted = 1;
                $this->setIsDeletedFromFeeStudentId($newIsDeleted, $feeStudentId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasLateFeeFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_late_fee FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasLateFee);
                $stmt->fetch();
                $stmt->close();
                return $hasLateFee;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLateFeeFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT late_fee FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($lateFee);
                $stmt->fetch();
                $stmt->close();
                return $lateFee;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFeeTypeFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT fee_type FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($feeType);
                $stmt->fetch();
                $stmt->close();
                return $feeType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsCompulsoryFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_compulsory FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isCompulsory);
                $stmt->fetch();
                $stmt->close();
                return $isCompulsory;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsLiveFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_live FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getIsOverDueFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_over_due FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOverDue);
                $stmt->fetch();
                $stmt->close();
                return $isOverDue;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsClosedFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getIsDeletedFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getTitleFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getDescriptionFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_year_id FROM prime_school_fees WHERE prime_school_fee_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearId);
                $stmt->fetch();
                $stmt->close();
                return $courseYearId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalPostTaxFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_post_tax FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalPostTax);
                $stmt->fetch();
                $stmt->close();
                return $totalPostTax;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateLiveFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_live FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateLive);
                $stmt->fetch();
                $stmt->close();
                return $dateLive;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateModifiedFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getDateExpiryFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_expiry FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateExpiry);
                $stmt->fetch();
                $stmt->close();
                return $dateExpiry;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalPreTaxFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_pre_tax FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalPreTax);
                $stmt->fetch();
                $stmt->close();
                return $totalPreTax;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxRateFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_rate FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxRate);
                $stmt->fetch();
                $stmt->close();
                return $taxRate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxTitleFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_title FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxTitle);
                $stmt->fetch();
                $stmt->close();
                return $taxTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxAmountFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_amount FROM fees WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxAmount);
                $stmt->fetch();
                $stmt->close();
                return $taxAmount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsPublicFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_public FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPublic);
                $stmt->fetch();
                $stmt->close();
                return $isPublic;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_installments FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasInstallments);
                $stmt->fetch();
                $stmt->close();
                return $hasInstallments;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_installments FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfInstallments);
                $stmt->fetch();
                $stmt->close();
                return $numberOfInstallments;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfDaysBetweenInstallmentsFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_days_between_installments FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfDaysBetweenInstallments);
                $stmt->fetch();
                $stmt->close();
                return $numberOfDaysBetweenInstallments;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalPostTaxFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_post_tax FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalPostTax);
                $stmt->fetch();
                $stmt->close();
                return $totalPostTax;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalPreTaxCostFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_pre_tax_cost FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalPostTax);
                $stmt->fetch();
                $stmt->close();
                return $totalPostTax;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxRateFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_rate FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxRate);
                $stmt->fetch();
                $stmt->close();
                return $taxRate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_title FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxTitle);
                $stmt->fetch();
                $stmt->close();
                return $taxTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxCostFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_cost FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxCost);
                $stmt->fetch();
                $stmt->close();
                return $taxCost;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPrimeSchoolFeePlanStudentIdFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM fee_plan_fee WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeSchoolFeePlanStudentId);
                $stmt->fetch();
                $stmt->close();
                return $primeSchoolFeePlanStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPrimeSchoolFeePlanIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_school_fee_plan_id FROM prime_school_fee_plan_students 
            WHERE prime_school_fee_plan_student_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeSchoolFeePlanId);
                $stmt->fetch();
                $stmt->close();
                return $primeSchoolFeePlanId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_title FROM prime_school_fee_plans 
            WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($planTitle);
                $stmt->fetch();
                $stmt->close();
                return $planTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolDivIdFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM fee_division WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolClassIdFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM fee_class WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolClassId);
                $stmt->fetch();
                $stmt->close();
                return $schoolClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM fee_school WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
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

    private function getStudentIdFromFeeId($feeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM fee_students WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFeeIdFromFeeStudentId($feeStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT fee_id FROM fee_students WHERE fee_student_id = ?;");
            $stmt->bind_param("i", $feeStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($feeId);
                $stmt->fetch();
                $stmt->close();
                return $feeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPrimeSchoolFeeIdFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_school_fee_id FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeSchoolFeeId);
                $stmt->fetch();
                $stmt->close();
                return $primeSchoolFeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPlanDescriptionFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_description FROM prime_school_fee_plans WHERE prime_school_fee_plan_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($planDescription);
                $stmt->fetch();
                $stmt->close();
                return $planDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfAllFeePlanFeesArePaid($primeSchoolFeePlanStudentId)
    {
        try {
            $queryListOfStudentFeePlanFees = "select fee_id from fee_plan_fee where prime_school_fee_plan_student_id = $primeSchoolFeePlanStudentId;";
            $resultListOfStudentFeePlanFees = mysqli_query($this->con, $queryListOfStudentFeePlanFees);
            $counter = 0;
            while ($row = mysqli_fetch_array($resultListOfStudentFeePlanFees)) {
                $feeId = $row['fee_id'];
                if ($this->checkIfAllStudentsHavePaidFeeFromFeeId($feeId)) {
                    /*Do nothing*/
                } else {
                    $counter++;
                }
            }
            if ($counter > 0) {
                return false;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfAllStudentsHavePaidFeeFromFeeId($feeId)
    {
        try {
            $isDeleted = 0;
            $queryListOfFeeStudents = "select is_paid from fee_students where fee_id = $feeId and is_deleted = $isDeleted;";
            $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
            $counter = 0;
            while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                $isPaid = $row['is_paid'];
                if ($isPaid > 0) {
                    /*Do nothing*/
                } else {
                    $counter++;
                }
            }
            if ($counter > 0) {
                return false;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsPaidFromPrimeSchoolFeePlanStudentId($isPaid, $primeSchoolFeePlanStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_school_fee_plan_students SET is_paid = ?,date_completed = ? 
            WHERE prime_school_fee_plan_students.prime_school_fee_plan_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPaid, $dateModified, $primeSchoolFeePlanStudentId);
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

    private function setIsLiveFromFeeId($isLive, $feeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fees SET is_live = ?,date_modified = ? 
            WHERE fees.fee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isLive, $dateModified, $feeId);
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

    private function setOneDayNotificationSentFromFeeId($oneDayNotificationSent, $feeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fees SET one_day_notification_sent = ?,date_modified = ? 
            WHERE fees.fee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $oneDayNotificationSent, $dateModified, $feeId);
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

    private function setOneHourNotificationSentFromFeeId($oneHourNotificationSent, $feeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fees SET one_hour_notification_sent = ?,date_modified = ? 
            WHERE fees.fee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $oneHourNotificationSent, $dateModified, $feeId);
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

    private function setIsOverDueFromFeeId($isOverDue, $feeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE fees SET is_over_due = ?,date_modified = ? 
            WHERE fees.fee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isOverDue, $dateModified, $feeId);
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

    private function getStudentIdFromFeeStudentId($feeStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM fee_students WHERE fee_student_id = ?;");
            $stmt->bind_param("i", $feeStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function closeFee($schoolId, $feeId, $userPrimeId,
                             $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromFeeId($feeId) > 0) {
                return false;
            } else {
                if ($this->getIsClosedFromFeeId($feeId) > 0) {
                    return true;
                } else {
                    $isClosed = 1;
                    if ($this->setIsClosedFromFeeId($isClosed, $feeId)) {
                        $this->setIsLiveFromFeeId(0, $feeId);
                        $this->setIsOverDueFromFeeId(0, $feeId);
                        $this->notifySchoolAdminsOfFeeClosed($schoolId, $feeId, $userPrimeId,
                            $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function feeManager()
    {
        try {
            $subscription = new subscription();
            $timeRightNow = getServerTimeComplete();

            $oneDayAhead = new DateTime($timeRightNow);
            $oneDayAhead->modify('+ 24 hours');
            $oneDayAhead = $oneDayAhead->format('Y-m-d H:i:s.u');

            $oneHourAhead = new DateTime($timeRightNow);
            $oneHourAhead->modify('+ 24 hours');
            $oneHourAhead = $oneHourAhead->format('Y-m-d H:i:s.u');

            $isDeleted = 0;
            $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $schoolId = $row['school_id'];
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                    /*Is live*/
                    $isClosed = 0;
                    $isLive = 0;
                    $isOverDue = 0;
                    $queryListOfNonLiveFees = "select fee_id, title, fee_type, description, total_pre_tax, tax_rate,
                    tax_title, tax_amount, total_post_tax, is_compulsory, date_live, date_expiry 
                    from fees where school_id = $schoolId and is_live = $isLive and is_deleted = $isDeleted 
                    and is_closed = $isClosed and is_over_due = $isOverDue and date_live <= '$timeRightNow'
                    and date_expiry >= '$timeRightNow';";
                    $resultListOfNonLiveFees = mysqli_query($this->con, $queryListOfNonLiveFees);
                    while ($row = mysqli_fetch_array($resultListOfNonLiveFees)) {
                        $feeId = $row['fee_id'];
                        $isLive = 1;
                        if ($this->setIsLiveFromFeeId($isLive, $feeId)) {
                            $this->setIsOverDueFromFeeId(0, $feeId);
                            $title = $row['title'];
                            $feeType = $row['fee_type'];
                            $description = $row['description'];
                            $totalPreTax = $row['total_pre_tax'];
                            $taxRate = $row['tax_rate'];
                            $taxTitle = $row['tax_title'];
                            $taxAmount = $row['tax_amount'];
                            $totalPostTax = $row['total_post_tax'];
                            $isCompulsory = $row['is_compulsory'];
                            $dateLive = $row['date_live'];
                            $dateExpiry = $row['date_expiry'];

                            $isPaid = 0;
                            $queryListOfFeeStudents = "select student_id from fee_students where fee_id = $feeId and is_paid = $isPaid
                            and is_deleted = $isDeleted order by date_created;";
                            $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
                            while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                                $studentId = $row['student_id'];
                                $this->notifyStudentGuardiansOfNewFeeLive($schoolId, $dateExpiry,
                                    $studentId, $title, $description,
                                    $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $isCompulsory);
                            }

                            $this->notifySchoolAdminsOfFeeLive($schoolId, $feeId, $title,
                                $feeType, $totalPreTax,
                                $taxRate, $taxTitle, $taxAmount,
                                $totalPostTax, $isCompulsory,
                                $dateLive, $dateExpiry);
                        }
                    }


                    /*One day notification sent*/
                    $isClosed = 0;
                    $oneDayNotificationSent = 0;
                    $isLive = 1;
                    $isOverDue = 0;
                    $queryListOfNonOneDayNotificationFees = "select fee_id, title, fee_type, description, total_pre_tax, tax_rate,
                    tax_title, tax_amount, total_post_tax, is_compulsory, date_live, date_expiry from fees where school_id = $schoolId 
                    and is_live = $isLive and one_day_notification_sent = $oneDayNotificationSent and is_deleted = $isDeleted 
                    and is_over_due = $isOverDue and is_closed = $isClosed and date_expiry <= '$oneDayAhead';";
                    $resultListOfNonOneDayNotificationFees = mysqli_query($this->con, $queryListOfNonOneDayNotificationFees);
                    while ($row = mysqli_fetch_array($resultListOfNonOneDayNotificationFees)) {
                        $feeId = $row['fee_id'];
                        $oneDayNotificationSent = 1;
                        if ($this->setOneDayNotificationSentFromFeeId($oneDayNotificationSent, $feeId)) {
                            $title = $row['title'];
                            $feeType = $row['fee_type'];
                            $description = $row['description'];
                            $totalPreTax = $row['total_pre_tax'];
                            $taxRate = $row['tax_rate'];
                            $taxTitle = $row['tax_title'];
                            $taxAmount = $row['tax_amount'];
                            $totalPostTax = $row['total_post_tax'];
                            $isCompulsory = $row['is_compulsory'];
                            $dateLive = $row['date_live'];
                            $dateExpiry = $row['date_expiry'];

                            $isPaid = 0;
                            $queryListOfFeeStudents = "select student_id from fee_students where fee_id = $feeId and is_paid = $isPaid
                            and is_deleted = $isDeleted order by date_created;";
                            $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
                            while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                                $studentId = $row['student_id'];
                                $this->notifyStudentGuardiansOfOneDayLeftForFeeToExpire($schoolId, $dateExpiry,
                                    $studentId, $title, $description,
                                    $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $isCompulsory);
                            }

                            $this->notifySchoolAdminsOfOneDayLeftForFeeToExpire($schoolId, $feeId, $title,
                                $feeType, $totalPreTax,
                                $taxRate, $taxTitle, $taxAmount,
                                $totalPostTax, $isCompulsory,
                                $dateLive, $dateExpiry);
                        }
                    }

                    /*One hour notification sent*/
                    $isClosed = 0;
                    $oneHourNotificationSent = 0;
                    $isLive = 1;
                    $isOverDue = 0;
                    $queryListOfNonOneHourNotificationFees = "select fee_id, title, fee_type, description, total_pre_tax, tax_rate,
                    tax_title, tax_amount, total_post_tax, is_compulsory, date_live, date_expiry from fees where school_id = $schoolId 
                    and is_live = $isLive and one_hour_notification_sent = $oneHourNotificationSent and is_deleted = $isDeleted 
                    and is_over_due = $isOverDue and is_closed = $isClosed and date_expiry <= '$oneHourAhead';";
                    $resultListOfNonOneHourNotificationFees = mysqli_query($this->con, $queryListOfNonOneHourNotificationFees);
                    while ($row = mysqli_fetch_array($resultListOfNonOneHourNotificationFees)) {
                        $feeId = $row['fee_id'];
                        $oneHourNotificationSent = 1;
                        if ($this->setOneHourNotificationSentFromFeeId($oneHourNotificationSent, $feeId)) {
                            $title = $row['title'];
                            $feeType = $row['fee_type'];
                            $description = $row['description'];
                            $totalPreTax = $row['total_pre_tax'];
                            $taxRate = $row['tax_rate'];
                            $taxTitle = $row['tax_title'];
                            $taxAmount = $row['tax_amount'];
                            $totalPostTax = $row['total_post_tax'];
                            $isCompulsory = $row['is_compulsory'];
                            $dateLive = $row['date_live'];
                            $dateExpiry = $row['date_expiry'];
                            $isPaid = 0;
                            $queryListOfFeeStudents = "select student_id from fee_students where fee_id = $feeId and is_paid = $isPaid
                            and is_deleted = $isDeleted order by date_created;";
                            $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
                            while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                                $studentId = $row['student_id'];
                                $this->notifyStudentGuardiansOfOneHourLeftForFeeToExpire($schoolId, $dateExpiry,
                                    $studentId, $title, $description,
                                    $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $isCompulsory);
                            }

                            $this->notifySchoolAdminsOfOneHourLeftForFeeToExpire($schoolId, $feeId, $title,
                                $feeType, $totalPreTax,
                                $taxRate, $taxTitle, $taxAmount,
                                $totalPostTax, $isCompulsory,
                                $dateLive, $dateExpiry);
                        }
                    }

                    /*Is over due*/
                    $isClosed = 0;
                    $isLive = 1;
                    $isOverDue = 0;
                    $queryListOfExpiringFees = "select fee_id, title, fee_type, description, total_pre_tax, tax_rate,
                    tax_title, tax_amount, total_post_tax, is_compulsory, date_live, date_expiry from fees where school_id = $schoolId 
                    and is_over_due = $isOverDue and is_live = $isLive and is_deleted = $isDeleted 
                    and is_closed = $isClosed and date_expiry <= '$timeRightNow';";
                    $resultListOfExpiringFees = mysqli_query($this->con, $queryListOfExpiringFees);
                    while ($row = mysqli_fetch_array($resultListOfExpiringFees)) {
                        $feeId = $row['fee_id'];
                        $isOverDue = 1;
                        if ($this->setIsOverDueFromFeeId($isOverDue, $feeId)) {
                            $this->setIsLiveFromFeeId(0, $feeId);
                            $title = $row['title'];
                            $feeType = $row['fee_type'];
                            $description = $row['description'];
                            $totalPreTax = $row['total_pre_tax'];
                            $taxRate = $row['tax_rate'];
                            $taxTitle = $row['tax_title'];
                            $taxAmount = $row['tax_amount'];
                            $totalPostTax = $row['total_post_tax'];
                            $isCompulsory = $row['is_compulsory'];
                            $dateLive = $row['date_live'];
                            $dateExpiry = $row['date_expiry'];
                            $isPaid = 0;
                            $queryListOfFeeStudents = "select student_id from fee_students where fee_id = $feeId and is_paid = $isPaid
                            and is_deleted = $isDeleted order by date_created;";
                            $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
                            while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                                $studentId = $row['student_id'];
                                $this->notifyStudentGuardiansOfFeeOverDue($schoolId, $dateExpiry,
                                    $studentId, $title, $description,
                                    $totalPreTax, $taxRate, $taxTitle,
                                    $taxAmount, $totalPostTax, $isCompulsory);
                            }

                            $this->notifySchoolAdminsOfFeeOverDue($schoolId, $feeId, $title,
                                $feeType, $totalPreTax,
                                $taxRate, $taxTitle, $taxAmount,
                                $totalPostTax, $isCompulsory,
                                $dateLive, $dateExpiry);
                        }
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifySchoolAdminsAndStudentGuardiansOfInstallmentsOver($schoolId, $feeStudentId, $primeSchoolFeePlanId,
                                                                             $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        /*SMS Sent*/
        $user = new user();
        $school = new school();
        $student = new student();
        $course = new course();

        $typeId = "fee_payment_received";

        $studentId = $this->getStudentIdFromFeeStudentId($feeStudentId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $planTitle = $this->getPlanTitleFromPrimeSchoolFeePlanId($primeSchoolFeePlanId);

        $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeePlanId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);

        $courseTitle = $course->getCourseTitleFromCourseId($courseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);

        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Final installment payment of fee plan " . $planTitle . " has been received. There are no more installments left. - Final installment of fee";
        $contentText = "Fee was for the course " . $courseTitle . " and year " . $courseYearTitle;

        $guardianContentTitle = "Final installment payment of " . $studentName . "'s fee plan " . $planTitle . " has been received. There are no more installments left. - Final installment of fee";
        $guardianContentText = "Fee was for the course " . $courseTitle . " and year " . $courseYearTitle;

        $schoolAdminContentTitle = $schoolAdminUserName . "'s has received final installment payment of " . $studentName . "'s fee plan " . $planTitle . " has been received. There are no more installments left. - Final installment of fee";
        $schoolAdminContentText = "Fee was for the course " . $courseTitle . " and year " . $courseYearTitle;


        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $sendSms = true;
        $smsText = $contentTitle . " ." . $contentText . " - Sent by " . $schoolTitle . ". From - Aya app";

        $userIsPrime = true;

        $notificationHasImage = 0;
        $notificationImageLink = "";

        $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText,
            $guardianContentTitle, $guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationHasImage,
            $notificationImageLink, $studentUserId, $userIsPrime,
            $studentUserPrimeId, $studentId, $studentUserSubAccountType);

        /*School Admins*/

        $sendSms = false;
        $smsText = "";

        if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $student->getStudentImageLinkFromStudentId($studentId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $notificationHasImage, $notificationImageLink, $schoolAdminUserId,
                    $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                    $schoolAdminUserSubAccountType);
            }
        }
    }

    public function notifyOfFeePayment($schoolId, $feeId)
    {
        /*Notification*/
        if ($this->getIsLiveFromFeeId($feeId)) {
            if ($this->getIsDeletedFromFeeId($feeId)) {
                /*Do nothing*/
                return false;
            } else {
                $typeId = "fee_payment_notice";

                $student = new student();
                $user = new user();
                $school = new school();

                $sendSms = true;
                $userIsPrime = true;

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $feeType = $this->getFeeTypeFromFeeId($feeId);
                $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);

                $isCompulsory = $this->getIsCompulsoryFromFeeId($feeId);
                if ($isCompulsory > 0) {
                    $isCompulsory = "Yes";
                } else {
                    $isCompulsory = "No";
                }

                $dateExpiry = $this->getDateExpiryFromFeeId($feeId);
                $dateExpiry = new DateTime($dateExpiry);

                $timeRightNow = getServerTimeComplete();

                $date1 = new DateTime($timeRightNow);  //current date or any date
                $diff = $dateExpiry->diff($date1)->format("%a");  //find difference

                $days = intval($diff);
                $dateExpiry = $dateExpiry->format('D F jS Y g i a');

                if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $notificationImageLink = "";

                $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
                $taxTitle = $this->getTaxTitleFromFeeId($feeId);
                $taxRate = $this->getTaxRateFromFeeId($feeId);
                $taxAmount = $this->getTaxAmountFromFeeId($feeId);
                $totalPostTax = $this->getTotalPostTaxFromFeeId($feeId);
                $description = $this->getDescriptionFromFeeId($feeId);
                $feeTitle = $this->getTitleFromFeeId($feeId);

                $lines = array();

                $lines[0] = "Fee title - " . $feeTitle;
                $lines[1] = "Fee type - " . $feeUserType;
                $lines[2] = "Is compulsory - " . $isCompulsory;
                $lines[3] = "Total pre tax - " . $totalPreTax;
                $lines[4] = "Tax title - " . $taxTitle;
                $lines[5] = "Tax rate - " . $taxRate;
                $lines[6] = "Tax cost - " . $taxAmount;
                $lines[7] = "Final total - " . $totalPostTax;
                $lines[8] = "Last due date - " . $dateExpiry;
                $lines[9] = "Number of days left - " . $days;
                $lines[10] = "Description - " . $description;

                $isDeleted = 0;
                $isPaid = 0;
                $queryListOfFeeStudents = "select student_id from fee_students where fee_id = $feeId and is_paid = $isPaid
                            and is_deleted = $isDeleted order by date_created;";
                $resultListOfFeeStudents = mysqli_query($this->con, $queryListOfFeeStudents);
                while ($row = mysqli_fetch_array($resultListOfFeeStudents)) {
                    $studentId = $row['student_id'];
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                    $studentName = $student->getStudentNameFromStudentId($studentId);

                    $contentTitle = "Fee titled ' " . $feeTitle . " ' payment of " . $totalPostTax . " ₹ is pending. Last due date is " . $dateExpiry . " - Fee payment notice";
                    $contentText = "";

                    $guardianContentTitle = $studentName . "'s fee titled ' " . $feeTitle . " ' payment of " . $totalPostTax . " ₹ is pending. Last due date is " . $dateExpiry . " - Fee payment notice";
                    $guardianContentText = "";

                    $smsText = "Fee payment notice for student " . $studentName .
                        ".\n Fee title - " . $feeTitle .
                        ".\n Fee type - " . $feeUserType .
                        ".\n Is compulsory - " . $isCompulsory .
                        ".\n Total pre tax - " . $totalPreTax .
                        ".\n Tax title - " . $taxTitle .
                        ".\n Tax rate - " . $taxRate .
                        ".\n Tax cost - " . $taxAmount .
                        ".\n Final total - " . $totalPostTax .
                        ".\n Last due date - " . $dateExpiry .
                        ".\n Number of days left - " . $days .
                        ".\n Description - " . $description .
                        ".\n Sent by - " . $schoolTitle .
                        ".\n From - Aya app";

                    $this->sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText, $lines,
                        $guardianContentTitle, $guardianContentText,
                        $hasLargeIcon, $largeIconLink, $notificationImageLink,
                        $studentUserId, $userIsPrime, $studentUserPrimeId,
                        $studentId, $studentUserSubAccountType);
                }
                return true;
            }
        } else {
            return false;
        }

    }

    private function notifySchoolAdminsOfFeePlanDeleted($schoolId, $isPublic, $planTitle, $hasInstallments,
                                                        $numberOfInstallments, $numberOfDaysBetweenInstallments,
                                                        $totalPreTaxCost, $taxRate, $taxTitle,
                                                        $taxCost, $totalPostTax, $userPrimeId,
                                                        $userAccountId, $userAccountType, $primeSchoolFeePlanId)
    {
        /*Notification*/
        $typeId = "fee_plan_deleted";
        $school = new school();
        $user = new user();
        $course = new course();

        $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeePlanId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);

        $courseTitle = $course->getCourseTitleFromCourseId($courseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has deleted the fee plan titled ' " . $planTitle . " ' - Fee plan deleted";
        $schoolAdminContentText = "Course - " . $courseTitle . ". Course year - " . $courseYearTitle;

        if ($isPublic > 0) {
            $isPublic = "Yes";
        } else {
            $isPublic = "No";
        }

        $lines = array();

        if ($hasInstallments > 0) {
            $hasInstallments = "Yes";

            $lines[0] = "Plan title - " . $planTitle;
            $lines[1] = "Is public - " . $isPublic;
            $lines[2] = "Has installments - " . $hasInstallments;
            $lines[3] = "Number of installments - " . $numberOfInstallments;
            $lines[4] = "Days between installments - " . $numberOfDaysBetweenInstallments;
            $lines[5] = "Total pre tax - " . $totalPreTaxCost;
            $lines[6] = "Tax title - " . $taxTitle;
            $lines[7] = "Tax rate - " . $taxRate;
            $lines[8] = "Tax cost - " . $taxCost;
            $lines[9] = "Final total - " . $totalPostTax;
        } else {
            $hasInstallments = "No";

            $lines[0] = "Plan title - " . $planTitle;
            $lines[1] = "Is public - " . $isPublic;
            $lines[2] = "Has installments - " . $hasInstallments;
            $lines[3] = "Total pre tax - " . $totalPreTaxCost;
            $lines[4] = "Tax title - " . $taxTitle;
            $lines[5] = "Tax rate - " . $taxRate;
            $lines[6] = "Tax cost - " . $taxCost;
            $lines[7] = "Final total - " . $totalPostTax;
        }

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfFeePlanUpdated($schoolId, $isPublic, $planTitle, $hasInstallments,
                                                        $numberOfInstallments, $numberOfDaysBetweenInstallments,
                                                        $totalPreTaxCost, $taxRate, $taxTitle,
                                                        $taxCost, $totalPostTax, $userPrimeId,
                                                        $userAccountId, $userAccountType, $primeSchoolFeePlanId)
    {
        /*Notification*/
        $typeId = "fee_plan_changed";
        $school = new school();
        $user = new user();
        $course = new course();

        $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeePlanId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);

        $courseTitle = $course->getCourseTitleFromCourseId($courseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has made some changes to the fee plan titled ' " . $planTitle . " ' - Fee plan changed";
        $schoolAdminContentText = "Course - " . $courseTitle . ". Course year - " . $courseYearTitle;

        if ($isPublic > 0) {
            $isPublic = "Yes";
        } else {
            $isPublic = "No";
        }

        $lines = array();

        if ($hasInstallments > 0) {
            $hasInstallments = "Yes";

            $lines[0] = "Plan title - " . $planTitle;
            $lines[1] = "Is public - " . $isPublic;
            $lines[2] = "Has installments - " . $hasInstallments;
            $lines[3] = "Number of installments - " . $numberOfInstallments;
            $lines[4] = "Days between installments - " . $numberOfDaysBetweenInstallments;
            $lines[5] = "Total pre tax - " . $totalPreTaxCost;
            $lines[6] = "Tax title - " . $taxTitle;
            $lines[7] = "Tax rate - " . $taxRate;
            $lines[8] = "Tax cost - " . $taxCost;
            $lines[9] = "Final total - " . $totalPostTax;
        } else {
            $hasInstallments = "No";

            $lines[0] = "Plan title - " . $planTitle;
            $lines[1] = "Is public - " . $isPublic;
            $lines[2] = "Has installments - " . $hasInstallments;
            $lines[3] = "Total pre tax - " . $totalPreTaxCost;
            $lines[4] = "Tax title - " . $taxTitle;
            $lines[5] = "Tax rate - " . $taxRate;
            $lines[6] = "Tax cost - " . $taxCost;
            $lines[7] = "Final total - " . $totalPostTax;
        }

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfNewFeePlanCreated($schoolId, $isPublic, $planTitle, $hasInstallments,
                                                           $courseYearId, $numberOfInstallments,
                                                           $numberOfDaysBetweenInstallments, $totalPreTaxCost, $taxRate,
                                                           $taxTitle, $taxCost, $totalPostTax,
                                                           $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_plan_created";
        $school = new school();
        $user = new user();
        $course = new course();

        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);

        $courseTitle = $course->getCourseTitleFromCourseId($courseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has created a new fee plan titled ' " . $planTitle . " ' - New fee plan created";
        $schoolAdminContentText = "Course - " . $courseTitle . ". Course year - " . $courseYearTitle;

        if ($isPublic > 0) {
            $isPublic = "Yes";
        } else {
            $isPublic = "No";
        }

        $lines = array();

        if ($hasInstallments > 0) {
            $hasInstallments = "Yes";

            $lines[0] = "Plan title - " . $planTitle;
            $lines[1] = "Is public - " . $isPublic;
            $lines[2] = "Has installments - " . $hasInstallments;
            $lines[3] = "Number of installments - " . $numberOfInstallments;
            $lines[4] = "Days between installments - " . $numberOfDaysBetweenInstallments;
            $lines[5] = "Total pre tax - " . $totalPreTaxCost;
            $lines[6] = "Tax title - " . $taxTitle;
            $lines[7] = "Tax rate - " . $taxRate;
            $lines[8] = "Tax cost - " . $taxCost;
            $lines[9] = "Final total - " . $totalPostTax;
        } else {
            $hasInstallments = "No";

            $lines[0] = "Plan title - " . $planTitle;
            $lines[1] = "Is public - " . $isPublic;
            $lines[2] = "Has installments - " . $hasInstallments;
            $lines[3] = "Total pre tax - " . $totalPreTaxCost;
            $lines[4] = "Tax title - " . $taxTitle;
            $lines[5] = "Tax rate - " . $taxRate;
            $lines[6] = "Tax cost - " . $taxCost;
            $lines[7] = "Final total - " . $totalPostTax;
        }

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfNewFeePlanFeeCreated($schoolId, $studentId, $primeSchoolFeePlanStudentId,
                                                              $title, $description, $totalPreTax,
                                                              $taxRate, $taxTitle, $taxAmount, $totalPostTax,
                                                              $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_created";
        $school = new school();
        $user = new user();
        $course = new course();
        $student = new student();

        $studentName = $student->getStudentNameFromStudentId($studentId);

        $primeSchoolFeePlanId = $this->getPrimeSchoolFeePlanIdFromPrimeSchoolFeePlanStudentId($primeSchoolFeePlanStudentId);

        $courseYearId = $this->getCourseYearIdFromPrimeSchoolFeeId($primeSchoolFeePlanId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);

        $courseTitle = $course->getCourseTitleFromCourseId($courseId);
        $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $student->getStudentImageLinkFromStudentId($studentId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has created a new fee titled ' " . $title . " ' - New student course yearly fee created";
        $schoolAdminContentText = "Student - " . $studentName . "Course - " . $courseTitle . ". Course year - " . $courseYearTitle;

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - Course yearly fee";
        $lines[2] = "Total pre tax - " . $totalPreTax;
        $lines[3] = "Tax title - " . $taxTitle;
        $lines[4] = "Tax rate - " . $taxRate;
        $lines[5] = "Tax cost - " . $taxAmount;
        $lines[6] = "Final total - " . $totalPostTax;
        $lines[7] = "Student - " . $studentName;
        $lines[8] = "Course - " . $courseTitle;
        $lines[9] = "Course Year - " . $courseYearTitle;
        $lines[10] = "Description - " . $description;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfNewSchoolDivisionFeeCreated($schoolId, $schoolDivId, $title,
                                                                     $isCompulsory, $description, $totalPreTax, $taxRate, $taxTitle,
                                                                     $taxAmount, $totalPostTax, $dateLive, $dateExpiry,
                                                                     $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_created";
        $school = new school();
        $user = new user();
        $division = new division();

        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has created a new fee titled ' " . $title . " ' - New division fee created";
        $schoolAdminContentText = "Division - " . $divisionName;

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - Division fee";
        $lines[2] = "Compulsory - " . $isCompulsory;
        $lines[3] = "Total pre tax - " . $totalPreTax;
        $lines[4] = "Tax title - " . $taxTitle;
        $lines[5] = "Tax rate - " . $taxRate;
        $lines[6] = "Tax cost - " . $taxAmount;
        $lines[7] = "Final total - " . $totalPostTax;
        $lines[8] = "Division - " . $divisionName;
        $lines[9] = "Date live - " . $dateLive;
        $lines[10] = "Date of expiry - " . $dateExpiry;
        $lines[11] = "Description - " . $description;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId and school_admin_activate_app = $appActivated 
        order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfNewSchoolClassFeeCreated($schoolId, $schoolClassId, $title,
                                                                  $isCompulsory, $description, $totalPreTax, $taxRate, $taxTitle,
                                                                  $taxAmount, $totalPostTax, $dateLive, $dateExpiry,
                                                                  $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_created";
        $school = new school();
        $user = new user();
        $classes = new classes();

        $classesName = $classes->getClassNameFromSchoolClassId($schoolClassId);

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        if ($classes->getClassHasImageFromSchoolClassId($schoolClassId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has created a new fee titled ' " . $title . " ' - New class fee created";
        $schoolAdminContentText = "Class - " . $classesName;

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - Class fee";
        $lines[2] = "Compulsory - " . $isCompulsory;
        $lines[3] = "Total pre tax - " . $totalPreTax;
        $lines[4] = "Tax title - " . $taxTitle;
        $lines[5] = "Tax rate - " . $taxRate;
        $lines[6] = "Tax cost - " . $taxAmount;
        $lines[7] = "Final total - " . $totalPostTax;
        $lines[8] = "Class - " . $classesName;
        $lines[9] = "Date live - " . $dateLive;
        $lines[10] = "Date of expiry - " . $dateExpiry;
        $lines[11] = "Description - " . $description;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    /*Here Start*/
    private function notifySchoolAdminsOfNewSchoolFeeCreated($schoolId, $title, $description, $isCompulsory,
                                                             $totalPreTax, $taxRate, $taxTitle,
                                                             $taxAmount, $totalPostTax, $dateLive, $dateExpiry,
                                                             $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_created";
        $school = new school();
        $user = new user();

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has created a new fee titled ' " . $title . " ' - New school fee created";
        $schoolAdminContentText = "The fee is for all the students in the school.";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - Class fee";
        $lines[2] = "Compulsory - " . $isCompulsory;
        $lines[3] = "Total pre tax - " . $totalPreTax;
        $lines[4] = "Tax title - " . $taxTitle;
        $lines[5] = "Tax rate - " . $taxRate;
        $lines[6] = "Tax cost - " . $taxAmount;
        $lines[7] = "Final total - " . $totalPostTax;
        $lines[8] = "Date live - " . $dateLive;
        $lines[9] = "Date of expiry - " . $dateExpiry;
        $lines[10] = "Description - " . $description;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    /*Here End*/

    private function notifySchoolAdminsOfNewIndividualStudentFeeCreated($schoolId, $title, $studentId,
                                                                        $isCompulsory, $description, $totalPreTax, $taxRate,
                                                                        $taxTitle, $taxAmount, $totalPostTax, $dateLive,
                                                                        $dateExpiry, $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_created";
        $school = new school();
        $user = new user();
        $student = new student();

        $studentName = $student->getStudentNameFromStudentId($studentId);

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);
        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has created a new fee titled ' " . $title . " ' - New individual student fee created";
        $schoolAdminContentText = "The fee is for the student " . $studentName;

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - Individual student fee";
        $lines[2] = "Student - " . $studentName;
        $lines[3] = "Compulsory - " . $isCompulsory;
        $lines[4] = "Total pre tax - " . $totalPreTax;
        $lines[5] = "Tax title - " . $taxTitle;
        $lines[6] = "Tax rate - " . $taxRate;
        $lines[7] = "Tax cost - " . $taxAmount;
        $lines[8] = "Final total - " . $totalPostTax;
        $lines[9] = "Date live - " . $dateLive;
        $lines[10] = "Date of expiry - " . $dateExpiry;
        $lines[11] = "Description - " . $description;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfFeeDeleted($schoolId, $feeId, $title, $description,
                                                    $totalPreTax, $taxRate, $taxTitle, $taxAmount,
                                                    $totalPostTax, $isCompulsory, $userPrimeId,
                                                    $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_deleted";
        $school = new school();
        $user = new user();

        $feeType = $this->getFeeTypeFromFeeId($feeId);
        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }


        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has deleted a fee titled ' " . $title . " ' - Fee deleted";
        $schoolAdminContentText = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Compulsory - " . $isCompulsory;
        $lines[3] = "Total pre tax - " . $totalPreTax;
        $lines[4] = "Tax title - " . $taxTitle;
        $lines[5] = "Tax rate - " . $taxRate;
        $lines[6] = "Tax cost - " . $taxAmount;
        $lines[7] = "Final total - " . $totalPostTax;
        $lines[8] = "Description - " . $description;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfFeeChanged($schoolId, $feeId, $title, $description,
                                                    $totalPreTax, $taxRate, $taxTitle, $taxAmount,
                                                    $totalPostTax, $isCompulsory, $dateLive, $dateExpiry,
                                                    $userPrimeId, $userAccountId, $userAccountType)
    {
        /*Notification*/
        $typeId = "fee_changed";
        $school = new school();
        $user = new user();

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $feeType = $this->getFeeTypeFromFeeId($feeId);
        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $messageImageLink = "";

        $schoolAdminContentTitle = $schoolAdminUserName . " has changed a fee titled ' " . $title . " ' - Fee changed";
        $schoolAdminContentText = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Compulsory - " . $isCompulsory;
        $lines[3] = "Total pre tax - " . $totalPreTax;
        $lines[4] = "Tax title - " . $taxTitle;
        $lines[5] = "Tax rate - " . $taxRate;
        $lines[6] = "Tax cost - " . $taxAmount;
        $lines[7] = "Final total - " . $totalPostTax;
        $lines[8] = "Description - " . $description;
        $lines[9] = "Date live - " . $dateLive;
        $lines[10] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminOfFeeCompletedAndClosed($schoolId, $feeId)
    {
        /*Notification*/

        $typeId = "fee_closed";
        $school = new school();
        $user = new user();

        $title = $this->getTitleFromFeeId($feeId);
        $dateLive = $this->getDateLiveFromFeeId($feeId);
        $dateExpiry = $this->getDateExpiryFromFeeId($feeId);

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $feeType = $this->getFeeTypeFromFeeId($feeId);
        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $isCompulsory = $this->getIsCompulsoryFromFeeId($feeId);

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageImageLink = "";

        $schoolAdminContentTitle = "The fee titled ' " . $title . " ' has received all its payments from students. Hence the fee was closed automatically - Fee closed";
        $schoolAdminContentText = "";

        $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
        $taxTitle = $this->getTaxTitleFromFeeId($feeId);
        $taxRate = $this->getTaxRateFromFeeId($feeId);
        $taxAmount = $this->getTaxAmountFromFeeId($feeId);
        $totalPostTax = $this->getTotalPostTaxFromFeeId($feeId);


        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Compulsory - " . $isCompulsory;
        $lines[3] = "Total pre tax - " . $totalPreTax;
        $lines[4] = "Tax title - " . $taxTitle;
        $lines[5] = "Tax rate - " . $taxRate;
        $lines[6] = "Tax cost - " . $taxAmount;
        $lines[7] = "Final total - " . $totalPostTax;
        $lines[8] = "Date live - " . $dateLive;
        $lines[9] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                $sendSms, $smsText, $schoolAdminContentTitle,
                $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                $messageImageLink, $lines,
                $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                $schoolAdminId, $schoolAdminUserSubAccountType);
        }
    }

    private function notifySchoolAdminsOfFeeClosed($schoolId, $feeId, $userPrimeId,
                                                   $userAccountId, $userSubAccountType)
    {
        /*Notification*/
        $typeId = "fee_closed";
        $school = new school();
        $user = new user();

        $title = $this->getTitleFromFeeId($feeId);
        $dateLive = $this->getDateLiveFromFeeId($feeId);
        $dateExpiry = $this->getDateExpiryFromFeeId($feeId);

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $feeType = $this->getFeeTypeFromFeeId($feeId);
        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        $isCompulsory = $this->getIsCompulsoryFromFeeId($feeId);

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $totalNumberOfStudents = $this->getTotalNumberOfStudentsFromFeeId($feeId);
        $totalNumberOfPaidStudents = $this->getTotalNumberOfPaidStudentsFromFeeId($feeId);

        $schoolAdminContentTitle = $schoolAdminUserName . " closed the fee titled ' " . $title . " ' - Fee closed";
        $schoolAdminContentText = "";

        $totalPreTax = $this->getTotalPreTaxFromFeeId($feeId);
        $taxTitle = $this->getTaxTitleFromFeeId($feeId);
        $taxRate = $this->getTaxRateFromFeeId($feeId);
        $taxAmount = $this->getTaxAmountFromFeeId($feeId);
        $totalPostTax = $this->getTotalPostTaxFromFeeId($feeId);

        $lines = array();

        $messageImageLink = "";

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Total paid students - " . $totalNumberOfPaidStudents;
        $lines[3] = "Total students - " . $totalNumberOfStudents;
        $lines[4] = "Compulsory - " . $isCompulsory;
        $lines[5] = "Total pre tax - " . $totalPreTax;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[8] = "Tax cost - " . $taxAmount;
        $lines[9] = "Final total - " . $totalPostTax;
        $lines[10] = "Date live - " . $dateLive;
        $lines[11] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsOfFeeLive($schoolId, $feeId, $title,
                                                 $feeType, $totalPreTax,
                                                 $taxRate, $taxTitle, $taxAmount,
                                                 $totalPostTax, $isCompulsory,
                                                 $dateLive, $dateExpiry)
    {
        /*Notification*/

        $typeId = "fee_live";
        $school = new school();
        $user = new user();

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);
        $totalNumberOfStudents = $this->getTotalNumberOfStudentsFromFeeId($feeId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageImageLink = "";

        $schoolAdminContentTitle = "The fee titled ' " . $title . " ' is now live - Fee live";
        $schoolAdminContentText = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Total number of students - " . $totalNumberOfStudents;
        $lines[3] = "Compulsory - " . $isCompulsory;
        $lines[4] = "Total pre tax - " . $totalPreTax;
        $lines[5] = "Tax title - " . $taxTitle;
        $lines[6] = "Tax rate - " . $taxRate;
        $lines[7] = "Tax cost - " . $taxAmount;
        $lines[8] = "Final total - " . $totalPostTax;
        $lines[9] = "Date live - " . $dateLive;
        $lines[10] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                $sendSms, $smsText, $schoolAdminContentTitle,
                $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                $messageImageLink, $lines,
                $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                $schoolAdminId, $schoolAdminUserSubAccountType);
        }
    }

    private function notifySchoolAdminsOfOneDayLeftForFeeToExpire($schoolId, $feeId, $title,
                                                                  $feeType, $totalPreTax,
                                                                  $taxRate, $taxTitle, $taxAmount,
                                                                  $totalPostTax, $isCompulsory,
                                                                  $dateLive, $dateExpiry)
    {
        /*Notification*/
        $typeId = "fee_notifications";
        $school = new school();
        $user = new user();

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D, F jS Y, g:i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D, F jS Y, g:i a');

        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);
        $totalNumberOfStudents = $this->getTotalNumberOfStudentsFromFeeId($feeId);
        $totalNumberOfPaidStudents = $this->getTotalNumberOfPaidStudentsFromFeeId($feeId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageImageLink = "";

        $schoolAdminContentTitle = "The fee titled ' " . $title . " ' will expire in one day - Fee expiring in one day";
        $schoolAdminContentText = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Total number of students - " . $totalNumberOfStudents;
        $lines[3] = "Total number of paid students - " . $totalNumberOfPaidStudents;
        $lines[4] = "Compulsory - " . $isCompulsory;
        $lines[5] = "Total pre tax - " . $totalPreTax;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[8] = "Tax cost - " . $taxAmount;
        $lines[9] = "Final total - " . $totalPostTax;
        $lines[10] = "Date live - " . $dateLive;
        $lines[11] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                $sendSms, $smsText, $schoolAdminContentTitle,
                $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                $messageImageLink, $lines,
                $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                $schoolAdminId, $schoolAdminUserSubAccountType);
        }
    }

    private function notifySchoolAdminsOfOneHourLeftForFeeToExpire($schoolId, $feeId, $title,
                                                                   $feeType, $totalPreTax,
                                                                   $taxRate, $taxTitle, $taxAmount,
                                                                   $totalPostTax, $isCompulsory,
                                                                   $dateLive, $dateExpiry)
    {
        /*Notification*/
        $typeId = "fee_notifications";
        $school = new school();
        $user = new user();

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);
        $totalNumberOfStudents = $this->getTotalNumberOfStudentsFromFeeId($feeId);
        $totalNumberOfPaidStudents = $this->getTotalNumberOfPaidStudentsFromFeeId($feeId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageImageLink = "";

        $schoolAdminContentTitle = "The fee titled ' " . $title . " ' will expire in one hour - Fee expiring in one hour";
        $schoolAdminContentText = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Total number of students - " . $totalNumberOfStudents;
        $lines[3] = "Total number of paid students - " . $totalNumberOfPaidStudents;
        $lines[4] = "Compulsory - " . $isCompulsory;
        $lines[5] = "Total pre tax - " . $totalPreTax;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[8] = "Tax cost - " . $taxAmount;
        $lines[9] = "Final total - " . $totalPostTax;
        $lines[10] = "Date live - " . $dateLive;
        $lines[11] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                $sendSms, $smsText, $schoolAdminContentTitle,
                $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                $messageImageLink, $lines,
                $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                $schoolAdminId, $schoolAdminUserSubAccountType);
        }
    }

    private function notifySchoolAdminsOfFeeOverDue($schoolId, $feeId, $title,
                                                    $feeType, $totalPreTax,
                                                    $taxRate, $taxTitle, $taxAmount,
                                                    $totalPostTax, $isCompulsory,
                                                    $dateLive, $dateExpiry)
    {
        /*Notification*/
        $typeId = "fee_over_due";
        $school = new school();
        $user = new user();

        $dateLive = new DateTime($dateLive);
        $dateLive = $dateLive->format('D F jS Y g i a');

        $dateExpiry = new DateTime($dateExpiry);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        $feeUserType = $this->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);
        $totalNumberOfStudents = $this->getTotalNumberOfStudentsFromFeeId($feeId);
        $totalNumberOfPaidStudents = $this->getTotalNumberOfPaidStudentsFromFeeId($feeId);

        $sendSms = false;
        $smsText = "";

        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $messageImageLink = "";

        $schoolAdminContentTitle = "The fee titled ' " . $title . " ' is over due now - Fee over due";
        $schoolAdminContentText = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Fee type - " . $feeUserType;
        $lines[2] = "Total number of students - " . $totalNumberOfStudents;
        $lines[3] = "Total number of paid students - " . $totalNumberOfPaidStudents;
        $lines[4] = "Compulsory - " . $isCompulsory;
        $lines[5] = "Total pre tax - " . $totalPreTax;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[8] = "Tax cost - " . $taxAmount;
        $lines[9] = "Final total - " . $totalPostTax;
        $lines[10] = "Date live - " . $dateLive;
        $lines[11] = "Date expiry - " . $dateExpiry;

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                $sendSms, $smsText, $schoolAdminContentTitle,
                $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                $messageImageLink, $lines,
                $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                $schoolAdminId, $schoolAdminUserSubAccountType);
        }
    }

    private function notifyStudentGuardiansAndSchoolAdminOfFeePaymentReceived($schoolId, $collectedMethod, $userPrimeId,
                                                                              $userAccountId, $userAccountType, $totalPostTax,
                                                                              $studentId, $studentName, $title)
    {
        /*Notification*/
        /*SMS Sent*/
        $user = new user();
        $school = new school();
        $student = new student();

        $typeId = "fee_payment_received";

        $userSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($userAccountType, $userAccountId);

        $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Payment of the fee ' " . $title . " ' has been received. " . $totalPostTax . " ₹ was received as payment  - Fee payment received";
        $contentText = "";

        $guardianContentTitle = "Payment of the " . $studentName . "'s fee titled ' " . $title . " ' has been received. " . $totalPostTax . " ₹ was received as payment  - Fee payment received";
        $guardianContentText = "";

        $schoolAdminContentTitle = $schoolAdminUserName . "'s has received the payment of " . $studentName . "'s fee titled " . $title . ". " . $totalPostTax . " ₹ was received as payment  - Fee payment received";
        $schoolAdminContentText = "Collection method was " . $collectedMethod;

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $sendSms = true;
        $userIsPrime = true;

        $notificationImageLink = "";

        $smsText = "Fee payment received for student " . $studentName .
            ".\n Fee title - " . $title .
            ".\n Amount received - " . $totalPostTax . " ₹" .
            ".\n Sent by - " . $schoolTitle .
            ".\n From - Aya app";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Amount received - " . $totalPostTax . " ₹";

        $this->sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText, $lines,
            $guardianContentTitle, $guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationImageLink,
            $studentUserId, $userIsPrime, $studentUserPrimeId,
            $studentId, $studentUserSubAccountType);

        /*School Admins*/

        $sendSms = false;
        $smsText = "";

        if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $student->getStudentImageLinkFromStudentId($studentId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Amount received - " . $totalPostTax . " ₹";
        $lines[2] = "Collection method - " . $collectedMethod;

        $messageImageLink = "";

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId
        and school_admin_activate_app = $appActivated order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            if ($schoolAdminId == $userAccountId) {
                /*Do nothing*/
            } else {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                    $sendSms, $smsText, $schoolAdminContentTitle,
                    $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                    $messageImageLink, $lines,
                    $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                    $schoolAdminId, $schoolAdminUserSubAccountType);
            }
        }
    }

    private function notifyStudentGuardiansOfNewFeeLive($schoolId, $dateExpiry,
                                                        $studentId, $title, $description,
                                                        $totalPreTax, $taxRate, $taxTitle,
                                                        $taxAmount, $totalPostTax, $isCompulsory)
    {
        /*Notification*/
        $typeId = "fee_payment_notice";

        $student = new student();
        $user = new user();
        $school = new school();

        $sendSms = true;
        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $dateExpiry = new DateTime($dateExpiry);

        $timeRightNow = getServerTimeComplete();

        $date1 = new DateTime($timeRightNow);  //current date or any date
        $diff = $dateExpiry->diff($date1)->format("%a");  //find difference

        $days = intval($diff);
        $dateExpiry = $dateExpiry->format('D, F jS Y, g:i a');

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $notificationImageLink = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Is compulsory - " . $isCompulsory;
        $lines[2] = "Total pre tax - " . $totalPreTax;
        $lines[3] = "Tax title - " . $taxTitle;
        $lines[4] = "Tax rate - " . $taxRate;
        $lines[5] = "Tax cost - " . $taxAmount;
        $lines[6] = "Final total - " . $totalPostTax;
        $lines[7] = "Last due date - " . $dateExpiry;
        $lines[8] = "Number of days left - " . $days;
        $lines[9] = "Description - " . $description;

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = "New Fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is pending. Last due date is " . $dateExpiry . " - New fee payment notice";
        $contentText = "";

        $guardianContentTitle = $studentName . "'s fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is pending. Last due date is " . $dateExpiry . " - New fee payment notice";
        $guardianContentText = "";

        $smsText = "Fee payment notice for student " . $studentName .
            ".\n Fee title - " . $title .
            ".\n Is compulsory - " . $isCompulsory .
            ".\n Total pre tax - " . $totalPreTax .
            ".\n Tax title - " . $taxTitle .
            ".\n Tax rate - " . $taxRate .
            ".\n Tax cost - " . $taxAmount .
            ".\n Final total - " . $totalPostTax .
            ".\n Last due date - " . $dateExpiry .
            ".\n Number of days left - " . $days .
            ".\n Description - " . $description .
            ".\n Sent by - " . $schoolTitle .
            ".\n From - Aya app";

        $this->sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText, $lines,
            $guardianContentTitle, $guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationImageLink,
            $studentUserId, $userIsPrime, $studentUserPrimeId,
            $studentId, $studentUserSubAccountType);
    }

    private function notifyStudentGuardiansOfOneDayLeftForFeeToExpire($schoolId, $dateExpiry,
                                                                      $studentId, $title, $description,
                                                                      $totalPreTax, $taxRate, $taxTitle,
                                                                      $taxAmount, $totalPostTax, $isCompulsory)
    {
        /*Notification*/
        $typeId = "fee_payment_notice";

        $student = new student();
        $user = new user();
        $school = new school();

        $sendSms = true;
        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $dateExpiry = new DateTime($dateExpiry);

        $timeRightNow = getServerTimeComplete();

        $date1 = new DateTime($timeRightNow);  //current date or any date
        $diff = $dateExpiry->diff($date1)->format("%a");  //find difference

        $days = intval($diff);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $notificationImageLink = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Is compulsory - " . $isCompulsory;
        $lines[2] = "Total pre tax - " . $totalPreTax;
        $lines[3] = "Tax title - " . $taxTitle;
        $lines[4] = "Tax rate - " . $taxRate;
        $lines[5] = "Tax cost - " . $taxAmount;
        $lines[6] = "Final total - " . $totalPostTax;
        $lines[7] = "Last due date - " . $dateExpiry;
        $lines[8] = "Number of days left - " . $days;
        $lines[9] = "Description - " . $description;

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = "Fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is going to expire in one day. Last due date is " . $dateExpiry . " - Fee payment one day notice";
        $contentText = "";

        $guardianContentTitle = $studentName . "'s fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is going to expire in one day. Last due date is " . $dateExpiry . " - Fee payment one day notice";
        $guardianContentText = "";

        $smsText = "Fee payment notice for student " . $studentName .
            ".\n Fee title - " . $title .
            ".\n Is compulsory - " . $isCompulsory .
            ".\n Total pre tax - " . $totalPreTax .
            ".\n Tax title - " . $taxTitle .
            ".\n Tax rate - " . $taxRate .
            ".\n Tax cost - " . $taxAmount .
            ".\n Final total - " . $totalPostTax .
            ".\n Last due date - " . $dateExpiry .
            ".\n Number of days left - " . $days .
            ".\n Description - " . $description .
            ".\n Sent by - " . $schoolTitle .
            ".\n From - Aya app";

        $this->sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText, $lines,
            $guardianContentTitle, $guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationImageLink,
            $studentUserId, $userIsPrime, $studentUserPrimeId,
            $studentId, $studentUserSubAccountType);
    }


    private function notifyStudentGuardiansOfOneHourLeftForFeeToExpire($schoolId, $dateExpiry,
                                                                       $studentId, $title, $description,
                                                                       $totalPreTax, $taxRate, $taxTitle,
                                                                       $taxAmount, $totalPostTax, $isCompulsory)
    {
        /*Notification*/
        $typeId = "fee_payment_notice";

        $student = new student();
        $user = new user();
        $school = new school();

        $sendSms = true;
        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $dateExpiry = new DateTime($dateExpiry);

        $timeRightNow = getServerTimeComplete();

        $date1 = new DateTime($timeRightNow);  //current date or any date
        $diff = $dateExpiry->diff($date1)->format("%a");  //find difference

        $days = intval($diff);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $notificationImageLink = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Is compulsory - " . $isCompulsory;
        $lines[2] = "Total pre tax - " . $totalPreTax;
        $lines[3] = "Tax title - " . $taxTitle;
        $lines[4] = "Tax rate - " . $taxRate;
        $lines[5] = "Tax cost - " . $taxAmount;
        $lines[6] = "Final total - " . $totalPostTax;
        $lines[7] = "Last due date - " . $dateExpiry;
        $lines[8] = "Number of days left - " . $days;
        $lines[9] = "Description - " . $description;

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = "Fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is going to expire in one hour. Last due date is " . $dateExpiry . " - Fee payment one hour notice";
        $contentText = "";

        $guardianContentTitle = $studentName . "'s fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is going to expire in one hour. Last due date is " . $dateExpiry . " - Fee payment one hour notice";
        $guardianContentText = "";

        $smsText = "Fee payment notice for student " . $studentName .
            ".\n Fee title - " . $title .
            ".\n Is compulsory - " . $isCompulsory .
            ".\n Total pre tax - " . $totalPreTax .
            ".\n Tax title - " . $taxTitle .
            ".\n Tax rate - " . $taxRate .
            ".\n Tax cost - " . $taxAmount .
            ".\n Final total - " . $totalPostTax .
            ".\n Last due date - " . $dateExpiry .
            ".\n Number of days left - " . $days .
            ".\n Description - " . $description .
            ".\n Sent by - " . $schoolTitle .
            ".\n From - Aya app";

        $this->sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText, $lines,
            $guardianContentTitle, $guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationImageLink,
            $studentUserId, $userIsPrime, $studentUserPrimeId,
            $studentId, $studentUserSubAccountType);
    }

    private function notifyStudentGuardiansOfFeeOverDue($schoolId, $dateExpiry,
                                                        $studentId, $title, $description,
                                                        $totalPreTax, $taxRate, $taxTitle,
                                                        $taxAmount, $totalPostTax, $isCompulsory)
    {
        /*Notification*/
        $typeId = "fee_payment_notice";

        $student = new student();
        $user = new user();
        $school = new school();

        $sendSms = true;
        $userIsPrime = true;

        if ($isCompulsory > 0) {
            $isCompulsory = "Yes";
        } else {
            $isCompulsory = "No";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $dateExpiry = new DateTime($dateExpiry);

        $timeRightNow = getServerTimeComplete();

        $date1 = new DateTime($timeRightNow);  //current date or any date
        $diff = $dateExpiry->diff($date1)->format("%a");  //find difference

        $days = intval($diff);
        $dateExpiry = $dateExpiry->format('D F jS Y g i a');

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $notificationImageLink = "";

        $lines = array();

        $lines[0] = "Fee title - " . $title;
        $lines[1] = "Is compulsory - " . $isCompulsory;
        $lines[2] = "Total pre tax - " . $totalPreTax;
        $lines[3] = "Tax title - " . $taxTitle;
        $lines[4] = "Tax rate - " . $taxRate;
        $lines[5] = "Tax cost - " . $taxAmount;
        $lines[6] = "Final total - " . $totalPostTax;
        $lines[7] = "Last due date - " . $dateExpiry;
        $lines[8] = "Number of days overdue - " . $days;
        $lines[9] = "Description - " . $description;

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = "Fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is over due. Last due date was " . $dateExpiry . " - Fee payment over due notice";
        $contentText = "";

        $guardianContentTitle = $studentName . "'s fee titled ' " . $title . " ' payment of " . $totalPostTax . " ₹ is over due. Last due date was " . $dateExpiry . " - Fee payment over due notice";
        $guardianContentText = "";

        $smsText = "Fee payment notice for student " . $studentName .
            ".\n Fee title - " . $title .
            ".\n Is compulsory - " . $isCompulsory .
            ".\n Total pre tax - " . $totalPreTax .
            ".\n Tax title - " . $taxTitle .
            ".\n Tax rate - " . $taxRate .
            ".\n Tax cost - " . $taxAmount .
            ".\n Final total - " . $totalPostTax .
            ".\n Last due date - " . $dateExpiry .
            ".\n Number of days left - " . $days .
            ".\n Description - " . $description .
            ".\n Sent by - " . $schoolTitle .
            ".\n From - Aya app";

        $this->sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText, $lines,
            $guardianContentTitle, $guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationImageLink,
            $studentUserId, $userIsPrime, $studentUserPrimeId,
            $studentId, $studentUserSubAccountType);
    }

    private function sendNotificationSimple($typeId, $schoolId, $schoolTitle,
                                            $sendSms, $smsText, $contentTitle,
                                            $contentText, $hasLargeIcon, $largeIconLink,
                                            $notificationHasImage, $notificationImageLink, $userId,
                                            $userIsPrime, $userPrimeId, $userAccountId,
                                            $userSubAccountType)
    {
        /* SMS NOT SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Fe";

        /*$sendSms = false;
        $smsText = $contentText;*/

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "fee";

        if ($notificationHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notificationImageLink;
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

    private function sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle,
                                                $sendSms, $smsText, $contentTitle,
                                                $contentText, $hasLargeIcon, $largeIconLink,
                                                $messageImageLink, $lines,
                                                $userId, $userIsPrime, $userPrimeId,
                                                $userAccountId, $userSubAccountType)
    {
        /* SMS NOT SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Fe";

        /*$sendSms = false;
        $smsText = $contentText;*/

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $groupTag = "fee";

        $notificationType = 3; // inbox-style
        $imageLink = $messageImageLink;

        $bigText = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                                           $smsText, $contentTitle, $contentText,
                                                           $guardianContentTitle, $guardianContentText,
                                                           $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                           $notificationImageLink, $userId, $userIsPrime,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $guardian = new guardian();
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Fe";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "fee";

            if ($notificationHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $notificationImageLink;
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

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($userAccountId);
            $contentTitle = $guardianContentTitle;
            $contentText = $guardianContentText;

            $isPrime = true;

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);

                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendInBoxStyleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                                               $smsText, $contentTitle, $contentText, $lines,
                                                               $guardianContentTitle, $guardianContentText,
                                                               $hasLargeIcon, $largeIconLink, $notificationImageLink,
                                                               $userId, $userIsPrime, $userPrimeId,
                                                               $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $guardian = new guardian();
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Fe";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "fee";

            $notificationType = 3; // inbox-style
            $imageLink = $notificationImageLink;

            $bigText = "";

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($userAccountId);

            $contentTitle = $guardianContentTitle;
            $contentText = $guardianContentText;

            $isPrime = true;

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);

                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolPendingFees($schoolId)
    {
        try {
            /*
             * feeState = 0 is due
             * feeState = 1 is overdue
            */

            $fee = new fee();
            $student = new student();
            $subscription = new subscription();

            $timeRightNow = getServerTimeComplete();

            $isDeleted = 0;
            $isPaid = 0;

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

            $schoolUpiId = $subscription->getUpiIdFromSubscriptionClientId($subscriptionClientId);
            $schoolGstin = $subscription->getGstinFromSubscriptionClientId($subscriptionClientId);

            $responseListOfFees = array();

            $queryListOfFees = "select fee_id,student_id,fee_student_id from fee_students 
            where is_deleted = $isDeleted and school_id = $schoolId and is_paid = $isPaid order by date_modified desc;";

            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);
            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $feeId = $row['fee_id'];
                $studentId = $row['student_id'];
                $feeStudentId = $row['fee_student_id'];

                $isLive = $fee->getIsLiveFromFeeId($feeId);
                $isOverDue = $fee->getIsOverDueFromFeeId($feeId);

                if ($isLive == 1 || $isOverDue == 1) {
                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                    if ($studentHasImage > 0) {
                        $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    } else {
                        $studentImageLink = "";
                    }

                    $feeType = $fee->getFeeTypeFromFeeId($feeId);

                    $feeUserName = $fee->getFeeTypeUserTagFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserSubAccountType = $fee->getFeeTypeUserSubAccountTypeFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserAbb = $fee->getFeeTypeUserAbbFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserHasImage = $fee->getFeeTypeUserHasImageFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserImageLink = $fee->getFeeTypeUserImageLinkFromFeeIdAndFeeType($feeId, $feeType);

                    $title = $fee->getTitleFromFeeId($feeId);
                    $description = $fee->getDescriptionFromFeeId($feeId);
                    $totalPreTax = $fee->getTotalPreTaxFromFeeId($feeId);
                    $taxRate = $fee->getTaxRateFromFeeId($feeId);
                    $taxTitle = $fee->getTaxTitleFromFeeId($feeId);
                    $hasLateFee = $fee->getHasLateFeeFromFeeId($feeId);
                    $lateFee = $fee->getLateFeeFromFeeId($feeId);
                    $isCompulsory = $fee->getIsCompulsoryFromFeeId($feeId);

                    $dateExpiry = $fee->getDateExpiryFromFeeId($feeId);

                    $strtCurrentTimeTime = strtotime($timeRightNow);
                    $strtExpiryTime = strtotime($dateExpiry);

                    if ($hasLateFee > 0) {
                        if ($strtCurrentTimeTime > $strtExpiryTime) {
                            $tempTotal = $totalPreTax + $lateFee;
                            $taxAmount = ($tempTotal * $taxRate) / 100;
                            $totalPostTax = $totalPreTax + $taxAmount + $lateFee;
                        } else {
                            $taxAmount = ($totalPreTax * $taxRate) / 100;
                            $totalPostTax = $totalPreTax + $taxAmount;
                            $hasLateFee = 0;
                        }
                    } else {
                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount;
                        $hasLateFee = 0;
                    }

                    if ($isLive > 0) {
                        $dateExpiryTag = getInTime($dateExpiry);
                        $feeState = 0;
                    } else {
                        $dateExpiryTag = getTimeAgo($dateExpiry);
                        $feeState = 1;
                    }

                    $dateExpiry = new DateTime($dateExpiry);
                    $dateExpiry = $dateExpiry->format('g i a, jS F Y');

                    $dateLive = $fee->getDateLiveFromFeeId($feeId);
                    $dateLiveTag = getTimeAgo($dateLive);

                    array_push($responseListOfFees, array(
                        '1' => $title,
                        '2' => $description,
                        '3' => $totalPreTax,
                        '4' => $hasLateFee,
                        '5' => $lateFee,
                        '6' => $taxTitle,
                        '7' => $taxRate,
                        '8' => $taxAmount,
                        '9' => $totalPostTax,
                        'a' => $isCompulsory,
                        'b' => $feeType,
                        'c' => $feeState,
                        'd' => $dateExpiryTag,
                        'e' => $feeUserName,
                        'f' => $feeUserSubAccountType,
                        'g' => $feeUserAbb,
                        'h' => $feeUserHasImage,
                        'i' => $feeUserImageLink,
                        'j' => $dateExpiry,
                        'k' => $dateLive,
                        'l' => $dateLiveTag,
                        'm' => $studentName,
                        'n' => $studentAbb,
                        'o' => $studentUserSubAccountType,
                        'p' => $studentHasImage,
                        'q' => $studentImageLink,
                        'r' => $feeStudentId,

                        's' => $schoolUpiId,
                        't' => $schoolGstin
                    ));
                }
            }

            if (isset($responseListOfFees)
            ) {
                return $responseListOfFees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolPaidFees($schoolId)
    {
        try {
            $fee = new fee();
            $user = new user();
            $student = new student();

            $isDeleted = 0;
            $isPaid = 1;

            $responseListOfFees = array();

            $queryListOfFees = "select fee_id, date_paid, collected_by_user_account_id, collected_by_user_account_type,
            collected_by_user_prime_id, collected_method, collected_method_details, student_id,fee_student_id from fee_students 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and is_paid = $isPaid order by date_modified desc;";
            $resultListOfFees = mysqli_query($this->con, $queryListOfFees);

            while ($row = mysqli_fetch_array($resultListOfFees)) {
                $feeId = $row['fee_id'];
                $datePaid = $row['date_paid'];
                $collectedUserAccountId = $row['collected_by_user_account_id'];
                $collectedUserAccountType = $row['collected_by_user_account_type'];
                $collectedUserPrimeId = $row['collected_by_user_prime_id'];

                $collectedMethod = $row['collected_method'];
                $collectedMethodDetails = $row['collected_method_details'];

                $studentId = $row['student_id'];
                $feeStudentId = $row['fee_student_id'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                } else {
                    $studentImageLink = "";
                }

                $feeType = $fee->getFeeTypeFromFeeId($feeId);

                $feeUserName = $fee->getFeeTypeUserTagFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserSubAccountType = $fee->getFeeTypeUserSubAccountTypeFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserAbb = $fee->getFeeTypeUserAbbFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserHasImage = $fee->getFeeTypeUserHasImageFromFeeIdAndFeeType($feeId, $feeType);
                $feeUserImageLink = $fee->getFeeTypeUserImageLinkFromFeeIdAndFeeType($feeId, $feeType);

                $title = $fee->getTitleFromFeeId($feeId);
                $description = $fee->getDescriptionFromFeeId($feeId);
                $totalPreTax = $fee->getTotalPreTaxFromFeeId($feeId);
                $taxRate = $fee->getTaxRateFromFeeId($feeId);
                $taxTitle = $fee->getTaxTitleFromFeeId($feeId);
                $hasLateFee = $fee->getHasLateFeeFromFeeId($feeId);
                $lateFee = $fee->getLateFeeFromFeeId($feeId);
                $isCompulsory = $fee->getIsCompulsoryFromFeeId($feeId);

                $dateExpiry = $fee->getDateExpiryFromFeeId($feeId);

                $feePaidTimeStamp = getTimeAgo($datePaid);

                $strtPaidTime = strtotime($datePaid);
                $strtExpiryTime = strtotime($dateExpiry);

                if ($hasLateFee > 0) {
                    if ($strtPaidTime > $strtExpiryTime) {
                        $tempTotal = $totalPreTax + $lateFee;
                        $taxAmount = ($tempTotal * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount + $lateFee;
                    } else {
                        $taxAmount = ($totalPreTax * $taxRate) / 100;
                        $totalPostTax = $totalPreTax + $taxAmount;
                        $hasLateFee = 0;
                    }
                } else {
                    $taxAmount = ($totalPreTax * $taxRate) / 100;
                    $totalPostTax = $totalPreTax + $taxAmount;
                    $hasLateFee = 0;
                }


                $datePaid = new DateTime($datePaid);
                $datePaid = $datePaid->format('g i a, jS F Y');

                $dateExpiry = new DateTime($dateExpiry);
                $dateExpiry = $dateExpiry->format('g i a, jS F Y');

                $collectedUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($collectedUserAccountType, $collectedUserAccountId);
                $feePaidByUserHasImage = $user->getOfficialUserHasPic($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);
                if ($feePaidByUserHasImage > 0) {
                    $feePaidByUserImageLink = $user->getOfficialUserPic($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);
                } else {
                    $feePaidByUserImageLink = "";
                }
                $feePaidByUserName = $user->getOfficialUserName($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);
                $feePaidByUserAbb = $user->getOfficialUserAbb($collectedUserPrimeId, $collectedUserAccountId, $collectedUserSubAccountType);

                array_push($responseListOfFees, array(
                    '1' => $title,
                    '2' => $description,
                    '3' => $totalPreTax,
                    '4' => $hasLateFee,
                    '5' => $lateFee,
                    '6' => $taxTitle,
                    '7' => $taxRate,
                    '8' => $taxAmount,
                    '9' => $totalPostTax,
                    'a' => $isCompulsory,
                    'b' => $feeType,
                    'c' => $feePaidTimeStamp,
                    'd' => $datePaid,
                    'e' => $feeUserName,
                    'f' => $feeUserSubAccountType,
                    'g' => $feeUserAbb,
                    'h' => $feeUserHasImage,
                    'i' => $feeUserImageLink,
                    'j' => $dateExpiry,
                    'k' => $collectedUserSubAccountType,
                    'l' => $feePaidByUserHasImage,
                    'm' => $feePaidByUserImageLink,
                    'n' => $feePaidByUserName,
                    'o' => $feePaidByUserAbb,
                    'p' => $collectedMethod,
                    'q' => $collectedMethodDetails,
                    'r' => $studentName,
                    's' => $studentAbb,
                    't' => $studentUserSubAccountType,
                    'u' => $studentHasImage,
                    'v' => $studentImageLink,
                    'w' => $feeStudentId
                ));
            }

            if (isset($responseListOfFees)
            ) {
                return $responseListOfFees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFees($schoolId)
    {
        /*
            feeState = live = 0
            feeState = upcoming = 1
            feeState = expired = 2
            feeState = closed = 3
        */

        $fee = new fee();
        $isDeleted = 0;
        $responseListOfFees = array();

        $queryListOfFees = "select fee_id,fee_type,title,description,has_late_fee,late_fee,is_compulsory,total_pre_tax,
        tax_rate,tax_amount,tax_title,total_post_tax,is_live,is_over_due,is_closed,date_live,date_modified,date_expiry
        from fees where is_deleted = $isDeleted and school_id = $schoolId order by date_live desc;";
        $resultListOfFees = mysqli_query($this->con, $queryListOfFees);

        while ($row = mysqli_fetch_array($resultListOfFees)) {
            $feeId = $row['fee_id'];
            $feeType = $row['fee_type'];
            if (!strcasecmp($feeType, 'fee_plan') == 0) {
                $title = $row['title'];
                $description = $row['description'];
                $hasLateFee = $row['has_late_fee'];
                $lateFee = $row['late_fee'];
                $isCompulsory = $row['is_compulsory'];
                $totalPreTax = $row['total_pre_tax'];
                $taxRate = $row['tax_rate'];
                $taxAmount = $row['tax_amount'];
                $taxTitle = $row['tax_title'];
                $totalPostTax = $row['total_post_tax'];
                $isLive = $row['is_live'];
                $isOverDue = $row['is_over_due'];
                $isClosed = $row['is_closed'];

                $dateLive = $row['date_live'];
                $dateModified = $row['date_modified'];
                $dateExpiry = $row['date_expiry'];

                $totalPreTax = $totalPreTax + 0;
                $taxRate = $taxRate + 0;
                $taxAmount = $taxAmount + 0;
                $lateFee = $lateFee + 0;
                $totalPostTax = $totalPostTax + 0;

                if ($isLive == 1 && $isOverDue == 0 && $isClosed == 0) {
                    /* live */
                    $feeState = 0;
                    $timeTag = getInTime($dateExpiry);
                } else if ($isLive == 0 && $isOverDue == 0 && $isClosed == 0) {
                    /* upcoming */
                    $feeState = 1;
                    $timeTag = getInTime($dateLive);
                } else if ($isLive == 0 && $isOverDue == 1 && $isClosed == 0) {
                    /* expired */
                    $feeState = 2;
                    $timeTag = getTimeAgo($dateExpiry);
                } else if ($isClosed == 1) {
                    $feeState = 3;
                    $timeTag = getTimeAgo($dateModified); /*Closed - 3 days ago*/
                } else {
                    $timeTag = "";
                    $feeState = 4;
                }

                if ($feeState != 4) {
                    $numberOfStudents = $fee->getTotalNumberOfStudentsFromFeeId($feeId);
                    $numberOfPaidStudents = $fee->getTotalNumberOfPaidStudentsFromFeeId($feeId);

                    $feeForUser = $fee->getFeeTypeUserFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserSubAccountType = $fee->getFeeTypeUserSubAccountTypeFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserAbb = $fee->getFeeTypeUserAbbFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserHasImage = $fee->getFeeTypeUserHasImageFromFeeIdAndFeeType($feeId, $feeType);
                    $feeUserImageLink = $fee->getFeeTypeUserImageLinkFromFeeIdAndFeeType($feeId, $feeType);

                    $dateLive = new DateTime($dateLive);
                    $dateLive = $dateLive->modify('jS M j, Y');

                    $dateExpiry = new DateTime($dateExpiry);
                    $dateExpiry = $dateExpiry->modify('jS M j, Y');

                    array_push($responseListOfFees, array(
                        '1' => $title,
                        '2' => $description,
                        '3' => $totalPreTax,
                        '4' => $hasLateFee,
                        '5' => $lateFee,
                        '6' => $taxTitle,
                        '7' => $taxRate,
                        '8' => $taxAmount,
                        '9' => $totalPostTax,
                        'a' => $isCompulsory,
                        'b' => $feeType,
                        'c' => $numberOfStudents,
                        'd' => $numberOfPaidStudents,
                        'e' => $feeForUser,
                        'f' => $feeUserSubAccountType,
                        'g' => $feeUserAbb,
                        'h' => $feeUserHasImage,
                        'i' => $feeUserImageLink,
                        'j' => $timeTag,
                        'k' => $dateLive,
                        'l' => $dateExpiry,
                        'm' => $feeState,
                        'n' => $feeId
                    ));
                }
            }
        }

        if (isset($responseListOfFees)
        ) {
            return $responseListOfFees;
        } else {
            return false;
        }
    }

    private function getNumberOfCurrentStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId)
    {
        $fee = new fee();

        $isDeleted = 0;
        $isExpired = 0;
        $iterator = 0;
        $queryListOfNonExpiredClasses = "select school_class_id from school_class where school_id = $schoolId 
        and is_deleted = $isDeleted and is_class_expired = $isExpired and course_year_id = $courseYearId 
        order by date_created desc;";
        $resultListOfNonExpiredClasses = mysqli_query($this->con, $queryListOfNonExpiredClasses);
        while ($row = mysqli_fetch_array($resultListOfNonExpiredClasses)) {
            $schoolClassId = $row['school_class_id'];
            $queryListOfStudents = "select student_id from prime_students where school_id = $schoolId 
            and is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                if ($fee->checkIfStudentExistsNonDeletedInPrimeSchoolFeePlan($studentId, $primeSchoolFeePlanId)) {
                    $iterator++;
                }
            }
        }
        return $iterator;
    }

    private function checkIfStudentExistsNonDeletedInPrimeSchoolFeePlan($studentId, $primeSchoolFeePlanId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM prime_school_fee_plan_students 
        WHERE prime_school_fee_plan_id = ? AND student_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $primeSchoolFeePlanId, $studentId, $isDeleted);
        if ($stmt->execute()) {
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
        }
    }

    private function getNumberOfCurrentPaidStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId)
    {
        $fee = new fee();

        $isDeleted = 0;
        $isExpired = 0;
        $iterator = 0;
        $queryListOfNonExpiredClasses = "select school_class_id from school_class where school_id = $schoolId 
        and is_deleted = $isDeleted and is_class_expired = $isExpired and course_year_id = $courseYearId 
        order by date_created desc;";
        $resultListOfNonExpiredClasses = mysqli_query($this->con, $queryListOfNonExpiredClasses);
        while ($row = mysqli_fetch_array($resultListOfNonExpiredClasses)) {
            $schoolClassId = $row['school_class_id'];
            $queryListOfStudents = "select student_id from prime_students where school_id = $schoolId 
            and is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                if ($fee->checkIfStudentExistsNonDeletedInPrimeSchoolFeePlan($studentId, $primeSchoolFeePlanId)) {
                    if ($fee->checkIfStudentHasPaidFeePlanFromDetails($studentId, $primeSchoolFeePlanId)) {
                        $iterator++;
                    }
                }
            }
        }
        return $iterator;
    }

    private function checkIfStudentHasPaidFeePlanFromDetails($studentId, $primeSchoolFeePlanId)
    {
        $isDeleted = 0;
        $isPaid = 1;
        $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM prime_school_fee_plan_students 
        WHERE prime_school_fee_plan_id = ? AND student_id = ? AND is_deleted = ? AND is_paid = ?;");
        $stmt->bind_param("iiii", $primeSchoolFeePlanId, $studentId, $isDeleted, $isPaid);
        if ($stmt->execute()) {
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
        }
    }

    private function getNumberOfCurrentPendingStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId)
    {
        $fee = new fee();

        $isDeleted = 0;
        $isExpired = 0;
        $iterator = 0;
        $queryListOfNonExpiredClasses = "select school_class_id from school_class where school_id = $schoolId 
        and is_deleted = $isDeleted and is_class_expired = $isExpired and course_year_id = $courseYearId 
        order by date_created desc;";
        $resultListOfNonExpiredClasses = mysqli_query($this->con, $queryListOfNonExpiredClasses);
        while ($row = mysqli_fetch_array($resultListOfNonExpiredClasses)) {
            $schoolClassId = $row['school_class_id'];
            $queryListOfStudents = "select student_id from prime_students where school_id = $schoolId 
            and is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                if ($fee->checkIfStudentExistsNonDeletedInPrimeSchoolFeePlan($studentId, $primeSchoolFeePlanId)) {
                    if ($fee->checkIfStudentHasPendingFeePlanFromDetails($studentId, $primeSchoolFeePlanId)) {
                        $iterator++;
                    }
                }
            }
        }
        return $iterator;
    }

    private function checkIfStudentHasPendingFeePlanFromDetails($studentId, $primeSchoolFeePlanId)
    {
        $isDeleted = 0;
        $isPaid = 0;
        $isExpired = 0;
        $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM prime_school_fee_plan_students 
        WHERE prime_school_fee_plan_id = ? AND student_id = ? AND is_deleted = ? AND is_paid = ? AND is_expired = ?;");
        $stmt->bind_param("iiiii", $primeSchoolFeePlanId, $studentId, $isDeleted, $isPaid, $isExpired);
        if ($stmt->execute()) {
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
        }
    }

    private function getNumberOfCurrentOverDueStudentsInFeePlan($courseYearId, $primeSchoolFeePlanId, $schoolId)
    {
        $fee = new fee();

        $isDeleted = 0;
        $isExpired = 0;
        $iterator = 0;
        $queryListOfNonExpiredClasses = "select school_class_id from school_class where school_id = $schoolId 
        and is_deleted = $isDeleted and is_class_expired = $isExpired and course_year_id = $courseYearId 
        order by date_created desc;";
        $resultListOfNonExpiredClasses = mysqli_query($this->con, $queryListOfNonExpiredClasses);
        while ($row = mysqli_fetch_array($resultListOfNonExpiredClasses)) {
            $schoolClassId = $row['school_class_id'];
            $queryListOfStudents = "select student_id from prime_students where school_id = $schoolId 
            and is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                if ($fee->checkIfStudentExistsNonDeletedInPrimeSchoolFeePlan($studentId, $primeSchoolFeePlanId)) {
                    if ($fee->checkIfStudentHasOverDueFeePlanFromDetails($studentId, $primeSchoolFeePlanId)) {
                        $iterator++;
                    }
                }
            }
        }
        return $iterator;
    }

    private function checkIfStudentHasOverDueFeePlanFromDetails($studentId, $primeSchoolFeePlanId)
    {
        $isDeleted = 0;
        $isPaid = 0;
        $isExpired = 1;
        $stmt = $this->con->prepare("SELECT prime_school_fee_plan_student_id FROM prime_school_fee_plan_students 
        WHERE prime_school_fee_plan_id = ? AND student_id = ? AND is_deleted = ? AND is_paid = ? AND is_expired = ?;");
        $stmt->bind_param("iiiii", $primeSchoolFeePlanId, $studentId, $isDeleted, $isPaid, $isExpired);
        if ($stmt->execute()) {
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
        }
    }

    private function getIsPaidFromFeeStudentId($feeStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_paid FROM fee_students WHERE fee_id = ?;");
            $stmt->bind_param("i", $feeStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPaid);
                $stmt->fetch();
                $stmt->close();
                return $isPaid;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentGuardiansAndSchoolAdminOfFeeCancelled($schoolId, $feeStudentId, $userPrimeId,
                                                                        $userAccountId, $userSubAccountType,$feeId)
    {
        try {
            /*Notification*/
            /*SMS Sent*/
            $user = new user();
            $school = new school();
            $student = new student();
            $fee = new fee();

            $typeIdSchoolAdmin = "fee_notifications";
            $typeIdStudentGuardian = "fee_payment_notice";

            $title = $fee->getTitleFromFeeId($feeId);
            $totalPostTax = $fee->getTotalPostTaxFromFeeId($feeId);
            $studentId = $fee->getStudentIdFromFeeStudentId($feeStudentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $schoolAdminUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $contentTitle = "Fee ' " . $title . " ' has been cancelled. You no longer have to pay " . $totalPostTax .
                " ₹ - Fee cancelled";
            $contentText = "";

            $guardianContentTitle = $studentName . "'s fee titled ' " . $title .
                " ' has been cancelled. You no longer have to pay " . $totalPostTax . " ₹ - Fee cancelled";
            $guardianContentText = "";

            $schoolAdminContentTitle = $schoolAdminUserName . "'s has cancelled the fee titled ".$title." of student " . $studentName .
                ". Fee total was " . $totalPostTax . " ₹ - Fee cancelled";
            $schoolAdminContentText = "";

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $sendSms = true;
            $userIsPrime = true;

            $notificationImageLink = "";

            $smsText = "Fee cancelled for student " . $studentName .
                ".\n Fee title - " . $title .
                ".\n Amount - " . $totalPostTax . " ₹" .
                ".\n Sent by - " . $schoolTitle .
                ".\n From - Aya app";

            $lines = array();

            $lines[0] = "Fee title - " . $title;
            $lines[1] = "Amount - " . $totalPostTax . " ₹";

            $this->sendInBoxStyleStudentGuardianNotification($typeIdStudentGuardian, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText, $lines,
                $guardianContentTitle, $guardianContentText,
                $hasLargeIcon, $largeIconLink, $notificationImageLink,
                $studentUserId, $userIsPrime, $studentUserPrimeId,
                $studentId, $studentUserSubAccountType);

            /*School Admins*/

            $sendSms = false;
            $smsText = "";

            if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $student->getStudentImageLinkFromStudentId($studentId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $lines[0] = "Fee title - " . $title;
            $lines[1] = "Amount - " . $totalPostTax . " ₹";

            $messageImageLink = "";

            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
            where is_deleted = $isDeleted and school_id = $schoolId
            and school_admin_activate_app = $appActivated order by date_created;";
            $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
                $schoolAdminId = $row['school_admin_id'];
                if ($schoolAdminId == $userAccountId) {
                    /*Do nothing*/
                } else {
                    $schoolAdminUserPrimeId = $row['prime_id'];
                    $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                    $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                    $this->sendNotificationInBoxStyle($typeIdSchoolAdmin, $schoolId, $schoolTitle,
                        $sendSms, $smsText, $schoolAdminContentTitle,
                        $schoolAdminContentText, $hasLargeIcon, $largeIconLink,
                        $messageImageLink, $lines,
                        $schoolAdminUserId, $userIsPrime, $schoolAdminUserPrimeId,
                        $schoolAdminId, $schoolAdminUserSubAccountType);
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromPrimeSchoolFeePlanId($primeSchoolFeePlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_school_fee_plans 
            WHERE prime_school_fee_id = ?;");
            $stmt->bind_param("i", $primeSchoolFeePlanId);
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
}

