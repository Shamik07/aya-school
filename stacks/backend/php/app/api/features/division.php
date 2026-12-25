<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create update batch
$app->post('/api/division/createUpdateDivision', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $type = $request->getParsedBody()['type'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $studentChatRoom = $request->getParsedBody()['student_chat_room'];
    $guardianChatRoom = $request->getParsedBody()['guardian_chat_room'];
    $hasStudentChatRoom = $request->getParsedBody()['has_student_chat_room'];
    $hasGuardianChatRoom = $request->getParsedBody()['has_guardian_chat_room'];
    $divAbb = $request->getParsedBody()['div_abb'];
    $divImageLink = $request->getParsedBody()['div_image_link'];
    $divHasImage = $request->getParsedBody()['div_has_image'];
    $divName = $request->getParsedBody()['div_name'];
    $divDescription = $request->getParsedBody()['div_description'];
    $autoAttendance = $request->getParsedBody()['auto_attendance'];
    $trackStudentLocationDuringSchoolHours = $request->getParsedBody()['track_student_location_during_school_hours'];
    $hasLectureAttendance = $request->getParsedBody()['has_lecture_attendance'];
    $divisionMonitorsCanReviewNews = $request->getParsedBody()['division_monitors_can_review_news'];
    $sendDailyTimetableNotificationBeforeHours = $request->getParsedBody()['send_daily_timetable_notification_before_hours'];
    $rollNumbersBasedOnLastName = $request->getParsedBody()['roll_numbers_based_on_last_name'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $firstMessageStudentFirebaseId = $request->getParsedBody()['first_message_student_firebase_id'];
    $firstMessageGuardianFirebaseId = $request->getParsedBody()['first_message_guardian_firebase_id'];

    $hasClassTeacher = $request->getParsedBody()['has_class_teacher'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $defaultAttendancePresent = $request->getParsedBody()['default_attendance_present'];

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
    $apiParent = "division";
    $apiName = "createUpdateDivision";

    $classTeacher = new classTeacher();
    $division = new division();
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

        if (strcasecmp($type, 'create') == 0) {
            /// Create
            $result = $division->createDivision($schoolId, $schoolClassId, $autoAttendance, $studentChatRoom, $guardianChatRoom,
                $divAbb, $divImageLink, $divHasImage, $divName, $hasLectureAttendance, $divisionMonitorsCanReviewNews,
                $sendDailyTimetableNotificationBeforeHours,$rollNumbersBasedOnLastName, $trackStudentLocationDuringSchoolHours,
                $userPrimeId, $userAccountId, $userSubAccountType, $hasStudentChatRoom, $hasGuardianChatRoom,
                $divDescription,$firstMessageStudentFirebaseId,$firstMessageGuardianFirebaseId,$defaultAttendancePresent);
        }else{
            $result = $division->updateDivision($schoolId,$schoolDivId, $schoolClassId, $autoAttendance, $divAbb, $divImageLink, $divHasImage,
                $divName, $hasLectureAttendance, $divisionMonitorsCanReviewNews, $sendDailyTimetableNotificationBeforeHours,
                $rollNumbersBasedOnLastName, $trackStudentLocationDuringSchoolHours,$isDeleted, $userPrimeId, $userAccountId,
                $userSubAccountType, $hasStudentChatRoom,$hasGuardianChatRoom,$divDescription,$defaultAttendancePresent);

            if($hasClassTeacher > 0){
                $classTeacher->assignClassTeacher($teacherId,$schoolDivId,$schoolId,$userPrimeId,$userAccountId,$userSubAccountType);
            }else{
                $classTeacher->removeClassTeacher($schoolDivId);
            }
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Division could not be created or updated";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Division could not be created or updated";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Division could not be created or updated";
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

/// List of batches
$app->post('/api/division/listOfDivisions', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or school
    $schoolClassId = $request->getParsedBody()['school_class_id'];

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
    $apiName = "listOfDivisions";
    $apiParent = "division";

    $division = new division();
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

        switch (strtolower($type)) {
            case "all":{
                $result = $division->listOfAllDivisions($isDeleted);
            }break;

            case "class":{
                $result = $division->listOfClassDivisions($isDeleted,$schoolClassId);
            }break;

            case "school":{
                $result = $division->listOfSchoolDivisions($isDeleted,$schoolId);
            }break;

            default:{
                $result = $division->listOfAllDivisions($isDeleted);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of divisions";
                $response['error'] = true;
            }else{
                $response['school_divisions'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of divisions";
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

/// List of deleted batches
$app->post('/api/division/listOfDeletedDivisions', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or school
    $schoolClassId = $request->getParsedBody()['school_class_id'];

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
    $apiName = "listOfDeletedDivisions";
    $apiParent = "division";

    $division = new division();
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

        switch (strtolower($type)) {
            case "all":{
                $result = $division->listOfAllDivisions($isDeleted);
            }break;

            case "class":{
                $result = $division->listOfClassDivisions($isDeleted,$schoolClassId);
            }break;

            case "school":{
                $result = $division->listOfSchoolDivisions($isDeleted,$schoolId);
            }break;

            default:{
                $result = $division->listOfAllDivisions($isDeleted);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of deleted divisions";
                $response['error'] = true;
            }else{
                $response['list_of_divisions'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of deleted divisions";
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

$app->post('/api/division/getIndividualDivision', function ($request) {

    require_once(dirname(__FILE__)."/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $schoolDivisionId = $request->getParsedBody()['school_div_id'];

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
    $apiName = "getIndividualDivision";
    $apiParent = "division";

    $division = new division();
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

        $result = $division->getIndividualDivision($schoolDivisionId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual division";
                $response['error'] = true;
            }else{
                $response['individual_division'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual division";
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

/// add remove division monitor -----------
$app->post('/api/division/addRemoveDivisionMonitor', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $schoolDivisionId = $request->getParsedBody()['school_div_id'];
    $studentId = $request->getParsedBody()['student_id'];
    $divisionMonitorId = $request->getParsedBody()['division_monitor_id'];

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
    $apiName = "addRemoveDivisionMonitor";
    $apiParent = "division";

    $division = new division();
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

        if($divisionMonitorId == 0){
            /*Do nothing */
        }else{
            $studentId = $division->getStudentIdFromDivisionMonitorId($divisionMonitorId);
            $schoolDivisionId = $division->getSchoolDivIdFromDivisionMonitorId($divisionMonitorId);
        }

        $result = $division->addRemoveDivisionMonitor($divisionMonitorId,$schoolDivisionId,$studentId,
            $userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not add/remove division monitor";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not add/remove division monitor";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not add/remove division monitor";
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

/// list of division monitor -----------
$app->post('/api/division/listOfDivisionMonitors', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $schoolDivisionId = $request->getParsedBody()['school_div_id'];
    $type = $request->getParsedBody()['type']; // all or school
    $schoolClassId = $request->getParsedBody()['school_class_id'];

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
    $apiName = "listOfDivisionMonitor";
    $apiParent = "division";

    $division = new division();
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

        switch (strtolower($type)) {
            case "all":{
                $result = $division->listOfAllDivisionMonitors($isDeleted);
            }break;

            case "class":{
                $result = $division->listOfClassDivisionMonitors($isDeleted,$schoolClassId);
            }break;

            case "school":{
                $result = $division->listOfSchoolDivisionMonitors($isDeleted,$schoolId);
            }break;

            case "division":{
                $result = $division->listOfDivisionMonitors($isDeleted,$schoolDivisionId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of division monitors";
                $response['error'] = true;
            }else{
                $response['division_monitors'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of division monitors";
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

/// Download list of batches
$app->post('/api/division/getListOfDivisions', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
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

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "getListOfDivisions";
    $apiParent = "division";

    $division = new division();
    $user = new user();
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;
    }

    return json_encode($response);
});

/// Download template of batch bulk upload
$app->post('/api/division/getTemplateBulkUploadDivisions', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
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

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "division";
    $apiName = "getTemplateBulkUploadDivisions";

    $division = new division();
    $user = new user();
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;
    }

    return json_encode($response);
});

$app->post('/api/division/selectDivision', function ($request) {

    require_once(dirname(__FILE__)."/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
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
    $apiName = "selectDivision";
    $apiParent = "division";

    $division = new division();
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

        switch($type){
            case "class":{
                $result = $division->selectClassDivisions($selectId);
            }break;

            case "school":{
                $result = $division->selectSchoolDivisions($selectId);
            }break;

            case "teacher":{
                $result = $division->selectSchoolTeacherDivisions($userAccountId);
            }break;

            case "subject_teacher_division":{
                $result = $division->selectSchoolSubjectTeacherDivisions($userAccountId);
            }break;

            case "teacher_class":{
                $result = $division->selectTeacherClassDivisions($userAccountId,$selectId);
            }break;

            case "all":{
                $result = $division->selectAllDivisions();
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of divisions";
                $response['error'] = true;
            }else{
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of divisions";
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

/// Create update division image
$app->post('/api/division/createUpdateDivisionImage', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $type = $request->getParsedBody()['type'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $imageLink = $request->getParsedBody()['image_link'];
    $title = $request->getParsedBody()['title'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $schoolDivImageId = $request->getParsedBody()['school_div_image_id'];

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
    $apiParent = "division";
    $apiName = "createUpdateDivisionImage";

    $division = new division();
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

        if (strcasecmp($type, 'create') == 0) {
            /// Create
            if (strcasecmp($userAccountType, 'teacher') == 0) {
                $classTeacher = new classTeacher();
                $isClassTeacher = $classTeacher->checkTeacherIsClassTeacher($userAccountId);
                if($isClassTeacher > 0){
                    $classTeacherId = $classTeacher->getUnDeletedClassTeacherIdFromTeacherId($userAccountId);
                    $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);

                    $result = $division->createDivisionImage($schoolDivId, $title, $imageLink,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
            }else{
                $result = $division->createDivisionImage($schoolDivId, $title, $imageLink,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
        }else{
            $result = $division->updateDivisionImage($schoolDivImageId, $title, $imageLink, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not created or update division image";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not created or update division image";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not created or update division image";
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

/// List of division image
$app->post('/api/division/listOfDivisionImages', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/division.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");
    require_once(dirname(__FILE__)."/../tools/classTeacher.php");

    $schoolDivId = $request->getParsedBody()['school_div_id'];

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
    $apiName = "listOfDivisionImages";
    $apiParent = "division";

    $division = new division();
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
            case "student":{
                $student = new student();
                $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
                $result = $division->listOfDivisionImages($isDeleted,$schoolDivId);
            }break;

            case "guardian":{
                $guardian = new guardian();
                $student = new student();

                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                $result = $division->listOfDivisionImages($isDeleted,$schoolDivId);
            }break;

            case "teacher":{
                $classTeacher = new classTeacher();
                $isClassTeacher = $classTeacher->checkTeacherIsClassTeacher($userAccountId);
                if($isClassTeacher > 0){
                    $classTeacherId = $classTeacher->getUnDeletedClassTeacherIdFromTeacherId($userAccountId);
                    $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                    $result = $division->listOfDivisionImages($isDeleted,$schoolDivId);
                }
            }break;

            case "trustee":
            case "principal":
            case "schooladmin":{
                $result = $division->listOfDivisionImages($isDeleted,$schoolDivId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of division images";
                $response['error'] = true;
            }else{
                $response['images'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of division images";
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