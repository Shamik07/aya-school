<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class subscription
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'stream.php';
        require_once 'school.php';
        require_once 'schoolAdmin.php';
        require_once 'chat.php';
        require_once 'notifications.php';
        require_once 'general.php';
        require_once 'subscription.php';
        require_once 'exam.php';
        require_once 'attendance.php';
        require_once 'fee.php';
        require_once 'chat.php';
        require_once 'discuss.php';
        require_once 'news.php';
        require_once 'assign.php';
        require_once 'plan.php';
        require_once 'event.php';
        require_once 'enquiries.php';
        require_once 'school.php';
        require_once 'quiz.php';
        require_once 'notice.php';
        require_once 'request.php';
        require_once 'main.php';
        require_once 'leave.php';
        require_once 'timetable.php';
        require_once 'results.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createPlanSubscription($planTitle, $planAbb, $planHasImage, $planImageLink,
                                           $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms,
                                           $isPrepaid, $prePaidNumberOfSms, $taxTitle, $taxRate, $schoolId,
                                           $userAccountId, $numberOfGraceDays)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subscription_plans (plan_title, plan_abb, plan_has_image,plan_image_link,number_of_days,	charge_per_student,
            is_sms_free,charge_per_sms,is_prepaid,tax_title,tax_rate,
            is_deleted, created_by_main_id, date_created,date_modified,pre_paid_number_of_sms,number_of_grace_days) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("ssisididisdiissii", $planTitle, $planAbb, $planHasImage, $planImageLink, $numberOfDays, $chargePerStudent, $isSmsFree,
                $chargePerSms, $isPrepaid, $taxTitle, $taxRate, $isDeleted, $userAccountId, $dateCreated, $dateCreated, $prePaidNumberOfSms, $numberOfGraceDays);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyMainUsersOfNewSubscriptionPlanCreation($planTitle, $planHasImage, $planImageLink,
                    $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms,
                    $isPrepaid, $taxTitle, $taxRate, $schoolId,
                    $userAccountId, $numberOfGraceDays);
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

    public function updatePlanSubscription($subscriptionPlanId, $planTitle, $planAbb, $planHasImage, $planImageLink,
                                           $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms,
                                           $isPrepaid, $prePaidNumberOfSms, $taxTitle, $taxRate, $isDeleted,
                                           $schoolId, $userAccountId, $numberOfGraceDays)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_plans SET plan_title = ?, plan_abb = ?, plan_has_image = ?,
            plan_image_link = ?,number_of_days = ?,charge_per_student = ?,is_sms_free = ?,charge_per_sms = ?,is_prepaid = ?,tax_title = ?,tax_rate = ?,
            is_deleted = ?, created_by_main_id = ?, date_modified = ?, pre_paid_number_of_sms = ?, number_of_grace_days = ? 
            WHERE subscription_plans.subscription_plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssisididisdiisiii", $planTitle, $planAbb, $planHasImage, $planImageLink, $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms,
                $isPrepaid, $taxTitle, $taxRate, $isDeleted, $userAccountId, $dateModified, $prePaidNumberOfSms, $numberOfGraceDays, $subscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->close();
                if ($isDeleted > 0) {
                    $this->notifyMainUsersOfSubscriptionPlanDeleted($planTitle, $planHasImage, $planImageLink,
                        $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms, $prePaidNumberOfSms,
                        $isPrepaid, $taxTitle, $taxRate, $schoolId, $userAccountId);
                } else {
                    $this->notifyMainUsersOfSubscriptionPlanChanges($planTitle, $planHasImage, $planImageLink,
                        $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms, $prePaidNumberOfSms,
                        $isPrepaid, $taxTitle, $taxRate, $schoolId, $userAccountId);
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

    public function createSubscriptionClient($userSchoolId, $prePaidNumberOfStudents, $trackEmployeeLocationDuringWorkingHours, $employeeReviewShowScores,
                                             $employeeReviewInterval, $hasSchoolBusService, $guestSchoolId, $schoolDoctorName, $schoolDoctorPhoneNumber, $employeeChatRoom, $exStudentChatRoom,
                                             $teacherChatRoom, $exStudentProofTitle, $exStudentProofDescription,
                                             $schoolAdminHasImage, $schoolAdminImageLink, $schoolAdminFirstName, $schoolAdminMiddleName, $schoolAdminLastName,
                                             $schoolAdminAbb, $schoolAdminJobTitle, $schoolAdminEmailAddress, $schoolAdminPhoneNumber, $schoolAdminActivateApp,
                                             $schoolAdminReceiveSmsNotification, $schoolAdminLocalAddress, $subscriptionPlanId,
                                             $referenceContactName, $referenceContactPhoneNumber, $referenceContactEmail, $hasEmployeePerformanceReviews,
                                             $handlerMainId, $userPrimeId, $userAccountId, $userSubAccountType,
                                             $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $staffChatRoom, $hasTeacherChatRoom,
                                             $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                                             $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours, $dateOfBirth, $schoolAdminSex,
                                             $firebaseFirstMessageEmployeeChatId, $firebaseFirstMessageExStudentChatId, $firebaseFirstMessageStaffChatId,
                                             $firebaseFirstMessageTeacherChatId, $employeeReviewShow, $hasPrivateServer, $privateServerIp, $privateServerUserName,
                                             $privateServerPass, $hasAlumniManagement, $upiId, $gstin,$hasChat,$hasContacts, $hasNews)
    {
        try {
            $schoolAdmin = new schoolAdmin();
            $school = new school();
            $user = new user();
            $schoolActive = 0;

            $schoolIsPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
            if ($schoolIsPrime > 0) {
                return false;
            } else {
                /* Make prime school */
                $stmt = $this->con->prepare("INSERT INTO prime_schools (guest_school_id, 	school_active, school_doctor_name, school_doctor_phone_number,
                employee_chat_room, ex_student_chat_room,teacher_chat_room,ex_student_proof_title,	ex_student_proof_description,
                is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                created_by_user_sub_account_type,date_created,date_modified,
                has_employee_chat_room,has_ex_student_chat_room,has_staff_chat_room,staff_chat_room,has_teacher_chat_room,working_hours_start_time,
                working_hours_end_time,number_of_working_hours,first_message_employee_chat_firebase_id,first_message_ex_student_chat_firebase_id,
                first_message_teacher_chat_firebase_id,first_message_staff_chat_firebase_id) 
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $stmt->bind_param("iisssssssiiisssiiisississss", $guestSchoolId, $schoolActive, $schoolDoctorName, $schoolDoctorPhoneNumber, $employeeChatRoom, $exStudentChatRoom,
                    $teacherChatRoom, $exStudentProofTitle, $exStudentProofDescription, $isDeleted, $userPrimeId,
                    $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,
                    $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $staffChatRoom, $hasTeacherChatRoom,
                    $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours, $firebaseFirstMessageEmployeeChatId,
                    $firebaseFirstMessageExStudentChatId, $firebaseFirstMessageTeacherChatId, $firebaseFirstMessageStaffChatId);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if ($stmt->execute()) {
                    $schoolId = mysqli_insert_id($this->con);
                    $this->notifyMainUserOfNewPrimeSchoolCreation($schoolId, $referenceContactName, $subscriptionPlanId,
                        $userSchoolId, $userAccountId);
                    $isPrime = 1;
                    $school->setIsPrimeFromGuestSchoolId($isPrime, $guestSchoolId);
                    $stmt->close();

                    $chat = new chat();
                    $schoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                    if ($school->getGuestSchoolHasImage($guestSchoolId) > 0) {
                        $schoolImageLink = $school->getGuestSchoolImage($guestSchoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    if ($hasEmployeeChatRoom > 0) {
                        $chatTitle = "Employees of " . $schoolName;
                        $chatType = "fixed_employees";
                        $chatDescription = "";
                        $chatImageLink = $schoolImageLink;
                        $addUsers = false;
                        //echo "Reached $hasEmployeeChatRoom = 1"."\r\n";
                        $chat->createFixedSchoolEmployeesChat($schoolId, $employeeChatRoom, $chatTitle,
                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                            $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageEmployeeChatId);
                    }

                    if ($hasTeacherChatRoom > 0) {
                        $chatTitle = "Teachers of " . $schoolName;
                        $chatType = "fixed_teachers";
                        $chatDescription = "";
                        $chatImageLink = $schoolImageLink;
                        $addUsers = false;
                        //echo "Reached $hasTeacherChatRoom = 1"."\r\n";
                        $chat->createFixedSchoolTeachersChat($schoolId, $teacherChatRoom, $chatTitle,
                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                            $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageTeacherChatId);
                    }

                    if ($hasStaffChatRoom > 0) {
                        $chatTitle = "Staff of " . $schoolName;
                        $chatType = "fixed_staff";
                        $chatDescription = "";
                        $chatImageLink = $schoolImageLink;
                        $addUsers = false;
                        //echo "Reached $hasStaffChatRoom = 1"."\r\n";
                        $chat->createFixedSchoolStaffChat($schoolId, $staffChatRoom, $chatTitle,
                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                            $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageStaffChatId);
                    }

                    if ($hasExStudentChatRoom > 0) {
                        $chatTitle = "Ex-Students of " . $schoolName;
                        $chatType = "fixed_ex_student_school";
                        $chatDescription = "";
                        $chatImageLink = $schoolImageLink;
                        $addUsers = false;
                        $chat->createFixedSchoolExStudentsChat($schoolId, $exStudentChatRoom, $chatTitle,
                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                            $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageExStudentChatId);
                    }

                    /* Make school admin account */
                    $skypeId = "";
                    if ($schoolAdmin->createSchoolAdmin($schoolId, $schoolAdminHasImage, $schoolAdminImageLink, $schoolAdminFirstName, $schoolAdminMiddleName,
                        $schoolAdminLastName, $schoolAdminAbb, $schoolAdminJobTitle, $schoolAdminEmailAddress, $schoolAdminPhoneNumber, $schoolAdminActivateApp,
                        $schoolAdminReceiveSmsNotification, $schoolAdminLocalAddress, $dateOfBirth, $schoolAdminSex,
                        $userPrimeId, $userAccountId, $userSubAccountType,$skypeId)
                    ) {
                        //echo "Reached createSchoolAdmin"."\r\n";

                        $schoolAdminUserId = $user->getUserIdFromEmailId($schoolAdminEmailAddress);
                        $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($schoolAdminUserId, $schoolId);
                        $schoolAdminId = $schoolAdmin->getSchoolAdminIdFromUserPrimeId($schoolAdminUserPrimeId);

                        /* Add client details */
                        $stmt = $this->con->prepare("INSERT INTO subscription_clients (school_id, is_active, current_subscription_plan_id,has_employee_performance_reviews,
                        track_employee_location_during_working_hours,employee_review_show_scores,employee_review_interval,has_school_bus_service,reference_contact_name,reference_contact_phone_number, 
                        reference_contact_email, reason_for_deactivation,main_school_admin_id,handler_main_id,created_by_main_id,date_created,date_modified,auto_confirm_employee_location_attendance,
                        auto_confirm_student_location_attendance,date_activated,employee_review_show,has_private_server,private_server_ip,private_server_user_name,
                        private_server_pass,private_server_is_running, has_alumni_management,upi_id,gstin,has_chat,has_contacts,has_news) 
                        VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                        $reasonForDeactivation = "";
                        $privateServerIsRunning = 0;

                        $stmt->bind_param("iiiiiiiissssiiissiisiisssiissiii", $schoolId, $schoolActive, $subscriptionPlanId, $hasEmployeePerformanceReviews,
                            $trackEmployeeLocationDuringWorkingHours, $employeeReviewShowScores, $employeeReviewInterval, $hasSchoolBusService, $referenceContactName, $referenceContactPhoneNumber,
                            $referenceContactEmail, $reasonForDeactivation, $schoolAdminId, $handlerMainId, $userAccountId, $dateCreated, $dateCreated,
                            $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance, $dateCreated, $employeeReviewShow, $hasPrivateServer, $privateServerIp,
                            $privateServerUserName, $privateServerPass, $privateServerIsRunning, $hasAlumniManagement, $upiId, $gstin,$hasChat,$hasContacts,$hasNews);
                        // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                        if ($stmt->execute()) {
                            $subscriptionClientId = mysqli_insert_id($this->con);
                            $this->notifyMainUsersOfNewClientAdded($schoolId, $subscriptionPlanId,
                                $userSchoolId, $userAccountId);
                            $stmt->close();
                            /* Make bill */
                            $this->createSubscriptionBill($subscriptionPlanId, $subscriptionClientId, $prePaidNumberOfStudents,
                                $userAccountId);
                            return true;
                        } else {
                            //echo "Reached Add client error".$stmt->error."\r\n";
                            $stmt->close();
                            return false;
                        }
                    } else {
                        return false;
                    }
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

    public function updateSubscriptionClient($userSchoolId, $subscriptionClientId, $isActive, $trackEmployeeLocationDuringWorkingHours, $hasEmployeePerformanceReviews,
                                             $employeeReviewShowScores, $employeeReviewInterval, $referenceContactName, $referenceContactPhoneNumber, $referenceContactEmail,
                                             $reasonForDeactivation, $hasSchoolBusService, $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                                             $userAccountId, $userSubAccountType, $employeeReviewShow, $hasPrivateServer, $privateServerIp,
                                             $privateServerUserName, $privateServerPass, $hasAlumniManagement, $upiId, $gstin, $hasChat, $hasContacts, $hasNews)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if (strcasecmp($userAccountType, 'main') == 0) {
                $stmt = $this->con->prepare("UPDATE subscription_clients SET track_employee_location_during_working_hours = ?, employee_review_show_scores = ?, employee_review_interval = ?,
                reference_contact_name = ?,reference_contact_phone_number = ?,reference_contact_email = ?,reason_for_deactivation = ?,has_school_bus_service = ?,has_employee_performance_reviews = ?,
                is_active = ?,created_by_main_id = ?, date_modified = ?, auto_confirm_employee_location_attendance = ?, auto_confirm_student_location_attendance = ?, employee_review_show = ?,
                has_private_server = ?, private_server_ip = ?, private_server_user_name = ?, private_server_pass = ?, has_alumni_management = ?, upi_id = ?, gstin = ?,
                has_chat = ?, has_contacts = ?, has_news = ? WHERE subscription_clients.subscription_client_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iiissssiiiisiiiisssissiiii", $trackEmployeeLocationDuringWorkingHours, $employeeReviewShowScores, $employeeReviewInterval, $referenceContactName,
                    $referenceContactPhoneNumber, $referenceContactEmail, $reasonForDeactivation, $hasSchoolBusService, $hasEmployeePerformanceReviews, $isActive, $userAccountId,
                    $dateModified, $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance, $employeeReviewShow, $hasPrivateServer, $privateServerIp,
                    $privateServerUserName, $privateServerPass, $hasAlumniManagement, $upiId, $gstin,$hasChat, $hasContacts, $hasNews, $subscriptionClientId);
                $currentIsActive = $this->getIsActiveFromSubscriptionClientId($subscriptionClientId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $this->notifyMainUserOfSubscriptionClientUpdated($subscriptionClientId, $trackEmployeeLocationDuringWorkingHours,
                        $hasEmployeePerformanceReviews, $employeeReviewShowScores,
                        $employeeReviewInterval, $referenceContactName, $referenceContactPhoneNumber,
                        $referenceContactEmail, $hasSchoolBusService,
                        $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                        $userSchoolId, $userAccountId, $employeeReviewShow);
                    if ($isActive > 0) {
                        /* Do nothing */
                    } else {
                        if ($currentIsActive > 0) {
                            $this->notifySchoolAdminsAndTrusteesOfAppDeactivation($subscriptionClientId, $reasonForDeactivation);
                            $this->notifyMainsOfAppDeactivation($subscriptionClientId, $userAccountId, $reasonForDeactivation);
                        }
                    }
                    return true;
                } else {
                    echo $stmt->error;
                    $stmt->close();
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

    public function listOfSubscriptionClients()
    {
        try {
            $queryListOfSubscriptionClients = "SELECT subscription_client_id, school_id, is_active, current_subscription_plan_id, running_subscription_bill_id, date_created
            FROM subscription_clients ORDER BY date_created DESC;";
            $responseListOfSubscriptionClients = array();
            $school = new school();
            $stream = new stream();

            $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionClients);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
                $clientId = $row['subscription_client_id'];
                $schoolId = $row['school_id'];
                $schoolIsActive = $row['is_active'];
                $manageSubscriptionPlanId = $row['current_subscription_plan_id'];
                $billId = $row['running_subscription_bill_id'];
                $dateCreated = $row['date_created'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                $streamId = $stream->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);

                $manageSubscriptionPlanTitle = $this->getPlanTitleFromManageSubscriptionPlanId($manageSubscriptionPlanId);

                $billIsActive = $this->getIsActiveFromSubscriptionBillId($billId);
                if ($billIsActive > 0) {
                    $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($billId);
                    $billNumberOfActiveStudents = $this->getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                } else {
                    $billNumberOfActiveStudents = $school->getNumberOfActiveStudentsFromSchoolId($schoolId);
                }

                $totalNumberOfUsers = $this->getTotalNumberOfUsersFromPrimeSchoolId($schoolId);
                $clientTotalPaidAmount = $this->getTotalPaidAmountFromSubscriptionClientId($clientId);

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfSubscriptionClients, array(
                    '1' => $clientId,
                    '2' => $schoolTitle,
                    '3' => $schoolAbb,
                    '4' => $schoolHasImage,
                    '5' => $schoolImageLink,
                    '6' => $schoolIsActive,

                    '7' => $streamTitle,
                    '8' => $manageSubscriptionPlanTitle,

                    '9' => $totalNumberOfUsers,
                    'a' => $billNumberOfActiveStudents,
                    'b' => $clientTotalPaidAmount,

                    'c' => $dateCreated
                ));
            }

            if (isset($responseListOfSubscriptionClients)) {
                return $responseListOfSubscriptionClients;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSubscriptionBills($isDeleted, $showPaid)
    {
        try {
            $subscription = new subscription();
            $user = new user();
            $school = new school();
            $general = new general();

            $appUpiId = $subscription->getAppUpiId();
            $gstin = $subscription->getGstin();

            $queryListOfSubscriptionBills = "SELECT subscription_bill_id, bill_title, billed_subscription_plan_id, pre_paid_number_of_students,
            is_active, is_overdue, is_on_grace, is_bill_final, number_of_grace_days_left, number_of_plan_days_left,
            date_of_commencement, date_of_expiry, date_of_grace_expiry, charge_for_active_students, charge_for_sms_sent,
            total_bill_pre_tax, taxed_amount, total_bill_post_tax, taxed_amount, total_bill_post_tax,subscription_client_id
            FROM subscription_bills where is_deleted = $isDeleted and is_paid = $showPaid ORDER BY date_created DESC;";

            $responseListOfSubscriptionBills = array();

            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {
                $billId = $row['subscription_bill_id'];
                $billTitle = $row['bill_title'];
                $billPlanId = $row['billed_subscription_plan_id'];
                $prePaidNumberOfStudents = $row['pre_paid_number_of_students'];

                $billIsActive = $row['is_active'];
                $billIsOverdue = $row['is_overdue'];
                $billIsOnGrace = $row['is_on_grace'];
                $isBillFinal = $row['is_bill_final'];
                $numberOfGraceDaysLeft = $row['number_of_grace_days_left'];
                $numberOfPlanDaysLeft = $row['number_of_plan_days_left'];

                $dateOfCommencement = $row['date_of_commencement'];
                $dateOfExpiry = $row['date_of_expiry'];
                $dateOfGraceExpiry = $row['date_of_grace_expiry'];

                $chargeForActiveStudents = $row['charge_for_active_students'];
                $chargeForSmsSent = $row['charge_for_sms_sent'];
                $billTotalBillPreTax = $row['total_bill_pre_tax'];

                $billTaxedAmount = $row['taxed_amount'];
                $billTotalBillPostTax = $row['total_bill_post_tax'];
                $subscriptionClientId = $row['subscription_client_id'];

                $dateOfCommencement = new DateTime($dateOfCommencement);
                $dateOfCommencement = $dateOfCommencement->format('g:i a, jS F l');

                $dateOfExpiry = new DateTime($dateOfExpiry);
                $dateOfExpiry = $dateOfExpiry->format('g:i a, jS F l');

                $dateOfGraceExpiry = new DateTime($dateOfGraceExpiry);
                $dateOfGraceExpiry = $dateOfGraceExpiry->format('g:i a, jS F l');

                $isPrePaid = $subscription->getIsPrepaidFromSubscriptionPlanId($billPlanId);

                $billPlanName = $subscription->getPlanTitleFromManageSubscriptionPlanId($billPlanId);
                $billPlanHasImage = $subscription->getPlanHasImageFromManageSubscriptionPlanId($billPlanId);
                if ($billPlanHasImage > 0) {
                    $billPlanImageLink = $subscription->getPlanImageLinkFromSubscriptionPlanId($billPlanId);
                    $billPlanAbb = "";
                } else {
                    $billPlanAbb = $subscription->getPlanAbbFromManageSubscriptionPlanId($billPlanId);
                    $billPlanImageLink = "";
                }

                $schoolId = $subscription->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                $clientName = $school->getPrimeSchoolTitle($schoolId);
                $clientAbb = $school->getPrimeSchoolAbb($schoolId);
                $clientHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $clientImageLink = $school->getPrimeSchoolImage($schoolId);

                if ($billIsActive > 0 || $isBillFinal > 0) {
                    $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionBillId($billId);
                    $numberOfSmsSent = $subscription->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfApiCalls = $subscription->getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeOfApiCalls = $subscription->getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfFirebaseMessages = $subscription->getTotalNumberOfFirebaseNotificationsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeFirebaseStorage = $subscription->getTotalSizeOfFirebaseStorageFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $totalSizeOfApiCalls = $general->formatSizeUnits($totalSizeOfApiCalls);
                    $totalSizeFirebaseStorage = $general->formatSizeUnits($totalSizeFirebaseStorage);

                    $numberOfStudents = $subscription->getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfExStudents = $subscription->getNumberOfExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfTeachers = $subscription->getNumberOfTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfStaff = $subscription->getNumberOfStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfPrincipals = $subscription->getNumberOfPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfTrustees = $subscription->getNumberOfTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfSchoolAdmins = $subscription->getNumberOfSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfGuardians = $subscription->getNumberOfGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                        + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

                    $numberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveExStudents = $subscription->getNumberOfActiveExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveTeachers = $subscription->getNumberOfActiveTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveStaff = $subscription->getNumberOfActiveStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActivePrincipals = $subscription->getNumberOfActivePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveTrustees = $subscription->getNumberOfActiveTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveSchoolAdmins = $subscription->getNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveGuardians = $subscription->getNumberOfActiveGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                        + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins + $numberOfActiveGuardians;
                } else {
                    $numberOfStudents = $subscription->getTotalNumberOfStudentsFromPrimeSchoolId($schoolId);
                    $numberOfExStudents = $subscription->getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId);
                    $numberOfTeachers = $subscription->getTotalNumberOfTeachersFromPrimeSchoolId($schoolId);
                    $numberOfStaff = $subscription->getTotalNumberOfStaffFromPrimeSchoolId($schoolId);
                    $numberOfPrincipals = $subscription->getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId);
                    $numberOfTrustees = $subscription->getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId);
                    $numberOfSchoolAdmins = $subscription->getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId);
                    $numberOfGuardians = $subscription->getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId);

                    $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                        + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

                    $numberOfActiveStudents = $subscription->getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId);
                    $numberOfActiveExStudents = $subscription->getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId);
                    $numberOfActiveTeachers = $subscription->getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId);
                    $numberOfActiveStaff = $subscription->getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId);
                    $numberOfActivePrincipals = $subscription->getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId);
                    $numberOfActiveTrustees = $subscription->getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId);
                    $numberOfActiveSchoolAdmins = $subscription->getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
                    $numberOfActiveGuardians = $subscription->getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId);

                    $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                        + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins + $numberOfActiveGuardians;

                    $numberOfSmsSent = 0;
                    $numberOfApiCalls = 0;
                    $totalSizeOfApiCalls = "";
                    $numberOfFirebaseMessages = 0;
                    $totalSizeFirebaseStorage = "";
                }

                $chargePerActiveStudent = $subscription->getChargePerActiveStudentFromManageSubscriptionPlanId($billPlanId);
                $chargePerSmsSent = $subscription->getChargePerSmsSentFromManageSubscriptionPlanId($billPlanId);
                $billTaxRate = $subscription->getTaxRateFromSubscriptionPlanId($billPlanId);
                $billTaxTitle = $subscription->getTaxTitleFromSubscriptionPlanId($billPlanId);

                if ($showPaid > 0) {
                    $collectedMode = $subscription->getCollectedModeFromSubscriptionBillId($billId);
                    $collectedModeDetails = $subscription->getCollectedModeDetailsFromSubscriptionBillId($billId);
                    $dateCollected = $subscription->getDateCollectedFromSubscriptionBillId($billId);

                    $dateCollected = new DateTime($dateCollected);
                    $dateCollected = $dateCollected->format('g:i a, jS F l');

                    $collectedByUserPrimeId = $subscription->getCollectedByUserPrimeIdFromSubscriptionBillId($billId);
                    $collectedByUserMainId = $subscription->getCollectedByUserAccountIdFromSubscriptionBillId($billId);
                    $collectedByUserSubAccountType = $subscription->getCollectedByUserSubAccountTypeFromSubscriptionBillId($billId);

                    $collectedByUserName = $user->getOfficialUserName($collectedByUserPrimeId, $collectedByUserMainId,
                        $collectedByUserSubAccountType);
                    $collectedByUserHasImage = $user->getOfficialUserHasPic($collectedByUserPrimeId, $collectedByUserMainId,
                        $collectedByUserSubAccountType);
                    if ($collectedByUserHasImage > 0) {
                        $collectedByUserImageLink = $user->getOfficialUserPic($collectedByUserPrimeId, $collectedByUserMainId,
                            $collectedByUserSubAccountType);
                        $collectedByUserAbb = "";
                    } else {
                        $collectedByUserAbb = $user->getOfficialUserAbb($collectedByUserPrimeId, $collectedByUserMainId,
                            $collectedByUserSubAccountType);
                        $collectedByUserImageLink = "";
                    }
                    $collectedByUserPhoneNumber = $user->getMainPhoneNumberFromMainId($collectedByUserMainId);
                    $collectedByUserEmail = $user->getMainEmailAddressFromMainId($collectedByUserMainId);
                } else {
                    $collectedMode = 0;
                    $collectedModeDetails = "";
                    $dateCollected = "";
                    $collectedByUserName = "";
                    $collectedByUserPhoneNumber = "";
                    $collectedByUserEmail = "";
                    $collectedByUserAbb = "";
                    $collectedByUserImageLink = "";
                    $collectedByUserHasImage = 0;
                    $collectedByUserSubAccountType = "";
                }

                array_push($responseListOfSubscriptionBills, array(
                    '0' => $billPlanId,
                    '1' => $billId,
                    '2' => $billTitle,

                    '3' => $billPlanName,
                    '4' => $billPlanAbb,
                    '5' => $billPlanHasImage,
                    '6' => $billPlanImageLink,

                    '7' => $clientName,
                    '8' => $clientAbb,
                    '9' => $clientHasImage,
                    'a' => $clientImageLink,

                    'b' => $showPaid,
                    'c' => $numberOfGraceDaysLeft,
                    'd' => $isPrePaid,

                    'e' => $billIsActive,
                    'f' => $numberOfActiveStudents,
                    'g' => $chargePerActiveStudent,
                    'h' => $chargeForActiveStudents,
                    'i' => $numberOfSmsSent,
                    'j' => $chargePerSmsSent,
                    'k' => $chargeForSmsSent,

                    'l' => $numberOfApiCalls,
                    'm' => $totalSizeOfApiCalls,
                    'n' => $numberOfFirebaseMessages,
                    'o' => $totalSizeFirebaseStorage,

                    'p' => $billTotalBillPreTax,
                    'q' => $billTaxRate,
                    'r' => $billTaxTitle,
                    's' => $billTaxedAmount,
                    't' => $billTotalBillPostTax,

                    'u' => $collectedByUserName,
                    'v' => $collectedByUserPhoneNumber,
                    'w' => $collectedByUserEmail,
                    'x' => $collectedByUserAbb,
                    'y' => $collectedByUserSubAccountType,
                    'z' => $collectedByUserImageLink,
                    'a1' => $collectedByUserHasImage,
                    'a2' => $collectedMode,
                    'a3' => $collectedModeDetails,
                    'a4' => $prePaidNumberOfStudents,
                    'a5' => $dateOfCommencement,
                    'a6' => $isDeleted,

                    'a7' => $billIsOverdue,
                    'a8' => $billIsOnGrace,
                    'a9' => $isBillFinal,

                    'b1' => $numberOfPlanDaysLeft,
                    'b2' => $dateOfExpiry,
                    'b3' => $dateOfGraceExpiry,
                    'b4' => $dateCollected,

                    'b5' => $numberOfActiveUsers,
                    'b6' => $numberOfActiveExStudents,
                    'b7' => $numberOfActiveTeachers,
                    'b8' => $numberOfActiveStaff,
                    'b9' => $numberOfActivePrincipals,
                    'c1' => $numberOfActiveTrustees,
                    'c2' => $numberOfActiveSchoolAdmins,
                    'c3' => $numberOfActiveGuardians,

                    'c4' => $numberOfStudents,
                    'c5' => $numberOfExStudents,
                    'c6' => $numberOfTeachers,
                    'c7' => $numberOfStaff,
                    'c8' => $numberOfPrincipals,
                    'c9' => $numberOfTrustees,
                    'd1' => $numberOfSchoolAdmins,
                    'd2' => $numberOfGuardians,
                    'd3' => $numberOfUsers,
                    'd4' => $appUpiId,
                    'd5' => $gstin
                ));
            }

            if (isset($responseListOfSubscriptionBills)) {
                return $responseListOfSubscriptionBills;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSubscriptionPlans($isDeleted)
    {
        try {
            $queryListOfSubscriptionPlans = "SELECT subscription_plan_id, plan_title, plan_abb, plan_has_image, plan_image_link, number_of_days, 
            charge_per_student FROM subscription_plans where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfSubscriptionPlans = array();

            $resultListOfSubscriptionPlans = mysqli_query($this->con, $queryListOfSubscriptionPlans);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionPlans)) {

                $manageSubscriptionPlanId = $row['subscription_plan_id'];
                $manageSubscriptionPlanTitle = $row['plan_title'];
                $manageSubscriptionPlanAbb = $row['plan_abb'];
                $manageSubscriptionPlanHasImage = $row['plan_has_image'];
                $manageSubscriptionPlanImageLink = $row['plan_image_link'];

                $manageSubscriptionPlanNumberOfDays = $row['number_of_days'];
                $manageSubscriptionPlanChargePerStudent = $row['charge_per_student'];
                $manageSubscriptionPlanNumberOfActiveClients = $this->getNumberOfActiveClientsFromSubscriptionPlanId($manageSubscriptionPlanId);

                array_push($responseListOfSubscriptionPlans, array(
                    '1' => $manageSubscriptionPlanId,
                    '2' => $manageSubscriptionPlanTitle,
                    '3' => $manageSubscriptionPlanAbb,
                    '4' => $manageSubscriptionPlanHasImage,
                    '5' => $manageSubscriptionPlanImageLink,
                    '6' => $manageSubscriptionPlanNumberOfDays,
                    '7' => $manageSubscriptionPlanChargePerStudent,
                    '8' => $manageSubscriptionPlanNumberOfActiveClients
                ));
            }

            if (isset($responseListOfSubscriptionPlans)) {
                return $responseListOfSubscriptionPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function collectMakePaymentBillSubscription($subscriptionBillId, $collectedMethod, $collectedMethodDetails,
                                                       $userSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $subscription = new subscription();

            $subscriptionClientId = $this->getSubscriptionClientIdFromSubscriptionBillId($subscriptionBillId);
            if ($subscription->getIsBillFinalFromSubscriptionBillId($subscriptionBillId) > 0) {
                $stmt = $this->con->prepare("INSERT INTO subscription_bill_paid (	subscription_bill_id, collected_by_user_prime_id,
                collected_by_user_account_id, collected_by_user_sub_account_type, collected_method, collected_method_details,
                is_deleted, date_paid) VALUES (?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $stmt->bind_param("iiisssis", $subscriptionBillId, $userPrimeId, $userAccountId, $userSubAccountType, $collectedMethod, $collectedMethodDetails,
                    $isDeleted, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $stmt->close();
                    $subscription->setIsPaidFromSubscriptionBillId(1, $subscriptionBillId);
                    $subscription->setIsOverDueFromSubscriptionBillId(0, $subscriptionBillId);
                    $subscription->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                    $subscription->subscriptionClientRunningBillManagerWithSubscriptionClientId($subscriptionClientId, $userAccountId);
                    $subscription->notifySchoolAdminsAndTrusteesOfPaymentReceivedFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId);
                    $subscription->notifyMainUsersOfPaymentReceivedFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId,
                        $userSchoolId, $userAccountId);
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                $subscription->notifySchoolAdminsAndTrusteesOfBillNotFinalFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId);
                $subscription->notifyMainUsersOfPaymentOfBillNotFinalFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId, $userSchoolId,
                    $userAccountId);
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPlanTitleFromManageSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_title FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $manageSubscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($planTitle);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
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

    private function getPlanAbbFromManageSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_abb FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $manageSubscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($planAbb);
                $stmt->fetch();
                $stmt->close();
                return $planAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPlanHasImageFromManageSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_has_image FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $manageSubscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($planHasImage);
                $stmt->fetch();
                $stmt->close();
                return $planHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPlanImageLinkFromSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT plan_image_link FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $manageSubscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($planImageLink);
                $stmt->fetch();
                $stmt->close();
                return $planImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getBillTitleFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT bill_title FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($billTitle);
                $stmt->fetch();
                $stmt->close();
                return $billTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsActiveFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_active FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($isActive);
                $stmt->fetch();
                $stmt->close();
                return $isActive;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getReferenceContactNameFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT reference_contact_name FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($referenceContactName);
                $stmt->fetch();
                $stmt->close();
                return $referenceContactName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getReferenceContactPhoneNumberFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT reference_contact_phone_number FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($referenceContactPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $referenceContactPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getReasonForDeactivationFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT reason_for_deactivation FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($reasonForDeactivation);
                $stmt->fetch();
                $stmt->close();
                return $reasonForDeactivation;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsOnGraceFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_on_grace FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOnGrace);
                $stmt->fetch();
                $stmt->close();
                return $isOnGrace;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfGraceDaysLeftFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_grace_days_left FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfGraceDaysLeft);
                $stmt->fetch();
                $stmt->close();
                return $numberOfGraceDaysLeft;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getChargeForActiveStudentsFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT charge_for_active_students FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($chargeForActiveStudents);
                $stmt->fetch();
                $stmt->close();
                return $chargeForActiveStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentFromSubscriptionBillId($billId)
    {
        try {
            $isBillActive = $this->getIsActiveFromSubscriptionBillId($billId);
            if ($isBillActive > 0) {
                $subscriptionUserCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($billId);
                $totalNumberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUserCounterId);
            } else {
                $totalNumberOfSmsSent = 0;
            }
            return $totalNumberOfSmsSent;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getChargeForSmsSentFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT charge_for_sms_sent FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($chargeOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $chargeOfSmsSent;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT main_school_admin_id FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($mainSchoolAdminId);
                $stmt->fetch();
                $stmt->close();
                return $mainSchoolAdminId;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHandlerMainIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT handler_main_id FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($handlerMainId);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $handlerMainId;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrackEmployeeLocationDuringWorkingHoursFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT track_employee_location_during_working_hours FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($trackEmployeeLocationDuringWorkingHours);
                $stmt->fetch();
                $stmt->close();
                return $trackEmployeeLocationDuringWorkingHours;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasSchoolBusServiceFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_school_bus_service FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasSchoolBusService);
                $stmt->fetch();
                $stmt->close();
                return $hasSchoolBusService;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_employee_performance_reviews FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasEmployeePerformanceReviews);
                $stmt->fetch();
                $stmt->close();
                return $hasEmployeePerformanceReviews;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmployeePerformanceReviewShowFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_review_show FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeReviewShow);
                $stmt->fetch();
                $stmt->close();
                return $employeeReviewShow;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmployeePerformanceReviewShowScoresFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_review_show_scores FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeReviewShowScores);
                $stmt->fetch();
                $stmt->close();
                return $employeeReviewShowScores;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAutoConfirmEmployeeLocationAttendanceFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT auto_confirm_employee_location_attendance FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($autoConfirmEmployeeLocationAttendance);
                $stmt->fetch();
                $stmt->close();
                return $autoConfirmEmployeeLocationAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT auto_confirm_student_location_attendance FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($autoConfirmStudentLocationAttendance);
                $stmt->fetch();
                $stmt->close();
                return $autoConfirmStudentLocationAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalBillPreTaxFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_bill_pre_tax FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalBillPreTax);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $totalBillPreTax;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTaxedAmountFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT taxed_amount FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($taxedAmount);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $taxedAmount;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalBillPostTaxFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_bill_post_tax FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalBillPostTax);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $totalBillPostTax;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfPlanDaysLeftFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_plan_days_left FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfPlanDaysLeft);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $numberOfPlanDaysLeft;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsOverDueFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_overdue FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOverDue);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $isOverDue;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateOfExpiryFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_of_expiry FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateOfExpiry);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $dateOfExpiry;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateOfGraceExpiryFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_of_grace_expiry FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateOfGraceExpiry);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $dateOfGraceExpiry;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfUsersFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_users WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfUsers = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfUsers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfStudentsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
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

    private function getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfTeachersFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfStaffFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE school_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineStudentsFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select prime_id from prime_students where school_id = $schoolId and is_deleted = $isDeleted
            and student_activate_app = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineGuardiansFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select prime_id from prime_guardians where school_id = $schoolId and is_deleted = $isDeleted
            and guardian_app_activate = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineTeachersFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select prime_id from prime_teachers where school_id = $schoolId and is_deleted = $isDeleted
            and teacher_activate_app = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineStaffFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select prime_id from prime_staff where school_id = $schoolId and is_deleted = $isDeleted
            and staff_activate_app = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlinePrincipalsFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select prime_id from prime_principals where school_id = $schoolId and is_deleted = $isDeleted
            and principal_activate_app = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineTrusteesFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select user_prime_id from prime_trustee where school_id = $schoolId and is_deleted = $isDeleted
            and trustee_app_activate = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['user_prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineExStudentsFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select user_prime_id from prime_ex_students where school_id = $schoolId and is_deleted = $isDeleted
            and ex_student_activate_app = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['user_prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineSchoolAdminsFromPrimeSchoolId($schoolId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $appActivate = 1;
        $user = new user();

        try {
            $queryListOfUsers = "select prime_id from prime_school_admin where school_id = $schoolId and is_deleted = $isDeleted
            and school_admin_activate_app = $appActivate;";
            $resultListOfUsers = mysqli_query($this->con, $queryListOfUsers);
            while ($row = mysqli_fetch_array($resultListOfUsers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->getUserOnlineFromUserId($userId) > 0) {
                    $incrementer++;
                }
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfOnlineUsersFromPrimeSchoolId($schoolId)
    {
        $subscription = new subscription();
        $totalStudents = $subscription->getTotalNumberOfOnlineStudentsFromPrimeSchoolId($schoolId);
        $totalGuardians = $subscription->getTotalNumberOfOnlineGuardiansFromPrimeSchoolId($schoolId);
        $totalExStudents = $subscription->getTotalNumberOfOnlineExStudentsFromPrimeSchoolId($schoolId);
        $totalTeachers = $subscription->getTotalNumberOfOnlineTeachersFromPrimeSchoolId($schoolId);
        $totalStaff = $subscription->getTotalNumberOfOnlineStaffFromPrimeSchoolId($schoolId);
        $totalPrincipals = $subscription->getTotalNumberOfOnlinePrincipalsFromPrimeSchoolId($schoolId);
        $totalTrustees = $subscription->getTotalNumberOfOnlineTrusteesFromPrimeSchoolId($schoolId);
        $totalSchoolAdmins = $subscription->getTotalNumberOfOnlineSchoolAdminsFromPrimeSchoolId($schoolId);
        $total = $totalStudents + $totalGuardians + $totalExStudents + $totalTeachers + $totalStaff + $totalPrincipals + $totalTrustees + $totalSchoolAdmins;
        return $total;
    }

    private function getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE school_id = ? AND is_deleted = ? AND student_activate_app = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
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

    private function getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE school_id = ? AND is_deleted = ? AND guardian_app_activate = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE school_id = ? AND is_deleted = ? AND teacher_activate_app = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE school_id = ? AND is_deleted = ? AND ex_student_activate_app = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE school_id = ? AND is_deleted = ? AND staff_activate_app = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE school_id = ? AND is_deleted = ? AND principal_activate_app = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_id = ? AND is_deleted = ? AND school_admin_activate_app = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $appActivated = 1;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE school_id = ? AND is_deleted = ? AND trustee_app_activate = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $appActivated);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedStudentsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE school_id = ? AND is_deleted = ? AND student_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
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

    private function getTotalNumberOfSmsActivatedGuardiansFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE school_id = ? AND is_deleted = ? AND guardian_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedTeachersFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE school_id = ? AND is_deleted = ? AND teacher_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedExStudentsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE school_id = ? AND is_deleted = ? AND ex_student_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedStaffFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE school_id = ? AND is_deleted = ? AND staff_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedPrincipalsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE school_id = ? AND is_deleted = ? AND principal_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedSchoolAdminsFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_id = ? AND is_deleted = ? AND school_admin_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsActivatedTrusteesFromPrimeSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $receiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE school_id = ? AND is_deleted = ? AND trustee_receive_sms_notification = ?;");
            $stmt->bind_param("iii", $schoolId, $isDeleted, $receiveSmsNotification);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromSubscriptionClientId($clientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $clientId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolId);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $schoolId;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCollectedByUserPrimeIdFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT collected_by_user_prime_id FROM subscription_bill_paid 
            WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($collectedByUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $collectedByUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCollectedByUserAccountIdFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT collected_by_user_account_id FROM subscription_bill_paid 
            WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($collectedByUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $collectedByUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCollectedByUserSubAccountTypeFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT collected_by_user_sub_account_type FROM subscription_bill_paid 
            WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($collectedByUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $collectedByUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCollectedModeFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT collected_method FROM subscription_bill_paid WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($collectedMethod);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $collectedMethod;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCollectedModeDetailsFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT collected_method_details FROM subscription_bill_paid WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($collectedMethodDetails);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $collectedMethodDetails;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCollectedFromSubscriptionBillId($billId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_paid FROM subscription_bill_paid WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $billId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateCollected);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $dateCollected;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveClientsFromSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $isActive = 1;
            $stmt = $this->con->prepare("SELECT subscription_client_id FROM subscription_clients WHERE current_subscription_plan_id = ? AND is_active = ?;");
            $stmt->bind_param("ii", $manageSubscriptionPlanId, $isActive);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfActiveClients = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfActiveClients;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getChargePerActiveStudentFromManageSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT charge_per_student FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $manageSubscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($chargePerStudent);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $chargePerStudent;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getChargePerSmsSentFromManageSubscriptionPlanId($manageSubscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT charge_per_sms FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $manageSubscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($chargePerSms);
                $stmt->fetch();
                $stmt->close();
                // $this->con->close();
                return $chargePerSms;
            } else {
                $stmt->close();
                // $this->con->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createSubscriptionBill($subscriptionPlanId, $subscriptionClientId, $prePaidNumberOfStudents,
                                           $userAccountId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subscription_bills (bill_title, billed_subscription_plan_id, subscription_client_id,
            pre_paid_number_of_students,charge_for_active_students,charge_for_sms_sent,total_bill_pre_tax,taxed_amount,total_bill_post_tax,
            number_of_plan_days_left,number_of_grace_days_left,
            is_paid,is_active,is_overdue,is_on_grace,is_bill_final,
            is_deleted,date_of_commencement,date_of_expiry,date_of_grace_expiry,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $school = new school();
            $time = strtotime($dateCreated);
            $month = date("F", $time);
            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($subscriptionPlanId);
            $isPrepaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);

            $billTitle = $schoolTitle . " " . " " . $month . " " . $planTitle;
            $isPaid = 0;
            $numberOfPlanDaysLeft = $this->getNumberOfPlanDaysFromSubscriptionPlanId($subscriptionPlanId);
            $numberOfGraceDaysLeft = $this->getNumberOfGraceDaysFromSubscriptionPlanId($subscriptionPlanId);

            if ($isPrepaid > 0) {
                $isBillFinal = 1;
                $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($subscriptionPlanId);
                $chargeForActiveStudents = $prePaidNumberOfStudents * $chargePerActiveStudent;

                if ($this->getIsSmsFreeFromSubscriptionPlanId($subscriptionPlanId) > 0) {
                    $chargeForSmsSent = 0;
                } else {
                    $prePaidNumberOfSms = $this->getPrePaidNumberOfSmsFromSubscriptionPlanId($subscriptionPlanId);
                    $chargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($subscriptionPlanId);
                    $chargeForSmsSent = $chargePerSmsSent * $prePaidNumberOfSms;
                }

                $totalBillPreTax = $chargeForActiveStudents + $chargeForSmsSent;

                $taxRate = $this->getTaxRateFromSubscriptionPlanId($subscriptionPlanId);
                $taxedAmount = $taxRate * $totalBillPreTax;

                $totalBillPostTax = $totalBillPreTax + $taxedAmount;
            } else {
                $isBillFinal = 0;
                $school = new school();
                $numberOfActiveStudents = $school->getNumberOfActiveStudentsFromSchoolId($schoolId);
                $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($subscriptionPlanId);
                $chargeForActiveStudents = $numberOfActiveStudents * $chargePerActiveStudent;

                if ($this->getIsSmsFreeFromSubscriptionPlanId($subscriptionPlanId)) {
                    $chargeForSmsSent = 0;
                } else {
                    $totalNumberOfSmsSent = 0;
                    $chargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($subscriptionPlanId);
                    $chargeForSmsSent = $totalNumberOfSmsSent * $chargePerSmsSent;
                }

                $totalBillPreTax = $chargeForActiveStudents + $chargeForSmsSent;

                $taxRate = $this->getTaxRateFromSubscriptionPlanId($subscriptionPlanId);
                $taxedAmount = $taxRate * $totalBillPreTax;

                $totalBillPostTax = $totalBillPreTax + $taxedAmount;
            }

            $notificationType = 0;
            if ($this->checkIfThereAreAnyActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                $isActive = 0;
                if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                    $lastNonExpiredNonActiveBillSubscriptionId = $this->getLastNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                    $lastNonExpiredNonActiveBillDateOfExpiry = $this->getDateOfExpiryFromSubscriptionBillId($lastNonExpiredNonActiveBillSubscriptionId);
                    $dateOfCommencement = $lastNonExpiredNonActiveBillDateOfExpiry;
                    $dateOfExpiry = new DateTime($dateOfCommencement);
                    $dateOfExpiry->modify('+' . $numberOfPlanDaysLeft . ' day');
                    $dateOfExpiry = $dateOfExpiry->format('Y-m-d H:i:s.u');

                    $temp = $numberOfPlanDaysLeft + $numberOfGraceDaysLeft;
                    $dateOfGraceExpiry = new DateTime($dateOfCommencement);
                    $dateOfGraceExpiry->modify('+' . $temp . ' day');
                    $dateOfGraceExpiry = $dateOfGraceExpiry->format('Y-m-d H:i:s.u');

                    if ($isPrepaid > 0) {
                        $notificationType = 1;
                    } else {
                        $notificationType = 2;
                    }
                } else {
                    $activeSubscriptionBillId = $this->getActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                    $activeSubscriptionBillDateOfExpiry = $this->getDateOfExpiryFromSubscriptionBillId($activeSubscriptionBillId);
                    $dateOfCommencement = $activeSubscriptionBillDateOfExpiry;
                    $dateOfExpiry = new DateTime($dateOfCommencement);
                    $dateOfExpiry->modify('+' . $numberOfPlanDaysLeft . ' day');
                    $dateOfExpiry = $dateOfExpiry->format('Y-m-d H:i:s.u');

                    $temp = $numberOfPlanDaysLeft + $numberOfGraceDaysLeft;
                    $dateOfGraceExpiry = new DateTime($dateOfCommencement);
                    $dateOfGraceExpiry->modify('+' . $temp . ' day');
                    $dateOfGraceExpiry = $dateOfGraceExpiry->format('Y-m-d H:i:s.u');

                    if ($isPrepaid > 0) {
                        $notificationType = 3;
                    } else {
                        $notificationType = 4;
                    }
                }
            } else {
                if ($isPrepaid > 0) {
                    $isActive = 0; /* Do not activate .. activate after payment */
                    $dateOfCommencement = $dateCreated; // set this to date of payment
                    $dateOfExpiry = $dateCreated;
                    $dateOfGraceExpiry = $dateCreated;
                } else {
                    $isActive = 1;
                    $dateOfCommencement = $dateCreated;
                    $dateOfExpiry = new DateTime($dateOfCommencement);
                    $dateOfExpiry->modify('+' . $numberOfPlanDaysLeft . ' day');
                    $dateOfExpiry = $dateOfExpiry->format('Y-m-d H:i:s.u');

                    $temp = $numberOfPlanDaysLeft + $numberOfGraceDaysLeft;
                    $dateOfGraceExpiry = new DateTime($dateOfCommencement);
                    $dateOfGraceExpiry->modify('+' . $temp . ' day');
                    $dateOfGraceExpiry = $dateOfGraceExpiry->format('Y-m-d H:i:s.u');
                }
            }

            $isOverdue = 0;
            $isOnGrace = 0;

            $stmt->bind_param("siiidddddiiiiiiiisssss", $billTitle, $subscriptionPlanId, $subscriptionClientId,
                $prePaidNumberOfStudents, $chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax, $taxedAmount, $totalBillPostTax,
                $numberOfPlanDaysLeft, $numberOfGraceDaysLeft,
                $isPaid, $isActive, $isOverdue, $isOnGrace, $isBillFinal,
                $isDeleted, $dateOfCommencement, $dateOfExpiry, $dateOfGraceExpiry,
                $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $subscriptionBillId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($isActive > 0) {
                    $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                    if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                        $this->activateSchoolServices($schoolId, $subscriptionClientId,
                            $userAccountId);
                    }
                } else {
                    switch ($notificationType) {
                        case 0: {
                        }
                            break;

                        case 1: {
                            $this->notifyMainAndSchoolAdminOfPrePaidToBeActivatedAfterBillPayment($billTitle, $schoolId, $subscriptionPlanId,
                                $prePaidNumberOfStudents, $chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax, $taxedAmount, $totalBillPostTax,
                                $numberOfPlanDaysLeft, $numberOfGraceDaysLeft);
                        }
                            break;

                        case 2: {
                            $this->notifyMainAndSchoolAdminOfPostPaidToBeActivatedAfterCurrentBillPlanExpiresAndThatBillIsPaid($billTitle, $schoolId, $subscriptionPlanId,
                                $chargeForActiveStudents, $chargeForSmsSent,
                                $numberOfPlanDaysLeft, $numberOfGraceDaysLeft);
                        }
                            break;

                        case 3: {
                            $this->notifyMainAndSchoolAdminOfPrePaidToBeActivatedAfterBillPaymentAndThereIsActivePlanInProcess($billTitle, $schoolId, $subscriptionPlanId,
                                $prePaidNumberOfStudents, $chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax, $taxedAmount, $totalBillPostTax,
                                $numberOfPlanDaysLeft, $numberOfGraceDaysLeft);
                        }
                            break;

                        case 4: {
                            $this->notifyMainAndSchoolAdminOfPostPaidToBeActivatedAfterCurrentBillPlanExpires($billTitle, $schoolId, $subscriptionPlanId,
                                $chargeForActiveStudents, $chargeForSmsSent,
                                $numberOfPlanDaysLeft, $numberOfGraceDaysLeft);
                        }
                            break;
                    }
                }

                $this->setResetCheckSubscriptionUserCounter();

                return true;
            } else {
                //echo "Reached bill creation error".$stmt->error."\r\n";
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateSubscriptionBill($subscriptionBillId, $prePaidNumberOfStudents, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_deleted = ?,pre_paid_number_of_students = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("iisi", $isDeleted, $prePaidNumberOfStudents, $dateModified, $subscriptionBillId);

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

    public function getEmployeeReviewShowFromSubscriptionId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_review_show_scores FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeReviewShowScores);
                $stmt->fetch();
                $stmt->close();
                return $employeeReviewShowScores;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_clients SET running_subscription_bill_id = ?,date_modified = ? 
            WHERE subscription_clients.subscription_client_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $subscriptionBillId, $dateModified, $subscriptionClientId);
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

    private function checkIfThereAreAnyActiveBillsFromSubscriptionClientId($subscriptionClientId)
    {
        $isActive = 1;
        try {
            $stmt = $this->con->prepare("SELECT subscription_bill_id FROM subscription_bills WHERE subscription_client_id = ? AND 
            is_active = ?;");
            $stmt->bind_param("ii", $subscriptionClientId, $isActive);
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

    private function getActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $isActive = 1;
            $stmt = $this->con->prepare("SELECT subscription_bill_id FROM subscription_bills WHERE subscription_client_id = ? AND 
            is_active = ?;");
            $stmt->bind_param("ii", $subscriptionClientId, $isActive);
            if ($stmt->execute()) {
                $stmt->bind_result($subscriptionBillId);
                $stmt->fetch();
                $stmt->close();
                return $subscriptionBillId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)
    {
        $isActive = 0;
        try {
            $stmt = $this->con->prepare("SELECT subscription_bill_id FROM subscription_bills WHERE subscription_client_id = ? AND 
            is_active = ?;");
            $stmt->bind_param("ii", $subscriptionClientId, $isActive);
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

    private function getLastNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $isActive = 0;
            $queryListOfSubscriptionBills = "SELECT subscription_bill_id FROM subscription_bills WHERE is_active = $isActive and subscription_client_id = $subscriptionClientId
            ORDER BY date_of_expiry DESC;";
            $iterator = 0;
            $subscriptionBillId = 0;
            $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
                if ($iterator == 0) {
                    $subscriptionBillId = $row['subscription_bill_id'];
                }
                $iterator++;
            }
            return $subscriptionBillId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $isActive = 0;
            $queryListOfSubscriptionBills = "SELECT subscription_bill_id FROM subscription_bills WHERE is_active = $isActive and subscription_client_id = $subscriptionClientId
            ORDER BY date_of_expiry DESC;";
            $iterator = 0;
            $subscriptionBillId = 0;
            $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
                if ($iterator == 0) {
                    $subscriptionBillId = $row['subscription_bill_id'];
                }
                $iterator++;
            }
            return $subscriptionBillId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_prepaid FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPlan);
                $stmt->fetch();
                $stmt->close();
                return $isPlan;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getTaxTitleFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_title FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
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

    private function getTaxRateFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT tax_rate FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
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

    private function getNumberOfPlanDaysFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_days FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfDays);
                $stmt->fetch();
                $stmt->close();
                return $numberOfDays;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfGraceDaysFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_grace_days FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfGraceDays);
                $stmt->fetch();
                $stmt->close();
                return $numberOfGraceDays;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsActiveFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_active FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($isActive);
                $stmt->fetch();
                $stmt->close();
                return $isActive;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addToSubscriptionFirebaseNotificationCounter($notificationPrimaryId, $schoolId,
                                                                 $userPrimeId, $userAccountId, $userSubAccountType, $notificationText)
    {
        try {
            $user = new user();
            $subscriptionClientId = $this->getSubscriptionClientIdFromSchoolId($schoolId);
            $stmt = $this->con->prepare("INSERT INTO subscription_firebase_notification_counter (notifications_primary_id,
                subscription_client_id, user_prime_id, user_account_id, user_sub_account_type,
                notification_text, date_created) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiisss", $notificationPrimaryId, $subscriptionClientId, $userPrimeId, $userAccountId, $userSubAccountType, $notificationText, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $stmt->close();
                $runningSubscriptionBillId = $this->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
                $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                switch ($userAccountType) {
                    case "student": {
                        $this->addToNumberFirebaseNotificationSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "guardian": {
                        $this->addToNumberFirebaseNotificationSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "teacher": {
                        $this->addToNumberFirebaseNotificationSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "staff": {
                        $this->addToNumberFirebaseNotificationSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "principal": {
                        $this->addToNumberFirebaseNotificationSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "exstudent": {
                        $this->addToNumberFirebaseNotificationSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "guest": {
                        /* Do nothing */
                    }
                        break;

                    case "schooladmin": {
                        $this->addToNumberFirebaseNotificationSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "trustee": {
                        $this->addToNumberFirebaseNotificationSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "main": {
                        /* Do nothing */
                    }
                        break;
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

    public function getSubscriptionClientIdFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_client_id FROM subscription_clients WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($clientId);
                $stmt->fetch();
                $stmt->close();
                return $clientId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addUserToSubscriptionIndividualUserCounter($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $subscriptionClientId = $this->getSubscriptionClientIdFromSchoolId($schoolId);
            $stmt = $this->con->prepare("INSERT INTO subscription_individual_user_counter (subscription_client_id, user_prime_id, user_account_id,user_account_type,
                date_created) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiss", $subscriptionClientId, $userPrimeId, $userAccountId, $userAccountType, $dateCreated);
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

    public function addToSubscriptionSmsCounter($notificationPrimaryId, $schoolId,
                                                $userPrimeId, $userAccountId, $userSubAccountType, $smsText)
    {
        try {
            $user = new user();
            $subscriptionClientId = $this->getSubscriptionClientIdFromSchoolId($schoolId);
            $stmt = $this->con->prepare("INSERT INTO subscription_sms_counter (notifications_primary_id,subscription_client_id, user_prime_id, user_account_id,user_sub_account_type,
                sms_text,date_created) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiisss", $notificationPrimaryId, $subscriptionClientId, $userPrimeId, $userAccountId, $userSubAccountType, $smsText, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $stmt->close();
                $runningSubscriptionBillId = $this->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
                $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                switch ($userAccountType) {
                    case "student": {
                        $this->addToNumberOfSmsSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "guardian": {
                        $this->addToNumberOfSmsSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "teacher": {
                        $this->addToNumberOfSmsSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "staff": {
                        $this->addToNumberOfSmsSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "principal": {
                        $this->addToNumberOfSmsSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "exstudent": {
                        $this->addToNumberOfSmsSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "guest": {
                        /* Do nothing */
                    }
                        break;

                    case "schooladmin": {
                        $this->addToNumberOfSmsSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "trustee": {
                        $this->addToNumberOfSmsSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "main": {
                        /* Do nothing */
                    }
                        break;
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

    public function addToSizeOfFirebaseStorage($schoolId, $sizeOfFirebaseStorage, $userSubAccountType, $userId)
    {
        try {
            $user = new user();
            //$subscription = new subscription();

            $user->addToStorageSizeFromUserId($sizeOfFirebaseStorage, $userId);

            $subscriptionClientId = $this->getSubscriptionClientIdFromSchoolId($schoolId);
            $runningSubscriptionBillId = $this->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
            $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch ($userAccountType) {
                case "student": {
                    $this->addToSizeOfFirebaseStorageStudentsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "guardian": {
                    $this->addToSizeOfFirebaseStorageGuardiansFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "teacher": {
                    $this->addToSizeOfFirebaseStorageTeachersFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "staff": {
                    $this->addToSizeOfFirebaseStorageStaffFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "principal": {
                    $this->addToSizeOfFirebaseStoragePrincipalsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "exstudent": {
                    $this->addToSizeOfFirebaseStorageExStudentsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "guest": {
                    /* Do nothing */
                }
                    break;

                case "schooladmin": {
                    $this->addToSizeOfFirebaseStorageSchoolAdminsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "trustee": {
                    $this->addToSizeOfFirebaseStorageTrusteesFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId);
                }
                    break;

                case "main": {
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

    public function addToSizeOfApiCalls($schoolId, $sizeOfApiCalls, $userSubAccountType, $userId)
    {
        try {
            $user = new user();
            $user->addToApiSizeFromUserId($sizeOfApiCalls, $userId);

            if ($schoolId == 0) {
                /*Do nothing*/
            } else {
                $subscriptionClientId = $this->getSubscriptionClientIdFromSchoolId($schoolId);
                $runningSubscriptionBillId = $this->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
                $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                switch ($userAccountType) {
                    case "student": {
                        $this->addToSizeOfApiCallsStudentsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "guardian": {
                        $this->addToSizeOfApiCallsGuardiansFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "teacher": {
                        $this->addToSizeOfApiCallsTeachersFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "staff": {
                        $this->addToSizeOfApiCallsStaffFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "principal": {
                        $this->addToSizeOfApiCallsPrincipalsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "exstudent": {
                        $this->addToSizeOfApiCallsExStudentsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "guest": {
                        /* Do nothing */
                    }
                        break;

                    case "schooladmin": {
                        $this->addToSizeOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "trustee": {
                        $this->addToSizeOfApiCallsTrusteesFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId);
                    }
                        break;

                    case "main": {
                        /* Do nothing */
                    }
                        break;
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId)
    {
        try {
            $user = new user();
            $user->addToApiCallsFromUserId($userId);

            if ($schoolId == 0) {
                /* Do nothing */
            } else {
                $subscriptionClientId = $this->getSubscriptionClientIdFromSchoolId($schoolId);
                $runningSubscriptionBillId = $this->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
                $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                switch ($userAccountType) {
                    case "student": {
                        $this->addToNumberOfApiCallsStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "guardian": {
                        $this->addToNumberOfApiCallsGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "teacher": {
                        $this->addToNumberOfApiCallsTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "staff": {
                        $this->addToNumberOfApiCallsStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "principal": {
                        $this->addToNumberOfApiCallsPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "exstudent": {
                        $this->addToNumberOfApiCallsExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "guest": {
                        /* Do nothing */
                    }
                        break;

                    case "schooladmin": {
                        $this->addToNumberOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "trustee": {
                        $this->addToNumberOfApiCallsTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    }
                        break;

                    case "main": {
                        /* Do nothing */
                    }
                        break;
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setResetCheckSubscriptionUserCounter()
    {
        try {
            $subscription = new subscription();
            $isActive = 1;
            $queryListOfSubscriptionClients = "SELECT subscription_client_id, school_id, running_subscription_bill_id FROM subscription_clients 
            WHERE is_active = $isActive ORDER BY date_created DESC;";
            $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionClients);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
                //echo "reached here "."\r\n";
                $subscriptionClientId = $row['subscription_client_id'];
                $schoolId = $row['school_id'];
                $subscriptionBillId = $row['running_subscription_bill_id'];

                $numberOfStudents = $subscription->getTotalNumberOfStudentsFromPrimeSchoolId($schoolId);
                $numberOfExStudents = $subscription->getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId);
                $numberOfTeachers = $subscription->getTotalNumberOfTeachersFromPrimeSchoolId($schoolId);
                $numberOfStaff = $subscription->getTotalNumberOfStaffFromPrimeSchoolId($schoolId);
                $numberOfPrincipals = $subscription->getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId);
                $numberOfTrustees = $subscription->getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId);
                $numberOfSchoolAdmins = $subscription->getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId);
                $numberOfGuardians = $subscription->getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId);

                $numberOfActiveStudents = $subscription->getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId);
                $numberOfActiveExStudents = $subscription->getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId);
                $numberOfActiveTeachers = $subscription->getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId);
                $numberOfActiveStaff = $subscription->getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId);
                $numberOfActivePrincipals = $subscription->getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId);
                $numberOfActiveTrustees = $subscription->getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId);
                $numberOfActiveSchoolAdmins = $subscription->getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
                $numberOfActiveGuardians = $subscription->getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId);

                if ($subscription->checkIfSubscriptionClientIdAndSubscriptionBillIdExistsInSubscriptionUsersCounter($subscriptionClientId, $subscriptionBillId)) {
                    //echo "reached here checkIfSubscriptionClientIdAndSubscriptionBillIdExistsInSubscriptionUsersCounter true"."\r\n";
                    $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionClientIdAndSubscriptionBillId($subscriptionClientId, $subscriptionBillId);
                    //echo "reached here 1 subscriptionUsersCounterId is ".$subscriptionUsersCounterId."\r\n";

                    $currentNumberOfStudents = $subscription->getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfExStudents = $subscription->getNumberOfExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfTeachers = $subscription->getNumberOfTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfStaff = $subscription->getNumberOfStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfPrincipals = $subscription->getNumberOfPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfTrustees = $subscription->getNumberOfTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfSchoolAdmins = $subscription->getNumberOfSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfGuardians = $subscription->getNumberOfGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $currentNumberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActiveExStudents = $subscription->getNumberOfActiveExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActiveTeachers = $subscription->getNumberOfActiveTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActiveStaff = $subscription->getNumberOfActiveStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActivePrincipals = $subscription->getNumberOfActivePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActiveTrustees = $subscription->getNumberOfActiveTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActiveSchoolAdmins = $subscription->getNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $currentNumberOfActiveGuardians = $subscription->getNumberOfActiveGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $subscription->createUpdateSubscriptionIndividualUserCounterEntry($subscriptionClientId, $subscriptionUsersCounterId, $schoolId);

                    if ($numberOfStudents > $currentNumberOfStudents) {
                        $subscription->setNumberOfStudentsFromSubscriptionUsersCounterId($numberOfStudents, $subscriptionUsersCounterId);
                    }

                    if ($numberOfExStudents > $currentNumberOfExStudents) {
                        $subscription->setNumberOfExStudentsFromSubscriptionUsersCounterId($numberOfExStudents, $subscriptionUsersCounterId);
                    }

                    if ($numberOfTeachers > $currentNumberOfTeachers) {
                        $subscription->setNumberOfTeachersFromSubscriptionUsersCounterId($numberOfTeachers, $subscriptionUsersCounterId);
                    }

                    if ($numberOfStaff > $currentNumberOfStaff) {
                        $subscription->setNumberOfStaffFromSubscriptionUsersCounterId($numberOfStaff, $subscriptionUsersCounterId);
                    }

                    if ($numberOfPrincipals > $currentNumberOfPrincipals) {
                        $subscription->setNumberOfPrincipalsFromSubscriptionUsersCounterId($numberOfPrincipals, $subscriptionUsersCounterId);
                    }

                    if ($numberOfTrustees > $currentNumberOfTrustees) {
                        $subscription->setNumberOfTrusteesFromSubscriptionUsersCounterId($numberOfTrustees, $subscriptionUsersCounterId);
                    }

                    if ($numberOfSchoolAdmins > $currentNumberOfSchoolAdmins) {
                        $subscription->setNumberOfSchoolAdminsFromSubscriptionUsersCounterId($numberOfSchoolAdmins, $subscriptionUsersCounterId);
                    }

                    if ($numberOfGuardians > $currentNumberOfGuardians) {
                        $subscription->setNumberOfGuardiansFromSubscriptionUsersCounterId($numberOfGuardians, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveStudents > $currentNumberOfActiveStudents) {
                        $subscription->setNumberOfActiveStudentsFromSubscriptionUsersCounterId($numberOfActiveStudents, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveExStudents > $currentNumberOfActiveExStudents) {
                        $subscription->setNumberOfActiveExStudentsFromSubscriptionUsersCounterId($numberOfActiveExStudents, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveTeachers > $currentNumberOfActiveTeachers) {
                        $subscription->setNumberOfActiveTeachersFromSubscriptionUsersCounterId($numberOfActiveTeachers, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveStaff > $currentNumberOfActiveStaff) {
                        $subscription->setNumberOfActiveStaffFromSubscriptionUsersCounterId($numberOfActiveStaff, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActivePrincipals > $currentNumberOfActivePrincipals) {
                        $subscription->setNumberOfActivePrincipalsFromSubscriptionUsersCounterId($numberOfActivePrincipals, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveTrustees > $currentNumberOfActiveTrustees) {
                        $subscription->setNumberOfActiveTrusteesFromSubscriptionUsersCounterId($numberOfActiveTrustees, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveSchoolAdmins > $currentNumberOfActiveSchoolAdmins) {
                        $subscription->setNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($numberOfActiveSchoolAdmins, $subscriptionUsersCounterId);
                    }

                    if ($numberOfActiveGuardians > $currentNumberOfActiveGuardians) {
                        $subscription->setNumberOfActiveGuardiansFromSubscriptionUsersCounterId($numberOfActiveGuardians, $subscriptionUsersCounterId);
                    }
                } else {
                    //echo "reached here checkIfSubscriptionClientIdAndSubscriptionBillIdExistsInSubscriptionUsersCounter false"."\r\n";

                    $subscription->createSubscriptionUserCounterEntryFromDetails($schoolId, $subscriptionClientId, $subscriptionBillId,
                        $numberOfStudents, $numberOfExStudents, $numberOfTeachers, $numberOfStaff,
                        $numberOfPrincipals, $numberOfTrustees, $numberOfSchoolAdmins, $numberOfGuardians,
                        $numberOfActiveStudents, $numberOfActiveExStudents, $numberOfActiveTeachers, $numberOfActiveStaff,
                        $numberOfActivePrincipals, $numberOfActiveTrustees, $numberOfActiveSchoolAdmins, $numberOfActiveGuardians);
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private function checkIfSubscriptionClientIdAndSubscriptionBillIdExistsInSubscriptionUsersCounter($clientId, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_users_counter_id FROM subscription_users_counter WHERE subscription_client_id = ? AND 
            subscription_bill_id = ?;");
            $stmt->bind_param("ii", $clientId, $subscriptionBillId);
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

    public function getSubscriptionUsersCounterIdFromSubscriptionClientIdAndSubscriptionBillId($clientId, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_users_counter_id FROM subscription_users_counter WHERE subscription_client_id = ? AND 
            subscription_bill_id = ? LIMIT 1;");
            $stmt->bind_param("ii", $clientId, $subscriptionBillId);
            if ($stmt->execute()) {
                //$stmt->bind_result($subscriptionUsersCounterId);
                $subscriptionUsersCounterId = $stmt->get_result()->fetch_object()->subscription_users_counter_id;
                $stmt->close();
                return $subscriptionUsersCounterId;
            } else {
                //echo "reached here getSubscriptionUsersCounterIdFromSubscriptionClientIdAndSubscriptionBillId error ".$stmt->error."\r\n";
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ? LIMIT 1;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                //$stmt->bind_result($numberOfStudents);
                $numberOfStudents = $stmt->get_result()->fetch_object()->number_of_students;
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

    private function getNumberOfExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_ex_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfExStudents);
                $stmt->fetch();
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_teachers FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfTeachers);
                $stmt->fetch();
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_staff FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfStaff);
                $stmt->fetch();
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_principals FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfPrincipals);
                $stmt->fetch();
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_trustees FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfTrustees);
                $stmt->fetch();
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDateActivatedFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_activated FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateActivated);
                $stmt->fetch();
                $stmt->close();
                return $dateActivated;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_school_admins FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSchoolAdmins);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_guardians FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfGuardians);
                $stmt->fetch();
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_students FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveStudents);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_ex_students FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveExStudents);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_teachers FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveTeachers);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_staff FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveStaff);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActivePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_principals FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActivePrincipals);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActivePrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_trustees FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveTrustees);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_school_admins FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveSchoolAdmins);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfActiveGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_active_guardians FROM subscription_users_counter WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfActiveGuardians);
                $stmt->fetch();
                $stmt->close();
                return $numberOfActiveGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setNumberOfStudentsFromSubscriptionUsersCounterId($numberOfStudents, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_students = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfStudents, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfExStudentsFromSubscriptionUsersCounterId($numberOfExStudents, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_ex_students = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfExStudents, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfTeachersFromSubscriptionUsersCounterId($numberOfTeachers, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_teachers = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfTeachers, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfStaffFromSubscriptionUsersCounterId($numberOfStaff, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_staff = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfStaff, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfPrincipalsFromSubscriptionUsersCounterId($numberOfPrincipals, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_principals = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfPrincipals, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfTrusteesFromSubscriptionUsersCounterId($numberOfTrustees, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_trustees = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfTrustees, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfSchoolAdminsFromSubscriptionUsersCounterId($numberOfSchoolAdmins, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_school_admins = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfSchoolAdmins, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfGuardiansFromSubscriptionUsersCounterId($numberOfGuardians, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_guardians = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfGuardians, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveStudentsFromSubscriptionUsersCounterId($numberOfActiveStudents, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_students = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveStudents, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveExStudentsFromSubscriptionUsersCounterId($numberOfActiveExStudents, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_ex_students = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveExStudents, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveTeachersFromSubscriptionUsersCounterId($numberOfActiveTeachers, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_teachers = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveTeachers, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveStaffFromSubscriptionUsersCounterId($numberOfActiveStaff, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_staff = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveStaff, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActivePrincipalsFromSubscriptionUsersCounterId($numberOfActivePrincipals, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_principals = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActivePrincipals, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveTrusteesFromSubscriptionUsersCounterId($numberOfActiveTrustees, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_trustees = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveTrustees, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($numberOfActiveSchoolAdmins, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_school_admins = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveSchoolAdmins, $dateModified, $subscriptionUsersCounterId);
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

    private function setNumberOfActiveGuardiansFromSubscriptionUsersCounterId($numberOfActiveGuardians, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_active_guardians = ?,date_modified = ? 
            WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfActiveGuardians, $dateModified, $subscriptionUsersCounterId);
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

    public function createSubscriptionUserCounterEntryFromDetails($schoolId, $subscriptionClientId, $subscriptionBillId,
                                                                   $numberOfStudents, $numberOfExStudents, $numberOfTeachers,
                                                                   $numberOfStaff, $numberOfPrincipals, $numberOfTrustees,
                                                                   $numberOfSchoolAdmins, $numberOfGuardians,
                                                                   $numberOfActiveStudents, $numberOfActiveExStudents, $numberOfActiveTeachers,
                                                                   $numberOfActiveStaff, $numberOfActivePrincipals, $numberOfActiveTrustees,
                                                                   $numberOfActiveSchoolAdmins, $numberOfActiveGuardians)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subscription_users_counter (subscription_client_id, subscription_bill_id,
            number_of_students, number_of_ex_students, number_of_teachers, number_of_staff,
            number_of_principals, number_of_trustees, number_of_school_admins, number_of_guardians,
            number_of_active_students, number_of_active_ex_students, number_of_active_teachers, number_of_active_staff,
            number_of_active_principals, number_of_active_trustees, number_of_active_school_admins, number_of_active_guardians,
            date_created, date_modified ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $dateCreated = getServerTimeComplete();

            $schoolId = (int) $schoolId;
            $subscriptionClientId = (int) $subscriptionClientId;
            $subscriptionBillId = (int) $subscriptionBillId;

            $stmt->bind_param("iiiiiiiiiiiiiiiiiiss", $subscriptionClientId, $subscriptionBillId,
                $numberOfStudents, $numberOfExStudents, $numberOfTeachers, $numberOfStaff,
                $numberOfPrincipals, $numberOfTrustees, $numberOfSchoolAdmins, $numberOfGuardians,
                $numberOfActiveStudents, $numberOfActiveExStudents, $numberOfActiveTeachers, $numberOfActiveStaff,
                $numberOfActivePrincipals, $numberOfActiveTrustees, $numberOfActiveSchoolAdmins, $numberOfActiveGuardians,
                $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
                $subscriptionUsersCounterId = mysqli_insert_id($this->con);
                $this->createUpdateSubscriptionIndividualUserCounterEntry($subscriptionClientId, $subscriptionUsersCounterId, $schoolId);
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

    public function subscriptionClientRunningBillManager()
    {
        //echo "reached subscriptionClientRunningBillManager";
        /* Runs 5 mins */
        $userAccountId = 1;
        $isActive = 1;
        $queryListOfSubscriptionClients = "SELECT subscription_client_id, running_subscription_bill_id 
        FROM subscription_clients WHERE is_active = $isActive ORDER BY date_created DESC;";
        $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionClients);
        while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
            $subscriptionClientId = $row['subscription_client_id'];
            $subscriptionBillId = $row['running_subscription_bill_id'];
            $isBillActive = $this->getIsActiveFromSubscriptionBillId($subscriptionBillId);

            //echo "reached isBillActive ".$isBillActive;
            switch ($isBillActive) {
                case 0: {
                    //echo "reached 0";
                    /* Qed */
                    if ($this->checkIfThereAreAnyActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                        $activeSubscriptionBillId = $this->getActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                        $this->setRunningSubscriptionBillIdFromSubscriptionClientId($activeSubscriptionBillId, $subscriptionClientId);
                        //echo "reached checkIfThereAreAnyActiveBillsFromSubscriptionClientId true";
                    } else {
                        if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                            $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                            $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                            $serverTimeComplete = getServerTimeComplete();
                            $serverTime = strtotime($serverTimeComplete);
                            $commencementTime = strtotime($dateOfCommencement);
                            if ($serverTime > $commencementTime) {
                                $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                if ($isPrePaid > 0) {
                                    $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                        if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                            $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                            $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                            $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                $userAccountId);
                                            $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                        }
                                    } else {
                                        /*Do nothing*/
                                    }
                                } else {
                                    /* Post Paid */
                                    if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                        $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                        $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                            $userAccountId);
                                        $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                    }
                                }
                            }
                        }
                    }
                }
                    break;

                case 1: {
                    /* Is Active */
                    $serverTimeComplete = getServerTimeComplete();
                    $serverTime = strtotime($serverTimeComplete);
                    $dateOfBillExpiry = $this->getDateOfExpiryFromSubscriptionBillId($subscriptionBillId);
                    $dateOfBillExpiryStartToTime = strtotime($dateOfBillExpiry);
                    $isBillOnGrace = $this->getIsOnGraceFromSubscriptionBillId($subscriptionBillId);

                    if ($serverTime > $dateOfBillExpiryStartToTime) {
                        /* Bill has expired */
                        if ($this->setIsActiveFromSubscriptionBillId(2, $subscriptionBillId)) {
                            /*Finalize the bill */
                            if ($this->getIsBillFinalFromSubscriptionBillId($subscriptionBillId) > 0) {
                                /* Do nothing */
                            } else {
                                $currentBillSubscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($subscriptionBillId);
                                $currentPlanIsPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($currentBillSubscriptionPlanId);
                                if ($currentPlanIsPrePaid > 0) {
                                    /* Should already be final .. set it final */
                                    $this->setIsBillFinalFromSubscriptionBillId(1, $subscriptionBillId);
                                } else {
                                    $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($subscriptionBillId);

                                    $numberOfActiveStudents = $this->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                                    $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($currentBillSubscriptionPlanId);
                                    $chargeForActiveStudents = $numberOfActiveStudents * $chargePerActiveStudent;

                                    $totalNumberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                                    if ($this->getIsSmsFreeFromSubscriptionPlanId($currentBillSubscriptionPlanId)) {
                                        $chargeForSmsSent = 0;
                                    } else {
                                        $chargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($currentBillSubscriptionPlanId);
                                        $chargeForSmsSent = $totalNumberOfSmsSent * $chargePerSmsSent;
                                    }

                                    $totalBillPreTax = $chargeForActiveStudents + $chargeForSmsSent;

                                    $taxRate = $this->getTaxRateFromSubscriptionPlanId($currentBillSubscriptionPlanId);
                                    $taxedAmount = $taxRate * $totalBillPreTax;

                                    $totalBillPostTax = $totalBillPreTax + $taxedAmount;

                                    $this->setChargeForActiveStudentsFromSubscriptionBillId($chargeForActiveStudents, $subscriptionBillId);
                                    $this->setChargeForSmsSentFromSubscriptionBillId($chargeForSmsSent, $subscriptionBillId);
                                    $this->setTotalBillPreTaxFromSubscriptionBillId($totalBillPreTax, $subscriptionBillId);
                                    $this->setTaxedAmountFromSubscriptionBillId($taxedAmount, $subscriptionBillId);
                                    $this->setTotalBillPostTaxFromSubscriptionBillId($totalBillPostTax, $subscriptionBillId);
                                    if ($this->setIsBillFinalFromSubscriptionBillId(1, $subscriptionBillId)) {
                                        $this->notifyMainAndSchoolAdminOfFinalPostPaidBill($chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax,
                                            $taxedAmount, $totalBillPostTax, $subscriptionBillId,
                                            $numberOfActiveStudents, $chargePerActiveStudent, $totalNumberOfSmsSent, $taxRate);
                                    }
                                }
                            }


                            if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                                $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                                $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                $serverTimeComplete = getServerTimeComplete();
                                $serverTime = strtotime($serverTimeComplete);
                                $commencementTime = strtotime($dateOfCommencement);
                                if ($serverTime > $commencementTime) {
                                    $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                    if ($isPrePaid > 0) {
                                        $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                        if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                            if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                                $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                                $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                                $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                                $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                    $userAccountId);
                                                $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                                if ($isBillOnGrace > 0) {
                                                    $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                                }
                                            }
                                        } else {
                                            /*Do nothing*/
                                        }
                                    } else {
                                        /* Post Paid */
                                        if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                            $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                            $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                            $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                $userAccountId);
                                            $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                            if ($isBillOnGrace > 0) {
                                                $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                            }
                                        }
                                    }
                                }
                            } else {
                                /* Start Grace Period */
                                if ($isBillOnGrace > 0) {
                                    $dateOfGraceExpiry = $this->getDateOfGraceExpiryFromSubscriptionBillId($subscriptionBillId);
                                    $serverTimeComplete = getServerTimeComplete();
                                    $serverTime = strtotime($serverTimeComplete);
                                    $dateOfGraceExpiryStartToTime = strtotime($dateOfGraceExpiry);
                                    if ($serverTime > $dateOfGraceExpiryStartToTime) {
                                        if ($this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId)) {
                                            $isPaid = $this->getIsPaidFromSubscriptionBillId($subscriptionBillId);
                                            $isOverDue = $this->getIsOverDueFromSubscriptionBillId($subscriptionBillId);
                                            if ($isPaid > 0) {
                                                if ($isOverDue > 0) {
                                                    $this->setIsOverDueFromManageSubscriptionBillId(0, $subscriptionBillId);
                                                }
                                            } else {
                                                if ($isOverDue > 0) {
                                                    /* Do nothing */
                                                } else {
                                                    if ($this->setIsOverDueFromManageSubscriptionBillId(1, $subscriptionBillId)) {
                                                        $this->notifyMainAndSchoolAdminOfGracePeriodOver($subscriptionClientId);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if ($this->setIsOnGraceFromSubscriptionBillId(1, $subscriptionBillId)) {
                                        $numberOfGraceDaysLeft = $this->getNumberOfGraceDaysLeftFromSubscriptionBillId($subscriptionBillId);
                                        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                        $this->notifyMainAndSchoolAdminOfGracePeriodCommencement($subscriptionClientId, $billTitle,
                                            $numberOfGraceDaysLeft);
                                    }
                                }
                            }
                        }
                    }
                }
                    break;

                case 2: {
                    /* Is expired */
                    $isBillOverDue = $this->getIsOverDueFromSubscriptionBillId($subscriptionBillId);
                    $isBillOnGrace = $this->getIsOnGraceFromSubscriptionBillId($subscriptionBillId);
                    if ($isBillOverDue > 0) {
                        $isPaid = $this->getIsPaidFromSubscriptionBillId($subscriptionBillId);
                        if ($isPaid > 0) {
                            if ($this->setIsOverDueFromManageSubscriptionBillId(0, $subscriptionBillId)) {
                                if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                                    $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                                    $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    $serverTimeComplete = getServerTimeComplete();
                                    $serverTime = strtotime($serverTimeComplete);
                                    $commencementTime = strtotime($dateOfCommencement);
                                    if ($serverTime > $commencementTime) {
                                        $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                        $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                        if ($isPrePaid > 0) {
                                            $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                            if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                                if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                                    $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                                    $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                                    $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                                    $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                        $userAccountId);
                                                    $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                                    if ($isBillOnGrace > 0) {
                                                        $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                                    }
                                                }
                                            } else {
                                                /*Do nothing*/
                                            }
                                        } else {
                                            /* Post Paid */
                                            if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                                $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                                $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                                $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                                $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                    $userAccountId);
                                                $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                                if ($isBillOnGrace > 0) {
                                                    $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    /* Do nothing */
                                }
                            }
                        }
                    } else {
                        if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                            $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                            $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                            $serverTimeComplete = getServerTimeComplete();
                            $serverTime = strtotime($serverTimeComplete);
                            $commencementTime = strtotime($dateOfCommencement);
                            if ($serverTime > $commencementTime) {
                                $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                if ($isPrePaid > 0) {
                                    $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                        if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                            $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                            $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                            $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                $userAccountId);
                                            $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                            if ($isBillOnGrace > 0) {
                                                $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                            }
                                        }
                                    } else {
                                        /*Do nothing*/
                                    }
                                } else {
                                    /* Post Paid */
                                    if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                        $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                        $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                            $userAccountId);
                                        $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                        if ($isBillOnGrace > 0) {
                                            $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                        }
                                    }
                                }
                            }
                        } else {
                            /* Start Grace Period */
                            if ($isBillOnGrace > 0) {
                                $dateOfGraceExpiry = $this->getDateOfGraceExpiryFromSubscriptionBillId($subscriptionBillId);
                                $serverTimeComplete = getServerTimeComplete();
                                $serverTime = strtotime($serverTimeComplete);
                                $dateOfGraceExpiryStartToTime = strtotime($dateOfGraceExpiry);
                                if ($serverTime > $dateOfGraceExpiryStartToTime) {
                                    if ($this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId)) {
                                        $isPaid = $this->getIsPaidFromSubscriptionBillId($subscriptionBillId);
                                        $isOverDue = $this->getIsOverDueFromSubscriptionBillId($subscriptionBillId);
                                        if ($isPaid > 0) {
                                            if ($isOverDue > 0) {
                                                $this->setIsOverDueFromManageSubscriptionBillId(0, $subscriptionBillId);
                                            }
                                        } else {
                                            if ($isOverDue > 0) {
                                                /* Do nothing */
                                            } else {
                                                if ($this->setIsOverDueFromManageSubscriptionBillId(1, $subscriptionBillId)) {
                                                    $this->notifyMainAndSchoolAdminOfGracePeriodOver($subscriptionClientId);
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                if ($this->setIsOnGraceFromSubscriptionBillId(1, $subscriptionBillId)) {
                                    $numberOfGraceDaysLeft = $this->getNumberOfGraceDaysLeftFromSubscriptionBillId($subscriptionBillId);
                                    $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                    $this->notifyMainAndSchoolAdminOfGracePeriodCommencement($subscriptionClientId, $billTitle,
                                        $numberOfGraceDaysLeft);

                                    /*Finalize the bill */
                                    if ($this->getIsBillFinalFromSubscriptionBillId($subscriptionBillId) > 0) {
                                        /* Do nothing */
                                    } else {
                                        $currentBillSubscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($subscriptionBillId);
                                        $currentPlanIsPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($currentBillSubscriptionPlanId);
                                        if ($currentPlanIsPrePaid > 0) {
                                            /* Should already be final .. set it final */
                                            $this->setIsBillFinalFromSubscriptionBillId(1, $subscriptionBillId);
                                        } else {
                                            $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($subscriptionBillId);

                                            $numberOfActiveStudents = $this->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                                            $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($currentBillSubscriptionPlanId);
                                            $chargeForActiveStudents = $numberOfActiveStudents * $chargePerActiveStudent;

                                            $totalNumberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                                            if ($this->getIsSmsFreeFromSubscriptionPlanId($currentBillSubscriptionPlanId)) {
                                                $chargeForSmsSent = 0;

                                            } else {
                                                $chargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($currentBillSubscriptionPlanId);
                                                $chargeForSmsSent = $totalNumberOfSmsSent * $chargePerSmsSent;
                                            }

                                            $totalBillPreTax = $chargeForActiveStudents + $chargeForSmsSent;

                                            $taxRate = $this->getTaxRateFromSubscriptionPlanId($currentBillSubscriptionPlanId);
                                            $taxedAmount = $taxRate * $totalBillPreTax;

                                            $totalBillPostTax = $totalBillPreTax + $taxedAmount;

                                            $this->setChargeForActiveStudentsFromSubscriptionBillId($chargeForActiveStudents, $subscriptionBillId);
                                            $this->setChargeForSmsSentFromSubscriptionBillId($chargeForSmsSent, $subscriptionBillId);
                                            $this->setTotalBillPreTaxFromSubscriptionBillId($totalBillPreTax, $subscriptionBillId);
                                            $this->setTaxedAmountFromSubscriptionBillId($taxedAmount, $subscriptionBillId);
                                            $this->setTotalBillPostTaxFromSubscriptionBillId($totalBillPostTax, $subscriptionBillId);
                                            if ($this->setIsBillFinalFromSubscriptionBillId(1, $subscriptionBillId)) {
                                                $this->notifyMainAndSchoolAdminOfFinalPostPaidBill($chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax,
                                                    $taxedAmount, $totalBillPostTax, $subscriptionBillId,
                                                    $numberOfActiveStudents, $chargePerActiveStudent, $totalNumberOfSmsSent, $taxRate);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                    break;
            }
        }
    }

    public function subscriptionClientRunningBillManagerWithSubscriptionClientId($subscriptionClientId, $userAccountId)
    {
        $queryListOfSubscriptionClients = "SELECT running_subscription_bill_id FROM subscription_clients WHERE subscription_client_id = $subscriptionClientId
            ORDER BY date_created DESC;";
        $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionClients);
        while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
            $subscriptionBillId = $row['running_subscription_bill_id'];
            $isBillActive = $this->getIsActiveFromSubscriptionBillId($subscriptionBillId);

            switch ($isBillActive) {
                case 0: {
                    /* Qed */
                    if ($this->checkIfThereAreAnyActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                        $activeSubscriptionBillId = $this->getActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                        $this->setRunningSubscriptionBillIdFromSubscriptionClientId($activeSubscriptionBillId, $subscriptionClientId);
                    } else {
                        if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                            $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                            $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                            $serverTimeComplete = getServerTimeComplete();
                            $serverTime = strtotime($serverTimeComplete);
                            $commencementTime = strtotime($dateOfCommencement);
                            if ($serverTime > $commencementTime) {
                                $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                if ($isPrePaid > 0) {
                                    $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                        if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                            $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                            $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                            $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                $userAccountId);
                                            $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                        }
                                    } else {
                                        /*Do nothing*/
                                    }
                                } else {
                                    /* Post Paid */
                                    if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                        $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                        $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                            $userAccountId);
                                        $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                    }
                                }
                            }
                        }
                    }
                }
                    break;

                case 1: {
                    /* Is Active */
                    $serverTimeComplete = getServerTimeComplete();
                    $serverTime = strtotime($serverTimeComplete);
                    $dateOfBillExpiry = $this->getDateOfExpiryFromSubscriptionBillId($subscriptionBillId);
                    $dateOfBillExpiryStartToTime = strtotime($dateOfBillExpiry);
                    $isBillOnGrace = $this->getIsOnGraceFromSubscriptionBillId($subscriptionBillId);

                    if ($serverTime > $dateOfBillExpiryStartToTime) {
                        /* Bill has expired */
                        if ($this->setIsActiveFromSubscriptionBillId(2, $subscriptionBillId)) {
                            if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                                $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                                $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                $serverTimeComplete = getServerTimeComplete();
                                $serverTime = strtotime($serverTimeComplete);
                                $commencementTime = strtotime($dateOfCommencement);
                                if ($serverTime > $commencementTime) {
                                    $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                    if ($isPrePaid > 0) {
                                        $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                        if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                            if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                                $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                                $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                                $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                                $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                    $userAccountId);
                                                $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                                if ($isBillOnGrace > 0) {
                                                    $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                                }
                                            }
                                        } else {
                                            /*Do nothing*/
                                        }
                                    } else {
                                        /* Post Paid */
                                        if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                            $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                            $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                            $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                $userAccountId);
                                            $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                            if ($isBillOnGrace > 0) {
                                                $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                            }
                                        }
                                    }
                                }
                            } else {
                                /* Start Grace Period */
                                if ($isBillOnGrace > 0) {
                                    $dateOfGraceExpiry = $this->getDateOfGraceExpiryFromSubscriptionBillId($subscriptionBillId);
                                    $serverTimeComplete = getServerTimeComplete();
                                    $serverTime = strtotime($serverTimeComplete);
                                    $dateOfGraceExpiryStartToTime = strtotime($dateOfGraceExpiry);
                                    if ($serverTime > $dateOfGraceExpiryStartToTime) {
                                        if ($this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId)) {
                                            $isPaid = $this->getIsPaidFromSubscriptionBillId($subscriptionBillId);
                                            $isOverDue = $this->getIsOverDueFromSubscriptionBillId($subscriptionBillId);
                                            if ($isPaid > 0) {
                                                if ($isOverDue > 0) {
                                                    $this->setIsOverDueFromManageSubscriptionBillId(0, $subscriptionBillId);
                                                }
                                            } else {
                                                if ($isOverDue > 0) {
                                                    /* Do nothing */
                                                } else {
                                                    if ($this->setIsOverDueFromManageSubscriptionBillId(1, $subscriptionBillId)) {
                                                        $this->notifyMainAndSchoolAdminOfGracePeriodOver($subscriptionClientId);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if ($this->setIsOnGraceFromSubscriptionBillId(1, $subscriptionBillId)) {
                                        $numberOfGraceDaysLeft = $this->getNumberOfGraceDaysLeftFromSubscriptionBillId($subscriptionBillId);
                                        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                        $this->notifyMainAndSchoolAdminOfGracePeriodCommencement($subscriptionClientId, $billTitle,
                                            $numberOfGraceDaysLeft);
                                    }
                                }
                            }
                        }
                    }
                }
                    break;

                case 2: {
                    /* Is expired */
                    $isBillOverDue = $this->getIsOverDueFromSubscriptionBillId($subscriptionBillId);
                    $isBillOnGrace = $this->getIsOnGraceFromSubscriptionBillId($subscriptionBillId);
                    if ($isBillOverDue > 0) {
                        $isPaid = $this->getIsPaidFromSubscriptionBillId($subscriptionBillId);
                        if ($isPaid > 0) {
                            if ($this->setIsOverDueFromManageSubscriptionBillId(0, $subscriptionBillId)) {
                                if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                                    $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                                    $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    $serverTimeComplete = getServerTimeComplete();
                                    $serverTime = strtotime($serverTimeComplete);
                                    $commencementTime = strtotime($dateOfCommencement);
                                    if ($serverTime > $commencementTime) {
                                        $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                        $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                        if ($isPrePaid > 0) {
                                            $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                            if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                                if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                                    $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                                    $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                                    $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                                    $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                        $userAccountId);
                                                    $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                                    if ($isBillOnGrace > 0) {
                                                        $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                                    }
                                                }
                                            } else {
                                                /*Do nothing*/
                                            }
                                        } else {
                                            /* Post Paid */
                                            if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                                $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                                $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                                $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                                $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                    $userAccountId);
                                                $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                                if ($isBillOnGrace > 0) {
                                                    $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    /* Do nothing */
                                }
                            }
                        }
                    } else {
                        if ($this->checkIfThereAreAnyNonExpiredNonActiveBillsFromSubscriptionClientId($subscriptionClientId)) {
                            $firstNonExpiredNonActiveBillSubscriptionId = $this->getFirstNonExpiredNonActiveBillSubscriptionIdFromSubscriptionClientId($subscriptionClientId);
                            $dateOfCommencement = $this->getDateOfCommencementFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                            $serverTimeComplete = getServerTimeComplete();
                            $serverTime = strtotime($serverTimeComplete);
                            $commencementTime = strtotime($dateOfCommencement);
                            if ($serverTime > $commencementTime) {
                                $subscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($subscriptionPlanId);
                                if ($isPrePaid > 0) {
                                    $isFirstNonExpiredNonActiveBillPaid = $this->getIsPaidFromSubscriptionBillId($firstNonExpiredNonActiveBillSubscriptionId);
                                    if ($isFirstNonExpiredNonActiveBillPaid > 0) {
                                        if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                            $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                            $this->notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId);
                                            $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                                $userAccountId);
                                            $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                            if ($isBillOnGrace > 0) {
                                                $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                            }
                                        }
                                    } else {
                                        /*Do nothing*/
                                    }
                                } else {
                                    /* Post Paid */
                                    if ($this->setRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionBillId, $subscriptionClientId)) {
                                        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                                        $this->notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId);
                                        $this->activateSchoolServices($schoolId, $subscriptionClientId,
                                            $userAccountId);
                                        $this->setIsActiveFromSubscriptionBillId(1, $firstNonExpiredNonActiveBillSubscriptionId);
                                        if ($isBillOnGrace > 0) {
                                            $this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId);
                                        }
                                    }
                                }
                            }
                        } else {
                            /* Start Grace Period */
                            if ($isBillOnGrace > 0) {
                                $dateOfGraceExpiry = $this->getDateOfGraceExpiryFromSubscriptionBillId($subscriptionBillId);
                                $serverTimeComplete = getServerTimeComplete();
                                $serverTime = strtotime($serverTimeComplete);
                                $dateOfGraceExpiryStartToTime = strtotime($dateOfGraceExpiry);
                                if ($serverTime > $dateOfGraceExpiryStartToTime) {
                                    if ($this->setIsOnGraceFromSubscriptionBillId(0, $subscriptionBillId)) {
                                        $isPaid = $this->getIsPaidFromSubscriptionBillId($subscriptionBillId);
                                        $isOverDue = $this->getIsOverDueFromSubscriptionBillId($subscriptionBillId);
                                        if ($isPaid > 0) {
                                            if ($isOverDue > 0) {
                                                $this->setIsOverDueFromManageSubscriptionBillId(0, $subscriptionBillId);
                                            }
                                        } else {
                                            if ($isOverDue > 0) {
                                                /* Do nothing */
                                            } else {
                                                if ($this->setIsOverDueFromManageSubscriptionBillId(1, $subscriptionBillId)) {
                                                    $this->notifyMainAndSchoolAdminOfGracePeriodOver($subscriptionClientId);
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                if ($this->setIsOnGraceFromSubscriptionBillId(1, $subscriptionBillId)) {
                                    $numberOfGraceDaysLeft = $this->getNumberOfGraceDaysLeftFromSubscriptionBillId($subscriptionBillId);
                                    $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
                                    $this->notifyMainAndSchoolAdminOfGracePeriodCommencement($subscriptionClientId, $billTitle,
                                        $numberOfGraceDaysLeft);
                                }
                            }
                        }
                    }
                }
                    break;
            }
        }
    }

    public function subscriptionBillManager()
    {
        $subscription = new subscription();

        // is_active has been set as 2 for demo account .. as a bypass
        /* Run every 24 hours */
        $isActive = 1;
        $queryListOfActiveSubscriptionBills = "SELECT subscription_bill_id, subscription_client_id, billed_subscription_plan_id,
        bill_title, number_of_plan_days_left, is_bill_final FROM subscription_bills WHERE is_active = $isActive ORDER BY date_created DESC;";
        $resultListOfActiveSubscriptionBills = mysqli_query($this->con, $queryListOfActiveSubscriptionBills);
        while ($row = mysqli_fetch_array($resultListOfActiveSubscriptionBills)) {
            $subscriptionBillId = $row['subscription_bill_id'];
            $subscriptionClientId = $row['subscription_client_id'];
            $billedSubscriptionPlanId = $row['billed_subscription_plan_id'];
            if ($billedSubscriptionPlanId == 2) {
                $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionBillId($subscriptionBillId);
                $numberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                if ($numberOfActiveStudents > 24) {
                    /*Notify Main account*/
                    $subscription->notifyMainOfStudentLimitReached($subscriptionClientId);
                }
            } else {
                $billTitle = $row['bill_title'];
                $numberOfPlanDaysLeft = $row['number_of_plan_days_left'];
                $isBillFinal = $row['is_bill_final'];
                if ($numberOfPlanDaysLeft > 0) {
                    $numberOfPlanDaysLeft = $numberOfPlanDaysLeft - 1;
                    $this->setNumberOfPlanDaysLeftFromSubscriptionBillId($numberOfPlanDaysLeft, $subscriptionBillId);
                } else {
                    $numberOfPlanDaysLeft = 0;
                    $this->setNumberOfPlanDaysLeftFromSubscriptionBillId($numberOfPlanDaysLeft, $subscriptionBillId);
                    $this->notifyMainAndSchoolAdminOfPlanExpiry($subscriptionClientId, $billedSubscriptionPlanId, $billTitle);
                }

                if ($isBillFinal > 0) {
                    /* Do nothing */
                } else {
                    $currentBillSubscriptionPlanId = $this->getSubscriptionPlanIdFromSubscriptionBillId($subscriptionBillId);
                    $currentPlanIsPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($currentBillSubscriptionPlanId);
                    if ($currentPlanIsPrePaid > 0) {
                        /* Should already be final .. set it final */
                        $this->setIsBillFinalFromSubscriptionBillId(1, $subscriptionBillId);
                    } else {
                        $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($subscriptionBillId);

                        $numberOfActiveStudents = $this->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                        $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($currentBillSubscriptionPlanId);
                        $chargeForActiveStudents = $numberOfActiveStudents * $chargePerActiveStudent;

                        if ($this->getIsSmsFreeFromSubscriptionPlanId($currentBillSubscriptionPlanId)) {
                            $chargeForSmsSent = 0;
                        } else {
                            $totalNumberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                            $chargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($currentBillSubscriptionPlanId);
                            $chargeForSmsSent = $totalNumberOfSmsSent * $chargePerSmsSent;
                        }

                        $totalBillPreTax = $chargeForActiveStudents + $chargeForSmsSent;

                        $taxRate = $this->getTaxRateFromSubscriptionPlanId($currentBillSubscriptionPlanId);
                        $taxedAmount = $taxRate * $totalBillPreTax;

                        $totalBillPostTax = $totalBillPreTax + $taxedAmount;

                        $this->setChargeForActiveStudentsFromSubscriptionBillId($chargeForActiveStudents, $subscriptionBillId);
                        $this->setChargeForSmsSentFromSubscriptionBillId($chargeForSmsSent, $subscriptionBillId);
                        $this->setTotalBillPreTaxFromSubscriptionBillId($totalBillPreTax, $subscriptionBillId);
                        $this->setTaxedAmountFromSubscriptionBillId($taxedAmount, $subscriptionBillId);
                        $this->setTotalBillPostTaxFromSubscriptionBillId($totalBillPostTax, $subscriptionBillId);
                    }
                }
            }
        }

        $isOnGrace = 1;
        $queryListOfGraceSubscriptionBills = "SELECT subscription_bill_id, subscription_client_id, number_of_grace_days_left 
        FROM subscription_bills WHERE is_on_grace = $isOnGrace ORDER BY date_created DESC;";
        $resultListOfGraceSubscriptionBills = mysqli_query($this->con, $queryListOfGraceSubscriptionBills);
        while ($row = mysqli_fetch_array($resultListOfGraceSubscriptionBills)) {
            $subscriptionBillId = $row['subscription_bill_id'];
            $subscriptionClientId = $row['subscription_client_id'];
            $numberOfGraceDaysLeft = $row['number_of_grace_days_left'];
            if ($numberOfGraceDaysLeft > 0) {
                $numberOfGraceDaysLeft = $numberOfGraceDaysLeft - 1;
                $this->setNumberOfGraceDaysLeftFromSubscriptionBillId($numberOfGraceDaysLeft, $subscriptionBillId);
                $this->notifyMainAndSchoolAdminOfGracePeriodReduction($subscriptionClientId, $numberOfGraceDaysLeft);
            } else {
                $numberOfGraceDaysLeft = 0;
                $this->setNumberOfGraceDaysLeftFromSubscriptionBillId($numberOfGraceDaysLeft, $subscriptionBillId);
                $this->notifyMainAndSchoolAdminOfGracePeriodOver($subscriptionClientId);
            }
        }
    }

    private function activateSchoolServices($schoolId, $subscriptionClientId,
                                            $userAccountId)
    {
        $school = new school();
        $isActive = 1;
        $isDeleted = 0;
        if ($this->setIsActiveFromSubscriptionClientId($isActive, $subscriptionClientId)) {
            $school->setIsDeletedFromPrimeSchoolId($isDeleted, $schoolId);
            $this->notifyMainAndSchoolAdminOfSchoolServicesActivated($schoolId, $userAccountId);
            return true;
        } else {
            return false;
        }
    }

    private function deactivateSchoolServices($schoolId, $subscriptionClientId,
                                              $userAccountId)
    {
        $school = new school();
        $isActive = 0;
        $isDeleted = 0;
        if ($this->setIsActiveFromSubscriptionClientId($isActive, $subscriptionClientId)) {
            $school->setIsDeletedFromPrimeSchoolId($isDeleted, $schoolId);
            $this->notifyMainAndSchoolAdminOfSchoolServicesDeactivated($schoolId, $userAccountId);
            return true;
        } else {
            return false;
        }
    }

    public function activateDeactivateClientSchool($subscriptionClientId, $reasonForDeactivation,
                                                   $userAccountId)
    {
        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $this->setReasonForDeactivationFromSubscriptionClientId($reasonForDeactivation, $subscriptionClientId);
        if ($this->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
            /* Deactivate services */
            if ($this->deactivateSchoolServices($schoolId, $subscriptionClientId,
                $userAccountId)
            ) {
                $this->notifyMainAndSchoolAdminOfSchoolServicesDeactivated($schoolId, $userAccountId);
                return true;
            } else {
                return false;
            }
        } else {
            /* Activate services */
            if ($this->activateSchoolServices($schoolId, $subscriptionClientId,
                $userAccountId)
            ) {
                $this->notifyMainAndSchoolAdminOfSchoolServicesActivated($schoolId, $userAccountId);
                return true;
            } else {
                return false;
            }
        }
    }

    private function setIsPaidFromSubscriptionBillId($int, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_paid = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $subscriptionBillId);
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

    private function setIsOverDueFromSubscriptionBillId($int, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_overdue = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $subscriptionBillId);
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

    private function setIsOnGraceFromSubscriptionBillId($int, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_on_grace = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $subscriptionBillId);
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

    private function getSubscriptionClientIdFromSubscriptionBillId($subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_client_id FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $subscriptionBillId);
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

    private function setIsActiveFromSubscriptionClientId($isActive, $subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_clients SET is_active = ?,date_modified = ?,
            date_activated = ? WHERE subscription_clients.subscription_client_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("issi", $isActive, $dateModified, $dateModified, $subscriptionClientId);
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

    private function setNumberOfGraceDaysLeftFromSubscriptionBillId($numberOfGraceDaysLeft, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET number_of_grace_days_left = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfGraceDaysLeft, $dateModified, $subscriptionBillId);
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

    private function setNumberOfPlanDaysLeftFromSubscriptionBillId($numberOfPlanDaysLeft, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET number_of_plan_days_left = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfPlanDaysLeft, $dateModified, $subscriptionBillId);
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

    private function setIsOverDueFromManageSubscriptionBillId($int, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_overdue = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $subscriptionBillId);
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

    private function getIsPaidFromSubscriptionBillId($subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_paid FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $subscriptionBillId);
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

    private function setIsActiveFromSubscriptionBillId($int, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_active = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $subscriptionBillId);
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

    public function getSubscriptionPlanIdFromSubscriptionBillId($subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT billed_subscription_plan_id FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $subscriptionBillId);
            if ($stmt->execute()) {
                $stmt->bind_result($subscriptionPlanId);
                $stmt->fetch();
                $stmt->close();
                return $subscriptionPlanId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateOfCommencementFromSubscriptionBillId($subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_of_commencement FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $subscriptionBillId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateOfCommencement);
                $stmt->fetch();
                $stmt->close();
                return $dateOfCommencement;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setReasonForDeactivationFromSubscriptionClientId($reasonForDeactivation, $subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_clients SET reason_for_deactivation = ?,date_modified = ? 
            WHERE subscription_clients.subscription_client_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $reasonForDeactivation, $dateModified, $subscriptionClientId);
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

    private function getIsBillFinalFromSubscriptionBillId($subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_bill_final FROM subscription_bills WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $subscriptionBillId);
            if ($stmt->execute()) {
                $stmt->bind_result($isBillFinal);
                $stmt->fetch();
                $stmt->close();
                return $isBillFinal;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsBillFinalFromSubscriptionBillId($isBillFinal, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET is_bill_final = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isBillFinal, $dateModified, $subscriptionBillId);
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

    public function getSubscriptionUsersCounterIdFromSubscriptionBillId($subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_users_counter_id FROM subscription_users_counter WHERE subscription_bill_id = ?;");
            $stmt->bind_param("i", $subscriptionBillId);
            if ($stmt->execute()) {
                $stmt->bind_result($subscriptionUsersCounterId);
                $stmt->fetch();
                $stmt->close();
                return $subscriptionUsersCounterId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $numberOfSmsSentStudents = $this->getNumberOfSmsSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentExStudents = $this->getNumberOfSmsSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentTeachers = $this->getNumberOfSmsSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentStaff = $this->getNumberOfSmsSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentPrincipals = $this->getNumberOfSmsSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentTrustees = $this->getNumberOfSmsSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentSchoolAdmins = $this->getNumberOfSmsSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfSmsSentGuardians = $this->getNumberOfSmsSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

            $total = $numberOfSmsSentStudents + $numberOfSmsSentExStudents + $numberOfSmsSentTeachers + $numberOfSmsSentStaff +
                $numberOfSmsSentPrincipals + $numberOfSmsSentTrustees + $numberOfSmsSentSchoolAdmins + $numberOfSmsSentGuardians;
            return $total;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfFirebaseNotificationsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $numberOfFirebaseNotificationsSentStudents = $this->getNumberOfFirebaseNotificationsSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentExStudents = $this->getNumberOfFirebaseNotificationsSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentTeachers = $this->getNumberOfFirebaseNotificationsSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentStaff = $this->getNumberOfFirebaseNotificationsSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentPrincipals = $this->getNumberOfFirebaseNotificationsSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentTrustees = $this->getNumberOfFirebaseNotificationsSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentSchoolAdmins = $this->getNumberOfFirebaseNotificationsSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfFirebaseNotificationsSentGuardians = $this->getNumberOfFirebaseNotificationsSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

            $total = $numberOfFirebaseNotificationsSentStudents + $numberOfFirebaseNotificationsSentExStudents + $numberOfFirebaseNotificationsSentTeachers + $numberOfFirebaseNotificationsSentStaff +
                $numberOfFirebaseNotificationsSentPrincipals + $numberOfFirebaseNotificationsSentTrustees + $numberOfFirebaseNotificationsSentSchoolAdmins + $numberOfFirebaseNotificationsSentGuardians;
            return $total;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalSizeOfFirebaseStorageFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $sizeOfFirebaseStorageStudents = $this->getSizeOfFirebaseStorageStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStorageExStudents = $this->getSizeOfFirebaseStorageExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStorageTeachers = $this->getSizeOfFirebaseStorageTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStorageStaff = $this->getSizeOfFirebaseStorageStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStoragePrincipals = $this->getSizeOfFirebaseStoragePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStorageTrustees = $this->getSizeOfFirebaseStorageTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStorageSchoolAdmins = $this->getSizeOfFirebaseStorageSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfFirebaseStorageGuardians = $this->getSizeOfFirebaseStorageGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

            $total = $sizeOfFirebaseStorageStudents + $sizeOfFirebaseStorageExStudents + $sizeOfFirebaseStorageTeachers + $sizeOfFirebaseStorageStaff +
                $sizeOfFirebaseStoragePrincipals + $sizeOfFirebaseStorageTrustees + $sizeOfFirebaseStorageSchoolAdmins + $sizeOfFirebaseStorageGuardians;
            return $total;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $sizeOfApiCallsStudents = $this->getSizeOfApiCallsStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsExStudents = $this->getSizeOfApiCallsExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsTeachers = $this->getSizeOfApiCallsTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsStaff = $this->getSizeOfApiCallsStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsPrincipals = $this->getSizeOfApiCallsPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsTrustees = $this->getSizeOfApiCallsTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsSchoolAdmins = $this->getSizeOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $sizeOfApiCallsGuardians = $this->getSizeOfApiCallsGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

            $total = $sizeOfApiCallsStudents + $sizeOfApiCallsExStudents + $sizeOfApiCallsTeachers + $sizeOfApiCallsStaff +
                $sizeOfApiCallsPrincipals + $sizeOfApiCallsTrustees + $sizeOfApiCallsSchoolAdmins + $sizeOfApiCallsGuardians;
            return $total;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $numberOfApiCallsStudents = $this->getNumberOfApiCallsStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsExStudents = $this->getNumberOfApiCallsExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsTeachers = $this->getNumberOfApiCallsTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsStaff = $this->getNumberOfApiCallsStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsPrincipals = $this->getNumberOfApiCallsPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsTrustees = $this->getNumberOfApiCallsTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsSchoolAdmins = $this->getNumberOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
            $numberOfApiCallsGuardians = $this->getNumberOfApiCallsGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

            $total = $numberOfApiCallsStudents + $numberOfApiCallsExStudents + $numberOfApiCallsTeachers + $numberOfApiCallsStaff +
                $numberOfApiCallsPrincipals + $numberOfApiCallsTrustees + $numberOfApiCallsSchoolAdmins + $numberOfApiCallsGuardians;
            return $total;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setChargeForActiveStudentsFromSubscriptionBillId($chargeForActiveStudents, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET charge_for_active_students = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("dsi", $chargeForActiveStudents, $dateModified, $subscriptionBillId);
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

    private function setChargeForSmsSentFromSubscriptionBillId($chargeForSmsSent, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET charge_for_sms_sent = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("dsi", $chargeForSmsSent, $dateModified, $subscriptionBillId);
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

    private function setTotalBillPreTaxFromSubscriptionBillId($totalBillPreTax, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET total_bill_pre_tax = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("dsi", $totalBillPreTax, $dateModified, $subscriptionBillId);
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

    private function setTaxedAmountFromSubscriptionBillId($taxedAmount, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET taxed_amount = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("dsi", $taxedAmount, $dateModified, $subscriptionBillId);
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

    private function setTotalBillPostTaxFromSubscriptionBillId($totalBillPostTax, $subscriptionBillId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_bills SET total_bill_post_tax = ?,date_modified = ? 
            WHERE subscription_bills.subscription_bill_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("dsi", $totalBillPostTax, $dateModified, $subscriptionBillId);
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

    private function getIsSmsFreeFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_sms_free FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($isSmsFree);
                $stmt->fetch();
                $stmt->close();
                return $isSmsFree;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPrePaidNumberOfSmsFromSubscriptionPlanId($subscriptionPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT pre_paid_number_of_sms FROM subscription_plans WHERE subscription_plan_id = ?;");
            $stmt->bind_param("i", $subscriptionPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($prePaidNumberOfSms);
                $stmt->fetch();
                $stmt->close();
                return $prePaidNumberOfSms;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_ex_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_teachers FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_staff FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_principals FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_trustees FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_school_admins FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_sms_sent_guardians FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfSmsSent);
                $stmt->fetch();
                $stmt->close();
                return $numberOfSmsSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_ex_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_teachers FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_staff FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_principals FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_trustees FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_school_admins FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_firebase_notifications_sent_guardians FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfFirebaseNotifications);
                $stmt->fetch();
                $stmt->close();
                return $numberOfFirebaseNotifications;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_ex_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_teachers FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_staff FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStoragePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_principals FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_trustees FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_school_admins FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfFirebaseStorageGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_firebase_storage_guardians FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfFirebaseStorage);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfFirebaseStorage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_ex_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_teachers FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_staff FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_principals FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_trustees FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_school_admins FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSizeOfApiCallsGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT size_of_api_calls_guardians FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($sizeOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $sizeOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_ex_students FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_teachers FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_staff FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_principals FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_trustees FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_school_admins FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfApiCallsGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_api_calls_guardians FROM subscription_users_counter 
            WHERE subscription_users_counter_id = ?;");
            $stmt->bind_param("i", $subscriptionUsersCounterId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfApiCalls);
                $stmt->fetch();
                $stmt->close();
                return $numberOfApiCalls;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfSmsSentFromSubscriptionClientId($subscriptionClientId)
    {
        $totalNumberOfSmsSent = 0;
        try {
            $queryListOfSubscriptionUsersCounter = "select subscription_users_counter_id from subscription_users_counter where subscription_client_id = $subscriptionClientId;";
            $resultListOfSubscriptionUsersCounter = mysqli_query($this->con, $queryListOfSubscriptionUsersCounter);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionUsersCounter)) {
                $subscriptionUsersCounterId = $row['subscription_users_counter_id'];
                $numberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                $totalNumberOfSmsSent = $totalNumberOfSmsSent + $numberOfSmsSent;
            }
            return $totalNumberOfSmsSent;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfFirebaseNotificationsSentFromSubscriptionClientId($subscriptionClientId)
    {
        $totalNumberOfFirebaseNotificationsSent = 0;
        try {
            $queryListOfSubscriptionUsersCounter = "select subscription_users_counter_id from subscription_users_counter where subscription_client_id = $subscriptionClientId;";
            $resultListOfSubscriptionUsersCounter = mysqli_query($this->con, $queryListOfSubscriptionUsersCounter);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionUsersCounter)) {
                $subscriptionUsersCounterId = $row['subscription_users_counter_id'];
                $numberOfFirebaseNotificationsSent = $this->getTotalNumberOfFirebaseNotificationsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                $totalNumberOfFirebaseNotificationsSent = $totalNumberOfFirebaseNotificationsSent + $numberOfFirebaseNotificationsSent;
            }
            return $totalNumberOfFirebaseNotificationsSent;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalSizeOfFirebaseStorageFromSubscriptionClientId($subscriptionClientId)
    {
        $totalSizeOfFirebaseStorage = 0;
        try {
            $queryListOfSubscriptionUsersCounter = "select subscription_users_counter_id from subscription_users_counter where subscription_client_id = $subscriptionClientId;";
            $resultListOfSubscriptionUsersCounter = mysqli_query($this->con, $queryListOfSubscriptionUsersCounter);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionUsersCounter)) {
                $subscriptionUsersCounterId = $row['subscription_users_counter_id'];
                $sizeOfFirebaseStorage = $this->getTotalSizeOfFirebaseStorageFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                $totalSizeOfFirebaseStorage = $totalSizeOfFirebaseStorage + $sizeOfFirebaseStorage;
            }
            return $totalSizeOfFirebaseStorage;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfApiCallsFromSubscriptionClientId($subscriptionClientId)
    {
        $totalNumberOfApiCalls = 0;
        try {
            $queryListOfSubscriptionUsersCounter = "select subscription_users_counter_id from subscription_users_counter where subscription_client_id = $subscriptionClientId;";
            $resultListOfSubscriptionUsersCounter = mysqli_query($this->con, $queryListOfSubscriptionUsersCounter);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionUsersCounter)) {
                $subscriptionUsersCounterId = $row['subscription_users_counter_id'];
                $numberOfApiCalls = $this->getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                $totalNumberOfApiCalls = $totalNumberOfApiCalls + $numberOfApiCalls;
            }
            return $totalNumberOfApiCalls;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalSizeOfApiCallsFromSubscriptionClientId($subscriptionClientId)
    {
        $totalSizeOfApiCalls = 0;
        try {
            $queryListOfSubscriptionUsersCounter = "select subscription_users_counter_id from subscription_users_counter where subscription_client_id = $subscriptionClientId;";
            $resultListOfSubscriptionUsersCounter = mysqli_query($this->con, $queryListOfSubscriptionUsersCounter);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionUsersCounter)) {
                $subscriptionUsersCounterId = $row['subscription_users_counter_id'];
                $sizeOfApiCalls = $this->getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                $totalSizeOfApiCalls = $totalSizeOfApiCalls + $sizeOfApiCalls;
            }
            return $totalSizeOfApiCalls;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalBilledAmountFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $totalBilledAmount = 0;
            $isDeleted = 0;

            $queryListOfSubscriptionBills = "select total_bill_post_tax from subscription_bills where subscription_client_id = $subscriptionClientId and 
            is_deleted = $isDeleted;";
            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {
                $billedAmount = $row['total_bill_post_tax'];
                $totalBilledAmount = $totalBilledAmount + $billedAmount;
            }
            return $totalBilledAmount;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalPaidAmountFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $totalPaidAmount = 0;
            $isDeleted = 0;
            $isPaid = 1;

            $queryListOfSubscriptionBills = "select total_bill_post_tax from subscription_bills where subscription_client_id = $subscriptionClientId and 
            is_deleted = $isDeleted and is_paid = $isPaid;";
            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {
                $paidAmount = $row['total_bill_post_tax'];
                $totalPaidAmount = $totalPaidAmount + $paidAmount;
            }
            return $totalPaidAmount;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalTaxedAmountFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $totalTaxedAmount = 0;
            $isDeleted = 0;

            $queryListOfSubscriptionBills = "select taxed_amount from subscription_bills where subscription_client_id = $subscriptionClientId and 
            is_deleted = $isDeleted;";
            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {
                $taxedAmount = $row['taxed_amount'];
                $totalTaxedAmount = $totalTaxedAmount + $taxedAmount;
            }
            return $totalTaxedAmount;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createUpdateSubscriptionIndividualUserCounterEntry($subscriptionClientId, $subscriptionUsersCounterId, $schoolId)
    {
        //echo "reached here createUpdateSubscriptionIndividualUserCounterEntry"."\r\n";
        //echo "reached here subscriptionUsersCounterId is ".$subscriptionUsersCounterId."\r\n";
        $user = new user();

        /* Students */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeStudents = "select student_id, prime_id, user_sub_account_type from prime_students where school_id = $schoolId and 
        is_deleted = $isDeleted and student_activate_app = $appActivate;";
        $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
        while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
            $userAccountId = $row['student_id'];
            $userPrimeId = $row['prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /*ex_students*/
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeExStudents = "select ex_student_id, user_prime_id, user_sub_account_type 
        from prime_ex_students where school_id = $schoolId and 
        is_deleted = $isDeleted and ex_student_activate_app = $appActivate;";
        $resultListOfPrimeExStudents = mysqli_query($this->con, $queryListOfPrimeExStudents);
        while ($row = mysqli_fetch_array($resultListOfPrimeExStudents)) {
            $userAccountId = $row['ex_student_id'];
            $userPrimeId = $row['user_prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /* Teachers */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeTeachers = "select teacher_id, prime_id, user_sub_account_type from prime_teachers where school_id = $schoolId and 
        is_deleted = $isDeleted and teacher_activate_app = $appActivate;";
        $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
        while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {
            $userAccountId = $row['teacher_id'];
            $userPrimeId = $row['prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /* Staff */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeStaff = "select staff_id, prime_id, user_sub_account_type from prime_staff where school_id = $schoolId and 
        is_deleted = $isDeleted and staff_activate_app = $appActivate;";
        $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
        while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
            $userAccountId = $row['staff_id'];
            $userPrimeId = $row['prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /* Principals */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimePrincipals = "select principal_id, prime_id, user_sub_account_type from prime_principals where school_id = $schoolId and 
        is_deleted = $isDeleted and principal_activate_app = $appActivate;";
        $resultListOfPrimePrincipals = mysqli_query($this->con, $queryListOfPrimePrincipals);
        while ($row = mysqli_fetch_array($resultListOfPrimePrincipals)) {
            $userAccountId = $row['principal_id'];
            $userPrimeId = $row['prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /* Trustees */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeTrustees = "select trustee_id, user_prime_id, user_sub_account_type 
        from prime_trustee where school_id = $schoolId and 
        is_deleted = $isDeleted and trustee_app_activate = $appActivate;";
        $resultListOfPrimeTrustees = mysqli_query($this->con, $queryListOfPrimeTrustees);
        while ($row = mysqli_fetch_array($resultListOfPrimeTrustees)) {
            $userAccountId = $row['trustee_id'];
            $userPrimeId = $row['user_prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /* SchoolAdmin */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeSchoolAdmin = "select school_admin_id, prime_id, user_sub_account_type 
        from prime_school_admin where school_id = $schoolId and 
        is_deleted = $isDeleted and school_admin_activate_app = $appActivate;";
        $resultListOfPrimeSchoolAdmin = mysqli_query($this->con, $queryListOfPrimeSchoolAdmin);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchoolAdmin)) {
            //echo "reached here createUpdateSubscriptionIndividualUserCounterEntry schooladmin"."\r\n";
            //echo "reached here createUpdateSubscriptionIndividualUserCounterEntry subscriptionUsersCounterId is ".$subscriptionUsersCounterId."\r\n";
            $userAccountId = $row['school_admin_id'];
            $userPrimeId = $row['prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }

        /* Guardians */
        $isDeleted = 0;
        $appActivate = 1;
        $queryListOfPrimeGuardians = "select guardian_id, prime_id, user_sub_account_type 
        from prime_guardians where school_id = $schoolId and 
        is_deleted = $isDeleted and guardian_app_activate = $appActivate;";
        $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
        while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
            $userAccountId = $row['guardian_id'];
            $userPrimeId = $row['prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if ($this->checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType)
            ) {
                /* Do nothing */
            } else {
                $this->createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                    $userPrimeId, $userAccountId, $userAccountType);
            }
        }
    }

    private function checkIfUserExistsInSubscriptionIndividualUserCounterFromUserDetails($subscriptionClientId, $subscriptionUsersCounterId,
                                                                                         $userPrimeId, $userAccountId, $userAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT subscription_individual_user_counter_id FROM subscription_individual_user_counter 
            WHERE subscription_client_id = ? AND subscription_users_counter_id = ? AND user_prime_id = ? AND user_account_id = ? AND
            user_account_type = ?;");
            $stmt->bind_param("iiiis", $subscriptionClientId, $subscriptionUsersCounterId, $userPrimeId, $userAccountId, $userAccountType);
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

    private function createUserInSubscriptionIndividualUserCounter($subscriptionClientId, $subscriptionUsersCounterId,
                                                                   $userPrimeId, $userAccountId, $userAccountType)
    {
        try {
            //echo "reached here createUserInSubscriptionIndividualUserCounter"."\r\n";
            //echo "subscriptionUsersCounterId is ".$subscriptionUsersCounterId."\r\n";
            $stmt = $this->con->prepare("INSERT INTO subscription_individual_user_counter (subscription_client_id, subscription_users_counter_id,
                user_prime_id,user_account_id,user_account_type,date_created) VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiiss", $subscriptionClientId, $subscriptionUsersCounterId,
                $userPrimeId, $userAccountId, $userAccountType, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                //echo "reached here createUserInSubscriptionIndividualUserCounter true"."\r\n";
                return true;
            } else {
                //echo "reached here createUserInSubscriptionIndividualUserCounter error ".$stmt->error."\r\n";
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function addToNumberOfSmsSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_students = (number_of_sms_sent_students + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_ex_students = (number_of_sms_sent_ex_students + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_teachers = (number_of_sms_sent_teachers + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_staff = (number_of_sms_sent_staff + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_principals = (number_of_sms_sent_principals + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_trustees = (number_of_sms_sent_trustees + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_school_admins = (number_of_sms_sent_school_admins + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfSmsSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_sms_sent_guardians = (number_of_sms_sent_guardians + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_students = (subscription_users_counter.number_firebase_notifications_sent_students + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_ex_students = (number_firebase_notifications_sent_ex_students + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_teachers = (number_firebase_notifications_sent_teachers + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_staff = (number_firebase_notifications_sent_staff + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_principals = (number_firebase_notifications_sent_principals + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_trustees = (number_firebase_notifications_sent_trustees + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_school_admins = (number_firebase_notifications_sent_school_admins + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberFirebaseNotificationSentGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_firebase_notifications_sent_guardians = (number_firebase_notifications_sent_guardians + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    public function getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT running_subscription_bill_id FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($runningSubscriptionBillId);
                $stmt->fetch();
                $stmt->close();
                return $runningSubscriptionBillId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function addToSizeOfFirebaseStorageStudentsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_students = (size_of_firebase_storage_students + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStorageExStudentsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_ex_students = (size_of_firebase_storage_ex_students + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStorageTeachersFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_teachers = (size_of_firebase_storage_teachers + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStorageStaffFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_staff = (size_of_firebase_storage_staff + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStoragePrincipalsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_principals = (size_of_firebase_storage_principals + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStorageTrusteesFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_trustees = (size_of_firebase_storage_trustees + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStorageSchoolAdminsFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_school_admins = (size_of_firebase_storage_school_admins + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfFirebaseStorageGuardiansFromSubscriptionUsersCounterId($sizeOfFirebaseStorage, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_firebase_storage_guardians = (size_of_firebase_storage_guardians + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfFirebaseStorage, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsStudentsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_students = (size_of_api_calls_students + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsExStudentsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_ex_students = (size_of_api_calls_ex_students + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsTeachersFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_teachers = (size_of_api_calls_teachers + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsStaffFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_staff = (size_of_api_calls_staff + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsPrincipalsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_principals = (size_of_api_calls_principals + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsTrusteesFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_trustees = (size_of_api_calls_trustees + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_school_admins = (size_of_api_calls_school_admins + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToSizeOfApiCallsGuardiansFromSubscriptionUsersCounterId($sizeOfApiCalls, $subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET size_of_api_calls_guardians = (size_of_api_calls_guardians + ?),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sizeOfApiCalls, $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_students = (subscription_users_counter.number_of_api_calls_students + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_ex_students = (number_of_api_calls_ex_students + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_teachers = (number_of_api_calls_teachers + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_staff = (number_of_api_calls_staff + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_principals = (number_of_api_calls_principals + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_trustees = (number_of_api_calls_trustees + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_school_admins = (number_of_api_calls_school_admins + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    private function addToNumberOfApiCallsGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_users_counter SET number_of_api_calls_guardians = (number_of_api_calls_guardians + 1),
            date_modified = ? WHERE subscription_users_counter.subscription_users_counter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $subscriptionUsersCounterId);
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

    public function getIndividualSubscriptionBill($subscriptionBillId)
    {
        try {
            $queryListOfSubscriptionBills = "SELECT * FROM subscription_bills where subscription_bill_id = $subscriptionBillId
            ORDER BY date_created DESC;";
            $responseListOfSubscriptionBills = array();
            $user = new user();
            $school = new school();

            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {

                $billId = $row['subscription_bill_id'];
                $billTitle = $row['bill_title'];

                $billPlanId = $row['billed_subscription_plan_id'];
                $billPlanName = $this->getPlanTitleFromManageSubscriptionPlanId($billPlanId);
                $billPlanAbb = $this->getPlanAbbFromManageSubscriptionPlanId($billPlanId);
                $billPlanHasImage = $this->getPlanHasImageFromManageSubscriptionPlanId($billPlanId);
                $billPlanImageLink = $this->getPlanImageLinkFromSubscriptionPlanId($billPlanId);

                $clientId = $row['subscription_client_id'];
                $schoolId = $this->getSchoolIdFromSubscriptionClientId($clientId);
                $clientName = $school->getPrimeSchoolTitle($schoolId);
                $clientAbb = $school->getPrimeSchoolAbb($schoolId);
                $clientHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $clientImageLink = $school->getPrimeSchoolImage($schoolId);

                $prePaidNumberOfStudents = $row['pre_paid_number_of_students'];

                $billIsPaid = $row['is_paid'];
                $billIsActive = $row['is_active'];
                $billIsOverdue = $row['is_overdue'];
                $billIsOnGrace = $row['is_on_grace'];
                $isBillFinal = $row['is_bill_final'];
                $numberOfGraceDaysLeft = $row['number_of_grace_days_left'];
                $numberOfPlanDaysLeft = $row['number_of_plan_days_left'];

                $dateOfCommencement = $row['date_of_commencement'];
                $dateOfExpiry = $row['date_of_expiry'];
                $dateOfGraceExpiry = $row['date_of_grace_expiry'];

                if ($billIsActive > 0) {
                    $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($billId);
                    $numberOfActiveStudents = $this->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfApiCalls = $this->getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeOfApiCalls = $this->getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfFirebaseMessages = $this->getTotalNumberOfFirebaseNotificationsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeFirebaseStorage = $this->getTotalSizeOfFirebaseStorageFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                } else {
                    $numberOfActiveStudents = $school->getNumberOfActiveStudentsFromSchoolId($schoolId);
                    $numberOfSmsSent = 0;
                    $numberOfApiCalls = 0;
                    $totalSizeOfApiCalls = 0;
                    $numberOfFirebaseMessages = 0;
                    $totalSizeFirebaseStorage = 0;
                }

                $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($billPlanId);
                $chargeForActiveStudents = $row['charge_for_active_students'];

                $chargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($billPlanId);
                $chargeForSmsSent = $row['charge_for_sms_sent'];

                $billTotalBillPreTax = $row['total_bill_pre_tax'];
                $billTaxRate = $this->getTaxRateFromSubscriptionPlanId($billPlanId);
                $billTaxTitle = $this->getTaxTitleFromSubscriptionPlanId($billPlanId);
                $billTaxedAmount = $row['taxed_amount'];
                $billTotalBillPostTax = $row['total_bill_post_tax'];

                $isDeleted = $row['is_deleted'];

                $collectedByUserPrimeId = $row['created_by_user_prime_id'];
                $collectedByUserMainId = $row['created_by_user_account_id'];
                $collectedByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $collectedByUserName = $user->getOfficialUserName($collectedByUserPrimeId, $collectedByUserMainId, $collectedByUserSubAccountType);
                $collectedByUserHasImage = $user->getOfficialUserHasPic($collectedByUserPrimeId, $collectedByUserMainId, $collectedByUserSubAccountType);
                $collectedByUserImageLink = $user->getOfficialUserPic($collectedByUserPrimeId, $collectedByUserMainId, $collectedByUserSubAccountType);
                $collectedByUserAbb = $user->getOfficialUserAbb($collectedByUserPrimeId, $collectedByUserMainId, $collectedByUserSubAccountType);
                $collectedByUserPhoneNumber = $user->getMainPhoneNumberFromMainId($collectedByUserMainId);
                $collectedByUserEmail = $user->getMainEmailAddressFromMainId($collectedByUserMainId);

                if ($billIsPaid > 0) {
                    $collectedMode = $this->getCollectedModeFromSubscriptionBillId($billId);
                    $collectedModeDetails = $this->getCollectedModeDetailsFromSubscriptionBillId($billId);
                    $dateCollected = $this->getDateCollectedFromSubscriptionBillId($billId);
                } else {
                    $collectedMode = 0;
                    $collectedModeDetails = "";
                    $dateCollected = "";
                }

                $dateCreated = $row['date_created'];

                $responseListOfSubscriptionBills = array(
                    'manage_subscription_bill_id' => $billId,
                    'manage_subscription_bill_title' => $billTitle,

                    'manage_subscription_bill_plan_id' => $billPlanId,
                    'manage_subscription_bill_plan_name' => $billPlanName,
                    'manage_subscription_bill_plan_abb' => $billPlanAbb,
                    'manage_subscription_bill_plan_has_image' => $billPlanHasImage,
                    'manage_subscription_bill_plan_image_link' => $billPlanImageLink,

                    'manage_subscription_bill_client_id' => $clientId,
                    'manage_subscription_bill_client_name' => $clientName,
                    'manage_subscription_bill_client_abb' => $clientAbb,
                    'manage_subscription_bill_client_has_image' => $clientHasImage,
                    'manage_subscription_bill_client_image_link' => $clientImageLink,

                    'manage_subscription_bill_is_paid' => $billIsPaid,
                    'manage_subscription_bill_number_of_grace_days_left' => $numberOfGraceDaysLeft,

                    'manage_subscription_bill_is_active' => $billIsActive,
                    'manage_subscription_bill_number_of_active_students' => $numberOfActiveStudents,
                    'manage_subscription_bill_charge_per_active_student' => $chargePerActiveStudent,
                    'manage_subscription_bill_charge_for_active_students' => $chargeForActiveStudents,
                    'manage_subscription_bill_number_of_sms_sent' => $numberOfSmsSent,
                    'manage_subscription_bill_charge_per_sms_sent' => $chargePerSmsSent,
                    'manage_subscription_bill_charge_for_sms_sent' => $chargeForSmsSent,

                    'manage_subscription_bill_number_of_api_calls' => $numberOfApiCalls,
                    'manage_subscription_bill_total_size_of_api_calls' => $totalSizeOfApiCalls,
                    'manage_subscription_bill_number_of_firebase_messages' => $numberOfFirebaseMessages,
                    'manage_subscription_bill_total_size_firebase_storage' => $totalSizeFirebaseStorage,

                    'manage_subscription_bill_total_bill_pre_tax' => $billTotalBillPreTax,
                    'manage_subscription_bill_tax_rate' => $billTaxRate,
                    'manage_subscription_bill_tax_title' => $billTaxTitle,
                    'manage_subscription_bill_taxed_amount' => $billTaxedAmount,
                    'manage_subscription_bill_total_bill_post_tax' => $billTotalBillPostTax,

                    'manage_subscription_bill_collected_by_user_main_id' => $collectedByUserMainId,
                    'manage_subscription_bill_collected_by_user_name' => $collectedByUserName,
                    'manage_subscription_bill_collected_by_user_phone_number' => $collectedByUserPhoneNumber,
                    'manage_subscription_bill_collected_by_user_email' => $collectedByUserEmail,
                    'manage_subscription_bill_collected_by_user_abb' => $collectedByUserAbb,
                    'manage_subscription_bill_collected_by_user_sub_account_type' => $collectedByUserSubAccountType,
                    'manage_subscription_bill_collected_by_user_image_link' => $collectedByUserImageLink,
                    'manage_subscription_bill_collected_by_user_has_image' => $collectedByUserHasImage,
                    'manage_subscription_bill_collected_mode' => $collectedMode,
                    'manage_subscription_bill_collected_mode_details' => $collectedModeDetails,
                    'pre_paid_number_of_students' => $prePaidNumberOfStudents,
                    'date_of_commencement' => $dateOfCommencement,
                    'is_deleted' => $isDeleted,

                    'is_overdue' => $billIsOverdue,
                    'is_on_grace' => $billIsOnGrace,
                    'is_bill_final' => $isBillFinal,
                    'number_of_plan_days_left' => $numberOfPlanDaysLeft,
                    'date_of_expiry' => $dateOfExpiry,
                    'date_of_grace_expiry' => $dateOfGraceExpiry,

                    'date_collected' => $dateCollected,
                    'date_created' => $dateCreated
                );
            }

            if (isset($responseListOfSubscriptionBills)) {
                return $responseListOfSubscriptionBills;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualSubscriptionPlan($subscriptionPlanId)
    {
        try {
            $queryListOfSubscriptionPlans = "SELECT subscription_plan_id, plan_title, plan_abb, plan_has_image, plan_image_link
            ,number_of_days, number_of_grace_days, charge_per_student, is_sms_free, charge_per_sms, is_prepaid, tax_rate,
            tax_title, pre_paid_number_of_sms, is_deleted, created_by_main_id, date_created, date_modified FROM subscription_plans 
            where subscription_plan_id = $subscriptionPlanId ORDER BY date_created DESC;";
            $responseListOfSubscriptionPlans = array();
            $user = new user();

            $resultListOfSubscriptionPlans = mysqli_query($this->con, $queryListOfSubscriptionPlans);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionPlans)) {

                $manageSubscriptionPlanId = $row['subscription_plan_id'];
                $manageSubscriptionPlanTitle = $row['plan_title'];
                $manageSubscriptionPlanAbb = $row['plan_abb'];
                $manageSubscriptionPlanHasImage = $row['plan_has_image'];
                $manageSubscriptionPlanImageLink = $row['plan_image_link'];

                $manageSubscriptionPlanNumberOfDays = $row['number_of_days'];
                $manageSubscriptionPlanNumberOfGraceDays = $row['number_of_grace_days'];
                $manageSubscriptionPlanChargePerStudent = $row['charge_per_student'];
                $manageSubscriptionPlanIsSmsFree = $row['is_sms_free'];
                $manageSubscriptionPlanChargePerSms = $row['charge_per_sms'];
                $manageSubscriptionPlanIsPrepaid = $row['is_prepaid'];
                $manageSubscriptionPlanTaxRate = $row['tax_rate'];
                $manageSubscriptionPlanTaxTitle = $row['tax_title'];
                $manageSubscriptionPlanNumberOfActiveClients = $this->getNumberOfActiveClientsFromSubscriptionPlanId($manageSubscriptionPlanId);
                $manageSubscriptionPlanPrePaidNumberOfSms = $row['pre_paid_number_of_sms'];

                $isDeleted = $row['is_deleted'];

                $createdByAdminId = $row['created_by_main_id'];
                $createdByUserPrimeId = $user->getUserPrimeIdFromMainId($createdByAdminId);
                $createdByUserSubAccountType = "main";
                $createdByAdminName = $user->getOfficialUserName($createdByUserPrimeId, $createdByAdminId, $createdByUserSubAccountType);
                $createdByAdminHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByAdminId, $createdByUserSubAccountType);
                $createdByAdminImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByAdminId, $createdByUserSubAccountType);
                $createdByAdminAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByAdminId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfSubscriptionPlans = array(
                    '1' => $manageSubscriptionPlanId,
                    '2' => $manageSubscriptionPlanTitle,
                    '3' => $manageSubscriptionPlanAbb,
                    '4' => $manageSubscriptionPlanHasImage,
                    '5' => $manageSubscriptionPlanImageLink,
                    '6' => $isDeleted,
                    '7' => $createdByAdminName,
                    '8' => $createdByAdminHasImage,
                    '9' => $createdByAdminImageLink,
                    'a' => $createdByAdminAbb,
                    'b' => $createdByUserSubAccountType,
                    'c' => $dateCreated,
                    'd' => $dateModified,

                    'e' => $manageSubscriptionPlanNumberOfDays,
                    'f' => $manageSubscriptionPlanChargePerStudent,
                    'g' => $manageSubscriptionPlanChargePerSms,
                    'h' => $manageSubscriptionPlanTaxTitle,
                    'i' => $manageSubscriptionPlanTaxRate,

                    'j' => $manageSubscriptionPlanPrePaidNumberOfSms,
                    'k' => $manageSubscriptionPlanIsSmsFree,
                    'l' => $manageSubscriptionPlanIsPrepaid,
                    'm' => $manageSubscriptionPlanNumberOfActiveClients,
                    'n' => $manageSubscriptionPlanNumberOfGraceDays
                );
            }

            if (isset($responseListOfSubscriptionPlans)) {
                return $responseListOfSubscriptionPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualSubscriptionClient($subscriptionClientId)
    {
        try {
            $queryListOfSubscriptionClients = "SELECT subscription_client_id, school_id, is_active, has_school_bus_service, reason_for_deactivation, 
            current_subscription_plan_id, running_subscription_bill_id, employee_review_show_scores, employee_review_show, employee_review_interval, 
            has_employee_performance_reviews, main_school_admin_id, handler_main_id, created_by_main_id, date_created,has_private_server, 
            private_server_ip, private_server_user_name, private_server_pass, has_alumni_management, upi_id, gstin, has_chat, has_contacts, has_news, 
            reference_contact_name, reference_contact_phone_number, reference_contact_email FROM subscription_clients 
            where subscription_client_id = $subscriptionClientId ORDER BY date_created DESC;";
            $responseListOfSubscriptionClients = array();
            $user = new user();
            $school = new school();
            $stream = new stream();
            $schoolAdmin = new schoolAdmin();

            $resultListOfSubscriptionClients = mysqli_query($this->con, $queryListOfSubscriptionClients);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionClients)) {
                $clientId = $row['subscription_client_id'];
                $schoolId = $row['school_id'];
                $schoolIsActive = $row['is_active'];
                $hasSchoolBusService = $row['has_school_bus_service'];
                $reasonForDeactivation = $row['reason_for_deactivation'];
                $manageSubscriptionPlanId = $row['current_subscription_plan_id'];
                $billId = $row['running_subscription_bill_id'];
                $clientEmployeeReviewShowScores = $row['employee_review_show_scores'];
                $clientEmployeeReviewShow = $row['employee_review_show'];
                $clientEmployeeReviewInterval = $row['employee_review_interval'];
                $clientHasEmployeePerformanceReviews = $row['has_employee_performance_reviews'];

                $mainSchoolAdminUserAccountId = $row['main_school_admin_id'];
                $handlerMainUserAccountId = $row['handler_main_id'];
                $createdByMainUserAccountId = $row['created_by_main_id'];
                $dateCreated = $row['date_created'];

                $hasPrivateServer = $row['has_private_server'];
                if ($hasPrivateServer > 0) {
                    $privateServerIp = $row['private_server_ip'];
                    $privateServerUserName = $row['private_server_user_name'];
                    $privateServerPass = $row['private_server_pass'];
                } else {
                    $privateServerIp = "";
                    $privateServerUserName = "";
                    $privateServerPass = "";
                }

                $hasAlumniManagement = $row['has_alumni_management'];

                $upiId = $row['upi_id'];
                $gstin = $row['gstin'];
                $hasChat = $row['has_chat'];
                $hasContacts = $row['has_contacts'];
                $hasNews = $row['has_news'];

                $referenceContactName = $row['reference_contact_name'];
                $referenceContactPhoneNumber = $row['reference_contact_phone_number'];
                $referenceContactEmail = $row['reference_contact_email'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $schoolImageLink = "";
                }

                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                if ($guestSchoolHasImage > 0) {
                    $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);
                } else {
                    $guestSchoolImageLink = "";
                }
                $guestSchoolAddress = $school->getAddressFromGuestSchoolId($guestSchoolId);

                if ($schoolIsActive > 0) {
                    $reasonForDeactivation = "";
                }

                $streamId = $stream->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $manageSubscriptionPlanTitle = $this->getPlanTitleFromManageSubscriptionPlanId($manageSubscriptionPlanId);
                $manageSubscriptionPlanAbb = $this->getPlanAbbFromManageSubscriptionPlanId($manageSubscriptionPlanId);
                $manageSubscriptionPlanHasImage = $this->getPlanHasImageFromManageSubscriptionPlanId($manageSubscriptionPlanId);
                $manageSubscriptionPlanImageLink = $this->getPlanImageLinkFromSubscriptionPlanId($manageSubscriptionPlanId);
                $isPrePaid = $this->getIsPrepaidFromSubscriptionPlanId($manageSubscriptionPlanId);
                $numberOfDays = $this->getNumberOfPlanDaysFromSubscriptionPlanId($manageSubscriptionPlanId);
                $chargePerStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($manageSubscriptionPlanId);

                if ($isPrePaid > 0) {
                    $subscriptionPlanDescription = "Number of days - " . $numberOfDays . ". Charge per student - " . $chargePerStudent . ". Is prepaid - Yes";
                } else {
                    $subscriptionPlanDescription = "Number of days - " . $numberOfDays . ". Charge per student - " . $chargePerStudent . ". Is prepaid - No";
                }

                $billTitle = $this->getBillTitleFromSubscriptionBillId($billId);
                $billIsActive = $this->getIsActiveFromSubscriptionBillId($billId);
                $billIsOnGrace = $this->getIsOnGraceFromSubscriptionBillId($billId);
                $billIsOverDue = $this->getIsOverDueFromSubscriptionBillId($billId);
                $billNumberOfGraceDaysLeft = $this->getNumberOfGraceDaysLeftFromSubscriptionBillId($billId);
                $dateOfExpiry = $this->getDateOfExpiryFromSubscriptionBillId($billId);
                $dateOfGraceExpiry = $this->getDateOfGraceExpiryFromSubscriptionBillId($billId);

                $billChargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($manageSubscriptionPlanId);
                $billChargeForActiveStudents = $this->getChargeForActiveStudentsFromSubscriptionBillId($billId);
                $billNumberOfSmsSent = $this->getNumberOfSmsSentFromSubscriptionBillId($billId);
                $billChargePerSmsSent = $this->getChargePerSmsSentFromManageSubscriptionPlanId($manageSubscriptionPlanId);
                $billChargeForSmsSent = $this->getChargeForSmsSentFromSubscriptionBillId($billId);
                if ($billIsActive > 0) {
                    $subscriptionUsersCounterId = $this->getSubscriptionUsersCounterIdFromSubscriptionBillId($billId);
                    $billNumberOfApiCalls = $this->getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $billNumberOfActiveStudents = $this->getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    //$billNumberOfActiveStudents = $subscriptionUsersCounterId;
                    $billTotalSizeOfApiCalls = $this->getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                } else {
                    $billNumberOfApiCalls = 0;
                    $billTotalSizeOfApiCalls = 0;
                    $billNumberOfActiveStudents = $school->getNumberOfActiveStudentsFromSchoolId($schoolId);
                }

                if ($billIsActive == 0) {
                    $dateOfExpiry = getInTime($dateOfExpiry);
                    $dateOfGraceExpiry = getInTime($dateOfGraceExpiry);
                } else if ($billIsOnGrace == 1) {
                    $dateOfExpiry = getTimeAgo($dateOfExpiry);
                    $dateOfGraceExpiry = getInTime($dateOfGraceExpiry);
                } else if ($billIsOverDue == 1) {
                    $dateOfExpiry = getTimeAgo($dateOfExpiry);
                    $dateOfGraceExpiry = getTimeAgo($dateOfGraceExpiry);
                } else if ($billIsActive == 1) {
                    $dateOfExpiry = getInTime($dateOfExpiry);
                    $dateOfGraceExpiry = getInTime($dateOfGraceExpiry);
                }

                $billTotalBillPreTax = $this->getTotalBillPreTaxFromSubscriptionBillId($billId);
                $billTaxRate = $this->getTaxRateFromSubscriptionPlanId($manageSubscriptionPlanId);
                $billTaxTitle = $this->getTaxTitleFromSubscriptionPlanId($manageSubscriptionPlanId);
                $billTaxedAmount = $this->getTaxedAmountFromSubscriptionBillId($billId);
                $billTotalBillPostTax = $this->getTotalBillPostTaxFromSubscriptionBillId($billId);

                $clientNumberOfPlanDaysLeft = $this->getNumberOfPlanDaysLeftFromSubscriptionBillId($billId);

                $totalNumberOfStudents = $this->getTotalNumberOfStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfGuardians = $this->getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId);
                $totalNumberOfTeachers = $this->getTotalNumberOfTeachersFromPrimeSchoolId($schoolId);
                $totalNumberOfExStudents = $this->getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfStaff = $this->getTotalNumberOfStaffFromPrimeSchoolId($schoolId);
                $totalNumberOfPrincipals = $this->getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId);
                $totalNumberOfSchoolAdmins = $this->getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId);
                $totalNumberOfTrustees = $this->getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId);

                $totalNumberOfSmsActivatedStudents = $this->getTotalNumberOfSmsActivatedStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedGuardians = $this->getTotalNumberOfSmsActivatedGuardiansFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedTeachers = $this->getTotalNumberOfSmsActivatedTeachersFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedExStudents = $this->getTotalNumberOfSmsActivatedExStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedStaff = $this->getTotalNumberOfSmsActivatedStaffFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedPrincipals = $this->getTotalNumberOfSmsActivatedPrincipalsFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedSchoolAdmins = $this->getTotalNumberOfSmsActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
                $totalNumberOfSmsActivatedTrustees = $this->getTotalNumberOfSmsActivatedTrusteesFromPrimeSchoolId($schoolId);

                $totalNumberOfAppActivatedStudents = $this->getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedGuardians = $this->getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedTeachers = $this->getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedExStudents = $this->getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedStaff = $this->getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedPrincipals = $this->getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedSchoolAdmins = $this->getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
                $totalNumberOfAppActivatedTrustees = $this->getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId);

                $totalNumberOfOnlineStudents = $this->getTotalNumberOfOnlineStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlineGuardians = $this->getTotalNumberOfOnlineGuardiansFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlineTeachers = $this->getTotalNumberOfOnlineTeachersFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlineExStudents = $this->getTotalNumberOfOnlineExStudentsFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlineStaff = $this->getTotalNumberOfOnlineStaffFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlinePrincipals = $this->getTotalNumberOfOnlinePrincipalsFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlineSchoolAdmins = $this->getTotalNumberOfOnlineSchoolAdminsFromPrimeSchoolId($schoolId);
                $totalNumberOfOnlineTrustees = $this->getTotalNumberOfOnlineTrusteesFromPrimeSchoolId($schoolId);

                $clientTotalNumberOfSmsSent = $this->getTotalNumberOfSmsSentFromSubscriptionClientId($clientId);
                $clientTotalNumberOfFirebaseNotificationsSent = $this->getTotalNumberOfFirebaseNotificationsSentFromSubscriptionClientId($clientId);
                $clientTotalSizeOfFirebaseStorage = $this->getTotalSizeOfFirebaseStorageFromSubscriptionClientId($clientId);
                $clientTotalNumberOfApiCalls = $this->getTotalNumberOfApiCallsFromSubscriptionClientId($clientId);
                $clientTotalSizeOfApiCalls = $this->getTotalSizeOfApiCallsFromSubscriptionClientId($clientId);

                $clientTotalBilledAmount = $this->getTotalBilledAmountFromSubscriptionClientId($clientId);
                $clientTotalPaidAmount = $this->getTotalPaidAmountFromSubscriptionClientId($clientId);
                $clientTotalTaxedAmount = $this->getTotalTaxedAmountFromSubscriptionClientId($clientId);

                $mainSchoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($mainSchoolAdminUserAccountId);
                $mainSchoolAdminUserSubAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($mainSchoolAdminUserAccountId);
                $mainSchoolAdminName = $user->getOfficialUserName($mainSchoolAdminUserPrimeId, $mainSchoolAdminUserAccountId, $mainSchoolAdminUserSubAccountType);
                $mainSchoolAdminHasImage = $user->getOfficialUserHasPic($mainSchoolAdminUserPrimeId, $mainSchoolAdminUserAccountId, $mainSchoolAdminUserSubAccountType);
                $mainSchoolAdminImageLink = $user->getOfficialUserPic($mainSchoolAdminUserPrimeId, $mainSchoolAdminUserAccountId, $mainSchoolAdminUserSubAccountType);
                $mainSchoolAdminAbb = $user->getOfficialUserAbb($mainSchoolAdminUserPrimeId, $mainSchoolAdminUserAccountId, $mainSchoolAdminUserSubAccountType);
                $mainSchoolAdminPhoneNumber = $schoolAdmin->getSchoolAdminPhoneNumberFromSchoolAdminId($mainSchoolAdminUserAccountId);
                $mainSchoolAdminEmail = $schoolAdmin->getSchoolAdminEmailAddressFromSchoolAdminId($mainSchoolAdminUserAccountId);

                $handlerMainUserPrimeId = $user->getUserPrimeIdFromMainId($handlerMainUserAccountId);
                $handlerMainUserSubAccountType = $user->getUserSubAccountTypeFromMainId($handlerMainUserAccountId);
                $handlerMainName = $user->getOfficialUserName($handlerMainUserPrimeId, $handlerMainUserAccountId, $handlerMainUserSubAccountType);
                $handlerMainHasImage = $user->getOfficialUserHasPic($handlerMainUserPrimeId, $handlerMainUserAccountId, $handlerMainUserSubAccountType);
                $handlerMainImageLink = $user->getOfficialUserPic($handlerMainUserPrimeId, $handlerMainUserAccountId, $handlerMainUserSubAccountType);
                $handlerMainAbb = $user->getOfficialUserAbb($handlerMainUserPrimeId, $handlerMainUserAccountId, $handlerMainUserSubAccountType);
                $handlerMainPhoneNumber = $user->getMainPhoneNumberFromMainId($handlerMainUserAccountId);
                $handlerMainEmail = $user->getMainEmailAddressFromMainId($handlerMainUserAccountId);

                $createdByMainUserPrimeId = $user->getUserPrimeIdFromMainId($createdByMainUserAccountId);
                $createdByMainUserSubAccountType = $user->getUserSubAccountTypeFromMainId($createdByMainUserAccountId);
                $createdByMainName = $user->getOfficialUserName($createdByMainUserPrimeId, $createdByMainUserAccountId, $createdByMainUserSubAccountType);
                $createdByMainHasImage = $user->getOfficialUserHasPic($createdByMainUserPrimeId, $createdByMainUserAccountId, $createdByMainUserSubAccountType);
                $createdByMainImageLink = $user->getOfficialUserPic($createdByMainUserPrimeId, $createdByMainUserAccountId, $createdByMainUserSubAccountType);
                $createdByMainAbb = $user->getOfficialUserAbb($createdByMainUserPrimeId, $createdByMainUserAccountId, $createdByMainUserSubAccountType);
                $createdByMainPhoneNumber = $user->getMainPhoneNumberFromMainId($createdByMainUserAccountId);
                $createdByMainEmail = $user->getMainEmailAddressFromMainId($createdByMainUserAccountId);

                $dateCreated = getTimeAgo($dateCreated);

                $workingHoursStartTime = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                $workingHoursEndTime = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                $numberOfWorkingHours = $school->getNumberOfWorkingHoursFromPrimeSchoolId($schoolId);
                $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                $hasEmployeeChatRoom = $school->getHasEmployeeChatRoomFromSchoolId($schoolId);
                $hasTeacherChatRoom = $school->getHasTeacherChatRoomFromSchoolId($schoolId);
                $hasStaffChatRoom = $school->getHasStaffChatRoomFromSchoolId($schoolId);
                $hasExStudentChatRoom = $school->getHasExStudentChatRoomFromSchoolId($schoolId);

                $exStudentProofTitle = $school->getExStudentProofTitleFromSchoolId($schoolId);
                $exStudentProofDescription = $school->getExStudentProofDescriptionFromSchoolId($schoolId);

                $responseListOfSubscriptionClients = array(
                    '1' => $clientId,/*manage_subscription_client_id*/

                    '2' => $guestSchoolId,
                    '3' => $guestSchoolTitle,
                    '4' => $guestSchoolAbb,
                    '5' => $guestSchoolHasImage,
                    '6' => $guestSchoolImageLink,

                    '7' => $schoolId,
                    '8' => $schoolTitle,
                    '9' => $schoolAbb,
                    'a' => $schoolHasImage,
                    'b' => $schoolImageLink,
                    'c' => $schoolIsActive,

                    'd' => $streamTitle,
                    'e' => $streamAbb,
                    'f' => $streamHasImage,
                    'g' => $streamImageLink,

                    'h' => $manageSubscriptionPlanId,
                    'i' => $manageSubscriptionPlanTitle,
                    'j' => $manageSubscriptionPlanAbb,
                    'k' => $manageSubscriptionPlanHasImage,
                    'l' => $manageSubscriptionPlanImageLink,

                    'm' => $billId,
                    'n' => $billTitle,
                    'o' => $billIsActive, /*0 not activated yet, 1 active, 2 expired*/
                    'p' => $billIsOnGrace,
                    'q' => $billIsOverDue,
                    'r' => $billNumberOfGraceDaysLeft,
                    's' => $billNumberOfActiveStudents,
                    't' => $billChargePerActiveStudent,
                    'u' => $billChargeForActiveStudents,
                    'v' => $billNumberOfSmsSent,
                    'w' => $billChargePerSmsSent,
                    'x' => $billChargeForSmsSent,
                    'y' => $billNumberOfApiCalls,
                    'z' => $billTotalSizeOfApiCalls,

                    'a1' => $dateOfExpiry,
                    'a2' => $dateOfGraceExpiry,

                    'a3' => $billTotalBillPreTax,
                    'a4' => $billTaxRate,
                    'a5' => $billTaxTitle,
                    'a6' => $billTaxedAmount,
                    'a7' => $billTotalBillPostTax,
                    'a8' => $clientNumberOfPlanDaysLeft,

                    'a9' => $clientTotalNumberOfSmsSent,
                    'b1' => $clientTotalNumberOfFirebaseNotificationsSent,
                    'b2' => $clientTotalSizeOfFirebaseStorage,
                    'b3' => $clientTotalNumberOfApiCalls,
                    'b4' => $clientTotalSizeOfApiCalls,

                    'b5' => $clientTotalBilledAmount,
                    'b6' => $clientTotalPaidAmount,
                    'b7' => $clientTotalTaxedAmount,

                    'b8' => $clientEmployeeReviewShowScores,
                    'b9' => $clientEmployeeReviewInterval,

                    'c1' => $totalNumberOfStudents,
                    'c2' => $totalNumberOfGuardians,
                    'c3' => $totalNumberOfTeachers,
                    'c4' => $totalNumberOfExStudents,
                    'c5' => $totalNumberOfStaff,
                    'c6' => $totalNumberOfPrincipals,
                    'c7' => $totalNumberOfSchoolAdmins,
                    'c8' => $totalNumberOfTrustees,

                    'c9' => $totalNumberOfAppActivatedStudents,
                    'd1' => $totalNumberOfAppActivatedGuardians,
                    'd2' => $totalNumberOfAppActivatedTeachers,
                    'd3' => $totalNumberOfAppActivatedExStudents,
                    'd4' => $totalNumberOfAppActivatedStaff,
                    'd5' => $totalNumberOfAppActivatedPrincipals,
                    'd6' => $totalNumberOfAppActivatedSchoolAdmins,
                    'd7' => $totalNumberOfAppActivatedTrustees,

                    'd8' => $totalNumberOfOnlineStudents,
                    'd9' => $totalNumberOfOnlineGuardians,
                    'e1' => $totalNumberOfOnlineTeachers,
                    'e2' => $totalNumberOfOnlineExStudents,
                    'e3' => $totalNumberOfOnlineStaff,
                    'e4' => $totalNumberOfOnlinePrincipals,
                    'e5' => $totalNumberOfOnlineSchoolAdmins,
                    'e6' => $totalNumberOfOnlineTrustees,

                    'e7' => $totalNumberOfSmsActivatedStudents,
                    'e8' => $totalNumberOfSmsActivatedGuardians,
                    'e9' => $totalNumberOfSmsActivatedTeachers,
                    'f1' => $totalNumberOfSmsActivatedExStudents,
                    'f2' => $totalNumberOfSmsActivatedStaff,
                    'f3' => $totalNumberOfSmsActivatedPrincipals,
                    'f4' => $totalNumberOfSmsActivatedSchoolAdmins,
                    'f5' => $totalNumberOfSmsActivatedTrustees,

                    'f6' => $mainSchoolAdminUserAccountId,
                    'f7' => $mainSchoolAdminName,
                    'f8' => $mainSchoolAdminPhoneNumber,
                    'f9' => $mainSchoolAdminEmail,
                    'g1' => $mainSchoolAdminAbb,
                    'g2' => $mainSchoolAdminHasImage,
                    'g3' => $mainSchoolAdminImageLink,

                    'g4' => $handlerMainUserAccountId,
                    'g5' => $handlerMainName,
                    'g6' => $handlerMainPhoneNumber,
                    'g7' => $handlerMainEmail,
                    'g8' => $handlerMainAbb,
                    'g9' => $handlerMainHasImage,
                    'h1' => $handlerMainImageLink,

                    'h2' => $createdByMainUserAccountId,
                    'h3' => $createdByMainName,
                    'h4' => $createdByMainPhoneNumber,
                    'h5' => $createdByMainEmail,
                    'h6' => $createdByMainAbb,
                    'h7' => $createdByMainHasImage,
                    'h8' => $createdByMainImageLink,

                    'h9' => $dateCreated,
                    'i1' => $reasonForDeactivation,
                    'i2' => $hasSchoolBusService,

                    'i3' => $workingHoursStartTime,
                    'i4' => $workingHoursEndTime,
                    'i5' => $numberOfWorkingHours,
                    'i6' => $schoolDoctorName,
                    'i7' => $schoolDoctorPhoneNumber,

                    'i8' => $hasEmployeeChatRoom,
                    'i9' => $hasTeacherChatRoom,
                    'j1' => $hasStaffChatRoom,
                    'j2' => $hasExStudentChatRoom,

                    'j3' => $exStudentProofTitle,
                    'j4' => $exStudentProofDescription,
                    'j5' => $guestSchoolAddress,
                    'j6' => $subscriptionPlanDescription,
                    'j7' => $clientEmployeeReviewShow,
                    'j8' => $clientHasEmployeePerformanceReviews,

                    'j9' => $hasPrivateServer,
                    'k1' => $privateServerIp,
                    'k2' => $privateServerUserName,
                    'k3' => $privateServerPass,
                    'k4' => $hasAlumniManagement,

                    'k5' => $upiId,
                    'k6' => $gstin,
                    'k7' => $hasChat,
                    'k8' => $hasContacts,
                    'k9' => $hasNews,

                    'l1' => $referenceContactName,
                    'l2' => $referenceContactPhoneNumber,
                    'l3' => $referenceContactEmail
                );
            }

            if (isset($responseListOfSubscriptionClients)) {
                return $responseListOfSubscriptionClients;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendEmailAppDeactivated($to, $reasonForDeactivation)
    {
        $subject = "Aya services de activated !";
        $htmlContent = '
        <html>
        <head>
            <title>"Aya services de activated</title>
        </head>
        <body>
            <h1>The Aya app and other services related to the app have been disabled. 
            Please contact us immediately if this was unexpected.</h1>
            <h2>Reason for deactivation - </h2>
            <h2><?php echo $reasonForDeactivation ?></h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name:</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($to, $subject, $htmlContent, $headers)):
            $successMsg = 'Email has sent successfully.';
        else:
            $errorMsg = 'Email sending fail.';
        endif;
    }

    private function sendEmailAppActivated($to)
    {
        $subject = "Aya services activated !";
        $htmlContent = '
        <html>
        <head>
            <title>"Aya services activated</title>
        </head>
        <body>
            <h1>The Aya app and other services related to the app have been enabled</h1>
            <h2>Reason for deactivation - </h2>
            <h2><?php echo $reasonForDeactivation ?></h2>
            <table cellspacing="0" style="border: 2px dashed #FB4314; width: 300px; height: 200px;">
                <tr>
                    <th>Name:</th><td>Aayaa</td>
                </tr>
                <tr style="background-color: #e0e0e0;">
                    <th>Email:</th><td>support@shamik.app</td>
                </tr>
                <tr>
                    <th>Website:</th><td><a href="http://www.aayaa.in">www.aayaa.in</a></td>
                </tr>
            </table>
        </body>
        </html>';

        // Set content-type header for sending HTML email
        $headers = "MIME-Version: 1.0" . "\r\n";
        $headers .= "Content-type:text/html;charset=UTF-8" . "\r\n";

        // Additional headers
        $headers .= 'From: Aya School<support@shamik.app>' . "\r\n";
        $headers .= 'Cc: support@shamik.app' . "\r\n";
        $headers .= 'Bcc: support@shamik.app' . "\r\n";

        // Send email
        if (mail($to, $subject, $htmlContent, $headers)):
            $successMsg = 'Email has sent successfully.';
        else:
            $errorMsg = 'Email sending fail.';
        endif;
    }

    private function notifySchoolAdminsAndTrusteesOfAppDeactivation($subscriptionClientId, $reasonForDeactivation)
    {
        try {
            $school = new school();
            $user = new user();

            $typeId = "billing";
            $userIsPrime = true;

            $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $contentTitle = "The Aya app and other services related to the app have been disabled. 
            Please contact us immediately if this was unexpected - Aya services deactivated";
            $contentText = "Reason for deactivation - " . $reasonForDeactivation;

            $messageHasImage = 0;
            $messageImageLink = "";

            $sendSms = true;

            $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

            if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
            where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
            $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
            while ($row = mysqli_fetch_array($resultListOfTrustees)) {
                $trusteeId = $row['trustee_id'];
                $trusteeUserPrimeId = $row['user_prime_id'];
                $trusteeUserSubAccountType = $row['user_sub_account_type'];
                $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

                $trusteeEmail = $user->getEmailIdFromUserId($trusteeUserId);
                $this->sendEmailAppDeactivated($trusteeEmail, $reasonForDeactivation);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $trusteeUserId,
                    $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                    $trusteeUserSubAccountType);
            }

            $isDeleted = 0;
            $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
            where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
            $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
                $schoolAdminId = $row['school_admin_id'];
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
                $this->sendEmailAppDeactivated($schoolAdminEmail, $reasonForDeactivation);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $schoolAdminUserId,
                    $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                    $schoolAdminUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyMainsOfAppDeactivation($subscriptionClientId, $userAccountId, $reasonForDeactivation)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = $mainUserName . " has disabled services for the school " . $schoolTitle . " - Aya services deactivated";
        $contentText = "Reason for deactivation - " . $reasonForDeactivation;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainUsersOfNewSubscriptionPlanCreation($planTitle, $planHasImage, $planImageLink, $numberOfDays,
                                                                  $chargePerStudent, $isSmsFree, $chargePerSms, $isPrepaid,
                                                                  $taxTitle, $taxRate, $mainUserSchoolId,
                                                                  $userAccountId, $numberOfGraceDays)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $contentTitle = $mainUserName . " has created a new subscription plan titled ' " . $planTitle . " ' - New subscription plan";
        $contentText = "Number of plan days - " . $numberOfDays;

        $lines = array();
        $lines[0] = "Title - " . $planTitle;
        $lines[1] = "Number of days - " . $numberOfDays;
        $lines[2] = "Charge per student - " . $chargePerStudent . " ₹";
        $lines[3] = "Is sms free - " . $isSmsFree;
        $lines[4] = "Charge per sms - " . $chargePerSms . " ₹";
        $lines[5] = "Is pre paid " . $isPrepaid;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[7] = "Number of grace days - " . $numberOfGraceDays;

        if ($planHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $planImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($mainUserSchoolId);

                $this->sendInBoxNotification($typeId, $mainUserSchoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                    $mainUserPrimeId, $mainId, $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainUsersOfSubscriptionPlanDeleted($planTitle, $planHasImage, $planImageLink,
                                                              $numberOfDays, $chargePerStudent, $isSmsFree,
                                                              $chargePerSms, $prePaidNumberOfSms, $isPrepaid,
                                                              $taxTitle, $taxRate, $mainUserSchoolId, $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $contentTitle = $mainUserName . " has the subscription plan titled ' " . $planTitle . " ' - Subscription plan deleted";
        $contentText = "";

        $lines = array();
        $lines[0] = "Title - " . $planTitle;
        $lines[1] = "Number of days - " . $numberOfDays;
        $lines[2] = "Charge per student - " . $chargePerStudent . " ₹";
        $lines[3] = "Is sms free - " . $isSmsFree;
        $lines[4] = "Charge per sms - " . $chargePerSms . " ₹";
        $lines[5] = "Is pre paid " . $isPrepaid;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[8] = "Pre paid number of sms - " . $prePaidNumberOfSms;

        if ($planHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $planImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($mainUserSchoolId);

                $this->sendInBoxNotification($typeId, $mainUserSchoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                    $mainUserPrimeId, $mainId, $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainUsersOfSubscriptionPlanChanges($planTitle, $planHasImage, $planImageLink,
                                                              $numberOfDays, $chargePerStudent, $isSmsFree,
                                                              $chargePerSms, $prePaidNumberOfSms,
                                                              $isPrepaid, $taxTitle, $taxRate, $mainUserSchoolId,
                                                              $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $contentTitle = $mainUserName . " has made some changes to the subscription plan titled ' " . $planTitle . " ' - Subscription plan changed";
        $contentText = "";

        $lines = array();
        $lines[0] = "Title - " . $planTitle;
        $lines[1] = "Number of days - " . $numberOfDays;
        $lines[2] = "Charge per student - " . $chargePerStudent . " ₹";
        $lines[3] = "Is sms free - " . $isSmsFree;
        $lines[4] = "Charge per sms - " . $chargePerSms . " ₹";
        $lines[5] = "Is pre paid " . $isPrepaid;
        $lines[6] = "Tax title - " . $taxTitle;
        $lines[7] = "Tax rate - " . $taxRate;
        $lines[8] = "Pre paid number of sms - " . $prePaidNumberOfSms;

        if ($planHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $planImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($mainUserSchoolId);

                $this->sendInBoxNotification($typeId, $mainUserSchoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                    $mainUserPrimeId, $mainId, $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainUserOfNewPrimeSchoolCreation($schoolId, $referenceContactName, $subscriptionPlanId,
                                                            $userSchoolId, $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($subscriptionPlanId);

        $contentTitle = $mainUserName . " has created a prime account for the school " . $schoolTitle . " - New prime school";
        $contentText = $referenceContactName . " is the reference contact name and the school was created with subscription plan titled - " . $planTitle;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;
        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $schoolTitle = $school->getPrimeSchoolTitle($userSchoolId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $userSchoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainUsersOfNewClientAdded($schoolId, $subscriptionPlanId, $userSchoolId, $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($subscriptionPlanId);

        $contentTitle = $mainUserName . " has created a prime account for the school " . $schoolTitle . " - New prime school";
        $contentText = "The school was created with subscription plan titled - " . $planTitle;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;
        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $schoolTitle = $school->getPrimeSchoolTitle($userSchoolId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $userSchoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainUserOfSubscriptionClientUpdated($subscriptionClientId, $trackEmployeeLocationDuringWorkingHours,
                                                               $hasEmployeePerformanceReviews, $employeeReviewShowScores,
                                                               $employeeReviewInterval, $referenceContactName, $referenceContactPhoneNumber,
                                                               $referenceContactEmail, $hasSchoolBusService,
                                                               $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                                                               $userSchoolId, $userAccountId, $employeeReviewShow)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = $mainUserName . " has made some changes to the subscription client titled ' " . $schoolTitle . " ' - Subscription client changed";
        $contentText = "";

        $lines = array();
        $lines[0] = "School - " . $schoolTitle;
        $lines[1] = "Track employee location - " . $trackEmployeeLocationDuringWorkingHours;
        $lines[2] = "Employee has performance review - " . $hasEmployeePerformanceReviews;
        $lines[3] = "Employee show review scores - " . $employeeReviewShowScores;
        $lines[4] = "Employee review interval - " . $employeeReviewInterval;
        $lines[5] = "Ref name - " . $referenceContactName;
        $lines[6] = "Ref phone number - " . $referenceContactPhoneNumber;
        $lines[7] = "Ref email - " . $referenceContactEmail;
        $lines[8] = "Has school bus service - " . $hasSchoolBusService;
        $lines[9] = "Auto confirm employee location attendance - " . $autoConfirmEmployeeLocationAttendance;
        $lines[10] = "Auto confirm student location attendance - " . $autoConfirmStudentLocationAttendance;
        $lines[11] = "Employee show review - " . $employeeReviewShow;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($userSchoolId);

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $this->sendInBoxNotification($typeId, $userSchoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                    $mainUserPrimeId, $mainId, $mainUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsAndTrusteesOfPaymentReceivedFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);

        $contentTitle = "Your payment for the bill titled ' " . $billTitle . " ' was received by us  - Bill payment received";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
         where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
        while ($row = mysqli_fetch_array($resultListOfTrustees)) {
            $trusteeId = $row['trustee_id'];
            $trusteeUserPrimeId = $row['user_prime_id'];
            $trusteeUserSubAccountType = $row['user_sub_account_type'];
            $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $trusteeUserId,
                $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                $trusteeUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }
    }

    private function notifyMainUsersOfPaymentReceivedFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId,
                                                                            $userSchoolId, $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $contentTitle = $mainUserName . " has reported to have received the payment for the bill titled '" . $billTitle . "' - Payment received";
        $contentText = "The payment was for the school " . $schoolTitle;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($userSchoolId);

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $userSchoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifySchoolAdminsAndTrusteesOfBillNotFinalFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);

        $contentTitle = "Could not accept your payment for the bill titled ' " . $billTitle . " ' as the bill is not yet final  - Bill payment failed";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
        while ($row = mysqli_fetch_array($resultListOfTrustees)) {
            $trusteeId = $row['trustee_id'];
            $trusteeUserPrimeId = $row['user_prime_id'];
            $trusteeUserSubAccountType = $row['user_sub_account_type'];
            $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $trusteeUserId,
                $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                $trusteeUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }
    }

    private function notifyMainUsersOfPaymentOfBillNotFinalFromSubscriptionBillId($subscriptionClientId, $subscriptionBillId, $userSchoolId,
                                                                                  $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $contentTitle = $mainUserName . " could not accept the payment for the bill titled ' " . $billTitle . " ' as the bill was not yet final  - Bill payment failed";
        $contentText = "The payment was for the school " . $schoolTitle;

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolTitle = $school->getPrimeSchoolTitle($userSchoolId);

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $userSchoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainAndSchoolAdminOfSchoolServicesActivated($schoolId, $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The Aya app and other services related to the app have been enabled - Aya services activated";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
        while ($row = mysqli_fetch_array($resultListOfTrustees)) {
            $trusteeId = $row['trustee_id'];
            $trusteeUserPrimeId = $row['user_prime_id'];
            $trusteeUserSubAccountType = $row['user_sub_account_type'];
            $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

            $trusteeEmail = $user->getEmailIdFromUserId($trusteeUserId);
            $this->sendEmailAppActivated($trusteeEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $trusteeUserId,
                $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                $trusteeUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = $mainUserName . " has enabled services for the school " . $schoolTitle . " - Aya services activated";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainAndSchoolAdminOfSchoolServicesDeactivated($schoolId, $userAccountId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The Aya app and other services related to the app have been disabled - Aya services deactivated";
        $contentText = "If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
        while ($row = mysqli_fetch_array($resultListOfTrustees)) {
            $trusteeId = $row['trustee_id'];
            $trusteeUserPrimeId = $row['user_prime_id'];
            $trusteeUserSubAccountType = $row['user_sub_account_type'];
            $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

            $trusteeEmail = $user->getEmailIdFromUserId($trusteeUserId);
            $this->sendEmailAppActivated($trusteeEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $trusteeUserId,
                $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                $trusteeUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $mainUserName = $user->getMainFullNameFromMainId($userAccountId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = $mainUserName . " has disabled services for the school " . $schoolTitle . " - Aya services deactivated";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = true;

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            if ($mainId == $userAccountId) {
                /*Do nothing*/
            } else {
                $mainUserPrimeId = $row['user_prime_id'];
                $mainUserSubAccountType = $row['user_sub_account_type'];
                $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

                $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $mainUserId,
                    $userIsPrime, $mainUserPrimeId, $mainId,
                    $mainUserSubAccountType);
            }
        }
    }

    private function notifyMainAndSchoolAdminOfGracePeriodReduction($subscriptionClientId, $numberOfGraceDaysLeft)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "You Aya app plan has expired. You are now on grace period. The app will be deactivated in " . $numberOfGraceDaysLeft . " days  - Grace period reduction";
        $contentText = "If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The grace period for the school " . $schoolTitle . " is now down to " . $numberOfGraceDaysLeft . " days - Grace period reduction";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfGracePeriodOver($subscriptionClientId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "You Aya app plan has expired and grace period is also over. The app and related services will be deactivated now. - Grace period over";
        $contentText = "If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The grace period for the school " . $schoolTitle . " is now over. Please manually deactivate the app for the school - Grace period over";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPlanExpiry($subscriptionClientId, $billedSubscriptionPlanId, $billTitle)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($billedSubscriptionPlanId);

        $contentTitle = "Your current plan for the bill titled '" . $billTitle . "' has now expired. - Plan expired";
        $contentText = "The plan was titled - " . $planTitle . ". If you have queued another plan it will commence now. If not you will be on grace period.
        If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The plan for the school " . $schoolTitle . " is now expired. - Plan expired";
        $contentText = "If plan not queued contact school for renewal.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type  from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    public function notifyMainOfStudentLimitReached($subscriptionClientId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The institute " . $schoolTitle . " has reached the Free-25 student limit. - Limit reached";
        $contentText = "Contact school for renewal.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type  from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfGracePeriodCommencement($subscriptionClientId, $billTitle,
                                                                       $numberOfGraceDaysLeft)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Your current plan for the bill titled '" . $billTitle . "' has now expired. - Grace period commencement";
        $contentText = "Since you do not  have a plan queued up, You are now on a grace period of " . $numberOfGraceDaysLeft . " days. 
        App and related services will be deactivated after the grace period is over.
        If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "The plan for the school " . $schoolTitle . " is now expired. The school is now on grace period of " . $numberOfGraceDaysLeft . " days - Grace period commencement";
        $contentText = "If plan not queued contact school for renewal.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPostPaidBillActive($billTitle, $schoolId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Your post paid Aya plan for the bill titled '" . $billTitle . "' is now active. - Bill active";
        $contentText = "If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Post paid Aya plan for the bill titled '" . $billTitle . "' for the school " . $schoolTitle . " is now active. - Bill active";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPrePaidBillActive($billTitle, $schoolId)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Your pre paid Aya plan for the bill titled '" . $billTitle . "' is now active. - Bill active";
        $contentText = "If this is unexpected, Please contact us immediately";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                $schoolAdminUserSubAccountType);
        }

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Pre paid Aya plan for the bill titled '" . $billTitle . "' for the school " . $schoolTitle . " is now active. - Bill active";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserId,
                $userIsPrime, $mainUserPrimeId, $mainId,
                $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfFinalPostPaidBill($chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax,
                                                                 $taxedAmount, $totalBillPostTax, $subscriptionBillId,
                                                                 $numberOfActiveStudents, $chargePerActiveStudent,
                                                                 $totalNumberOfSmsSent, $taxRate)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $billTitle = $this->getBillTitleFromSubscriptionBillId($subscriptionBillId);
        $subscriptionClientId = $this->getSubscriptionClientIdFromSubscriptionBillId($subscriptionBillId);
        $schoolId = $this->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Your post paid plan bill for Aya app is finalized. The total is " . $totalBillPostTax . " ₹ - Final bill";
        $contentText = "If you notice any irregularities, Please contact us as soon as possible.";

        $lines = array();
        $lines[0] = "Title - " . $billTitle;
        $lines[1] = "Charge per active student - " . $chargePerActiveStudent . " ₹";
        $lines[2] = "Number of active student - " . $numberOfActiveStudents;
        $lines[3] = "Charge for active student - " . $chargeForActiveStudents . " ₹";
        $lines[4] = "Total number of sms sent - " . $totalNumberOfSmsSent;
        $lines[5] = "Charge for sms sent - " . $chargeForSmsSent . " ₹";
        $lines[6] = "Total bill pre tax - " . $totalBillPreTax . " ₹";
        $lines[7] = "Tax rate - " . $taxRate . "%";
        $lines[8] = "Taxed amount - " . $taxedAmount;
        $lines[9] = "Final total - " . $totalBillPostTax . " ₹";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $$this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $schoolAdminUserId, $userIsPrime,
                $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
        }

        $contentTitle = "Post paid plan bill of Aya app for the school " . $schoolTitle . " is finalized. The total is " . $totalBillPostTax . " ₹ - Final bill";
        $contentText = "The bill is titled " . $billTitle . ". Please collect it as soon as possible.";

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];

            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userSchoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);

            $this->sendInBoxNotification($typeId, $userSchoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                $mainUserPrimeId, $mainId, $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPrePaidToBeActivatedAfterBillPayment($billTitle, $schoolId, $subscriptionPlanId, $prePaidNumberOfStudents,
                                                                                    $chargeForActiveStudents, $chargeForSmsSent, $totalBillPreTax,
                                                                                    $taxedAmount, $totalBillPostTax, $numberOfPlanDaysLeft, $numberOfGraceDaysLeft)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Your pre paid plan bill for Aya app is finalized. The total is " . $totalBillPostTax . " ₹ - Final bill";
        $contentText = "The app and other related services will be activated post payment of the bill. If you notice any irregularities, Please contact us as soon as possible.";

        $taxRate = $this->getTaxRateFromSubscriptionPlanId($subscriptionPlanId);
        $chargePerActiveStudent = $this->getChargePerActiveStudentFromManageSubscriptionPlanId($subscriptionPlanId);
        $totalNumberOfSmsSent = $this->getPrePaidNumberOfSmsFromSubscriptionPlanId($subscriptionPlanId);

        $lines = array();
        $lines[0] = "Title - " . $billTitle;
        $lines[1] = "Charge per active student - " . $chargePerActiveStudent . " ₹";
        $lines[2] = "Number of active student - " . $prePaidNumberOfStudents;
        $lines[3] = "Charge for active student - " . $chargeForActiveStudents . " ₹";
        $lines[4] = "Number of sms allotted - " . $totalNumberOfSmsSent;
        $lines[5] = "Charge for sms sent - " . $chargeForSmsSent . " ₹";
        $lines[6] = "Total bill pre tax - " . $totalBillPreTax . " ₹";
        $lines[7] = "Tax rate - " . $taxRate . "%";
        $lines[8] = "Taxed amount - " . $taxedAmount;
        $lines[9] = "Final total - " . $totalBillPostTax . " ₹";
        $lines[10] = "Number of plan days left - " . $numberOfPlanDaysLeft;
        $lines[11] = "Number of grace days left - " . $numberOfGraceDaysLeft;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $$this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $schoolAdminUserId, $userIsPrime,
                $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
        }

        $contentTitle = "Pre paid plan bill of Aya app for the school " . $schoolTitle . " is finalized. The total is " . $totalBillPostTax . " ₹ - Final bill";
        $contentText = "The bill is titled " . $billTitle . ". Please collect it as soon as possible.";

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];

            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userSchoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);

            $this->sendInBoxNotification($typeId, $userSchoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                $mainUserPrimeId, $mainId, $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPostPaidToBeActivatedAfterCurrentBillPlanExpires($billTitle, $schoolId, $subscriptionPlanId,
                                                                                                $chargeForActiveStudents, $chargeForSmsSent,
                                                                                                $numberOfPlanDaysLeft, $numberOfGraceDaysLeft)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($subscriptionPlanId);

        $contentTitle = "Your post paid plan bill for Aya app has been created. 
        The plan is not activated yet since your current plan has not expired yet. Bill title '" . $billTitle . "'' - Post paid bill created";
        $contentText = "Since the plan selected by you is post paid, Your final bill will be received at the end of billing period.
         If you notice any irregularities, Please contact us as soon as possible.";

        $lines = array();
        $lines[0] = "Bill title - " . $billTitle;
        $lines[1] = "Plan title - " . $planTitle . " ₹";
        $lines[2] = "Charge for active student - " . $chargeForActiveStudents . " ₹";
        $lines[3] = "Charge for sms sent - " . $chargeForSmsSent . " ₹";
        $lines[4] = "Number of plan days left - " . $numberOfPlanDaysLeft;
        $lines[5] = "Number of grace days left - " . $numberOfGraceDaysLeft;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $$this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $schoolAdminUserId, $userIsPrime,
                $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
        }

        $contentTitle = "Post paid plan bill of Aya app for the school " . $schoolTitle . " is created. The title of the bill is " . $billTitle . " - Post paid bill created";
        $contentText = "";

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];

            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userSchoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);

            $this->sendInBoxNotification($typeId, $userSchoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                $mainUserPrimeId, $mainId, $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPrePaidToBeActivatedAfterBillPaymentAndThereIsActivePlanInProcess($billTitle, $schoolId, $subscriptionPlanId,
                                                                                                                 $prePaidNumberOfStudents, $chargeForActiveStudents,
                                                                                                                 $chargeForSmsSent, $totalBillPreTax,
                                                                                                                 $taxedAmount, $totalBillPostTax,
                                                                                                                 $numberOfPlanDaysLeft, $numberOfGraceDaysLeft)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($subscriptionPlanId);

        $contentTitle = "Your pre paid plan bill for Aya app has been created. 
        The plan is not activated yet since your current plan has not expired yet. Bill title '" . $billTitle . "'' - Pre paid bill created";
        $contentText = "Since the plan selected by you is post paid, Your final bill will be received at the end of billing period.
         If you notice any irregularities, Please contact us as soon as possible.";

        $lines = array();
        $lines[0] = "Bill title - " . $billTitle;
        $lines[1] = "Plan title - " . $planTitle . " ₹";
        $lines[1] = "Pre paid number of students - " . $prePaidNumberOfStudents;
        $lines[3] = "Charge for active student - " . $chargeForActiveStudents . " ₹";
        $lines[4] = "Charge for sms sent - " . $chargeForSmsSent . " ₹";
        $lines[4] = "Total bill pre tax - " . $totalBillPreTax . " ₹";
        $lines[4] = "Taxed amount - " . $taxedAmount . " ₹";
        $lines[4] = "Total bill post tax - " . $totalBillPostTax . " ₹";
        $lines[5] = "Number of plan days left - " . $numberOfPlanDaysLeft;
        $lines[6] = "Number of grace days left - " . $numberOfGraceDaysLeft;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $$this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $schoolAdminUserId, $userIsPrime,
                $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
        }

        $contentTitle = "Pre paid plan bill of Aya app for the school " . $schoolTitle . " is created. The title of the bill is " . $billTitle . " - Pre paid bill created";
        $contentText = "";

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];

            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userSchoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);

            $this->sendInBoxNotification($typeId, $userSchoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                $mainUserPrimeId, $mainId, $mainUserSubAccountType);
        }
    }

    private function notifyMainAndSchoolAdminOfPostPaidToBeActivatedAfterCurrentBillPlanExpiresAndThatBillIsPaid($billTitle, $schoolId, $subscriptionPlanId,
                                                                                                                 $chargeForActiveStudents, $chargeForSmsSent,
                                                                                                                 $numberOfPlanDaysLeft, $numberOfGraceDaysLeft)
    {
        $school = new school();
        $user = new user();

        $typeId = "billing";
        $userIsPrime = true;

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $planTitle = $this->getPlanTitleFromManageSubscriptionPlanId($subscriptionPlanId);

        $contentTitle = "Your post paid plan bill for Aya app has been created. 
        The plan is not activated yet since your current plan has not expired yet. Bill title '" . $billTitle . "'' - Post paid bill created";
        $contentText = "Since the plan selected by you is post paid, Your final bill will be received at the end of billing period.
         If you notice any irregularities, Please contact us as soon as possible.";

        $lines = array();
        $lines[0] = "Bill title - " . $billTitle;
        $lines[1] = "Plan title - " . $planTitle . " ₹";
        $lines[2] = "Charge for active student - " . $chargeForActiveStudents . " ₹";
        $lines[3] = "Charge for sms sent - " . $chargeForSmsSent . " ₹";
        $lines[4] = "Number of plan days left - " . $numberOfPlanDaysLeft;
        $lines[5] = "Number of grace days left - " . $numberOfGraceDaysLeft;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
        where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
            $schoolAdminId = $row['school_admin_id'];
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

            $schoolAdminEmail = $user->getEmailIdFromUserId($schoolAdminUserId);
            $this->sendEmailAppActivated($schoolAdminEmail);

            $$this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $schoolAdminUserId, $userIsPrime,
                $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
        }

        $contentTitle = "Post paid plan bill of Aya app for the school " . $schoolTitle . " is created. The title of the bill is " . $billTitle . " - Post paid bill created";
        $contentText = "";

        $isDeleted = 0;
        $queryListOfMain = "select main_id, user_prime_id, user_sub_account_type from prime_main 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfMain = mysqli_query($this->con, $queryListOfMain);
        while ($row = mysqli_fetch_array($resultListOfMain)) {
            $mainId = $row['main_id'];

            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userSchoolId = $user->getSchoolIdFromUserPrimeId($mainUserPrimeId);

            $this->sendInBoxNotification($typeId, $userSchoolId, $schoolTitle, $contentTitle, $contentText,
                $lines, $hasLargeIcon, $largeIconLink, $mainUserId, $userIsPrime,
                $mainUserPrimeId, $mainId, $mainUserSubAccountType);
        }
    }

    private function sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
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
        $largeIconAbb = "Bil";
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "critical";
        $lines = array();
        $groupTag = "billing";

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
            $largeIconAbb = "Bil";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "critical";
            $groupTag = "billing";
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

    public function selectAllSubscriptionPlans()
    {
        try {
            $isDeleted = 0;
            $queryListOfSubscriptionPlans = "select subscription_plan_id, plan_title, plan_has_image, plan_image_link, 
            plan_abb, number_of_days, charge_per_student, is_prepaid from subscription_plans where is_deleted = $isDeleted
            order by plan_title asc;";
            $responseListOfSubscriptionPlans = array();

            $resultListOfSubscriptionPlans = mysqli_query($this->con, $queryListOfSubscriptionPlans);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionPlans)) {
                $subscriptionPlanId = $row['subscription_plan_id'];
                $subscriptionPlanTitle = $row['plan_title'];
                $subscriptionPlanHasImage = $row['plan_has_image'];
                $subscriptionPlanImageLink = $row['plan_image_link'];
                $subscriptionPlanAbb = $row['plan_abb'];
                $numberOfDays = $row['number_of_days'];
                $chargePerStudent = $row['charge_per_student'];
                $isPrePaid = $row['is_prepaid'];
                if ($isPrePaid > 0) {
                    $subscriptionPlanDescription = "Number of days - " . $numberOfDays . ". Charge per student - " . $chargePerStudent . ". Is prepaid - Yes";
                } else {
                    $subscriptionPlanDescription = "Number of days - " . $numberOfDays . ". Charge per student - " . $chargePerStudent . ". Is prepaid - No";
                }

                array_push($responseListOfSubscriptionPlans, array(
                    '1' => $subscriptionPlanId,
                    '2' => $subscriptionPlanTitle,
                    '3' => $subscriptionPlanDescription,
                    '4' => $subscriptionPlanHasImage,
                    '5' => $subscriptionPlanImageLink,
                    '6' => $subscriptionPlanAbb
                ));
            }

            if (isset($responseListOfSubscriptionPlans)) {
                return $responseListOfSubscriptionPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addToSmsCounter($userId, $smsText, $isPrime,
                                    $sent, $notificationPrimaryId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO sms_counter (user_id,
            is_prime, sms_text, date_created, sent, notifications_primary_id) 
            VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iissii", $userId, $isPrime, $smsText, $dateCreated,
                $sent, $notificationPrimaryId);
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

    public function addToNotificationCounter($userId, $notificationText, $isPrime,
                                             $sent, $notificationPrimaryId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notification_counter (user_id,
            is_prime, notification_text, date_created, sent, notifications_primary_id) 
            VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iissii", $userId, $isPrime, $notificationText, $dateCreated,
                $sent, $notificationPrimaryId);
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

    public function listOfClientSubscriptionBills($isDeleted, $schoolId, $showPaid)
    {
        try {
            $subscription = new subscription();
            $user = new user();
            $general = new general();

            $appUpiId = $subscription->getAppUpiId();
            $gstin = $subscription->getGstin();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

            $queryListOfSubscriptionBills = "SELECT subscription_bill_id, bill_title, billed_subscription_plan_id, pre_paid_number_of_students,
            is_active, is_overdue, is_on_grace, is_bill_final, number_of_grace_days_left, number_of_plan_days_left,
            date_of_commencement, date_of_expiry, date_of_grace_expiry, charge_for_active_students, charge_for_sms_sent,
            total_bill_pre_tax, taxed_amount, total_bill_post_tax, taxed_amount, total_bill_post_tax
            FROM subscription_bills where is_deleted = $isDeleted and subscription_client_id = $subscriptionClientId 
            and is_paid = $showPaid ORDER BY date_created DESC;";

            $responseListOfSubscriptionBills = array();

            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {
                $billId = $row['subscription_bill_id'];
                $billTitle = $row['bill_title'];
                $billPlanId = $row['billed_subscription_plan_id'];
                $prePaidNumberOfStudents = $row['pre_paid_number_of_students'];

                $billIsActive = $row['is_active'];
                $billIsOverdue = $row['is_overdue'];
                $billIsOnGrace = $row['is_on_grace'];
                $isBillFinal = $row['is_bill_final'];
                $numberOfGraceDaysLeft = $row['number_of_grace_days_left'];
                $numberOfPlanDaysLeft = $row['number_of_plan_days_left'];

                $dateOfCommencement = $row['date_of_commencement'];
                $dateOfExpiry = $row['date_of_expiry'];
                $dateOfGraceExpiry = $row['date_of_grace_expiry'];

                $chargeForActiveStudents = $row['charge_for_active_students'];
                $chargeForSmsSent = $row['charge_for_sms_sent'];
                $billTotalBillPreTax = $row['total_bill_pre_tax'];

                $billTaxedAmount = $row['taxed_amount'];
                $billTotalBillPostTax = $row['total_bill_post_tax'];

                $dateOfCommencement = new DateTime($dateOfCommencement);
                $dateOfCommencement = $dateOfCommencement->format('g:i a, jS F l');

                $dateOfExpiry = new DateTime($dateOfExpiry);
                $dateOfExpiry = $dateOfExpiry->format('g:i a, jS F l');

                $dateOfGraceExpiry = new DateTime($dateOfGraceExpiry);
                $dateOfGraceExpiry = $dateOfGraceExpiry->format('g:i a, jS F l');

                $billPlanName = $subscription->getPlanTitleFromManageSubscriptionPlanId($billPlanId);
                $billPlanHasImage = $subscription->getPlanHasImageFromManageSubscriptionPlanId($billPlanId);
                if ($billPlanHasImage > 0) {
                    $billPlanImageLink = $subscription->getPlanImageLinkFromSubscriptionPlanId($billPlanId);
                    $billPlanAbb = "";
                } else {
                    $billPlanAbb = $subscription->getPlanAbbFromManageSubscriptionPlanId($billPlanId);
                    $billPlanImageLink = "";
                }

                $clientName = "";
                $clientAbb = "";
                $clientHasImage = 0;
                $clientImageLink = "";

                $isPrePaid = $subscription->getIsPrepaidFromSubscriptionPlanId($billPlanId);

                if ($billIsActive > 0 || $isBillFinal > 0) {
                    $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionBillId($billId);
                    $numberOfSmsSent = $subscription->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfApiCalls = $subscription->getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeOfApiCalls = $subscription->getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfFirebaseMessages = $subscription->getTotalNumberOfFirebaseNotificationsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeFirebaseStorage = $subscription->getTotalSizeOfFirebaseStorageFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $totalSizeOfApiCalls = $general->formatSizeUnits($totalSizeOfApiCalls);
                    $totalSizeFirebaseStorage = $general->formatSizeUnits($totalSizeFirebaseStorage);

                    $numberOfStudents = $subscription->getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfExStudents = $subscription->getNumberOfExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfTeachers = $subscription->getNumberOfTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfStaff = $subscription->getNumberOfStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfPrincipals = $subscription->getNumberOfPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfTrustees = $subscription->getNumberOfTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfSchoolAdmins = $subscription->getNumberOfSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfGuardians = $subscription->getNumberOfGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                        + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

                    $numberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveExStudents = $subscription->getNumberOfActiveExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveTeachers = $subscription->getNumberOfActiveTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveStaff = $subscription->getNumberOfActiveStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActivePrincipals = $subscription->getNumberOfActivePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveTrustees = $subscription->getNumberOfActiveTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveSchoolAdmins = $subscription->getNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveGuardians = $subscription->getNumberOfActiveGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                        + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins + $numberOfActiveGuardians;
                } else {
                    $numberOfStudents = $subscription->getTotalNumberOfStudentsFromPrimeSchoolId($schoolId);
                    $numberOfExStudents = $subscription->getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId);
                    $numberOfTeachers = $subscription->getTotalNumberOfTeachersFromPrimeSchoolId($schoolId);
                    $numberOfStaff = $subscription->getTotalNumberOfStaffFromPrimeSchoolId($schoolId);
                    $numberOfPrincipals = $subscription->getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId);
                    $numberOfTrustees = $subscription->getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId);
                    $numberOfSchoolAdmins = $subscription->getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId);
                    $numberOfGuardians = $subscription->getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId);

                    $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                        + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

                    $numberOfActiveStudents = $subscription->getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId);
                    $numberOfActiveExStudents = $subscription->getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId);
                    $numberOfActiveTeachers = $subscription->getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId);
                    $numberOfActiveStaff = $subscription->getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId);
                    $numberOfActivePrincipals = $subscription->getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId);
                    $numberOfActiveTrustees = $subscription->getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId);
                    $numberOfActiveSchoolAdmins = $subscription->getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
                    $numberOfActiveGuardians = $subscription->getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId);

                    $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                        + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins + $numberOfActiveGuardians;

                    $numberOfSmsSent = 0;
                    $numberOfApiCalls = 0;
                    $totalSizeOfApiCalls = "";
                    $numberOfFirebaseMessages = 0;
                    $totalSizeFirebaseStorage = "";
                }

                $chargePerActiveStudent = $subscription->getChargePerActiveStudentFromManageSubscriptionPlanId($billPlanId);
                $chargePerSmsSent = $subscription->getChargePerSmsSentFromManageSubscriptionPlanId($billPlanId);
                $billTaxRate = $subscription->getTaxRateFromSubscriptionPlanId($billPlanId);
                $billTaxTitle = $subscription->getTaxTitleFromSubscriptionPlanId($billPlanId);

                if ($showPaid > 0) {
                    $collectedMode = $subscription->getCollectedModeFromSubscriptionBillId($billId);
                    $collectedModeDetails = $subscription->getCollectedModeDetailsFromSubscriptionBillId($billId);
                    $dateCollected = $subscription->getDateCollectedFromSubscriptionBillId($billId);

                    $dateCollected = new DateTime($dateCollected);
                    $dateCollected = $dateCollected->format('g:i a, jS F l');

                    $collectedByUserPrimeId = $subscription->getCollectedByUserPrimeIdFromSubscriptionBillId($billId);
                    $collectedByUserMainId = $subscription->getCollectedByUserAccountIdFromSubscriptionBillId($billId);
                    $collectedByUserSubAccountType = $subscription->getCollectedByUserSubAccountTypeFromSubscriptionBillId($billId);

                    $collectedByUserName = $user->getOfficialUserName($collectedByUserPrimeId, $collectedByUserMainId,
                        $collectedByUserSubAccountType);
                    $collectedByUserHasImage = $user->getOfficialUserHasPic($collectedByUserPrimeId, $collectedByUserMainId,
                        $collectedByUserSubAccountType);
                    if ($collectedByUserHasImage > 0) {
                        $collectedByUserImageLink = $user->getOfficialUserPic($collectedByUserPrimeId, $collectedByUserMainId,
                            $collectedByUserSubAccountType);
                        $collectedByUserAbb = "";
                    } else {
                        $collectedByUserAbb = $user->getOfficialUserAbb($collectedByUserPrimeId, $collectedByUserMainId,
                            $collectedByUserSubAccountType);
                        $collectedByUserImageLink = "";
                    }
                    $collectedByUserPhoneNumber = $user->getMainPhoneNumberFromMainId($collectedByUserMainId);
                    $collectedByUserEmail = $user->getMainEmailAddressFromMainId($collectedByUserMainId);
                } else {
                    $collectedMode = 0;
                    $collectedModeDetails = "";
                    $dateCollected = "";
                    $collectedByUserName = "";
                    $collectedByUserPhoneNumber = "";
                    $collectedByUserEmail = "";
                    $collectedByUserAbb = "";
                    $collectedByUserImageLink = "";
                    $collectedByUserHasImage = 0;
                    $collectedByUserSubAccountType = "";
                }

                array_push($responseListOfSubscriptionBills, array(
                    '0' => $billPlanId,
                    '1' => $billId,
                    '2' => $billTitle,

                    '3' => $billPlanName,
                    '4' => $billPlanAbb,
                    '5' => $billPlanHasImage,
                    '6' => $billPlanImageLink,

                    '7' => $clientName,
                    '8' => $clientAbb,
                    '9' => $clientHasImage,
                    'a' => $clientImageLink,

                    'b' => $showPaid,
                    'c' => $numberOfGraceDaysLeft,
                    'd' => $isPrePaid,

                    'e' => $billIsActive,
                    'f' => $numberOfActiveStudents,
                    'g' => $chargePerActiveStudent,
                    'h' => $chargeForActiveStudents,
                    'i' => $numberOfSmsSent,
                    'j' => $chargePerSmsSent,
                    'k' => $chargeForSmsSent,

                    'l' => $numberOfApiCalls,
                    'm' => $totalSizeOfApiCalls,
                    'n' => $numberOfFirebaseMessages,
                    'o' => $totalSizeFirebaseStorage,

                    'p' => $billTotalBillPreTax,
                    'q' => $billTaxRate,
                    'r' => $billTaxTitle,
                    's' => $billTaxedAmount,
                    't' => $billTotalBillPostTax,

                    'u' => $collectedByUserName,
                    'v' => $collectedByUserPhoneNumber,
                    'w' => $collectedByUserEmail,
                    'x' => $collectedByUserAbb,
                    'y' => $collectedByUserSubAccountType,
                    'z' => $collectedByUserImageLink,
                    'a1' => $collectedByUserHasImage,
                    'a2' => $collectedMode,
                    'a3' => $collectedModeDetails,
                    'a4' => $prePaidNumberOfStudents,
                    'a5' => $dateOfCommencement,
                    'a6' => $isDeleted,

                    'a7' => $billIsOverdue,
                    'a8' => $billIsOnGrace,
                    'a9' => $isBillFinal,

                    'b1' => $numberOfPlanDaysLeft,
                    'b2' => $dateOfExpiry,
                    'b3' => $dateOfGraceExpiry,
                    'b4' => $dateCollected,

                    'b5' => $numberOfActiveUsers,
                    'b6' => $numberOfActiveExStudents,
                    'b7' => $numberOfActiveTeachers,
                    'b8' => $numberOfActiveStaff,
                    'b9' => $numberOfActivePrincipals,
                    'c1' => $numberOfActiveTrustees,
                    'c2' => $numberOfActiveSchoolAdmins,
                    'c3' => $numberOfActiveGuardians,

                    'c4' => $numberOfStudents,
                    'c5' => $numberOfExStudents,
                    'c6' => $numberOfTeachers,
                    'c7' => $numberOfStaff,
                    'c8' => $numberOfPrincipals,
                    'c9' => $numberOfTrustees,
                    'd1' => $numberOfSchoolAdmins,
                    'd2' => $numberOfGuardians,
                    'd3' => $numberOfUsers,
                    'd4' => $appUpiId,
                    'd5' => $gstin
                ));
            }

            if (isset($responseListOfSubscriptionBills)) {
                return $responseListOfSubscriptionBills;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function currentPlanBill($schoolId)
    {
        try {
            $subscription = new subscription();
            $user = new user();
            $general = new general();

            $appUpiId = $subscription->getAppUpiId();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $subscriptionBillId = $subscription->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
            $isActive = $subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId);
            if ($isActive == 0) {
                $reasonForDeactivation = $subscription->getReasonForDeactivationFromSubscriptionClientId($subscriptionClientId);
            } else {
                $reasonForDeactivation = "";
            }

            $queryListOfSubscriptionBills = "SELECT bill_title, billed_subscription_plan_id, pre_paid_number_of_students,
            is_active, is_overdue, is_on_grace, is_bill_final, number_of_grace_days_left, number_of_plan_days_left,
            date_of_commencement, date_of_expiry, date_of_grace_expiry, charge_for_active_students, charge_for_sms_sent,
            total_bill_pre_tax, taxed_amount, total_bill_post_tax, taxed_amount, total_bill_post_tax, is_paid
            FROM subscription_bills where subscription_bill_id = $subscriptionBillId 
            ORDER BY date_created DESC;";

            $responseListOfSubscriptionBills = array();

            $resultListOfSubscriptionBills = mysqli_query($this->con, $queryListOfSubscriptionBills);
            while ($row = mysqli_fetch_array($resultListOfSubscriptionBills)) {
                $billTitle = $row['bill_title'];
                $billPlanId = $row['billed_subscription_plan_id'];
                $prePaidNumberOfStudents = $row['pre_paid_number_of_students'];

                $billIsActive = $row['is_active'];
                $billIsOverdue = $row['is_overdue'];
                $billIsOnGrace = $row['is_on_grace'];
                $isBillFinal = $row['is_bill_final'];
                $numberOfGraceDaysLeft = $row['number_of_grace_days_left'];
                $numberOfPlanDaysLeft = $row['number_of_plan_days_left'];

                $dateOfCommencement = $row['date_of_commencement'];
                $dateOfExpiry = $row['date_of_expiry'];
                $dateOfGraceExpiry = $row['date_of_grace_expiry'];

                $chargeForActiveStudents = $row['charge_for_active_students'];
                $chargeForSmsSent = $row['charge_for_sms_sent'];
                $billTotalBillPreTax = $row['total_bill_pre_tax'];

                $billTaxedAmount = $row['taxed_amount'];
                $billTotalBillPostTax = $row['total_bill_post_tax'];
                $showPaid = $row['is_paid'];

                $dateOfCommencement = new DateTime($dateOfCommencement);
                $dateOfCommencement = $dateOfCommencement->format('g:i a, jS F l');

                $dateOfExpiry = new DateTime($dateOfExpiry);
                $dateOfExpiry = $dateOfExpiry->format('g:i a, jS F l');

                $dateOfGraceExpiry = new DateTime($dateOfGraceExpiry);
                $dateOfGraceExpiry = $dateOfGraceExpiry->format('g:i a, jS F l');

                $billPlanName = $subscription->getPlanTitleFromManageSubscriptionPlanId($billPlanId);
                $billPlanHasImage = $subscription->getPlanHasImageFromManageSubscriptionPlanId($billPlanId);
                if ($billPlanHasImage > 0) {
                    $billPlanImageLink = $subscription->getPlanImageLinkFromSubscriptionPlanId($billPlanId);
                    $billPlanAbb = "";
                } else {
                    $billPlanAbb = $subscription->getPlanAbbFromManageSubscriptionPlanId($billPlanId);
                    $billPlanImageLink = "";
                }

                $clientName = "";
                $clientAbb = "";
                $clientHasImage = 0;
                $clientImageLink = "";

                $isPrePaid = $subscription->getIsPrepaidFromSubscriptionPlanId($billPlanId);

                if ($billIsActive > 0 || $isBillFinal > 0) {
                    $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionBillId($subscriptionBillId);
                    $numberOfSmsSent = $subscription->getTotalNumberOfSmsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfApiCalls = $subscription->getTotalNumberOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeOfApiCalls = $subscription->getTotalSizeOfApiCallsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfFirebaseMessages = $subscription->getTotalNumberOfFirebaseNotificationsSentFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $totalSizeFirebaseStorage = $subscription->getTotalSizeOfFirebaseStorageFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $totalSizeOfApiCalls = $general->formatSizeUnits($totalSizeOfApiCalls);
                    $totalSizeFirebaseStorage = $general->formatSizeUnits($totalSizeFirebaseStorage);

                    $numberOfStudents = $subscription->getNumberOfStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfExStudents = $subscription->getNumberOfExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfTeachers = $subscription->getNumberOfTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfStaff = $subscription->getNumberOfStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfPrincipals = $subscription->getNumberOfPrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfTrustees = $subscription->getNumberOfTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfSchoolAdmins = $subscription->getNumberOfSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfGuardians = $subscription->getNumberOfGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                        + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

                    $numberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveExStudents = $subscription->getNumberOfActiveExStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveTeachers = $subscription->getNumberOfActiveTeachersFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveStaff = $subscription->getNumberOfActiveStaffFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActivePrincipals = $subscription->getNumberOfActivePrincipalsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveTrustees = $subscription->getNumberOfActiveTrusteesFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveSchoolAdmins = $subscription->getNumberOfActiveSchoolAdminsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                    $numberOfActiveGuardians = $subscription->getNumberOfActiveGuardiansFromSubscriptionUsersCounterId($subscriptionUsersCounterId);

                    $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                        + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins + $numberOfActiveGuardians;
                } else {
                    $numberOfStudents = $subscription->getTotalNumberOfStudentsFromPrimeSchoolId($schoolId);
                    $numberOfExStudents = $subscription->getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId);
                    $numberOfTeachers = $subscription->getTotalNumberOfTeachersFromPrimeSchoolId($schoolId);
                    $numberOfStaff = $subscription->getTotalNumberOfStaffFromPrimeSchoolId($schoolId);
                    $numberOfPrincipals = $subscription->getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId);
                    $numberOfTrustees = $subscription->getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId);
                    $numberOfSchoolAdmins = $subscription->getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId);
                    $numberOfGuardians = $subscription->getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId);

                    $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                        + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

                    $numberOfActiveStudents = $subscription->getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId);
                    $numberOfActiveExStudents = $subscription->getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId);
                    $numberOfActiveTeachers = $subscription->getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId);
                    $numberOfActiveStaff = $subscription->getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId);
                    $numberOfActivePrincipals = $subscription->getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId);
                    $numberOfActiveTrustees = $subscription->getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId);
                    $numberOfActiveSchoolAdmins = $subscription->getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
                    $numberOfActiveGuardians = $subscription->getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId);

                    $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                        + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins + $numberOfActiveGuardians;

                    $numberOfSmsSent = 0;
                    $numberOfApiCalls = 0;
                    $totalSizeOfApiCalls = "";
                    $numberOfFirebaseMessages = 0;
                    $totalSizeFirebaseStorage = "";
                }

                $chargePerActiveStudent = $subscription->getChargePerActiveStudentFromManageSubscriptionPlanId($billPlanId);
                $chargePerSmsSent = $subscription->getChargePerSmsSentFromManageSubscriptionPlanId($billPlanId);
                $billTaxRate = $subscription->getTaxRateFromSubscriptionPlanId($billPlanId);
                $billTaxTitle = $subscription->getTaxTitleFromSubscriptionPlanId($billPlanId);

                if ($showPaid > 0) {
                    $collectedMode = $subscription->getCollectedModeFromSubscriptionBillId($subscriptionBillId);
                    $collectedModeDetails = $subscription->getCollectedModeDetailsFromSubscriptionBillId($subscriptionBillId);
                    $dateCollected = $subscription->getDateCollectedFromSubscriptionBillId($subscriptionBillId);

                    $dateCollected = new DateTime($dateCollected);
                    $dateCollected = $dateCollected->format('g:i a, jS F l');

                    $collectedByUserPrimeId = $subscription->getCollectedByUserPrimeIdFromSubscriptionBillId($subscriptionBillId);
                    $collectedByUserMainId = $subscription->getCollectedByUserAccountIdFromSubscriptionBillId($subscriptionBillId);
                    $collectedByUserSubAccountType = $subscription->getCollectedByUserSubAccountTypeFromSubscriptionBillId($subscriptionBillId);

                    $collectedByUserName = $user->getOfficialUserName($collectedByUserPrimeId, $collectedByUserMainId,
                        $collectedByUserSubAccountType);
                    $collectedByUserHasImage = $user->getOfficialUserHasPic($collectedByUserPrimeId, $collectedByUserMainId,
                        $collectedByUserSubAccountType);
                    if ($collectedByUserHasImage > 0) {
                        $collectedByUserImageLink = $user->getOfficialUserPic($collectedByUserPrimeId, $collectedByUserMainId,
                            $collectedByUserSubAccountType);
                        $collectedByUserAbb = "";
                    } else {
                        $collectedByUserAbb = $user->getOfficialUserAbb($collectedByUserPrimeId, $collectedByUserMainId,
                            $collectedByUserSubAccountType);
                        $collectedByUserImageLink = "";
                    }
                    $collectedByUserPhoneNumber = $user->getMainPhoneNumberFromMainId($collectedByUserMainId);
                    $collectedByUserEmail = $user->getMainEmailAddressFromMainId($collectedByUserMainId);
                } else {
                    $collectedMode = 0;
                    $collectedModeDetails = "";
                    $dateCollected = "";
                    $collectedByUserName = "";
                    $collectedByUserPhoneNumber = "";
                    $collectedByUserEmail = "";
                    $collectedByUserAbb = "";
                    $collectedByUserImageLink = "";
                    $collectedByUserHasImage = 0;
                    $collectedByUserSubAccountType = "";
                }

                array_push($responseListOfSubscriptionBills, array(
                    '0' => $billPlanId,
                    '1' => $subscriptionBillId,
                    '2' => $billTitle,

                    '3' => $billPlanName,
                    '4' => $billPlanAbb,
                    '5' => $billPlanHasImage,
                    '6' => $billPlanImageLink,

                    '7' => $clientName,
                    '8' => $clientAbb,
                    '9' => $clientHasImage,
                    'a' => $clientImageLink,

                    'b' => $showPaid,
                    'c' => $numberOfGraceDaysLeft,
                    'd' => $isPrePaid,

                    'e' => $billIsActive,
                    'f' => $numberOfActiveStudents,
                    'g' => $chargePerActiveStudent,
                    'h' => $chargeForActiveStudents,
                    'i' => $numberOfSmsSent,
                    'j' => $chargePerSmsSent,
                    'k' => $chargeForSmsSent,

                    'l' => $numberOfApiCalls,
                    'm' => $totalSizeOfApiCalls,
                    'n' => $numberOfFirebaseMessages,
                    'o' => $totalSizeFirebaseStorage,

                    'p' => $billTotalBillPreTax,
                    'q' => $billTaxRate,
                    'r' => $billTaxTitle,
                    's' => $billTaxedAmount,
                    't' => $billTotalBillPostTax,

                    'u' => $collectedByUserName,
                    'v' => $collectedByUserPhoneNumber,
                    'w' => $collectedByUserEmail,
                    'x' => $collectedByUserAbb,
                    'y' => $collectedByUserSubAccountType,
                    'z' => $collectedByUserImageLink,
                    'a1' => $collectedByUserHasImage,
                    'a2' => $collectedMode,
                    'a3' => $collectedModeDetails,
                    'a4' => $prePaidNumberOfStudents,
                    'a5' => $dateOfCommencement,
                    'a6' => 0,

                    'a7' => $billIsOverdue,
                    'a8' => $billIsOnGrace,
                    'a9' => $isBillFinal,

                    'b1' => $numberOfPlanDaysLeft,
                    'b2' => $dateOfExpiry,
                    'b3' => $dateOfGraceExpiry,
                    'b4' => $dateCollected,

                    'b5' => $numberOfActiveUsers,
                    'b6' => $numberOfActiveExStudents,
                    'b7' => $numberOfActiveTeachers,
                    'b8' => $numberOfActiveStaff,
                    'b9' => $numberOfActivePrincipals,
                    'c1' => $numberOfActiveTrustees,
                    'c2' => $numberOfActiveSchoolAdmins,
                    'c3' => $numberOfActiveGuardians,

                    'c4' => $numberOfStudents,
                    'c5' => $numberOfExStudents,
                    'c6' => $numberOfTeachers,
                    'c7' => $numberOfStaff,
                    'c8' => $numberOfPrincipals,
                    'c9' => $numberOfTrustees,
                    'd1' => $numberOfSchoolAdmins,
                    'd2' => $numberOfGuardians,
                    'd3' => $numberOfUsers,

                    'd4' => $isActive,
                    'd5' => $reasonForDeactivation,
                    'd6' => $appUpiId
                ));
            }

            if (isset($responseListOfSubscriptionBills)) {
                return $responseListOfSubscriptionBills;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNotificationHandBreakFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_handbreak FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationHandBreak);
                $stmt->fetch();
                $stmt->close();
                return $notificationHandBreak;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setNotificationHandBreakFromSubscriptionClientId($notificationHandBreak, $subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_clients SET notification_handbreak = ?,date_modified = ? 
            WHERE subscription_clients.subscription_client_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $notificationHandBreak, $dateModified, $subscriptionClientId);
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

    public function getAppUpiId()
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("SELECT upi_id FROM app_variables WHERE app_variable_id = ?;");
            $stmt->bind_param("i", $appVariableId);
            if ($stmt->execute()) {
                $stmt->bind_result($upiId);
                $stmt->fetch();
                $stmt->close();
                return $upiId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGstin()
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("SELECT gstin FROM app_variables WHERE app_variable_id = ?;");
            $stmt->bind_param("i", $appVariableId);
            if ($stmt->execute()) {
                $stmt->bind_result($gstin);
                $stmt->fetch();
                $stmt->close();
                return $gstin;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSearchPending()
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("SELECT search_pending FROM app_variables WHERE app_variable_id = ?;");
            $stmt->bind_param("i", $appVariableId);
            if ($stmt->execute()) {
                $stmt->bind_result($searchPending);
                $stmt->fetch();
                $stmt->close();
                return $searchPending;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNextToken()
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("SELECT next_token FROM app_variables WHERE app_variable_id = ?;");
            $stmt->bind_param("i", $appVariableId);
            if ($stmt->execute()) {
                $stmt->bind_result($nextToken);
                $stmt->fetch();
                $stmt->close();
                return $nextToken;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setGstin($gstin)
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("UPDATE app_variables SET gstin = ?,last_modified_date = ? 
            WHERE app_variables.app_variable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $gstin, $dateModified, $appVariableId);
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

    public function setUpiId($upiId)
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("UPDATE app_variables SET upi_id = ?,last_modified_date = ? 
            WHERE app_variables.app_variable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $upiId, $dateModified, $appVariableId);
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

    public function setSearchPending($searchPending)
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("UPDATE app_variables SET search_pending = ?,last_modified_date = ? 
            WHERE app_variables.app_variable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $searchPending, $dateModified, $appVariableId);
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

    public function setNextPageToken($nextPageToken)
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("UPDATE app_variables SET next_token = ?,last_modified_date = ? 
            WHERE app_variables.app_variable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $nextPageToken, $dateModified, $appVariableId);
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

    public function setCurrentVersion($appCurrentVersion)
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("UPDATE app_variables SET app_current_version = ?,last_modified_date = ? 
            WHERE app_variables.app_variable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $appCurrentVersion, $dateModified, $appVariableId);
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

    public function getAppCurrentVersion()
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("SELECT app_current_version FROM app_variables WHERE app_variable_id = ?;");
            $stmt->bind_param("i", $appVariableId);
            if ($stmt->execute()) {
                $stmt->bind_result($appCurrentVersion);
                $stmt->fetch();
                $stmt->close();
                return $appCurrentVersion;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setMinimumVersion($appMinimumVersion)
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("UPDATE app_variables SET app_minimum_version = ?,last_modified_date = ? 
            WHERE app_variables.app_variable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $appMinimumVersion, $dateModified, $appVariableId);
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

    public function getAppMinimumVersion()
    {
        try {
            $appVariableId = 1;
            $stmt = $this->con->prepare("SELECT app_minimum_version FROM app_variables WHERE app_variable_id = ?;");
            $stmt->bind_param("i", $appVariableId);
            if ($stmt->execute()) {
                $stmt->bind_result($appMinimumVersion);
                $stmt->fetch();
                $stmt->close();
                return $appMinimumVersion;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function pullNotificationHandBreak($subscriptionClientId, $schoolId, $userPrimeId,
                                              $userAccountId, $userSubAccountType)
    {
        try {
            $subscription = new subscription();
            $currentNotificationHandBreak = $subscription->getNotificationHandBreakFromSubscriptionClientId($subscriptionClientId);

            if ($currentNotificationHandBreak > 0) {
                $currentNotificationHandBreak = 0;
            } else {
                $currentNotificationHandBreak = 1;
            }

            if ($subscription->setNotificationHandBreakFromSubscriptionClientId($currentNotificationHandBreak, $subscriptionClientId)) {
                $subscription->notifySchoolAdminsAndTrusteesOfNotificationHandBreak($currentNotificationHandBreak, $schoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifySchoolAdminsAndTrusteesOfNotificationHandBreak($currentNotificationHandBreak, $schoolId, $userPrimeId,
                                                                          $userAccountId, $userSubAccountType)
    {
        try {
            $school = new school();
            $user = new user();
            $subscription = new subscription();

            $typeId = "billing";
            $userIsPrime = true;

            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            if ($currentNotificationHandBreak > 0) {
                $contentTitle = "The Aya app and sms notifications have been DISABLED. 
                Please contact us immediately if this was unexpected - Aya notification DISABLED";
                $contentText = $userName . " has deactivated all notifications for your institute.";
            } else {
                $contentTitle = "The Aya app and sms notifications have been ENABLED. 
                Please contact us immediately if this was unexpected - Aya notification ENABLED";
                $contentText = $userName . " has activated all notifications for your institute.";
            }


            $messageHasImage = 0;
            $messageImageLink = "";

            $sendSms = true;

            $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $isDeleted = 0;
            $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
            where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
            $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
            while ($row = mysqli_fetch_array($resultListOfTrustees)) {
                $trusteeId = $row['trustee_id'];
                $trusteeUserPrimeId = $row['user_prime_id'];
                $trusteeUserSubAccountType = $row['user_sub_account_type'];
                $trusteeUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);

                $subscription->sendNotificationSimpleByPassHandBreak($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $trusteeUserId,
                    $userIsPrime, $trusteeUserPrimeId, $trusteeId,
                    $trusteeUserSubAccountType);
            }

            $isDeleted = 0;
            $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type from prime_school_admin 
            where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
            $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
                $schoolAdminId = $row['school_admin_id'];
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $subscription->sendNotificationSimpleByPassHandBreak($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $schoolAdminUserId,
                    $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
                    $schoolAdminUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationSimpleByPassHandBreak($sendSms, $smsText, $typeId, $schoolId,
                                                           $schoolTitle, $contentTitle, $contentText,
                                                           $hasLargeIcon, $largeIconLink, $messageHasImage,
                                                           $messageImageLink, $userId, $userIsPrime,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* SMS SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Bil";
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "critical";
        $lines = array();
        $groupTag = "billing";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = ""; // 0 normal .. 1 image .. 2 big text .. 3 InboxStyle

        /* Send notification here */
        $notification->sendNotificationByPassHandBreak($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function dashboard($schoolId)
    {
        try {
            $subscription = new subscription();

            $numberOfStudents = $subscription->getTotalNumberOfStudentsFromPrimeSchoolId($schoolId);
            $numberOfExStudents = $subscription->getTotalNumberOfExStudentsFromPrimeSchoolId($schoolId);
            $numberOfTeachers = $subscription->getTotalNumberOfTeachersFromPrimeSchoolId($schoolId);
            $numberOfStaff = $subscription->getTotalNumberOfStaffFromPrimeSchoolId($schoolId);
            $numberOfPrincipals = $subscription->getTotalNumberOfPrincipalsFromPrimeSchoolId($schoolId);
            $numberOfTrustees = $subscription->getTotalNumberOfTrusteesFromPrimeSchoolId($schoolId);
            $numberOfSchoolAdmins = $subscription->getTotalNumberOfSchoolAdminsFromPrimeSchoolId($schoolId);
            $numberOfGuardians = $subscription->getTotalNumberOfGuardiansFromPrimeSchoolId($schoolId);

            $numberOfUsers = $numberOfStudents + $numberOfExStudents + $numberOfTeachers
                + $numberOfStaff + $numberOfPrincipals + $numberOfTrustees + $numberOfSchoolAdmins + $numberOfGuardians;

            $numberOfActiveStudents = $subscription->getTotalNumberOfAppActivatedStudentsFromPrimeSchoolId($schoolId);
            $numberOfActiveExStudents = $subscription->getTotalNumberOfAppActivatedExStudentsFromPrimeSchoolId($schoolId);
            $numberOfActiveTeachers = $subscription->getTotalNumberOfAppActivatedTeachersFromPrimeSchoolId($schoolId);
            $numberOfActiveStaff = $subscription->getTotalNumberOfAppActivatedStaffFromPrimeSchoolId($schoolId);
            $numberOfActivePrincipals = $subscription->getTotalNumberOfAppActivatedPrincipalsFromPrimeSchoolId($schoolId);
            $numberOfActiveTrustees = $subscription->getTotalNumberOfAppActivatedTrusteesFromPrimeSchoolId($schoolId);
            $numberOfActiveSchoolAdmins = $subscription->getTotalNumberOfAppActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
            $numberOfActiveGuardians = $subscription->getTotalNumberOfAppActivatedGuardiansFromPrimeSchoolId($schoolId);

            $numberOfActiveUsers = $numberOfActiveStudents + $numberOfActiveExStudents + $numberOfActiveTeachers
                + $numberOfActiveStaff + $numberOfActivePrincipals + $numberOfActiveTrustees + $numberOfActiveSchoolAdmins +
                $numberOfActiveGuardians;

            $numberOfSmsStudents = $subscription->getTotalNumberOfSmsActivatedStudentsFromPrimeSchoolId($schoolId);
            $numberOfSmsExStudents = $subscription->getTotalNumberOfSmsActivatedExStudentsFromPrimeSchoolId($schoolId);
            $numberOfSmsTeachers = $subscription->getTotalNumberOfSmsActivatedTeachersFromPrimeSchoolId($schoolId);
            $numberOfSmsStaff = $subscription->getTotalNumberOfSmsActivatedStaffFromPrimeSchoolId($schoolId);
            $numberOfSmsPrincipals = $subscription->getTotalNumberOfSmsActivatedPrincipalsFromPrimeSchoolId($schoolId);
            $numberOfSmsTrustees = $subscription->getTotalNumberOfSmsActivatedTrusteesFromPrimeSchoolId($schoolId);
            $numberOfSmsSchoolAdmins = $subscription->getTotalNumberOfSmsActivatedSchoolAdminsFromPrimeSchoolId($schoolId);
            $numberOfSmsGuardians = $subscription->getTotalNumberOfSmsActivatedGuardiansFromPrimeSchoolId($schoolId);

            $numberOfSmsUsers = $numberOfSmsStudents + $numberOfSmsExStudents + $numberOfSmsTeachers
                + $numberOfSmsStaff + $numberOfSmsPrincipals + $numberOfSmsTrustees + $numberOfSmsSchoolAdmins +
                $numberOfSmsGuardians;

            $numberOfOnlineStudents = $subscription->getTotalNumberOfOnlineStudentsFromPrimeSchoolId($schoolId);
            $numberOfOnlineExStudents = $subscription->getTotalNumberOfOnlineExStudentsFromPrimeSchoolId($schoolId);
            $numberOfOnlineTeachers = $subscription->getTotalNumberOfOnlineTeachersFromPrimeSchoolId($schoolId);
            $numberOfOnlineStaff = $subscription->getTotalNumberOfOnlineStaffFromPrimeSchoolId($schoolId);
            $numberOfOnlinePrincipals = $subscription->getTotalNumberOfOnlinePrincipalsFromPrimeSchoolId($schoolId);
            $numberOfOnlineTrustees = $subscription->getTotalNumberOfOnlineTrusteesFromPrimeSchoolId($schoolId);
            $numberOfOnlineSchoolAdmins = $subscription->getTotalNumberOfOnlineSchoolAdminsFromPrimeSchoolId($schoolId);
            $numberOfOnlineGuardians = $subscription->getTotalNumberOfOnlineGuardiansFromPrimeSchoolId($schoolId);

            $numberOfOnlineUsers = $numberOfOnlineStudents + $numberOfOnlineExStudents + $numberOfOnlineTeachers
                + $numberOfOnlineStaff + $numberOfOnlinePrincipals + $numberOfOnlineTrustees + $numberOfOnlineSchoolAdmins +
                $numberOfOnlineGuardians;

            $responseDashboard = array(
                '0' => $numberOfActiveStudents,
                '1' => $numberOfActiveUsers,
                '2' => $numberOfActiveExStudents,
                '3' => $numberOfActiveTeachers,
                '4' => $numberOfActiveStaff,
                '5' => $numberOfActivePrincipals,
                '6' => $numberOfActiveTrustees,
                '7' => $numberOfActiveSchoolAdmins,
                '8' => $numberOfActiveGuardians,

                '9' => $numberOfStudents,
                'a' => $numberOfExStudents,
                'b' => $numberOfTeachers,
                'c' => $numberOfStaff,
                'd' => $numberOfPrincipals,
                'e' => $numberOfTrustees,
                'f' => $numberOfSchoolAdmins,
                'g' => $numberOfGuardians,
                'h' => $numberOfUsers,

                'i' => $numberOfSmsStudents,
                'j' => $numberOfSmsExStudents,
                'k' => $numberOfSmsTeachers,
                'l' => $numberOfSmsStaff,
                'm' => $numberOfSmsPrincipals,
                'n' => $numberOfSmsTrustees,
                'o' => $numberOfSmsSchoolAdmins,
                'p' => $numberOfSmsGuardians,
                'q' => $numberOfSmsUsers,

                'r' => $numberOfOnlineStudents,
                's' => $numberOfOnlineExStudents,
                't' => $numberOfOnlineTeachers,
                'u' => $numberOfOnlineStaff,
                'v' => $numberOfOnlinePrincipals,
                'w' => $numberOfOnlineTrustees,
                'x' => $numberOfOnlineSchoolAdmins,
                'y' => $numberOfOnlineGuardians,
                'z' => $numberOfOnlineUsers
            );

            if (isset($responseDashboard)) {
                return $responseDashboard;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function overview($schoolId)
    {
        try {
            $subscription = new subscription();
            $exam = new exam();
            $attendance = new attendance();
            $fee = new fee();
            $chat = new chat();
            $discuss = new discuss();
            $news = new news();
            $assign = new assign();
            $plan = new plan();
            $event = new event();
            $enquiries = new enquiries();
            $school = new school();
            $quiz = new quiz();
            $notice = new notice();
            $request = new request();
            $main = new main();
            $leave = new leave();
            $timetable = new timetable();
            $results = new results();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $isActive = $subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId);
            if ($isActive == 0) {
                $reasonForDeactivation = $subscription->getReasonForDeactivationFromSubscriptionClientId($subscriptionClientId);
            } else {
                $reasonForDeactivation = "";
            }

            $numberOfExamToday = $exam->getNumberOfExamTodayFromSchoolId($schoolId);
            $numberOfLiveMainExams = $exam->getNumberOfLiveMainExamsFromSchoolId($schoolId);

            $numberOfPendingAttendanceDaily = $attendance->getNumberOfPendingAttendanceDailyFromSchoolId($schoolId);
            $numberOfPendingAttendanceLecture = $attendance->getNumberOfPendingAttendanceLectureFromSchoolId($schoolId);
            $numberOfPendingAttendanceDailyEmployees = $attendance->getNumberOfPendingAttendanceDailyEmployeesFromSchoolId($schoolId);
            $numberOfPendingAttendanceHourlyEmployees = $attendance->getNumberOfPendingAttendanceHourlyEmployeesFromSchoolId($schoolId);

            $numberOfExamResultsPending = $exam->getNumberOfExamResultsPendingFromSchoolId($schoolId);
            $numberOfExamStudentResultsPending = $results->getNumberOfStudentExamResultsPendingFromSchoolId($schoolId);

            $numberOfFeesOverdue = $fee->getNumberOfFeesOverdueFromSchoolId($schoolId);
            $numberOfFeesDue = $fee->getNumberOfFeesDueFromSchoolId($schoolId);
            $numberOfStudentsWithFeesOverdue = $fee->getNumberOfStudentsWithFeesOverdueFromSchoolId($schoolId);
            $numberOfStudentsWithFeesDue = $fee->getNumberOfStudentsWithFeesDueFromSchoolId($schoolId);

            $numberOfAbsenteeStudents = $attendance->getNumberOfAbsenteeStudentsFromSchoolId($schoolId);
            $numberOfAbsenteeEmployees = $attendance->getNumberOfAbsenteeEmployeesFromSchoolId($schoolId);

            $numberOfNotificationsSentToday = $subscription->getNumberOfFirebaseNotificationsSentTodayFromSubscriptionClientId($subscriptionClientId);
            $numberOfSmsSentToday = $subscription->getNumberOfSmsSentTodayFromSubscriptionClientId($subscriptionClientId);

            $numberOfChatsMessagesSentToday = $chat->getNumberOfChatsMessagesSentTodayFromSchoolId($schoolId);
            $numberOfDiscussionStartedToday = $discuss->getNumberOfDiscussionStartedTodayFromSchoolId($schoolId);

            $numberOfArticlesPublishedToday = $news->getNumberOfArticlesPublishedTodayFromSchoolId($schoolId);
            $numberOfArticlesPublishedAllTime = $news->getNumberOfArticlesPublishedAllTimeFromSchoolId($schoolId);

            $numberOfQuizzesPlayedToday = $quiz->getNumberStudentsPlayedQuizzesTodayFromSchoolId($schoolId);

            $numberOfTasksActive = $assign->getNumberOfTasksActiveFromSchoolId($schoolId);
            $numberOfTasksCompletedToday = $assign->getNumberOfTasksCompletedTodayFromSchoolId($schoolId);
            $numberOfTasksCompleted = $assign->getNumberOfTasksCompletedFromSchoolId($schoolId);

            $numberOfPlansActive = $plan->getNumberOfPlansActiveFromSchoolId($schoolId);
            $numberOfPlansCompletedToday = $plan->getNumberOfPlansCompletedTodayFromSchoolId($schoolId);
            $numberOfPlansCompleted = $plan->getNumberOfPlansCompletedFromSchoolId($schoolId);

            $numberOfEventsActive = $event->getNumberOfEventsActiveFromSchoolId($schoolId);
            $numberOfEventsTotal = $event->getNumberOfEventsTotalFromSchoolId($schoolId);

            $numberOfNoticesSentToday = $notice->getNumberOfNoticesSentTodayFromSchoolId($schoolId);
            $numberOfNoticesSentTotal = $notice->getNumberOfNoticesSentTotalFromSchoolId($schoolId);

            $numberOfActiveEnquiries = $enquiries->getNumberOfActiveEnquiriesFromSchoolId($schoolId);
            $numberOfTotalEnquiries = $enquiries->getNumberOfTotalEnquiriesFromSchoolId($schoolId);

            $notificationHandBreak = $subscription->getNotificationHandBreakFromSubscriptionClientId($subscriptionClientId);
            $dateActivated = $subscription->getDateActivatedFromSubscriptionClientId($subscriptionClientId);

            $usingAyaSince = $subscription->getDateCreatedFromSubscriptionClientId($subscriptionClientId);

            $dateActivatedTag = getTimeAgo($dateActivated);
            $usingAyaSinceTag = getTimeAgo($usingAyaSince);

            $dateActivated = new DateTime($dateActivated);
            $dateActivated = $dateActivated->format('jS F l, g:i a');

            $usingAyaSince = new DateTime($usingAyaSince);
            $usingAyaSince = $usingAyaSince->format('jS F l, g:i a');

            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);
            $trackEmployeeLocationDuringWorkingHours = $subscription->getTrackEmployeeLocationDuringWorkingHoursFromSubscriptionClientId($subscriptionClientId);

            $employeeReviewShow = $subscription->getEmployeeReviewShowFromSubscriptionId($subscriptionClientId);
            $employeeReviewShowScores = $subscription->getEmployeePerformanceReviewShowScoresFromSubscriptionClientId($subscriptionClientId);
            $employeeReviewInterval = $subscription->getEmployeeReviewIntervalFromSubscriptionClientId($subscriptionClientId);
            $hasSchoolBusService = $subscription->getHasSchoolBusServiceFromSubscriptionClientId($subscriptionClientId);
            $autoConfirmEmployeeLocationAttendance = $subscription->getAutoConfirmEmployeeLocationAttendanceFromSubscriptionClientId($subscriptionClientId);
            $autoConfirmStudentLocationAttendance = $subscription->getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId);

            $hasPrivateServer = $subscription->getHasPrivateServerFromSubscriptionClientId($subscriptionClientId);

            $handlerMainId = $subscription->getHandlerMainIdFromSubscriptionClientId($subscriptionClientId);
            $handlerName = $main->getMainNameFromMainId($handlerMainId);
            $handlerHasImage = $main->getMainHasImageFromMainId($handlerMainId);
            if ($handlerHasImage > 0) {
                $handlerImageLink = $main->getMainImageLinkFromMainId($handlerMainId);
                $handlerAbb = "";
            } else {
                $handlerImageLink = "";
                $handlerAbb = $main->getMainAbbFromMainId($handlerMainId);
            }

            $handlerPhoneNumber = $main->getMainPhoneNumberFromMainId($handlerMainId);
            $handlerEmail = $main->getMainEmailAddressFromMainId($handlerMainId);
            $workingHoursStartTime = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
            $workingHoursEndTime = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
            $numberOfWorkingHours = $school->getNumberOfWorkingHoursFromPrimeSchoolId($schoolId);
            $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
            $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);
            $hasEmployeeChatRoom = $school->getHasEmployeeChatRoomFromSchoolId($schoolId);
            $hasExStudentChatRoom = $school->getHasExStudentChatRoomFromSchoolId($schoolId);
            $hasStaffChatRoom = $school->getHasStaffChatRoomFromSchoolId($schoolId);
            $hasTeacherChatRoom = $school->getHasTeacherChatRoomFromSchoolId($schoolId);

            $numberOfActiveLeaves = $leave->getNumberOfActiveLeavesFromSchoolId($schoolId);
            $numberOfPendingLeaves = $leave->getNumberOfPendingLeavesFromSchoolId($schoolId);

            $numberOfTotalLecturesToday = $timetable->getTotalNumberOfLecturesTodayFromSchoolId($schoolId);
            $numberOfLiveLecturesToday = $timetable->getLiveNumberOfLecturesTodayFromSchoolId($schoolId);
            $numberOfPendingLecturesToday = $timetable->getPendingNumberOfLecturesTodayFromSchoolId($schoolId);

            $numberOfActiveRequests = $request->getNumberOfActiveRequestsFromSchoolId($schoolId);
            $numberOfTotalRequests = $request->getNumberOfTotalRequestsFromSchoolId($schoolId);

            $workingHoursStartTime = new DateTime($workingHoursStartTime);
            $workingHoursStartTime = $workingHoursStartTime->format('g:i a');

            $workingHoursEndTime = new DateTime($workingHoursEndTime);
            $workingHoursEndTime = $workingHoursEndTime->format('g:i a');

            $responseOverview = array(
                '1' => $numberOfExamToday,
                '2' => $numberOfLiveMainExams,

                '3' => $numberOfPendingAttendanceDaily,
                '4' => $numberOfPendingAttendanceLecture,
                '5' => $numberOfPendingAttendanceDailyEmployees,
                '6' => $numberOfPendingAttendanceHourlyEmployees,

                '7' => $numberOfExamResultsPending,
                '8' => $numberOfFeesOverdue,

                '9' => $numberOfAbsenteeStudents,
                'a' => $numberOfAbsenteeEmployees,
                'b' => $numberOfNotificationsSentToday,
                'c' => $numberOfSmsSentToday,
                'd' => $numberOfArticlesPublishedToday,
                'e' => $numberOfArticlesPublishedAllTime,

                'f' => $numberOfTasksActive,
                'g' => $numberOfTasksCompletedToday,
                'h' => $numberOfTasksCompleted,

                'i' => $numberOfPlansActive,
                'j' => $numberOfPlansCompletedToday,
                'k' => $numberOfPlansCompleted,

                'l' => $numberOfEventsActive,
                'm' => $numberOfEventsTotal,

                'n' => $numberOfNoticesSentToday,
                'o' => $numberOfNoticesSentTotal,

                'p' => $numberOfActiveEnquiries,
                'q' => $numberOfTotalEnquiries,

                'r' => $numberOfFeesDue,
                's' => $notificationHandBreak,
                't' => $isActive,
                'u' => $dateActivated,
                'v' => $usingAyaSince,
                'w' => $reasonForDeactivation,
                'x' => $hasEmployeePerformanceReviews,
                'y' => $trackEmployeeLocationDuringWorkingHours,
                'z' => $employeeReviewShow,

                'a1' => $employeeReviewShowScores,
                'a2' => $employeeReviewInterval,
                'a3' => $hasSchoolBusService,
                'a4' => $autoConfirmEmployeeLocationAttendance,
                'a5' => $autoConfirmStudentLocationAttendance,
                'a6' => $hasPrivateServer,
                'a7' => $handlerName,
                'a8' => $handlerHasImage,
                'a9' => $handlerImageLink,

                'b1' => $handlerAbb,
                'b2' => $handlerPhoneNumber,
                'b3' => $handlerEmail,
                'b4' => $workingHoursStartTime,
                'b5' => $workingHoursEndTime,
                'b6' => $numberOfWorkingHours,
                'b7' => $schoolDoctorName,
                'b8' => $schoolDoctorPhoneNumber,
                'b9' => $hasEmployeeChatRoom,

                'c1' => $hasExStudentChatRoom,
                'c2' => $hasStaffChatRoom,
                'c3' => $hasTeacherChatRoom,
                'c4' => $numberOfActiveLeaves,
                'c5' => $numberOfPendingLeaves,
                'c6' => $numberOfTotalLecturesToday,
                'c7' => $numberOfLiveLecturesToday,
                'c8' => $numberOfPendingLecturesToday,

                'c9' => $numberOfChatsMessagesSentToday,
                'd1' => $numberOfDiscussionStartedToday,
                'd2' => $numberOfQuizzesPlayedToday,
                'd3' => $numberOfActiveRequests,
                'd4' => $numberOfTotalRequests,

                'd5' => $numberOfStudentsWithFeesOverdue,
                'd6' => $numberOfStudentsWithFeesDue,

                'd7' => $dateActivatedTag,
                'd8' => $usingAyaSinceTag,
                'd9' => $numberOfExamStudentResultsPending
            );

            if (isset($responseOverview)) {
                return $responseOverview;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFirebaseNotificationsSentTodayFromSubscriptionClientId($subscriptionClientId)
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
            $queryListOfNotificationsSentToday = "select subscription_firebase_notification_counter_id from subscription_firebase_notification_counter 
            where subscription_client_id = $subscriptionClientId and date_created >= '$todayDate' and date_created < '$tomorrowDate';";
            $resultListOfNotificationsSentToday = mysqli_query($this->con, $queryListOfNotificationsSentToday);
            while ($row = mysqli_fetch_array($resultListOfNotificationsSentToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfSmsSentTodayFromSubscriptionClientId($subscriptionClientId)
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
            $queryListOfSmsSentToday = "select subscription_sms_counter_id from subscription_sms_counter 
            where subscription_client_id = $subscriptionClientId and date_created >= '$todayDate' and date_created < '$tomorrowDate';";
            $resultListOfSmsSentToday = mysqli_query($this->con, $queryListOfSmsSentToday);
            while ($row = mysqli_fetch_array($resultListOfSmsSentToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateCreatedFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateCreated);
                $stmt->fetch();
                $stmt->close();
                return $dateCreated;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmployeeReviewIntervalFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_review_interval FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeReviewInterval);
                $stmt->fetch();
                $stmt->close();
                return $employeeReviewInterval;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasPrivateServerFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_private_server FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasPrivateServer);
                $stmt->fetch();
                $stmt->close();
                return $hasPrivateServer;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasAlumniManagementFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_alumni_management FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasAlumniManagement);
                $stmt->fetch();
                $stmt->close();
                return $hasAlumniManagement;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getReferenceContactEmailFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT reference_contact_email FROM subscription_clients 
            WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($referenceContactEmail);
                $stmt->fetch();
                $stmt->close();
                return $referenceContactEmail;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateSchoolSubscriptionClient($subscriptionClientId, $hasAlumniManagement, $employeeReviewShow,
                                                   $employeeReviewShowScores, $employeeReviewInterval, $hasSchoolBusService,
                                                   $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                                                   $referenceContactName, $referenceContactPhoneNumber, $referenceContactEmail,
                                                   $trackEmployeeLocationDuringWorkingHours, $hasEmployeePerformanceReviews)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subscription_clients SET has_alumni_management = ?, employee_review_show = ?,
            employee_review_show_scores = ?,employee_review_interval = ?,has_school_bus_service = ?,auto_confirm_employee_location_attendance = ?, 
            auto_confirm_student_location_attendance = ?, reference_contact_name = ?, reference_contact_phone_number = ?,
            reference_contact_email = ?, track_employee_location_during_working_hours = ?, date_modified = ?, has_employee_performance_reviews = ? 
            WHERE subscription_clients.subscription_client_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("iiiiiiisssisii", $hasAlumniManagement, $employeeReviewShow, $employeeReviewShowScores,
                $employeeReviewInterval, $hasSchoolBusService, $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                $referenceContactName, $referenceContactPhoneNumber, $referenceContactEmail, $trackEmployeeLocationDuringWorkingHours,
                $dateModified, $hasEmployeePerformanceReviews, $subscriptionClientId);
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

    public function createClientNote($title, $description, $isReminder, $reminderDate,
                                     $guestSchoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $reminderSent = 0;

            $reminderDate = new DateTime($reminderDate);
            $reminderDate = $reminderDate->format("Y-m-d H:i:s.u");

            $stmt = $this->con->prepare("insert into client_notes (guest_school_id, title, description, is_deleted, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            reminder_date, is_reminder, date_modified, reminder_sent) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("issiiisssisi", $guestSchoolId, $title, $description, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $reminderDate, $isReminder,
                $dateCreated, $reminderSent);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateClientNote($clientNoteId, $title, $description, $isReminder,
                                     $reminderDate, $isDeleted, $userPrimeId,
                                     $userAccountId, $userSubAccountType,$reminderSent)
    {
        try {
            $reminderDate = new DateTime($reminderDate);
            $reminderDate = $reminderDate->format("Y-m-d H:i:s.u");

            $stmt = $this->con->prepare("update client_notes set title = ?, description = ?, 
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?, is_reminder = ?, reminder_date = ?, 
            reminder_sent = ? where client_notes.client_note_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssiiissisii", $title, $description, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateModified, $isReminder, $reminderDate,
                $reminderSent, $clientNoteId);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClientNotes($isDeleted, $guestSchoolId)
    {
        try {
            $user = new user();

            $responseListOfClientNotes = array();
            $queryListOfClientNotes = "select client_note_id, title, description, is_reminder, reminder_date,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_created, date_modified, reminder_sent from client_notes where is_deleted = $isDeleted 
            and guest_school_id = $guestSchoolId order by date_modified desc;";
            $resultListOfClientNotes = mysqli_query($this->con, $queryListOfClientNotes);
            while ($row = mysqli_fetch_array($resultListOfClientNotes)) {
                $clientNoteId = $row['client_note_id'];
                $title = $row['title'];
                $description = $row['description'];
                $isReminder = $row['is_reminder'];
                $reminderDate = $row['reminder_date'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $reminderSent = $row['reminder_sent'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserAbb = "";
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }else{
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                array_push($responseListOfClientNotes, array(
                    '1' => $clientNoteId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $isReminder,
                    '5' => $reminderDate,
                    '6' => $dateCreated,
                    '7' => $dateModified,
                    '8' => $createdByUserName,
                    '9' => $createdByUserHasImage,
                    'a' => $createdByUserImageLink,
                    'b' => $createdByUserAbb,
                    'c' => $reminderSent
                ));
            }

            if (isset($responseListOfClientNotes)) {
                return $responseListOfClientNotes;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClientReminderNotes()
    {
        try {
            $user = new user();
            $school = new school();

            $responseListOfClientNotes = array();
            $queryListOfClientNotes = "select client_note_id, title, description, is_reminder, reminder_date,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_created, date_modified, guest_school_id, reminder_sent from client_notes where is_deleted = 0 
            and is_reminder = 1 order by reminder_date desc;";
            $resultListOfClientNotes = mysqli_query($this->con, $queryListOfClientNotes);
            while ($row = mysqli_fetch_array($resultListOfClientNotes)) {
                $clientNoteId = $row['client_note_id'];
                $title = $row['title'];
                $description = $row['description'];
                $isReminder = $row['is_reminder'];
                $reminderDate = $row['reminder_date'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $guestSchoolId = $row['guest_school_id'];
                $reminderSent = $row['reminder_sent'];

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                if($guestSchoolHasImage > 0){
                    $guestSchoolAbb = "";
                    $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);
                }else{
                    $guestSchoolImageLink = "";
                    $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserAbb = "";
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }else{
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                array_push($responseListOfClientNotes, array(
                    '1' => $clientNoteId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $isReminder,
                    '5' => $reminderDate,
                    '6' => $dateCreated,
                    '7' => $dateModified,
                    '8' => $createdByUserName,
                    '9' => $createdByUserHasImage,
                    'a' => $createdByUserImageLink,
                    'b' => $createdByUserAbb,
                    'c' => $reminderSent,

                    'd' => $guestSchoolTitle,
                    'e' => $guestSchoolHasImage,
                    'f' => $guestSchoolImageLink,
                    'g' => $guestSchoolAbb,
                    'h' => $guestSchoolId
                ));
            }

            if (isset($responseListOfClientNotes)) {
                return $responseListOfClientNotes;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setReminderSentFromClientNoteId($reminderSent, $clientNoteId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE client_notes SET reminder_sent = ?,date_modified = ? 
            WHERE client_notes.client_note_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $reminderSent, $dateModified, $clientNoteId);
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

    public function getGstinFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT gstin FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($gstin);
                $stmt->fetch();
                $stmt->close();
                return $gstin;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUpiIdFromSubscriptionClientId($subscriptionClientId)
    {
        try {
            $stmt = $this->con->prepare("SELECT upi_id FROM subscription_clients WHERE subscription_client_id = ?;");
            $stmt->bind_param("i", $subscriptionClientId);
            if ($stmt->execute()) {
                $stmt->bind_result($upiId);
                $stmt->fetch();
                $stmt->close();
                return $upiId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createAppVariables($appCurrentVersion, $appMinimumVersion, $userId, $appUpiId, $gstin)
    {
        try {
            $stmt = $this->con->prepare("UPDATE app_variables set app_current_version = ?, app_minimum_version = ?,
            last_modified_user_id = ?, upi_id = ?, last_modified_date = ?, gstin = ? where app_variables.last_modified_user_id = ?;");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiisssi", $appCurrentVersion, $appMinimumVersion,
                $userId, $appUpiId, $dateCreated, $gstin, $userId);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

