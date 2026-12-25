<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

// List of notifications
$app->post('/api/notification/listOfNotifications', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/notifications.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "notification";
    $apiName = "listOfNotifications";

    $subscription = new subscription();
    $notifications = new notifications();
    $user = new user();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType,$userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch (strtolower($userAccountType)) {
            case "student": {
                $result = $notifications->listOfStudentNotifications($userAccountId);
            }
                break;

            case "teacher": {
                $result = $notifications->listOfTeacherNotifications($userAccountId);
            }
                break;

            case "guardian": {
                $result = $notifications->listOfGuardianNotifications($userAccountId);
            }
                break;

            case "staff": {
                $result = $notifications->listOfStaffNotifications($userAccountId);
            }
                break;

            case "exstudent": {
                $result = $notifications->listOfExStudentNotifications($userAccountId);
            }
                break;

            case "guest": {
                $result = $notifications->listOfGuestNotifications($userId);
            }
                break;

            case "principal": {
                $result = $notifications->listOfPrincipalNotifications($userAccountId);
            }
                break;

            case "schooladmin": {
                $result = $notifications->listOfSchoolAdminNotifications($userAccountId);
            }
                break;

            case "main": {
                $result = $notifications->listOfMainNotifications($userAccountId);
            }
                break;

            case "trustee": {
                $isDeleted = 0;
                $result = $notifications->listOfTrusteeNotifications($userAccountId,$isDeleted);
            }
                break;

            default: {
                $result = $notifications->listOfGuestNotifications($userId);
            }
                break;
        }

        if (isset($result)) {
            $response['list_of_notifications'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of notifications";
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

// List of notifications
$app->post('/api/notification/listOfDeletedNotifications', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/notifications.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime;


    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "notification";
    $apiName = "listOfDeletedNotifications";

    $subscription = new subscription();
    $notifications = new notifications();
    $user = new user();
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
            case "student": {
                $result = $notifications->listOfDeletedStudentNotifications($userAccountId);
            }
                break;

            case "teacher": {
                $result = $notifications->listOfDeletedTeacherNotifications($userAccountId);
            }
                break;

            case "guardian": {
                $result = $notifications->listOfDeletedGuardianNotifications($userAccountId);
            }
                break;

            case "staff": {
                $result = $notifications->listOfDeletedStaffNotifications($userAccountId);
            }
                break;

            case "exstudent": {
                $result = $notifications->listOfDeletedExStudentNotifications($userAccountId);
            }
                break;

            case "guest": {
                $result = $notifications->listOfDeletedGuestNotifications($userAccountId);
            }
                break;

            case "principal": {
                $result = $notifications->listOfDeletedPrincipalNotifications($userAccountId);
            }
                break;

            case "schooladmin": {
                $result = $notifications->listOfDeletedSchoolAdminNotifications($userAccountId);
            }
                break;

            case "main": {
                $result = $notifications->listOfDeletedMainNotifications($userAccountId);
            }
                break;

            case "trustee": {
                $isDeleted = 1;
                $result = $notifications->listOfTrusteeNotifications($userAccountId,$isDeleted);
            }
                break;

            default: {
                $result = $notifications->listOfDeletedGuestNotifications($userAccountId);
            }
                break;
        }

        if (isset($result)) {
            $response['list_of_deleted_notifications'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of deleted notifications";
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

// Delete notification
$app->post('/api/notification/deleteNotification', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/notifications.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $notificationId = $request->getParsedBody()['notification_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". notification_id - ".$notificationId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "notification";
    $apiName = "deleteNotification";

    $subscription = new subscription();
    $notifications = new notifications();
    $user = new user();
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
                $result = $notifications->deleteStudentNotification($notificationId);
            }break;

            case "teacher": {
                $result = $notifications->deleteTeacherNotification($notificationId);
            }break;

            case "guardian": {
                $result = $notifications->deleteGuardianNotification($notificationId);
            }break;

            case "staff": {
                $result = $notifications->deleteStaffNotification($notificationId);
            }break;

            case "exstudent": {
                $result = $notifications->deleteExStudentNotification($notificationId);
            }break;

            case "guest": {
                $result = $notifications->deleteGuestNotification($notificationId);
            }break;

            case "principal": {
                $result = $notifications->deletePrincipalNotification($notificationId);
            }break;

            case "schooladmin": {
                $result = $notifications->deleteSchoolAdminNotification($notificationId);
            }break;

            case "main": {
                $result = $notifications->deleteMainNotification($notificationId);
            }break;

            case "trustee": {
                $result = $notifications->deleteTrusteeNotification($notificationId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not delete notification";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not delete notification";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not delete notification";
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

// delete all dismissible notifications
$app->post('/api/notification/deleteAllDismissibleNotifications', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/notifications.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "notification";
    $apiName = "deleteAllDismissibleNotifications";

    $subscription = new subscription();
    $notifications = new notifications();
    $user = new user();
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
            case "student": {
                $result = $notifications->deleteAllDismissibleStudentNotifications($userAccountId);
            }break;

            case "teacher": {
                $result = $notifications->deleteAllDismissibleTeacherNotifications($userAccountId);
            }break;

            case "guardian": {
                $result = $notifications->deleteAllDismissibleGuardianNotifications($userAccountId);
            }break;

            case "staff": {
                $result = $notifications->deleteAllDismissibleStaffNotifications($userAccountId);
            }break;

            case "exstudent": {
                $result = $notifications->deleteAllDismissibleExStudentNotifications($userAccountId);
            }break;

            case "guest": {
                $result = $notifications->deleteAllDismissibleGuestNotifications($userId);
            }break;

            case "principal": {
                $result = $notifications->deleteAllDismissiblePrincipalNotifications($userAccountId);
            }break;

            case "schooladmin": {
                $result = $notifications->deleteAllDismissibleSchoolAdminNotifications($userAccountId);
            }break;

            case "main": {
                $result = $notifications->deleteAllDismissibleMainNotifications($userAccountId);
            }break;

            case "trustee": {
                $result = $notifications->deleteAllDismissibleTrusteeNotifications($userAccountId);
            }break;

            default: {
                $result = $notifications->deleteAllDismissibleGuestNotifications($userId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not delete all notifications";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not delete all notifications";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not delete all notifications";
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