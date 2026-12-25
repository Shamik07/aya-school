<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create Update Teacher
$app->post('/api/teacher/createUpdateTeacherEmployeeMedicalInformation', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $teacherId = $request->getParsedBody()['teacher_id'];

    $teacherHasImage = $request->getParsedBody()['teacher_has_image'];
    $teacherImageLink = $request->getParsedBody()['teacher_image_link'];
    $teacherFirstName = $request->getParsedBody()['teacher_first_name'];
    $teacherMiddleName = $request->getParsedBody()['teacher_middle_name'];
    $teacherLastName = $request->getParsedBody()['teacher_last_name'];
    $teacherAbb = $request->getParsedBody()['teacher_abb'];
    $dateOfBirth = $request->getParsedBody()['date_of_birth'];
    $teacherEmailAddress = $request->getParsedBody()['teacher_email_address'];
    $teacherPhoneNumber = $request->getParsedBody()['teacher_phone_number'];
    $teacherLocalAddress = $request->getParsedBody()['teacher_local_address'];
    $teacherReceiveSmsNotification = $request->getParsedBody()['teacher_receive_sms_notification'];
    $teacherActivateApp = $request->getParsedBody()['teacher_activate_app'];
    $canUploadVideos = $request->getParsedBody()['can_upload_videos'];
    $isDeleted = $request->getParsedBody()['is_deleted'];

    $isPublic = $request->getParsedBody()['is_public'];
    $teacherJobTitle = $request->getParsedBody()['teacher_job_title'];
    $teacherQualification = $request->getParsedBody()['teacher_qualification'];
    $teacherBio = $request->getParsedBody()['teacher_bio'];
    $teacherSince = $request->getParsedBody()['teacher_since'];

    $medicalInformationIsUploaded = $request->getParsedBody()['medical_information_is_uploaded'];
    $familyDoctorName = $request->getParsedBody()['family_doctor_name'];
    $familyDoctorPhoneNumber = $request->getParsedBody()['family_doctor_phone_number'];
    $bloodGroup = $request->getParsedBody()['blood_group'];
    $allergies = $request->getParsedBody()['allergies'];
    $specialNeeds = $request->getParsedBody()['special_needs'];
    $emergencyContactName = $request->getParsedBody()['emergency_contact_name'];
    $emergencyContactNumber = $request->getParsedBody()['emergency_contact_number'];

    $employeeRegId = $request->getParsedBody()['employee_reg_id'];
    $shiftStartTime = $request->getParsedBody()['shift_start_time'];
    $shiftEndTime = $request->getParsedBody()['shift_end_time'];
    $numberOfWorkingHours = $request->getParsedBody()['number_of_working_hours'];
    $enableAutoAttendance = $request->getParsedBody()['enable_auto_attendance'];
    $hasHourlyAttendance = $request->getParsedBody()['has_hourly_attendance'];
    $hasPerformanceReviews = $request->getParsedBody()['has_performance_reviews'];
    $employeeSex = $request->getParsedBody()['employee_sex'];

    $hasSupervisor = $request->getParsedBody()['has_supervisor'];
    $supervisorEmployeeId = $request->getParsedBody()['supervisor_employee_id'];
    $skypeId = $request->getParsedBody()['skype_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". type - " . $type .
        ". school_id - " . $schoolId . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateTeacherEmployeeMedicalInformation";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($type, 'create') == 0) {
            /// Create
            $result = $teacher->createTeacherEmployeeMedicalInformation($schoolId, $teacherHasImage, $teacherImageLink,
                $teacherFirstName, $teacherMiddleName, $teacherLastName,
                $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                $teacherReceiveSmsNotification, $teacherActivateApp,
                $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                $userPrimeId, $userAccountId, $userSubAccountType,$canUploadVideos,$skypeId);
        } else {
            /// Edit
            $result = $teacher->updateTeacherEmployeeMedicalInformation($teacherId, $teacherHasImage, $teacherImageLink,
                $teacherFirstName, $teacherMiddleName, $teacherLastName,
                $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                $teacherReceiveSmsNotification, $teacherActivateApp, $isDeleted,
                $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                $userPrimeId, $userAccountId, $userSubAccountType,$canUploadVideos,$skypeId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not create or update teacher";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not create or update teacher";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create or update teacher";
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

$app->post('/api/teacher/getIndividualTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $teacherId = $request->getParsedBody()['teacher_id'];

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
    $apiName = "getIndividualTeacher";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->getIndividualTeacher($teacherId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not get individual teacher";
                $response['error'] = true;
            } else {
                $response['individual_teacher'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not get individual teacher";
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

/// List of Teachers
$app->post('/api/teacher/listOfTeachers', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];

    if (isset($request->getParsedBody()['select_id'])) {
        $selectId = $request->getParsedBody()['select_id'];
    }


    if (isset($request->getParsedBody()['subject_id'])) {
        $subjectId = $request->getParsedBody()['subject_id'];
    }

    if (isset($request->getParsedBody()['school_class_id'])) {
        $schoolClassId = $request->getParsedBody()['school_class_id'];
    }

    if (isset($request->getParsedBody()['school_div_id'])) {
        $schoolDivId = $request->getParsedBody()['school_div_id'];
    }

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTeachers";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);
    $isDeleted = 0;

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch ($userAccountType) {
            case "student":
            case "teacher":
            case "staff":
            case "principal":
            case "trustee":
            case "schooladmin":
            case "guardian": {
                switch ($type) {
                    case "all": {
                        $result = $teacher->listOfAllTeachers($isDeleted);
                    }
                        break;

                    case "subject": {
                        $result = $teacher->listOfSubjectTeachers($isDeleted, $subjectId, $schoolId);
                    }
                        break;

                    case "school": {
                        $result = $teacher->listOfSchoolTeachers($isDeleted, $schoolId);
                    }
                        break;

                    case "schoolclass": {
                        $result = $teacher->listOfSchoolClassTeachers($isDeleted, $schoolClassId);
                    }
                        break;

                    case "schooldivision": {
                        $result = $teacher->listOfSchoolDivisionTeachers($isDeleted, $schoolDivId);
                    }
                        break;

                    default: {
                        $result = $teacher->listOfSubjectTeachers($isDeleted, $subjectId, $schoolId);
                    }
                        break;
                }
            }
                break;

            case "main": {
                switch ($type) {
                    case "all": {
                        $result = $teacher->listOfAllTeachers($isDeleted);
                    }
                        break;

                    case "subject": {
                        $result = $teacher->listOfSubjectTeachers($isDeleted, $subjectId, $schoolId);
                    }
                        break;

                    case "school": {
                        $result = $teacher->listOfSchoolTeachers($isDeleted, $selectId);
                    }
                        break;

                    case "schoolclass": {
                        $result = $teacher->listOfSchoolClassTeachers($isDeleted, $schoolClassId);
                    }
                        break;

                    case "schooldivision": {
                        $result = $teacher->listOfSchoolDivisionTeachers($isDeleted, $schoolDivId);
                    }
                        break;

                    default: {
                        $result = $teacher->listOfSubjectTeachers($isDeleted, $subjectId, $schoolId);
                    }
                        break;
                }
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Teachers list is empty";
                $response['error'] = true;
            } else {
                $response['school_teachers'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Teachers list is empty";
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

/// List of deleted Teachers
$app->post('/api/teacher/listOfDeletedTeachers', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedTeachers";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);
    $isDeleted = 1;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch ($type) {
            case "all": {
                $result = $teacher->listOfAllTeachers($isDeleted);
            }
                break;

            case "subject": {
                $result = $teacher->listOfSubjectTeachers($isDeleted, $subjectId, $schoolId);
            }
                break;

            case "school": {
                $result = $teacher->listOfSchoolTeachers($isDeleted, $schoolId);
            }
                break;

            case "schoolclass": {
                $result = $teacher->listOfSchoolClassTeachers($isDeleted, $schoolClassId);
            }
                break;

            case "schooldivision": {
                $result = $teacher->listOfSchoolDivisionTeachers($isDeleted, $schoolDivId);
            }
                break;

            default: {
                $result = $teacher->listOfSubjectTeachers($isDeleted, $subjectId, $schoolId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Teachers list is empty";
                $response['error'] = true;
            } else {
                $response['list_of_teachers'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Deleted teachers list is empty";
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

$app->post('/api/teacher/addRemoveSubjectTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $subjectId = $request->getParsedBody()['subject_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". teacher_id - " . $teacherId . ". subject_id - " . $subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "addRemoveSubjectTeacher";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->addRemoveSubjectTeacher($subjectId, $teacherId, $schoolId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['response'] = $result;
                    $response['error_message'] = "Could not make the changes";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not make the changes";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not make the changes";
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

$app->post('/api/teacher/addRemoveSchoolDivSubjectTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];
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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". school_div_id - " . $schoolDivId . ". teacher_id - " . $teacherId . ". subject_id - " . $subjectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "addRemoveSchoolDivSubjectTeacher";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        if (strcasecmp($type, 'create') == 0) {
            $result = $teacher->addSchoolDivSubjectTeacher($schoolDivId, $subjectId, $teacherId, $schoolId);
        } else {
            $result = $teacher->addRemoveSchoolDivSubjectTeacher($schoolDivId, $subjectId, $teacherId, $schoolId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['response'] = $result;
                    $response['error_message'] = "Could not make the changes";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not make the changes";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not make the changes";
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

$app->post('/api/teacher/addRemoveSchoolClassTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $teacherId = $request->getParsedBody()['teacher_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType
        . ". school_div_id - " . $schoolClassId . ". teacher_id - " . $teacherId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "addRemoveSchoolClassTeacher";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->addRemoveSchoolClassTeacher($schoolClassId, $teacherId, $schoolId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['response'] = $result;
                    $response['error_message'] = "Could not make the changes";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not make the changes";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not make the changes";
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

$app->post('/api/teacher/myClass', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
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

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " .
        $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " .
        $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "myClass";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->myClass($userAccountId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find you class";
                $response['error'] = true;
            } else {
                $response['class'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find you class";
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

$app->post('/api/teacher/selectTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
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

    $selectId = $request->getParsedBody()['select_id'];
    $type = $request->getParsedBody()['type'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "selectTeacher";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch ($type) {
            case "all": {
                $result = $teacher->selectAllTeachers();
            }
                break;

            case "school": {
                $result = $teacher->selectSchoolTeachers($selectId);
            }
                break;

            case "class": {
                $result = $teacher->selectClassTeachers($selectId);
            }
                break;

            case "division": {
                $result = $teacher->selectDivisionTeachers($selectId);
            }
                break;

            case "classTeachers": {
                $result = $teacher->selectSchoolClassTeachers($selectId);
            }
                break;

            case "subject": {
                $result = $teacher->selectSubjectTeachers($selectId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of teachers";
                $response['error'] = true;
            } else {
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of teachers";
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

$app->post('/api/teacher/listOfTeacherSubjects', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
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

    $teacherId = $request->getParsedBody()['teacher_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTeacherSubjects";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->listOfTeacherSubjects($teacherId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of teacher's subjects";
                $response['error'] = true;
            } else {
                $response['teacher_subjects'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of teacher's subjects";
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

$app->post('/api/teacher/listOfTeacherSchoolDivSubjects', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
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

    $teacherId = $request->getParsedBody()['teacher_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTeacherSchoolDivSubjects";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->listOfTeacherSchoolDivSubjects($teacherId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of teacher's division subjects";
                $response['error'] = true;
            } else {
                $response['teacher_division_subjects'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of teacher's division subjects";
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

$app->post('/api/teacher/listOfTeacherClasses', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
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

    $teacherId = $request->getParsedBody()['teacher_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTeacherClasses";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->listOfTeacherClasses($teacherId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of teacher's classes";
                $response['error'] = true;
            } else {
                $response['teacher_classes'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of teacher's classes";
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

$app->post('/api/teacher/timetableAndAttendanceTeacher', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/teacher.php");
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

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " .
        $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " .
        $userSubAccountType;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "timetableAndAttendanceTeacher";
    $apiParent = "teacher";

    $teacher = new teacher();
    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if ($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $teacher->timetableAndAttendanceTeacher($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find timetable and attendance";
                $response['error'] = true;
            } else {
                $response['t_and_a'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find timetable and attendance";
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

