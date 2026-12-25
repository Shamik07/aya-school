<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

$app->post('/api/guardian/createUpdateGuardian', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");

    $type = $request->getParsedBody()['type'];

    $studentId = $request->getParsedBody()['student_id'];
    $guardianId = $request->getParsedBody()['guardian_id'];
    $guardianUserSubAccountType = $request->getParsedBody()['guardian_user_sub_account_type'];
    $guardianHasImage = $request->getParsedBody()['guardian_has_image'];
    $guardianImageLink = $request->getParsedBody()['guardian_image_link'];
    $guardianFirstName = $request->getParsedBody()['guardian_first_name'];
    $guardianMiddleName = $request->getParsedBody()['guardian_middle_name'];
    $guardianLastName = $request->getParsedBody()['guardian_last_name'];
    $guardianAbb = $request->getParsedBody()['guardian_abb'];
    $guardianEmailAddress = $request->getParsedBody()['guardian_email_address'];
    $guardianPhoneNumber = $request->getParsedBody()['guardian_phone_number'];
    $guardianLocalAddress = $request->getParsedBody()['guardian_local_address'];
    $guardianReceiveSmsNotification = $request->getParsedBody()['guardian_receive_sms_notification'];
    $guardianAppActivate = $request->getParsedBody()['guardian_app_activate'];

    $guardianDateOfBirth = $request->getParsedBody()['guardian_date_of_birth'];
    $guardianSex = $request->getParsedBody()['guardian_sex'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $canLeaveFeedback = $request->getParsedBody()['can_leave_feedback'];
    $skypeId = $request->getParsedBody()['skype_id'];
    $relationship = $request->getParsedBody()['relationship'];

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
    $apiParent = "guardian";
    $apiName = "createUpdateGuardian";

    $guardian = new guardian();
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
            $result = $guardian->createGuardian($schoolId, $studentId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                $guardianAbb,$guardianHasImage,$guardianImageLink,$guardianDateOfBirth,$guardianSex,
                $canLeaveFeedback,$userPrimeId, $userAccountId, $userSubAccountType,
                $skypeId, $relationship);
        } else {
            /// Edit
            $result = $guardian->updateGuardianWithGuardianId($guardianId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                $guardianAbb,$guardianHasImage,$guardianImageLink,$guardianDateOfBirth,$guardianSex,$isDeleted,
                $canLeaveFeedback,$userPrimeId, $userAccountId, $userSubAccountType,
                $skypeId, $relationship);
        }
        
        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create or update guardian";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create or update guardian";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create or update guardian";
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

$app->post('/api/guardian/listOfPrimeGuardians', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");

    $type = $request->getParsedBody()['type']; // all or school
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
    $apiParent = "guardian";
    $apiName = "listOfPrimeGuardians";
    $isDeleted = 0;

    $guardian = new guardian();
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

        if (strcasecmp($type, 'school') == 0) {
            $result = $guardian->listOfSchoolGuardians($isDeleted,$selectId);
        } else {
            $result = $guardian->listOfAllGuardians($isDeleted);
        }

        if (isset($result)) {
            $response['school_guardians'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guardians list is empty";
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

$app->post('/api/guardian/listOfDeletedGuardians', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");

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
    $apiParent = "guardian";
    $apiName = "listOfDeletedGuardians";
    $isDeleted = 1;

    $guardian = new guardian();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $guardian->listOfAllGuardians($isDeleted);

        if (isset($result)) {
            $response['list_of_deleted_guardians'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Deleted Guardians list is empty";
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

$app->post('/api/guardian/getIndividualGuardian', function ($request) {

    require_once(dirname(__FILE__)."/../tools/guardian.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $guardianId = $request->getParsedBody()['guardian_id'];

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
    $apiParent = "guardian";
    $apiName = "getIndividualGuardian";

    $guardian = new guardian();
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

        $result = $guardian->getIndividualGuardian($guardianId);

        if (isset($result)) {
            $response['individual_guardian'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find individual guardian";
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
