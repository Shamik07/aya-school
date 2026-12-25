<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

// Create update enquiry
$app->post('/api/enquiries/createEnquiry', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $enquiryType = $request->getParsedBody()['enquiry_type']; // 0 admission  1 business  2 job openings  3 others
    $enquiryTitle = $request->getParsedBody()['enquiry_title'];
    $enquiryDescription = $request->getParsedBody()['enquiry_description'];
    $enquiryRoom = $request->getParsedBody()['enquiry_room'];
    $enquiryHasImage = $request->getParsedBody()['enquiry_has_image'];
    $enquiryImageLink = $request->getParsedBody()['enquiry_image_link'];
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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType .
        ". guest_school_id - " . $guestSchoolId . ". enquiry_type - " . $enquiryType . ". enquiry_title - " . $enquiryTitle . ". enquiry_description - " . $enquiryDescription .
        ". enquiry_room - " . $enquiryRoom . ". enquiry_has_image - " . $enquiryHasImage . ". message_firebase_id - " . $messageFirebaseId
        . ". enquiry_image_link - " . $enquiryImageLink;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "createEnquiry";

    $enquiries = new enquiries();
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

        $result = $enquiries->createEnquiry($guestSchoolId, $enquiryTitle, $enquiryDescription, $enquiryRoom,
            $enquiryHasImage, $enquiryImageLink, $enquiryType, $messageFirebaseId,
            $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not create enquiry";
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
$app->post('/api/enquiries/closeEnquiry', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $enquiryId = $request->getParsedBody()['enquiry_id'];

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
        ". enquiry_id - " . $enquiryId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "closeEnquiry";

    $enquiries = new enquiries();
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

        $result = $enquiries->closeEnquiry($enquiryId,
            $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not close enquiry";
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

// List of enquiries
$app->post('/api/enquiries/listOfEnquiries', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");
    require_once(dirname(__FILE__) . "/../tools/school.php");

    $type = $request->getParsedBody()['type']; // my myschool all school student guardian teacher staff principal exstudent guest trustee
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
        ". type - " . $type . ". user_id - " . $userId . ". is_prime - " . $isPrime .
        ". user_sub_account_type - " . $userSubAccountType . ". guest_school_id - " . $guestSchoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "listOfEnquiries";

    $enquiries = new enquiries();
    $user = new user();
    $subscription = new subscription();
    $school = new school();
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

        switch ($userAccountType) {
            case "student":
            case "guardian":
            case "teacher":
            case "staff":
            case "principal":
            case "trustee":
            case "exstudent": {
                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                if (strcasecmp($type, 'my') == 0) {
                    $result = $enquiries->getListOfMyEnquiries($isDeleted, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                } else if (strcasecmp($type, 'myschool') == 0) {
                    $result = $enquiries->getListOfMySchoolEnquiries($isDeleted, $guestSchoolId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
            }
                break;

            case "guest": {
                if (strcasecmp($type, 'my') == 0) {
                    $result = $enquiries->getListOfMyEnquiries($isDeleted, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                } else if (strcasecmp($type, 'myschool') == 0) {
                    $result = $enquiries->getListOfMySchoolEnquiries($isDeleted, $guestSchoolId, $userId, $isPrime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
            }
                break;

            case "main" : {
                if (strcasecmp($type, 'school') == 0) {
                    $result = $enquiries->getListOfSchoolEnquiries($isDeleted, $guestSchoolId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                } else if (strcasecmp($type, 'allguestschool') == 0) {
                    $result = $enquiries->getListOfAllGuestSchoolEnquiries($isDeleted,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                } else if (strcasecmp($type, 'all') == 0) {
                    $result = $enquiries->getListOfAllEnquiries($isDeleted,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
            }
                break;

            case "schooladmin" : {
                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                switch ($type) {
                    case "student": {
                        $result = $enquiries->getListOfStudentsEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "teacher": {
                        $result = $enquiries->getListOfTeachersEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "guardian": {
                        $result = $enquiries->getListOfGuardiansEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "staff": {
                        $result = $enquiries->getListOfStaffEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "principal": {
                        $result = $enquiries->getListOfPrincipalsEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "trustee": {
                        $result = $enquiries->getListOfTrusteesEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "exstudent": {
                        $result = $enquiries->getListOfExStudentsEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;

                    case "guest": {
                        $result = $enquiries->getListOfGuestsEnquiries($isDeleted, $guestSchoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                        break;
                }
            }
                break;
        }

        if (isset($result)) {
            $response['enquiries'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of enquiries";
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

// Chat message enquiry
$app->post('/api/enquiries/chatMessageEnquiry', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $enquiryId = $request->getParsedBody()['enquiry_id'];
    $messageFirebaseId = $request->getParsedBody()['message_firebase_id'];
    $messageText = $request->getParsedBody()['message_text'];
    $messageType = $request->getParsedBody()['message_type'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". enquiry_id - " . $enquiryId . ". user_id - " . $userId . ". is_prime - " . $isPrime . ". message_firebase_id - " . $messageFirebaseId .
        ". message_text - " . $messageText . ". message_type - " . $messageType . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "chatMessageEnquiry";

    $enquiries = new enquiries();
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

        $result = $enquiries->chatMessageEnquiry($enquiryId, $messageFirebaseId, $messageText,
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

// mute chat enquiry
$app->post('/api/enquiries/muteChatEnquiry', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $enquiryId = $request->getParsedBody()['enquiry_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". enquiry_id - " . $enquiryId . ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "muteChatEnquiry";

    $enquiries = new enquiries();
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

        $result = $enquiries->muteEnquiry($enquiryId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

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

// call this in OnCreate of enquiry chat and on close of enquiry chat
$app->post('/api/enquiries/setMessageReadCountChatEnquiry', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $enquiryId = $request->getParsedBody()['enquiry_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType .
        ". is_prime - " . $isPrime . ". enquiry_id - " . $enquiryId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "setMessageReadCountChatFeedback";

    $enquiries = new enquiries();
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

        $result = $enquiries->setMessageReadCountChatEnquiry($enquiryId, $isPrime, $userId,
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

// List of enquiries
$app->post('/api/enquiries/listOfDeletedEnquiries', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // my myschool all school student guardian teacher staff principal exstudent guest trustee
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
        ". type - " . $type . ". user_id - " . $userId . ". is_prime - " . $isPrime .
        ". user_sub_account_type - " . $userSubAccountType . ". guest_school_id - " . $guestSchoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "listOfDeletedEnquiries";

    $enquiries = new enquiries();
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

        switch ($type) {
            case "my": {
                $result = $enquiries->getListOfMyEnquiries($isDeleted, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "myschool": {
                $result = $enquiries->getListOfMySchoolEnquiries($isDeleted, $guestSchoolId, $userId, $isPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "all": {
                $result = $enquiries->getListOfAllEnquiries($isDeleted,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "school": {
                $result = $enquiries->getListOfSchoolEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "student": {
                $result = $enquiries->getListOfStudentsEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "teacher": {
                $result = $enquiries->getListOfTeachersEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "guardian": {
                $result = $enquiries->getListOfGuardiansEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "staff": {
                $result = $enquiries->getListOfStaffEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "principal": {
                $result = $enquiries->getListOfPrincipalsEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "trustee": {
                $result = $enquiries->getListOfTrusteesEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "exstudent": {
                $result = $enquiries->getListOfExStudentsEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "guest": {
                $result = $enquiries->getListOfGuestsEnquiries($isDeleted, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;
        }

        if (isset($result)) {
            $response['list_of_enquiries'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of enquiries";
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

/// check for active enquiry
$app->post('/api/enquiries/checkForActiveEnquiry', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/enquiries.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". guest_school_id - " . $guestSchoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "enquiries";
    $apiName = "checkForActiveEnquiry";

    $enquiries = new enquiries();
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

        $result = $enquiries->checkForActiveEnquiry($guestSchoolId,
            $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find an active enquiry";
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
