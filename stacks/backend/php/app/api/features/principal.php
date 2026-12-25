<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create Update Principal
$app->post('/api/principal/createUpdatePrincipalEmployeeMedicalInformation', function ($request) {

    require_once(dirname(__FILE__)."/../tools/principal.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $principalId = $request->getParsedBody()['principal_id'];

    $principalUserSubAccountType = $request->getParsedBody()['principal_user_sub_account_type'];
    $principalHasImage = $request->getParsedBody()['principal_has_image'];
    $principalImageLink = $request->getParsedBody()['principal_image_link'];
    $principalFirstName = $request->getParsedBody()['principal_first_name'];
    $principalMiddleName = $request->getParsedBody()['principal_middle_name'];
    $principalLastName = $request->getParsedBody()['principal_last_name'];
    $principalAbb = $request->getParsedBody()['principal_abb'];
    $principalEmailAddress = $request->getParsedBody()['principal_email_address'];
    $principalPhoneNumber = $request->getParsedBody()['principal_phone_number'];
    $principalLocalAddress = $request->getParsedBody()['principal_local_address'];
    $principalReceiveSmsNotification = $request->getParsedBody()['principal_receive_sms_notification'];
    $principalActivateApp = $request->getParsedBody()['principal_activate_app'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $isPublic = $request->getParsedBody()['is_public'];
    
    $principalJobTitle = $request->getParsedBody()['principal_job_title'];
    $principalQualification = $request->getParsedBody()['principal_qualification'];
    $principalBio = $request->getParsedBody()['principal_bio'];
    $principalSince = $request->getParsedBody()['principal_since'];
    $principalTitle = $request->getParsedBody()['principal_title'];
    $principalMessage = $request->getParsedBody()['principal_message'];
    $principalDescription = $request->getParsedBody()['principal_description'];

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
    $apiParent = "principal";
    $apiName = "createUpdatePrincipalEmployeeMedicalInformation";

    $principal = new principal();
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
            $result = $principal->createPrincipalEmployeeMedicalInformation(
                $schoolId,$principalUserSubAccountType,$principalHasImage,$principalImageLink,$principalAbb,
                $principalFirstName,$principalMiddleName,$principalLastName,
                $principalEmailAddress,$principalPhoneNumber,$principalLocalAddress,
                $principalReceiveSmsNotification,$principalActivateApp,$isPublic,
                $principalJobTitle,$principalQualification,$principalBio,$principalSince,
                $principalTitle,$principalMessage,$principalDescription,
                $medicalInformationIsUploaded,$familyDoctorName,$familyDoctorPhoneNumber,
                $bloodGroup,$allergies,$specialNeeds,$emergencyContactName,$emergencyContactNumber,
                $employeeRegId,$shiftStartTime,$shiftEndTime,$numberOfWorkingHours,$enableAutoAttendance,
                $hasHourlyAttendance,$hasPerformanceReviews,$employeeSex,
                $hasSupervisor,$supervisorEmployeeId,$dateOfBirth,
                $userPrimeId,$userAccountId,$userSubAccountType,$skypeId);
        } else {
            /// Edit
            $result = $principal->updatePrincipalEmployeeMedicalInformation(
                $principalId,$principalUserSubAccountType,$principalHasImage,$principalImageLink,$principalAbb,
                $principalFirstName,$principalMiddleName,$principalLastName,
                $principalEmailAddress,$principalPhoneNumber,$principalLocalAddress,
                $principalReceiveSmsNotification,$principalActivateApp,$isPublic,
                $principalJobTitle,$principalQualification,$principalBio,$principalSince,
                $principalTitle,$principalMessage,$principalDescription,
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
                    $response['error_message'] = "Could not create/update principal account. Please try again";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create/update principal account. Please try again";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create/update principal account. Please try again";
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

$app->post('/api/principal/getIndividualPrincipal', function ($request) {

    require_once(dirname(__FILE__)."/../tools/principal.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $principalId = $request->getParsedBody()['principal_id'];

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
    $apiParent = "principal";
    $apiName = "getIndividualPrincipal";

    $principal = new principal();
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

        $result = $principal->getIndividualPrincipal($principalId);

        if (isset($result)) {
            $response['individual_principal'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not get individual principal";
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

/// List of Principals
$app->post('/api/principal/listOfPrincipals', function ($request) {

    require_once(dirname(__FILE__)."/../tools/principal.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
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
    $apiParent = "principal";
    $apiName = "listOfPrincipals";

    $principal = new principal();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);
    $isDeleted = 0;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($userAccountType, 'main') == 0) {
            if (strcasecmp($type, 'all') == 0) {
                $result = $principal->listOfAllPrincipals($isDeleted);
            } else {
                $result = $principal->listOfSchoolPrincipals($isDeleted,$selectId);
            }
        }else{
            $result = $principal->listOfSchoolPrincipals($isDeleted,$schoolId);
        }

        if (isset($result)) {
            $response['school_principals'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Principals list is empty";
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

$app->post('/api/principal/selectPrincipal', function ($request) {

    require_once(dirname(__FILE__)."/../tools/principal.php");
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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        .". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "principal";
    $apiName = "selectPrincipal";

    $principal = new principal();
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

        $result = $principal->selectPrincipal($schoolId);

        if (isset($result)) {
            $response['select'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Prime principals list is empty";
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

/// List of deleted Principals
$app->post('/api/principal/listOfDeletedPrincipals', function ($request) {

    require_once(dirname(__FILE__)."/../tools/principal.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        .". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "principal";
    $apiName = "listOfDeletedPrincipals";

    $principal = new principal();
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
            $result = $principal->listOfAllPrincipals($isDeleted);
        } else {
            $result = $principal->listOfSchoolPrincipals($isDeleted,$schoolId);
        }

        if (isset($result)) {
            $response['list_of_principals'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Deleted principals list is empty";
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