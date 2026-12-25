<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

$app->post('/api/subscription/createUpdateSubscriptionPlan', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $type = $request->getParsedBody()['type'];
    $subscriptionPlanId = $request->getParsedBody()['subscription_plan_id'];
    $planTitle = $request->getParsedBody()['plan_title'];
    $planAbb = $request->getParsedBody()['plan_abb'];
    $planHasImage = $request->getParsedBody()['plan_has_image'];
    $planImageLink = $request->getParsedBody()['plan_image_link'];
    $numberOfDays = $request->getParsedBody()['number_of_days'];
    $numberOfGraceDays = $request->getParsedBody()['number_of_grace_days'];
    $chargePerStudent = $request->getParsedBody()['charge_per_student'];
    $isSmsFree = $request->getParsedBody()['is_sms_free'];
    $chargePerSms = $request->getParsedBody()['charge_per_sms'];
    $isPrepaid = $request->getParsedBody()['is_prepaid'];
    $prePaidNumberOfSms = $request->getParsedBody()['pre_paid_number_of_sms'];
    $taxTitle = $request->getParsedBody()['tax_title'];
    $taxRate = $request->getParsedBody()['tax_rate'];
    $isDeleted = $request->getParsedBody()['is_deleted'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_sub_account_type - ".$userSubAccountType.". user_id - ".$userId.". is_prime - ".$isPrime.". type - ".$type.
        ". subscription_plan_id - ".$subscriptionPlanId.". title - ".$planTitle.". number_of_days - ".$numberOfDays.". charge_per_student - ".$chargePerStudent.
        ". is_sms_free - ".$isSmsFree. ". charge_per_sms - ".$chargePerSms.". is_prepaid - ".$isPrepaid.". tax_rate - ".$taxRate.". is_deleted - ".$isDeleted;
    
    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "createUpdateSubscriptionPlan";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            if (strcasecmp($type, 'create') == 0) {
                /// Create
                $result = $subscription->createPlanSubscription($planTitle, $planAbb, $planHasImage, $planImageLink,
                    $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms,
                    $isPrepaid,$prePaidNumberOfSms, $taxTitle, $taxRate, $schoolId,
                    $userAccountId,$numberOfGraceDays);
            }else{
                /// Update
                $result = $subscription->updatePlanSubscription($subscriptionPlanId, $planTitle, $planAbb, $planHasImage, $planImageLink,
                    $numberOfDays, $chargePerStudent, $isSmsFree, $chargePerSms,
                    $isPrepaid, $prePaidNumberOfSms, $taxTitle, $taxRate, $isDeleted,
                    $schoolId, $userAccountId,$numberOfGraceDays);
            }

            if (isset($result)) {
                $response['response'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not create or update subscription plan";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/createUpdateSubscriptionClient', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/school.php");

    $type = $request->getParsedBody()['type'];
    $subscriptionClientId = $request->getParsedBody()['subscription_client_id'];

    $isActive = $request->getParsedBody()['is_active'];
    $reasonForDeactivation = $request->getParsedBody()['reason_for_deactivation'];

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];

    $subscriptionPlanId = $request->getParsedBody()['subscription_plan_id'];
    $prePaidNumberOfStudents = $request->getParsedBody()['pre_paid_number_of_students'];

    $hasChat = $request->getParsedBody()['has_chat'];
    $hasContacts = $request->getParsedBody()['has_contacts'];
    $hasNews = $request->getParsedBody()['has_news'];
    $hasSchoolBusService = $request->getParsedBody()['school_bus_service'];
    $autoConfirmEmployeeLocationAttendance = $request->getParsedBody()['auto_confirm_employee_location_attendance'];
    $autoConfirmStudentLocationAttendance = $request->getParsedBody()['auto_confirm_student_location_attendance'];
    $trackEmployeeLocationDuringWorkingHours = $request->getParsedBody()['track_employee_location_during_working_hours'];
    $hasEmployeePerformanceReviews = $request->getParsedBody()['has_employee_performance_reviews'];
    $employeeReviewShow = $request->getParsedBody()['employee_review_show'];
    $employeeReviewShowScores = $request->getParsedBody()['employee_review_show_scores'];
    $employeeReviewInterval = $request->getParsedBody()['employee_review_interval'];

    $schoolDoctorName = $request->getParsedBody()['school_doctor_name'];
    $schoolDoctorPhoneNumber = $request->getParsedBody()['school_doctor_phone_number'];
    $exStudentProofTitle = $request->getParsedBody()['ex_student_proof_title'];
    $exStudentProofDescription = $request->getParsedBody()['ex_student_proof_description'];

    $workingHoursStartTime = $request->getParsedBody()['working_hours_start_time'];
    $workingHoursEndTime = $request->getParsedBody()['working_hours_end_time'];
    $numberOfWorkingHours = $request->getParsedBody()['number_of_working_hours'];

    $hasEmployeeChatRoom = $request->getParsedBody()['has_employee_chat_room'];
    $employeeChatRoom = $request->getParsedBody()['employee_chat_room'];

    $hasExStudentChatRoom = $request->getParsedBody()['has_ex_student_chat_room'];
    $exStudentChatRoom = $request->getParsedBody()['ex_student_chat_room'];

    $hasStaffChatRoom = $request->getParsedBody()['has_staff_chat_room'];
    $staffChatRoom = $request->getParsedBody()['staff_chat_room'];

    $hasTeacherChatRoom = $request->getParsedBody()['has_teacher_chat_room'];
    $teacherChatRoom = $request->getParsedBody()['teacher_chat_room'];

    $firebaseFirstMessageEmployeeChatId = $request->getParsedBody()['employee_first_message_id'];
    $firebaseFirstMessageExStudentChatId = $request->getParsedBody()['ex_student_first_message_id'];
    $firebaseFirstMessageStaffChatId = $request->getParsedBody()['staff_first_message_id'];
    $firebaseFirstMessageTeacherChatId = $request->getParsedBody()['teacher_first_message_id'];

    $handlerMainId = $request->getParsedBody()['handler_main_id'];

    $schoolAdminHasImage = $request->getParsedBody()['school_admin_has_image'];
    $schoolAdminImageLink = $request->getParsedBody()['school_admin_image_link'];
    $schoolAdminFirstName = $request->getParsedBody()['school_admin_first_name'];
    $schoolAdminMiddleName = $request->getParsedBody()['school_admin_middle_name'];
    $schoolAdminLastName = $request->getParsedBody()['school_admin_last_name'];
    $schoolAdminAbb = $request->getParsedBody()['school_admin_abb'];
    $schoolAdminJobTitle = $request->getParsedBody()['school_admin_job_title'];
    $schoolAdminEmailAddress = $request->getParsedBody()['school_admin_email_address'];
    $schoolAdminPhoneNumber = $request->getParsedBody()['school_admin_phone_number'];
    $schoolAdminActivateApp = $request->getParsedBody()['school_admin_activate_app'];
    $schoolAdminReceiveSmsNotification = $request->getParsedBody()['school_admin_receive_sms_notification'];
    $schoolAdminLocalAddress = $request->getParsedBody()['school_admin_local_address'];
    $dateOfBirth = $request->getParsedBody()['date_of_birth'];
    $schoolAdminSex = $request->getParsedBody()['sex'];

    $referenceContactName = $request->getParsedBody()['reference_contact_name'];
    $referenceContactPhoneNumber = $request->getParsedBody()['reference_contact_phone_number'];
    $referenceContactEmail = $request->getParsedBody()['reference_contact_email'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $hasPrivateServer = $request->getParsedBody()['has_private_server'];
    $privateServerIp = $request->getParsedBody()['private_server_ip'];
    $privateServerUserName = $request->getParsedBody()['private_server_user_name'];
    $privateServerPass = $request->getParsedBody()['private_server_pass'];
    $hasAlumniManagement = $request->getParsedBody()['has_alumni_management'];
    $upiId = $request->getParsedBody()['upi_id'];
    $gstin = $request->getParsedBody()['gstin'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "createUpdateSubscriptionClient";

    $subscription = new subscription();
    $school = new school();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            if (strcasecmp($type, 'create') == 0) {
                /// Create
                $result = $subscription->createSubscriptionClient($schoolId,$prePaidNumberOfStudents,$trackEmployeeLocationDuringWorkingHours,$employeeReviewShowScores,
                    $employeeReviewInterval,$hasSchoolBusService, $guestSchoolId,$schoolDoctorName,$schoolDoctorPhoneNumber,$employeeChatRoom,$exStudentChatRoom,
                    $teacherChatRoom,$exStudentProofTitle,$exStudentProofDescription,
                    $schoolAdminHasImage,$schoolAdminImageLink,$schoolAdminFirstName,$schoolAdminMiddleName,$schoolAdminLastName,
                    $schoolAdminAbb,$schoolAdminJobTitle,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminActivateApp,
                    $schoolAdminReceiveSmsNotification,$schoolAdminLocalAddress,$subscriptionPlanId,
                    $referenceContactName,$referenceContactPhoneNumber,$referenceContactEmail,$hasEmployeePerformanceReviews,
                    $handlerMainId, $userPrimeId,$userAccountId,$userSubAccountType,
                    $hasEmployeeChatRoom,$hasExStudentChatRoom,$hasStaffChatRoom,$staffChatRoom,$hasTeacherChatRoom,
                    $autoConfirmEmployeeLocationAttendance,$autoConfirmStudentLocationAttendance,
                    $workingHoursStartTime,$workingHoursEndTime,$numberOfWorkingHours,$dateOfBirth,$schoolAdminSex,
                    $firebaseFirstMessageEmployeeChatId,$firebaseFirstMessageExStudentChatId,$firebaseFirstMessageStaffChatId,
                    $firebaseFirstMessageTeacherChatId,$employeeReviewShow, $hasPrivateServer,$privateServerIp,$privateServerUserName,
                    $privateServerPass,$hasAlumniManagement,$upiId,$gstin,$hasChat,$hasContacts,$hasNews);
            }else{
                /// Update
                $result = $subscription->updateSubscriptionClient($schoolId, $subscriptionClientId, $isActive, $trackEmployeeLocationDuringWorkingHours, $hasEmployeePerformanceReviews,
                    $employeeReviewShowScores, $employeeReviewInterval, $referenceContactName, $referenceContactPhoneNumber, $referenceContactEmail,
                    $reasonForDeactivation, $hasSchoolBusService, $autoConfirmEmployeeLocationAttendance, $autoConfirmStudentLocationAttendance,
                    $userAccountId, $userSubAccountType,$employeeReviewShow, $hasPrivateServer,$privateServerIp,
                    $privateServerUserName,$privateServerPass,$hasAlumniManagement,$upiId,$gstin,$hasChat,$hasContacts,$hasNews);

                $isDeleted = 0;
                $primeSchoolId = $subscription->getSchoolIdFromSubscriptionClientId($subscriptionClientId);
                $school->updatePrimeSchool($isDeleted,$guestSchoolId, $primeSchoolId, $schoolDoctorName, $schoolDoctorPhoneNumber,
                    $exStudentProofTitle, $exStudentProofDescription,
                    $workingHoursStartTime,$workingHoursEndTime,$numberOfWorkingHours,
                    $userPrimeId, $userAccountId, $userSubAccountType,
                    $hasEmployeeChatRoom,$hasExStudentChatRoom,$hasStaffChatRoom,$hasTeacherChatRoom);
            }

            if (isset($result)) {
                if(is_bool($result)){
                    if($result){
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    }else{
                        $response['error_message'] = "Could not create update subscription";
                        $response['error'] = true;
                    }
                }else{
                    $response['error_message'] = "Could not create update subscription";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create update subscription";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/createUpdateSubscriptionBill', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $type = $request->getParsedBody()['type'];
    $subscriptionBillId = $request->getParsedBody()['subscription_bill_id'];
    $subscriptionPlanId = $request->getParsedBody()['subscription_plan_id'];
    $subscriptionClientId = $request->getParsedBody()['subscription_client_id'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $prePaidNumberOfStudents = $request->getParsedBody()['pre_paid_number_of_students'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "createUpdateSubscriptionBill";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            if (strcasecmp($type, 'create') == 0) {
                /// Create
                $result = $subscription->createSubscriptionBill($subscriptionPlanId, $subscriptionClientId, $prePaidNumberOfStudents,
                    $userAccountId);
            }else{
                $result = $subscription->updateSubscriptionBill($subscriptionBillId,$prePaidNumberOfStudents,$isDeleted);
            }

            if (isset($result)) {
                if(is_bool($result)){
                    if($result){
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    }else{
                        $response['error_message'] = "Could not create update subscription bill";
                        $response['error'] = true;
                    }
                }else{
                    $response['error_message'] = "Could not create update subscription bill";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create update subscription bill";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/listOfSubscriptionClients', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "listOfSubscriptionClients";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);
    
    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->listOfSubscriptionClients();

            if (isset($result)) {
                $response['manage_subscriptions_clients'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not find list of clients";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/listOfSubscriptionBills', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $showPaid = $request->getParsedBody()['show_is_paid'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "listOfSubscriptionBills";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $isDeleted = 0;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            switch($userAccountType) {
                case "schooladmin": {
                    $result = $subscription->listOfClientSubscriptionBills($isDeleted,$schoolId,$showPaid);
                }break;

                case "main": {
                    $result = $subscription->listOfSubscriptionBills($isDeleted,$showPaid);
                }break;
            }

            if (isset($result)) {
                if(is_bool($result)){
                    $response['error_message'] = "Could not find list of bills";
                    $response['error'] = true;
                }else{
                    $response['bills'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            }else{
                $response['error_message'] = "Could not find list of bills";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/listOfSubscriptionPlans', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");


    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "listOfSubscriptionPlans";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);
    $isDeleted = 0;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->listOfSubscriptionPlans($isDeleted);

            if (isset($result)) {
                $response['manage_subscriptions_plans'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not find list of subscription plans";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/collectMakePaymentBillSubscription', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $subscriptionBillId = $request->getParsedBody()['subscription_bill_id'];
    $collectedMethod = $request->getParsedBody()['collected_method'];
    $collectedMethodDetails = $request->getParsedBody()['collected_method_details'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;
    
    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "collectMakePaymentBillSubscription";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->collectMakePaymentBillSubscription($subscriptionBillId,$collectedMethod,$collectedMethodDetails,
                $schoolId,$userPrimeId,$userAccountId,$userSubAccountType);

            if (isset($result)) {
                if(is_bool($result)){
                    if($result){
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    }else{
                        $response['error_message'] = "Could not collect or make payment";
                        $response['error'] = true;
                    }
                }else{
                    $response['error_message'] = "Could not collect or make payment";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not collect or make payment";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/activateDeactivateClientSchool', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $subscriptionClientId = $request->getParsedBody()['subscription_client_id'];
    $reasonForDeactivation = $request->getParsedBody()['reason_for_deactivation'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "collectMakePaymentBillSubscription";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->activateDeactivateClientSchool($subscriptionClientId,$reasonForDeactivation,
                $userAccountId);

            if (isset($result)) {
                $response['response'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not activate/deactivate client school";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/getIndividualSubscriptionBill', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $subscriptionBillId = $request->getParsedBody()['subscription_bill_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". subscription_bill_id - " . $subscriptionBillId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "getIndividualSubscriptionBill";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->getIndividualSubscriptionBill($subscriptionBillId);

            if (isset($result)) {
                $response['individual_subscription_bill'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not get individual bill";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/getIndividualSubscriptionPlan', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $subscriptionPlanId = $request->getParsedBody()['subscription_plan_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". subscription_plan_id - " . $subscriptionPlanId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "getIndividualSubscriptionPlan";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->getIndividualSubscriptionPlan($subscriptionPlanId);

            if (isset($result)) {
                $response['individual_subscription_plan'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not get individual plan";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/getIndividualSubscriptionClient', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $subscriptionClientId = $request->getParsedBody()['subscription_client_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". subscription_client_id - " . $subscriptionClientId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "getIndividualSubscriptionClient";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->getIndividualSubscriptionClient($subscriptionClientId);

            if (isset($result)) {
                $response['individual_subscription_client'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }else{
                $response['error_message'] = "Could not get individual client";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/selectSubscriptionPlan', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "selectSubscriptionPlan";

    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $subscription->selectAllSubscriptionPlans();

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of subscription plans";
                $response['error'] = true;
            }else{
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of subscription plans";
            $response['error'] = true;
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/currentPlanBill', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "currentPlanBill";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            switch($userAccountType) {
                case "schooladmin": {
                    $result = $subscription->currentPlanBill($schoolId);
                }break;
            }

            if (isset($result)) {
                if(is_bool($result)){
                    $response['error_message'] = "Could not find list of bills";
                    $response['error'] = true;
                }else{
                    $response['bills'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            }else{
                $response['error_message'] = "Could not find list of bills";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/pullNotificationHandBreak', function ($request) {
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "pullNotificationHandBreak";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){

            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $result = $subscription->pullNotificationHandBreak($subscriptionClientId,
                $schoolId,$userPrimeId,$userAccountId,$userSubAccountType);

            if (isset($result)) {
                if(is_bool($result)){
                    if($result){
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    }else{
                        $response['error_message'] = "Unable to complete action. Please try again";
                        $response['error'] = true;
                    }
                }else{
                    $response['error_message'] = "Unable to complete action. Please try again";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Unable to complete action. Please try again";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/dashboard', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "dashboard";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken,
        $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId,
                $userSubAccountType, $schoolId, $apiParent);

            switch($userAccountType) {
                case "schooladmin": {
                    $result = $subscription->dashboard($schoolId);
                }break;
            }

            if (isset($result)) {
                if(is_bool($result)){
                    $response['error_message'] = "Could not find dashboard";
                    $response['error'] = true;
                }else{
                    $response['dashboard'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            }else{
                $response['error_message'] = "Could not find dashboard";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/overview', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "overview";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken,
        $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId,
                $userSubAccountType, $schoolId, $apiParent);

            switch($userAccountType) {
                case "schooladmin": {
                    $result = $subscription->overview($schoolId);
                }break;
            }

            if (isset($result)) {
                if(is_bool($result)){
                    $response['error_message'] = "Could not find dashboard";
                    $response['error'] = true;
                }else{
                    $response['overview'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            }else{
                $response['error_message'] = "Could not find dashboard";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

$app->post('/api/subscription/addToSizeOfFirebaseStorage', function ($request) {

    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/user.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $sizeOfFirebaseStorage = $request->getParsedBody()['size'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "addToSizeOfFirebaseStorage";

    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken,
        $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if($isPrime){
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId,
                $userSubAccountType, $schoolId, $apiParent);

            $result = $subscription->addToSizeOfFirebaseStorage($schoolId, $sizeOfFirebaseStorage,
                $userSubAccountType, $userId);

            if (isset($result)) {
                if(is_bool($result)){
                    if($result){
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    }else{
                        $response['error_message'] = "Could not update firebase storage size";
                        $response['error'] = true;
                    }
                }else{
                    $response['error_message'] = "Could not update firebase storage size";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not update firebase storage size";
                $response['error'] = true;
            }
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

/// Create update Client note
$app->post('/api/subscription/createUpdateClientNote', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $type = $request->getParsedBody()['type'];
    $clientNoteId = $request->getParsedBody()['client_note_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $isReminder = $request->getParsedBody()['is_reminder'];
    $reminderDate = $request->getParsedBody()['reminder_date'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $reminderSent = $request->getParsedBody()['reminder_sent'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "createUpdateClientNote";

    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId,
                $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($type, 'create') == 0) {
            /// Create
            $result = $subscription->createClientNote($title, $description, $isReminder,
                $reminderDate, $guestSchoolId, $userPrimeId, $userAccountId,
                $userSubAccountType);
        }else{
            $result = $subscription->updateClientNote($clientNoteId, $title, $description,
                $isReminder, $reminderDate, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType,$reminderSent);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not created or update client note";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not created or update client note";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not created or update client note";
            $response['error'] = true;
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

/// List of Client Notes
$app->post('/api/subscription/listOfClientNotes', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfClientNotes";
    $apiParent = "subscription";

    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);
    $isDeleted = 0;

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch (strtolower($userAccountType)) {
            case "main":{
                $result = $subscription->listOfClientNotes($isDeleted,$guestSchoolId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of client notes";
                $response['error'] = true;
            }else{
                $response['notes'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of client notes";
            $response['error'] = true;
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

/// List of Client Reminder Notes
$app->post('/api/subscription/listOfClientReminderNotes', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfClientReminderNotes";
    $apiParent = "subscription";

    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch (strtolower($userAccountType)) {
            case "main":{
                $result = $subscription->listOfClientReminderNotes();
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of client reminder notes";
                $response['error'] = true;
            }else{
                $response['notes'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of client reminder notes";
            $response['error'] = true;
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

/// Create app variables
$app->post('/api/subscription/createAppVariables', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $appCurrentVersion = $request->getParsedBody()['app_current_version'];
    $appMinimumVersion = $request->getParsedBody()['app_minimum_version'];
    $appUpiId = $request->getParsedBody()['app_upi_id'];
    $gstin = $request->getParsedBody()['gstin'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "subscription";
    $apiName = "createAppVariables";

    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId,
                $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $subscription->createAppVariables($appCurrentVersion, $appMinimumVersion,
            $userId, $appUpiId, $gstin);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not update app variables";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not update app variables";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not update app variables";
            $response['error'] = true;
        }

        if($isCompressed > 0){
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});