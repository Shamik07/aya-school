<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

// List of settings
$app->post('/api/settings/listOfSettings', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/settings.php");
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

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". type - ".$type;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "settings";
    $apiName = "listOfSettings";

    $settings = new settings();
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

        switch (strtolower($type)) {
            case "student": {
                $result = $settings->listOfStudentSettings($userAccountId);
            }
                break;

            case "teacher": {
                $result = $settings->listOfTeacherSettings($userAccountId);
            }
                break;

            case "guardian": {
                $result = $settings->listOfGuardianSettings($userAccountId);
            }
                break;

            case "staff": {
                $result = $settings->listOfStaffSettings($userAccountId);
            }
                break;

            case "ex_student": {
                $result = $settings->listOfExStudentSettings($userAccountId);
            }
                break;

            case "guest": {
                $result = $settings->listOfGuestSettings($userId);
            }
                break;

            case "principal": {
                $result = $settings->listOfPrincipalSettings($userAccountId);
            }
                break;

            case "school_admin": {
                $result = $settings->listOfSchoolAdminSettings($userAccountId);
            }
                break;

            case "main": {
                $result = $settings->listOfMainSettings($userAccountId);
            }
                break;

            case "trustee": {
                $result = $settings->listOfTrusteeSettings($userAccountId);
            }
                break;

            default: {
                $result = $settings->listOfGuestSettings($userId);
            }
                break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['2'] = "Could not find list of settings";
                $response['3'] = true;
            }else{
                $response['1'] = $result;
                $response['2'] = "None";
                $response['3'] = false;
            }
        }else{
            $response['2'] = "Could not find list of settings";
            $response['3'] = true;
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
        $response['2'] = "Api token invalid";
        $response['3'] = true;

        if($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        }else{
            $response = json_encode($response);
        }
        return $response;
    }
});

// Delete setting
$app->post('/api/settings/changeSetting', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/settings.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $settingId = $request->getParsedBody()['setting_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". setting_id - ".$settingId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "settings";
    $apiName = "changeSetting";

    $settings = new settings();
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

        switch ($userAccountType) {
            case "student": {
                $result = $settings->changeStudentSetting($settingId);
            }break;

            case "teacher": {
                $result = $settings->changeTeacherSetting($settingId);
            }break;

            case "staff": {
                $result = $settings->changeStaffSetting($settingId);
            }break;

            case "principal": {
                $result = $settings->changePrincipalSetting($settingId);
            }break;

            case "schooladmin": {
                $result = $settings->changeSchoolAdminSetting($settingId);
            }break;

            case "exstudent": {
                $result = $settings->changeExStudentSetting($settingId);
            }
                break;

            case "guardian": {
                $result = $settings->changeGuardianSetting($settingId);
            }
                break;

            case "main": {
                $result = $settings->changeMainSetting($settingId);
            }break;

            case "trustee": {
                $result = $settings->changeTrusteeSetting($settingId);
            }break;

            case "guest": {
                $result = $settings->changeGuestSetting($settingId);
            }break;

            default: {
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not change setting";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not change setting";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not change setting";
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