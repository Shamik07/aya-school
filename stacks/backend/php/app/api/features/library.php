<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// List of subjects library
$app->post('/api/library/listOfSubjectsLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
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

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfSubjectsLibrary";
    $apiParent = "library";

    $library = new library();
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

        switch($userAccountType){
            case "student":{
                $libraryList = $library->getLibraryStudentSubjectList($userAccountId);
            }break;

            case "guardian":{
                $libraryList = $library->getLibraryParentSubjectList($userAccountId);
            }break;

            case "teacher":{
                $libraryList = $library->getLibraryTeacherSubjectList($userAccountId);
            }break;

            case "schooladmin":{
                $libraryList = $library->getLibrarySchoolSubjectList($schoolId);
            }break;

            case "main":{
                $isDeleted = 0;
                $libraryList = $library->getLibraryAllSubjectList($isDeleted);
            }break;
        }

        if (isset($libraryList)) {
            $response['library_subjects'] = $libraryList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find subject list";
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

/// List of videos library
$app->post('/api/library/listOfVideosLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfVideosLibrary";
    $apiParent = "library";

    $library = new library();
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

        if($subjectId > 0){
            $libraryVideosList = $library->getLibraryVideosList($schoolId,$subjectId);
        }else{
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch($userAccountType){
                case "student":{
                    $libraryVideosList = $library->getLibraryAllStudentVideosList($schoolId,$userAccountId);
                }break;

                case "guardian":{
                    $guardian = new guardian();
                    $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                    $libraryVideosList = $library->getLibraryAllStudentVideosList($schoolId,$studentId);
                }break;

                case "teacher":{
                    $libraryVideosList = $library->getLibraryAllTeacherVideosList($schoolId,$userAccountId);
                }break;

                case "schooladmin":{
                    $libraryVideosList = $library->getLibraryAllSchoolAdminVideosList($schoolId);
                }break;
            }
        }

        if (isset($libraryVideosList)) {
            $response['library_videos'] = $libraryVideosList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find videos for the subject";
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

/// List of apps library
$app->post('/api/library/listOfAppsLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfAppsLibrary";
    $apiParent = "library";

    $library = new library();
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
        
        if($subjectId == 0){
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch($userAccountType){
                case "student":{
                    $libraryAppsList = $library->getLibraryAllStudentAppsList($schoolId,$userAccountId);
                }break;

                case "guardian":{
                    $guardian = new guardian();
                    $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                    $libraryAppsList = $library->getLibraryAllStudentAppsList($schoolId,$studentId);
                }break;

                case "teacher":{
                    $libraryAppsList = $library->getLibraryAllTeacherAppsList($schoolId,$userAccountId);
                }break;

                case "schooladmin":{
                    $libraryAppsList = $library->getLibraryAllSchoolAdminAppsList($schoolId);
                }break;
            }
        }else{
            $libraryAppsList = $library->getLibraryAppsList($schoolId,$subjectId);
        }

        if (isset($libraryAppsList)) {
            $response['library_apps'] = $libraryAppsList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find apps for the subject";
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

/// List of books library
$app->post('/api/library/listOfBooksLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfBooksLibrary";
    $apiParent = "library";

    $library = new library();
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

        if($subjectId == 0){
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch($userAccountType){
                case "student":{
                    $libraryBooksList = $library->getLibraryAllStudentBooksList($schoolId,$userAccountId);
                }break;

                case "guardian":{
                    $guardian = new guardian();
                    $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                    $libraryBooksList = $library->getLibraryAllStudentBooksList($schoolId,$studentId);
                }break;

                case "teacher":{
                    $libraryBooksList = $library->getLibraryAllTeacherBooksList($schoolId,$userAccountId);
                }break;

                case "schooladmin":{
                    $libraryBooksList = $library->getLibraryAllSchoolAdminBooksList($schoolId);
                }break;
            }
        }else{
            $libraryBooksList = $library->getLibraryBooksList($schoolId,$subjectId);
        }

        if (isset($libraryBooksList)) {
            $response['library_books'] = $libraryBooksList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find books for the subject";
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

/// List of games library
$app->post('/api/library/listOfGamesLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfGamesLibrary";
    $apiParent = "library";

    $library = new library();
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
        
        if($subjectId == 0){
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch($userAccountType){
                case "student":{
                    $libraryGamesList = $library->getLibraryAllStudentGamesList($schoolId,$userAccountId);
                }break;

                case "guardian":{
                    $guardian = new guardian();
                    $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                    $libraryGamesList = $library->getLibraryAllStudentGamesList($schoolId,$studentId);
                }break;

                case "teacher":{
                    $libraryGamesList = $library->getLibraryAllTeacherGamesList($schoolId,$userAccountId);
                }break;

                case "schooladmin":{
                    $libraryGamesList = $library->getLibraryAllSchoolAdminGamesList($schoolId);
                }break;
            }
        }else{
            $libraryGamesList = $library->getLibraryGamesList($schoolId,$subjectId);
        }

        if (isset($libraryGamesList)) {
            $response['library_games'] = $libraryGamesList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find games for the subject";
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

/// Create update a video library
$app->post('/api/library/createUpdateVideoLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $libraryVideoId = $request->getParsedBody()['library_video_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $isPublic = $request->getParsedBody()['is_public'];
    $videoLink = $request->getParsedBody()['video_link'];
    $youtubeId = $request->getParsedBody()['youtube_id'];
    $imageLink = $request->getParsedBody()['image_link'];
    $author = $request->getParsedBody()['author'];
    $duration = $request->getParsedBody()['duration'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". type - ".$type.". is_prime - ".$isPrime.
        ". is_deleted - ".$isDeleted.". library_video_id - ".$libraryVideoId.". user_sub_account_type - ".$userSubAccountType.
        ". school_id - ".$schoolId.". subject_id - ".$subjectId.". is_public - ".$isPublic.
        ". video_link - ".$videoLink.". image_link - ".$imageLink.". author - ".$author.
        ". duration - ".$duration.". title - ".$title.". description - ".$description;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateVideoLibrary";
    $apiParent = "library";

    $library = new library();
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
            $result = $library->createVideoLibrary($schoolId,$subjectId,$isPublic,
                $youtubeId,$videoLink,$imageLink,$author,
                $duration,$title,$description,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }else{
            /// Edit
            $result = $library->updateVideoLibrary($schoolId,$subjectId,$isPublic,
                $youtubeId,$videoLink,$imageLink,$author,
                $duration,$title,$description,
                $libraryVideoId,$isDeleted,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }

        if (isset($result)) {
            $response['create_update_video_library'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Library video could not be created or updated";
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

/// Create update a App library
$app->post('/api/library/createUpdateAppLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $libraryAppId = $request->getParsedBody()['library_app_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $appLink = $request->getParsedBody()['app_link'];
    $appPackageName = $request->getParsedBody()['app_package_name'];
    $imageLink = $request->getParsedBody()['image_link'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $author = $request->getParsedBody()['author'];
    $isPublic = $request->getParsedBody()['is_public'];
    $rating = $request->getParsedBody()['rating'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". type - ".$type.". is_prime - ".$isPrime.
        ". is_deleted - ".$isDeleted.". library_app_id - ".$libraryAppId.". user_sub_account_type - ".$userSubAccountType.
        ". school_id - ".$schoolId.". subject_id - ".$subjectId.". app_link - ".$appLink.
        ". image_link - ".$imageLink.". title - ".$title.". description - ".$description.
        ". author - ".$author.". is_public - ".$isPublic.". rating - ".$rating;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateAppLibrary";
    $apiParent = "library";

    $library = new library();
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
            $result = $library->createAppLibrary($schoolId,$subjectId,$appLink,
                $appPackageName,$imageLink,$title,$description,
                $author,$isPublic,$rating,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }else{
            /// Edit
            $result = $library->updateAppLibrary($schoolId,$subjectId,$appLink,
                $appPackageName,$imageLink,$title,$description,
                $author,$isPublic,$rating,
                $isDeleted,$libraryAppId,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }

        if (isset($result)) {
            $response['create_update_app_library'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Library app could not be created or updated";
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

/// Create update a book library
$app->post('/api/library/createUpdateBookLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $libraryBookId = $request->getParsedBody()['library_book_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $bookLink = $request->getParsedBody()['book_link'];
    $bookStoreId = $request->getParsedBody()['book_store_id'];
    $imageLink = $request->getParsedBody()['image_link'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $author = $request->getParsedBody()['author'];
    $isPublic = $request->getParsedBody()['is_public'];
    $numberOfPages = $request->getParsedBody()['number_of_pages'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". type - ".$type.". is_prime - ".$isPrime.
        ". is_deleted - ".$isDeleted.". library_book_id - ".$libraryBookId.". user_sub_account_type - ".$userSubAccountType.
        ". school_id - ".$schoolId.". subject_id - ".$subjectId.". book_link - ".$bookLink.
        ". image_link - ".$imageLink.". title - ".$title.". description - ".$description.
        ". author - ".$author.". is_public - ".$isPublic.". number_of_pages - ".$numberOfPages;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateBookLibrary";
    $apiParent = "library";

    $library = new library();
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
            $result = $library->createBookLibrary($schoolId,$subjectId,$bookLink,
                $bookStoreId,$imageLink,$title,$description,
                $author,$isPublic,$numberOfPages,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }else{
            /// Edit
            $result = $library->updateBookLibrary($schoolId,$subjectId,$bookLink,
                $bookStoreId,$imageLink,$title,$description,
                $author,$isPublic,$numberOfPages,
                $isDeleted,$libraryBookId,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }

        if (isset($result)) {
            $response['create_update_book_library'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Library book could not be created or updated";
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

/// Create update a game library
$app->post('/api/library/createUpdateGameLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $libraryGameId = $request->getParsedBody()['library_game_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $gameLink = $request->getParsedBody()['game_link'];
    $gamePackageName = $request->getParsedBody()['game_package_name'];
    $imageLink = $request->getParsedBody()['image_link'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $author = $request->getParsedBody()['author'];
    $isPublic = $request->getParsedBody()['is_public'];
    $rating = $request->getParsedBody()['rating'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". type - ".$type.". is_prime - ".$isPrime.
        ". is_deleted - ".$isDeleted.". library_game_id - ".$libraryGameId.". user_sub_account_type - ".$userSubAccountType.
        ". school_id - ".$schoolId.". subject_id - ".$subjectId.". game_link - ".$gameLink.
        ". image_link - ".$imageLink.". title - ".$title.". description - ".$description.
        ". author - ".$author.". is_public - ".$isPublic.". rating - ".$rating;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateGameLibrary";
    $apiParent = "library";

    $library = new library();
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
            $result = $library->createGameLibrary($schoolId,$subjectId,$gameLink,
                $gamePackageName,$imageLink,$title,$description,
                $author,$isPublic,$rating,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }else{
            /// Edit
            $result = $library->updateGameLibrary($schoolId,$subjectId,$gameLink,
                $gamePackageName,$imageLink,$title,$description,
                $author,$isPublic,$rating,
                $isDeleted,$libraryGameId,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }

        if (isset($result)) {
            $response['create_update_game_library'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Library game could not be created or updated";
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

/// List of deleted videos library
$app->post('/api/library/listOfDeletedVideosLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId. ". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedVideosLibrary";
    $apiParent = "library";

    $library = new library();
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
        $libraryDeletedVideosList = $library->getLibraryDeletedVideosList($schoolId,$subjectId);

        if (isset($libraryDeletedVideosList)) {
            $response['library_deleted_videos'] = $libraryDeletedVideosList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find deleted videos for the subject";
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

/// List of deleted apps library
$app->post('/api/library/listOfDeletedAppsLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedAppsLibrary";
    $apiParent = "library";

    $library = new library();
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

        $libraryDeletedAppsList = $library->getLibraryDeletedAppsList($schoolId,$subjectId);

        if (isset($libraryDeletedAppsList)) {
            $response['library_deleted_apps'] = $libraryDeletedAppsList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find deleted apps for the subject";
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

/// List of deleted books library
$app->post('/api/library/listOfDeletedBooksLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedBooksLibrary";
    $apiParent = "library";

    $library = new library();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId,
                $userSubAccountType, $schoolId, $apiParent);
        }

        $libraryDeletedBooksList = $library->getLibraryDeletedBooksList($schoolId,$subjectId);

        if (isset($libraryDeletedBooksList)) {
            $response['library_deleted_books'] = $libraryDeletedBooksList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find deleted books for the subject";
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

/// List of deleted games library
$app->post('/api/library/listOfDeletedGamesLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". subject_id - ".$subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedGamesLibrary";
    $apiParent = "library";

    $library = new library();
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

        $libraryDeletedGamesList = $library->getLibraryDeletedGamesList($schoolId,$subjectId);

        if (isset($libraryDeletedGamesList)) {
            $response['library_deleted_games'] = $libraryDeletedGamesList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find deleted games for the subject";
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

/// List of videos library
$app->post('/api/library/manageContentListOfVideos', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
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

    $subjectId = $request->getParsedBody()['subject_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "manageContentListOfVideos";
    $apiParent = "library";

    $library = new library();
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

        if (strcasecmp($userAccountType, 'teacher') == 0) {
            if($subjectId == 0){
                $libraryVideosList = $library->getManageContentTeacherVideosList($userPrimeId,$userAccountId,
                    $userSubAccountType,$isDeleted);
            }else{
                $libraryVideosList = $library->getManageContentTeacherSubjectVideosList($userPrimeId,$userAccountId,
                    $userSubAccountType,$isDeleted,$subjectId);
            }
        }else if (strcasecmp($userAccountType, 'schooladmin') == 0){
            if($subjectId == 0){
                $libraryVideosList = $library->getManageContentVideosAllSchoolList($isDeleted,$schoolId);
            }else{
                $libraryVideosList = $library->getManageContentVideosSchoolSubjectList($isDeleted,$schoolId,$subjectId);
            }
        }else if (strcasecmp($userAccountType, 'main') == 0){
            if($subjectId == 0){
                $libraryVideosList = $library->getManageContentVideosList($isDeleted);
            }else{
                $libraryVideosList = $library->getManageContentSubjectVideosList($isDeleted,$subjectId);
            }
        }

        if (isset($libraryVideosList)) {
            $response['manage_content_videos'] = $libraryVideosList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find videos list";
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

/// List of apps library
$app->post('/api/library/manageContentListOfApps', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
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

    $subjectId = $request->getParsedBody()['subject_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "manageContentListOfApps";
    $apiParent = "library";

    $library = new library();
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

        if (strcasecmp($userAccountType, 'schooladmin') == 0){
            if($subjectId == 0){
                $libraryAppsList = $library->getManageContentAppsAllSchoolList($isDeleted,$schoolId);
            }else{
                $libraryAppsList = $library->getManageContentAppsSchoolSubjectList($isDeleted,$schoolId,$subjectId);
            }
        }else if (strcasecmp($userAccountType, 'main') == 0){
            if($subjectId == 0){
                $libraryAppsList = $library->getManageContentAppsList($isDeleted);
            }else{
                $libraryAppsList = $library->getManageContentSubjectAppsList($isDeleted,$subjectId);
            }
        }

        if (isset($libraryAppsList)) {
            $response['manage_content_apps'] = $libraryAppsList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find apps list";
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

/// List of books library
$app->post('/api/library/manageContentListOfBooks', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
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

    $subjectId = $request->getParsedBody()['subject_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "manageContentListOfBooks";
    $apiParent = "library";

    $library = new library();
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

        if (strcasecmp($userAccountType, 'schooladmin') == 0){
            if($subjectId == 0){
                $libraryBooksList = $library->getManageContentBooksAllSchoolList($isDeleted,$schoolId);
            }else{
                $libraryBooksList = $library->getManageContentBooksSchoolSubjectList($isDeleted,$schoolId,$subjectId);
            }
        }else if (strcasecmp($userAccountType, 'main') == 0){
            if($subjectId == 0){
                $libraryBooksList = $library->getManageContentBooksList($isDeleted);
            }else{
                $libraryBooksList = $library->getManageContentSubjectBooksList($isDeleted,$subjectId);
            }
        }

        if (isset($libraryBooksList)) {
            $response['manage_content_books'] = $libraryBooksList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find books list";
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

/// List of games library
$app->post('/api/library/manageContentListOfGames', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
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

    $subjectId = $request->getParsedBody()['subject_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "manageContentListOfGames";
    $apiParent = "library";

    $library = new library();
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

        if (strcasecmp($userAccountType, 'schooladmin') == 0){
            if($subjectId == 0){
                $libraryGamesList = $library->getManageContentGamesAllSchoolList($isDeleted,$schoolId);
            }else{
                $libraryGamesList = $library->getManageContentGamesSchoolSubjectList($isDeleted,$schoolId,$subjectId);
            }
        }else if (strcasecmp($userAccountType, 'main') == 0){
            if($subjectId == 0){
                $libraryGamesList = $library->getManageContentGamesList($isDeleted);
            }else{
                $libraryGamesList = $library->getManageContentSubjectGamesList($isDeleted,$subjectId);
            }
        }

        if (isset($libraryGamesList)) {
            $response['manage_content_games'] = $libraryGamesList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find games list";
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

/// Item click count
$app->post('/api/library/itemClickCountLibrary', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $libraryItemId = $request->getParsedBody()['library_item_id'];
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
        ". school_id - ".$schoolId.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". library_item_id - ".$libraryItemId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "itemClickCountLibrary";
    $apiParent = "library";

    $library = new library();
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
        $libraryBooksList = $library->itemClickCountLibrary($type, $libraryItemId);

        if (isset($libraryBooksList)) {
            $response['item_click_count'] = $libraryBooksList;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not add to click count";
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

$app->post('/api/library/getIndividualApp', function ($request) {

    require_once(dirname(__FILE__)."/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $libraryAppId = $request->getParsedBody()['library_app_id'];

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
    $apiName = "getIndividualApp";
    $apiParent = "library";

    $library = new library();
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

        $result = $library->getIndividualApp($libraryAppId);

        if (isset($result)) {
            $response['individual_app'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find individual app";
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

$app->post('/api/library/getIndividualGame', function ($request) {

    require_once(dirname(__FILE__)."/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $libraryGameId = $request->getParsedBody()['library_game_id'];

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
    $apiName = "getIndividualGame";
    $apiParent = "library";

    $library = new library();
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

        $result = $library->getIndividualGame($libraryGameId);

        if (isset($result)) {
            $response['individual_game'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find individual game";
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

$app->post('/api/library/getIndividualBook', function ($request) {

    require_once(dirname(__FILE__)."/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $libraryBookId = $request->getParsedBody()['library_book_id'];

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
    $apiName = "getIndividualBook";
    $apiParent = "library";

    $library = new library();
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

        $result = $library->getIndividualBook($libraryBookId);

        if (isset($result)) {
            $response['individual_book'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find individual book";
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

$app->post('/api/library/getIndividualVideo', function ($request) {

    require_once(dirname(__FILE__)."/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $libraryVideoId = $request->getParsedBody()['library_video_id'];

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
    $apiName = "getIndividualVideo";
    $apiParent = "library";

    $library = new library();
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

        $result = $library->getIndividualVideo($libraryVideoId);

        if (isset($result)) {
            $response['individual_video'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find individual video";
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

///  bulk videos file upload
$app->post('/api/library/bulkVideosUpload', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $files = $request->getUploadedFiles();
    /*if (empty($files['file'])) {
        throw new Exception('Expected a newfile');
    }else{
        echo "File name is "."\n";
    }*/

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "library";
    $apiName = "bulkVideosUpload";

    $library = new library();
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

        if ((strcasecmp($userAccountType, 'main') == 0) ||
            (strcasecmp($userAccountType, 'schooladmin') == 0) ||
            (strcasecmp($userAccountType, 'teacher') == 0)) {
            if (empty($files['file'])) {
                $response['error_message'] = "File was empty !";
                $response['error'] = true;
            } else {
                //validate whether uploaded file is a csv file
                $csvMimes = array('application/vnd.ms-excel', 'text/plain', 'text/csv', 'text/tsv');
                if (!empty(in_array($_FILES['file']['type'], $csvMimes))) {
                    if (is_uploaded_file($_FILES['file']['tmp_name'])) {
                        //open uploaded csv file with read only mode
                        $csvFile = fopen($_FILES['file']['tmp_name'], 'r');

                        $result = $library->bulkVideosUpload($csvFile, $userPrimeId, $userAccountId,
                            $userSubAccountType, $schoolId);

                        //close opened csv file
                        fclose($csvFile);

                        if (isset($result)) {
                            $response['response'] = $result;
                            $response['error_message'] = "None";
                            $response['error'] = false;
                        } else {
                            $response['error_message'] = "Could not upload bulk videos";
                            $response['error'] = true;
                        }
                    } else {
                        $qstring = '?status=err';
                        $response['error_message'] = "HTTP POST Status error " . $qstring;
                        $response['error'] = true;
                    }
                } else {
                    $qstring = '?status=invalid_file';
                    $response['error_message'] = "Invalid file type " . $qstring;
                    $response['error'] = true;
                }
            }
        } else {
            $response['error_message'] = "You are not authorised to perform this action. Log entry made";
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

///  bulk apps file upload
$app->post('/api/library/bulkAppsUpload', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $files = $request->getUploadedFiles();
    /*if (empty($files['file'])) {
        throw new Exception('Expected a newfile');
    }else{
        echo "File name is "."\n";
    }*/

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "library";
    $apiName = "bulkAppsUpload";

    $library = new library();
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

        if ((strcasecmp($userAccountType, 'main') == 0) ||
            (strcasecmp($userAccountType, 'schooladmin') == 0) ||
            (strcasecmp($userAccountType, 'teacher') == 0)) {
            if (empty($files['file'])) {
                $response['error_message'] = "File was empty !";
                $response['error'] = true;
            } else {
                //validate whether uploaded file is a csv file
                $csvMimes = array('application/vnd.ms-excel', 'text/plain', 'text/csv', 'text/tsv');
                if (!empty(in_array($_FILES['file']['type'], $csvMimes))) {
                    if (is_uploaded_file($_FILES['file']['tmp_name'])) {
                        //open uploaded csv file with read only mode
                        $csvFile = fopen($_FILES['file']['tmp_name'], 'r');

                        $result = $library->bulkAppsUpload($csvFile, $userPrimeId, $userAccountId,
                            $userSubAccountType, $schoolId);

                        //close opened csv file
                        fclose($csvFile);

                        if (isset($result)) {
                            $response['response'] = $result;
                            $response['error_message'] = "None";
                            $response['error'] = false;
                        } else {
                            $response['error_message'] = "Could not upload bulk apps";
                            $response['error'] = true;
                        }
                    } else {
                        $qstring = '?status=err';
                        $response['error_message'] = "HTTP POST Status error " . $qstring;
                        $response['error'] = true;
                    }
                } else {
                    $qstring = '?status=invalid_file';
                    $response['error_message'] = "Invalid file type " . $qstring;
                    $response['error'] = true;
                }
            }
        } else {
            $response['error_message'] = "You are not authorised to perform this action. Log entry made";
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

///  bulk games file upload
$app->post('/api/library/bulkGamesUpload', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $files = $request->getUploadedFiles();
    /*if (empty($files['file'])) {
        throw new Exception('Expected a newfile');
    }else{
        echo "File name is "."\n";
    }*/

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "library";
    $apiName = "bulkGamesUpload";

    $library = new library();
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

        if ((strcasecmp($userAccountType, 'main') == 0) ||
            (strcasecmp($userAccountType, 'schooladmin') == 0) ||
            (strcasecmp($userAccountType, 'teacher') == 0)) {
            if (empty($files['file'])) {
                $response['error_message'] = "File was empty !";
                $response['error'] = true;
            } else {
                //validate whether uploaded file is a csv file
                $csvMimes = array('application/vnd.ms-excel', 'text/plain', 'text/csv', 'text/tsv');
                if (!empty(in_array($_FILES['file']['type'], $csvMimes))) {
                    if (is_uploaded_file($_FILES['file']['tmp_name'])) {
                        //open uploaded csv file with read only mode
                        $csvFile = fopen($_FILES['file']['tmp_name'], 'r');

                        $result = $library->bulkGamesUpload($csvFile, $userPrimeId, $userAccountId,
                            $userSubAccountType, $schoolId);

                        //close opened csv file
                        fclose($csvFile);

                        if (isset($result)) {
                            $response['response'] = $result;
                            $response['error_message'] = "None";
                            $response['error'] = false;
                        } else {
                            $response['error_message'] = "Could not upload bulk games";
                            $response['error'] = true;
                        }
                    } else {
                        $qstring = '?status=err';
                        $response['error_message'] = "HTTP POST Status error " . $qstring;
                        $response['error'] = true;
                    }
                } else {
                    $qstring = '?status=invalid_file';
                    $response['error_message'] = "Invalid file type " . $qstring;
                    $response['error'] = true;
                }
            }
        } else {
            $response['error_message'] = "You are not authorised to perform this action. Log entry made";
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

///  bulk books file upload
$app->post('/api/library/bulkBooksUpload', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/library.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $files = $request->getUploadedFiles();
    /*if (empty($files['file'])) {
        throw new Exception('Expected a newfile');
    }else{
        echo "File name is "."\n";
    }*/

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "library";
    $apiName = "bulkBooksUpload";

    $library = new library();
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

        if ((strcasecmp($userAccountType, 'main') == 0) ||
            (strcasecmp($userAccountType, 'schooladmin') == 0) ||
            (strcasecmp($userAccountType, 'teacher') == 0)) {
            if (empty($files['file'])) {
                $response['error_message'] = "File was empty !";
                $response['error'] = true;
            } else {
                //validate whether uploaded file is a csv file
                $csvMimes = array('application/vnd.ms-excel', 'text/plain', 'text/csv', 'text/tsv');
                if (!empty(in_array($_FILES['file']['type'], $csvMimes))) {
                    if (is_uploaded_file($_FILES['file']['tmp_name'])) {
                        //open uploaded csv file with read only mode
                        $csvFile = fopen($_FILES['file']['tmp_name'], 'r');

                        $result = $library->bulkBooksUpload($csvFile, $userPrimeId, $userAccountId,
                            $userSubAccountType, $schoolId);

                        //close opened csv file
                        fclose($csvFile);

                        if (isset($result)) {
                            $response['response'] = $result;
                            $response['error_message'] = "None";
                            $response['error'] = false;
                        } else {
                            $response['error_message'] = "Could not upload bulk books";
                            $response['error'] = true;
                        }
                    } else {
                        $qstring = '?status=err';
                        $response['error_message'] = "HTTP POST Status error " . $qstring;
                        $response['error'] = true;
                    }
                } else {
                    $qstring = '?status=invalid_file';
                    $response['error_message'] = "Invalid file type " . $qstring;
                    $response['error'] = true;
                }
            }
        } else {
            $response['error_message'] = "You are not authorised to perform this action. Log entry made";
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