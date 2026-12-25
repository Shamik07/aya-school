<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

$app->post('/api/staff/createUpdateStaffEmployeeMedicalInformation', function ($request) {

    require_once(dirname(__FILE__)."/../tools/staff.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $staffId = $request->getParsedBody()['staff_id'];

    $staffUserSubAccountType = $request->getParsedBody()['staff_user_sub_account_type'];
    $staffHasImage = $request->getParsedBody()['staff_has_image'];
    $staffImageLink = $request->getParsedBody()['staff_image_link'];
    $staffAbb = $request->getParsedBody()['staff_abb'];
    $staffFirstName = $request->getParsedBody()['staff_first_name'];
    $staffMiddleName = $request->getParsedBody()['staff_middle_name'];
    $staffLastName = $request->getParsedBody()['staff_last_name'];
    $staffEmailAddress = $request->getParsedBody()['staff_email_address'];
    $staffPhoneNumber = $request->getParsedBody()['staff_phone_number'];
    $staffLocalAddress = $request->getParsedBody()['staff_local_address'];
    $staffReceiveSmsNotification = $request->getParsedBody()['staff_receive_sms_notification'];
    $staffActivateApp = $request->getParsedBody()['staff_activate_app'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $isPublic = $request->getParsedBody()['is_public'];

    $staffJobTitle = $request->getParsedBody()['staff_job_title'];
    $staffQualification = $request->getParsedBody()['staff_qualification'];
    $staffBio = $request->getParsedBody()['staff_bio'];
    $staffSince = $request->getParsedBody()['staff_since'];

    $medicalInformationIsUploaded = $request->getParsedBody()['medical_information_is_uploaded'];
    $familyDoctorName = $request->getParsedBody()['family_doctor_name'];
    $familyDoctorPhoneNumber = $request->getParsedBody()['family_doctor_phone_number'];
    $bloodGroup = $request->getParsedBody()['blood_group'];
    $allergies = $request->getParsedBody()['allergies'];
    $specialNeeds = $request->getParsedBody()['special_needs'];
    $emergencyContactName = $request->getParsedBody()['emergency_contact_name'];
    $emergencyContactNumber = $request->getParsedBody()['emergency_contact_number'];

    $employeeRegId = $request->getParsedBody()['employee_reg_id'];
    $shiftStartTime = $request->getParsedBody()['shift_start_time'];
    $shiftEndTime = $request->getParsedBody()['shift_end_time'];
    $numberOfWorkingHours = $request->getParsedBody()['number_of_working_hours'];
    $enableAutoAttendance = $request->getParsedBody()['enable_auto_attendance'];
    $hasHourlyAttendance = $request->getParsedBody()['has_hourly_attendance'];
    $hasPerformanceReviews = $request->getParsedBody()['has_performance_reviews'];
    $employeeSex = $request->getParsedBody()['employee_sex'];
    $dateOfBirth = $request->getParsedBody()['date_of_birth'];

    $hasSupervisor = $request->getParsedBody()['has_supervisor'];
    $supervisorEmployeeId = $request->getParsedBody()['supervisor_employee_id'];
    $skypeId = $request->getParsedBody()['skype_id'];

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
    $apiParent = "staff";
    $apiName = "createUpdateStaffEmployeeMedicalInformation";

    $staff = new staff();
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

        if(strcasecmp($type, 'create') == 0)
        {
            /// Create
            $result = $staff->createStaffEmployeeMedicalInformation(
                $schoolId,$staffUserSubAccountType,$staffHasImage,$staffImageLink,$staffAbb,
                $staffFirstName,$staffMiddleName,$staffLastName,
                $staffEmailAddress,$staffPhoneNumber,$staffLocalAddress,
                $staffReceiveSmsNotification,$staffActivateApp,$isPublic,
                $staffJobTitle,$staffQualification,$staffBio,$staffSince,
                $medicalInformationIsUploaded,$familyDoctorName,$familyDoctorPhoneNumber,
                $bloodGroup,$allergies,$specialNeeds,$emergencyContactName,$emergencyContactNumber,
                $employeeRegId,$shiftStartTime,$shiftEndTime,$numberOfWorkingHours,$enableAutoAttendance,
                $hasHourlyAttendance,$hasPerformanceReviews,$employeeSex,
                $hasSupervisor,$supervisorEmployeeId,$dateOfBirth,
                $userPrimeId,$userAccountId,$userSubAccountType,$skypeId);
        } else {
            /// Edit
            $result = $staff->updateStaffEmployeeMedicalInformation(
                $staffId,$staffUserSubAccountType,$staffHasImage,$staffImageLink,$staffAbb,
                $staffFirstName,$staffMiddleName,$staffLastName,
                $staffEmailAddress,$staffPhoneNumber,$staffLocalAddress,
                $staffReceiveSmsNotification,$staffActivateApp,$isPublic,
                $staffJobTitle,$staffQualification,$staffBio,$staffSince,
                $medicalInformationIsUploaded,$familyDoctorName,$familyDoctorPhoneNumber,
                $bloodGroup,$allergies,$specialNeeds,$emergencyContactName,$emergencyContactNumber,
                $employeeRegId,$shiftStartTime,$shiftEndTime,$numberOfWorkingHours,$enableAutoAttendance,
                $hasHourlyAttendance,$hasPerformanceReviews,$employeeSex,
                $hasSupervisor,$supervisorEmployeeId,$dateOfBirth,
                $isDeleted,$userPrimeId,$userAccountId,$userSubAccountType,$skypeId);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create or update staff employee medical information";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create or update staff employee medical information";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create or update staff employee medical information";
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

$app->post('/api/staff/getIndividualStaff', function ($request) {

    require_once(dirname(__FILE__)."/../tools/staff.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $staffId = $request->getParsedBody()['staff_id'];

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
    $apiParent = "staff";
    $apiName = "getIndividualStaff";

    $staff = new staff();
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

        $result = $staff->getIndividualStaff($staffId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not get individual staff details";
                $response['error'] = true;
            }else{
                $response['individual_staff'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not get individual staff details";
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

$app->post('/api/staff/listOfStaff', function ($request) {

    require_once(dirname(__FILE__)."/../tools/staff.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $selectId = $request->getParsedBody()['select_id'];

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
        .". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "staff";
    $apiName = "listOfStaff";

    $staff = new staff();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);
    $isDeleted = 0;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($type, 'all') == 0) {
            $result = $staff->listOfAllStaff($isDeleted);
        } else {
            $result = $staff->listOfSchoolStaff($isDeleted,$selectId);
        }

        if (isset($result)) {
            $response['school_staff'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of staff is empty";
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

$app->post('/api/staff/selectStaff', function ($request) {

    require_once(dirname(__FILE__)."/../tools/staff.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $selectId = $request->getParsedBody()['select_id'];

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
        .". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "staff";
    $apiName = "selectStaff";

    $staff = new staff();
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

        if (strcasecmp($type, 'bus') == 0) {
            $result = $staff->selectNonBusStaff($selectId,$schoolId);
        } else {
            $result = $staff->selectStaff($schoolId);
        }

        if (isset($result)) {
            $response['select'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Prime staff list is empty";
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

$app->post('/api/staff/listOfDeletedStaff', function ($request) {

    require_once(dirname(__FILE__)."/../tools/staff.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];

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
    $apiParent = "staff";
    $apiName = "listOfDeletedStaff";

    $staff = new staff();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);
    $isDeleted = 1;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($type, 'all') == 0) {
            $result = $staff->listOfAllStaff($isDeleted);
        } else {
            $result = $staff->listOfSchoolStaff($isDeleted,$schoolId);
        }

        if (isset($result)) {
            $response['list_of_staff'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of staff is empty";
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