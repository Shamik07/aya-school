<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

$app->post('/api/registration/stage1', function ($request) {
    require_once('tools/user.php');
    require_once('tools/school.php');
    require_once('tools/vacancy.php');
    require_once('tools/subscription.php');
    require_once('tools/settings.php');

    $profileId = $request->getParsedBody()['profile_id'];
    $email = $request->getParsedBody()['email'];
    $name = $request->getParsedBody()['name'];
    $phone = $request->getParsedBody()['phone'];
    $countryCode = $request->getParsedBody()['country_code'];
    $deviceType = $request->getParsedBody()['device_type'];
    $userGoogleProfilePic = $request->getParsedBody()['user_google_profile_pic'];
    $appUserVersion = $request->getParsedBody()['app_user_version'];

    $isCompressed = $request->getParsedBody()['is_compressed'];

    $variables = "profile_id - " . $profileId . ". email - " . $email . ". name - " . $name .
        "phone - " . $phone . ". country_code - " . $countryCode . ". device_type - " . $deviceType .
        "profile_id - " . $profileId . ". email - " . $email . ". name - " . $name .
        ". user_google_profile_pic - " . $userGoogleProfilePic . ". app_user_version - " . $appUserVersion;

    $userSubAccountType = "guest";

    $register = new user();
    $vacancy = new vacancy();
    $school = new school();
    $user = new user();
    $subscription = new subscription();

    $start = microtime(true);

    $response = array();
    $response['error'] = true;
    $response['error_message'] = "Base Error";
    $apiName = "stage1";
    $apiParent = "registration";

    $appCurrentVersion = 39;
    $appMinimumVersion = 35;
    $appUpdateImageLink = "https://api.aayaa.in/files/images/app_elements/backgrounds/background_app_update.jpg";

    if($appUserVersion < $appCurrentVersion){
        if($appUserVersion < $appMinimumVersion){
            $appUpdateIs = "compulsory";  //compulsory
        }else{
            $appUpdateIs = "optional";
        }
    }else{
        $appUpdateIs = "unavailable";
    }


    // Check if user already exists 
    if ($register->userExist($profileId,$email) == true) {
        if($register->userExistFromProfileId($profileId)){
            $userId = $register->getUserIdFromProfileId($profileId); // userId = from users table
        }else{
            $userId = $register->getUserIdFromEmailId($email); // userId = from users table
        }
        $otpVerified = $register->getOtpVerifiedFromUserId($userId);
        $register->updateUser($profileId, $userId, $email, $name, $phone, $countryCode,
            $deviceType, $userGoogleProfilePic,$appUserVersion);

        $publicApiToken = $register->getPublicApiToken($userId);
        if (strcasecmp($publicApiToken, '') == 0) {
            $register->generateApiToken($userId);
        }

        if ($register->isUserBlocked($userId) == false) {
            if ($register->isUserPrime($userId) == true) {
                // Multiple Prime Id = Multiple School
                if ($register->userMultiple($userId) == true) {
                    $publicApiToken = $register->getPublicApiToken($userId);
                    $isPrime = true;

                    $response['is_prime'] = $isPrime;
                    $response['user_blocked'] = false;
                    $response['public_api_token'] = $publicApiToken;
                    $response['user_blocked_message'] = "none";
                    $response['user_id'] = $userId;
                    $response['number_of_schools'] = 'many';
                    $response['move_to'] = 'stage2';
                    $response['user_account_type'] = 'none';
                    $response['error'] = false;
                    $response['error_message'] = "None";

                    if($vacancy->checkIfUserIdExistsInJobProfile($userId)){
                        $response['has_job_profile'] = 1;
                        $jobProfileId = $vacancy->getJobProfileIdFromUserId($userId);
                        $response['job_profile_id'] = $jobProfileId;
                        $hasResume = $vacancy->getHasResumeFromJobProfileId($jobProfileId);
                        $response['has_resume'] = $hasResume;
                        if($hasResume > 0){
                            $response['resume_link'] = $vacancy->getResumeLinkFromJobProfileId($jobProfileId);
                        }else{
                            $response['resume_link'] = "";
                        }
                    }else{
                        $response['has_job_profile'] = 0;
                        $response['has_resume'] = 0;
                        $response['resume_link'] = "";
                        $response['job_profile_id'] = 0;
                    }

                    $schoolId = 0;
                    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
                    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
                        $apiResponseSize = strlen(json_encode($response));
                        $apiProcessingTime = microtime(true) - $start;
                        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
                        $subscription->addToNumberOfApiCalls($schoolId, 'Guest',$userId);
                        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, 'Guest',$userId);
                    }
                } else {
                    $publicApiToken = $register->getPublicApiToken($userId);
                    $isPrime = true;
                    // Single Prime Id = Single School
                    $response['is_prime'] = $isPrime;
                    $response['user_blocked'] = false;
                    $response['user_blocked_message'] = "none";
                    $response['move_to'] = 'stage5'; /// move directly to stage 5
                    $response['user_account_type'] = 'none';
                    $response['user_id'] = $userId;
                    $response['public_api_token'] = $publicApiToken;
                    $response['error'] = false;
                    $response['error_message'] = "None";
                    $userPrimeId = $register->getPrimeUser($userId);
                    $schoolId = $register->getPrimeUserSchool($userPrimeId);
                    $response['sex'] = $register->getPrimeUserSex($userPrimeId);
                    $response['prime_id'] = $userPrimeId;
                    $response['school_id'] = $schoolId;
                    $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
                    $response['guest_school_id'] = $guestSchoolId;
                    $response['prime_accounts'] = $register->getPrimeUserProfile($userPrimeId);  /* TODO - PROB HERE FIX*/

                    if($vacancy->checkIfUserIdExistsInJobProfile($userId)){
                        $response['has_job_profile'] = 1;
                        $jobProfileId = $vacancy->getJobProfileIdFromUserId($userId);
                        $response['job_profile_id'] = $jobProfileId;
                        $hasResume = $vacancy->getHasResumeFromJobProfileId($jobProfileId);
                        $response['has_resume'] = $hasResume;
                        if($hasResume > 0){
                            $response['resume_link'] = $vacancy->getResumeLinkFromJobProfileId($jobProfileId);
                        }else{
                            $response['resume_link'] = "";
                        }
                    }else{
                        $response['has_job_profile'] = 0;
                        $response['has_resume'] = 0;
                        $response['resume_link'] = "";
                        $response['job_profile_id'] = 0;
                    }

                    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
                    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
                        $apiResponseSize = strlen(json_encode($response));
                        $apiProcessingTime = microtime(true) - $start;
                        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
                        $subscription->addToNumberOfApiCalls($schoolId, 'Guest',$userId);
                        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, 'Guest',$userId);
                    }
                }
            } else {
                $publicApiToken = $register->getPublicApiToken($userId);
                $isPrime = false;

                $register->updateUser($profileId, $userId, $email, $name, $phone, $countryCode, $deviceType, $userGoogleProfilePic,$appUserVersion);
                $response['move_to'] = 'stage5';
                $response['is_prime'] = $isPrime;
                $response['user_blocked'] = false;
                $response['user_blocked_message'] = "none";
                $response['user_account_type'] = 'Guest';
                $response['user_id'] = $userId;
                $response['public_api_token'] = $register->getPublicApiToken($userId);
                $response['error'] = false;
                $response['error_message'] = "None";
                $response['accounts'] = $register->getGuestProfile();

                if($vacancy->checkIfUserIdExistsInJobProfile($userId)){
                    $response['has_job_profile'] = 1;
                    $jobProfileId = $vacancy->getJobProfileIdFromUserId($userId);
                    $response['job_profile_id'] = $jobProfileId;
                    $hasResume = $vacancy->getHasResumeFromJobProfileId($jobProfileId);
                    $response['has_resume'] = $hasResume;
                    if($hasResume > 0){
                        $response['resume_link'] = $vacancy->getResumeLinkFromJobProfileId($jobProfileId);
                    }else{
                        $response['resume_link'] = "";
                    }
                }else{
                    $response['has_job_profile'] = 0;
                    $response['has_resume'] = 0;
                    $response['resume_link'] = "";
                    $response['job_profile_id'] = 0;
                }

                $schoolId = 0;
                $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
                if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
                    $apiResponseSize = strlen(json_encode($response));
                    $apiProcessingTime = microtime(true) - $start;
                    $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
                    $subscription->addToNumberOfApiCalls($schoolId, 'Guest',$userId);
                    $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, 'Guest',$userId);
                }
            }
        } else {
            /* TODO Notification Blocked user trying to login */
            if ($register->isUserBlocked($userId) == true) {
                $publicApiToken = $register->getPublicApiToken($userId);
                $userBlockedMessage = $register->getUserBlockedMessage($userId);

                $response['user_id'] = $userId;
                $response['public_api_token'] = $publicApiToken;
                $response['user_account_type'] = 'Guest';
                $response['user_blocked'] = true;
                $response['user_blocked_message'] = $userBlockedMessage;
                $response['error'] = false;
                $response['error_message'] = "None";

                if($vacancy->checkIfUserIdExistsInJobProfile($userId)){
                    $response['has_job_profile'] = 1;
                    $jobProfileId = $vacancy->getJobProfileIdFromUserId($userId);
                    $response['job_profile_id'] = $jobProfileId;
                    $hasResume = $vacancy->getHasResumeFromJobProfileId($jobProfileId);
                    $response['has_resume'] = $hasResume;
                    if($hasResume > 0){
                        $response['resume_link'] = $vacancy->getResumeLinkFromJobProfileId($jobProfileId);
                    }else{
                        $response['resume_link'] = "";
                    }
                }else{
                    $response['has_job_profile'] = 0;
                    $response['has_resume'] = 0;
                    $response['resume_link'] = "";
                    $response['job_profile_id'] = 0;
                }

                $schoolId = 0;
                $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
                if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
                    $apiResponseSize = strlen(json_encode($response));
                    $apiProcessingTime = microtime(true) - $start;
                    $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
                    $subscription->addToNumberOfApiCalls($schoolId, 'Guest',$userId);
                    $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, 'Guest',$userId);
                }
            } else {
                $response['error'] = true;
                $response['error_message'] = "Error while sending user block message";
            }
        }
    } else {
        $otpVerified = false;
        if($profileId != null and strcmp($profileId, 'null') != 0) {
            $createUser = $register->createUser($profileId, $email, $name, $phone,
                $countryCode, $deviceType, $userGoogleProfilePic, $appUserVersion);
            if ($createUser == true) {
                $userId = $register->getUserIdFromProfileId($profileId);
                $publicApiToken = $register->getPublicApiToken($userId);

                $settings = new settings();
                $settings->initializeGuestSettings($userId);

                $response['number_of_schools'] = 'one';
                $response['user_id'] = $userId;
                $response['is_prime'] = false;
                $response['user_blocked'] = false;
                $response['user_blocked_message'] = "none";
                $response['user_account_type'] = 'Guest';
                $response['move_to'] = 'stage5';
                $response['error'] = false;
                $response['public_api_token'] = $publicApiToken;
                $response['error_message'] = "None";
                $response['accounts'] = $register->getGuestProfile();

                $response['has_job_profile'] = 0;
                $response['has_resume'] = 0;
                $response['resume_link'] = "";
                $response['job_profile_id'] = 0;

                $schoolId = 0;
                $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
                if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
                    $apiResponseSize = strlen(json_encode($response));
                    $apiProcessingTime = microtime(true) - $start;
                    $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
                    $subscription->addToNumberOfApiCalls($schoolId, 'Guest',$userId);
                    $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, 'Guest',$userId);
                }
            } else {
                $response['error'] = true;
                $response['error_message'] = "Error while creating user";
            }
        }
    }

    $response['app_update'] = $appUpdateIs;
    $response['app_update_image_link'] = $appUpdateImageLink;
    $response['otp_passed'] = $otpVerified;

    if($isCompressed > 0) {
        echo gzcompress(json_encode($response));
    }else{
        echo json_encode($response);
    }
});

