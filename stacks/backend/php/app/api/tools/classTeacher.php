<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class classTeacher
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'division.php';
        require_once 'teacher.php';
        require_once 'user.php';
        require_once 'school.php';
        require_once 'teacher.php';
        require_once 'notifications.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'contacts.php';
        require_once 'news.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getNonDeletedClassTeacherIdFromTeacherId($userAccountId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE teacher_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $userAccountId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE school_div_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolDivId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolDivisionIdFromClassTeacherId($classTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM class_teacher WHERE class_teacher_id = ?;");
            $stmt->bind_param("i", $classTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function assignClassTeacher($teacherId, $schoolDivId, $schoolId,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $division = new division();
        $teacher = new teacher();
        $classTeacher = new classTeacher();
        $news = new news();

        if($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)){
            $currentClassTeacherId = $this->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            $currentClassTeacherTeacherId = $this->getTeacherIdFromClassTeacherId($currentClassTeacherId);

            if ($teacherId == $currentClassTeacherTeacherId) {
                return true;
            } else {
                if ($classTeacher->removeClassTeacher($schoolDivId)) {
                    if ($classTeacher->teacherSchoolDivExitsInClassTeacher($teacherId, $schoolDivId)) {
                        $classTeacherId = $classTeacher->getClassTeacherIdFromTeacherIdAndSchoolDivisionId($teacherId, $schoolDivId);
                        $isDeleted = $classTeacher->getIsDeletedFromClassTeacherId($classTeacherId);
                        if ($isDeleted > 0) {
                            $newIsDeleted = 0;
                            if ($classTeacher->setIsDeletedFromClassTeacherId($newIsDeleted, $classTeacherId)) {
                                $classTeacherSelected = 1;
                                $division->setClassTeacherSelectedFromSchoolDivId($classTeacherSelected, $schoolDivId);
                                $isClassTeacher = 1;
                                $teacher->setIsClassTeacherFromTeacherId($isClassTeacher, $teacherId);

                                $teacherNewUserSubAccountType = "TeacherTypeA";
                                $teacher->setUserSubAccountTypeFromTeacherId($teacherNewUserSubAccountType, $teacherId);

                                $teacherNewUserSubAccountType = "TeacherTypeB";
                                $teacher->setUserSubAccountTypeFromTeacherId($teacherNewUserSubAccountType, $currentClassTeacherTeacherId);

                                $this->notifyTeacherOfClassTeacherAppointment($teacherId, $schoolDivId);
                                $this->notifyStudentsAndGuardiansOfClassTeacherAppointment($teacherId, $schoolDivId);

                                $news->makeTeacherNewsAuthoriser($teacherId,$schoolDivId);
                                $news->removeTeacherAsNewsAuthoriser($currentClassTeacherTeacherId,$schoolDivId);

                                $this->clearAllOtherSchoolDivOfThisTeacherInClassTeacher($teacherId, $schoolDivId);
                                $this->clearAllOtherTeacherOfThisSchoolDivInClassTeacher($teacherId, $schoolDivId);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            return true;
                        }
                    } else {
                        $stmt = $this->con->prepare("INSERT INTO class_teacher (school_id, school_div_id, teacher_id, is_deleted, 
                        created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
                        VALUES (?,?,?,?,?,?,?,?,?);");
                        $dateCreated = getServerTimeComplete();
                        $isDeleted = 0;
                        $stmt->bind_param("iiiiiisss", $schoolId, $schoolDivId, $teacherId, $isDeleted,
                            $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $this->notifyTeacherOfClassTeacherAppointment($teacherId, $schoolDivId);
                            $this->notifyStudentsAndGuardiansOfClassTeacherAppointment($teacherId, $schoolDivId);

                            $this->clearAllOtherSchoolDivOfThisTeacherInClassTeacher($teacherId, $schoolDivId);
                            $this->clearAllOtherTeacherOfThisSchoolDivInClassTeacher($teacherId, $schoolDivId);

                            $classTeacherSelected = 1;
                            $division->setClassTeacherSelectedFromSchoolDivId($classTeacherSelected, $schoolDivId);
                            $isClassTeacher = 1;
                            $teacher->setIsClassTeacherFromTeacherId($isClassTeacher, $teacherId);

                            $teacherNewUserSubAccountType = "TeacherTypeA";
                            $teacher->setUserSubAccountTypeFromTeacherId($teacherNewUserSubAccountType, $teacherId);

                            $teacherNewUserSubAccountType = "TeacherTypeB";
                            $teacher->setUserSubAccountTypeFromTeacherId($teacherNewUserSubAccountType, $currentClassTeacherTeacherId);

                            $news->makeTeacherNewsAuthoriser($teacherId,$schoolDivId);
                            $news->removeTeacherAsNewsAuthoriser($currentClassTeacherTeacherId,$schoolDivId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    return false;
                }
            }
        }else{
            if($classTeacher->checkTeacherIsClassTeacher($teacherId) > 0){
                $newIsDeleted = 1;
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($teacherId);
                $currentSchoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                if ($classTeacher->setIsDeletedFromClassTeacherId($newIsDeleted, $classTeacherId)) {
                    $news->removeTeacherAsNewsAuthoriser($teacherId,$currentSchoolDivId);

                    $teacherNewUserSubAccountType = "TeacherTypeB";
                    $teacher->setUserSubAccountTypeFromTeacherId($teacherNewUserSubAccountType, $teacherId);
                }
            }

            $stmt = $this->con->prepare("INSERT INTO class_teacher (school_id, school_div_id, teacher_id, is_deleted, 
                        created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
                        VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iiiiiisss", $schoolId, $schoolDivId, $teacherId, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $this->notifyTeacherOfClassTeacherAppointment($teacherId, $schoolDivId);
                $this->notifyStudentsAndGuardiansOfClassTeacherAppointment($teacherId, $schoolDivId);

                $this->clearAllOtherSchoolDivOfThisTeacherInClassTeacher($teacherId, $schoolDivId);
                $this->clearAllOtherTeacherOfThisSchoolDivInClassTeacher($teacherId, $schoolDivId);

                $classTeacherSelected = 1;
                $division->setClassTeacherSelectedFromSchoolDivId($classTeacherSelected, $schoolDivId);
                $isClassTeacher = 1;
                $teacher->setIsClassTeacherFromTeacherId($isClassTeacher, $teacherId);

                $teacherNewUserSubAccountType = "TeacherTypeA";
                $teacher->setUserSubAccountTypeFromTeacherId($teacherNewUserSubAccountType, $teacherId);

                $news->makeTeacherNewsAuthoriser($teacherId,$schoolDivId);
                return true;
            } else {
                return false;
            }
        }
    }

    public function listOfAllClassTeachers($isDeleted)
    {
        try {
            $queryListOfClassTeachers = "SELECT * FROM class_teacher where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfClassTeachers = array();
            $user = new user();
            $division = new division();
            $school = new school();
            $teacher = new teacher();

            $resultListOfClassTeachers = mysqli_query($this->con, $queryListOfClassTeachers);
            while ($row = mysqli_fetch_array($resultListOfClassTeachers)) {

                $classTeacherId = $row['class_teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $teacherId = $row['teacher_id'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolTitle($schoolId);

                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivisionImageLink = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherUserHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherUserImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherUserAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfClassTeachers, array(
                    'class_teacher_id' => $classTeacherId,
                    'school_div_id' => $schoolDivId,
                    'school_id' => $schoolId,
                    'teacher_id' => $teacherId,

                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'teacher_user_name' => $teacherUserName,
                    'teacher_user_has_image' => $teacherUserHasImage,
                    'teacher_user_sub_account_type' => $teacherUserAbb,
                    'teacher_user_image_link' => $teacherUserImageLink,
                    'teacher_user_abb' => $teacherUserAbb,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,

                    'is_deleted' => $isDeleted,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfClassTeachers)) {
                return $responseListOfClassTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolClassTeachers($schoolId, $isDeleted)
    {
        try {
            $queryListOfClassTeachers = "SELECT * FROM class_teacher where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfClassTeachers = array();
            $user = new user();
            $division = new division();
            $school = new school();
            $teacher = new teacher();

            $resultListOfClassTeachers = mysqli_query($this->con, $queryListOfClassTeachers);
            while ($row = mysqli_fetch_array($resultListOfClassTeachers)) {

                $classTeacherId = $row['class_teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $teacherId = $row['teacher_id'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolTitle($schoolId);

                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivisionImageLink = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherUserName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherUserHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherUserImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherUserAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfClassTeachers, array(
                    'class_teacher_id' => $classTeacherId,
                    'school_div_id' => $schoolDivId,
                    'school_id' => $schoolId,
                    'teacher_id' => $teacherId,

                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'teacher_user_name' => $teacherUserName,
                    'teacher_user_has_image' => $teacherUserHasImage,
                    'teacher_user_sub_account_type' => $teacherUserAbb,
                    'teacher_user_image_link' => $teacherUserImageLink,
                    'teacher_user_abb' => $teacherUserAbb,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,

                    'is_deleted' => $isDeleted,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfClassTeachers)) {
                return $responseListOfClassTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function teacherSchoolDivExitsInClassTeacher($teacherId, $schoolDivId)
    {
        $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE teacher_id = ? AND school_div_id = ?;");
        $stmt->bind_param("ii", $teacherId, $schoolDivId);
        if ($stmt->execute()) {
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
        } else {
            $stmt->close();
            return false;
        }
    }

    public function schoolDivExitsInClassTeacher($schoolDivId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE school_div_id = ? AND is_deleted = ?;");
        $stmt->bind_param("ii", $schoolDivId, $isDeleted);
        if ($stmt->execute()) {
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
        } else {
            $stmt->close();
            return false;
        }
    }

    private function getClassTeacherIdFromTeacherIdAndSchoolDivisionId($teacherId, $schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE teacher_id = ? AND school_div_id = ?;");
            $stmt->bind_param("ii", $teacherId, $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromClassTeacherId($classTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM class_teacher WHERE class_teacher_id = ?;");
            $stmt->bind_param("i", $classTeacherId);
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

    private function setIsDeletedFromClassTeacherId($newIsDeleted, $classTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE class_teacher SET is_deleted = ?,date_modified = ? WHERE class_teacher.class_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $classTeacherId);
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

    private function clearAllOtherSchoolDivOfThisTeacherInClassTeacher($teacherId, $schoolDivId)
    {
        try {
            $news = new news();
            $isDeleted = 0;
            $queryListOfAchievementsOfStudent = "select class_teacher_id, teacher_id from class_teacher where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId order by date_modified asc;";
            $resultListOfAchievementsOfStudent = mysqli_query($this->con, $queryListOfAchievementsOfStudent);
            while ($row = mysqli_fetch_array($resultListOfAchievementsOfStudent)) {
                $classTeacherId = $row['class_teacher_id'];
                $currentTeacherId = $row['teacher_id'];
                if ($currentTeacherId == $teacherId) {
                    /* Do nothing */
                } else {
                    $newIsDeleted = 1;
                    if($this->setIsDeletedFromClassTeacherId($newIsDeleted, $classTeacherId)){
                        $news->removeTeacherAsNewsAuthoriser($currentTeacherId,$schoolDivId);
                        $this->notifyTeacherNoLongerClassTeacherFromTeacherId($currentTeacherId, $schoolDivId);
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    private function clearAllOtherTeacherOfThisSchoolDivInClassTeacher($teacherId, $schoolDivId)
    {
        try {
            $news = new news();
            $isDeleted = 0;
            $queryListOfAchievementsOfStudent = "select class_teacher_id, school_div_id, teacher_id from class_teacher 
            where is_deleted = $isDeleted and teacher_id = $teacherId order by date_modified asc;";
            $resultListOfAchievementsOfStudent = mysqli_query($this->con, $queryListOfAchievementsOfStudent);
            while ($row = mysqli_fetch_array($resultListOfAchievementsOfStudent)) {
                $classTeacherId = $row['class_teacher_id'];
                $currentSchoolDivId = $row['school_div_id'];
                $currentTeacherId = $row['teacher_id'];
                if ($currentSchoolDivId == $schoolDivId) {
                    /* Do nothing */
                } else {
                    $newIsDeleted = 1;
                    if($this->setIsDeletedFromClassTeacherId($newIsDeleted, $classTeacherId)){
                        $news->removeTeacherAsNewsAuthoriser($currentTeacherId,$schoolDivId);
                        $this->notifyTeacherNoLongerClassTeacherFromTeacherId($currentTeacherId, $schoolDivId);
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    public function getTeacherIdFromClassTeacherId($classTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM class_teacher WHERE class_teacher_id = ?;");
            $stmt->bind_param("i", $classTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherId);
                $stmt->fetch();
                $stmt->close();
                return $teacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkTeacherIsClassTeacher($teacherId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE is_deleted = ? AND teacher_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $teacherId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return 1;
                } else {
                    $stmt->close();
                    return 0;
                }
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getUnDeletedClassTeacherIdFromTeacherId($teacherId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM class_teacher WHERE teacher_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $teacherId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyTeacherNoLongerClassTeacherFromTeacherId($currentTeacherId, $schoolDivId)
    {
        $teacher = new teacher();
        $division = new division();
        $user = new user();
        $school = new school();

        $typeId = "class_teacher_changes";

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($currentTeacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($currentTeacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $contentTitle = "You are no longer the class teacher of division ' " . $schoolDivName . " ' - Class teacher changes";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $userIsPrime = true;
        if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $currentTeacherId,
            $teacherUserSubAccountType);
    }

    private function notifyTeacherOfClassTeacherAppointment($currentTeacherId, $schoolDivId)
    {
        $teacher = new teacher();
        $division = new division();
        $user = new user();
        $school = new school();

        $typeId = "class_teacher_changes";

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($currentTeacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($currentTeacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $contentTitle = "You have been appointed as the class teacher of division ' " . $schoolDivName . " ' - Class teacher appointment";
        $contentText = "";

        $messageHasImage = 0;
        $messageImageLink = "";

        $userIsPrime = true;
        if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $currentTeacherId,
            $teacherUserSubAccountType);
    }

    private function notifyStudentsAndGuardiansOfClassTeacherAppointment($teacherId, $schoolDivId)
    {
        $teacher = new teacher();
        $division = new division();
        $user = new user();
        $school = new school();

        $typeId = "class_teacher_changes";

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $contentTitle = $teacherName . " has been appointed as the class teacher of division ' " . $schoolDivName . " ' - Class teacher appointment";
        $contentText = "";

        $notificationHasImage = 0;
        $notificationImageLink = "";

        $userIsPrime = true;
        if ($user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $sendSms = false;
        $smsText = "";

        $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $isDeleted = 0;
        $appActivated = 0;
        $queryListOfChatUsers = "select student_id, prime_id, user_sub_account_type from prime_students 
        where is_deleted = $isDeleted and school_div_id = $schoolDivId
        and student_activate_app = $appActivated order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $studentId = $row['student_id'];
            $studentUserPrimeId = $row['prime_id'];
            $studentUserSubAccountType = $row['user_sub_account_type'];
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
        }
    }

    public function sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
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
        $largeIconAbb = "CT";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "class_teacher";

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

    private function sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                                           $smsText, $contentTitle, $contentText,
                                                           $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                           $notificationImageLink, $userId, $userIsPrime,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $guardian = new guardian();
            $student = new student();
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "CT";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "class_teacher";

            if ($notificationHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $notificationImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($userAccountId);
            $studentName = $student->getStudentNameFromStudentId($userAccountId);

            $contentTitle = $studentName . "'s : " . $contentTitle;
            $isPrime = true;

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($userAccountId);

                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);

                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function removeClassTeacher($schoolDivId)
    {
        try {
            $classTeacher = new classTeacher();
            $contacts = new contacts();
            $teacher = new teacher();

            $isDeleted = 0;
            $newIsDeleted = 1;
            $queryListOfClassTeachersOfSchoolDiv = "select teacher_id, class_teacher_id from class_teacher 
                    where is_deleted = $isDeleted and school_div_id = $schoolDivId order by date_created;";
            $resultListOfClassTeachersOfSchoolDiv = mysqli_query($this->con, $queryListOfClassTeachersOfSchoolDiv);
            while ($row = mysqli_fetch_array($resultListOfClassTeachersOfSchoolDiv)) {
                $classTeacherId = $row['class_teacher_id'];
                $teacherId = $row['teacher_id'];
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                if ($classTeacher->setIsDeletedFromClassTeacherId($newIsDeleted, $classTeacherId)) {
                    $classTeacher->notifyTeacherNoLongerClassTeacherFromTeacherId($teacherId, $schoolDivId);
                    $classTeacher->notifyStudentsAndGuardiansOfClassTeacherRemoval($teacherId, $schoolDivId);

                    $isDeleted = 0;
                    $newIsDeleted = 1;
                    $queryListOfSchoolSchoolDivStudents = "select prime_id, student_id, user_sub_account_type from prime_students 
                    where is_deleted = $isDeleted and school_div_id = $schoolDivId order by date_created;";
                    $resultListOfSchoolSchoolDivStudents = mysqli_query($this->con, $queryListOfSchoolSchoolDivStudents);
                    while ($row = mysqli_fetch_array($resultListOfSchoolSchoolDivStudents)) {
                        /*Student - Contact Removal*/
                        $studentUserPrimeId = $row['prime_id'];
                        $studentId = $row['student_id'];
                        $studentUserSubAccountType = $row['user_sub_account_type'];
                        if ($contacts->contactExistsNonDeleted($studentUserPrimeId, $studentId, $studentUserSubAccountType,
                            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType)
                        ) {
                            $contactId = $contacts->getContactIdFromDetails($studentUserPrimeId, $studentId, $studentUserSubAccountType,
                                $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $contacts->setIsDeletedFromContactId($newIsDeleted, $contactId);

                            $queryListOfSchoolStudentGuardians = "select prime_id, guardian_id, user_sub_account_type from prime_guardians 
                            where is_deleted = $isDeleted and student_id = $studentId order by date_created;";
                            $resultListOfSchoolStudentGuardians = mysqli_query($this->con, $queryListOfSchoolStudentGuardians);
                            while ($row = mysqli_fetch_array($resultListOfSchoolStudentGuardians)) {
                                /*Guardian - Contact Removal*/
                                $guardianUserPrimeId = $row['prime_id'];
                                $guardianId = $row['guardian_id'];
                                $guardianUserSubAccountType = $row['user_sub_account_type'];
                                if ($contacts->contactExistsNonDeleted($guardianUserPrimeId, $guardianId, $guardianUserSubAccountType,
                                    $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType)
                                ) {
                                    $contactId = $contacts->getContactIdFromDetails($guardianUserPrimeId, $guardianId, $guardianUserSubAccountType,
                                        $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                                    $contacts->setIsDeletedFromContactId($newIsDeleted, $contactId);
                                }
                            }
                        }
                    }
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentsAndGuardiansOfClassTeacherRemoval($teacherId, $schoolDivId)
    {
        $teacher = new teacher();
        $division = new division();
        $user = new user();
        $school = new school();

        $typeId = "class_teacher_changes";

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $contentTitle = $teacherName . " is no longer the class teacher of division ' " . $schoolDivName . " ' - Class teacher removal";
        $contentText = "";

        $notificationHasImage = 0;
        $notificationImageLink = "";

        $userIsPrime = true;
        if ($user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $sendSms = false;
        $smsText = "";

        $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $isDeleted = 0;
        $appActivated = 0;
        $queryListOfChatUsers = "select student_id, prime_id, user_sub_account_type from prime_students 
        where is_deleted = $isDeleted and school_div_id = $schoolDivId
        and student_activate_app = $appActivated order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $studentId = $row['student_id'];
            $studentUserPrimeId = $row['prime_id'];
            $studentUserSubAccountType = $row['user_sub_account_type'];
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
        }
    }
}

