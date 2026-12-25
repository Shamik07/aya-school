<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class classes
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'chat.php';
        require_once 'user.php';
        require_once 'school.php';
        require_once 'course.php';
        require_once 'teacher.php';
        require_once 'subject.php';
        require_once 'attendance.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getCourseYearIdFromClassId($classId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_year_id FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $classId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearId);
                $stmt->fetch();
                $stmt->close();
                return $courseYearId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolClassIdFromCourseYearId($courseYearId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM school_class WHERE course_year_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $courseYearId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolClassId);
                $stmt->fetch();
                $stmt->close();
                return $schoolClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassNameFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_name FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($className);
                $stmt->fetch();
                $stmt->close();
                return $className;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassAbbFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_abb FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($classAbb);
                $stmt->fetch();
                $stmt->close();
                return $classAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassHasImageFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_has_image FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($classHasImage);
                $stmt->fetch();
                $stmt->close();
                return $classHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassImageLinkFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_image_link FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($classImageLink);
                $stmt->fetch();
                $stmt->close();
                return $classImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageStudentFirebaseIdFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_student_chat_firebase_id FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageStudentFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageStudentFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageGuardianFirebaseIdFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_guardian_chat_firebase_id FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageGuardianFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageGuardianFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createClass($schoolId,$courseYearId, $academicYearStart,$academicYearEnd,
                                $hasStudentChatRoom, $studentChatRoom, $hasGuardianChatRoom,$guardianChatRoom,
                                $chatHasTimeLimit,$chatTimeStart,$chatTimeEnd,
                                $classAbb,$classImageLink,$classHasImage,$className,
                                $userPrimeId,$userAccountId,$userSubAccountType,
                                $classDescription,$firstMessageStudentFirebaseId,$firstMessageGuardianFirebaseId,
                                $generateDefaultersList, $defaulterListInterval,$subjectWiseDefaultersList
                                ,$defaulterAttendanceCutOff)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO school_class (school_id, course_year_id, academic_year_start,
            academic_year_end,student_chat_room,guardian_chat_room,class_abb,class_image_link,class_has_image,class_name,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_created,date_modified,has_guardian_chat_room,has_student_chat_room,chat_has_time_limit, chat_time_start, 
            chat_time_end, class_description,first_message_student_chat_firebase_id,first_message_guardian_chat_firebase_id,
            is_class_expired, generate_defaulters_list, defaulter_list_interval, subject_wise_defaulter_list,defaulter_attendance_cutoff) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $academicYearStart = new DateTime($academicYearStart);
            $academicYearStart = $academicYearStart->format("Y-m-d");

            $academicYearEnd = new DateTime($academicYearEnd);
            $academicYearEnd = $academicYearEnd->format("Y-m-d");

            $chat = new chat();
            $classes = new classes();
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isClassExpired = 0;
            $stmt->bind_param("iissssssisiiisssiiisssssiiiii", $schoolId, $courseYearId, $academicYearStart,$academicYearEnd,
                $studentChatRoom,$guardianChatRoom,$classAbb, $classImageLink,$classHasImage,$className, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,$hasGuardianChatRoom,$hasStudentChatRoom,
                $chatHasTimeLimit, $chatTimeStart, $chatTimeEnd, $classDescription,$firstMessageStudentFirebaseId,
                $firstMessageGuardianFirebaseId,$isClassExpired, $generateDefaultersList, $defaulterListInterval,
                $subjectWiseDefaultersList,$defaulterAttendanceCutOff);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $schoolClassId = mysqli_insert_id($this->con);
                $stmt->close();
                if($hasStudentChatRoom > 0){
                    $chatTitle = "Students of ".$className;
                    $chatType = "fixed_student_class";
                    $chatDescription = "";
                    $chatImageLink = $classImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolClassChat($schoolId, $schoolClassId, $studentChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId,$userAccountId,$userSubAccountType,$firstMessageStudentFirebaseId);
                }

                if($hasGuardianChatRoom > 0){
                    $chatTitle = "Parents of ".$className;
                    $chatType = "fixed_guardians_class";
                    $chatDescription = "";
                    $chatImageLink = $classImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolClassChat($schoolId, $schoolClassId, $guardianChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId,$userAccountId,$userSubAccountType,$firstMessageGuardianFirebaseId);
                }

                if($generateDefaultersList > 0){
                    $todayDate = getTodayDate();
                    $todayDate = new DateTime($todayDate);
                    $todayDate = $todayDate->format('Y-m');
                    $todayDate = new DateTime($todayDate);
                    $todayDate = $todayDate->format('Y-m-d');

                    $lastDefaulterListCreationDate = new DateTime($todayDate);
                    $lastDefaulterListCreationDate->modify('+'.$defaulterListInterval.' month');
                    $lastDefaulterListCreationDate = $lastDefaulterListCreationDate->format('Y-m-d h:i:s');

                    $classes->makeClassDefaulterList($schoolClassId, $courseYearId, $subjectWiseDefaultersList,
                        $schoolId, $lastDefaulterListCreationDate);
                }

                return true;
            } else {
                $error = $stmt->error;
                $stmt->close();
                return $error;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateClass($schoolId,$schoolClassId, $courseYearId,
                                $academicYearStart, $academicYearEnd, $classAbb, $classImageLink,
                                $classHasImage, $className, $isDeleted,
                                $hasStudentChatRoom,$hasGuardianChatRoom,
                                $chatHasTimeLimit,$chatTimeStart,$chatTimeEnd,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $classDescription, $generateDefaultersList, $defaulterListInterval,
                                $subjectWiseDefaultersList,$defaulterAttendanceCutOff)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_class SET course_year_id = ?, academic_year_start = ?, academic_year_end = ?,
            class_abb = ?,class_image_link = ?,class_has_image = ?,class_name = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,has_student_chat_room = ?,has_guardian_chat_room = ?,  
            chat_has_time_limit = ?, chat_time_start = ?, chat_time_end = ?,class_description = ?, generate_defaulters_list = ?, 
            defaulter_list_interval = ?,subject_wise_defaulter_list = ? ,defaulter_attendance_cutoff = ? 
            WHERE school_class.school_class_id = ?;");
            $dateModified = getServerTimeComplete();

            $academicYearStart = new DateTime($academicYearStart);
            $academicYearStart = $academicYearStart->format("Y-m-d");

            $academicYearEnd = new DateTime($academicYearEnd);
            $academicYearEnd = $academicYearEnd->format("Y-m-d");

            $classes = new classes();
            $chat = new chat();
            $currentHasStudentChatRoom = $classes->getHasStudentChatRoomFromSchoolClassId($schoolClassId);
            $currentHasGuardianChatRoom = $classes->getHasGuardianChatRoomFromSchoolClassId($schoolClassId);
            $currentGenerateDefaultersList = $classes->getGenerateDefaultersListFromSchoolClassId($schoolClassId);
            $currentSubjectWiseDefaultersList = $classes->getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId);

            $stmt->bind_param("issssisiiissiiisssiiiii", $courseYearId, $academicYearStart, $academicYearEnd, $classAbb, $classImageLink, $classHasImage, $className,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,$hasStudentChatRoom, $hasGuardianChatRoom,
                $chatHasTimeLimit,$chatTimeStart, $chatTimeEnd, $classDescription,$generateDefaultersList, $defaulterListInterval,
                $subjectWiseDefaultersList,$defaulterAttendanceCutOff, $schoolClassId);

            if ($stmt->execute()) {
                $stmt->close();

                if($currentHasStudentChatRoom > 0){
                    /*echo 'reached $currentHasStudentChatRoom = 1';*/
                    if($hasStudentChatRoom > 0){
                        /* Do nothing */
                        /*echo 'reached $hasStudentChatRoom = 1';*/
                    }else{
                        /*echo 'reached $hasStudentChatRoom = 0 Turn off chat';*/
                        /* Turn off chat */
                        $chatType = "fixed_student_class";
                        if($chat->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId,$chatType)){
                            $chatId = $chat->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId,$chatType);
                            $isDeleted = 1;
                            if($chat->setIsDeletedFromChatId($isDeleted, $chatId)){
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId,$schoolId);
                            }
                        }
                    }
                }else{
                    if($hasStudentChatRoom > 0){
                        $chatType = "fixed_student_class";
                        /*echo 'reached $hasStudentChatRoom > 0';*/
                        if($chat->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId,$chatType)){
                            /*echo 'reached checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType = 1';*/
                            $chatId = $chat->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId,$chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if($isDeleted > 0){
                                $isDeleted = 0;
                                if($chat->setIsDeletedFromChatId($isDeleted, $chatId)){
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            }else{
                                /*Do nothing*/
                            }
                        }else{
                           /* echo 'reached checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType = 0';*/
                            $chatTitle = "Students of ".$className;
                            $chatType = "fixed_student_class";
                            $chatDescription = "";
                            $chatImageLink = $classImageLink;
                            $addUsers = true;
                            $firstMessageStudentFirebaseId = $classes->getFirstMessageStudentFirebaseIdFromSchoolClassId($schoolClassId);
                            $studentChatRoom = $this->getStudentChatRoomFromSchoolClassId($schoolClassId);
                            if($chat->createFixedSchoolClassChat($schoolId, $schoolClassId, $studentChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId,$userAccountId,$userSubAccountType,$firstMessageStudentFirebaseId)){
                               /* echo 'reached chat created';*/
                            }else{
                               /* echo 'reached chat not created';*/
                            }
                        }
                    }else{
                        /* Do nothing */
                    }
                }

                if($currentHasGuardianChatRoom > 0){
                    if($hasGuardianChatRoom > 0){
                        /* Do nothing */
                    }else{
                        /* Turn off chat */
                        $chatType = "fixed_guardian_class";
                        if($chat->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId,$chatType)){
                            $chatId = $chat->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId,$chatType);
                            $isDeleted = 1;
                            if($chat->setIsDeletedFromChatId($isDeleted, $chatId)){
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId,$schoolId);
                            }
                        }
                    }
                }else{
                    if($hasGuardianChatRoom > 0){
                        $chatType = "fixed_guardian_class";
                        if($chat->checkIfSchoolClassChatExistsFromSchoolClassIdAndChatType($schoolClassId,$chatType)){
                            $chatId = $chat->getChatIdOfSchoolClassChatFromSchoolClassIdAndChatType($schoolClassId,$chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if($isDeleted > 0){
                                $isDeleted = 0;
                                if($chat->setIsDeletedFromChatId($isDeleted, $chatId)){
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            }else{
                                /*Do nothing*/
                            }
                        }else{
                            $chatTitle = "Parents of ".$className;
                            $chatType = "fixed_guardian_class";
                            $chatDescription = "";
                            $chatImageLink = $classImageLink;
                            $guardianChatRoom = $this->getGuardianChatRoomFromSchoolClassId($schoolClassId);
                            $addUsers = true;
                            $firstMessageGuardianFirebaseId = $classes->getFirstMessageGuardianFirebaseIdFromSchoolClassId($schoolClassId);
                            $chat->createFixedSchoolClassChat($schoolId, $schoolClassId, $guardianChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId,$userAccountId,$userSubAccountType,$firstMessageGuardianFirebaseId);
                        }
                    }else{
                        /* Do nothing */
                    }
                }

                if($currentGenerateDefaultersList > 0){
                    if($generateDefaultersList == 0){
                        if($currentSubjectWiseDefaultersList > 0){
                            if($subjectWiseDefaultersList == 0){
                                $queryListOfClassesDefaultersList = "select defaulters_list_id 
                                from defaulters_list where school_class_id = $schoolClassId
                                and is_final = 0 and is_subject = 1 order by date_created desc limit 1;";
                                $resultListOfClassesDefaultersList = mysqli_query($this->con, $queryListOfClassesDefaultersList);
                                while ($row = mysqli_fetch_array($resultListOfClassesDefaultersList)) {
                                    $defaultersListId = $row['defaulters_list_id'];
                                    $classes->setIsFinalFromDefaulterListId($defaultersListId,1);
                                }
                            }
                        }

                        if($classes->checkActiveDefaulterListIsRunningForSchoolId($schoolClassId)){
                            $defaultersListId = $classes->getActiveDefaultersListIdFromSchoolClassId($schoolClassId);
                            $classes->setIsFinalFromDefaulterListId($defaultersListId,1);
                        }
                    }
                }else{
                    if($generateDefaultersList > 0){
                        $todayDate = getTodayDate();
                        $todayDate = new DateTime($todayDate);
                        $todayDate = $todayDate->format('Y-m');
                        $todayDate = new DateTime($todayDate);
                        $todayDate = $todayDate->format('Y-m-d');

                        $lastDefaulterListCreationDate = new DateTime($todayDate);
                        $lastDefaulterListCreationDate->modify('+'.$defaulterListInterval.' month');
                        $lastDefaulterListCreationDate = $lastDefaulterListCreationDate->format('Y-m-d h:i:s');

                        $classes->makeClassDefaulterList($schoolClassId, $courseYearId, $subjectWiseDefaultersList,
                            $schoolId, $lastDefaulterListCreationDate);
                    }
                }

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

    public function listOfAllClasses($isDeleted)
    {
        try {
            $queryListOfClasses = "SELECT * FROM school_class where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfClasses = array();
            $user = new user();
            $school = new school();
            $course = new course();

            $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
            while ($row = mysqli_fetch_array($resultListOfClasses)) {

                $schoolClassId = $row['school_class_id'];
                $courseYearId = $row['course_year_id'];
                $academicYearStart = $row['academic_year_start'];
                $academicYearEnd = $row['academic_year_end'];

                $classAbb = $row['class_abb'];
                $classImageLink = $row['class_image_link'];
                $classHasImage = $row['class_has_image'];
                $className = $row['class_name'];

                $isClassExpired = $row['is_class_expired'];

                $schoolId = $row['school_id'];
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                
                $isDeleted = $row['is_deleted'];
                
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfClasses, array(
                    'school_class_id' => $schoolClassId,
                    'school_class_abb' => $classAbb,
                    'school_class_image_link' => $classImageLink,
                    'school_class_has_image' => $classHasImage,
                    'school_class_name' => $className,

                    'is_class_expired' => $isClassExpired,
                    'academic_year_start' => $academicYearStart,
                    'academic_year_end' => $academicYearEnd,

                    'school_id' => $schoolId,
                    'school_name' => $schoolName,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'course_year_id' => $courseYearId,
                    'course_year_name' => $courseYearName,
                    'course_year_abb' => $courseYearAbb,
                    'course_year_has_image' => $courseYearHasImage,
                    'course_year_image_link' => $courseYearImageLink,
                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfClasses)) {
                return $responseListOfClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolClasses($schoolId, $isDeleted)
    {
        try {
            $course = new course();
            $classes = new classes();

            $responseListOfClasses = array();
            $responseClassHeaders = array();

            $queryListOfClassHeaders = "SELECT DISTINCT course_year_id FROM school_class where is_deleted = $isDeleted 
            and school_id = $schoolId;";
            $resultListOfClassHeaders = mysqli_query($this->con, $queryListOfClassHeaders);
            while ($row = mysqli_fetch_array($resultListOfClassHeaders)) {
                $courseYearId = $row['course_year_id'];
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                array_push($responseClassHeaders, array(
                    '1' => $courseYearName
                ));
            }

            $queryListOfClasses = "SELECT school_class_id, course_year_id, academic_year_end, class_abb, class_image_link,
            class_has_image, class_name, has_student_chat_room, has_guardian_chat_room, is_class_expired FROM school_class 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
            while ($row = mysqli_fetch_array($resultListOfClasses)) {
                $schoolClassId = $row['school_class_id'];
                $courseYearId = $row['course_year_id'];

                $academicYearEnd = $row['academic_year_end'];

                $classAbb = $row['class_abb'];
                $classImageLink = $row['class_image_link'];
                $classHasImage = $row['class_has_image'];
                $className = $row['class_name'];

                $hasStudentChatRoom = $row['has_student_chat_room'];
                $hasGuardianChatRoom = $row['has_guardian_chat_room'];

                $isClassExpired = $row['is_class_expired'];

                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);

                $numberOfStudents = $classes->getNumberOfStudentsFromSchoolClassId($schoolClassId);
                $numberOfTeachers = $classes->getNumberOfTeachersFromSchoolClassId($schoolClassId);
                $numberOfDivisions = $classes->getNumberOfDivisionsFromSchoolClassId($schoolClassId);

                $expiringOn = new DateTime($academicYearEnd);

                if($isClassExpired > 0){
                    $expiringOn = getTimeAgo($expiringOn->format('g:i a, jS F Y'));
                }else{
                    $expiringOn = $expiringOn->format('g:i a, jS F Y');
                }

                array_push($responseListOfClasses, array(
                    '1' => $schoolClassId,
                    '2' => $courseYearName,

                    '3' => $className,
                    '4' => $classHasImage,
                    '5' => $classImageLink,
                    '6' => $classAbb,

                    '7' => $numberOfDivisions,
                    '8' => $numberOfStudents,
                    '9' => $numberOfTeachers,

                    'a' => $hasStudentChatRoom,
                    'b' => $hasGuardianChatRoom,
                    'c' => $expiringOn,
                    'd' => $isClassExpired
                ));
            }

            if (isset($responseListOfClasses) && (isset($responseClassHeaders))
            ) {
                $json = array('list_of_classes' => $responseListOfClasses,
                    'headers' => $responseClassHeaders
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualClass($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("select course_year_id, academic_year_start, academic_year_end,has_student_chat_room,
            has_guardian_chat_room,chat_has_time_limit,chat_time_start,chat_time_end,
            class_abb,class_image_link,class_has_image,class_name,is_class_expired,school_id,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,
            class_description, generate_defaulters_list, defaulter_list_interval, subject_wise_defaulter_list, defaulter_attendance_cutoff
            from school_class where school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearId, $academicYearStart, $academicYearEnd,$hasStudentChatRoom,
                    $hasGuardianChatRoom,$chatHasTimeLimit,$chatTimeStart,$chatTimeEnd, $classAbb,
                    $classImageLink,$classHasImage,$className,$isClassExpired,$schoolId, $isDeleted,
                    $createdByUserPrimeId,$createdByUserAccountId,$createdByUserSubAccountType,$dateCreated,$dateModified,
                    $classDescription, $generateDefaultersList, $defaulterListInterval, $subjectWiseDefaultersList, $defaulterAttendanceCutoff);
                $stmt->fetch();
                $user = new user();
                $school = new school();
                $course = new course();

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                $courseName = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $academicYearStart = new DateTime($academicYearStart);
                $academicYearStart = $academicYearStart->format('d-m-Y');

                $academicYearEnd = new DateTime($academicYearEnd);
                $academicYearEnd = $academicYearEnd->format('d-m-Y');

                $returnArray["1"] = $className;
                $returnArray["2"] = $classAbb;
                $returnArray["3"] = $classHasImage;
                $returnArray["4"] = $classImageLink;

                $returnArray["5"] = $schoolId;
                $returnArray["6"] = $schoolName;
                $returnArray["7"] = $schoolAbb;
                $returnArray["8"] = $schoolHasImage;
                $returnArray["9"] = $schoolImageLink;
                
                $returnArray["a"] = $isClassExpired;
                $returnArray["b"] = $academicYearStart;
                $returnArray["c"] = $academicYearEnd;
                
                $returnArray["d"] = $hasStudentChatRoom;
                $returnArray["e"] = $hasGuardianChatRoom;
                $returnArray["f"] = $chatHasTimeLimit;

                $returnArray["g"] = $chatTimeStart;
                $returnArray["h"] = $chatTimeEnd;

                $returnArray["i"] = $courseId;
                $returnArray["j"] = $courseName;
                $returnArray["k"] = $courseAbb;
                $returnArray["l"] = $courseHasImage;
                $returnArray["m"] = $courseImageLink;
                
                $returnArray["n"] = $courseYearId;
                $returnArray["o"] = $courseYearName;
                $returnArray["p"] = $courseYearAbb;
                $returnArray["q"] = $courseYearHasImage;
                $returnArray["r"] = $courseYearImageLink;
                
                $returnArray["s"] = $isDeleted;

                $returnArray["t"] = $createdByUserName;
                $returnArray["u"] = $createdByUserAbb;
                $returnArray["v"] = $createdByUserHasImage;
                $returnArray["w"] = $createdByUserImageLink;
                $returnArray["x"] = $createdByUserSubAccountType;
                $returnArray["y"] = $dateCreated;
                $returnArray["z"] = $dateModified;
                $returnArray["a1"] = $classDescription;
                $returnArray["a2"] = $generateDefaultersList;
                $returnArray["a3"] = $defaulterListInterval;
                $returnArray["a4"] = $subjectWiseDefaultersList;
                $returnArray["a5"] = $defaulterAttendanceCutoff;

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

    public function getDefaulterAttendanceCutOffFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT defaulter_attendance_cutoff FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($defaulterAttendanceCutOff);
                $stmt->fetch();
                $stmt->close();
                return $defaulterAttendanceCutOff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAcademicYearStartFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT academic_year_start FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($academicYearStart);
                $stmt->fetch();
                $stmt->close();
                return $academicYearStart;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAcademicYearEndFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT academic_year_end FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($academicYearEnd);
                $stmt->fetch();
                $stmt->close();
                return $academicYearEnd;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasStudentChatRoomFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_student_chat_room FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasStudentChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasStudentChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGenerateDefaultersListFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT generate_defaulters_list FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($generateDefaultersList);
                $stmt->fetch();
                $stmt->close();
                return $generateDefaultersList;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDefaulterListIntervalFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT defaulter_list_interval FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($defaulterListInterval);
                $stmt->fetch();
                $stmt->close();
                return $defaulterListInterval;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_wise_defaulter_list FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectWiseDefaulterListInterval);
                $stmt->fetch();
                $stmt->close();
                return $subjectWiseDefaulterListInterval;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasGuardianChatRoomFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_guardian_chat_room FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasGuardianChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasGuardianChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentChatRoomFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_chat_room FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $studentChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianChatRoomFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_chat_room FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $guardianChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatHasTimeLimitFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_has_time_limit FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($chatHasTimeLimit);
                $stmt->fetch();
                $stmt->close();
                return $chatHasTimeLimit;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatTimeStartFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_time_start FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($chatTimeStart);
                $stmt->fetch();
                $stmt->close();
                return $chatTimeStart;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChatTimeEndFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chat_time_end FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($chatTimeEnd);
                $stmt->fetch();
                $stmt->close();
                return $chatTimeEnd;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfDivisionsFromSchoolClassId($schoolClassId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_div_id FROM school_div WHERE school_class_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolClassId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfDivsions = $stmt->num_rows;
                $stmt->close();
                return $numberOfDivsions;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfStudentsFromSchoolClassId($schoolClassId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE school_class_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolClassId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfTeachersFromSchoolClassId($schoolClassId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_class_teacher_id FROM school_class_teachers 
            WHERE school_class_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolClassId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudentsFromDefaultersListId($defaultersListId)
    {
        try {
            $classes = new classes();
            if ($classes->checkIfDefaultersListIdExistsInDefaultersListStudents($defaultersListId)){
                $schoolClassId = $classes->getSchoolClassIdFromDefaultersListId($defaultersListId);
                $defaulterAttendanceCutOff = $classes->getDefaulterAttendanceCutOffFromSchoolClassId($schoolClassId);

                $iterator = 0;
                $queryListOfDefaulterStudents = "SELECT total_lectures, lectures_attended FROM defaulters_list_students 
                where defaulters_list_id = $defaultersListId ORDER BY lectures_attended ASC;";
                $resultListOfDefaulterStudents = mysqli_query($this->con, $queryListOfDefaulterStudents);
                while ($row = mysqli_fetch_array($resultListOfDefaulterStudents)) {
                    $totalLectures = $row['total_lectures'];
                    $lecturesAttended = $row['lectures_attended'];

                    if($lecturesAttended == $totalLectures){
                        /*Do nothing*/
                    }else{
                        $attendancePercentage = ($lecturesAttended/$totalLectures)*100;
                        $attendancePercentage = round($attendancePercentage,0);
                        if($attendancePercentage > $defaulterAttendanceCutOff){
                            /*Do nothing*/
                        }else{
                            $iterator++;
                        }
                    }
                }
                return $iterator;
            }else{
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolClasses($selectId)
    {
        try {
            $isDeleted = 0;
            $responseListOfStreams = array();

            $queryListOfStreams = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY class_name ASC ;";

            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $schoolClassId = $row['school_class_id'];
                $schoolClassTitle = $row['class_name'];
                $schoolClassHasImage = $row['class_has_image'];
                $schoolClassImageLink = $row['class_image_link'];
                $schoolClassAbb = $row['class_abb'];
                $schoolClassDescription = $row['class_description'];

                array_push($responseListOfStreams, array(
                    '1' => $schoolClassId,
                    '2' => $schoolClassTitle,
                    '3' => $schoolClassDescription,
                    '4' => $schoolClassHasImage,
                    '5' => $schoolClassImageLink,
                    '6' => $schoolClassAbb
                ));
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllClasses()
    {
        try {
            $isDeleted = 0;
            $responseListOfStreams = array();

            $queryListOfStreams = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            ORDER BY date_created DESC;";

            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $schoolClassId = $row['school_class_id'];
                $schoolClassTitle = $row['class_name'];
                $schoolClassHasImage = $row['class_has_image'];
                $schoolClassImageLink = $row['class_image_link'];
                $schoolClassAbb = $row['class_abb'];
                $schoolClassDescription = $row['class_description'];

                array_push($responseListOfStreams, array(
                    '1' => $schoolClassId,
                    '2' => $schoolClassTitle,
                    '3' => $schoolClassDescription,
                    '4' => $schoolClassHasImage,
                    '5' => $schoolClassImageLink,
                    '6' => $schoolClassAbb
                ));
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfTeacherHasSchoolClassId($noticeSchoolClassId, $userAccountId)
    {
        try {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT school_class_teacher_id FROM school_class_teachers WHERE school_class_id = ? AND teacher_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $noticeSchoolClassId, $userAccountId, $isDeleted);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolClassesForTeacher($teacherId, $schoolId)
    {
        try {
            $teacher = new teacher();
            $isDeleted = 0;
            $responseListOfClasses = array();

            $queryListOfClasses = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            and school_id = $schoolId ORDER BY class_name ASC ;";

            $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
            while ($row = mysqli_fetch_array($resultListOfClasses)) {
                $schoolClassId = $row['school_class_id'];
                if($teacher->classExistsNonDeletedInSchoolClassTeachers($schoolClassId, $teacherId)){
                    /*Do nothing*/
                }else{
                    $schoolClassTitle = $row['class_name'];
                    $schoolClassHasImage = $row['class_has_image'];
                    $schoolClassImageLink = $row['class_image_link'];
                    $schoolClassAbb = $row['class_abb'];
                    $schoolClassDescription = $row['class_description'];

                    array_push($responseListOfClasses, array(
                        '1' => $schoolClassId,
                        '2' => $schoolClassTitle,
                        '3' => $schoolClassDescription,
                        '4' => $schoolClassHasImage,
                        '5' => $schoolClassImageLink,
                        '6' => $schoolClassAbb
                    ));
                }
            }

            if (isset($responseListOfClasses)) {
                return $responseListOfClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolClassesOfTeacher($teacherId, $schoolId)
    {
        try {
            $teacher = new teacher();
            $isDeleted = 0;
            $responseListOfClasses = array();

            $queryListOfClasses = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            and school_id = $schoolId ORDER BY class_name ASC ;";

            $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
            while ($row = mysqli_fetch_array($resultListOfClasses)) {
                $schoolClassId = $row['school_class_id'];
                if($teacher->classExistsNonDeletedInSchoolClassTeachers($schoolClassId, $teacherId)){
                    $schoolClassTitle = $row['class_name'];
                    $schoolClassHasImage = $row['class_has_image'];
                    $schoolClassImageLink = $row['class_image_link'];
                    $schoolClassAbb = $row['class_abb'];
                    $schoolClassDescription = $row['class_description'];

                    array_push($responseListOfClasses, array(
                        '1' => $schoolClassId,
                        '2' => $schoolClassTitle,
                        '3' => $schoolClassDescription,
                        '4' => $schoolClassHasImage,
                        '5' => $schoolClassImageLink,
                        '6' => $schoolClassAbb
                    ));
                }else{
                    /*Do nothing*/
                }
            }

            if (isset($responseListOfClasses)) {
                return $responseListOfClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSubjectClass($selectId, $schoolId)
    {
        try {
            $subject = new subject();
            $courseYearId = $subject->getCourseYearIdFromSubjectId($selectId);
            $isDeleted = 0;
            $responseListOfClasses = array();

            $queryListOfClasses = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            and course_year_id = $courseYearId and school_id = $schoolId ORDER BY class_name ASC ;";

            $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
            while ($row = mysqli_fetch_array($resultListOfClasses)) {
                $schoolClassId = $row['school_class_id'];
                $schoolClassTitle = $row['class_name'];
                $schoolClassHasImage = $row['class_has_image'];
                $schoolClassImageLink = $row['class_image_link'];
                $schoolClassAbb = $row['class_abb'];
                $schoolClassDescription = $row['class_description'];
                array_push($responseListOfClasses, array(
                    '1' => $schoolClassId,
                    '2' => $schoolClassTitle,
                    '3' => $schoolClassDescription,
                    '4' => $schoolClassHasImage,
                    '5' => $schoolClassImageLink,
                    '6' => $schoolClassAbb
                ));
            }

            if (isset($responseListOfClasses)) {
                return $responseListOfClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectClassesThatTeacherTeaches($teacherId, $schoolId)
    {
        try {
            $teacher = new teacher();
            $isDeleted = 0;
            $responseListOfClasses = array();

            $queryListOfClasses = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            and school_id = $schoolId ORDER BY class_name ASC ;";

            $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
            while ($row = mysqli_fetch_array($resultListOfClasses)) {
                $schoolClassId = $row['school_class_id'];
                if($teacher->classExistsNonDeletedInSchoolClassTeachers($schoolClassId, $teacherId)){
                    $schoolClassTitle = $row['class_name'];
                    $schoolClassHasImage = $row['class_has_image'];
                    $schoolClassImageLink = $row['class_image_link'];
                    $schoolClassAbb = $row['class_abb'];
                    $schoolClassDescription = $row['class_description'];

                    array_push($responseListOfClasses, array(
                        '1' => $schoolClassId,
                        '2' => $schoolClassTitle,
                        '3' => $schoolClassDescription,
                        '4' => $schoolClassHasImage,
                        '5' => $schoolClassImageLink,
                        '6' => $schoolClassAbb
                    ));
                }
            }

            if (isset($responseListOfClasses)) {
                return $responseListOfClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromSchoolClassTeacherId($isDeleted, $schoolClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_class_teachers SET is_deleted = ?, date_modified = ? 
            WHERE school_class_teachers.school_class_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolClassTeacherId);
            if ($stmt->execute()) {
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

    public function defaultersListCheck()
    {
        try {
            $classes = new classes();

            $timeRightNow = getServerTimeComplete();

            $isFinal = 0;
            $isDeleted = 0;
            $generateDefaultersList = 1;
            $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $schoolId = $row['school_id'];

                $queryListOfClasses = "select school_class_id, defaulter_list_interval, subject_wise_defaulter_list, 
                course_year_id from school_class where is_deleted = $isDeleted
                and school_id = $schoolId and generate_defaulters_list = $generateDefaultersList;";
                $resultListOfClasses = mysqli_query($this->con, $queryListOfClasses);
                while ($row = mysqli_fetch_array($resultListOfClasses)) {
                    $schoolClassId = $row['school_class_id'];
                    $courseYearId = $row['course_year_id'];
                    $defaulterListInterval = $row['defaulter_list_interval'];
                    $subjectWiseDefaulterList = $row['subject_wise_defaulter_list'];

                    if($classes->checkIfSchoolClassIdExistsInDefaulterList($schoolClassId)){
                        $queryListOfDefaulterExpiredClasses = "select defaulters_list_id, date_created, is_subject, subject_id 
                        from defaulters_list where is_final = $isFinal and school_class_id = $schoolClassId;";
                        $resultListOfDefaulterExpiredClasses = mysqli_query($this->con, $queryListOfDefaulterExpiredClasses);
                        while ($row = mysqli_fetch_array($resultListOfDefaulterExpiredClasses)) {
                            $dateCreated = $row['date_created'];

                            $defaultersListEndDate = new DateTime($dateCreated);
                            $defaultersListEndDate->modify('+' . $defaulterListInterval . ' month');
                            $defaultersListEndDate = $defaultersListEndDate->format('Y-m-d H:i:s.u');

                            $defaultersListEndDateStrt = strtotime($defaultersListEndDate);
                            $timeRightNowStrt = strtotime($timeRightNow);
                            if($timeRightNowStrt > $defaultersListEndDateStrt){
                                $defaultersListId = $row['defaulters_list_id'];
                                $isSubject = $row['is_subject'];
                                $subjectId = $row['subject_id'];
                                $classes->finalizeDefaultersList($defaultersListId,$isSubject,$subjectId,$schoolClassId,
                                    $schoolId, $dateCreated,$defaulterListInterval,$defaultersListEndDate);
                            }
                        }

                        if($classes->checkActiveDefaulterListIsRunningForSchoolId($schoolClassId)){
                            /*Do nothing*/
                        }else{
                            $lastDefaulterListCreationDate = $classes->getLastDefaulterListCreationDateFromSchoolClassId($schoolClassId,1);
                            $lastDefaulterListCreationDate = new DateTime($lastDefaulterListCreationDate);
                            $lastDefaulterListCreationDate = $lastDefaulterListCreationDate->modify('+'.$defaulterListInterval.' month');
                            $lastDefaulterListCreationDate = $lastDefaulterListCreationDate->format('Y-m-d h:i:s');

                            $lastDefaulterListCreationDateStrt = strtotime($lastDefaulterListCreationDate);
                            $timeRightNowStrt = strtotime($timeRightNow);

                            if($timeRightNowStrt > $lastDefaulterListCreationDateStrt){
                                $classes->makeClassDefaulterList($schoolClassId, $courseYearId, $subjectWiseDefaulterList,
                                    $schoolId, $lastDefaulterListCreationDate);
                            }
                        }
                    }else{
                        $todayDate = getTodayDate();
                        $todayDate = new DateTime($todayDate);
                        $todayDate = $todayDate->format('Y-m');
                        $todayDate = new DateTime($todayDate);
                        $todayDate = $todayDate->format('Y-m-d');

                        $lastDefaulterListCreationDate = new DateTime($todayDate);
                        $lastDefaulterListCreationDate->modify('+'.$defaulterListInterval.' month');
                        $lastDefaulterListCreationDate = $lastDefaulterListCreationDate->format('Y-m-d h:i:s');

                        $classes->makeClassDefaulterList($schoolClassId, $courseYearId, $subjectWiseDefaulterList,
                            $schoolId, $lastDefaulterListCreationDate);
                    }
                }
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function makeClassDefaulterList($schoolClassId, $courseYearId, $subjectWiseDefaultersList,
                                           $schoolId, $lastDefaulterListCreationDate)
    {
        try {
            $course = new course();
            $subject = new subject();
            $classes = new classes();

            if($subjectWiseDefaultersList > 0){
                if($course->courseYearHasSem($courseYearId)){
                    $courseSemId = $course->getCurrentCourseSemId($courseYearId);
                    if($course->courseSemHasUnit($courseSemId)){
                        $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                        $queryListOfClassSubjects = "select subject_id from subject_course_unit where course_unit_id = $courseUnitId
                                order by date_created desc;";
                        $resultListOfClassSubjects = mysqli_query($this->con, $queryListOfClassSubjects);
                        while ($row = mysqli_fetch_array($resultListOfClassSubjects)) {
                            $subjectId = $row['subject_id'];
                            if($subject->getIsDeletedFromSubjectId($subjectId) > 0){
                                /*Do nothing*/
                            }else{
                                $isSubject = 1;
                                $classes->generateDefaultersListFromSchoolClassId($lastDefaulterListCreationDate,
                                    $schoolClassId, $schoolId, $isSubject, $subjectId);
                            }
                        }
                    }else{
                        $queryListOfClassSubjects = "select subject_id from subject_course_sem where course_sem_id = $courseSemId
                                order by date_created desc;";
                        $resultListOfClassSubjects = mysqli_query($this->con, $queryListOfClassSubjects);
                        while ($row = mysqli_fetch_array($resultListOfClassSubjects)) {
                            $subjectId = $row['subject_id'];
                            if($subject->getIsDeletedFromSubjectId($subjectId) > 0){
                                /*Do nothing*/
                            }else{
                                $isSubject = 1;
                                $classes->generateDefaultersListFromSchoolClassId($lastDefaulterListCreationDate,
                                    $schoolClassId, $schoolId, $isSubject, $subjectId);
                            }
                        }
                    }
                }else{
                    $queryListOfClassSubjects = "select subject_id from subjects where course_year_id = $courseYearId
                                and is_deleted = 0 order by date_created desc;";
                    $resultListOfClassSubjects = mysqli_query($this->con, $queryListOfClassSubjects);
                    while ($row = mysqli_fetch_array($resultListOfClassSubjects)) {
                        $subjectId = $row['subject_id'];
                        $isSubject = 1;
                        $classes->generateDefaultersListFromSchoolClassId($lastDefaulterListCreationDate,
                            $schoolClassId, $schoolId, $isSubject, $subjectId);
                    }
                }
            }else{
                $isSubject = 0;
                $subjectId = null;
                $classes->generateDefaultersListFromSchoolClassId($lastDefaulterListCreationDate,
                    $schoolClassId, $schoolId, $isSubject, $subjectId);
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getActiveDefaultersListIdFromSchoolClassIdAndSubjectId($schoolClassId,$subjectId)
    {
        try {
            $defaultersListId = 0;
            $queryListOfClassesDefaultersList = "select defaulters_list_id 
            from defaulters_list where school_class_id = $schoolClassId
            and subject_id = $subjectId and is_subject = 1 and is_final = 0 order by date_created desc limit 1;";
            $resultListOfClassesDefaultersList = mysqli_query($this->con, $queryListOfClassesDefaultersList);
            while ($row = mysqli_fetch_array($resultListOfClassesDefaultersList)) {
                $defaultersListId = $row['defaulters_list_id'];
            }

            return $defaultersListId;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getActiveDefaultersListIdFromSchoolClassId($schoolClassId)
    {
        try {
            $defaultersListId = 0;
            $queryListOfClassesDefaultersList = "select defaulters_list_id 
            from defaulters_list where school_class_id = $schoolClassId
            and is_final = 0 and is_subject = 0 order by date_created desc limit 1;";
            $resultListOfClassesDefaultersList = mysqli_query($this->con, $queryListOfClassesDefaultersList);
            while ($row = mysqli_fetch_array($resultListOfClassesDefaultersList)) {
                $defaultersListId = $row['defaulters_list_id'];
            }

            return $defaultersListId;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectIdFromDefaultersListId($defaultersListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM defaulters_list WHERE defaulters_list_id = ?;");
            $stmt->bind_param("i", $defaultersListId);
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

    private function getLastDefaulterListCreationDateFromSchoolClassId($schoolClassId,$isFinal)
    {
        try {
            $dateCreated = "";
            $queryListOfClassesDefaultersList = "select date_created from defaulters_list where school_class_id = $schoolClassId
            and is_final = $isFinal order by date_created desc limit 1;";
            $resultListOfClassesDefaultersList = mysqli_query($this->con, $queryListOfClassesDefaultersList);
            while ($row = mysqli_fetch_array($resultListOfClassesDefaultersList)) {
                $dateCreated = $row['date_created'];
            }

            return $dateCreated;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfSchoolClassIdExistsInDefaulterList($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT defaulters_list_id 
            FROM defaulters_list WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkActiveDefaulterListIsRunningForSchoolId($schoolClassId)
    {
        try {
            $isFinal = 0;
            $isSubject = 0;
            $stmt = $this->con->prepare("SELECT defaulters_list_id 
            FROM defaulters_list WHERE school_class_id = ? AND is_final = ? AND is_subject = ?;");
            $stmt->bind_param("iii", $schoolClassId,$isFinal,$isSubject);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT defaulters_list_student_id FROM defaulters_list_students 
            WHERE defaulters_list_id = ? AND student_id = ? AND school_id = ?;");
            $stmt->bind_param("iii", $defaultersListId, $studentId, $schoolId);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDefaultersListStudentIdFromStudentId($defaultersListId, $schoolId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT defaulters_list_student_id FROM defaulters_list_students 
            WHERE defaulters_list_id = ? AND student_id = ? AND school_id = ?;");
            $stmt->bind_param("iii", $defaultersListId, $studentId, $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($defaultersListStudentId);
                $stmt->fetch();
                $stmt->close();
                return $defaultersListStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function generateDefaultersListFromSchoolClassId($lastDefaulterListCreationDate, $schoolClassId, 
                                                             $schoolId, $isSubject, $subjectId)
    {
        try {
            $isFinal = 0;
            $notificationSent = 0;
            
            if($isSubject > 0){
                $stmt = $this->con->prepare("INSERT INTO defaulters_list (school_class_id, notification_sent, 
                is_final, date_created, school_id, is_subject, subject_id)
                VALUES (?,?,?,?,?,?,?);");
                $stmt->bind_param("iiisiii", $schoolClassId, $notificationSent,
                    $isFinal, $lastDefaulterListCreationDate, $schoolId, $isSubject,$subjectId);
                if ($stmt->execute()) {
                    return true;
                }else{
                    return false;
                }
            }else{
                $stmt = $this->con->prepare("INSERT INTO defaulters_list (
                school_class_id, notification_sent, is_final, date_created, school_id, is_subject)
                VALUES (?,?,?,?,?,?);");
                $stmt->bind_param("iiisii", $schoolClassId, $notificationSent,
                    $isFinal, $lastDefaulterListCreationDate, $schoolId, $isSubject);
                if ($stmt->execute()) {
                    return true;
                }else{
                    return false;
                }
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function finalizeDefaultersList($defaultersListId, $isSubject, $subjectId, $schoolClassId,
                                            $schoolId, $dateCreated, $defaulterListInterval,
                                            $defaultersListEndDate)
    {
        try {
            $classes = new classes();
            $attendance = new attendance();

            $defaulterAttendanceCutOff = $classes->getDefaulterAttendanceCutOffFromSchoolClassId($schoolClassId);

            $isFinal = 1;
            $iterator = 0;

            if($classes->setIsFinalFromDefaulterListId($defaultersListId,$isFinal)){
                if($isSubject > 0){
                    $queryListOfDefaulterListStudent = "select student_id, total_lectures, lectures_attended from defaulters_list_students 
                    where defaulters_list_id = $defaultersListId order by lectures_attended asc;";
                    $resultListOfDefaulterListStudent = mysqli_query($this->con, $queryListOfDefaulterListStudent);
                    while ($row = mysqli_fetch_array($resultListOfDefaulterListStudent)) {
                        $studentId = $row['student_id'];
                        $totalLectures = $row['total_lectures'];
                        $lecturesAttended = $row['lectures_attended'];

                        if($lecturesAttended == $totalLectures){
                            /*Do nothing*/
                        }else{
                            $attendancePercentage = ($lecturesAttended/$totalLectures)*100;
                            $attendancePercentage = round($attendancePercentage,0);
                            if($attendancePercentage > $defaulterAttendanceCutOff){
                                /*Do nothing*/
                            }else{
                                $iterator++;
                                $attendance->notifyStudentAndParentOfSubjectDefaulterList($studentId,$schoolId, $dateCreated, $defaulterListInterval,
                                    $totalLectures,$lecturesAttended,$attendancePercentage,$subjectId,$defaulterAttendanceCutOff,$schoolClassId,
                                    $defaultersListEndDate);
                            }
                        }
                    }

                    if($subjectId > 0){
                        $attendance->notifySchoolAdminOfClassSubjectDefaulterList($iterator,$schoolId, $dateCreated, $defaulterListInterval,
                            $schoolClassId,$subjectId, $defaultersListEndDate);
                    }
                }else{
                    $queryListOfDefaulterListStudent = "select student_id, total_lectures, lectures_attended from defaulters_list_students 
                    where defaulters_list_id = $defaultersListId order by lectures_attended asc;";
                    $resultListOfDefaulterListStudent = mysqli_query($this->con, $queryListOfDefaulterListStudent);
                    while ($row = mysqli_fetch_array($resultListOfDefaulterListStudent)) {
                        $studentId = $row['student_id'];
                        $totalLectures = $row['total_lectures'];
                        $lecturesAttended = $row['lectures_attended'];

                        if($lecturesAttended == $totalLectures){
                            /*Do nothing*/
                        }else{
                            $attendancePercentage = ($lecturesAttended/$totalLectures)*100;
                            $attendancePercentage = round($attendancePercentage,0);
                            if($attendancePercentage > $defaulterAttendanceCutOff){
                                /*Do nothing*/
                            }else{
                                $iterator++;
                                $attendance->notifyStudentAndParentOfDefaulterList($studentId,$schoolId, $dateCreated, $defaulterListInterval,
                                    $totalLectures,$lecturesAttended,$attendancePercentage,$defaulterAttendanceCutOff,$schoolClassId,
                                    $defaultersListEndDate);
                            }
                        }
                    }

                    $attendance->notifySchoolAdminOfClassDefaulterList($iterator,$schoolId, $dateCreated, $defaulterListInterval,
                        $schoolClassId, $defaultersListEndDate);
                }
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createDefaultersListStudentEntryFromStudentId($defaultersListId, $schoolId, $studentId, $isPresent)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO defaulters_list_students (school_id, student_id, defaulters_list_id,
            total_lectures,lectures_attended, date_created)
            VALUES (?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $totalLectures = 1;
            $stmt->bind_param("iiiiis", $schoolId, $studentId, $defaultersListId,
                $totalLectures, $isPresent, $dateCreated);
            if ($stmt->execute()) {
                return true;
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addRemoveDefaulterListCounter($defaultersListStudentId, $isPresent)
    {
        try {
            $stmt = $this->con->prepare("UPDATE defaulters_list_students SET total_lectures = (total_lectures + 1),
            lectures_attended = (lectures_attended + ?),date_created = ? 
            WHERE defaulters_list_students.defaulters_list_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $defaultersListStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                echo 'reached addRemoveDefaulterListCounter error ' . $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function correctDefaulterListEntry($defaultersListStudentId, $isPresent)
    {
        try {
            if($isPresent > 0){
                $stmt = $this->con->prepare("UPDATE defaulters_list_students SET
                lectures_attended = (lectures_attended + 1),date_created = ? 
                WHERE defaulters_list_students.defaulters_list_student_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("si", $dateModified, $defaultersListStudentId);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();
                    return true;
                } else {
                    echo 'reached correctDefaulterListEntry error ' . $stmt->error;
                    $stmt->close();
                    return false;
                }
            }else{
                $stmt = $this->con->prepare("UPDATE defaulters_list_students SET
                lectures_attended = (lectures_attended - 1),date_created = ? 
                WHERE defaulters_list_students.defaulters_list_student_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("si", $dateModified, $defaultersListStudentId);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();
                    return true;
                } else {
                    echo 'reached correctDefaulterListEntry error ' . $stmt->error;
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsFinalFromDefaulterListId($defaultersListId, $isFinal)
    {
        try {
            $stmt = $this->con->prepare("UPDATE defaulters_list SET is_final = ?
            WHERE defaulters_list.defaulters_list_id = ?;");
            $stmt->bind_param("ii", $isFinal,  $defaultersListId);
            if ($stmt->execute()) {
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

    public function checkIfDefaultersListIdExistsInDefaultersListStudents($defaultersListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT defaulters_list_student_id FROM defaulters_list_students WHERE defaulters_list_id = ?;");
            $stmt->bind_param("i", $defaultersListId);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolClassIdFromDefaultersListId($defaultersListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM defaulters_list 
            WHERE defaulters_list_id = ?;");
            $stmt->bind_param("i", $defaultersListId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolClassId);
                $stmt->fetch();
                $stmt->close();
                return $schoolClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDateCreatedFromDefaultersListId($defaultersListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM defaulters_list 
            WHERE defaulters_list_id = ?;");
            $stmt->bind_param("i", $defaultersListId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateCreated);
                $stmt->fetch();
                $stmt->close();
                return $dateCreated;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromSchoolClassId($schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM school_class WHERE school_class_id = ?;");
            $stmt->bind_param("i", $schoolClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolId);
                $stmt->fetch();
                $stmt->close();
                return $schoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsPromotedToExStudentFromSchoolClassId($isPromotedToExStudent, $schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_class SET is_promoted_to_ex_student = ?, date_modified = ? 
            WHERE school_class.school_class_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPromotedToExStudent, $dateModified, $schoolClassId);
            if ($stmt->execute()) {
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

    public function selectNonPromotedSchoolClasses($selectId)
    {
        try {
            $isDeleted = 0;
            $isPromoted = 0;
            $responseListOfStreams = array();

            $queryListOfStreams = "SELECT school_class_id, class_name, class_has_image, class_image_link, 
            class_abb, class_description FROM school_class where is_deleted = $isDeleted 
            and school_id = $selectId and is_promoted_to_ex_student = $isPromoted ORDER BY class_name ASC ;";

            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $schoolClassId = $row['school_class_id'];
                $schoolClassTitle = $row['class_name'];
                $schoolClassHasImage = $row['class_has_image'];
                $schoolClassImageLink = $row['class_image_link'];
                $schoolClassAbb = $row['class_abb'];
                $schoolClassDescription = $row['class_description'];

                array_push($responseListOfStreams, array(
                    '1' => $schoolClassId,
                    '2' => $schoolClassTitle,
                    '3' => $schoolClassDescription,
                    '4' => $schoolClassHasImage,
                    '5' => $schoolClassImageLink,
                    '6' => $schoolClassAbb
                ));
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

