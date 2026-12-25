<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

$app->post('/api/school/createUpdateGuestSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $abb = $request->getParsedBody()['abb'];
    $address = $request->getParsedBody()['address'];
    $phone = $request->getParsedBody()['phone'];
    $website = $request->getParsedBody()['website'];
    $principle = $request->getParsedBody()['principle'];
    $vicePrinciple = $request->getParsedBody()['vice_principle'];
    $lat = $request->getParsedBody()['lat'];
    $lan = $request->getParsedBody()['lan'];
    $latX1 = $request->getParsedBody()['lat_x1'];
    $latX2 = $request->getParsedBody()['lat_x2'];
    $latX3 = $request->getParsedBody()['lat_x3'];
    $latX4 = $request->getParsedBody()['lat_x4'];
    $lanX1 = $request->getParsedBody()['lan_x1'];
    $lanX2 = $request->getParsedBody()['lan_x2'];
    $lanX3 = $request->getParsedBody()['lan_x3'];
    $lanX4 = $request->getParsedBody()['lan_x4'];
    $hasImage = $request->getParsedBody()['has_image'];
    $imageLink = $request->getParsedBody()['image_link'];
    $isCoaching = $request->getParsedBody()['is_coaching'];
    $schoolIsPrime = $request->getParsedBody()['school_is_prime'];
    $streamId = $request->getParsedBody()['stream_id'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchool";

    $school = new school();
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
            $result = $school->createGuestSchool($title, $description, $abb, $address, $phone, $website,
                $lat, $lan, $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3, $lanX4, $hasImage,
                $imageLink, $isCoaching, $schoolIsPrime, $streamId, $principle, $vicePrinciple,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchool($isDeleted, $guestSchoolId, $title, $description, $abb,
                $address, $phone, $website, $lat, $lan, $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2,
                $lanX3, $lanX4, $hasImage, $imageLink, $isCoaching, $schoolIsPrime, $streamId, $principle,
                $vicePrinciple, $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school could not be created or updated";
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

$app->post('/api/school/createUpdatePrimeSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $schoolDoctorName = $request->getParsedBody()['school_doctor_name'];
    $schoolDoctorPhoneNumber = $request->getParsedBody()['school_doctor_phone_number'];
    $exStudentProofTitle = $request->getParsedBody()['ex_student_proof_title'];
    $exStudentProofDescription = $request->getParsedBody()['ex_student_proof_description'];
    $workingHoursStartTime = $request->getParsedBody()['working_hours_start_time'];
    $workingHoursEndTime = $request->getParsedBody()['working_hours_end_time'];
    $numberOfWorkingHours = $request->getParsedBody()['number_of_working_hours'];
    $hasEmployeeChatRoom = $request->getParsedBody()['has_employee_chat_room'];
    $employeeChatRoom = $request->getParsedBody()['employee_chat_room'];
    $hasExStudentChatRoom = $request->getParsedBody()['has_ex_student_chat_room'];
    $exStudentChatRoom = $request->getParsedBody()['ex_student_chat_room'];
    $hasStaffChatRoom = $request->getParsedBody()['has_staff_chat_room'];
    $staffChatRoom = $request->getParsedBody()['staff_chat_room'];
    $hasTeacherChatRoom = $request->getParsedBody()['has_teacher_chat_room'];
    $teacherChatRoom = $request->getParsedBody()['teacher_chat_room'];
    $firebaseFirstMessageEmployeeChatId = $request->getParsedBody()['employee_first_message_id'];
    $firebaseFirstMessageExStudentChatId = $request->getParsedBody()['ex_student_first_message_id'];
    $firebaseFirstMessageStaffChatId = $request->getParsedBody()['staff_first_message_id'];
    $firebaseFirstMessageTeacherChatId = $request->getParsedBody()['teacher_first_message_id'];

    $hasAlumniManagement = $request->getParsedBody()['has_alumni_management'];
    $hasEmployeePerformanceReviews = $request->getParsedBody()['has_employee_performance_reviews'];
    $employeeReviewShow = $request->getParsedBody()['employee_review_show'];
    $employeeReviewShowScores = $request->getParsedBody()['employee_review_show_score'];
    $employeeReviewInterval = $request->getParsedBody()['employee_review_interval'];
    $hasSchoolBusService = $request->getParsedBody()['has_school_bus_Service'];
    $autoConfirmEmployeeLocationAttendance = $request->getParsedBody()['auto_confirm_employee_location_attendance'];
    $autoConfirmStudentLocationAttendance = $request->getParsedBody()['auto_confirm_student_location_attendance'];
    $referenceContactName = $request->getParsedBody()['reference_contact_name'];
    $referenceContactPhoneNumber = $request->getParsedBody()['reference_contact_phone_number'];
    $referenceContactEmail = $request->getParsedBody()['reference_contact_email'];
    $trackEmployeeLocationDuringWorkingHours = $request->getParsedBody()['track_employee_location_during_working_hours'];
    $address = $request->getParsedBody()['address'];
    $website = $request->getParsedBody()['website'];
    $phone = $request->getParsedBody()['phone'];
    $principle = $request->getParsedBody()['principal'];
    $vicePrinciple = $request->getParsedBody()['vice_principal'];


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
    $apiParent = "school";
    $apiName = "createUpdatePrimeSchool";

    $school = new school();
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
            $result = $school->createPrimeSchool($guestSchoolId, $schoolDoctorName, $schoolDoctorPhoneNumber,
                $employeeChatRoom, $teacherChatRoom, $exStudentChatRoom, $exStudentProofTitle, $exStudentProofDescription,
                $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $staffChatRoom, $hasTeacherChatRoom,
                $firebaseFirstMessageEmployeeChatId, $firebaseFirstMessageExStudentChatId, $firebaseFirstMessageStaffChatId,
                $firebaseFirstMessageTeacherChatId);
        } else {
            /// Edit
            $result = $school->updateSchool($schoolId, $schoolDoctorName, $schoolDoctorPhoneNumber,
                $exStudentProofTitle, $exStudentProofDescription,
                $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $hasTeacherChatRoom,
                $hasAlumniManagement, $employeeReviewShow, $employeeReviewShowScores,
                $employeeReviewInterval, $hasSchoolBusService, $autoConfirmEmployeeLocationAttendance,
                $autoConfirmStudentLocationAttendance, $referenceContactName, $referenceContactPhoneNumber,
                $referenceContactEmail, $trackEmployeeLocationDuringWorkingHours, $address,
                $website, $phone, $principle, $vicePrinciple, $hasEmployeePerformanceReviews);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "School details could not be created or updated";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "School details could not be created or updated";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "School details could not be created or updated";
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

// List of schools for map and list
$app->post('/api/school/listOfSchools', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");
    require_once(dirname(__FILE__) . "/../tools/vacancy.php");

    $type = $request->getParsedBody()['type'];
    $userLat = $request->getParsedBody()['user_lat'];
    $userLan = $request->getParsedBody()['user_lan'];
    $streamId = $request->getParsedBody()['stream_id'];
    $courseId = $request->getParsedBody()['course_id'];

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
    $apiParent = "school";
    $apiName = "listOfSchools";

    $school = new school();
    $vacancy = new vacancy();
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
            case "all": {
                $result = $school->listOfAllSchools($isDeleted);
            }
                break;

            case "stream": {
                $result = $school->listOfStreamSchools($streamId);
            }
                break;

            case "course": {
                $result = $school->listOfCourseSchools($courseId);
            }
                break;

            case "all_nearest": {
                $result = $school->listOfAllNearestSchools($userLat, $userLan);
            }
                break;

            case "stream_nearest": {
                $result = $school->listOfStreamNearestSchools($userLat, $userLan, $streamId);
            }
                break;

            case "course_nearest": {
                $result = $school->listOfCourseNearestSchools($userLat, $userLan, $courseId);
            }
                break;

            case "map_all_nearest": {
                $result = $school->listOfMapAllNearestSchools($userLat, $userLan);
            }
                break;

            case "map_stream_nearest": {
                $result = $school->listOfMapStreamNearestSchools($userLat, $userLan, $streamId);
            }
                break;

            case "map_course_nearest": {
                $result = $school->listOfMapCourseNearestSchools($userLat, $userLan, $courseId);
            }
                break;

            case "vacancy_map_all_nearest": {
                $result = $vacancy->listOfMapAllNearestVacancies($userId, $userLat, $userLan);
            }
                break;

            case "vacancy_map_stream_nearest": {
                $result = $vacancy->listOfMapStreamNearestVacancies($userId, $userLat, $userLan, $streamId);
            }
                break;

            case "vacancy_map_course_nearest": {
                $result = $vacancy->listOfMapCourseNearestVacancies($userId, $userLat, $userLan, $courseId);
            }
                break;

            case "vacancy_map_my_subjects_nearest": {
                $result = $vacancy->listOfMapMySubjectsNearestVacancies($userId, $userLat, $userLan);
            }
                break;

            case "google_nearest": {
                $result = $school->listOfGoogleNearestSchools($userLat, $userLan);
            }break;

            default: {
                $result = $school->listOfAllSchools($isDeleted);
            }
                break;
        }

        if (isset($result)) {
            $response['list_of_schools'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find list of schools";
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

// get individual guest school
$app->post('/api/school/getIndividualGuestSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType .
        ". guest_school_id - " . $guestSchoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "getIndividualGuestSchool";

    $subscription = new subscription();
    $school = new school();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $school->getIndividualGuestSchool($guestSchoolId);

        if (isset($result)) {
            $response['individual_guest_school'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find details of guest school";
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

// get individual guest school
$app->post('/api/school/getIndividualPrimeSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $primeSchoolId = $request->getParsedBody()['prime_school_id'];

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
        ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "getIndividualPrimeSchool";

    $subscription = new subscription();
    $school = new school();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $school->getIndividualPrimeSchool($primeSchoolId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find details of prime school";
                $response['error'] = true;
            }else{
                $response['individual_prime_school'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find details of prime school";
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

$app->post('/api/school/createUpdateGuestSchoolFounder', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestFounderId = $request->getParsedBody()['guest_founder_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $name = $request->getParsedBody()['name'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $founderMessage = $request->getParsedBody()['founder_message'];
    $image = $request->getParsedBody()['image'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolFounder";

    $school = new school();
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
            $result = $school->createGuestSchoolFounder($guestSchoolId, $name, $title, $description,
                $founderMessage, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolFounder($isDeleted, $guestFounderId,
                $name, $title, $description, $founderMessage, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school founder could not be created or updated";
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

// Founders of school
$app->post('/api/school/foundersOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $apiParent = "school";
    $apiName = "foundersOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolFounders($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolFounders($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['founders'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school founder could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolPrincipal', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestPrincipalId = $request->getParsedBody()['guest_principal_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $name = $request->getParsedBody()['name'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $principalMessage = $request->getParsedBody()['principal_message'];
    $image = $request->getParsedBody()['image'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolPrincipal";

    $school = new school();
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
            $result = $school->createGuestSchoolPrincipal($guestSchoolId,
                $name, $title, $description, $principalMessage, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolPrincipal($isDeleted, $guestPrincipalId,
                $name, $title, $description, $principalMessage, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school principal could not be created or updated";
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

// Principal of school
$app->post('/api/school/principalsOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "principalsOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolPrincipals($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolPrincipals($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['principals'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school founder could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestTeacherId = $request->getParsedBody()['guest_teacher_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $name = $request->getParsedBody()['name'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $image = $request->getParsedBody()['image'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolTeacher";

    $school = new school();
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
            $result = $school->createGuestSchoolTeacher($guestSchoolId, $name, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolTeacher($isDeleted, $guestTeacherId, $name, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school teacher could not be created or updated";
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

// Teachers of school
$app->post('/api/school/teachersOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "teachersOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolTeachers($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolTeachers($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['teachers'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school teachers could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolStaff', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestStaffId = $request->getParsedBody()['guest_staff_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $name = $request->getParsedBody()['name'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $image = $request->getParsedBody()['image'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolStaff";

    $subscription = new subscription();
    $school = new school();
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
            $result = $school->createGuestSchoolStaff($guestSchoolId, $name, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolStaff($isDeleted, $guestStaffId, $name, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school staff could not be created or updated";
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

// Details of staff
$app->post('/api/school/staffOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "staffOfSchool";

    $subscription = new subscription();
    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolStaff($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolStaff($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['staff'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school staff could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolAlumni', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestAlumniId = $request->getParsedBody()['guest_alumni_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $name = $request->getParsedBody()['name'];
    $occupation = $request->getParsedBody()['occupation'];
    $batch = $request->getParsedBody()['batch'];
    $description = $request->getParsedBody()['description'];
    $priority = $request->getParsedBody()['priority'];
    $image = $request->getParsedBody()['image'];
    $isActiveExStudent = $request->getParsedBody()['is_active_ex_student'];
    $exStudentId = $request->getParsedBody()['ex_student_id'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolAlumni";

    $subscription = new subscription();
    $school = new school();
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
            $result = $school->createGuestSchoolAlumni($guestSchoolId, $name, $occupation, $batch, $description, $priority, $isActiveExStudent,
                $exStudentId, $image, $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolAlumni($isDeleted, $guestAlumniId, $name, $occupation, $batch, $description, $priority, $isActiveExStudent,
                $exStudentId, $image, $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school alumni could not be created or updated";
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

// Details of alumni
$app->post('/api/school/alumniOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "alumniOfSchool";

    $subscription = new subscription();
    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolAlumni($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolAlumni($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['alumni'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school alumni could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolCourse', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $courseOfferedId = $request->getParsedBody()['course_offered_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $courseId = $request->getParsedBody()['course_id'];
    $courseCost = $request->getParsedBody()['course_cost']; // rough cost

    $userId = $request->getParsedBody()['user_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolCourse";

    $subscription = new subscription();
    $school = new school();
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

        if (strcasecmp($type, 'create') == 0) {
            /// Create

            if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            }

            $result = $school->createGuestSchoolCourse($guestSchoolId, $courseId, $courseCost,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolCourse($isDeleted, $courseOfferedId,
                $courseCost, $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school course could not be created or updated";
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

$app->post('/api/school/getIndividualGuestSchoolCourse', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $courseOfferedId = $request->getParsedBody()['course_offered_id'];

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
    $apiParent = "school";
    $apiName = "getIndividualGuestSchoolCourse";

    $school = new school();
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

        $result = $school->getIndividualGuestSchoolCourse($courseOfferedId);

        if (isset($result)) {
            $response['individual_guest_school_course'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find individual guest school course";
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

// Details of courses
$app->post('/api/school/courseAndFeesOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "courseAndFeesOfSchool";

    $subscription = new subscription();
    $school = new school();
    $user = new user();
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

        if (strcasecmp($type, 'all') == 0) {
            /// all
            $result = $school->listOfAllSchoolCoursesAndFees($isDeleted);
        } else {
            if (strcasecmp($userAccountType, 'main') == 0) {
                /// school
                if(strcasecmp($type, 'courses_offered') == 0){
                    $result = $school->listOfSpecificSchoolCoursesOffered($guestSchoolId, $isDeleted);
                }else{
                    $result = $school->listOfSpecificSchoolCoursesAndFees($guestSchoolId, $isDeleted);
                }
            }else if(strcasecmp($userAccountType, 'guest') == 0){
                /// school
                $result = $school->listOfSpecificSchoolCoursesAndFees($guestSchoolId, $isDeleted);
            } else{
                /// school
                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                if(strcasecmp($type, 'courses_offered') == 0){
                    $result = $school->listOfSpecificSchoolCoursesOffered($guestSchoolId, $isDeleted);
                }else{
                    $result = $school->listOfSpecificSchoolCoursesAndFees($guestSchoolId, $isDeleted);
                }
            }
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "List of Guest school courses could not be found";
                $response['error'] = true;
            }else{
                $response['courses_fees'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "List of Guest school courses could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolContact', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $guestContactId = $request->getParsedBody()['guest_contact_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $name = $request->getParsedBody()['name'];
    $description = $request->getParsedBody()['description'];
    $contactType = $request->getParsedBody()['contact_type'];
    $isDeleted = $request->getParsedBody()['is_deleted'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolContact";

    $school = new school();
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
            $result = $school->createGuestSchoolContact($guestSchoolId, $name, $description,
                $contactType, $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolContact($isDeleted, $guestContactId, $name,
                $description, $contactType, $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Guest school contact could not be created or updated";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Guest school contact could not be created or updated";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Guest school contact could not be created or updated";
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

// Contacts of school
$app->post('/api/school/contactsOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "contactsOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolContacts($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolContacts($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['contacts'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school contacts could not be found";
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

// Location of school
$app->post('/api/school/locationOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "locationOfSchool";

    $school = new school();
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

        $guestSchoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
        $guestSchoolLon = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
        $guestSchoolAddress = $school->getAddressFromGuestSchoolId($guestSchoolId);
        $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);

        $result = array(
            '1' => $guestSchoolLat,
            '2' => $guestSchoolLon,
            '3' => $guestSchoolTitle,
            '4' => $guestSchoolAddress
        );

        if (isset($result)) {
            $response['location'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could'nt find guest school location";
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

$app->post('/api/school/createUpdateGuestSchoolReview', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestReviewId = $request->getParsedBody()['guest_review_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $stars = $request->getParsedBody()['stars'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolReview";

    $school = new school();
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
            if ($isPrime) {
                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                $result = $school->createGuestSchoolReview($guestSchoolId, $stars, $title, $description,
                    $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $result = $school->createGuestSchoolReview($guestSchoolId, $stars, $title, $description,
                    $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
            }

        } else {
            $result = $school->updateGuestSchoolReview($guestReviewId, $stars, $title, $description,
                $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school review could not be created or updated";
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

$app->post('/api/school/getIndividualGuestSchoolReview', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $guestReviewId = $request->getParsedBody()['guest_review_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "getIndividualGuestSchoolReview";

    $school = new school();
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

        $result = $school->getIndividualGuestSchoolReview($guestReviewId);

        if (isset($result)) {
            $response['individual_review'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not get individual guest school review";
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

$app->post('/api/school/deleteGuestSchoolReview', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestReviewId = $request->getParsedBody()['guest_review_id'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolReview";

    $school = new school();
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

        $result = $school->deleteGuestSchoolReview($guestReviewId, $userId, $isPrime, $userPrimeId,
            $userAccountId, $userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school review could not be deleted";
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

$app->post('/api/school/canLeaveGuestSchoolReview', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolReview";

    $school = new school();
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

        $result = $school->canLeaveGuestSchoolReview($guestSchoolId, $userId, $isPrime, $userPrimeId,
            $userAccountId, $userSubAccountType);

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Error";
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

// Reviews of school
$app->post('/api/school/reviewsOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "reviewsOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolReviews($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolReviews($guestSchoolId, $isDeleted, $schoolId, $isPrime,
                $userId, $userPrimeId, $userAccountId,
                $userSubAccountType);
        }

        if (isset($result)) {
            $response['reviews'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school reviews could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolGallery', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestSchoolGalleryId = $request->getParsedBody()['guest_school_gallery_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $image = $request->getParsedBody()['image'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolGallery";

    $school = new school();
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
            $result = $school->createGuestSchoolGallery($guestSchoolId, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolGallery($isDeleted, $guestSchoolGalleryId, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school gallery could not be created or updated";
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

// Gallery of school
$app->post('/api/school/galleryOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "galleryOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolGallery($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolGallery($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['gallery'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school gallery could not be found";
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

$app->post('/api/school/createUpdateGuestSchoolHome', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $isDeleted = $request->getParsedBody()['is_deleted'];
    $type = $request->getParsedBody()['type'];
    $guestHomeId = $request->getParsedBody()['guest_home_id'];
    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $image = $request->getParsedBody()['image'];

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
    $apiParent = "school";
    $apiName = "createUpdateGuestSchoolHome";

    $school = new school();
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
            $result = $school->createGuestSchoolHome($guestSchoolId, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $school->updateGuestSchoolHome($isDeleted, $guestHomeId, $title, $description, $image,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            $response['response'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Guest school home could not be created or updated";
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

// Home of school
$app->post('/api/school/homeOfSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolId = $request->getParsedBody()['guest_school_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "homeOfSchool";

    $school = new school();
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

        if (strcasecmp($type, 'all') == 0) {
            /// Create
            $result = $school->listOfAllGuestSchoolHome($isDeleted);
        } else {
            /// Edit
            $result = $school->listOfSchoolGuestSchoolHome($guestSchoolId, $isDeleted);
        }

        if (isset($result)) {
            $response['home'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "List of Guest school home could not be found";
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

$app->post('/api/school/manageSchoolsListOfGuestSchools', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $apiParent = "school";
    $apiName = "manageSchoolsListOfGuestSchools";

    $school = new school();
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

        $result = $school->manageSchoolsListOfGuestSchools($isDeleted);

        if (isset($result)) {
            $response['manage_schools_guest_schools'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find list of guest schools";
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

$app->post('/api/school/manageSchoolsListOfPrimeSchools', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $apiParent = "school";
    $apiName = "manageSchoolsListOfPrimeSchools";

    $school = new school();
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

        $result = $school->manageSchoolsListOfPrimeSchools($isDeleted);

        if (isset($result)) {
            $response['manage_schools_prime_schools'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find list of prime schools";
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

$app->post('/api/school/bulkUploadGuestSchoolList', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];
    $files = $request->getUploadedFiles();

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "bulkUploadGuestSchoolList";

    $school = new school();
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

        if (strcasecmp($userAccountType, 'main') == 0) {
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

                        $result = $school->bulkUploadGuestSchoolList($csvFile, $userPrimeId, $userAccountId,
                            $userSubAccountType, $schoolId);

                        //close opened csv file
                        fclose($csvFile);

                        if (isset($result)) {
                            $response['response'] = $result;
                            $response['error_message'] = "None";
                            $response['error'] = false;
                        } else {
                            $response['error_message'] = "Could not upload bulk guest schools";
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

$app->post('/api/school/getIndividualGuestAlumni', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestAlumniId = $request->getParsedBody()['guest_alumni_id'];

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
    $apiParent = "school";
    $apiName = "getIndividualGuestAlumni";

    $school = new school();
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

        $result = $school->getIndividualGuestAlumni($guestAlumniId);

        if (isset($result)) {
            $response['individual_guest_alumni'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find individual guest school alumni";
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

$app->post('/api/school/getIndividualGuestContact', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestContactId = $request->getParsedBody()['guest_contact_id'];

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
    $apiParent = "school";
    $apiName = "getIndividualGuestContact";

    $school = new school();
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

        $result = $school->getIndividualGuestContact($guestContactId);

        if (isset($result)) {
            $response['individual_guest_contact'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find individual guest school contact";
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

$app->post('/api/school/getIndividualGuestSchoolHome', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestHomeId = $request->getParsedBody()['guest_home_id'];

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
    $apiParent = "school";
    $apiName = "getIndividualGuestSchoolHome";

    $school = new school();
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

        $result = $school->getIndividualGuestSchoolHome($guestHomeId);

        if (isset($result)) {
            $response['individual_guest_school_home'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find individual guest school home";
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

$app->post('/api/school/getIndividualGuestSchoolFounder', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestFounderId = $request->getParsedBody()['guest_founder_id'];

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
    $apiParent = "school";
    $apiName = "getIndividualGuestSchoolFounder";

    $school = new school();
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

        $result = $school->getIndividualGuestSchoolFounder($guestFounderId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find individual guest school founder";
                $response['error'] = true;
            } else {
                $response['individual_guest_school_founder'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find individual guest school founder";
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

$app->post('/api/school/getIndividualGuestSchoolImage', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $guestSchoolImageId = $request->getParsedBody()['guest_school_image_id'];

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
    $apiParent = "school";
    $apiName = "getIndividualGuestSchoolImage";

    $school = new school();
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

        $result = $school->getIndividualGuestSchoolGallery($guestSchoolImageId);

        if (isset($result)) {
            $response['individual_guest_school_image'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find individual guest school image";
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

$app->post('/api/school/selectGuestSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "school";
    $apiName = "selectGuestSchool";

    $school = new school();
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

        if (strcasecmp($type, 'non_prime') == 0) {
            $result = $school->selectAllNonPrimeGuestSchools();
        } else {
            $result = $school->selectAllGuestSchools();
        }

        if (isset($result)) {
            $response['select'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find list of guest schools";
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

$app->post('/api/school/selectPrimeSchool', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $apiParent = "school";
    $apiName = "selectPrimeSchool";

    $school = new school();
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

        $result = $school->selectAllPrimeSchools();

        if (isset($result)) {
            $response['select'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find list of prime schools";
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

$app->post('/api/school/selectPrimeSchoolOfferedCourses', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/school.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
    $apiParent = "school";
    $apiName = "selectPrimeSchoolOfferedCourses";

    $school = new school();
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

        $result = $school->selectPrimeSchoolOfferedCourses($selectId);

        if (isset($result)) {
            $response['select'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        } else {
            $response['error_message'] = "Could not find list of courses offered by school";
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