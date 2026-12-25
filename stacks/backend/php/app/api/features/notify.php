<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create Update Notice
$app->post('/api/notify/createUpdateNotice', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/notice.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // update or create
    $notifyId = $request->getParsedBody()['notify_id'];
    $notifyType = $request->getParsedBody()['notify_type'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $notifyHasImage = $request->getParsedBody()['notify_has_image'];
    $notifyImageLink = $request->getParsedBody()['notify_image_link'];
    $notifySentDate = $request->getParsedBody()['notify_sent_date'];
    $notifySentTime = $request->getParsedBody()['notify_sent_time'];
    $notifyExpiryDate = $request->getParsedBody()['notify_expiry_date'];
    $notifyExpiryTime = $request->getParsedBody()['notify_expiry_time'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $receiverId = $request->getParsedBody()['receiver_id'];
    $receiverUserAccountId = $request->getParsedBody()['receiver_user_account_id'];
    $receiverUserSubAccountType = $request->getParsedBody()['receiver_user_sub_account_type'];
    $sendToStudents = $request->getParsedBody()['send_to_students'];
    $sendToGuardians = $request->getParsedBody()['send_to_guardians'];
    $sendToTeacher = $request->getParsedBody()['send_to_teacher'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];
    
    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". is_prime - ".$isPrime.". user_sub_account_type - ".$userSubAccountType.
        ". school_id - ".$schoolId.". type - ".$type.". notify_id - ".$notifyId.
        ". notify_type - ".$notifyType.". title - ".$title.". description - ".$description.
        ". notify_has_image - ".$notifyHasImage.". notify_image_link - ".$notifyImageLink.". notify_sent_date - ".$notifySentDate.
        ". notify_sent_time - ".$notifySentTime.". notify_expiry_date - ".$notifyExpiryDate.". notify_expiry_time - ".$notifyExpiryTime.
        ". is_deleted - ".$isDeleted.". receiver_id - ".$receiverId.". receiver_user_account_id - ".$receiverUserAccountId.
        ". receiver_user_sub_account_type - ".$receiverUserSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateNotice";
    $apiParent = "notice";

    $notice = new notice();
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

            switch (strtolower($notifyType)) {
                case "school": {
                    $result = $notice->createSchoolNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "class": {
                    $result = $notice->createClassNotice($receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,$sendToTeacher,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "division": {
                    $result = $notice->createDivisionNotice($receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,$sendToTeacher,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "students": {
                    $result = $notice->createStudentsNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,$sendToGuardians,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "teachers": {
                    $result = $notice->createTeachersNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "staff": {
                    $result = $notice->createStaffNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "guardians": {
                    $result = $notice->createGuardiansNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "employees": {
                    $result = $notice->createEmployeesNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "ex_students": {
                    $result = $notice->createExStudentsNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "individual": {
                    $result = $notice->createIndividualNotice($receiverId, $receiverUserAccountId, $receiverUserSubAccountType, $schoolId,
                        $title, $description, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "class_teacher": {
                    $result = $notice->createClassTeacherNotice($receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "subject_teacher": {
                    $result = $notice->createSubjectTeacherNotice($receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "all_class_teachers": {
                    $result = $notice->createAllClassTeachersNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "all_subject_teachers": {
                    $result = $notice->createAllSubjectTeachersNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                default: {
                    $result = $notice->createSchoolNotice($schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
            }
        } else {
            switch (strtolower($notifyType)) {
                case "school": {
                    $result = $notice->updateSchoolNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "class": {
                    $result = $notice->updateClassNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,$sendToTeacher,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "division": {
                    $result = $notice->updateDivisionNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,$sendToTeacher,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "students": {
                    $result = $notice->updateStudentsNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,$sendToGuardians,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "teachers": {
                    $result = $notice->updateTeachersNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "staff": {
                    $result = $notice->updateStaffNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "employees": {
                    $result = $notice->updateEmployeesNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "guardians": {
                    $result = $notice->updateGuardiansNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "ex_students": {
                    $result = $notice->updateExStudentsNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "individual": {
                    $result = $notice->updateIndividualNotice($notifyId, $isDeleted, $receiverId, $receiverUserAccountId, $receiverUserSubAccountType,
                        $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "class_teacher": {
                    $result = $notice->updateClassTeacherNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "subject_teacher": {
                    $result = $notice->updateSubjectTeacherNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $sendToStudents,$sendToGuardians,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "all_class_teachers": {
                    $result = $notice->updateAllClassTeachersNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                case "all_subject_teachers": {
                    $result = $notice->updateAllSubjectTeachersNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
                    break;
                default: {
                    $result = $notice->updateSchoolNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                        $notifyHasImage, $notifyImageLink, $notifySentDate,
                        $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $userPrimeId, $userAccountId, $userSubAccountType);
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
                    $response['error_message'] = "Could not create or update notice";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create or update holiday";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not create or update notice";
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

/// List of Notices
$app->post('/api/notify/listOfNotices', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/notice.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $noticeType = $request->getParsedBody()['notice_type'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". notice_type - ".$noticeType.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". school_id - ".$schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfNotices";
    $apiParent = "notice";
    $isDeleted = 0;

    $notice = new notice();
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

        $result = $notice->listOfNotices($schoolId,$isDeleted,$noticeType,
            $userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of notices";
                $response['error'] = true;
            }else{
                $response['notice'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of notices";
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

/// List of my notice
$app->post('/api/notify/listOfMyNotices', function ($request) {

    require_once(dirname(__FILE__)."/../tools/notice.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__)."/../tools/school.php");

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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfMyNotices";
    $apiParent = "notice";

    $notice = new notice();
    $user = new user();
    $subscription = new subscription();
    $school = new school();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if ($isPrime) {
            $result = $notice->listOfMyNotices($schoolId,$userPrimeId,$userAccountId,$userSubAccountType);
        }else{
            if($school->getIsPrimeFromGuestSchoolId($guestSchoolId) > 0){
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $isDeleted = 0;
                $showExpired = 0;
                $result = $notice->listOfSchoolNotice($schoolId,$isDeleted,$showExpired);
            }

        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find your notices";
                $response['error'] = true;
            }else{
                $response['notice'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find your notices";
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

/// List of deleted notices
$app->post('/api/notify/listOfDeletedNotices', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/notice.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $noticeType = $request->getParsedBody()['notice_type'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". notice_type - ".$noticeType.". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.
        ". is_prime - ".$isPrime.". school_id - ".$schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedNotices";
    $apiParent = "notice";
    $isDeleted = 1;

    $notice = new notice();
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

        $result = $notice->listOfNotices($schoolId,$isDeleted,$noticeType,
            $userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of deleted notices";
                $response['error'] = true;
            }else{
                $response['notices'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of deleted notices";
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

/// Get individual notice
$app->post('/api/notify/getIndividualNotice', function ($request) {

    require_once(dirname(__FILE__)."/../tools/notice.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $notifyId = $request->getParsedBody()['notify_id'];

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
    $apiName = "getIndividualNotice";
    $apiParent = "notice";

    $notice = new notice();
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

        $result = $notice->getIndividualNotice($notifyId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual notice";
                $response['error'] = true;
            }else{
                $response['individual_notice'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual notice";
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