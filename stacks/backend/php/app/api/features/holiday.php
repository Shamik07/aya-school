<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create update holiday
$app->post('/api/holiday/createUpdateHoliday', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/holiday.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $individualUserPrimeId = $request->getParsedBody()['individual_user_prime_id'];
    $individualUserAccountId = $request->getParsedBody()['individual_user_account_id'];
    $individualUserSubAccountType = $request->getParsedBody()['individual_user_sub_account_type'];
    $holidayType = $request->getParsedBody()['holiday_type'];
    $holidayId = $request->getParsedBody()['holiday_id'];
    $holidayTitle = $request->getParsedBody()['holiday_title'];
    $holidayDescription = $request->getParsedBody()['holiday_description'];
    $holidayHasImage = $request->getParsedBody()['holiday_has_image'];
    $holidayImageLink = $request->getParsedBody()['holiday_image_link'];
    $holidayFromDate = $request->getParsedBody()['holiday_from_date'];
    $holidayToDate = $request->getParsedBody()['holiday_to_date'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $isRegular = $request->getParsedBody()['is_regular'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $date1 = date_create($holidayToDate);
    $date2 = date_create($holidayFromDate);

    $diff = date_diff($date1,$date2);

    $numberOfDays = $diff->format("%a");

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". type - " . $type . ". user_id - " . $userId .
        ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType . ". holiday_type - " . $holidayType .
        ". holiday_id - " . $holidayId . ". school_id - " . $schoolId . ". holiday_title - " . $holidayTitle .
        ". holiday_description - " . $holidayDescription . ". holiday_has_image - " . $holidayHasImage . ". holiday_image_link - " . $holidayImageLink .
        ". holiday_from_date - " . $holidayFromDate . ". holiday_to_date - " . $holidayToDate .
        ". is_deleted - " . $isDeleted . ". number_of_days - " . $numberOfDays .
        ". school_class_id - " . $schoolClassId . ". school_div_id - " . $schoolDivId . ". individual_user_prime_id - " . $individualUserPrimeId .
        ". individual_user_account_id - " . $individualUserAccountId . ". individual_user_sub_account_type - " . $individualUserSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateHoliday";
    $apiParent = "holiday";

    $holiday = new holiday();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }
        if (strcasecmp($type, 'create') == 0) {
            /// Create

            switch (strtolower($holidayType)) {
                case "all": {
                    $result = $holiday->createAllHoliday($schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "school": {
                    $result = $holiday->createSchoolHoliday($schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "class": {
                    $result = $holiday->createClassHoliday($schoolClassId, $schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "division": {
                    $result = $holiday->createDivisionHoliday($schoolDivId, $schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "students": {
                    $result = $holiday->createStudentsHoliday($schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "teachers": {
                    $result = $holiday->createTeachersHoliday($schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "staff": {
                    $result = $holiday->createStaffHoliday($schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isRegular);
                }
                    break;
                case "individual": {
                    $isLeaveApplication = 0;
                    $result = $holiday->createIndividualHoliday($individualUserPrimeId,$individualUserAccountId,$individualUserSubAccountType,
                        $schoolId, $holidayTitle, $holidayDescription,
                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                        $holidayFromDate, $holidayToDate,
                        $userPrimeId, $userAccountId, $userSubAccountType,$isLeaveApplication,$isRegular);
                }
                    break;
            }

        } else {
            /// Edit
            switch (strtolower($holidayType)) {
                case "all": {
                    $result = $holiday->updateAllHoliday($holidayId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "school": {
                    $result = $holiday->updateSchoolHoliday($holidayId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "class": {
                    $result = $holiday->updateClassHoliday($holidayId,$schoolClassId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "division": {
                    $result = $holiday->updateDivisionHoliday($holidayId,$schoolDivId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "students": {
                    $result = $holiday->updateStudentsHoliday($holidayId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "teachers": {
                    $result = $holiday->updateTeachersHoliday($holidayId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "staff": {
                    $result = $holiday->updateStaffHoliday($holidayId,$holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
                case "individual": {
                    $result = $holiday->updateIndividualHoliday($holidayId,$individualUserPrimeId,$individualUserAccountId,$individualUserSubAccountType,
                        $holidayTitle,$holidayDescription,
                        $holidayHasImage,$holidayImageLink,$numberOfDays,
                        $holidayFromDate,$holidayToDate,$isDeleted,
                        $userPrimeId,$userAccountId,$userSubAccountType,$isRegular);
                }
                    break;
            }
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create or update holiday";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create or update holiday";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create or update holiday";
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

/// List of holidays
$app->post('/api/holiday/listOfHolidays', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/holiday.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $showRegular = $request->getParsedBody()['show_regular'];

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
        ". type - " . $type . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfHolidays";
    $apiParent = "holiday";
    $isDeleted = 0;

    $holiday = new holiday();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch (strtolower($type)) {
            case "all":
            case "school":
            case "class":
            case "division":
            case "students":
            case "teachers":
            case "staff":
            case "individual":{
                $result = $holiday->listOfHolidays($type, $schoolId, $isDeleted,$showRegular);
            }break;

            case "my": {
                $result = $holiday->listOfMyHolidays($schoolId, $userPrimeId, $userAccountId,
                    $userSubAccountType,$showRegular);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of holidays";
                $response['error'] = true;
            }else{
                $response['holidays'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of holidays";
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

/// Individual holiday
$app->post('/api/holiday/getIndividualHoliday', function ($request) {

    require_once(dirname(__FILE__)."/../tools/holiday.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $holidayId = $request->getParsedBody()['holiday_id'];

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
    $apiName = "getIndividualHoliday";
    $apiParent = "holiday";

    $holiday = new holiday();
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

        $result = $holiday->getIndividualHoliday($holidayId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual holiday";
                $response['error'] = true;
            }else{
                $response['individual_holiday'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual holiday";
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

/// List of deleted holidays
$app->post('/api/holiday/listOfDeletedHolidays', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/holiday.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $showRegular = $request->getParsedBody()['show_regular'];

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
        ". type - " . $type . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedHolidays";
    $apiParent = "holiday";
    $isDeleted = 1;

    $holiday = new holiday();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }
        switch (strtolower($type)) {
            case "all": {
                $result = $holiday->listOfHolidays($type, $schoolId,
                    $isDeleted, $showRegular);
            }
                break;
            case "school": {
                $result = $holiday->listOfSchoolHoliday($schoolId, $isDeleted);
            }
                break;
            case "class": {
                $result = $holiday->listOfClassHoliday($schoolId, $isDeleted);
            }
                break;
            case "division": {
                $result = $holiday->listOfDivisionHoliday($schoolId, $isDeleted);
            }
                break;
            case "students": {
                $result = $holiday->listOfStudentsHoliday($schoolId, $isDeleted);
            }
                break;
            case "teachers": {
                $result = $holiday->listOfTeachersHoliday($schoolId, $isDeleted);
            }
                break;
            case "staff": {
                $result = $holiday->listOfStaffHoliday($schoolId, $isDeleted);
            }
                break;
            case "individual": {
                $result = $holiday->listOfIndividualHoliday($schoolId, $isDeleted);
            }
                break;

            default: {
                $result = $holiday->listOfHolidays($type, $schoolId,
                    $isDeleted, $showRegular);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of holidays";
                $response['error'] = true;
            }else{
                $response['holiday'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of holidays";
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

/// Download holiday template
$app->post('/api/holiday/downloadTemplateHolidays', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/holiday.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $holidayId = $request->getParsedBody()['holiday_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "holiday";
    $apiName = "downloadTemplateHolidays";

    $holiday = new holiday();
    $user = new user();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
    } else {
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;
    }

    return json_encode($response);
});

/// Upload holiday template
$app->post('/api/holiday/uploadTemplateHolidays', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/holiday.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "holiday";
    $apiName = "uploadTemplateHolidays";

    $holiday = new holiday();
    $user = new user();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
    } else {
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;
    }

    return json_encode($response);
});

