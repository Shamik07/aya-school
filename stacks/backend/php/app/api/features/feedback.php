<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// List of feedback
$app->post('/api/feedback/listOfFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");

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

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". school_id - ".$schoolId.
        ". type - ".$type.". select_id - ".$selectId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "listOfFeedback";

    $feedback = new feedback();
    $subscription = new subscription();
    $user = new user();
    $student = new student();
    $guardian = new guardian();
    $isDeleted = 0;
    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $start = microtime(true);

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
                $canLeaveFeedback = $student->getCanLeaveFeedbackFromStudentId($userAccountId);
                $result = $feedback->listOfStudentFeedback($canLeaveFeedback,$userAccountId,$schoolDivId,$isDeleted,
                    $userPrimeId,$userAccountId,$userSubAccountType);
            }break;

            case "guardian":{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $canLeaveFeedback = $guardian->getCanLeaveFeedbackFromGuardianId($userAccountId);

                $result = $feedback->listOfStudentFeedback($canLeaveFeedback,$studentId,$schoolDivId,$isDeleted,
                    $userPrimeId,$userAccountId,$userSubAccountType);
            }break;

            case "teacher":{
                $result = $feedback->listOfTeacherFeedback($userAccountId,$isDeleted);
            }break;

            case "staff":{
                switch(strtolower($type)){
                    case "school":{
                        $result = $feedback->listOfSchoolFeedback($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $feedback->listOfClassFeedback($selectId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $feedback->listOfDivisionFeedback($selectId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $feedback->listOfTeacherFeedback($selectId,$isDeleted);
                    }break;

                    case "subject":{
                        $result = $feedback->listOfSubjectFeedback($selectId,$schoolId,$isDeleted);
                    }break;

                    default:{
                        $result = $feedback->listOfSchoolFeedback($schoolId,$isDeleted);
                    }break;
                }
            }break;

            case "principal":{
                switch(strtolower($type)){
                    case "school":{
                        $result = $feedback->listOfSchoolFeedback($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $feedback->listOfClassFeedback($selectId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $feedback->listOfDivisionFeedback($selectId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $feedback->listOfTeacherFeedback($selectId,$isDeleted);
                    }break;

                    case "subject":{
                        $result = $feedback->listOfSubjectFeedback($selectId,$schoolId,$isDeleted);
                    }break;

                    default:{
                        $result = $feedback->listOfSchoolFeedback($schoolId,$isDeleted);
                    }break;
                }
            }break;

            case "schooladmin":{
                switch(strtolower($type)){
                    case "school":{
                        $result = $feedback->listOfSchoolFeedback($schoolId,$isDeleted);
                    }break;

                    case "class":{
                        $result = $feedback->listOfClassFeedback($selectId,$isDeleted);
                    }break;

                    case "division":{
                        $result = $feedback->listOfDivisionFeedback($selectId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $feedback->listOfTeacherFeedback($selectId,$isDeleted);
                    }break;

                    case "subject":{
                        $result = $feedback->listOfSubjectFeedback($selectId,$schoolId,$isDeleted);
                    }break;

                    default:{
                        $result = $feedback->listOfSchoolFeedback($schoolId,$isDeleted);
                    }break;
                }
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of feedback";
                $response['error'] = true;
            }else{
                $response['result'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of achievements";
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

/// List of feedback doubts
$app->post('/api/feedback/listOfFeedbackDoubts', function ($request) {

    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");

    $type = $request->getParsedBody()['type'];
    $selectId = $request->getParsedBody()['select_id'];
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

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". school_id - ".$schoolId.
        ". type - ".$type.". select_id - ".$selectId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "listOfFeedbackDoubts";

    $feedback = new feedback();
    $subscription = new subscription();
    $user = new user();
    $guardian = new guardian();


    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType){
            case "student":{
                $result = $feedback->listOfStudentFeedbackDoubts($userAccountId);
            }break;

            case "guardian":{
                if (strcasecmp($type, 'student') == 0) {
                    $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                    $result = $feedback->listOfStudentFeedbackDoubts($studentId);
                }else{
                    $result = $feedback->listOfGuardianFeedbackDoubts($userAccountId);
                }
            }break;

            case "teacher":{
                switch(strtolower($type)) {
                    case "all": {
                        $result = $feedback->listOfTeacherFeedbackDoubts($userAccountId);
                    }break;

                    case "subject": {
                        $result = $feedback->listOfTeacherSubjectFeedbackDoubts($userAccountId,$selectId);
                    }break;

                    case "division": {
                        $result = $feedback->listOfTeacherDivisionFeedbackDoubts($userAccountId,$selectId);
                    }break;

                    case "student": {
                        $result = $feedback->listOfStudentFeedbackDoubts($selectId);
                    }break;
                }
            }break;

            case "staff":{
                switch(strtolower($type)){
                    case "school":{
                        $result = $feedback->listOfSchoolFeedbackDoubts($schoolId);
                    }break;

                    case "class":{
                        $result = $feedback->listOfClassFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "division":{
                        $result = $feedback->listOfDivisionFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "teacher":{
                        $result = $feedback->listOfTeacherFeedbackDoubts($selectId);
                    }break;

                    case "student":{
                        $result = $feedback->listOfStudentFeedbackDoubts($selectId);
                    }break;

                    case "student_subject":{
                        $result = $feedback->listOfStudentSubjectFeedbackDoubts($selectId,$subjectId);
                    }break;

                    case "guardian":{
                        $result = $feedback->listOfGuardianFeedbackDoubts($selectId);
                    }break;

                    case "subject":{
                        $result = $feedback->listOfSubjectFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "teacher_subject": {
                        $result = $feedback->listOfTeacherSubjectFeedbackDoubts($teacherId,$selectId);
                    }break;

                    case "teacher_division": {
                        $result = $feedback->listOfTeacherDivisionFeedbackDoubts($teacherId,$selectId);
                    }break;
                }
            }break;

            case "principal":{
                switch(strtolower($type)){
                    case "school":{
                        $result = $feedback->listOfSchoolFeedbackDoubts($schoolId);
                    }break;

                    case "class":{
                        $result = $feedback->listOfClassFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "division":{
                        $result = $feedback->listOfDivisionFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "teacher":{
                        $result = $feedback->listOfTeacherFeedbackDoubts($selectId);
                    }break;

                    case "student":{
                        $result = $feedback->listOfStudentFeedbackDoubts($selectId);
                    }break;

                    case "student_subject":{
                        $result = $feedback->listOfStudentSubjectFeedbackDoubts($selectId,$subjectId);
                    }break;

                    case "guardian":{
                        $result = $feedback->listOfGuardianFeedbackDoubts($selectId);
                    }break;

                    case "subject":{
                        $result = $feedback->listOfSubjectFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "teacher_subject": {
                        $result = $feedback->listOfTeacherSubjectFeedbackDoubts($teacherId,$selectId);
                    }break;

                    case "teacher_division": {
                        $result = $feedback->listOfTeacherDivisionFeedbackDoubts($teacherId,$selectId);
                    }break;
                }
            }break;

            case "schooladmin":{
                switch(strtolower($type)){
                    case "school":{
                        $result = $feedback->listOfSchoolFeedbackDoubts($schoolId);
                    }break;

                    case "class":{
                        $result = $feedback->listOfClassFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "division":{
                        $result = $feedback->listOfDivisionFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "teacher":{
                        $result = $feedback->listOfTeacherFeedbackDoubts($selectId);
                    }break;

                    case "student":{
                        $result = $feedback->listOfStudentFeedbackDoubts($selectId);
                    }break;

                    case "student_subject":{
                        $result = $feedback->listOfStudentSubjectFeedbackDoubts($selectId,$subjectId);
                    }break;

                    case "guardian":{
                        $result = $feedback->listOfGuardianFeedbackDoubts($selectId);
                    }break;

                    case "subject":{
                        $result = $feedback->listOfSubjectFeedbackDoubts($schoolId,$selectId);
                    }break;

                    case "teacher_subject": {
                        $result = $feedback->listOfTeacherSubjectFeedbackDoubts($teacherId,$selectId);
                    }break;

                    case "teacher_division": {
                        $result = $feedback->listOfTeacherDivisionFeedbackDoubts($teacherId,$selectId);
                    }break;
                }
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of feedback doubts";
                $response['error'] = true;
            }else{
                $response['doubts'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of feedback doubts";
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

/// Give feedback - yes or no
$app->post('/api/feedback/giveFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackId = $request->getParsedBody()['feedback_id'];
    $answerFeedback = $request->getParsedBody()['answer_feedback']; /* 1 or 0 */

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
        ". feedback_id - ".$feedbackId.". answer_feedback - ".$answerFeedback.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "giveFeedback";

    $feedback = new feedback();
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

        $result = $feedback->giveFeedback($feedbackId,$answerFeedback,$userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not give feedback. Try again please";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not give feedback. Try again please";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not give feedback. Try again please";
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

/// Give feedback form - doubt
$app->post('/api/feedback/giveFeedbackForm', function ($request) {

    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackId = $request->getParsedBody()['feedback_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $feedbackRoom = $request->getParsedBody()['feedback_room'];
    $firstMessageFirebaseId = $request->getParsedBody()['first_message_firebase_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". title - ".$title.". description - ".$description.
        ". feedback_id - ".$feedbackId.". feedback_room - ".$feedbackRoom.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "giveFeedbackForm";

    $feedback = new feedback();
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

        $result = $feedback->giveFeedbackForm($feedbackId,$title,$description,$feedbackRoom,
            $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not give feedback. Try again please";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not give feedback. Try again please";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not give feedback. Try again please";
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

/// Receive doubts feedback
$app->post('/api/feedback/receiveDoubtsFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackId = $request->getParsedBody()['feedback_id'];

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
        ". feedback_id - ".$feedbackId.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "receiveDoubtsFeedback";

    $feedback = new feedback();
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

        $result = $feedback->receiveDoubtsFeedback($feedbackId,$userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not receive feedback doubts. Try again please";
                $response['error'] = true;
            }else{
                $response['receive_doubts_feedback'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not receive feedback doubts. Try again please";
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

/// Evaluate feedback
$app->post('/api/feedback/evaluateFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/guardian.php");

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
    
    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". select_id - ".$selectId.". school_id - ".$schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "evaluateFeedback";

    $feedback = new feedback();
    $subscription = new subscription();
    $user = new user();
    $guardian = new guardian();
    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType) {
            case "student": {
                $result = $feedback->evaluateStudentFeedback($userAccountId);
            }break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $feedback->evaluateStudentFeedback($studentId);
            }break;

            case "teacher": {
                $result = $feedback->evaluateTeacherFeedback($userAccountId,$schoolId);
            }break;

            case "principal": {
                switch(strtolower($type)){
                    case "student":{
                        $result = $feedback->evaluateStudentFeedback($selectId);
                    }break;
                    
                    case "class":{
                        $result = $feedback->evaluateSchoolClassFeedback($selectId);
                    }break;

                    case "division":{
                        $result = $feedback->evaluateSchoolDivFeedback($selectId);
                    }break;

                    case "teacher":{
                        $result = $feedback->evaluateTeacherFeedback($selectId,$schoolId);
                    }break;

                    case "subject":{
                        $result = $feedback->evaluateSubjectFeedback($selectId,$schoolId);
                    }break;
                }
            }break;

            case "schooladmin":{
                switch(strtolower($type)){
                    case "student":{
                        $result = $feedback->evaluateStudentFeedback($selectId);
                    }break;

                    case "class":{
                        $result = $feedback->evaluateSchoolClassFeedback($selectId);
                    }break;

                    case "division":{
                        $result = $feedback->evaluateSchoolDivFeedback($selectId);
                    }break;

                    case "teacher":{
                        $result = $feedback->evaluateTeacherFeedback($selectId,$schoolId);
                    }break;

                    case "subject":{
                        $result = $feedback->evaluateSubjectFeedback($selectId,$schoolId);
                    }break;
                }
            }break;

            case "staff":{
                switch(strtolower($type)){
                    case "student":{
                        $result = $feedback->evaluateStudentFeedback($selectId);
                    }break;

                    case "class":{
                        $result = $feedback->evaluateSchoolClassFeedback($selectId);
                    }break;

                    case "division":{
                        $result = $feedback->evaluateSchoolDivFeedback($selectId);
                    }break;

                    case "teacher":{
                        $result = $feedback->evaluateTeacherFeedback($selectId,$schoolId);
                    }break;

                    case "subject":{
                        $result = $feedback->evaluateSubjectFeedback($selectId,$schoolId);
                    }break;
                }
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find feedback evaluation";
                $response['error'] = true;
            }else{
                $response['evaluate_feedback'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find feedback evaluation";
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

$app->post('/api/feedback/messageChatFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackDoubtId = $request->getParsedBody()['feedback_doubt_id'];
    $message = $request->getParsedBody()['message'];
    $messageType = $request->getParsedBody()['message_type'];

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
        ". feedback_doubt_id - ".$feedbackDoubtId.". message_type - ".$messageType.". message - ".$message;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "messageChatFeedback";

    $feedback = new feedback();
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

        $result = $feedback->messageChatFeedback($feedbackDoubtId,$messageType,$message,
            $userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create chat message feedback";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create chat message feedback";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not create chat message feedback";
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

// mute chat feedback
$app->post('/api/feedback/muteChatFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $isMute = $request->getParsedBody()['is_mute'];
    $feedbackDoubtId = $request->getParsedBody()['feedback_doubt_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". is_mute - ".$isMute.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". feedback_doubt_id - ".$feedbackDoubtId;
    
    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "muteChatFeedback";

    $feedback = new feedback();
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

        $result = $feedback->muteChatFeedback($feedbackDoubtId,$isMute,
            $userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not mute chat sessions";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not mute chat sessions";
                $response['error'] = true;
            }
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

// close chat feedback
$app->post('/api/feedback/closeChatFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackDoubtId = $request->getParsedBody()['feedback_doubt_id'];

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
        ". is_prime - ".$isPrime.". feedback_doubt_id - ".$feedbackDoubtId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "closeChatFeedback";

    $feedback = new feedback();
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

        $result = $feedback->closeChatFeedback($feedbackDoubtId,$userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not close chat sessions";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not close chat sessions";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not close chat sessions";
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

// call this in OnCreate of feedback chat and on close of feedback chat
$app->post('/api/feedback/setMessageReadCountChatFeedback', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackDoubtId = $request->getParsedBody()['feedback_doubt_id'];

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
        ". is_prime - ".$isPrime.". feedback_doubt_id - ".$feedbackDoubtId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "setMessageReadCountChatFeedback";

    $feedback = new feedback();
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

        $result = $feedback->setMessageReadCountChatFeedback($feedbackDoubtId,$userId,$userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not set messages read count";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not set messages read count";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not set messages read count";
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

// get individual feedback chat
$app->post('/api/feedback/getIndividualFeedbackChat', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/feedback.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $feedbackDoubtId = $request->getParsedBody()['feedback_doubt_id'];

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
        ". is_prime - ".$isPrime.". feedback_doubt_id - ".$feedbackDoubtId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "feedback";
    $apiName = "getIndividualFeedbackChat";

    $feedback = new feedback();
    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);

            $result = $feedback->getIndividualFeedbackChat($feedbackDoubtId,$userPrimeId,
                $userAccountId,$userSubAccountType);
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not get individual feedback chat";
                $response['error'] = true;
            }else{
                $response['individual_feedback_chat'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not get individual feedback chat";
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