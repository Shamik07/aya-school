<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class review
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'guardian.php';
        require_once 'student.php';
        require_once 'classes.php';
        require_once 'subject.php';
        require_once 'chapter.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createReview($subjectId, $chapterId, $answerHasText, $questionHasText,
                                 $answerHasImage, $questionHasImage, $answerText, $questionText,
                                 $answerImageLink, $questionImageLink, $userPrimeId, $userAccountId,
                                 $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO review (subject_id, chapter_id, is_deleted, answer_has_text, answer_has_image, 
                question_has_image,question_has_text,answer_text,question_text,answer_image_link,question_image_link,created_by_user_prime_id,
                created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified, fav_count) 
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $favCount = 0;
            $stmt->bind_param("iiiiiiissssiisssi", $subjectId, $chapterId, $isDeleted, $answerHasText, $answerHasImage, $questionHasImage,
                $questionHasText, $answerText, $questionText, $answerImageLink, $questionImageLink, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $favCount);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateReview($reviewId, $subjectId, $chapterId,
                                 $answerHasText, $questionHasText, $answerHasImage, $questionHasImage,
                                 $answerText, $questionText, $answerImageLink, $questionImageLink,
                                 $isDeleted, $userPrimeId, $userAccountId,
                                 $userSubAccountType)
    {
        try {

            $stmt = $this->con->prepare("UPDATE review SET subject_id = ?, chapter_id = ?, is_deleted = ?,
            answer_has_text = ?,answer_has_image = ?,answer_text = ?,answer_image_link = ?,
            question_has_text = ?,question_has_image = ?,question_text = ?,question_image_link = ?,
            created_by_user_prime_id = ?, created_by_user_account_id = ?, created_by_user_sub_account_type = ?,date_modified = ? 
            WHERE review.review_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("iiiiissiissiissi", $subjectId, $chapterId, $isDeleted, $answerHasText, $answerHasImage,
                $answerText,$answerImageLink,$questionHasText,$questionHasImage,$questionText,$questionImageLink,
                $userPrimeId,$userAccountId, $userSubAccountType, $dateModified, $reviewId);
            //Executing the statement
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function favReview($reviewId, $userPrimeId, $userAccountId,
                              $userSubAccountType)
    {
        if($this->userExistsInReviewFav($reviewId,$userPrimeId,$userAccountId,$userSubAccountType)){
            $reviewFavoriteId = $this->getReviewFavoriteIdFromReviewIdAndUserDetails($reviewId, $userPrimeId, $userAccountId, $userSubAccountType);
            $isDeleted = $this->getIsDeletedFromReviewFavoriteId($reviewFavoriteId);
            if($isDeleted > 0){
                $isDeleted = 0;
                if($this->setIsDeletedFromReviewFavoriteId($reviewFavoriteId,$isDeleted)){
                    return true;
                }else{
                    return false;
                }
            }else{
                $isDeleted = 1;
                if($this->setIsDeletedFromReviewFavoriteId($reviewFavoriteId,$isDeleted)){
                    return true;
                }else{
                    return false;
                }
            }
        }else{
            $isDeleted = 0;
            $chapterId = $this->getChapterIdFromReviewId($reviewId);
            $subjectId = $this->getSubjectIdFromReviewId($reviewId);
            $stmt = $this->con->prepare("insert into review_favorites (review_id,chapter_id,subject_id,user_prime_id, user_account_id, user_sub_account_type, is_deleted, 
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?)");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiisiss", $reviewId,$chapterId,$subjectId,$userPrimeId,
                $userAccountId,$userSubAccountType,$isDeleted,$dateCreated,$dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }
    }

    public function getChapterReview($chapterId,$userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfReviews = "SELECT review_id,question_has_text,question_text,question_has_image,question_image_link,
            answer_has_text,answer_text, answer_has_image,answer_image_link FROM review where is_deleted = $isDeleted 
            and chapter_id = $chapterId ORDER BY fav_count DESC;";
            $responseListOfReviews = array();
            $resultListOfReviews = mysqli_query($this->con, $queryListOfReviews);
            while ($row = mysqli_fetch_array($resultListOfReviews)) {

                $reviewId = $row['review_id'];
                $questionHasText = $row['question_has_text'];
                $questionText = $row['question_text'];
                $questionHasImage = $row['question_has_image'];
                $questionImageLink = $row['question_image_link'];
                $answerHasText = $row['answer_has_text'];
                $answerText = $row['answer_text'];
                $answerHasImage = $row['answer_has_image'];
                $answerImageLink = $row['answer_image_link'];

                $hasFav = $this->hasFavReview($reviewId,$userPrimeId,$userAccountId,$userSubAccountType);
                array_push($responseListOfReviews, array(
                    '1' => $reviewId,
                    '2' => $questionHasText,
                    '3' => $questionText,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,
                    '6' => $answerHasText,
                    '7' => $answerText,
                    '8' => $answerHasImage,
                    '9' => $answerImageLink,
                    'a' => $hasFav
                ));
            }

            if (isset($responseListOfReviews)) {
                return $responseListOfReviews;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectReview($subjectId,$userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfReviews = "SELECT review_id,question_has_text,question_text,question_has_image,question_image_link,
            answer_has_text,answer_text, answer_has_image,answer_image_link FROM review where is_deleted = $isDeleted 
            and subject_id = $subjectId ORDER BY fav_count DESC;";
            $responseListOfReviews = array();
            $resultListOfReviews = mysqli_query($this->con, $queryListOfReviews);
            while ($row = mysqli_fetch_array($resultListOfReviews)) {
                $reviewId = $row['review_id'];
                $questionHasText = $row['question_has_text'];
                $questionText = $row['question_text'];
                $questionHasImage = $row['question_has_image'];
                $questionImageLink = $row['question_image_link'];
                $answerHasText = $row['answer_has_text'];
                $answerText = $row['answer_text'];
                $answerHasImage = $row['answer_has_image'];
                $answerImageLink = $row['answer_image_link'];

                $hasFav = $this->hasFavReview($reviewId,$userPrimeId,$userAccountId,$userSubAccountType);
                array_push($responseListOfReviews, array(
                    '1' => $reviewId,
                    '2' => $questionHasText,
                    '3' => $questionText,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,
                    '6' => $answerHasText,
                    '7' => $answerText,
                    '8' => $answerHasImage,
                    '9' => $answerImageLink,
                    'a' => $hasFav
                ));
            }

            if (isset($responseListOfReviews)) {
                return $responseListOfReviews;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFavChapterReview($chapterId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfReviews = "SELECT review_id FROM review_favorites where is_deleted = $isDeleted 
            and chapter_id = $chapterId and user_prime_id = $userPrimeId
            and user_account_id = $userAccountId and user_sub_account_type = '$userSubAccountType' 
            ORDER BY date_modified DESC;";
            $responseListOfReviews = array();
            $resultListOfReviews = mysqli_query($this->con, $queryListOfReviews);
            while ($row = mysqli_fetch_array($resultListOfReviews)) {
                $reviewId = $row['review_id'];

                $questionHasText = $this->getQuestionHasTextFromReviewId($reviewId);
                $questionText = $this->getQuestionTextFromReviewId($reviewId);
                $questionHasImage = $this->getQuestionHasImageFromReviewId($reviewId);
                $questionImageLink = $this->getQuestionImageLinkFromReviewId($reviewId);
                $answerHasText = $this->getAnswerHasTextFromReviewId($reviewId);
                $answerText = $this->getAnswerTextFromReviewId($reviewId);
                $answerHasImage = $this->getAnswerHasImageFromReviewId($reviewId);
                $answerImageLink = $this->getAnswerImageLinkFromReviewId($reviewId);
                $hasFav = 1;

                array_push($responseListOfReviews, array(
                    '1' => $reviewId,
                    '2' => $questionHasText,
                    '3' => $questionText,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,
                    '6' => $answerHasText,
                    '7' => $answerText,
                    '8' => $answerHasImage,
                    '9' => $answerImageLink,
                    'a' => $hasFav
                ));
            }

            if (isset($responseListOfReviews)) {
                return $responseListOfReviews;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFavSubjectReview($subjectId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $queryListOfReviews = "SELECT review_id FROM review_favorites where is_deleted = $isDeleted 
            and subject_id = $subjectId and user_prime_id = $userPrimeId
            and user_account_id = $userAccountId and user_sub_account_type = '$userSubAccountType' 
            ORDER BY date_modified DESC;";
            $responseListOfReviews = array();
            $resultListOfReviews = mysqli_query($this->con, $queryListOfReviews);
            while ($row = mysqli_fetch_array($resultListOfReviews)) {
                $reviewId = $row['review_id'];

                $questionHasText = $this->getQuestionHasTextFromReviewId($reviewId);
                $questionText = $this->getQuestionTextFromReviewId($reviewId);
                $questionHasImage = $this->getQuestionHasImageFromReviewId($reviewId);
                $questionImageLink = $this->getQuestionImageLinkFromReviewId($reviewId);
                $answerHasText = $this->getAnswerHasTextFromReviewId($reviewId);
                $answerText = $this->getAnswerTextFromReviewId($reviewId);
                $answerHasImage = $this->getAnswerHasImageFromReviewId($reviewId);
                $answerImageLink = $this->getAnswerImageLinkFromReviewId($reviewId);
                $hasFav = 1;

                array_push($responseListOfReviews, array(
                    '1' => $reviewId,
                    '2' => $questionHasText,
                    '3' => $questionText,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,
                    '6' => $answerHasText,
                    '7' => $answerText,
                    '8' => $answerHasImage,
                    '9' => $answerImageLink,
                    'a' => $hasFav
                ));
            }

            if (isset($responseListOfReviews)) {
                return $responseListOfReviews;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfReviewSubjects($userAccountId, $userSubAccountType)
    {
        $user = new user;
        $guardian = new guardian();
        $student = new student();
        $classes = new classes();
        $chapter = new chapter();
        $review = new review();
        $subject = new subject();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountType) {
            case "student": {
                $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
                $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);

                $queryReviewSubjectList = "select subject_id, subject_title, subject_abb, subject_has_image, subject_image_link 
                from subjects where course_year_id = $courseYearId and is_deleted = 0 order by subject_title asc;";
                $resultReviewSubjectList = mysqli_query($this->con, $queryReviewSubjectList);
                $responseReviewSubjectList = array();

                while ($row = mysqli_fetch_array($resultReviewSubjectList)) {
                    $subjectId = $row['subject_id'];
                    if($subject->studentHasTheSubject($subjectId,$userAccountId)){
                        $subjectTitle = $row['subject_title'];
                        $subjectAbb = $row['subject_abb'];
                        $subjectHasImage = $row['subject_has_image'];
                        $subjectImageLink = $row['subject_image_link'];
                        $numberOfChapters = $chapter->getNumberOfChaptersFromSubjectId($subjectId);
                        array_push($responseReviewSubjectList, array(
                            '1' => $subjectId,
                            '2' => $subjectTitle,
                            '3' => $subjectHasImage,
                            '4' => $subjectImageLink,
                            '5' => $subjectAbb,
                            '6' => $numberOfChapters
                        ));
                    }
                }
                
                /*Favorites*/
                $reviewFavoritesHasImage = 0;
                $reviewFavoritesImageLink = "";
                $reviewFavoritesAbb = "Fav";
                $numberOfFavorites = $review->getNumberOfFavoritesFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);

                $responseReviewList = array(
                    '1' => $reviewFavoritesHasImage,
                    '2' => $reviewFavoritesImageLink,
                    '3' => $reviewFavoritesAbb,
                    '4' => $numberOfFavorites
                );

                $temp = array('2' => $responseReviewList,
                    '1' => $responseReviewSubjectList);
                return $temp;
            }
                break;
            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolClassId = $student->getClassIdFromStudentId($studentId);
                $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);

                $queryReviewSubjectList = "select subject_id, subject_title, subject_abb, subject_has_image, subject_image_link 
                from subjects where course_year_id = $courseYearId and is_deleted = 0 order by subject_title asc;";
                $resultReviewSubjectList = mysqli_query($this->con, $queryReviewSubjectList);
                $responseReviewSubjectList = array();

                while ($row = mysqli_fetch_array($resultReviewSubjectList)) {
                    $subjectId = $row['subject_id'];
                    if($subject->studentHasTheSubject($subjectId,$studentId)){
                        $subjectTitle = $row['subject_title'];
                        $subjectAbb = $row['subject_abb'];
                        $subjectHasImage = $row['subject_has_image'];
                        $subjectImageLink = $row['subject_image_link'];
                        $numberOfChapters = $chapter->getNumberOfChaptersFromSubjectId($subjectId);
                        array_push($responseReviewSubjectList, array(
                            '1' => $subjectId,
                            '2' => $subjectTitle,
                            '3' => $subjectHasImage,
                            '4' => $subjectImageLink,
                            '5' => $subjectAbb,
                            '6' => $numberOfChapters
                        ));
                    }
                }
                
                /*Favorites*/
                $reviewFavoritesHasImage = 0;
                $reviewFavoritesImageLink = "";
                $reviewFavoritesAbb = "Fav";
                $numberOfFavorites = $review->getNumberOfFavoritesFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);

                $responseReviewList = array(
                    '1' => $reviewFavoritesHasImage,
                    '2' => $reviewFavoritesImageLink,
                    '3' => $reviewFavoritesAbb,
                    '4' => $numberOfFavorites
                );

                $temp = array('2' => $responseReviewList,
                    '1' => $responseReviewSubjectList);
                return $temp;
            }
                break;
            
            case "teacher": {
                $queryReviewSubjectList = "select subject_id from subject_teachers where teacher_id = $userAccountId and is_deleted = 0;";
                $resultReviewSubjectList = mysqli_query($this->con, $queryReviewSubjectList);
                $responseReviewSubjectList = array();

                while ($row = mysqli_fetch_array($resultReviewSubjectList)) {
                    $subjectId = $row['subject_id'];
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $numberOfChapters = $chapter->getNumberOfChaptersFromSubjectId($subjectId);
                    array_push($responseReviewSubjectList, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectHasImage,
                        '4' => $subjectImageLink,
                        '5' => $subjectAbb,
                        '6' => $numberOfChapters
                    ));
                }
                
                /*Favorites*/
                $reviewFavoritesHasImage = 0;
                $reviewFavoritesImageLink = "";
                $reviewFavoritesAbb = "Fav";
                $numberOfFavorites = $review->getNumberOfFavoritesFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType);

                $responseReviewList = array(
                    '1' => $reviewFavoritesHasImage,
                    '2' => $reviewFavoritesImageLink,
                    '3' => $reviewFavoritesAbb,
                    '4' => $numberOfFavorites
                );

                $temp = array('2' => $responseReviewList,
                    '1' => $responseReviewSubjectList);
                return $temp;
            }break;

            default:{
                return false;
            }break;
        }
    }

    public function listOfReviewChapters($subjectId)
    {
        $queryReviewChapterList = "select chapter_id, chapter_title, chapter_position from chapters 
        where subject_id = $subjectId and is_deleted = 0 order by chapter_position asc;";
        $resultReviewChapterList = mysqli_query($this->con, $queryReviewChapterList);
        $responseReviewChapterList = array();
        $responseReviewList = array();

        while ($row = mysqli_fetch_array($resultReviewChapterList)) {
            $chapterId = $row['chapter_id'];
            $chapterTitle = $row['chapter_title'];
            $chapterAbb = $row['chapter_position'];
            $chapterHasImage = 0;
            $chapterImageLink = "";
            array_push($responseReviewChapterList, array(
                '1' => $chapterId,
                '2' => $chapterTitle,
                '3' => $chapterHasImage,
                '4' => $chapterImageLink,
                '5' => $chapterAbb
            ));
        }

        /*Favorites*/
        $reviewFavoritesHasImage = 0;
        $reviewFavoritesImageLink = "";
        $reviewFavoritesAbb = "Fav";

        array_push($responseReviewList, array(
            '1' => $reviewFavoritesHasImage,
            '2' => $reviewFavoritesImageLink,
            '3' => $reviewFavoritesAbb
        ));

        $temp = array('2' => $responseReviewList,
            '1' => $responseReviewChapterList);
        return $temp;
    }

    public function manageContentListOfReviews($isDeleted)
    {
        try {
            $subject = new subject();
            $chapter = new chapter();

            $responseListOfReviews = array();

            $queryListOfReviews = "SELECT review_id,question_has_text,question_text,question_has_image,
            question_image_link,subject_id,chapter_id,fav_count,date_created FROM review 
            where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfReviews = mysqli_query($this->con, $queryListOfReviews);

            while ($row = mysqli_fetch_array($resultListOfReviews)) {
                $reviewId = $row['review_id'];
                $questionHasText = $row['question_has_text'];
                $questionText = $row['question_text'];
                $questionHasImage = $row['question_has_image'];
                $questionImageLink = $row['question_image_link'];

                $subjectId = $row['subject_id'];
                $chapterId = $row['chapter_id'];

                $favCount = $row['fav_count'];
                $dateCreated = $row['date_created'];

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                }else{
                    $subjectImageLink = "";
                }


                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfReviews, array(
                    '1' => $reviewId,
                    '2' => $questionHasText,
                    '3' => $questionText,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,

                    '6' => $subjectName,
                    '7' => $subjectAbb,
                    '8' => $subjectHasImage,
                    '9' => $subjectImageLink,
                    'a' => $chapterName,
                    'b' => $favCount,
                    'c' => $dateCreated
                ));
            }

            if (isset($responseListOfReviews)) {
                return $responseListOfReviews;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function hasFavReview($reviewId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if($this->userExistsInReviewFav($reviewId, $userPrimeId, $userAccountId, $userSubAccountType)){
            $reviewFavoriteId = $this->getReviewFavoriteIdFromReviewIdAndUserDetails($reviewId, $userPrimeId, $userAccountId, $userSubAccountType);
            $isDeleted = $this->getIsDeletedFromReviewFavoriteId($reviewFavoriteId);
            if($isDeleted > 0){
                return 0;
            }else{
                return 1;
            }
        }else{
            return 0;
        }
    }

    private function userExistsInReviewFav($reviewId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT review_favorite_id FROM review_favorites WHERE review_id = ? AND user_prime_id = ? AND 
            user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $reviewId, $userPrimeId, $userAccountId, $userSubAccountType);
        if($stmt->execute()){
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return true;
            } else {
                // user not existed
                $stmt->close();
                return false;
            }
        }else{
            $stmt->close();
            return false;
        }
    }

    private function getReviewFavoriteIdFromReviewIdAndUserDetails($reviewId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT review_favorite_id FROM review_favorites WHERE review_id = ? and user_prime_id = ? and user_account_id = ? and user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $reviewId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($reviewFavoriteId);
                $stmt->fetch();
                $stmt->close();
                return $reviewFavoriteId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromReviewFavoriteId($reviewFavoriteId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM review_favorites WHERE review_favorite_id = ?");
            $stmt->bind_param("i", $reviewFavoriteId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromReviewFavoriteId($reviewFavoriteId,$isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE review_favorites SET is_deleted = ?,date_modified = ? WHERE review_favorites.review_favorite_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $reviewFavoriteId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getChapterIdFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chapter_id FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterId);
                $stmt->fetch();
                $stmt->close();
                return $chapterId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSubjectIdFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectId);
                $stmt->fetch();
                $stmt->close();
                return $subjectId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionHasTextFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_has_text FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionHasText);
                $stmt->fetch();
                $stmt->close();
                return $questionHasText;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionTextFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_text FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionText);
                $stmt->fetch();
                $stmt->close();
                return $questionText;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionHasImageFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_has_image FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionHasImage);
                $stmt->fetch();
                $stmt->close();
                return $questionHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionImageLinkFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_image_link FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionImageLink);
                $stmt->fetch();
                $stmt->close();
                return $questionImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAnswerHasTextFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT answer_has_text FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($answerHasText);
                $stmt->fetch();
                $stmt->close();
                return $answerHasText;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAnswerTextFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT answer_text FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($answerText);
                $stmt->fetch();
                $stmt->close();
                return $answerText;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAnswerHasImageFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT answer_has_image FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($answerHasImage);
                $stmt->fetch();
                $stmt->close();
                return $answerHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAnswerImageLinkFromReviewId($reviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT answer_image_link FROM review WHERE review_id = ?");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($answerImageLink);
                $stmt->fetch();
                $stmt->close();
                return $answerImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualReview($reviewId)
    {
        try {
            $stmt = $this->con->prepare("select chapter_id, subject_id, question_has_text, question_text, question_has_image,
            question_image_link, answer_has_text, answer_text, answer_has_image, answer_image_link, fav_count, is_deleted,
            created_by_user_prime_id,created_by_user_account_id, created_by_user_sub_account_type, date_created, 
            date_modified from review where review_id = ?;");
            $stmt->bind_param("i", $reviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterId, $subjectId, $questionHasText, $questionText, $questionHasImage, $questionImageLink,
                    $answerHasText,$answerText,$answerHasImage,$answerImageLink,$favCount, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $chapter = new chapter();
                $subject = new subject();
                $course = new course();
                $stream = new stream();

                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $hasCourseSem = $subject->getHasCourseSemFromSubjectId($subjectId);
                if($hasCourseSem > 0){
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                }else{
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if($hasCourseUnit > 0){
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                }else{
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $questionHasText;
                $returnArray["2"] = $questionText;
                $returnArray["3"] = $questionHasImage;
                $returnArray["4"] = $questionImageLink;
                $returnArray["5"] = $favCount;

                $returnArray["6"] = $chapterId;
                $returnArray["7"] = $chapterTitle;
                $returnArray["8"] = $chapterPosition;

                $returnArray["9"] = $isDeleted;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

                $returnArray["h"] = $subjectId;
                $returnArray["i"] = $subjectTitle;
                $returnArray["j"] = $subjectAbb;
                $returnArray["k"] = $subjectHasImage;
                $returnArray["l"] = $subjectImageLink;

                $returnArray["m"] = $streamId;
                $returnArray["n"] = $streamTitle;
                $returnArray["o"] = $streamAbb;
                $returnArray["p"] = $streamHasImage;
                $returnArray["q"] = $streamImageLink;

                $returnArray["r"] = $courseId;
                $returnArray["s"] = $courseTitle;
                $returnArray["t"] = $courseAbb;
                $returnArray["u"] = $courseHasImage;
                $returnArray["v"] = $courseImageLink;

                $returnArray["w"] = $courseYearId;
                $returnArray["x"] = $courseYearTitle;
                $returnArray["y"] = $courseYearAbb;
                $returnArray["z"] = $courseYearHasImage;
                $returnArray["a1"] = $courseYearImageLink;

                $returnArray["a2"] = $hasCourseSem;
                $returnArray["a3"] = $courseSemId;
                $returnArray["a4"] = $courseSemTitle;
                $returnArray["a5"] = $courseSemAbb;
                $returnArray["a6"] = $courseSemHasImage;
                $returnArray["a7"] = $courseSemImageLink;

                $returnArray["a8"] = $hasCourseUnit;
                $returnArray["a9"] = $courseUnitId;
                $returnArray["b1"] = $courseUnitTitle;
                $returnArray["b2"] = $courseUnitAbb;
                $returnArray["b3"] = $courseUnitHasImage;
                $returnArray["b4"] = $courseUnitImageLink;

                $returnArray["b5"] = $answerHasText;
                $returnArray["b6"] = $answerText;
                $returnArray["b7"] = $answerHasImage;
                $returnArray["b8"] = $answerImageLink;

                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageContentListOfSubjectReviews($isDeleted, $subjectId)
    {
        try {
            $subject = new subject();
            $chapter = new chapter();

            $responseListOfReviews = array();

            $queryListOfReviews = "SELECT review_id,question_has_text,question_text,question_has_image,
            question_image_link,chapter_id,fav_count,date_created FROM review 
            where is_deleted = $isDeleted and subject_id = $subjectId ORDER BY date_created DESC;";
            $resultListOfReviews = mysqli_query($this->con, $queryListOfReviews);

            while ($row = mysqli_fetch_array($resultListOfReviews)) {
                $reviewId = $row['review_id'];
                $questionHasText = $row['question_has_text'];
                $questionText = $row['question_text'];
                $questionHasImage = $row['question_has_image'];
                $questionImageLink = $row['question_image_link'];

                $chapterId = $row['chapter_id'];

                $favCount = $row['fav_count'];
                $dateCreated = $row['date_created'];

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                }else{
                    $subjectImageLink = "";
                }


                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfReviews, array(
                    '1' => $reviewId,
                    '2' => $questionHasText,
                    '3' => $questionText,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,

                    '6' => $subjectName,
                    '7' => $subjectAbb,
                    '8' => $subjectHasImage,
                    '9' => $subjectImageLink,
                    'a' => $chapterName,
                    'b' => $favCount,
                    'c' => $dateCreated
                ));
            }

            if (isset($responseListOfReviews)) {
                return $responseListOfReviews;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfFavoritesFromUserAccountIdAndUserSubAccountType($userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT review_id FROM review_favorites WHERE is_deleted = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iis", $isDeleted, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfFavorites = $stmt->num_rows;
                $stmt->close();
                // $this->con->close();
                return $numberOfFavorites;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}