//Multiple Schools And Multiple Prime Accounts - list of schools
$app->post('/api/registration/stage2', function ($request) {
    require_once('tools/user.php');

    // Select which school
    $userId = $request->getParsedBody()['user_id'];
    $isCompressed = $request->getParsedBody()['is_compressed'];

    $register = new user();
    $response["schools"] = $register->getPrimeUserSchools($userId);
    $response['error'] = false;
    $response['error_message'] = "None";

    if($isCompressed > 0) {
        echo gzcompress(json_encode($response));
    }else{
        echo json_encode($response);
    }
});

// Multiple User Account Types
$app->post('/api/register/stage3', function ($request) {
    require_once('tools/user.php');

    $userId = $request->getParsedBody()['user_id'];
    $schoolId = $request->getParsedBody()['school_id'];
    $primeId = $request->getParsedBody()['prime_id'];
    $register = new user();
    if ($primeId = "null") {
        $primeId = $register->getPrimeIdFromSchoolIdAndUserId($userId, $schoolId); 
    }
    $userId = $register->getUserIdFromPrimeId($primeId);
    $response['is_prime'] = true;
    $response['user_blocked'] = false;
    $response['user_blocked_message'] = "none";
    $response['move_to'] = 'stage4';
    $response['user_id'] = $userId;
    $response['error'] = false;
    $response['error_message'] = "None";
    $response['prime_id'] = $primeId;
    $response['profile'] = $register->getPrimeUserProfile($primeId);
    echo json_encode($response);
});

