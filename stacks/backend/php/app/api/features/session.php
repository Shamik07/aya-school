<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */
$app->post('/api/session/updateSession', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $sessionId = $request->getParsedBody()['session_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $chapterId = $request->getParsedBody()['chapter_id'];
    $sessionChatRoom = $request->getParsedBody()['session_chat_room'];
    $activateSessionChat = $request->getParsedBody()['activate_session_chat'];
    $hasPopQuiz = $request->getParsedBody()['has_pop_quiz'];
    $hasVideoLecture = $request->getParsedBody()['has_video_lecture'];
    $hasVideoLectureQuiz = $request->getParsedBody()['has_video_lecture_quiz'];
    $videoLectureQuizNumberOfQuestions = $request->getParsedBody()['video_lecture_quiz_number_of_questions'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.
        ". session_id - ".$sessionId.". title - ".$title.
        ". description - ".$description.". chapter_id - ".$chapterId.". session_chat_room - ".$sessionChatRoom.
        ". activate_session_chat - ".$activateSessionChat;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "updateSession";

    $session = new session();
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

        $result = $session->updateSession($sessionId, $title, $description, $chapterId, $activateSessionChat,
            $sessionChatRoom, $userPrimeId, $userAccountId, $userSubAccountType, $hasPopQuiz, $hasVideoLecture,
            $hasVideoLectureQuiz, $videoLectureQuizNumberOfQuestions);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Session could not be updated";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Session could not be updated";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Session could not be updated";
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

$app->post('/api/session/listOfSessions', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");
    require_once(dirname(__FILE__)."/../tools/student.php");

    $type = $request->getParsedBody()['type'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];
    
    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". type - ".$type.
        ". school_id - ".$schoolId.". type - ".$type.". is_prime - ".$isPrime.
        ". teacher_id - ".$teacherId.". school_div_id - ".$schoolDivId.". school_class_id - ".$schoolClassId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "listOfSessions";

    $session = new session();
    $user = new user();
    $student = new student();
    $guardian = new guardian();
    $start = microtime(true);
    $subscription = new subscription();

    $isDeleted = 0;

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType){
            case "student":{
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $result = $session->listOfStudentSessions($userAccountId,$schoolDivId,$isDeleted);
            }break;

            case "guardian":{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $result = $session->listOfStudentSessions($studentId,$schoolDivId,$isDeleted);
            }break;

            case "teacher":{
                $result = $session->listOfTeacherSessions($userAccountId,$isDeleted);
            }break;

            case "staff":{
                switch($type){
                    case "school":{
                        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $session->listOfClassSessions($schoolClassId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $session->listOfDivisionSessions($schoolDivId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $session->listOfTeacherSessions($teacherId,$isDeleted);
                    }break;

                    default:{
                        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);
                    }break;
                }
            }break;

            case "principal":{
                switch($type){
                    case "school":{
                        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $session->listOfClassSessions($schoolClassId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $session->listOfDivisionSessions($schoolDivId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $session->listOfTeacherSessions($teacherId,$isDeleted);
                    }break;

                    default:{
                        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);
                    }break;
                }
            }break;

            case "schooladmin":{
                switch($type){
                    case "school":{
                        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $session->listOfClassSessions($schoolClassId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $session->listOfDivisionSessions($schoolDivId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $session->listOfTeacherSessions($teacherId,$isDeleted);
                    }break;

                    default:{
                        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);
                    }break;
                }
            }break;

            default:{
                $result = $session->listOfDivisionSessions($schoolDivId,$isDeleted);
            }break;
        }

        if (isset($result)) {
            $response['sessions'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of sessions";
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

$app->post('/api/session/listOfPreviousSessions', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". type - ".$type.
        ". school_id - ".$schoolId.". type - ".$type.". is_prime - ".$isPrime.
        ". teacher_id - ".$teacherId.". school_div_id - ".$schoolDivId.". school_class_id - ".$schoolClassId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "listOfPreviousSessions";

    $session = new session();
    $user = new user();
    $student = new student();
    $guardian = new guardian();
    $start = microtime(true);
    $subscription = new subscription();

    $isDeleted = 0;

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType){
            case "student":{
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $result = $session->listOfStudentPreviousSessions($userAccountId,$schoolDivId,$isDeleted);
            }break;

            case "guardian":{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $result = $session->listOfStudentPreviousSessions($studentId,$schoolDivId,$isDeleted);
            }break;

            case "teacher":{
                $result = $session->listOfTeacherPreviousSessions($userAccountId,$isDeleted);
            }break;

            case "staff":{
                switch($type){
                    case "school":{
                        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $session->listOfClassPreviousSessions($schoolClassId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $session->listOfDivisionPreviousSessions($schoolDivId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $session->listOfTeacherPreviousSessions($teacherId,$isDeleted);
                    }break;

                    default:{
                        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);
                    }break;
                }
            }break;

            case "principal":{
                switch($type){
                    case "school":{
                        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $session->listOfClassPreviousSessions($schoolClassId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $session->listOfDivisionPreviousSessions($schoolDivId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $session->listOfTeacherPreviousSessions($teacherId,$isDeleted);
                    }break;

                    default:{
                        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);
                    }break;
                }
            }break;

            case "schooladmin":{
                switch($type){
                    case "school":{
                        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $session->listOfClassPreviousSessions($schoolClassId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $session->listOfDivisionPreviousSessions($schoolDivId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $session->listOfTeacherPreviousSessions($teacherId,$isDeleted);
                    }break;

                    default:{
                        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);
                    }break;
                }
            }break;

            default:{
                $result = $session->listOfDivisionPreviousSessions($schoolDivId,$isDeleted);
            }break;
        }

        if (isset($result)) {
            $response['sessions'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of previous sessions";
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

$app->post('/api/session/listOfDeletedPreviousSessions', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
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
        ". user_id - ".$userId.". school_id - ".$schoolId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "listOfDeletedPreviousSessions";

    $session = new session();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();
    $isDeleted = 1;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $session->listOfSchoolPreviousSessions($schoolId,$isDeleted);

        if (isset($result)) {
            $response['list_of_deleted_sessions'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of deleted sessions";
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

$app->post('/api/session/listOfDeletedSessions', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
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
        ". user_id - ".$userId.". school_id - ".$schoolId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "listOfDeletedSessions";

    $session = new session();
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

        $result = $session->listOfSchoolSessions($schoolId,$isDeleted);

        if (isset($result)) {
            $response['list_of_deleted_sessions'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of deleted sessions";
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

$app->post('/api/session/messageChatSession', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $sessionId = $request->getParsedBody()['session_id'];
    $messageType = $request->getParsedBody()['message_type'];
    $message = $request->getParsedBody()['message'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.
        ". session_id - ".$sessionId.". message_type - ".$messageType.". message - ".$message;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "messageChatSession";

    $session = new session();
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

        $result = $session->messageChatSession($sessionId,$messageType,$message,
            $userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create chat message sessions";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create chat message sessions";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not create chat message sessions";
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

$app->post('/api/session/muteChatSession', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $muteByUser = $request->getParsedBody()['mute_by_user'];
    $sessionId = $request->getParsedBody()['session_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". mute_by_user - ".$muteByUser.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". session_id - ".$sessionId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "muteChatSession";

    $session = new session();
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

        $result = $session->muteChatSession($sessionId,$muteByUser,
            $userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not mute chat sessions";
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

// call this in OnCreate of session chat and on close of session chat
$app->post('/api/session/iAmInThisSessionChat', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $sessionId = $request->getParsedBody()['session_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". session_id - ".$sessionId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "session";
    $apiName = "setMessageReadCountSessionChat";

    $session = new session();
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

        $result = $session->iAmInThisSessionChat($sessionId, $userId, $userPrimeId,
            $userAccountId, $userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not set sessions chat";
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

$app->post('/api/session/getIndividualSession', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $sessionId = $request->getParsedBody()['session_id'];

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
    $apiParent = "session";
    $apiName = "getIndividualSession";

    $session = new session();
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

        $result = $session->getIndividualSession($sessionId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            $response['individual_session'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find individual session";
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

$app->post('/api/session/sessionStartStopVideoLecture', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/session.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $sessionId = $request->getParsedBody()['session_id'];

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
    $apiParent = "session";
    $apiName = "sessionStartVideoLecture";

    $session = new session();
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

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        if (strcasecmp($userAccountType, 'teacher') == 0) {
            $result = $session->sessionStartStopVideoLecture($sessionId,$userAccountId,$schoolId);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not start/stop video lecture";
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

$app->post('/api/session/selectSession', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/session.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $extraId = $request->getParsedBody()['extra_id'];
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.
        ". school_id - " . $schoolId.". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "selectSession";
    $apiParent = "session";

    $session = new session();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($userAccountType, 'teacher') == 0) {
            if (strcasecmp($type, 'from') == 0) {
                $subjectId = $extraId;
                $schoolDivId = $selectId;

                $result = $session->selectSchoolTeacherNextSessions($schoolId,$userAccountId,
                    $subjectId,$schoolDivId);
            }else{
                $result = $session->selectSchoolTeacherToSession($schoolId,$selectId,$userAccountId);
            }
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of session";
                $response['error'] = true;
            }else{
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of session";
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

$app->post('/api/session/sessionPlanner', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/session.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");
    require_once(dirname(__FILE__)."/../tools/student.php");

    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $subjectId = $request->getParsedBody()['subject_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.
        ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "sessionPlanner";
    $apiParent = "session";

    $session = new session();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();
    $student = new student();
    $guardian = new guardian();

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType) {
            case "student": {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $result = $session->listOfStudentSessionPlanner($userAccountId,$schoolDivId,
                    $subjectId,$teacherId);
            }break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $result = $session->listOfStudentSessionPlanner($studentId,$schoolDivId,
                    $subjectId,$teacherId);
            }break;

            case "teacher":{
                $result = $session->listOfTeacherSessionPlanner($userAccountId,$schoolDivId,
                    $subjectId);
            }break;

            case "staff":
            case "principal":
            case "trustee":
            case "schooladmin":{
                $result = $session->listOfSchoolSessionPlanner($teacherId,$schoolDivId,
                    $subjectId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of session";
                $response['error'] = true;
            }else{
                $response['sessions'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of session";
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