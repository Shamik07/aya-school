<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

$app->post('/api/lessonPlan/createUpdateLessonPlan', function ($request) {

    require_once(dirname(__FILE__)."/../tools/lessonPlan.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $lessonPlanId = $request->getParsedBody()['lesson_plan_id'];
    $chapterId = $request->getParsedBody()['chapter_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $title = $request->getParsedBody()['title'];
    $isPublic = $request->getParsedBody()['is_public'];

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
    $apiName = "createUpdateLessonPlan";
    $apiParent = "lessonPlan";

    $lessonPlan = new lessonPlan();
    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType,$userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($type, 'create') == 0) {
            /// Create
            $result = $lessonPlan->createLessonPlan($schoolId, $subjectId, $chapterId,
                $title, $isPublic, $userPrimeId,
                $userAccountId, $userSubAccountType);
        }else{
            /// Edit
            $result = $lessonPlan->updateLessonPlan($lessonPlanId, $subjectId, $chapterId, $title,
                $isPublic,$isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            if (strcasecmp($type, 'create') == 0) {
                if(is_bool($result)){
                    $response['error_message'] = "Lesson plan could not be created or updated";
                    $response['error'] = true;
                }else{
                    $response['response_id'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            }else{
                if(is_bool($result)){
                    if($result){
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    }else{
                        $response['error_message'] = "Lesson plan could not be created or updated";
                        $response['error'] = true;
                    }
                }else{
                    $response['error_message'] = "Lesson plan could not be created or updated";
                    $response['error'] = true;
                }
            }
        }else{
            $response['error_message'] = "Lesson plan could not be created or updated";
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

$app->post('/api/lessonPlan/getIndividualLessonPlan', function ($request) {

    require_once(dirname(__FILE__)."/../tools/lessonPlan.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $lessonPlanId = $request->getParsedBody()['lesson_plan_id'];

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
    $apiName = "getIndividualLessonPlan";
    $apiParent = "lessonPlan";

    $subscription = new subscription();
    $lessonPlan = new lessonPlan();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $lessonPlan->getIndividualLessonPlan($lessonPlanId,
            $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find lesson plan";
                $response['error'] = true;
            }else{
                $response['individual_lesson_plan'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find lesson plan";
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

$app->post('/api/lessonPlan/listOfLessonPlans', function ($request) {

    require_once(dirname(__FILE__)."/../tools/lessonPlan.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or school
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
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfLessonPlans";
    $apiParent = "lessonPlan";

    $subscription = new subscription();
    $lessonPlan = new lessonPlan();
    $user = new user();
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
                $result = $lessonPlan->listOfAllLessonPlans($isDeleted,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "subject":{
                $result = $lessonPlan->listOfSubjectLessonPlans($isDeleted,$selectId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "chapter":{
                $result = $lessonPlan->listOfChapterLessonPlans($isDeleted,$selectId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "school":{
                $result = $lessonPlan->listOfSchoolLessonPlans($isDeleted,$schoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "my":{
                $result = $lessonPlan->listOfMyLessonPlans($isDeleted,$userPrimeId,
                    $userAccountId,$userSubAccountType);
            }break;

            case "my_chapter":{
                $result = $lessonPlan->listOfMyChapterLessonPlans($isDeleted,$userPrimeId,
                    $userAccountId,$userSubAccountType,$selectId);
            }break;

            case "my_subject":{
                $result = $lessonPlan->listOfMySubjectLessonPlans($isDeleted,$userPrimeId,
                    $userAccountId,$userSubAccountType,$selectId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of lesson plans";
                $response['error'] = true;
            }else{
                $response['lesson_plans'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of lesson plans";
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

$app->post('/api/lessonPlan/listOfDeletedLessonPlan', function ($request) {

    require_once(dirname(__FILE__)."/../tools/lessonPlan.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or school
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
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedLessonPlan";
    $apiParent = "lessonPlan";

    $subscription = new subscription();
    $lessonPlan = new lessonPlan();
    $user = new user();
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
                $result = $lessonPlan->listOfAllLessonPlans($isDeleted,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "subject":{
                $result = $lessonPlan->listOfSubjectLessonPlans($isDeleted,$selectId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "chapter":{
                $result = $lessonPlan->listOfChapterLessonPlans($isDeleted,$selectId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "school":{
                $result = $lessonPlan->listOfSchoolLessonPlans($isDeleted,$schoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }break;

            case "my":{
                $result = $lessonPlan->listOfMyLessonPlans($isDeleted,$userPrimeId,
                    $userAccountId,$userSubAccountType);
            }break;

            case "my_chapter":{
                $result = $lessonPlan->listOfMyChapterLessonPlans($isDeleted,$userPrimeId,
                    $userAccountId,$userSubAccountType,$selectId);
            }break;

            case "my_subject":{
                $result = $lessonPlan->listOfMySubjectLessonPlans($isDeleted,$userPrimeId,
                    $userAccountId,$userSubAccountType,$selectId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of deleted lesson plans";
                $response['error'] = true;
            }else{
                $response['list_of_lesson_plans'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of deleted lesson plans";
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

$app->post('/api/lessonPlan/createUpdateLessonPlanPage', function ($request) {

    require_once(dirname(__FILE__)."/../tools/lessonPlan.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $lessonPlanPageId = $request->getParsedBody()['lesson_plan_page_id'];
    $lessonPlanId = $request->getParsedBody()['lesson_plan_id'];
    $hasText = $request->getParsedBody()['has_text'];
    $text = $request->getParsedBody()['text'];
    $hasImage = $request->getParsedBody()['has_image'];
    $imageLink = $request->getParsedBody()['image_link'];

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
    $apiName = "createUpdateLessonPlanPage";
    $apiParent = "lessonPlan";

    $lessonPlan = new lessonPlan();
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

        if (strcasecmp($type, 'create') == 0) {
            /// Create
            $result = $lessonPlan->createLessonPlanPage($lessonPlanId, $hasText,
                $text, $hasImage, $imageLink);
        }else{
            /// Edit
            $result = $lessonPlan->updateLessonPlanPage($lessonPlanPageId, $hasText, $text,
                $hasImage, $imageLink, $isDeleted);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Lesson plan could not be created or updated";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Lesson plan could not be created or updated";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Lesson plan page could not be created or updated";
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

$app->post('/api/lessonPlan/listOfLessonPlanPages', function ($request) {

    require_once(dirname(__FILE__)."/../tools/lessonPlan.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $lessonPlanId = $request->getParsedBody()['lesson_plan_id'];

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
    $apiName = "listOfLessonPlanPages";
    $apiParent = "lessonPlan";

    $subscription = new subscription();
    $lessonPlan = new lessonPlan();
    $user = new user();
    $start = microtime(true);
    $isDeleted = 0;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $lessonPlan->listOfLessonPlanPages($isDeleted,$lessonPlanId,
            $userPrimeId,$userAccountId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of lesson plan pages";
                $response['error'] = true;
            }else{
                $response['lesson_plan_pages'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of lesson plan pages";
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