// Multiple Account related members
$app->post('/api/registration/stage4', function ($request) {
    require_once('tools/user.php');
    require_once('tools/guardian.php');

    $userId = $request->getParsedBody()['user_id'];
    $schoolId = $request->getParsedBody()['school_id'];
    $primeId = $request->getParsedBody()['prime_id'];
    $register = new user();
    $guardian = new guardian();
    if ($primeId = "null") {
        $primeId = $register->getPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
    }
    $response['is_prime'] = true;
    $response['user_blocked'] = false;
    $response['user_blocked_message'] = "none";
    $response['move_to'] = 'stage5';
    $response['user_id'] = $userId;
    $response['error'] = false;
    $response['error_message'] = "None";
    $response['prime_id'] = $primeId;
    $response['profile'] = $guardian->getPrimeGuardianStudents($primeId);
});

// Legacy test-token endpoints (generateTestApiToken, verifyTestApiToken) removed.
// Authentication is handled exclusively by /api/v1/auth/login -> aya_sessions.

// Multiple Account related members
$app->post('/api/registration/otpIsVerified', function ($request) {
    require_once('tools/user.php');
    require_once('tools/subscription.php');

    $otpCode = $request->getParsedBody()['otp_code'];
    $otpVerified = $request->getParsedBody()['otp_verified'];

    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $userId = $request->getParsedBody()['user_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $schoolId = $request->getParsedBody()['school_id'];
    $isCompressed = $request->getParsedBody()['is_compressed'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage ="none";
    $apiName = "otpIsVerified";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "registration";

    $user = new user();
    $subscription = new subscription();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }
    }

    $result = $user->setOtpVerifiedFromUserId($otpCode, $otpVerified,$userId);

    if (isset($result)) {
        if(is_bool($result)){
            if($result){
                $response['response'] = $result;
                $response['error_message'] = "OTP verification successful";
                $response['error'] = false;
            }else{
                $response['response'] = $result;
                $response['error_message'] = "OTP verification failed. Please try again";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not verify otp. Please try again";
            $response['error'] = true;
        }
    }else{
        $response['error_message'] = "Could not verify otp. Please try again";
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

    echo $response;
});

/// blockUnBlockUser
$app->post('/api/registration/blockUnBlockUser', function ($request) {

    require_once('tools/user.php');
    require_once('tools/subscription.php');

    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $userId = $request->getParsedBody()['user_id'];
    $blockedUserId = $request->getParsedBody()['blocked_user_id'];
    $blockedUserMessage = $request->getParsedBody()['blocked_user_message'];
    $schoolId = $request->getParsedBody()['school_id'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". is_prime - " . $isPrime . ". user_sub_account_type - " . $userSubAccountType;


    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "registration";
    $apiName = "blockUnBlockUser";

    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if($publicApiTokenValid) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables,
                $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $user->blockUnBlockUser($blockedUserId,$blockedUserMessage);

        if (isset($result)) {
            $response['block_un_block_user'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not block or unblock user";
            $response['error'] = true;
        }

        if($isCompressed > 0){
            $apiResponseSize = strlen(gzencode(json_encode($response)));
        }else{
            $apiResponseSize = strlen(json_encode($response));
        }

        $apiProcessingTime = microtime(true) - $start;

        $user->logApiResponse($publicApiTokenValid, $apiResponseSize, $apiProcessingTime);
        $subscription->addToNumberOfApiCalls($schoolId,$userSubAccountType,$userId);
        $subscription->addToSizeOfApiCalls($schoolId,$apiResponseSize,$userSubAccountType,$userId);
    }else{
        $response['error_message'] = "Api token invalid";
        $response['error'] = true;
    }

    if($isCompressed > 0){
        echo gzencode(json_encode($response));
    }else{
        echo json_encode($response);
    }
});


