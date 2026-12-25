<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// create update daily timetable
$app->post('/api/timetable/createUpdateDailyTimetable', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $date = $request->getParsedBody()['date'];
    $timetableType = $request->getParsedBody()['timetable_type'];
    $timetableId = $request->getParsedBody()['timetable_id'];
    $timetableDailyId = $request->getParsedBody()['timetable_daily_id'];
    $startTime = $request->getParsedBody()['start_time'];
    $endTime = $request->getParsedBody()['end_time'];
    $classRoomLocationId = $request->getParsedBody()['class_room_location_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $isBreak = $request->getParsedBody()['is_break'];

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
        ". school_id - ".$schoolId.". type - ".$type.". timetable_id - ".$timetableId.
        ". timetable_daily_id - ".$timetableDailyId.". start_time - ".$startTime.". timetable_type - ".$timetableType.
        ". end_time - ".$endTime.". class_room_location_id - ".$classRoomLocationId.". teacher_id - ".$teacherId.
        ". subject_id - ".$subjectId.". is_deleted - ".$isDeleted.". is_break - ".$isBreak.". school_div_id - ".$schoolDivId;

    $startTime = $date." ".$startTime;
    $startTime = new DateTime($startTime);
    $startTime = $startTime->format('Y-m-d H:i:s.u');

    $endTime = $date." ".$endTime;
    $endTime = new DateTime($endTime);
    $endTime = $endTime->format('Y-m-d H:i:s.u');

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateDailyTimetable";
    $apiParent = "timetable";
    
    $timetable = new timetable();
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
            if (strcasecmp($timetableType, 'division') == 0) {
                $date = new DateTime($date);
                $date = $date->format('Y-m-d');
                if($timetable->checkIfTimetableIdExistsFromDateAndSchoolDivId($date, $schoolDivId)){
                    $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId,$date);

                    $result = $timetable->createDailyTimetable($schoolId, $timetableId, $startTime,
                        $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }else if($timetable->initializeTimetableIdFromDateAndSchoolDivId($date, $schoolDivId, $schoolId)){
                        $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId,$date);

                        $result = $timetable->createDailyTimetable($schoolId, $timetableId, $startTime,
                            $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
            }else{
                $date = new DateTime($date);
                $date = $date->format('Y-m-d');
                if($timetable->checkIfTimetableIdExistsFromDateAndSchoolDivId($date, $schoolDivId)){
                    $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId,$date);

                    $result = $timetable->createTeacherDailyTimetable($schoolId, $timetableId, $startTime,
                        $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,$schoolDivId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }else if($timetable->initializeTimetableIdFromDateAndSchoolDivId($date, $schoolDivId, $schoolId)){
                    $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId,$date);

                    $result = $timetable->createTeacherDailyTimetable($schoolId, $timetableId, $startTime,
                        $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,$schoolDivId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                }
            }
        }else{
            /// Edit
            if (strcasecmp($timetableType, 'division') == 0) {
                /* Option to change teacher */
                $result = $timetable->updateDailyTimetable($timetableDailyId,$timetableId,
                    $startTime, $endTime, $classRoomLocationId,
                    $teacherId, $subjectId, $isBreak, $isDeleted,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }else{
                /* Option to change division */
                $result = $timetable->updateTeacherDailyTimetable($timetableId, $timetableDailyId,
                    $startTime, $endTime, $classRoomLocationId,
                    $teacherId, $subjectId, $isBreak, $isDeleted,$schoolDivId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
            $timetable->resetPeriodNumberFromTimetableId($timetableId);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create/update daily timetable";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create/update daily timetable";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create/update daily timetable";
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

/// create update template timetable
$app->post('/api/timetable/createUpdateTemplateTimetable', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $dayNumber = $request->getParsedBody()['day_number'];
    $startTime = $request->getParsedBody()['start_time'];
    $endTime = $request->getParsedBody()['end_time'];
    $classRoomLocationId = $request->getParsedBody()['class_room_location_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $isBreak = $request->getParsedBody()['is_break'];
    $timetableTemplateId = $request->getParsedBody()['timetable_template_id'];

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
        ". school_id - ".$schoolId.". type - ".$type.
        ". day_number - ".$dayNumber.". start_time - ".$startTime.". end_time - ".$endTime.
        ". class_room_location_id - ".$classRoomLocationId.". school_div_id - ".$schoolDivId.". subject_id - ".$subjectId.
        ". is_deleted - ".$isDeleted.". teacher_id - ".$teacherId.". is_break - ".$isBreak.
        ". timetable_template_id - ".$timetableTemplateId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateTemplateTimetable";
    $apiParent = "timetable";

    $timetable = new timetable();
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
            $result = $timetable->createTemplateTimetable($schoolId, $schoolDivId, $subjectId, 
                $teacherId, $classRoomLocationId,
                $dayNumber, $startTime, $endTime, $isBreak,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }else{
            /// Edit
            $result = $timetable->updateTemplateTimetable($timetableTemplateId,
                $schoolDivId,$subjectId,$teacherId,$classRoomLocationId,
                $dayNumber,$startTime,$endTime,$isBreak,$isDeleted,
                $userPrimeId,$userAccountId,$userSubAccountType);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create/update timetable template";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create/update timetable template";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create/update timetable template";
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

/// today's timetable - Student Parent Teacher
$app->post('/api/timetable/todayTimetable', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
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

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "todayTimetable";
    $apiParent = "timetable";

    $timetable = new timetable();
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

        $result = $timetable->todayTimetable($userPrimeId,$userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of deleted classrooms";
                $response['error'] = true;
            }else{
                $response['today_timetable'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find today's timetable";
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

/// list of upcoming timetable
$app->post('/api/timetable/listOfUpcomingTimetable', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];

    if (isset($request->getParsedBody()['school_div_id'])) {
        $schoolDivId = $request->getParsedBody()['school_div_id'];
    }

    $teacherId = $request->getParsedBody()['teacher_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $dayNumber = $request->getParsedBody()['day_number'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];


    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". school_id - ".$schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfUpcomingTimetable";
    $apiParent = "timetable";

    $timetable = new timetable();
    $subscription = new subscription();
    $user = new user();
    $start = microtime(true);
    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch(strtolower($userAccountType)){
            case "student":{
                $result = $timetable->upcomingStudentTimetable($userAccountId,$schoolId);
            }break;

            case "guardian":{
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $timetable->upcomingStudentTimetable($studentId,$schoolId);
            }break;

            case "teacher":{
                $result = $timetable->upcomingTeacherTimetable($userAccountId,$schoolId);
            }break;

            case "staff":{
                /*Today - Tomorrow - Day after Tomorrow*/
                switch (strtolower($type)) {
                    case "school": {
                        $result = $timetable->upcomingSchoolTimetable($schoolId);
                    }break;

                    case "class": {
                        $result = $timetable->upcomingClassTimetable($schoolClassId,$schoolId);
                    }break;

                    case "division": {
                        $result = $timetable->upcomingDivisionTimetable($schoolDivId,$schoolId);
                    }break;

                    case "teacher": {
                        $result = $timetable->upcomingTeacherTimetable($teacherId,$schoolId);
                    }break;
                }
            }break;

            case "principal":{
                /*Today - Tomorrow - Day after Tomorrow*/
                switch (strtolower($type)) {
                    case "school": {
                        $result = $timetable->upcomingSchoolTimetable($schoolId);
                    }break;

                    case "division": {
                        $result = $timetable->upcomingDivisionTimetable($schoolDivId,$schoolId);
                    }break;

                    case "class": {
                        $result = $timetable->upcomingClassTimetable($schoolClassId,$schoolId);
                    }break;

                    case "teacher": {
                        $result = $timetable->upcomingTeacherTimetable($teacherId,$schoolId);
                    }break;
                }
            }break;

            case "trustee":
            case "schooladmin":{
                switch (strtolower($type)) {
                    case "school": {
                        $result = $timetable->upcomingSchoolTimetable($schoolId);
                    }break;

                    case "division": {
                        $result = $timetable->listOfUpcomingDivisionTimetable($schoolDivId,$schoolId,$dayNumber);
                    }break;

                    case "class": {
                        $result = $timetable->listOfUpcomingClassTimetable($schoolClassId,$schoolId,$dayNumber);
                    }break;

                    case "teacher": {
                        $result = $timetable->listOfUpcomingTeacherTimetable($teacherId,$schoolId,$dayNumber);
                    }break;
                }
            }break;

            default:{
                $result = $timetable->upcomingStudentTimetable($userAccountId,$schoolId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of upcoming timetable";
                $response['error'] = true;
            }else{
                $response['list_of_timetables'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of upcoming timetable";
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

/// list of Template timetable
$app->post('/api/timetable/listOfTemplateTimetable', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $dayNumber = $request->getParsedBody()['day_number'];
    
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
        ". type - ".$type.". class_div_id - ".$schoolDivId.". teacher_id - ".$teacherId.". day_number - ".$dayNumber.
        ". school_id - ".$schoolId.". school_class_id - ".$schoolClassId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTemplateTimetable";
    $apiParent = "timetable";

    $timetable = new timetable();
    $subscription = new subscription();
    $user = new user();
    $student = new student();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch(strtolower($userAccountType)) {
            case "student": {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $result = $timetable->listOfTemplateTimetable($userAccountId,$schoolDivId,$schoolId);
            }break;

            case "guardian": {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $result = $timetable->listOfTemplateTimetable($studentId,$schoolDivId,$schoolId);
            }break;

            case "teacher": {
                $result = $timetable->listOfTeacherTemplateTimetable($userAccountId,$schoolId);
            }break;

            case "schooladmin":{
                switch (strtolower($type)) {
                    case "school": {
                        $result = $timetable->listOfTemplateSchoolTimetable($schoolId,$dayNumber);
                    }break;

                    case "division": {
                        $result = $timetable->listOfTemplateDivisionTimetable($schoolDivId,$schoolId,$dayNumber);
                    }break;

                    case "class": {
                        $result = $timetable->listOfTemplateClassTimetable($schoolClassId,$schoolId,$dayNumber);
                    }break;

                    case "teacher": {
                        $result = $timetable->listOfTemplateTeacherTimetable($teacherId,$schoolId,$dayNumber);
                    }break;
                }
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of timetables";
                $response['error'] = true;
            }else{
                $response['list_of_timetables'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of timetables";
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

/// list of day timetable Template
$app->post('/api/timetable/listOfDayTimetable', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];
    $dayNumber = $request->getParsedBody()['day_number'];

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
        ". type - ".$type.". class_div_id - ".$schoolDivId.". teacher_id - ".$teacherId.". day_number - ".$dayNumber.
        ". school_id - ".$schoolId.". school_class_id - ".$schoolClassId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDayTimetable";
    $apiParent = "timetable";

    $timetable = new timetable();
    $subscription = new subscription();
    $user = new user();
    $student = new student();
    $start = microtime(true);

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch(strtolower($userAccountType)) {
            case "student": {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
            }
                break;

            case "guardian": {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
            }
                break;

            case "teacher": {
                $result = $timetable->dayTeacherTimetable($dayNumber,$userAccountId,$schoolId);
            }
                break;

            case "staff": {
                switch (strtolower($type)) {
                    case "class": {
                        $result = $timetable->dayClassTimetable($dayNumber,$schoolClassId,$schoolId);
                    }break;

                    case "division": {
                        $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
                    }break;

                    case "teacher": {
                        $result = $timetable->dayTeacherTimetable($dayNumber,$teacherId,$schoolId);
                    }break;

                    default: {
                        $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
                    }break;
                }
            }
                break;

            case "principal": {
                switch (strtolower($type)) {
                    case "class": {
                        $result = $timetable->dayClassTimetable($dayNumber,$schoolClassId,$schoolId);
                    }break;

                    case "division": {
                        $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
                    }break;

                    case "teacher": {
                        $result = $timetable->dayTeacherTimetable($dayNumber,$teacherId,$schoolId);
                    }break;

                    default: {
                        $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
                    }break;
                }
            }
                break;

            case "schooladmin": {
                switch (strtolower($type)) {
                    case "class": {
                        $result = $timetable->dayClassTimetable($dayNumber,$schoolClassId,$schoolId);
                    }break;

                    case "division": {
                        $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
                    }break;

                    case "teacher": {
                        $result = $timetable->dayTeacherTimetable($dayNumber,$teacherId,$schoolId);
                    }break;

                    default: {
                        $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
                    }break;
                }
            }break;

            default: {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $result = $timetable->dayDivisionTimetable($dayNumber,$schoolDivId,$schoolId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of day's timetable";
                $response['error'] = true;
            }else{
                $response['list_of_day_timetable'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of day's timetable";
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

/// Individual timetable template
$app->post('/api/timetable/getIndividualTimetableTemplate', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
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
    $timetableTemplateId = $request->getParsedBody()['timetable_template_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "getIndividualTimetableTemplate";
    $apiParent = "timetable";

    $timetable = new timetable();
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

        $result = $timetable->getIndividualTimetableTemplate($timetableTemplateId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not get individual timetable template";
                $response['error'] = true;
            }else{
                $response['individual_timetable_template'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not get individual timetable template";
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

/// Individual timetable daily
$app->post('/api/timetable/getIndividualTimetableDaily', function ($request) {

    require_once(dirname(__FILE__)."/../tools/timetable.php");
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
    $timetableDailyId = $request->getParsedBody()['timetable_daily_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "getIndividualTimetableDaily";
    $apiParent = "timetable";

    $timetable = new timetable();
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

        $result = $timetable->getIndividualTimetableDaily($timetableDailyId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not get individual timetable daily";
                $response['error'] = true;
            }else{
                $response['individual_timetable_daily'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not get individual timetable daily";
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