<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

// editExamResult
$app->post('/api/result/editExamResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $examResultId = $request->getParsedBody()['exam_result_id'];
    $obtainedScore = $request->getParsedBody()['obtained_score'];
    $teacherCommentTitle = $request->getParsedBody()['title'];
    $teacherComment = $request->getParsedBody()['description'];
    $teacherHasCommented = $request->getParsedBody()['teacher_has_commented'];
    $studentPaperLink = $request->getParsedBody()['student_paper_link'];
    $studentPaperLinkAttached = $request->getParsedBody()['student_paper_link_attached'];
    /* Set this as one.. if score is uploaded */
    $resultUploaded = $request->getParsedBody()['result_uploaded'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "editExamResult";

    $results = new results();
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

        $result = $results->editExamResult($examResultId,$obtainedScore,
            $teacherHasCommented,$teacherCommentTitle,
            $teacherComment,$studentPaperLinkAttached,$studentPaperLink,
            $resultUploaded,$userPrimeId,$userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not edit exam result";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not edit exam result";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not edit exam result";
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

// teacher comment
$app->post('/api/result/teacherExamComment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $isMainExam = $request->getParsedBody()['is_main_exam']; /* Main or Normal */
    $teacherCommentTitle = $request->getParsedBody()['title'];
    $teacherCommentDescription = $request->getParsedBody()['description'];
    $id = $request->getParsedBody()['id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "teacherExamComment";

    $results = new results();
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

        if ($isMainExam > 0) {
            $result = $results->teacherExamMainComment($id,$teacherCommentTitle,$teacherCommentDescription);
        }else{
            $result = $results->teacherExamComment($id,$teacherCommentTitle,$teacherCommentDescription);
        }

        if (isset($result)) {
            $response['teacher_comment'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not comment on exam";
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

// List of results -- break into two for teachers ... main exam ( class teacher and exam )
$app->post('/api/result/listOfResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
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

    $selectId = $request->getParsedBody()['select_id'];
    $type = $request->getParsedBody()['type'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "listOfResults";

    $results = new results();
    $guardian = new guardian();
    $user = new user();
    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType){
            case "student":{
                $result = $results->listOfStudentResults($schoolId,$userAccountId,$type);
            }break;

            case "guardian":{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $results->listOfStudentResults($schoolId,$studentId,$type);
            }break;

            case "teacher":{
                if (strcasecmp($type, 'student') == 0) {
                    $result = $results->listOfStudentResults($schoolId,$selectId,$type);
                }else{
                    $result = $results->listOfTeacherResults($schoolId,$userAccountId,$type);
                }
            }break;

            case "schooladmin" :{
                if (strcasecmp($type, 'student') == 0) {
                    $result = $results->listOfStudentResults($schoolId,$selectId,$type);
                }else if (strcasecmp($type, 'teacher') == 0){
                    $result = $results->listOfTeacherResults($schoolId,$userAccountId,$type);
                }else{
                    $result = $results->listOfAllSchoolResults($schoolId);
                }
            }break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of results";
                $response['error'] = true;
            }else{
                $response['results'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could find list of results";
            $response['error'] = true;
        }

        if ($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        } else {
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    } else {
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

// List of results -- break into two for teachers ... main exam ( class teacher and exam )
$app->post('/api/result/listOfMainExamResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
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

    $selectId = $request->getParsedBody()['select_id'];
    $type = $request->getParsedBody()['type'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "listOfMainExamResults";

    $results = new results();
    $guardian = new guardian();
    $user = new user();
    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $subscription = new subscription();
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
                $result = $results->listOfStudentMainResults($schoolId,$userAccountId,$type);
            }break;

            case "guardian":{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $results->listOfStudentMainResults($schoolId,$studentId,$type);
            }break;

            case "teacher":{
                if (strcasecmp($type, 'student') == 0) {
                    $result = $results->listOfStudentMainResults($schoolId,$selectId,$type);
                }else{
                    $result = $results->listOfClassTeacherMainResults($schoolId,$userAccountId,$type);
                }
            }break;

            case "schooladmin" :{
                if (strcasecmp($type, 'student') == 0) {
                    $result = $results->listOfStudentMainResults($schoolId,$selectId,$type);
                }else if (strcasecmp($type, 'teacher') == 0) {
                    $result = $results->listOfClassTeacherMainResults($schoolId,$selectId,$type);
                }else{
                    $result = $results->listOfAllSchoolMainResults($schoolId);
                }
            }break;
        }

        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find list of exam coach notifications";
                $response['error'] = true;
            }else{
                $response['results'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could find list of main results";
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

// List of practice results
$app->post('/api/result/listOfPracticeResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "listOfPracticeResults";

    $results = new results();
    $guardian = new guardian();
    $user = new user();
    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType){
            case "student":{
                $result = $results->listOfStudentPracticeResults($userAccountId);
            }break;

            case "guardian":{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $results->listOfStudentPracticeResults($studentId);
            }break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of results";
                $response['error'] = true;
            }else{
                $response['results'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could find list of results";
            $response['error'] = true;
        }

        if ($isCompressed > 0) {
            $response = gzcompress(json_encode($response));
        } else {
            $response = json_encode($response);
        }

        $apiResponseSize = strlen($response);
        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);

        return $response;
    } else {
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

/*Guest school results*/
$app->post('/api/result/listOfGuestSchoolResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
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

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "listOfGuestSchoolResults";

    $results = new results();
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

        $result = $results->listOfAllGuestSchoolResults($guestSchoolId);

        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find list of exam coach notifications";
                $response['error'] = true;
            }else{
                $response['results'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could find list of main results";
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


// List of students results
$app->post('/api/result/listOfStudentsResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $id = $request->getParsedBody()['id'];
    $type = $request->getParsedBody()['type']; // main or exam id

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "listOfStudentsResults";

    $results = new results();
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

        if (strcasecmp($type, 'main') == 0) {
            $result = $results->listOfStudentsOfMainExamResult($id,$schoolId,
                $userAccountId, $userSubAccountType);
        }else{
            $result = $results->listOfStudentsOfExamResult($id,$schoolId,
                $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['results'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could find list of students of result";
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

// List of results
$app->post('/api/result/notifyResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $id = $request->getParsedBody()['id'];
    $type = $request->getParsedBody()['type']; // main or exam id

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "notifyResult";

    $results = new results();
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

        if (strcasecmp($type, 'main') == 0) {
            $result = $results->notifyOfExamResult($id,$schoolId, true);
        }else{
            $result = $results->notifyOfMainExamResult($id,$schoolId, true);
        }

        if (isset($result)) {
            $response['notify_result'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not notify of results";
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

// downloadTemplateStudentListResult
$app->post('/api/result/downloadTemplateStudentListResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $id = $request->getParsedBody()['id'];
    $type = $request->getParsedBody()['type']; // main exam or exam

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "downloadTemplateStudentListResult";

    $results = new results();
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

        if (strcasecmp($type, 'main') == 0) {
            $result = $results->downloadTemplateStudentListOfExamResult($id,$schoolId);
        }else{
            $result = $results->downloadTemplateStudentListOfMainExamResult($id,$schoolId);
        }

        if (isset($result)) {
            $response['download_template_student_list_result'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could find list of results";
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

// uploadTemplateStudentListResult
$app->post('/api/result/uploadTemplateStudentListResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $id = $request->getParsedBody()['id'];
    $type = $request->getParsedBody()['type']; // main exam or exam

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "uploadTemplateStudentListResult";

    $results = new results();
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

        if (strcasecmp($type, 'main') == 0) {
            $result = $results->uploadTemplateStudentListOfExamResult($id,$schoolId);
        }else{
            $result = $results->uploadTemplateStudentListOfMainExamResult($id,$schoolId);
        }

        if (isset($result)) {
            $response['upload_template_student_list_result'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could find list of results";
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

// downloadStudentListResult
$app->post('/api/result/studentDownloadListOfResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $id = $request->getParsedBody()['id'];
    $type = $request->getParsedBody()['type']; // main exam or exam

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "studentDownloadListOfResults";

    $results = new results();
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

        if (strcasecmp($type, 'main') == 0) {
            $result = $results->studentDownloadListOfExamResult($id,$schoolId);
        }else{
            $result = $results->studentDownloadListOfMainExamResult($id,$schoolId);
        }

        if (isset($result)) {
            $response['student_download_list_of_exam'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not download list of exam";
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

// List of results
$app->post('/api/result/downloadListResults', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // account type

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "downloadTemplateStudentListResult";

    $results = new results();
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

        if (strcasecmp($type, 'main') == 0) {
            $result = $results->schoolDownloadListOfExamResult($schoolId);
        }else{
            $result = $results->schoolDownloadListOfMainExamResult($schoolId);
        }

        if (isset($result)) {
            $response['school_download_list_of_exam'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not download list of exam";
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

// getIndividualPracticeExamResult
$app->post('/api/result/getIndividualPracticeExamResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $examPracticeResultId = $request->getParsedBody()['exam_practice_result_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "getIndividualPracticeExamResult";

    $results = new results();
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

        $result = $results->getIndividualPracticeExamResult($examPracticeResultId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual exam result";
                $response['error'] = true;
            }else{
                $response['individual_practice_exam_result'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual exam result";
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

// getIndividualExamResult
$app->post('/api/result/getIndividualExamResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $examResultId = $request->getParsedBody()['exam_result_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "getIndividualExamResult";

    $results = new results();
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

        $result = $results->getIndividualExamResult($examResultId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual exam result";
                $response['error'] = true;
            }else{
                $response['individual_exam_result'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual exam result";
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

// getIndividualMainExamResult
$app->post('/api/result/getIndividualMainExamResult', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/results.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $examMainResultId = $request->getParsedBody()['exam_main_result_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "result";
    $apiName = "getIndividualMainExamResult";

    $results = new results();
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

        $result = $results->getIndividualMainExamResult($examMainResultId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual main exam result";
                $response['error'] = true;
            }else{
                $response['individual_exam_result'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual main exam result";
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