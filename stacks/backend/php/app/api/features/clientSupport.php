<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create support request
$app->post('/api/clientSupport/createSupportRequest', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/clientSupportRequest.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $clientSupportTitle = $request->getParsedBody()['client_support_title'];
    $clientSupportDescription = $request->getParsedBody()['client_support_description'];
    $clientSupportHasImage = $request->getParsedBody()['client_support_has_image'];
    $clientSupportImageLink = $request->getParsedBody()['client_support_image_link'];
    $clientSupportRoom = $request->getParsedBody()['client_support_room'];
    $clientSupportUrgencyLevel = $request->getParsedBody()['client_support_urgency_level'];
    $messageFirebaseId = $request->getParsedBody()['message_firebase_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". client_support_title - " . $clientSupportTitle . ". client_support_description - " . $clientSupportDescription .
        ". client_support_room - " . $clientSupportRoom . ". client_support_has_image - " . $clientSupportHasImage .
        ". client_support_image_link - " . $clientSupportImageLink . ". client_support_urgency_level - " . $clientSupportUrgencyLevel .
        ". message_firebase_id - " . $messageFirebaseId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "clientSupport";
    $apiName = "createSupportRequest";

    $clientSupportRequest = new clientSupportRequest();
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

        $result = $clientSupportRequest->createClientSupportRequest($clientSupportTitle, $clientSupportDescription, $clientSupportRoom,
            $clientSupportHasImage, $clientSupportImageLink, $clientSupportUrgencyLevel, $messageFirebaseId,
            $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create client support request";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create client support request";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create client support request";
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

/// close support request
$app->post('/api/clientSupport/closeSupportRequest', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/clientSupportRequest.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $clientSupportId = $request->getParsedBody()['client_support_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". client_support_id - " . $clientSupportId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "clientSupport";
    $apiName = "closeSupportRequest";

    $clientSupportRequest = new clientSupportRequest();
    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $clientSupportIsClosed = 1;
        $result = $clientSupportRequest->closeClientSupportRequest($clientSupportId, $clientSupportIsClosed,
            $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not close client support request";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not close client support request";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not close client support request";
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

/// Chat Message Support Request
$app->post('/api/clientSupport/chatMessageSupportRequest', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/clientSupportRequest.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $clientSupportId = $request->getParsedBody()['client_support_id'];
    $messageFirebaseId = $request->getParsedBody()['message_firebase_id'];
    $messageText = $request->getParsedBody()['message_text'];
    $messageType = $request->getParsedBody()['message_type'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". client_support_id - " . $clientSupportId .
        ". message_firebase_id - " . $messageFirebaseId . ". message_text - " . $messageText .
        ". message_type - " . $messageType . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "clientSupport";
    $apiName = "chatMessageSupportRequest";

    $clientSupportRequest = new clientSupportRequest();
    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if (strcasecmp($userAccountType, 'guest') == 0) {
            $isPrime = false;
        } else {
            $isPrime = true;
        }

        $result = $clientSupportRequest->chatMessageSupportRequest($clientSupportId, $messageFirebaseId, $messageText,
            $messageType, $isPrime, $userId,
            $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not submit chat message";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not submit chat message";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not submit chat message";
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

/// List of client support request
$app->post('/api/clientSupport/listOfClientSupportRequest', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/clientSupportRequest.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". type - " . $type;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "clientSupport";
    $apiName = "listOfClientSupportRequest";

    $clientSupportRequest = new clientSupportRequest();
    $subscription = new subscription();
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
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "guardian": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "teacher": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "staff": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "principal": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "exstudent": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "guest": {
                $result = $clientSupportRequest->getGuestClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "schooladmin": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "trustee": {
                $result = $clientSupportRequest->getClientSupportRequestList($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "main": {
                $result = $clientSupportRequest->getMainClientSupportRequestList($type, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Client Support request list is empty";
                $response['error'] = true;
            }else{
                $response['client_requests'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Client Support request list is empty";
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

/// Run this each time user is in client support chat activity
$app->post('/api/clientSupport/iAmInThisClientSupportChat', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/clientSupportRequest.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $clientSupportId = $request->getParsedBody()['client_support_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "clientSupport";
    $apiName = "iAmInThisClientSupportChat";

    $clientSupportRequest = new clientSupportRequest();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $clientSupportRequest->iAmInThisClientSupportChat($clientSupportId, $userId, $isPrime,
            $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not complete action";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not complete action";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not complete action";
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