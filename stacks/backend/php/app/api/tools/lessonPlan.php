<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class lessonPlan
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'school.php';
        require_once 'chapter.php';
        require_once 'subject.php';
        require_once 'teacher.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createLessonPlan($schoolId,$subjectId,$chapterId,
                                     $title, $isPublic, $userPrimeId,
                                     $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO lesson_plans (school_id, subject_id, chapter_id, title,is_public,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiisiiiisss", $schoolId, $subjectId, $chapterId, $title, $isPublic,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $lessonPlanId = mysqli_insert_id($this->con);
                $stmt->close();
                $this->notifyAllSubjectTeachersOfNewLessonPlanForChapter($schoolId, $chapterId, $title);
                return $lessonPlanId;
            } else {
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateLessonPlan($lessonPlanId,$subjectId,$chapterId, $title,
                                     $isPublic,$isDeleted, $userPrimeId,
                                     $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE lesson_plans SET subject_id = ?, chapter_id = ?, title = ?, is_public = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE lesson_plans.lesson_plan_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("iisiiiissi", $subjectId, $chapterId, $title, $isPublic, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $lessonPlanId);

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

    public function getIndividualLessonPlan($lessonPlanId, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $chapter = new chapter();
            $subject = new subject();
            $isCreator = 0;

            $stmt = $this->con->prepare("SELECT school_id, chapter_id, title, 
            is_public,is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
            date_created,date_modified FROM lesson_plans WHERE lesson_plan_id = ?;");
            $stmt->bind_param("i", $lessonPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolId, $chapterId, $title, $isPublic, $isDeleted,
                    $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();

                $subjectId = $chapter->getSubjectIdFromChapterId($chapterId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = "";
                }else{
                    $subjectImageLink = "";
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                }


                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);
                $chapterHasImage = 0;
                $chapterImageLink = "";

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserDescription = $school->getPrimeSchoolTitle($schoolId);

                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $lessonPlanId;
                $returnArray["2"] = $title;
                $returnArray["3"] = $isPublic;

                $returnArray["4"] = $chapterId;
                $returnArray["5"] = $chapterName;
                $returnArray["6"] = $chapterAbb;
                $returnArray["7"] = $chapterHasImage;
                $returnArray["8"] = $chapterImageLink;

                $returnArray["9"] = $subjectId;
                $returnArray["a"] = $subjectTitle;
                $returnArray["b"] = $subjectHasImage;
                $returnArray["c"] = $subjectImageLink;
                $returnArray["d"] = $subjectAbb;

                $returnArray["e"] = $isDeleted;
                $returnArray["f"] = $createdByUserName;
                $returnArray["g"] = $createdByUserHasImage;
                $returnArray["h"] = $createdByUserSubAccountType;
                $returnArray["i"] = $createdByUserImageLink;
                $returnArray["j"] = $createdByUserAbb;
                $returnArray["k"] = $createdByUserDescription;
                $returnArray["l"] = $dateCreated;
                $returnArray["m"] = $dateModified;
                $returnArray["n"] = $isCreator;

                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllLessonPlans($isDeleted, $userPrimeId,
                                         $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $chapter = new chapter();
            $subject = new subject();

            $responseListOfLessonPlans = array();

            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created, chapter_id, subject_id FROM lesson_plans where is_deleted = $isDeleted 
            ORDER BY date_created DESC;";
            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];
                $chapterId = $row['chapter_id'];
                $subjectId = $row['subject_id'];

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                if($isCreator > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator,
                        'c' => $chapterName,
                        'd' => $subjectTitle
                    ));
                }else if ($isPublic > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator,
                        'c' => $chapterName,
                        'd' => $subjectTitle
                    ));
                }
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfChapterLessonPlans($isDeleted,$chapterId, $userPrimeId,
                                             $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $responseListOfLessonPlans = array();

            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created FROM lesson_plans where is_deleted = $isDeleted 
            and chapter_id = $chapterId and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                if($isCreator > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator
                    ));
                }else if ($isPublic > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator
                    ));
                }
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolLessonPlans($isDeleted,$schoolId,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $chapter = new chapter();
            $subject = new subject();

            $responseListOfLessonPlans = array();

            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created, chapter_id, subject_id FROM lesson_plans where is_deleted = $isDeleted 
            and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];
                $chapterId = $row['chapter_id'];
                $subjectId = $row['subject_id'];

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                if($isCreator > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator,
                        'c' => $chapterName,
                        'd' => $subjectTitle
                    ));
                }else if ($isPublic > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator,
                        'c' => $chapterName,
                        'd' => $subjectTitle
                    ));
                }
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyLessonPlans($isDeleted, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created, chapter_id, subject_id FROM lesson_plans where is_deleted = $isDeleted 
            and created_by_user_prime_id = $userPrimeId and created_by_user_account_id = $userAccountId 
            and created_by_user_sub_account_type = $userSubAccountType ORDER BY date_created DESC;";
            $responseListOfLessonPlans = array();
            $user = new user();
            $school = new school();
            $chapter = new chapter();
            $subject = new subject();

            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];
                $chapterId = $row['chapter_id'];
                $subjectId = $row['subject_id'];

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                array_push($responseListOfLessonPlans, array(
                    '1' => $lessonPlanId,
                    '2' => $title,
                    '3' => $isPublic,
                    '4' => $schoolName,

                    '5' => $createdByUserName,
                    '6' => $createdByUserHasImage,
                    '7' => $createdByUserImageLink,
                    '8' => $createdByUserAbb,

                    '9' => $dateCreated,
                    'a' => $dateModified,
                    'b' => $isCreator,
                    'c' => $chapterName,
                    'd' => $subjectTitle
                ));
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllSubjectTeachersOfNewLessonPlanForChapter($schoolId, $chapterId, $title)
    {
        $chapter = new chapter();
        $subject = new subject();
        $teacher = new teacher();
        $user = new user();
        $school = new school();

        $subjectId = $chapter->getSubjectIdFromChapterId($chapterId);
        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "A new lesson plan for the chapter titled ' " . $chapterTitle . " ' has been created by your school - New lesson plan";
        $contentText = "The lesson plan is titled ' " . $title . " ' and is for the subject " . $subjectTitle . ".";

        $messageHasImage = 0;
        $messageImageLink = "";

        $typeId = "new_lesson_plan";
        $userIsPrime = true;
        if ($subject->getSubjectHasImageFromSubjectId($subjectId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolSubjectTeachers = "SELECT * FROM subject_teachers where is_deleted = $isDeleted 
                        and subject_id = $subjectId and school_id = $schoolId order by date_created asc;";
        $resultListOfSchoolSubjectTeachers = mysqli_query($this->con, $queryListOfSchoolSubjectTeachers);
        while ($row = mysqli_fetch_array($resultListOfSchoolSubjectTeachers)) {
            $teacherId = $row['teacher_id'];
            if ($teacher->getIsDeletedFromTeacherId($teacherId)) {
                /*Do nothing*/
            } else {
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $teacherUserId,
                    $userIsPrime, $teacherUserPrimeId, $teacherId,
                    $teacherUserSubAccountType);
            }
        }
    }

    private function sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                            $contentText, $hasLargeIcon, $largeIconLink,
                                            $messageHasImage, $messageImageLink, $userId,
                                            $userIsPrime, $userPrimeId, $userAccountId,
                                            $userSubAccountType)
    {
        /* SMS NOT SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "LP";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "lesson_plan";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = ""; // 0 normal .. 1 image .. 2 big text .. 3 InboxStyle

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function createLessonPlanPage($lessonPlanId, $hasText,
                                         $text, $hasImage, $imageLink)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO lesson_plan_pages (lesson_plan_id, has_text, text,
            has_image,image_link,is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iisisiss", $lessonPlanId, $hasText, $text, $hasImage, $imageLink,
                $isDeleted, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function updateLessonPlanPage($lessonPlanPageId, $hasText, $text,
                                         $hasImage, $imageLink, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE lesson_plan_pages SET has_text = ?, text = ?, has_image = ?,
            image_link = ?, is_deleted = ?,date_modified = ? WHERE lesson_plan_pages.lesson_plan_page_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isisisi", $hasText, $text, $hasImage, $imageLink, $isDeleted,
                $dateModified, $lessonPlanPageId);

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

    public function listOfLessonPlanPages($isDeleted,$lessonPlanId,
                                          $userPrimeId,$userAccountId)
    {
        try {
            $queryListOfLessonPlanPages = "SELECT lesson_plan_page_id, has_image, image_link,
            has_text, text, is_deleted, date_created FROM lesson_plan_pages where 
            lesson_plan_id = $lessonPlanId and is_deleted = $isDeleted;";
            $responseListOfLessonPlanPages = array();
            $lessonPlan = new lessonPlan();

            $resultListOfLessonPlanPages = mysqli_query($this->con, $queryListOfLessonPlanPages);
            while ($row = mysqli_fetch_array($resultListOfLessonPlanPages)) {

                $lessonPlanPageId = $row['lesson_plan_page_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $hasText = $row['has_text'];
                $text = $row['text'];
                $isDeleted = $row['is_deleted'];
                $dateCreated = $row['date_created'];
                $dateCreatedTag = getTimeAgo($dateCreated);

                $createdByUserPrimeId = $lessonPlan->getCreatedByUserPrimeIdFromLessonPlanId($lessonPlanId);
                $createdByUserAccountId = $lessonPlan->getCreatedByUserAccountIdFromLessonPlanId($lessonPlanId);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId &&
                    $userAccountId == $createdByUserAccountId){
                    $isCreator = 1;
                }

                array_push($responseListOfLessonPlanPages, array(
                    '1' => $lessonPlanPageId,
                    '2' => $hasImage,
                    '3' => $imageLink,
                    '4' => $hasText,
                    '5' => $text,
                    '6' => $isDeleted,
                    '7' => $dateCreatedTag,
                    '8' => $isCreator
                ));
            }

            if (isset($responseListOfLessonPlanPages)) {
                return $responseListOfLessonPlanPages;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserPrimeIdFromLessonPlanId($lessonPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM lesson_plans WHERE lesson_plan_id = ?;");
            $stmt->bind_param("i", $lessonPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserAccountIdFromLessonPlanId($lessonPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM lesson_plans WHERE lesson_plan_id = ?;");
            $stmt->bind_param("i", $lessonPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserSubAccountTypeFromLessonPlanId($lessonPlanId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM lesson_plans WHERE lesson_plan_id = ?;");
            $stmt->bind_param("i", $lessonPlanId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $createdByUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSubjectLessonPlans($isDeleted, $subjectId, $userPrimeId,
                                             $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $chapter = new chapter();

            $responseListOfLessonPlans = array();

            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created, chapter_id FROM lesson_plans where is_deleted = $isDeleted 
            and subject_id = $subjectId and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];
                $chapterId = $row['chapter_id'];

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                if($isCreator > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator,
                        'c' => $chapterName
                    ));
                }else if ($isPublic > 0){
                    array_push($responseListOfLessonPlans, array(
                        '1' => $lessonPlanId,
                        '2' => $title,
                        '3' => $isPublic,
                        '4' => $schoolName,

                        '5' => $createdByUserName,
                        '6' => $createdByUserHasImage,
                        '7' => $createdByUserImageLink,
                        '8' => $createdByUserAbb,

                        '9' => $dateCreated,
                        'a' => $dateModified,
                        'b' => $isCreator,
                        'c' => $chapterName
                    ));
                }
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyChapterLessonPlans($isDeleted, $userPrimeId, $userAccountId,
                                               $userSubAccountType, $chapterId)
    {
        try {
            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created, chapter_id, subject_id FROM lesson_plans where is_deleted = $isDeleted 
            and created_by_user_prime_id = $userPrimeId and created_by_user_account_id = $userAccountId 
            and created_by_user_sub_account_type = $userSubAccountType and chapter_id = $chapterId
            ORDER BY date_created DESC;";
            $user = new user();
            $school = new school();
            $chapter = new chapter();
            $subject = new subject();

            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];
                $chapterId = $row['chapter_id'];
                $subjectId = $row['subject_id'];

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                array_push($responseListOfLessonPlans, array(
                    '1' => $lessonPlanId,
                    '2' => $title,
                    '3' => $isPublic,
                    '4' => $schoolName,

                    '5' => $createdByUserName,
                    '6' => $createdByUserHasImage,
                    '7' => $createdByUserImageLink,
                    '8' => $createdByUserAbb,

                    '9' => $dateCreated,
                    'a' => $dateModified,
                    'b' => $isCreator,
                    'c' => $chapterName,
                    'd' => $subjectTitle
                ));
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMySubjectLessonPlans($isDeleted, $userPrimeId, $userAccountId,
                                               $userSubAccountType, $subjectId)
    {
        try {
            $queryListOfLessonPlans = "SELECT lesson_plan_id, title, is_public, school_id, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_modified, date_created, chapter_id, subject_id FROM lesson_plans where is_deleted = $isDeleted 
            and created_by_user_prime_id = $userPrimeId and created_by_user_account_id = $userAccountId 
            and created_by_user_sub_account_type = '$userSubAccountType' and subject_id = $subjectId
            ORDER BY date_created DESC;";
            $user = new user();
            $school = new school();
            $chapter = new chapter();
            $subject = new subject();

            $responseListOfLessonPlans = array();

            $resultListOfLessonPlans = mysqli_query($this->con, $queryListOfLessonPlans);
            while ($row = mysqli_fetch_array($resultListOfLessonPlans)) {
                $lessonPlanId = $row['lesson_plan_id'];
                $title = $row['title'];
                $isPublic = $row['is_public'];
                $schoolId = $row['school_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateModified = $row['date_modified'];
                $dateCreated = $row['date_created'];
                $chapterId = $row['chapter_id'];
                $subjectId = $row['subject_id'];

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterAbb = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $chapterName = $chapterAbb." - ".$chapterName;

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                }else{
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $isCreator = 0;

                if($createdByUserPrimeId == $userPrimeId){
                    if($userAccountId == $createdByUserAccountId){
                        if($userSubAccountType === $createdByUserSubAccountType){
                            $isCreator = 1;
                        }
                    }
                }

                array_push($responseListOfLessonPlans, array(
                    '1' => $lessonPlanId,
                    '2' => $title,
                    '3' => $isPublic,
                    '4' => $schoolName,

                    '5' => $createdByUserName,
                    '6' => $createdByUserHasImage,
                    '7' => $createdByUserImageLink,
                    '8' => $createdByUserAbb,

                    '9' => $dateCreated,
                    'a' => $dateModified,
                    'b' => $isCreator,
                    'c' => $chapterName,
                    'd' => $subjectTitle
                ));
            }

            if (isset($responseListOfLessonPlans)) {
                return $responseListOfLessonPlans;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

