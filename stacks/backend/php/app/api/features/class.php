<?php
/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 26-07-2016
 * Time: 02:40
 */
$app->post('/api/class/createUpdateClass', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/classes.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $courseYearId = $request->getParsedBody()['course_year_id'];
    $academicYearStart = $request->getParsedBody()['academic_year_start'];
    $academicYearEnd = $request->getParsedBody()['academic_year_end'];
    $hasStudentChatRoom = $request->getParsedBody()['has_student_chat_room'];
    $studentChatRoom = $request->getParsedBody()['student_chat_room'];
    $hasGuardianChatRoom = $request->getParsedBody()['has_guardian_chat_room'];
    $guardianChatRoom = $request->getParsedBody()['guardian_chat_room'];
    $classAbb = $request->getParsedBody()['class_abb'];
    $classImageLink = $request->getParsedBody()['class_image_link'];
    $classHasImage = $request->getParsedBody()['class_has_image'];
    $className = $request->getParsedBody()['class_name'];
    $classDescription = $request->getParsedBody()['class_description'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $firstMessageStudentFirebaseId = $request->getParsedBody()['first_message_student_firebase_id'];
    $firstMessageGuardianFirebaseId = $request->getParsedBody()['first_message_guardian_firebase_id'];

    $chatHasTimeLimit = $request->getParsedBody()['chat_has_time_limit'];
    $chatTimeStart = $request->getParsedBody()['chat_time_start'];
    $chatTimeEnd = $request->getParsedBody()['chat_time_end'];

    $generateDefaultersList = $request->getParsedBody()['generate_defaulters_list'];
    $defaulterListInterval = $request->getParsedBody()['defaulter_list_interval'];
    $subjectWiseDefaultersList = $request->getParsedBody()['subject_wise_defaulters_list'];
    $defaulterAttendanceCutOff = $request->getParsedBody()['defaulter_attendance_cutoff'];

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "class";
    $apiName = "createUpdateClass";

    $classes = new classes();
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
            $result = $classes->createClass($schoolId, $courseYearId,
                $academicYearStart, $academicYearEnd, $hasStudentChatRoom,
                $studentChatRoom, $hasGuardianChatRoom, $guardianChatRoom,
                $chatHasTimeLimit, $chatTimeStart, $chatTimeEnd,
                $classAbb, $classImageLink, $classHasImage, $className,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $classDescription, $firstMessageStudentFirebaseId, $firstMessageGuardianFirebaseId,
                $generateDefaultersList, $defaulterListInterval,$subjectWiseDefaultersList,
                $defaulterAttendanceCutOff);
        } else {
            /// Edit
            $result = $classes->updateClass($schoolId, $schoolClassId, $courseYearId,
                $academicYearStart, $academicYearEnd, $classAbb, $classImageLink,
                $classHasImage, $className, $isDeleted,
                $hasStudentChatRoom, $hasGuardianChatRoom,
                $chatHasTimeLimit, $chatTimeStart, $chatTimeEnd,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $classDescription, $generateDefaultersList, $defaulterListInterval,
                $subjectWiseDefaultersList, $defaulterAttendanceCutOff);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Class could not be created or updated";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Class could not be created or updated";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Class could not be created or updated";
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

$app->post('/api/class/listOfClass', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/classes.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or school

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "class";
    $apiName = "listOfClass";

    $classes = new classes();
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

        if (strcasecmp($userAccountType, 'schooladmin') == 0) {
            $result = $classes->listOfSchoolClasses($schoolId, $isDeleted);
        }else if (strcasecmp($userAccountType, 'main') == 0) {
            if (strcasecmp($type, 'all') == 0) {
                $result = $classes->listOfAllClasses($isDeleted);
            } else {
                $result = $classes->listOfSchoolClasses($schoolId, $isDeleted);
            }
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of classes";
                $response['error'] = true;
            }else{
                $response['school_classes'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of classes";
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

$app->post('/api/class/listOfDeletedClass', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/classes.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or school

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "class";
    $apiName = "listOfDeletedClass";

    $classes = new classes();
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
            /// Create
            $result = $classes->listOfAllClasses($isDeleted);
        } else {
            /// Edit
            $result = $classes->listOfSchoolClasses($schoolId, $isDeleted);
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of deleted classes";
                $response['error'] = true;
            }else{
                $response['school_classes'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of deleted classes";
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

$app->post('/api/class/getIndividualClass', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/classes.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "class";
    $apiName = "getIndividualClass";

    $classes = new classes();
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

        $result = $classes->getIndividualClass($schoolClassId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual class";
                $response['error'] = true;
            }else{
                $response['individual_class'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find individual class";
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

$app->post('/api/class/selectClass', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/classes.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "class";
    $apiName = "selectClass";

    $classes = new classes();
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
            $result = $classes->selectSchoolClasses($selectId);
        } else if (strcasecmp($type, 'class_for_teacher') == 0) {
            $result = $classes->selectSchoolClassesForTeacher($selectId, $schoolId);
        } else if (strcasecmp($type, 'subject') == 0) {
            $result = $classes->selectSubjectClass($selectId, $schoolId);
        } else if (strcasecmp($type, 'teacher') == 0) {
            $result = $classes->selectClassesThatTeacherTeaches($selectId, $schoolId);
        } else if (strcasecmp($type, 'non_promoted') == 0) {
            $result = $classes->selectNonPromotedSchoolClasses($selectId);
        } else {
            $result = $classes->selectAllClasses();
        }


        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of classes";
                $response['error'] = true;
            }else{
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of classes";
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