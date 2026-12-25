<?php
/**
 * Created by PhpStorm.
 * User: sneha
 * Date: 26-07-2016
 * Time: 02:40
 */

/// Create update exam
$app->post('/api/exams/createUpdateExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $examId = $request->getParsedBody()['exam_id'];
    $examType = $request->getParsedBody()['exam_type']; // teacher school
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $maxScore = $request->getParsedBody()['max_score'];
    $passingScore = $request->getParsedBody()['passing_score'];
    $examStartTime = $request->getParsedBody()['exam_start_time'];
    $examEndTime = $request->getParsedBody()['exam_end_time'];
    $questionPaperIsSet = $request->getParsedBody()['question_paper_is_set'];
    $questionPaperLink = $request->getParsedBody()['question_paper_link'];
    $solutionPaperLink = $request->getParsedBody()['solution_paper_link'];
    $useOutsideQuestions = $request->getParsedBody()['use_outside_questions'];
    $isPublic = $request->getParsedBody()['is_public'];
    $isMainExam = $request->getParsedBody()['is_main_exam'];
    $examMainId = $request->getParsedBody()['exam_main_id'];
    $examHasImage = $request->getParsedBody()['exam_has_image'];
    $examImageLink = $request->getParsedBody()['exam_image_link'];
    $examAbb = $request->getParsedBody()['exam_abb'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $hasHallTicket = $request->getParsedBody()['has_hall_ticket'];

    $awardAchievements = $request->getParsedBody()['award_achievements'];
    $firstPoints = $request->getParsedBody()['first_points'];
    $secondPoints = $request->getParsedBody()['second_points'];
    $thirdPoints = $request->getParsedBody()['third_points'];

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_id - " . $examId . ". exam_type - " . $examType . ". max_score - " . $maxScore .
        ". passing_score - " . $passingScore . ". exam_start_time - " . $examStartTime . ". exam_end_time - " . $examEndTime .
        ". question_paper_link - " . $questionPaperLink . ". solution_paper_link - " . $solutionPaperLink . ". is_main_exam - " . $isMainExam .
        ". exam_main_id - " . $examMainId . ". exam_has_image - " . $examHasImage . ". exam_image_link - " . $examImageLink .
        ". exam_abb - " . $examAbb . ". school_div_id - " . $schoolDivId . ". subject_id - " . $subjectId .
        ". school_id - " . $schoolId . ". title - " . $title . ". description - " . $description .
        ". is_deleted - " . $isDeleted;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateExam";
    $apiParent = "exam";

    $exam = new exam();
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
            $result = $exam->createExam($examType, $maxScore, $passingScore, $examStartTime,
                $examEndTime, $questionPaperLink, $solutionPaperLink,
                $isMainExam, $examMainId, $examHasImage, $examImageLink, $examAbb, $schoolDivId,
                $subjectId, $schoolId, $title, $isPublic, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $awardAchievements, $firstPoints, $secondPoints, $thirdPoints,
                $questionPaperIsSet, $useOutsideQuestions, $hasHallTicket);
        } else {
            /// Edit
            $result = $exam->updateExam($examId, $maxScore, $passingScore, $examStartTime,
                $examEndTime, $questionPaperLink, $isPublic, $solutionPaperLink, $examHasImage,
                $examImageLink, $examAbb, $title, $description, $isDeleted, $awardAchievements,
                $firstPoints, $secondPoints, $thirdPoints, $questionPaperIsSet, $useOutsideQuestions,
                $hasHallTicket);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Exam could not be created or updated";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Exam could not be created or updated";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Exam could not be created or updated";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// can be created by only school admin
$app->post('/api/exams/createUpdateMainExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $passingScore = $request->getParsedBody()['passing_score'];
    $examMainId = $request->getParsedBody()['exam_main_id'];
    $title = $request->getParsedBody()['title'];
    $description = $request->getParsedBody()['description'];
    $examMainAbb = $request->getParsedBody()['exam_main_abb'];
    $examMainHasImage = $request->getParsedBody()['exam_main_has_image'];
    $examMainImageLink = $request->getParsedBody()['exam_main_image_link'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $isPublic = $request->getParsedBody()['is_public'];
    $hasHallTicket = $request->getParsedBody()['has_hall_ticket'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $awardAchievements = $request->getParsedBody()['award_achievements'];
    $firstPoints = $request->getParsedBody()['first_points'];
    $secondPoints = $request->getParsedBody()['second_points'];
    $thirdPoints = $request->getParsedBody()['third_points'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". passing_score - " . $passingScore . ". exam_main_id - " . $examMainId .
        ". title - " . $title . ". description - " . $description . ". exam_main_abb - " . $examMainAbb .
        ". exam_main_has_image - " . $examMainHasImage . ". exam_main_image_link - " . $examMainImageLink . ". is_deleted - " . $isDeleted .
        ". school_id - " . $schoolId . ". school_div_id - " . $schoolDivId;


    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateMainExam";
    $apiParent = "exam";

    $exam = new exam();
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
            $result = $exam->createMainExam($isPublic, $passingScore, $title, $description,
                $examMainAbb, $examMainHasImage, $examMainImageLink,
                $schoolId, $schoolDivId, $userPrimeId, $userAccountId, $userSubAccountType, $awardAchievements,
                $firstPoints, $secondPoints, $thirdPoints, $hasHallTicket);
        } else {
            /// Edit
            $result = $exam->updateMainExam($isPublic, $examMainId, $passingScore, $title, $description,
                $examMainAbb, $examMainHasImage, $examMainImageLink, $isDeleted, $awardAchievements,
                $firstPoints, $secondPoints, $thirdPoints, $hasHallTicket);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Main exam could not be created or updated";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Main exam could not be created or updated";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Main exam could not be created or updated";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of My exams - use this for teacher student parent
$app->post('/api/exams/listOfMyExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfMyExams";
    $apiParent = "exam";

    // teacher - > class teacher main exam - upcoming - school and aya exam and conducted - school and aya .. exams created on teacher id

    $exam = new exam();
    $user = new user();
    $guardian = new guardian();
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

        switch ($userAccountType) {
            case "student": {
                $result = $exam->listOfStudentMyExams($schoolId, $userAccountId);
            }
                break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $exam->listOfStudentMyExams($schoolId, $studentId);
            }
                break;

            case "teacher": {
                $result = $exam->listOfTeacherMyExams($schoolId, $userAccountId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of your exams";
                $response['error'] = true;
            } else {
                $response['exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of your exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of exams
$app->post('/api/exams/listOfExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");
    require_once(dirname(__FILE__) . "/../tools/student.php");
    require_once(dirname(__FILE__) . "/../tools/guardian.php");

    $examMainId = $request->getParsedBody()['exam_main_id'];
    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $type = $request->getParsedBody()['type']; // all - school id .. schooldivId ... subject

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime . ". subject_id - " . $subjectId .
        ". school_id - " . $schoolId . ". school_div_id - " . $schoolDivId . ". type - " . $type;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfExams";
    $isDeleted = 0;

    $apiParent = "exam";

    $exam = new exam();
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

        switch ($userAccountType) {
            case "student"; {
                $result = $exam->listOfStudentExams($userAccountId, $schoolId);
            }
                break;

            case "guardian"; {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $exam->listOfStudentExams($studentId, $schoolId);
            }
                break;

            case "teacher"; {
                $result = $exam->listOfTeacherExams($userPrimeId, $userAccountId, $schoolId);
            }
                break;

            case "schooladmin"; {
                switch (strtolower($type)) {
                    case "exam_main": {
                        $result = $exam->listOfMainExamExams($isDeleted, $examMainId, $schoolId);
                    }
                        break;

                    case "school": {
                        $result = $exam->listOfSchoolExams($isDeleted, $schoolId);
                    }
                        break;

                    case "division": {
                        $result = $exam->listOfSchoolDivExams($isDeleted, $schoolDivId);
                    }
                        break;

                    case "subject": {
                        $result = $exam->listOfSubjectExams($isDeleted, $subjectId);
                    }
                        break;

                    case "schoolsubject": {
                        $result = $exam->listOfSchoolSubjectExams($isDeleted, $schoolId, $subjectId);
                    }
                        break;
                }
            }
                break;

            case "main"; {
                $result = $exam->listOfAllExams($isDeleted);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find list of exams";
                $response['error'] = true;
            } else {
                $response['exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of deleted exams
$app->post('/api/exams/listOfDeletedExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $subjectId = $request->getParsedBody()['subject_id'];
    $type = $request->getParsedBody()['type']; // all - school id .. schooldivId ... subject

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime . ". subject_id - " . $subjectId .
        ". school_id - " . $schoolId . ". school_div_id - " . $schoolDivId . ". type - " . $type;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedExams";
    $apiParent = "exam";
    $isDeleted = 1;

    $exam = new exam();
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

        switch (strtolower($type)) {
            case "all": {
                $result = $exam->listOfAllExams($isDeleted);
            }
                break;

            case "school": {
                $result = $exam->listOfSchoolExams($isDeleted, $schoolId);
            }
                break;

            case "division": {
                $result = $exam->listOfSchoolDivExams($isDeleted, $schoolDivId);
            }
                break;

            case "subject": {
                $result = $exam->listOfSubjectExams($isDeleted, $subjectId);
            }
                break;

            case "schoolsubject": {
                $result = $exam->listOfSchoolSubjectExams($isDeleted, $schoolId, $subjectId);
            }
                break;
        }


        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of exams";
                $response['error'] = true;
            } else {
                $response['list_of_exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Notify main exam
$app->post('/api/exams/notifyMainExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examMainId = $request->getParsedBody()['exam_main_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_main_id - " . $examMainId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "notifyMainExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->notifyMainExam($examMainId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['notify_main_exam'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not notify main exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not notify main exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not notify main exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Notify exam
$app->post('/api/exams/notifyExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examId = $request->getParsedBody()['exam_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_id - " . $examId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "notifyExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->notifyExam($examId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['notify_exam'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not notify exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not notify exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not notify exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

///  Notify Class Teacher main exam ( save in notifications )
$app->post('/api/exams/notifyClassTeacherMainExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examMainId = $request->getParsedBody()['exam_main_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_main_id - " . $examMainId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "notifyClassTeacherMainExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->notifyClassTeacherMainExam($examMainId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['notify_class_teacher_main_exam'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not notify class teacher main exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not notify class teacher main exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not notify class teacher main exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of exams
$app->post('/api/exams/listOfMainExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $type = $request->getParsedBody()['type']; // all - school id .. schooldivId

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". school_id - " . $schoolId . ". school_div_id - " . $schoolDivId . ". type - " . $type;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfMainExams";
    $isDeleted = 0;
    $apiParent = "exam";

    $exam = new exam();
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

        switch ($userAccountType) {
            case "student"; {
                $result = $exam->listOfStudentMainExams($userAccountId, $schoolId);
            }
                break;

            case "guardian"; {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $exam->listOfStudentMainExams($studentId, $schoolId);
            }
                break;

            case "teacher"; {
                $result = $exam->listOfClassTeacherMainExams($userAccountId, $schoolId);
            }
                break;

            case "schooladmin"; {
                switch (strtolower($type)) {
                    case "school": {
                        $result = $exam->listOfSchoolMainExams($isDeleted, $schoolId);
                    }
                        break;

                    case "division": {
                        $result = $exam->listOfSchoolDivMainExams($isDeleted, $schoolDivId);
                    }
                        break;
                }
            }
                break;

            case "main"; {
                $result = $exam->listOfAllMainExams($isDeleted);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result) === true) {
                $response['error_message'] = "Could not find list of exams";
                $response['error'] = true;
            } else {
                $response['main_exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of main exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of deleted exams
$app->post('/api/exams/listOfDeletedMainExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $schoolDivId = $request->getParsedBody()['school_div_id'];
    $type = $request->getParsedBody()['type']; // all - school id .. schooldivId

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". school_id - " . $schoolId . ". school_div_id - " . $schoolDivId . ". type - " . $type;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfDeletedMainExams";
    $isDeleted = 0;
    $apiParent = "exam";

    $exam = new exam();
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

        switch (strtolower($type)) {
            case "all": {
                $result = $exam->listOfAllMainExams($isDeleted);
            }
                break;

            case "school": {
                $result = $exam->listOfSchoolMainExams($isDeleted, $schoolId);
            }
                break;

            case "division": {
                $result = $exam->listOfSchoolDivMainExams($isDeleted, $schoolDivId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of main exams";
                $response['error'] = true;
            } else {
                $response['list_of_main_exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of main exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of exams in main exam
$app->post('/api/exams/listOfExamsInMainExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examMainId = $request->getParsedBody()['exam_main_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_main_id - " . $examMainId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfExamsInMainExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->listOfExamsInMainExam($examMainId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of main exams";
                $response['error'] = true;
            } else {
                $response['list_of_exams_in_main_exam'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of main exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// select main exam - use this for adding exam to main exam
$app->post('/api/exams/selectMainExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". school_id - " . $schoolId . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "selectMainExam";
    $apiParent = "exam";

    $exam = new exam();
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

        if (!strcasecmp($type, 'school') == 0) {
            $result = $exam->selectSchoolMainExam($schoolId);
        } else {
            $result = $exam->selectSchoolDivisionMainExam($schoolId, $selectId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of main exams";
                $response['error'] = true;
            } else {
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of main exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/selectExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". school_id - " . $schoolId . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "selectExam";
    $apiParent = "exam";

    $exam = new exam();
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

        if (strcasecmp($type, 'school') == 0) {
            $result = $exam->selectSchoolExam($schoolId);
        } else if (strcasecmp($type, 'teacher') == 0) {
            $result = $exam->selectTeacherExam($schoolId, $selectId);
        } else {
            $result = $exam->selectSchoolDivisionExam($schoolId, $selectId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of exams";
                $response['error'] = true;
            } else {
                $response['select'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of exams";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Create practice exam - if all_chapters = 0 .. then take to list of chapters after exam creation - .. fab button - chapter finalised
$app->post('/api/exams/createPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");
    require_once(dirname(__FILE__) . "/../tools/student.php");
    require_once(dirname(__FILE__) . "/../tools/classes.php");

    $subjectId = $request->getParsedBody()['subject_id'];
    $allChapters = $request->getParsedBody()['all_chapters'];
    $startTime = $request->getParsedBody()['start_time'];
    $endTime = $request->getParsedBody()['end_time']; /* replace by duration */
    $maxMarks = $request->getParsedBody()['max_marks'];
    $passingMarks = $request->getParsedBody()['passing_marks'];
    $isPrivate = $request->getParsedBody()['is_private'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". subject_id - " . $subjectId . ". all_chapters - " . $allChapters .
        ". start_time - " . $startTime . ". end_time - " . $endTime .
        ". max_marks - " . $maxMarks . ". passing_marks - " . $passingMarks . ". is_private - " . $isPrivate;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createPracticeExam";
    $apiParent = "exam";

    $exam = new exam();
    $user = new user();
    $student = new student();
    $classes = new classes();
    $guardian = new guardian();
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

        switch (strtolower($userAccountType)) {
            case "student": {
                $createdByStudentId = $userAccountId;
                $schoolClassId = $student->getSchoolClassIdFromStudentId($userAccountId);
                $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                $result = $exam->createPracticeExam($courseYearId, $subjectId, $allChapters, $startTime, $endTime,
                    $maxMarks, $passingMarks, $isPrivate, $createdByStudentId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;

            case "guardian": {
                $createdByStudentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolClassId = $student->getSchoolClassIdFromStudentId($createdByStudentId);
                $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                $result = $exam->createGuardianPracticeExam($courseYearId, $subjectId, $allChapters, $startTime, $endTime,
                    $maxMarks, $passingMarks, $isPrivate, $createdByStudentId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not create practice exam";
                $response['error'] = true;
            } else {
                $response['response_id'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not create practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/getIndividualExamPractice', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");
    require_once(dirname(__FILE__) . "/../tools/guardian.php");

    $examPracticeId = $request->getParsedBody()['exam_practice_id'];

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
    $apiName = "getIndividualExamPractice";
    $apiParent = "exam";

    $exam = new exam();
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

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        switch (strtolower($userAccountType)) {
            case "student": {
                if ($exam->checkIfStudentExistsNonDeletedInExamPracticeResultsFromExamPracticeId($userAccountId, $examPracticeId)) {
                    $examPracticeResultId = $exam->getNonDeletedExamPracticeResultIdFromStudentIdAndExamPracticeId($userAccountId, $examPracticeId);
                    $result = $exam->getIndividualExamPractice($examPracticeId, $userPrimeId,
                        $userAccountId, $userSubAccountType, $examPracticeResultId);
                } else {
                    $examPracticeResultId = 0;
                    $result = $exam->getIndividualExamPractice($examPracticeId, $userPrimeId,
                        $userAccountId, $userSubAccountType, $examPracticeResultId);
                }
            }
                break;

            case "guardian": {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                if ($exam->checkIfStudentExistsNonDeletedInExamPracticeResultsFromExamPracticeId($studentId, $examPracticeId)) {
                    $examPracticeResultId = $exam->getNonDeletedExamPracticeResultIdFromStudentIdAndExamPracticeId($studentId, $examPracticeId);
                    $result = $exam->getIndividualExamPractice($examPracticeId, $userPrimeId,
                        $userAccountId, $userSubAccountType, $examPracticeResultId);
                } else {
                    $examPracticeResultId = 0;
                    $result = $exam->getIndividualExamPractice($examPracticeId, $userPrimeId,
                        $userAccountId, $userSubAccountType, $examPracticeResultId);
                }
            }
                break;

            case "main": {
                $examPracticeResultId = 0;
                $result = $exam->getIndividualExamPractice($examPracticeId, $userPrimeId,
                    $userAccountId, $userSubAccountType, $examPracticeResultId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find individual exam practice";
                $response['error'] = true;
            } else {
                $response['individual_exam_practice'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find individual exam practice";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/getIndividualExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examId = $request->getParsedBody()['exam_id'];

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
    $apiName = "getIndividualExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->getIndividualExam($examId, $userPrimeId,
            $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find individual exam";
                $response['error'] = true;
            } else {
                $response['individual_exam'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find individual exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/getIndividualMainExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examMainId = $request->getParsedBody()['exam_main_id'];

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
    $apiName = "getIndividualMainExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->getIndividualMainExam($examMainId, $userPrimeId,
            $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find individual main exam";
                $response['error'] = true;
            } else {
                $response['individual_main_exam'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find individual main exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/updatePracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeId = $request->getParsedBody()['exam_practice_id'];
    $questionPaperIsSet = $request->getParsedBody()['question_paper_is_set'];
    $questionPaperLink = $request->getParsedBody()['question_paper_link'];
    $solutionPaperLink = $request->getParsedBody()['solution_paper_link'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". question_paper_is_set - " . $questionPaperIsSet . ". question_paper_link - " . $questionPaperLink .
        ". exam_practice_id - " . $examPracticeId . ". solution_paper_link - " . $solutionPaperLink;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "updatePracticeExam";
    $apiParent = "exam";

    $exam = new exam();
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

        switch (strtolower($userAccountType)) {
            case "main": {
                $result = $exam->updatePracticeExam($examPracticeId, $questionPaperIsSet, $questionPaperLink, $solutionPaperLink);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not update practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not update practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not update practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/joinPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeId = $request->getParsedBody()['exam_practice_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_id - " . $examPracticeId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "joinPracticeExam";
    $apiParent = "exam";

    $exam = new exam();
    $user = new user();
    $guardian = new guardian();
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

        switch (strtolower($userAccountType)) {
            case "student": {
                $studentId = $userAccountId;
                $result = $exam->joinPracticeExam($examPracticeId, $studentId, false, $userAccountId);
            }
                break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $exam->joinPracticeExam($examPracticeId, $studentId, true, $userAccountId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not join practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not join practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not join practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Leave practice exam - check if exam is private .. if exam is private - If private delete ... If it has only one user .. delete .. else just delete user
$app->post('/api/exams/leavePracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeId = $request->getParsedBody()['exam_practice_id'];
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_id - " . $examPracticeId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "leavePracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        switch (strtolower($userAccountType)) {
            case "student": {
                $result = $exam->leavePracticeExam($examPracticeResultId, $examPracticeId, $userAccountId);
            }
                break;

            case "guardian": {
                $result = $exam->leavePracticeExamGuardian($examPracticeResultId, $examPracticeId, $userAccountId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not leave practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not leave practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not leave practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Add chapter practice exam
$app->post('/api/exams/addChapterPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examId = $request->getParsedBody()['exam_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];
    $examPracticeId = $request->getParsedBody()['exam_practice_id'];
    $chapterId = $request->getParsedBody()['chapter_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_id - " . $examPracticeId . ". chapter_id - " . $chapterId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "addChapterPracticeExam";
    $apiParent = "exam";

    $exam = new exam();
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

        if ($isPracticeExam == null) {
            $isPracticeExam = 0;
        }

        $result = $exam->addChapterPracticeExam($examPracticeId, $chapterId, $isPracticeExam, $examId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Add chapter practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Add chapter practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Add chapter practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Remove chapter practice exam
$app->post('/api/exams/removeChapterPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeChapterId = $request->getParsedBody()['exam_practice_chapter_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType .
        ". is_prime - " . $isPrime . ". exam_practice_chapter_id - " . $examPracticeChapterId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "removeChapterPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->removeChapterPracticeExam($examPracticeChapterId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Add chapter practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Add chapter practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not remove chapter from practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Chapters finalised for exam practice exam /* Warn users that they have 1 week before exam start date to finalise chapter addition or else exam will be deleted*/
$app->post('/api/exams/chaptersFinalisedForPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examId = $request->getParsedBody()['exam_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];
    $examPracticeId = $request->getParsedBody()['exam_practice_id'];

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "chaptersFinalisedForPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        if ($isPracticeExam == null) {
            $isPracticeExam = 1;
        }

        if ($isPracticeExam > 0) {
            $result = $exam->chaptersFinalisedForPracticeExam($examPracticeId);
        } else {
            $result = $exam->chaptersFinalisedForExam($examId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not finalise chapters for exam. Try again";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not finalise chapters for exam. Try again";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not finalise chapters for exam. Try again";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of chapters practice exam
$app->post('/api/exams/listOfChaptersPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examId = $request->getParsedBody()['exam_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];
    $examPracticeId = $request->getParsedBody()['exam_practice_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_id - " . $examPracticeId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfChaptersPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        if ($isPracticeExam == null) {
            $isPracticeExam = 1;
        }

        if ($isPracticeExam > 0) {
            $result = $exam->listOfChaptersPracticeExam($examPracticeId);
        } else {
            $result = $exam->listOfChaptersExam($examId);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of chapters of practice exam";
                $response['error'] = true;
            } else {
                $response['chapters'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of chapters of practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of students practice exam
$app->post('/api/exams/listOfStudentsPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeId = $request->getParsedBody()['exam_practice_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_id - " . $examPracticeId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfStudentsPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->listOfStudentsPracticeExam($examPracticeId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of students of practice exam";
                $response['error'] = true;
            } else {
                $response['students'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of students of practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of available practice exam
$app->post('/api/exams/listOfAvailablePracticeExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfAvailablePracticeExams";

    $apiParent = "exam";

    $exam = new exam();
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

        switch (strtolower($userAccountType)) {
            case "student": {
                $result = $exam->listOfAvailablePracticeExams($userAccountId);
            }
                break;

            case "guardian": {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $exam->listOfAvailablePracticeExams($studentId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of available practice exam";
                $response['error'] = true;
            } else {
                $response['exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of available practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of my created practice exam
$app->post('/api/exams/listOfMyCreatedPracticeExams', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfMyCreatedPracticeExams";

    $apiParent = "exam";

    $exam = new exam();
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

        switch (strtolower($userAccountType)) {
            case "student": {
                $result = $exam->listOfMyCreatedPracticeExams($userAccountId);
            }
                break;

            case "guardian": {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $result = $exam->listOfMyCreatedPracticeExams($studentId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of my created practice exam";
                $response['error'] = true;
            } else {
                $response['exams'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of my created practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of student answer images practice exam
$app->post('/api/exams/listOfStudentAnswerImagesPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_result_id - " . $examPracticeResultId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfStudentAnswerImagesPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->listOfStudentAnswerImagesPracticeExam($examPracticeResultId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of student answer images practice exam";
                $response['error'] = true;
            } else {
                $response['images'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of student answer images practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of student result images practice exam
$app->post('/api/exams/listOfStudentResultImagesPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_result_id - " . $examPracticeResultId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfStudentResultImagesPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->listOfStudentResultImagesPracticeExam($examPracticeResultId,
            $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of student result images practice exam";
                $response['error'] = true;
            } else {
                $response['images'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of student result images practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// add student answer images practice exam
$app->post('/api/exams/addStudentAnswerImagePracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeResultId = $request->getParsedBody()['exam_practice_result_id'];
    $studentAnswerImageLink = $request->getParsedBody()['student_answer_image_link'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_result_id - " . $examPracticeResultId . ". student_answer_image_link - " . $studentAnswerImageLink;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "addStudentAnswerImagePracticeExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->addStudentAnswerImagePracticeExam($studentAnswerImageLink, $examPracticeResultId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not add student answer image to practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not add student answer image to practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not add student answer image to practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// remove student answer images practice exam
$app->post('/api/exams/removeStudentAnswerImagePracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeStudentSubmissionImageId = $request->getParsedBody()['exam_practice_student_submission_image_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_student_submission_image_id - " . $examPracticeStudentSubmissionImageId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "removeStudentAnswerImagePracticeExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->removeStudentAnswerImagePracticeExam($examPracticeStudentSubmissionImageId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not remove student answer image from practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not remove student answer image from practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not remove student answer image from practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/listOfTeacherStudentListPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeId = $request->getParsedBody()['exam_practice_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_id - " . $examPracticeId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTeacherStudentStudentListPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->listOfTeacherStudentListPracticeExam($examPracticeId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could load list of teacher student list of practice exam";
                $response['error'] = true;
            } else {
                $response['list_of_teacher_student_list_practice_exam'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could load list of teacher student list of practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of teacher student answer images practice exam /* Put small header counting total marks awarded */
$app->post('/api/exams/listOfTeacherStudentAnswerImagesPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_result_id - " . $examPracticeResultId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfTeacherStudentAnswerImagesPracticeExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->listOfTeacherStudentAnswerImagesPracticeExam($examPracticeResultId);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could load list of teacher student answer images of practice exam";
                $response['error'] = true;
            } else {
                $response['images'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could load list of teacher student answer images of practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// add teacher student answer images practice exam  /* When all images have marks and total marks less than max marks
///  .. make fab button appear .. leave comment and/or upload result .. notify student */
$app->post('/api/exams/addTeacherStudentAnswerImagePracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeStudentSubmissionImageId = $request->getParsedBody()['exam_practice_student_submission_image_id'];
    $marks = $request->getParsedBody()['marks'];
    $marksSet = $request->getParsedBody()['marks_set'];
    $link = $request->getParsedBody()['link'];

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "addTeacherStudentAnswerImagePracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->addTeacherStudentAnswerImagePracticeExam($examPracticeStudentSubmissionImageId, $marks, $marksSet, $link);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['add_teacher_student_answer_image_practice_exam'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not add teacher student answer image to practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not add teacher student answer image to practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not add teacher student answer image to practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// remove teacher student answer images practice exam
$app->post('/api/exams/removeTeacherStudentAnswerImagePracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeStudentSubmissionImageId = $request->getParsedBody()['exam_practice_student_submission_image_id'];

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
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "removeTeacherStudentAnswerImagePracticeExam";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->removeTeacherStudentAnswerImagePracticeExam($examPracticeStudentSubmissionImageId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['remove_teacher_student_answer_image_practice_exam'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could upload teacher result of practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could upload teacher result of practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not remove teacher student answer image from practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// teacher upload result practice exam
$app->post('/api/exams/teacherUploadResultPracticeExam', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $examPracticeResultId = $request->getParsedBody()['exam_practice_result_id'];
    $teacherHasCommented = $request->getParsedBody()['teacher_has_commented'];
    $teacherCommentTitle = $request->getParsedBody()['teacher_comment_title'];
    $teacherCommentDescription = $request->getParsedBody()['teacher_comment_description'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_practice_result_id - " . $examPracticeResultId . ". teacher_has_commented - " . $teacherHasCommented .
        ". teacher_comment_title - " . $teacherCommentTitle . ". teacher_comment_description - " . $teacherCommentDescription;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "teacherUploadResultPracticeExam";

    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->teacherUploadResultPracticeExam($examPracticeResultId, $teacherHasCommented, $teacherCommentTitle, $teacherCommentDescription);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could upload teacher result of practice exam";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could upload teacher result of practice exam";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could upload teacher result of practice exam";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of teacher student answer images practice exam /* Put small header counting total marks awarded */
$app->post('/api/exams/examsAndResults', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "examsAndResults";
    $apiParent = "exam";

    $exam = new exam();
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

        switch ($userAccountType) {
            case "teacher": {
                $result = $exam->examsAndResultsTeacher($userPrimeId, $userAccountId, $schoolId);
            }
                break;

            case "principal":
            case "trustee":
            case "schooladmin": {
                $result = $exam->examsAndResultsPrincipal($schoolId);
            }
                break;
        }

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could load list of exams and results";
                $response['error'] = true;
            } else {
                $response['e_and_r'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could load list of exams and results";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// create question bank
$app->post('/api/exams/createUpdateQuestionBankQuestion', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $questionBankId = $request->getParsedBody()['question_bank_id'];

    $chapterId = $request->getParsedBody()['chapter_id'];
    $isPublic = $request->getParsedBody()['is_public'];
    $isDeleted = $request->getParsedBody()['is_deleted'];
    $difficulty = $request->getParsedBody()['difficulty'];
    $timeNeeded = $request->getParsedBody()['time_needed'];
    $questionHasText = $request->getParsedBody()['question_has_text'];
    $questionText = $request->getParsedBody()['question_text'];
    $answerText = $request->getParsedBody()['answer_text'];
    $answerHasText = $request->getParsedBody()['answer_has_text'];
    $questionHasImage = $request->getParsedBody()['question_has_image'];
    $questionImageLink = $request->getParsedBody()['question_image_link'];
    $answerHasImage = $request->getParsedBody()['answer_has_image'];
    $answerImageLink = $request->getParsedBody()['answer_image_link'];
    $isMultipleChoice = $request->getParsedBody()['is_multiple_choice'];
    $hasChoiceOne = $request->getParsedBody()['has_choice_one'];
    $hasChoiceTwo = $request->getParsedBody()['has_choice_two'];
    $hasChoiceThree = $request->getParsedBody()['has_choice_three'];
    $hasChoiceFour = $request->getParsedBody()['has_choice_four'];
    $choiceOneText = $request->getParsedBody()['choice_one_text'];
    $choiceTwoText = $request->getParsedBody()['choice_two_text'];
    $choiceThreeText = $request->getParsedBody()['choice_three_text'];
    $choiceFourText = $request->getParsedBody()['choice_four_text'];
    $choiceOneIsAnswer = $request->getParsedBody()['choice_one_is_answer'];
    $choiceTwoIsAnswer = $request->getParsedBody()['choice_two_is_answer'];
    $choiceThreeIsAnswer = $request->getParsedBody()['choice_three_is_answer'];
    $choiceFourIsAnswer = $request->getParsedBody()['choice_four_is_answer'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". is_deleted - " . $isDeleted . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createUpdateQuestionBankQuestion";
    $apiParent = "exam";

    $exam = new exam();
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
            $result = $exam->createQuestionBankQuestion($chapterId, $isPublic, $difficulty,
                $timeNeeded, $questionHasText, $questionText, $answerText, $answerHasText, $questionHasImage,
                $questionImageLink, $answerHasImage, $answerImageLink, $isMultipleChoice, $hasChoiceOne,
                $hasChoiceTwo, $hasChoiceThree, $hasChoiceFour, $choiceOneText, $choiceTwoText,
                $choiceThreeText, $choiceFourText, $choiceOneIsAnswer, $choiceTwoIsAnswer,
                $choiceThreeIsAnswer, $choiceFourIsAnswer, $schoolId, $userPrimeId,
                $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $result = $exam->updateQuestionBankQuestion($questionBankId, $isPublic, $difficulty, $timeNeeded,
                $questionHasText, $questionText, $answerText, $answerHasText,
                $questionHasImage, $questionImageLink, $answerHasImage,
                $answerImageLink, $isMultipleChoice, $hasChoiceOne, $hasChoiceTwo,
                $hasChoiceThree, $hasChoiceFour, $choiceOneText, $choiceTwoText,
                $choiceThreeText, $choiceFourText, $choiceOneIsAnswer,
                $choiceTwoIsAnswer, $choiceThreeIsAnswer, $choiceFourIsAnswer,
                $schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Question bank question could not be created or updated";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Question bank question could not be created or updated";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Question bank question could not be created or updated";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of question banks
$app->post('/api/exams/listOfQuestionBanks', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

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
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". type - " . $type . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfQuestionBanks";

    $apiParent = "exam";

    $exam = new exam();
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

        switch ($type) {
            case "my": {
                $result = $exam->listOfMyQuestionBankQuestions($schoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "subject": {
                $result = $exam->listOfSubjectQuestionBankQuestions($selectId, $schoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "chapter": {
                $result = $exam->listOfChapterQuestionBankQuestions($selectId, $schoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;

            case "my_subject": {
                $result = $exam->listOfMySubjectQuestionBankQuestions($selectId, $schoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
            }
                break;
        }


        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of questions";
                $response['error'] = true;
            } else {
                $response['questions'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find list of questions";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// generateExamQuestions
$app->post('/api/exams/generateExamQuestions', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];
    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $examId = $request->getParsedBody()['exam_id'];
    $useOutsideQuestions = $request->getParsedBody()['use_outside_questions'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". exam_id - " . $examId . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "generateExamQuestions";
    $apiParent = "exam";

    $exam = new exam();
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
            $result = $exam->generateExamQuestionPaper($examId, $useOutsideQuestions, $userPrimeId,
                $userAccountId, $userSubAccountType);
        } else {
            /// Edit
            $questionPaperId = 0;
            if ($isPracticeExam > 0) {
                if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                    $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                    $questionPaperExists = true;
                } else {
                    $questionPaperExists = false;
                }
            } else {
                if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                    $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                    $questionPaperExists = true;
                } else {
                    $questionPaperExists = false;
                }
            }

            if ($questionPaperExists) {
                $result = $exam->regenerateExamQuestionPaper($questionPaperId, $useOutsideQuestions);
            }
        }

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not generate exam questions";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not generate exam questions";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not generate exam questions";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// createRemoveQuestionPaperSection
$app->post('/api/exams/createRemoveQuestionPaperSection', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $type = $request->getParsedBody()['type'];

    $questionPaperSectionId = $request->getParsedBody()['question_paper_section_id'];

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];
    $minDifficulty = $request->getParsedBody()['min_difficulty'];
    $maxDifficulty = $request->getParsedBody()['max_difficulty'];
    $number = $request->getParsedBody()['number'];
    $hasMultipleChoice = $request->getParsedBody()['has_multiple_choice'];
    $marks = $request->getParsedBody()['marks'];
    $timeNeeded = $request->getParsedBody()['time_needed']; // in minutes * 60
    $numberOfQuestions = $request->getParsedBody()['number_of_questions'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". question_paper_section_id - " . $questionPaperSectionId . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "createRemoveQuestionPaperSection";
    $apiParent = "exam";

    $exam = new exam();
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
            $questionPaperId = 0;
            if ($isPracticeExam > 0) {
                if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                    $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                    $questionPaperExists = true;
                } else {
                    $questionPaperExists = false;
                }
            } else {
                if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                    $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                    $questionPaperExists = true;
                } else {
                    $questionPaperExists = false;
                }
            }

            if ($questionPaperExists) {
                $result = $exam->createQuestionPaperSection($questionPaperId, $minDifficulty, $maxDifficulty, $number,
                    $hasMultipleChoice, $marks, $timeNeeded, $numberOfQuestions);
            }
        } else {
            /// Edit
            $questionPaperExists = true;
            $result = $exam->removeQuestionPaperSection($questionPaperSectionId);
        }

        if ($questionPaperExists) {
            if (isset($result)) {
                if (is_bool($result)) {
                    if ($result) {
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    } else {
                        $response['error_message'] = "Could not create/update question paper sections";
                        $response['error'] = true;
                    }
                } else {
                    $response['error_message'] = "Could not create/update question paper sections";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not create/update question paper sections";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Question paper does not exists";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// removeQuestionPaperQuestion
$app->post('/api/exams/removeQuestionPaperQuestion', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $questionPaperQuestionId = $request->getParsedBody()['question_paper_question_id'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". question_paper_question_id - " . $questionPaperQuestionId . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "removeQuestionPaperQuestion";
    $apiParent = "exam";

    $exam = new exam();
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

        $result = $exam->removeQuestionPaperQuestion($questionPaperQuestionId);

        if (isset($result)) {
            if (is_bool($result)) {
                if ($result) {
                    $response['response'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                } else {
                    $response['error_message'] = "Could not remove question paper question";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not remove question paper question";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Could not remove question paper question";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// makeQuestionPaper
$app->post('/api/exams/makeQuestionPaper', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". select_id - " . $selectId . ". school_id - " . $schoolId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "makeQuestionPaper";
    $apiParent = "exam";

    $exam = new exam();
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

        $questionPaperId = 0;
        if ($isPracticeExam > 0) {
            if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        } else {
            if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        }

        if ($questionPaperExists) {
            $result = $exam->makeQuestionPaper($questionPaperId, $schoolId);
        }

        if ($questionPaperExists) {
            if (isset($result)) {
                if (is_bool($result)) {
                    if ($result) {
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    } else {
                        $response['error_message'] = "Please finalize exam chapters before generating questions !";
                        $response['error'] = true;
                    }
                } else {
                    if ($result == 0) {
                        $response['error_message'] = "Running out of time in one section please check and change section settings";
                        $response['error'] = true;
                    } else if ($result == 1) {
                        $response['error_message'] = "Chapters not added. Add chapters and then generate question";
                        $response['error'] = true;
                    } else if ($result == 2) {
                        $response['error_message'] = "Out of questions please change parameters and try again";
                        $response['error'] = true;
                    } else if ($result == 3) {
                        $response['error_message'] = "Running out of marks please check and change section settings";
                        $response['error'] = true;
                    } else {
                        $response['error_message'] = "Could not create question paper questions";
                        $response['error'] = true;
                    }
                }
            } else {
                $response['error_message'] = "Could not create question paper questions";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Question paper does not exists";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

$app->post('/api/exams/getIndividualQuestionBankQuestion', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $questionBankId = $request->getParsedBody()['question_bank_id'];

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
    $apiName = "getIndividualQuestionBankQuestion";
    $apiParent = "exam";

    $subscription = new subscription();
    $exam = new exam();
    $user = new user();
    $start = microtime(true);

    $publicApiTokenValid = $user->isApiTokenValidNew($userSubAccountType, $userId, $publicApiToken, $apiParent, $apiName);
    header('Content-Type: application/json');

    if (!strcasecmp($publicApiTokenValid, 'false') == 0) {
        // Do stuff here
        if ($isPrime) {
            $user->apiPrimeLog($publicApiTokenValid, $userPrimeId, $variables, $userAccountId, $userSubAccountType, $schoolId, $apiParent);
        }

        $result = $exam->getIndividualQuestionBankQuestion($questionBankId,
            $userPrimeId, $userAccountId, $userSubAccountType);

        if (isset($result)) {
            if (is_bool($result)) {
                $response['error_message'] = "Could not find question";
                $response['error'] = true;
            } else {
                $response['individual_question'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Could not find question";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of question paper sections
$app->post('/api/exams/listOfQuestionPaperSections', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". is_practice_exam - " . $isPracticeExam . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfQuestionPaperSections";

    $apiParent = "exam";

    $exam = new exam();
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

        $questionPaperId = 0;
        if ($isPracticeExam > 0) {
            if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        } else {
            if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        }

        if ($questionPaperExists) {
            $result = $exam->listOfQuestionPaperSectionsFromQuestionPaperId($questionPaperId);

            if (is_bool($result)) {
                $response['error_message'] = "Could not find list of sections";
                $response['error'] = true;
            } else {
                $response['sections'] = $result;
                $response['error_message'] = "None";
                $response['error'] = false;
            }
        } else {
            $response['error_message'] = "Create question paper first";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// List of question of question paper
$app->post('/api/exams/listOfQuestionsOfQuestionPaper', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". is_practice_exam - " . $isPracticeExam . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "listOfQuestionsOfQuestionPaper";

    $apiParent = "exam";

    $exam = new exam();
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

        $questionPaperId = 0;
        if ($isPracticeExam > 0) {
            if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        } else {
            if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        }

        if ($questionPaperExists) {
            $result = $exam->listOfQuestionsOfQuestionPaper($questionPaperId, $schoolId);
        }


        if ($questionPaperExists) {
            if (isset($result)) {
                if (is_bool($result)) {
                    $response['error_message'] = "Could not find list of questions";
                    $response['error'] = true;
                } else {
                    $response['questions'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            } else {
                $response['error_message'] = "Could not find list of questions";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Create question paper first";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Question Paper Question Sheet Download ...
$app->post('/api/exams/questionPaperQuestionSheetDownload', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". is_practice_exam - " . $isPracticeExam . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "questionPaperQuestionSheetDownload";

    $apiParent = "exam";

    $exam = new exam();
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

        $questionPaperId = 0;
        if ($isPracticeExam > 0) {
            if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        } else {
            if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        }

        if ($questionPaperExists) {
            $result = $exam->questionPaperQuestionSheetDownloadFromQuestionPaperId($questionPaperId);
        }


        if ($questionPaperExists) {
            if (isset($result)) {
                if (is_bool($result)) {
                    $response['error_message'] = "Could not find question sheet link";
                    $response['error'] = true;
                } else {
                    $response['link'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            } else {
                $response['error_message'] = "Could not find question sheet link";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Create question paper first";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// Question Paper Answer Sheet Download
$app->post('/api/exams/questionPaperAnswerSheetDownload', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". is_practice_exam - " . $isPracticeExam . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "questionPaperAnswerSheetDownload";

    $apiParent = "exam";

    $exam = new exam();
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

        $questionPaperId = 0;
        if ($isPracticeExam > 0) {
            if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        } else {
            if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        }

        if ($questionPaperExists) {
            $result = $exam->questionPaperAnswerSheetDownloadFromQuestionPaperId($questionPaperId);
        }


        if ($questionPaperExists) {
            if (isset($result)) {
                if (is_bool($result)) {
                    $response['error_message'] = "Could not find question sheet link";
                    $response['error'] = true;
                } else {
                    $response['link'] = $result;
                    $response['error_message'] = "None";
                    $response['error'] = false;
                }
            } else {
                $response['error_message'] = "Could not find question sheet link";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Create question paper first";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

/// acceptAndSetQuestionPaper
$app->post('/api/exams/acceptAndSetQuestionPaper', function ($request) {

    require_once(dirname(__FILE__) . "/../tools/exam.php");
    require_once(dirname(__FILE__) . "/../tools/user.php");
    require_once(dirname(__FILE__) . "/../tools/subscription.php");

    $selectId = $request->getParsedBody()['select_id'];
    $isPracticeExam = $request->getParsedBody()['is_practice_exam'];

    $userId = $request->getParsedBody()['user_id'];
    $userPrimeId = $request->getParsedBody()['user_prime_id'];
    $userAccountId = $request->getParsedBody()['user_account_id'];
    $userSubAccountType = $request->getParsedBody()['user_sub_account_type'];
    $publicApiToken = $request->getParsedBody()['public_api_token'];
    $isPrime = $request->getParsedBody()['is_prime'];
    $isCompressed = $request->getParsedBody()['is_compressed'];
    $schoolId = $request->getParsedBody()['school_id'];

    $variables = "public_api_token - " . $publicApiToken . ". user_prime_id - " . $userPrimeId . ". user_account_id - " . $userAccountId .
        ". user_id - " . $userId . ". user_sub_account_type - " . $userSubAccountType . ". is_prime - " . $isPrime .
        ". is_practice_exam - " . $isPracticeExam . ". select_id - " . $selectId;

    $response = array();
    $errorMessage = "none";
    $error = false;
    $response['error_message'] = $errorMessage;
    $response['error'] = $error;
    $apiName = "acceptAndSetQuestionPaper";

    $apiParent = "exam";

    $exam = new exam();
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

        $questionPaperId = 0;
        if ($isPracticeExam > 0) {
            if ($exam->checkIfQuestionPaperIdExistsFromExamPracticeId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamPracticeId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        } else {
            if ($exam->checkIfQuestionPaperIdExistsFromExamId($selectId)) {
                $questionPaperId = $exam->getQuestionPaperIdFromExamId($selectId);
                $questionPaperExists = true;
            } else {
                $questionPaperExists = false;
            }
        }

        if ($questionPaperExists) {
            $result = $exam->acceptAndSetQuestionPaper($questionPaperId, $selectId, $isPracticeExam);
        }


        if ($questionPaperExists) {
            if (isset($result)) {
                if (is_bool($result)) {
                    if ($result) {
                        $response['response'] = $result;
                        $response['error_message'] = "None";
                        $response['error'] = false;
                    } else {
                        $response['error_message'] = "Could not set question paper. Please check your sections and try again !";
                        $response['error'] = true;
                    }
                } else {
                    $response['error_message'] = "Could not set question paper. Please check your sections and try again !";
                    $response['error'] = true;
                }
            } else {
                $response['error_message'] = "Could not set question paper. Please check your sections and try again !";
                $response['error'] = true;
            }
        } else {
            $response['error_message'] = "Create question paper first";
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
        $subscription->addToNumberOfApiCalls($schoolId, $userSubAccountType, $userId);
        $subscription->addToSizeOfApiCalls($schoolId, $apiResponseSize, $userSubAccountType, $userId);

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

