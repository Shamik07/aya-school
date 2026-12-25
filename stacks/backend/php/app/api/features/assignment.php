<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create Update an assignment
$app->post('/api/assignment/createUpdateAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // create or update
    $assignmentId = $request->getParsedBody()['assignment_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $assignmentType = $request->getParsedBody()['assignment_type']; // division or individual ( can add students later on )
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $link = $request->getParsedBody()['link'];
    $isSessionToSession = $request->getParsedBody()['is_session_to_session'];
    $fromSessionId = $request->getParsedBody()['from_session_id'];
    $toSessionId = $request->getParsedBody()['to_session_id'];
    $startDate = $request->getParsedBody()['start_date'];
    $expiryDate = $request->getParsedBody()['expiry_date'];
    $eachAssignmentIsUnique = $request->getParsedBody()['each_assignment_is_unique'];
    $hasStudentOnlineSubmission = $request->getParsedBody()['has_student_online_submission'];
    $hasGrading = $request->getParsedBody()['has_grading'];
    $passingGrade = $request->getParsedBody()['passing_grade'];
    $maxGrade = $request->getParsedBody()['max_grade'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $checkForPlagiarism = $request->getParsedBody()['check_for_plagiarism'];// check_for_plagiarism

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
        ". type - ".$type.". school_div_id - ".$schoolDivId.". subject_id - ".$subjectId.". assignment_type - ".$assignmentType.
        ". assignment_id - ".$assignmentId.". title - ".$title.". description - ".$description.". link - ".$link.
        ". is_session_to_session - ".$isSessionToSession.". from_session_id - ".$fromSessionId.". to_session_id - ".$toSessionId.
        ". start_date - ".$startDate.". expiry_date - ".$expiryDate.". each_assignment_is_unique - ".$eachAssignmentIsUnique.
        ". has_student_online_submission - ".$hasStudentOnlineSubmission.". has_grading - ".$hasGrading.". passing_grade - ".$passingGrade.
        ". max_grade - ".$maxGrade.". is_deleted - ".$isDeleted.". check_for_plagiarism - ".$checkForPlagiarism.". is_compressed - ".$isCompressed;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "createUpdateAssignment";

    $assignment = new assignment();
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
            $result = $assignment->createAssignment($schoolDivId, $subjectId, $schoolId, $assignmentType, $title, $description,
                $link, $isSessionToSession, $fromSessionId, $toSessionId, $startDate, $expiryDate, $eachAssignmentIsUnique,
                $hasStudentOnlineSubmission, $hasGrading, $passingGrade, $maxGrade, $checkForPlagiarism,
                $userPrimeId, $userAccountId, $userSubAccountType);
        }else{
            /// Edit
            $result = $assignment->updateAssignment($assignmentId,$title, $description, $link, $isSessionToSession,
                $fromSessionId, $toSessionId, $startDate, $expiryDate, $eachAssignmentIsUnique, $hasStudentOnlineSubmission,
                $hasGrading, $passingGrade, $maxGrade, $checkForPlagiarism,
                $isDeleted);
        }

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Assignment could not be created or updated";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Assignment could not be created or updated";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Assignment could not be created or updated";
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

/// student completed assignment
/// Two stages - First student submits assignment. Second Stage student says assignment is completed
$app->post('/api/assignment/studentCompletedAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentResultId = $request->getParsedBody()['assignment_result_id'];
    $studentSubmissionLink = $request->getParsedBody()['student_submission_link'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_result_id - ".$assignmentResultId.
        ". student_submission_link - ".$studentSubmissionLink;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "studentCompletedAssignment";

    $assignment = new assignment();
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

        $result = $assignment->studentCompletedAssignment($assignmentResultId, $studentSubmissionLink);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not submit assignment. Try again";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not submit assignment. Try again";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not submit assignment. Try again";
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

/// add student to assignment
$app->post('/api/assignment/addStudentToAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentId = $request->getParsedBody()['assignment_id'];
    $studentId = $request->getParsedBody()['student_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_id - ".$assignmentId.
        ". student_id - ".$studentId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "addStudentToAssignment";

    $assignment = new assignment();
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

        $result = $assignment->addStudentToAssignment($assignmentId,$studentId);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not add student to assignment";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not add student to assignment";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not add student to assignment";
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

/// remove student to assignment
$app->post('/api/assignment/removeStudentToAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentResultId = $request->getParsedBody()['assignment_result_id'];
    $assignmentId = $request->getParsedBody()['assignment_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_result_id - ".$assignmentResultId.
        ". assignment_id - ".$assignmentId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "removeStudentToAssignment";

    $assignment = new assignment();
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

        $result = $assignment->removeStudentToAssignment($assignmentResultId,$assignmentId);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not remove student from assignment";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not remove student from assignment";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not remove student from assignment";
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

/// notify assignment - bottom right big fab button
$app->post('/api/assignment/notifyAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentId = $request->getParsedBody()['assignment_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_id - ".$assignmentId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "notifyAssignment";

    $assignment = new assignment();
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

        $result = $assignment->notifyAssignment($assignmentId);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not notify assignment students";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not notify assignment students";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not notify assignment students";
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

/// teacher student submitted assignment
$app->post('/api/assignment/teacherStudentSubmittedAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentResultId = $request->getParsedBody()['assignment_result_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_result_id - ".$assignmentResultId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "teacherStudentSubmittedAssignment";

    $assignment = new assignment();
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

        $result = $assignment->teacherStudentSubmittedAssignment($assignmentResultId);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not submit assignment collection details. Try again please.";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not submit assignment collection details. Try again please.";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not submit assignment collection details. Try again please.";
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

/// teacher student completed assignment
$app->post('/api/assignment/teacherStudentCompletedAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentResultId = $request->getParsedBody()['assignment_result_id'];
    $isResubmission = $request->getParsedBody()['is_resubmission'];
    $grade = $request->getParsedBody()['grade'];
    $teacherHasCommented = $request->getParsedBody()['teacher_has_commented'];
    $teacherComment = $request->getParsedBody()['teacher_comment'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_result_id - ".$assignmentResultId.
        ". is_resubmission - ".$isResubmission.". grade - ".$grade.". teacher_has_commented - ".$teacherHasCommented.
        ". teacher_comment - ".$teacherComment;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "teacherStudentCompletedAssignment";

    $assignment = new assignment();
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

        $result = $assignment->teacherStudentCompletedAssignment($assignmentResultId, $isResubmission, $grade,
            $teacherHasCommented, $teacherComment);

        if (isset($result)) {
            if(is_bool($result)){
                if($result){
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }else{
                    $response['error_message'] = "Could not submit assignment results. Try again please.";
                    $response['error'] = true;
                }
            }else{
                $response['error_message'] = "Could not submit assignment results. Try again please.";
                $response['error'] = true;
            }
        }else{
            $response['error_message'] = "Could not submit assignment results. Try again please.";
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

/// student list assignment
/* List used for assignment correction */
$app->post('/api/assignment/studentListAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentId = $request->getParsedBody()['assignment_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - ".$publicApiToken.". user_prime_id - ".$userPrimeId.". user_account_id - ".$userAccountId.
        ". user_id - ".$userId.". user_sub_account_type - ".$userSubAccountType.". is_prime - ".$isPrime.". assignment_id - ".$assignmentId;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "studentListAssignment";

    $assignment = new assignment();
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
        
        $result = $assignment->studentListAssignment($assignmentId,$schoolId, $userAccountId,
            $userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list students of assignment";
                $response['error'] = true;
            }else{
                $response['assignment_list_students'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list students of assignment";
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

/// list of assignment
$app->post('/api/assignment/listOfAssignments', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $type = $request->getParsedBody()['type']; // all or user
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
        ". type - ".$type;

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "listOfAssignments";

    $assignment = new assignment();
    $user = new user();
    $guardian = new guardian();
    $start = microtime(true);
    $subscription = new subscription();

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $isDeleted = 0;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType) {
            case "student": {
                $result = $assignment->listOfStudentAssignment($userAccountId);
            }break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $assignment->listOfStudentAssignment($studentId);
            }break;

            case "teacher": {
                switch(strtolower($type)) {
                    case "teacher": {
                        $isDeleted = 0;
                        $result = $assignment->listOfTeacherAssignment($userAccountId,$isDeleted);
                    }break;

                    case "teachersubject": {
                        $isDeleted = 0;
                        $result = $assignment->listOfTeacherSubjectAssignment($userAccountId,$selectId,$isDeleted);
                    }break;

                    case "teacherdivision": {
                        $isDeleted = 0;
                        $result = $assignment->listOfTeacherDivisionAssignment($userAccountId,$selectId,$isDeleted);
                    }break;

                    default: {
                        $result = $assignment->listOfTeacherAssignment($userAccountId, $isDeleted);
                    }break;
                }
            }break;

            case "principal": {
                switch(strtolower($type)){
                    case "student":{
                        $result = $assignment->listOfStudentAssignment($selectId);
                    }break;

                    case "class":{
                        $isDeleted = 0;
                        $result = $assignment->listOfSchoolClassAssignment($schoolId,$selectId,$isDeleted);
                    }break;

                    case "division":{
                        $isDeleted = 0;
                        $result = $assignment->listOfSchoolDivAssignment($schoolId,$selectId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $assignment->listOfTeacherAssignment($selectId, $isDeleted);
                    }break;

                    case "subject":{
                        $result = $assignment->listOfSubjectAssignment($selectId, $schoolId, $isDeleted);
                    }break;

                    case "school":{
                        $result = $assignment->listOfSchoolAssignment($schoolId,$isDeleted);
                    }break;

                    default:{
                        $result = $assignment->listOfStudentAssignment($selectId);
                    }break;
                }
            }break;

            case "schooladmin":{
                switch(strtolower($type)){
                    case "student":{
                        $result = $assignment->listOfStudentAssignment($selectId);
                    }break;

                    case "class":{
                        $isDeleted = 0;
                        $result = $assignment->listOfSchoolClassAssignment($schoolId,$selectId,$isDeleted);
                    }break;

                    case "division":{
                        $isDeleted = 0;
                        $result = $assignment->listOfSchoolDivAssignment($schoolId,$selectId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $assignment->listOfTeacherAssignment($selectId, $isDeleted);
                    }break;

                    case "subject":{
                        $result = $assignment->listOfSubjectAssignment($selectId, $schoolId, $isDeleted);
                    }break;

                    case "school":{
                        $result = $assignment->listOfSchoolAssignment($schoolId,$isDeleted);
                    }break;

                    default:{
                        $result = $assignment->listOfStudentAssignment($selectId);
                    }break;
                }
            }break;

            case "staff":{
                switch(strtolower($type)){
                    case "student":{
                        $result = $assignment->listOfStudentAssignment($selectId);
                    }break;

                    case "class":{
                        $isDeleted = 0;
                        $result = $assignment->listOfSchoolClassAssignment($schoolId,$selectId,$isDeleted);
                    }break;

                    case "division":{
                        $isDeleted = 0;
                        $result = $assignment->listOfSchoolDivAssignment($schoolId,$selectId,$isDeleted);
                    }break;

                    case "teacher":{
                        $result = $assignment->listOfTeacherAssignment($selectId, $isDeleted);
                    }break;

                    case "subject":{
                        $result = $assignment->listOfSubjectAssignment($selectId, $schoolId, $isDeleted);
                    }break;

                    case "school":{
                        $result = $assignment->listOfSchoolAssignment($schoolId,$isDeleted);
                    }break;
                }
            }break;
        }

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find list of assignments";
                $response['error'] = true;
            }else{
                $response['assignments'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find list of assignments";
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

/// list of deleted assignments
$app->post('/api/assignment/listOfDeletedAssignments', function ($request) {

    require_once(dirname(__FILE__)."/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $teacherId = $request->getParsedBody()['teacher_id'];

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

    $response = array();
    $errorMessage ="none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiParent = "assignment";
    $apiName = "listOfDeletedAssignments";

    $assignment = new assignment();
    $user = new user();
    $start = microtime(true);
    $subscription = new subscription();

    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
    $isDeleted = 1;

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        switch($userAccountType) {
            case "teacher": {
                $isDeleted = 0;
                $result = $assignment->listOfTeacherAssignment($teacherId,$isDeleted);
            }break;

            case "principal": {
                $result = $assignment->listOfSchoolAssignment($schoolId,$isDeleted);
            }break;

            case "schooladmin":{
                $result = $assignment->listOfSchoolAssignment($schoolId,$isDeleted);
            }break;

            case "staff":{
                $result = $assignment->listOfSchoolAssignment($schoolId,$isDeleted);
            }break;
        }

        if (isset($result)) {
            $response['assignments'] = $result;
            $response['error_message'] = "None";
            $response['error'] = false;
        }else{
            $response['error_message'] = "Could not find list of deleted assignments";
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


$app->post('/api/assignment/getIndividualAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentId = $request->getParsedBody()['assignment_id'];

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
    $apiName = "getIndividualAssignment";
    $apiParent = "assignment";

    $assignment = new assignment();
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

        $result = $assignment->getIndividualAssignment($assignmentId,$userPrimeId,
            $userAccountId,$userSubAccountType);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual assignment";
                $response['error'] = true;
            }else{
                $response['individual_assignment'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual assignment";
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

$app->post('/api/assignment/selectAssignmentToAddStudents', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/assignment.php");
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
    $apiName = "selectAssignmentToAddStudents";
    $apiParent = "assignment";

    $assignment = new assignment();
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

        $result = $assignment->selectAssignmentToAddStudents($schoolId,$selectId);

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

$app->post('/api/assignment/getIndividualStudentAssignment', function ($request) {

    require_once(dirname(__FILE__)."/../tools/assignment.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__)."/../tools/subscription.php");

    $assignmentResultId = $request->getParsedBody()['assignment_result_id'];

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
    $apiName = "getIndividualStudentAssignment";
    $apiParent = "assignment";

    $assignment = new assignment();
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

        $result = $assignment->getIndividualStudentAssignment($assignmentResultId);

        if (isset($result)) {
            if(is_bool($result)){
                $response['error_message'] = "Could not find individual student assignment";
                $response['error'] = true;
            }else{
                $response['individual_student_assignment'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        }else{
            $response['error_message'] = "Could not find individual student assignment";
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