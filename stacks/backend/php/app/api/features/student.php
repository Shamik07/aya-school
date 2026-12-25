<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create Update Student
$app->post('/api/student/createUpdateStudent', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];

    $studentId = $request->getParsedBody()['student_id'];
    $studentUserSubAccountType = $request->getParsedBody()['student_user_sub_account_type'];
    $schoolStudentRegId = $request->getParsedBody()['school_student_reg_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $locationTracking = $request->getParsedBody()['location_tracking'];
    $studentFirstName = $request->getParsedBody()['student_first_name'];
    $studentMiddleName = $request->getParsedBody()['student_middle_name'];
    $studentLastName = $request->getParsedBody()['student_last_name'];
    $studentAbb = $request->getParsedBody()['student_abb'];
    $studentHasImage = $request->getParsedBody()['student_has_image'];
    $studentImageLink = $request->getParsedBody()['student_image_link'];
    $studentSex = $request->getParsedBody()['student_sex'];
    $isJunior = $request->getParsedBody()['is_junior'];
    $studentEmailAddress = $request->getParsedBody()['student_email_address'];
    $studentPhoneNumber = $request->getParsedBody()['student_phone_number'];
    $studentLocalAddress = $request->getParsedBody()['student_local_address'];
    $studentReceiveSmsNotification = $request->getParsedBody()['student_receive_sms_notification'];
    $studentActivateApp = $request->getParsedBody()['student_activate_app'];
    $dateOfBirth = $request->getParsedBody()['date_of_birth'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $canLeaveFeedback = $request->getParsedBody()['can_leave_feedback'];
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
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateStudent";
    $apiParent = "student";

    $student = new student();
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

        if(strcasecmp($type, 'create') == 0)
        {
            /// Create
            $result = $student->createStudent($studentUserSubAccountType,$schoolStudentRegId,$schoolId,$schoolDivId,
                $schoolClassId,$locationTracking,$studentHasImage,$studentImageLink,$studentAbb,$studentFirstName,
                $studentMiddleName,$studentLastName,$studentSex,$isJunior,$studentEmailAddress,$studentPhoneNumber,$studentLocalAddress,
                $studentReceiveSmsNotification,$studentActivateApp,$dateOfBirth,$canLeaveFeedback,
                $userPrimeId,$userAccountId,$userSubAccountType,$skypeId);
        } else {
            /// Edit
            $result = $student->updateStudent($studentId,$studentUserSubAccountType,$schoolStudentRegId,$schoolDivId,
                $schoolClassId,$locationTracking,$studentHasImage,$studentImageLink,$studentAbb,$studentFirstName,
                $studentMiddleName,$studentLastName,$studentSex,$isJunior,$studentEmailAddress,$studentPhoneNumber,$studentLocalAddress,
                $studentReceiveSmsNotification,$studentActivateApp,$dateOfBirth,$isDeleted,$canLeaveFeedback,
                $userPrimeId,$userAccountId,$userSubAccountType,$skypeId);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not create student";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create student";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create student";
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

/// Create Update Student Guardians Medical Information
$app->post('/api/student/createUpdateStudentGuardianMedicalInformation', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];

    $studentId = $request->getParsedBody()['student_id'];
    $studentUserSubAccountType = $request->getParsedBody()['student_user_sub_account_type'];
    $schoolStudentRegId = $request->getParsedBody()['school_student_reg_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $locationTracking = $request->getParsedBody()['location_tracking'];
    $studentHasImage = $request->getParsedBody()['student_has_image'];
    $studentImageLink = $request->getParsedBody()['student_image_link'];
    $studentAbb = $request->getParsedBody()['student_abb'];
    $studentFirstName = $request->getParsedBody()['student_first_name'];
    $studentMiddleName = $request->getParsedBody()['student_middle_name'];
    $studentLastName = $request->getParsedBody()['student_last_name'];
    $studentSex = $request->getParsedBody()['student_sex'];
    $isJunior = $request->getParsedBody()['is_junior'];
    $studentEmailAddress = $request->getParsedBody()['student_email_address'];
    $studentPhoneNumber = $request->getParsedBody()['student_phone_number'];
    $studentLocalAddress = $request->getParsedBody()['student_local_address'];
    $studentReceiveSmsNotification = $request->getParsedBody()['student_receive_sms_notification'];
    $studentActivateApp = $request->getParsedBody()['student_activate_app'];
    $canLeaveFeedback = $request->getParsedBody()['can_leave_feedback'];
    $skypeId = $request->getParsedBody()['skype_id'];

    $medicalInformationIsUploaded = $request->getParsedBody()['medical_information_is_uploaded'];
    $familyDoctorName = $request->getParsedBody()['family_doctor_name'];
    $familyDoctorPhoneNumber = $request->getParsedBody()['family_doctor_phone_number'];
    $bloodGroup = $request->getParsedBody()['blood_group'];
    $allergies = $request->getParsedBody()['allergies'];
    $specialNeeds = $request->getParsedBody()['special_needs'];
    $dateOfBirth = $request->getParsedBody()['date_of_birth'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    
    $hasGuardianOne = $request->getParsedBody()['has_guardian_one'];
    $hasGuardianTwo = $request->getParsedBody()['has_guardian_two'];
    $hasGuardianThree = $request->getParsedBody()['has_guardian_three'];
    $hasGuardianFour = $request->getParsedBody()['has_guardian_four'];

    $guardianOneSkypeId = $request->getParsedBody()['guardian_one_skype_id'];
    $guardianTwoSkypeId = $request->getParsedBody()['guardian_two_skype_id'];
    $guardianThreeSkypeId = $request->getParsedBody()['guardian_three_skype_id'];
    $guardianFourSkypeId = $request->getParsedBody()['guardian_four_skype_id'];

    $guardianOneRelationship = $request->getParsedBody()['guardian_one_relationship'];
    $guardianTwoRelationship = $request->getParsedBody()['guardian_two_relationship'];
    $guardianThreeRelationship = $request->getParsedBody()['guardian_three_relationship'];
    $guardianFourRelationship = $request->getParsedBody()['guardian_four_relationship'];
    
    $guardianOneAppActivate = $request->getParsedBody()['guardian_one_app_activate'];
    $guardianTwoAppActivate = $request->getParsedBody()['guardian_two_app_activate'];
    $guardianThreeAppActivate = $request->getParsedBody()['guardian_three_app_activate'];
    $guardianFourAppActivate = $request->getParsedBody()['guardian_four_app_activate'];
    
    $guardianOneReceiveSmsNotification = $request->getParsedBody()['guardian_one_receive_sms_notification'];
    $guardianTwoReceiveSmsNotification = $request->getParsedBody()['guardian_two_receive_sms_notification'];
    $guardianThreeReceiveSmsNotification = $request->getParsedBody()['guardian_three_receive_sms_notification'];
    $guardianFourReceiveSmsNotification = $request->getParsedBody()['guardian_four_receive_sms_notification'];
    
    $guardianOneFirstName = $request->getParsedBody()['guardian_one_first_name'];
    $guardianTwoFirstName = $request->getParsedBody()['guardian_two_first_name'];
    $guardianThreeFirstName = $request->getParsedBody()['guardian_three_first_name'];
    $guardianFourFirstName = $request->getParsedBody()['guardian_four_first_name'];
    
    $guardianOneMiddleName = $request->getParsedBody()['guardian_one_middle_name'];
    $guardianTwoMiddleName = $request->getParsedBody()['guardian_two_middle_name'];
    $guardianThreeMiddleName = $request->getParsedBody()['guardian_three_middle_name'];
    $guardianFourMiddleName = $request->getParsedBody()['guardian_four_middle_name'];
    
    $guardianOneLastName = $request->getParsedBody()['guardian_one_last_name'];
    $guardianTwoLastName = $request->getParsedBody()['guardian_two_last_name'];
    $guardianThreeLastName = $request->getParsedBody()['guardian_three_last_name'];
    $guardianFourLastName = $request->getParsedBody()['guardian_four_last_name'];

    $guardianOneAbb = $request->getParsedBody()['guardian_one_abb'];
    $guardianTwoAbb = $request->getParsedBody()['guardian_two_abb'];
    $guardianThreeAbb = $request->getParsedBody()['guardian_three_abb'];
    $guardianFourAbb = $request->getParsedBody()['guardian_four_abb'];

    $guardianOneHasImage = $request->getParsedBody()['guardian_one_has_image'];
    $guardianTwoHasImage = $request->getParsedBody()['guardian_two_has_image'];
    $guardianThreeHasImage = $request->getParsedBody()['guardian_three_has_image'];
    $guardianFourHasImage = $request->getParsedBody()['guardian_four_has_image'];

    $guardianOneImageLink = $request->getParsedBody()['guardian_one_image_link'];
    $guardianTwoImageLink = $request->getParsedBody()['guardian_two_image_link'];
    $guardianThreeImageLink = $request->getParsedBody()['guardian_three_image_link'];
    $guardianFourImageLink = $request->getParsedBody()['guardian_four_image_link'];

    $guardianOneDateOfBirth = $request->getParsedBody()['guardian_one_date_of_birth'];
    $guardianTwoDateOfBirth = $request->getParsedBody()['guardian_two_date_of_birth'];
    $guardianThreeDateOfBirth = $request->getParsedBody()['guardian_three_date_of_birth'];
    $guardianFourDateOfBirth = $request->getParsedBody()['guardian_four_date_of_birth'];

    $guardianOneSex = $request->getParsedBody()['guardian_one_sex'];
    $guardianTwoSex = $request->getParsedBody()['guardian_two_sex'];
    $guardianThreeSex = $request->getParsedBody()['guardian_three_sex'];
    $guardianFourSex = $request->getParsedBody()['guardian_four_sex'];
    
    $guardianOneEmailAddress = $request->getParsedBody()['guardian_one_email_address'];
    $guardianTwoEmailAddress = $request->getParsedBody()['guardian_two_email_address'];
    $guardianThreeEmailAddress = $request->getParsedBody()['guardian_three_email_address'];
    $guardianFourEmailAddress = $request->getParsedBody()['guardian_four_email_address'];

    $guardianOneLocalAddress = $request->getParsedBody()['guardian_one_local_address'];
    $guardianTwoLocalAddress = $request->getParsedBody()['guardian_two_local_address'];
    $guardianThreeLocalAddress = $request->getParsedBody()['guardian_three_local_address'];
    $guardianFourLocalAddress = $request->getParsedBody()['guardian_four_local_address'];

    $guardianOnePhoneNumber = $request->getParsedBody()['guardian_one_phone_number'];
    $guardianTwoPhoneNumber = $request->getParsedBody()['guardian_two_phone_number'];
    $guardianThreePhoneNumber = $request->getParsedBody()['guardian_three_phone_number'];
    $guardianFourPhoneNumber = $request->getParsedBody()['guardian_four_phone_number'];

    $guardianOneUserSubAccountType = $request->getParsedBody()['guardian_one_user_sub_account_type'];
    $guardianTwoUserSubAccountType = $request->getParsedBody()['guardian_two_user_sub_account_type'];
    $guardianThreeUserSubAccountType = $request->getParsedBody()['guardian_three_user_sub_account_type'];
    $guardianFourUserSubAccountType = $request->getParsedBody()['guardian_four_user_sub_account_type'];

    $guardianOneCanLeaveFeedback = $request->getParsedBody()['guardian_one_can_leave_feedback'];
    $guardianTwoCanLeaveFeedback = $request->getParsedBody()['guardian_two_can_leave_feedback'];
    $guardianThreeCanLeaveFeedback = $request->getParsedBody()['guardian_three_can_leave_feedback'];
    $guardianFourCanLeaveFeedback = $request->getParsedBody()['guardian_four_can_leave_feedback'];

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
    $apiName = "createUpdateStudentGuardianMedicalInformation";
    $apiParent = "student";

    $student = new student();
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

        $showStudentLimitReachedMessage = false;

        if(strcasecmp($type, 'create') == 0)
        {
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $runningSubscriptionBillId = $subscription->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
            $billedSubscriptionPlanId = $subscription->getSubscriptionPlanIdFromSubscriptionBillId($runningSubscriptionBillId);
            if($billedSubscriptionPlanId == 2) {
                $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
                $numberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                if ($numberOfActiveStudents > 24) {
                    /*Notify Main account*/
                    if($studentActivateApp > 0){
                        /*Notify Main account*/
                        $studentActivateApp = 0;
                        $showStudentLimitReachedMessage = true;

                        $subscription->notifyMainOfStudentLimitReached($subscriptionClientId);
                    }
                }
            }

            /// Create
            $result = $student->createStudentGuardianMedicalInformation(
                $studentUserSubAccountType, $schoolStudentRegId, $schoolId, $schoolDivId,
                $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink,
                $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName,$studentSex,
                $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth,
                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                $bloodGroup, $allergies, $specialNeeds, $hasGuardianOne, $hasGuardianTwo,
                $hasGuardianThree, $hasGuardianFour, $guardianOneAppActivate, $guardianTwoAppActivate,
                $guardianThreeAppActivate, $guardianFourAppActivate, $guardianOneReceiveSmsNotification,
                $guardianTwoReceiveSmsNotification, $guardianThreeReceiveSmsNotification,
                $guardianFourReceiveSmsNotification, $guardianOneFirstName, $guardianTwoFirstName,
                $guardianThreeFirstName, $guardianFourFirstName, $guardianOneMiddleName,
                $guardianTwoMiddleName, $guardianThreeMiddleName, $guardianFourMiddleName,
                $guardianOneLastName, $guardianTwoLastName, $guardianThreeLastName,
                $guardianFourLastName, $guardianOneEmailAddress, $guardianTwoEmailAddress,
                $guardianThreeEmailAddress, $guardianFourEmailAddress, $guardianOneLocalAddress,
                $guardianTwoLocalAddress, $guardianThreeLocalAddress, $guardianFourLocalAddress,
                $guardianOnePhoneNumber,$guardianTwoPhoneNumber,
                $guardianThreePhoneNumber, $guardianFourPhoneNumber,
                $guardianOneUserSubAccountType, $guardianTwoUserSubAccountType,
                $guardianThreeUserSubAccountType, $guardianFourUserSubAccountType,
                $guardianOneAbb,$guardianTwoAbb,$guardianThreeAbb,$guardianFourAbb,
                $guardianOneHasImage,$guardianTwoHasImage,$guardianThreeHasImage,$guardianFourHasImage,
                $guardianOneImageLink,$guardianTwoImageLink,$guardianThreeImageLink,$guardianFourImageLink,
                $guardianOneDateOfBirth,$guardianTwoDateOfBirth,$guardianThreeDateOfBirth,$guardianFourDateOfBirth,
                $guardianOneSex,$guardianTwoSex,$guardianThreeSex,$guardianFourSex,
                $canLeaveFeedback,$guardianOneCanLeaveFeedback,$guardianTwoCanLeaveFeedback,
                $guardianThreeCanLeaveFeedback,$guardianFourCanLeaveFeedback,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $skypeId,$guardianOneSkypeId, $guardianTwoSkypeId, $guardianThreeSkypeId, $guardianFourSkypeId,
                $guardianOneRelationship,$guardianTwoRelationship,$guardianThreeRelationship,$guardianFourRelationship);
        } else {
            $currentStudentAppActivate = $student->getStudentAppActivateFromStudentId($studentId);
            if($currentStudentAppActivate > 0){
                /*Do nothing*/
            }else{
                if($studentActivateApp > 0){
                    $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                    $runningSubscriptionBillId = $subscription->getRunningSubscriptionBillIdFromSubscriptionClientId($subscriptionClientId);
                    $billedSubscriptionPlanId = $subscription->getSubscriptionPlanIdFromSubscriptionBillId($runningSubscriptionBillId);
                    if($billedSubscriptionPlanId == 2) {
                        $subscriptionUsersCounterId = $subscription->getSubscriptionUsersCounterIdFromSubscriptionBillId($runningSubscriptionBillId);
                        $numberOfActiveStudents = $subscription->getNumberOfActiveStudentsFromSubscriptionUsersCounterId($subscriptionUsersCounterId);
                        if ($numberOfActiveStudents > 24) {
                            /*Notify Main account*/
                            if($studentActivateApp > 0){
                                /*Notify Main account*/
                                $studentActivateApp = 0;
                                $showStudentLimitReachedMessage = true;

                                $subscription->notifyMainOfStudentLimitReached($subscriptionClientId);
                            }
                        }
                    }
                }
            }

            /// Edit
            $result = $student->updateStudentGuardianMedicalInformation(
                $studentId, $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId,
                $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink, $studentAbb,
                $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $isJunior,
                $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth,
                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                $bloodGroup, $allergies, $specialNeeds, $hasGuardianOne, $hasGuardianTwo,
                $hasGuardianThree, $hasGuardianFour, $guardianOneAppActivate, $guardianTwoAppActivate,
                $guardianThreeAppActivate, $guardianFourAppActivate, $guardianOneReceiveSmsNotification,
                $guardianTwoReceiveSmsNotification, $guardianThreeReceiveSmsNotification,
                $guardianFourReceiveSmsNotification, $guardianOneFirstName, $guardianTwoFirstName,
                $guardianThreeFirstName, $guardianFourFirstName, $guardianOneMiddleName,
                $guardianTwoMiddleName, $guardianThreeMiddleName, $guardianFourMiddleName,
                $guardianOneLastName, $guardianTwoLastName, $guardianThreeLastName,
                $guardianFourLastName, $guardianOneEmailAddress, $guardianTwoEmailAddress,
                $guardianThreeEmailAddress, $guardianFourEmailAddress, $guardianOneLocalAddress,
                $guardianTwoLocalAddress, $guardianThreeLocalAddress, $guardianFourLocalAddress,
                $guardianOnePhoneNumber, $guardianTwoPhoneNumber,
                $guardianThreePhoneNumber, $guardianFourPhoneNumber,
                $guardianOneUserSubAccountType, $guardianTwoUserSubAccountType,
                $guardianThreeUserSubAccountType, $guardianFourUserSubAccountType, $isDeleted,
                $guardianOneAbb,$guardianTwoAbb,$guardianThreeAbb,$guardianFourAbb,
                $guardianOneHasImage,$guardianTwoHasImage,$guardianThreeHasImage,$guardianFourHasImage,
                $guardianOneImageLink,$guardianTwoImageLink,$guardianThreeImageLink,$guardianFourImageLink,
                $guardianOneDateOfBirth,$guardianTwoDateOfBirth,$guardianThreeDateOfBirth,$guardianFourDateOfBirth,
                $guardianOneSex,$guardianTwoSex,$guardianThreeSex,$guardianFourSex,
                $canLeaveFeedback,$guardianOneCanLeaveFeedback,$guardianTwoCanLeaveFeedback,
                $guardianThreeCanLeaveFeedback,$guardianFourCanLeaveFeedback,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $skypeId,$guardianOneSkypeId, $guardianTwoSkypeId, $guardianThreeSkypeId, $guardianFourSkypeId,
                $guardianOneRelationship,$guardianTwoRelationship,$guardianThreeRelationship,$guardianFourRelationship);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                    $response['limit_reached'] = $showStudentLimitReachedMessage;
                }else{
                    $response['error_message'] = "Could not create/update student";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not create/update student";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not create/update student";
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

/// list of Prime Students
$app->post('/api/student/listOfPrimeStudents', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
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
    $apiName = "listOfPrimeStudents";
    $apiParent = "student";

    $student = new student();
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

        switch($userAccountType){
            case "teacher":{
                $result = $student->listOfSchoolTeacherStudents($isDeleted,$userAccountId);
            }break;

            case "principal":
            case "schooladmin":{
                $result = $student->listOfSchoolStudents($isDeleted,$schoolId);
            }break;

            case "main":{
                if (strcasecmp($type, 'school') == 0) {
                    $result = $student->listOfSchoolStudents($isDeleted,$selectId);
                } else {
                    $result = $student->listOfAllStudents($isDeleted);
                }
            }break;
        }



        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Students list is empty";
                $response['error'] = true;
            }else{
                $response['school_students'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Students list is empty";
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

/// list of Students
$app->post('/api/student/listOfStudents', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $schoolClassId = $request->getParsedBody()['school_class_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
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
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfStudents";
    $apiParent = "student";

    $student = new student();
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

        switch ($type) {
            case "subject": {
                $result = $student->listOfSubjectStudents($isDeleted,$subjectId,$schoolId);
            }break;

            case "school": {
                $result = $student->listOfSchoolStudents($isDeleted,$schoolId);
            }break;

            case "schoolclass": {
                $result = $student->listOfSchoolClassStudents($isDeleted,$schoolClassId);
            }break;

            case "schoolclasssubject": {
                $result = $student->listOfSchoolClassSubjectStudents($isDeleted,$schoolClassId,$subjectId);
            }break;

            case "schooldivision": {
                $result = $student->listOfSchoolDivisionStudents($isDeleted,$schoolDivId);
            }break;

            case "schooldivisionsubject": {
                $result = $student->listOfSchoolDivisionSubjectStudents($isDeleted,$schoolDivId,$subjectId);
            }break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Students list is empty";
                $response['error'] = true;
            }else{
                $response['list_of_students'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Students list is empty";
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

/// list of deleted Students
$app->post('/api/student/listOfDeletedStudents', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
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

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedStudents";
    $apiParent = "student";

    $student = new student();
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

        $result = $student->listOfAllStudents($isDeleted);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Students list is empty";
                $response['error'] = true;
            }else{
                $response['list_of_deleted_students'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Deleted students list is empty";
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

$app->post('/api/student/getIndividualStudent', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $studentId = $request->getParsedBody()['student_id'];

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
    $apiName = "getIndividualStudent";
    $apiParent = "student";

    $student = new student();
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

        $result = $student->getIndividualStudent($studentId);

        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find individual student";
                $response['error'] = true;
            }else{
                $response['individual_student'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual student";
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

/// timetableAndAttendanceStudent
$app->post('/api/student/timetableAndAttendanceStudent', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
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

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "timetableAndAttendanceStudent";
    $apiParent = "student";

    $student = new student();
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
            case "student";{
                $result = $student->timetableAndAttendanceStudent($schoolId,$userPrimeId,$userAccountId,$userSubAccountType);
            }break;

            case "guardian";{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $result = $student->timetableAndAttendanceStudent($schoolId,$studentUserPrimeId,$studentId,$studentUserSubAccountType);
            }break;
        }


        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find timetable and attendance";
                $response['error'] = true;
            }else{
                $response['t_and_a'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find timetable and attendance";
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

/// examsAndResultsStudent
$app->post('/api/student/examsAndResultsStudent', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");
    require_once(dirname(__FILE__) . "/../tools/guardian.php");

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "examsAndResultsStudent";
    $apiParent = "student";

    $student = new student();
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
            case "student";{
                $result = $student->examsAndResultsStudent($schoolId, $userAccountId);
            }break;

            case "guardian";{
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $student->examsAndResultsStudent($schoolId,$studentId);
            }break;
        }


        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find exams and results";
                $response['error'] = true;
            }else{
                $response['e_and_r'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find exams and results";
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

$app->post('/api/student/selectStudent', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/student.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime.
        ". school_id - " . $schoolId.". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "selectStudent";
    $apiParent = "student";

    $student = new student();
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

        switch($type){
            case "school":{
                $result = $student->selectSchoolStudent($schoolId);
            }break;

            case "division":{
                $result = $student->selectSchoolDivisionStudent($schoolId,$selectId);
            }break;

            case "teacher_division":{
                $result = $student->selectTeacherDivisionStudent($schoolId,$userAccountId,$selectId);
            }break;

            case "students_for_division_monitor":{
                $result = $student->selectSchoolDivisionMonitorStudent($schoolId,$selectId);
            }break;

            case "students_for_school_bus":{
                $result = $student->selectSchoolBusStudent($schoolId,$selectId);
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of students";
                $response['error'] = true;
            }else{
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of students";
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

$app->post('/api/student/myParents', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $studentId = $request->getParsedBody()['student_id'];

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
    $apiName = "myParents";
    $apiParent = "student";

    $student = new student();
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

        $result = $student->myParents($studentId);

        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find any parent accounts";
                $response['error'] = true;
            }else{
                $response['parents'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find any parent accounts";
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

/// list of My Friends And Teachers
$app->post('/api/student/listOfMyFriendsAndTeachers', function ($request) {

    require_once(dirname(__FILE__)."/../tools/student.php");
    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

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
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfMyFriendsAndTeachers";
    $apiParent = "student";

    $student = new student();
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

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);

        if(strcasecmp($type, 'teachers') == 0) {
            $result = $student->listOfMyTeachers($schoolDivId);
        }else{
            $result = $student->listOfMyStudents($schoolDivId,$userAccountId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "List is empty";
                $response['error'] = true;
            }else{
                $response['list'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "List is empty";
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