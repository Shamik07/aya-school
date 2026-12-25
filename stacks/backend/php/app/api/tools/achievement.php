<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class achievement
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'school.php';
        require_once 'student.php';
        require_once 'notifications.php';
        require_once 'teacher.php';
        require_once 'classTeacher.php';
        require_once 'division.php';
        require_once 'classes.php';
        require_once 'general.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createAchievement($title, $description, $points, $achievementImageLink,
                                      $achievementHasImage, $achievementAbb, $schoolDivId, $schoolClassId,
                                      $achievementHasTitleImage, $achievementTitleImageLink,
                                      $schoolId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            if (strcasecmp($userAccountType, 'teacher') == 0) {
                $teacher = new teacher();
                $pointsRemaining = $teacher->getRemainingPointsFromTeacherId($userAccountId);
                $createdByTeacher = 1;
                $isAwarded = 0;
                if ($pointsRemaining >= $points) {
                    $stmt = $this->con->prepare("INSERT INTO achievements (school_id, school_class_id, school_div_id, 
                    is_deleted, type, title, description,points,achievement_abb,achievement_has_image,
                    achievement_image_link,created_by_teacher,is_awarded,date_created,date_modified, 
                    achievement_has_title_image, achievement_title_image_link) 
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $isDeleted = 0;
                    $type = "teacher";

                    $stmt->bind_param("iiiisssisisiissis", $schoolId, $schoolClassId, $schoolDivId, $isDeleted,
                        $type, $title, $description, $points, $achievementAbb, $achievementHasImage,
                        $achievementImageLink, $createdByTeacher, $isAwarded, $dateCreated, $dateCreated,
                        $achievementHasTitleImage, $achievementTitleImageLink);
                    // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                    if ($stmt->execute()) {
                        $achievementId = mysqli_insert_id($this->con);
                        $this->createTeacherInAchievementTeacher($userAccountId, $achievementId);
                        $stmt->close();
                        $newRemainingPoints = $pointsRemaining - $points;
                        $teacher->setRemainingPointsFromTeacherId($userAccountId, $newRemainingPoints);
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                $createdByTeacher = 0;
                $isAwarded = 0;
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $type = "school";
                $stmt = $this->con->prepare("INSERT INTO achievements (school_id, school_class_id, school_div_id,
                    is_deleted, type, title, description,points,achievement_abb,achievement_has_image,achievement_image_link,
                    created_by_teacher,is_awarded,date_created,date_modified,
                    achievement_has_title_image,achievement_title_image_link) 
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                $stmt->bind_param("iiiisssisisiissis", $schoolId, $schoolClassId, $schoolDivId, $isDeleted,
                    $type, $title, $description, $points, $achievementAbb, $achievementHasImage,
                    $achievementImageLink, $createdByTeacher, $isAwarded, $dateCreated, $dateCreated,
                    $achievementHasTitleImage, $achievementTitleImageLink);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if ($stmt->execute()) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateAchievement($achievementId, $title, $description, $points,
                                      $achievementImageLink, $achievementHasImage, $achievementAbb,
                                      $achievementHasTitleImage, $achievementTitleImageLink,
                                      $schoolDivId, $schoolClassId, $isDeleted)
    {
        try {
            $isAwarded = $this->getIsAwardedFromAchievementId($achievementId);
            $teacher = new teacher();
            if ($isAwarded > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    if ($this->setIsDeletedFromAchievementId($isDeleted, $achievementId)) {
                        $type = $this->getTypeFromAchievementId($achievementId);
                        if (strcasecmp($type, 'teacher') == 0) {
                            $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                            $this->setIsDeletedFromAchievementIdAndTeacherId($isDeleted, $achievementId, $teacherId);
                        }
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $currentAchievementPoints = $this->getPointFromAchievementId($achievementId);
                    if ($points == $currentAchievementPoints) {
                        try {
                            $dateModified = getServerTimeComplete();
                            $stmt = $this->con->prepare("UPDATE achievements SET title = ?,description = ?,
                            achievement_image_link = ?,achievement_has_image = ?,achievement_abb = ?,school_div_id = ?,
                            school_class_id = ?,date_modified = ?, achievement_has_title_image = ?, achievement_title_image_link = ?
                            WHERE achievement_id = ?;");
                            $stmt->bind_param("sssisiisisi", $title, $description, $achievementImageLink, $achievementHasImage, $achievementAbb,
                                $schoolDivId, $schoolClassId, $dateModified, $achievementHasTitleImage, $achievementTitleImageLink,
                                $achievementId);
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
                    } else {
                        $type = $this->getTypeFromAchievementId($achievementId);
                        if (strcasecmp($type, 'teacher') == 0) {
                            $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                            $pointsRemaining = $teacher->getRemainingPointsFromTeacherId($teacherId);
                            $totalCurrentAchievements = $pointsRemaining + $currentAchievementPoints;
                            if ($totalCurrentAchievements >= $points) {
                                $dateModified = getServerTimeComplete();
                                try {
                                    $stmt = $this->con->prepare("UPDATE achievements SET title = ?,description = ?,
                                    achievement_image_link = ?,achievement_has_image = ?,
                                    achievement_abb = ?,school_div_id = ?,school_class_id = ?,points = ?,date_modified = ?, 
                                    achievement_has_title_image = ?, achievement_title_image_link = ? 
                                    WHERE achievement_id = ?;");
                                    $stmt->bind_param("sssisiiisisi", $title, $description, $achievementImageLink, $achievementHasImage, $achievementAbb,
                                        $schoolDivId, $schoolClassId, $points, $dateModified, $achievementHasTitleImage, $achievementTitleImageLink,
                                        $achievementId);
                                    if ($stmt->execute()) {
                                        $teacher->setRemainingPointsFromTeacherId($teacherId, $totalCurrentAchievements);
                                        $newRemainingPoints = $totalCurrentAchievements - $points;
                                        $teacher->setRemainingPointsFromTeacherId($teacherId, $newRemainingPoints);
                                        return true;
                                    } else {
                                        $stmt->close();
                                        return false;
                                    }
                                } catch (Exception $e) {
                                    echo 'Caught exception: ', $e->getMessage(), "\n";
                                    return false;
                                }
                            } else {
                                return false;
                            }
                        } else {
                            $dateModified = getServerTimeComplete();
                            try {
                                $stmt = $this->con->prepare("UPDATE achievements SET title = ?,description = ?,achievement_image_link = ?,achievement_has_image = ?,
                                    achievement_abb = ?,school_div_id = ?,school_class_id = ?,points = ?,date_modified = ? WHERE achievement_id = ?;");
                                $stmt->bind_param("sssisiiisi", $title, $description, $achievementImageLink, $achievementHasImage, $achievementAbb,
                                    $schoolDivId, $schoolClassId, $points, $dateModified, $achievementId);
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
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                              $achievementHasImage, $achievementAbb, $studentId,
                                              $achievementHasTitleImage, $achievementTitleImageLink, $schoolId)
    {
        try {
            $student = new student();
            $achievement = new achievement();

            $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);
            $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

            $createdByTeacher = 0;
            $isAwarded = 0;
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $type = "school";
            $stmt = $this->con->prepare("INSERT INTO achievements (school_id, school_class_id, school_div_id,
                    is_deleted, type, title, description,points,achievement_abb,achievement_has_image,achievement_image_link,
                    created_by_teacher,is_awarded,date_created,date_modified,
                    achievement_has_title_image,achievement_title_image_link) 
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $stmt->bind_param("iiiisssisisiissis", $schoolId, $schoolClassId, $schoolDivId, $isDeleted,
                $type, $title, $description, $points, $achievementAbb, $achievementHasImage,
                $achievementImageLink, $createdByTeacher, $isAwarded, $dateCreated, $dateCreated,
                $achievementHasTitleImage, $achievementTitleImageLink);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $achievementId = mysqli_insert_id($this->con);
                $achievement->awardAchievement($achievementId,$studentId);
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

    public function listOfAllDeletedAchievements()
    {
        try {
            $isDeleted = 1;
            $queryListOfDeletedAchievements = "SELECT * FROM achievements where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfDeletedAchievements = array();
            $user = new user();
            $school = new school();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $resultListOfDeletedAchievements = mysqli_query($this->con, $queryListOfDeletedAchievements);
            while ($row = mysqli_fetch_array($resultListOfDeletedAchievements)) {

                $achievementId = $row['achievement_id'];
                $schoolClassId = $row['school_class_id'];
                $schoolDivId = $row['school_div_id'];
                $title = $row['title'];
                $description = $row['description'];
                $points = $row['points'];

                $achievementAbb = $row['achievement_abb'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasImage = $row['achievement_has_image'];
                $isAwarded = $row['is_awarded'];

                $type = $row['type'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolTitle($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassHasImageFromSchoolClassId($schoolClassId);

                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivisionImageLink = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);

                $isDeleted = $row['is_deleted'];

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                }

                $createdByTeacher = $row['created_by_teacher'];
                if ($createdByTeacher > 0) {
                    $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherUserName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                } else {
                    $teacherUserName = "";
                    $teacherUserHasImage = 0;
                    $teacherUserImageLink = "";
                    $teacherUserAbb = "";
                }

                $dateCreated = $row['date_created'];

                array_push($responseListOfDeletedAchievements, array(
                    'achievement_id' => $achievementId,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'title' => $title,
                    'description' => $description,
                    'points' => $points,
                    'achievement_abb' => $achievementAbb,
                    'achievement_image_link' => $achievementImageLink,
                    'achievement_has_image' => $achievementHasImage,
                    'is_awarded' => $isAwarded,
                    'type' => $type,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'is_deleted' => $isDeleted,

                    'teacher_user_name' => $teacherUserName,
                    'teacher_user_has_image' => $teacherUserHasImage,
                    'teacher_user_sub_account_type' => $teacherUserAbb,
                    'teacher_user_image_link' => $teacherUserImageLink,
                    'teacher_user_abb' => $teacherUserAbb,

                    'student_user_name' => $studentUserName,
                    'student_user_has_image' => $studentUserHasImage,
                    'student_user_sub_account_type' => $studentUserAbb,
                    'student_user_image_link' => $studentUserImageLink,
                    'student_user_abb' => $studentUserAbb,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDeletedAchievements)) {
                return $responseListOfDeletedAchievements;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function listOfSchoolDeletedAchievements($schoolId)
    {
        try {
            $isDeleted = 1;
            $queryListOfDeletedAchievements = "SELECT * FROM achievements where is_deleted = $isDeleted and
            school_id = $schoolId ORDER BY date_created DESC;";
            $responseListOfDeletedAchievements = array();
            $user = new user();
            $school = new school();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $resultListOfDeletedAchievements = mysqli_query($this->con, $queryListOfDeletedAchievements);
            while ($row = mysqli_fetch_array($resultListOfDeletedAchievements)) {

                $achievementId = $row['achievement_id'];
                $schoolClassId = $row['school_class_id'];
                $schoolDivId = $row['school_div_id'];
                $title = $row['title'];
                $description = $row['description'];
                $points = $row['points'];

                $achievementAbb = $row['achievement_abb'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasImage = $row['achievement_has_image'];
                $isAwarded = $row['is_awarded'];

                $type = $row['type'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolTitle($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassHasImageFromSchoolClassId($schoolClassId);

                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivisionImageLink = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);

                $isDeleted = $row['is_deleted'];

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                }

                $createdByTeacher = $row['created_by_teacher'];
                if ($createdByTeacher > 0) {
                    $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherUserName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                } else {
                    $teacherUserName = "";
                    $teacherUserHasImage = 0;
                    $teacherUserImageLink = "";
                    $teacherUserAbb = "";
                }

                $dateCreated = $row['date_created'];

                array_push($responseListOfDeletedAchievements, array(
                    'achievement_id' => $achievementId,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'title' => $title,
                    'description' => $description,
                    'points' => $points,
                    'achievement_abb' => $achievementAbb,
                    'achievement_image_link' => $achievementImageLink,
                    'achievement_has_image' => $achievementHasImage,
                    'is_awarded' => $isAwarded,
                    'type' => $type,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'is_deleted' => $isDeleted,

                    'teacher_user_name' => $teacherUserName,
                    'teacher_user_has_image' => $teacherUserHasImage,
                    'teacher_user_sub_account_type' => $teacherUserAbb,
                    'teacher_user_image_link' => $teacherUserImageLink,
                    'teacher_user_abb' => $teacherUserAbb,

                    'student_user_name' => $studentUserName,
                    'student_user_has_image' => $studentUserHasImage,
                    'student_user_sub_account_type' => $studentUserAbb,
                    'student_user_image_link' => $studentUserImageLink,
                    'student_user_abb' => $studentUserAbb,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDeletedAchievements)) {
                return $responseListOfDeletedAchievements;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function listOfAllAchievements()
    {
        try {
            $isDeleted = 0;
            $queryListOfDeletedAchievements = "SELECT * FROM achievements where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfDeletedAchievements = array();
            $user = new user();
            $school = new school();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $resultListOfDeletedAchievements = mysqli_query($this->con, $queryListOfDeletedAchievements);
            while ($row = mysqli_fetch_array($resultListOfDeletedAchievements)) {

                $achievementId = $row['achievement_id'];
                $schoolClassId = $row['school_class_id'];
                $schoolDivId = $row['school_div_id'];
                $title = $row['title'];
                $description = $row['description'];
                $points = $row['points'];

                $achievementAbb = $row['achievement_abb'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasImage = $row['achievement_has_image'];
                $isAwarded = $row['is_awarded'];

                $type = $row['type'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolTitle($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassHasImageFromSchoolClassId($schoolClassId);

                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivisionImageLink = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);

                $isDeleted = $row['is_deleted'];

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                }

                $createdByTeacher = $row['created_by_teacher'];
                if ($createdByTeacher > 0) {
                    $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherUserName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherUserAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                } else {
                    $teacherUserName = "";
                    $teacherUserHasImage = 0;
                    $teacherUserImageLink = "";
                    $teacherUserAbb = "";
                }

                $dateCreated = $row['date_created'];

                array_push($responseListOfDeletedAchievements, array(
                    'achievement_id' => $achievementId,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'title' => $title,
                    'description' => $description,
                    'points' => $points,
                    'achievement_abb' => $achievementAbb,
                    'achievement_image_link' => $achievementImageLink,
                    'achievement_has_image' => $achievementHasImage,
                    'is_awarded' => $isAwarded,
                    'type' => $type,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'is_deleted' => $isDeleted,

                    'teacher_user_name' => $teacherUserName,
                    'teacher_user_has_image' => $teacherUserHasImage,
                    'teacher_user_sub_account_type' => $teacherUserAbb,
                    'teacher_user_image_link' => $teacherUserImageLink,
                    'teacher_user_abb' => $teacherUserAbb,

                    'student_user_name' => $studentUserName,
                    'student_user_has_image' => $studentUserHasImage,
                    'student_user_sub_account_type' => $studentUserAbb,
                    'student_user_image_link' => $studentUserImageLink,
                    'student_user_abb' => $studentUserAbb,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDeletedAchievements)) {
                return $responseListOfDeletedAchievements;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function listOfTeacherAchievements($teacherId, $type)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $achievementPoints = $teacher->getRemainingPointsFromTeacherId($teacherId);
            $achievementStudentRankingHasImage = 1;
            $achievementStudentRankingImageLink = "https://cmkt-image-prd.global.ssl.fastly.net/0.1.0/ps/338896/580/540/m1/fpnw/wm0/141020_-177587441-gold-winner-trophy-cup-flat-icon-.jpg?1423062344&s=457807d4f9542be41fb352e602ce544e";

            $responseAchievementHeader = array(
                '1' => $achievementStudentRankingHasImage,
                '2' => $achievementStudentRankingImageLink,
                '3' => "",
                '4' => "",
                '5' => $achievementPoints
            );

            $isDeleted = 0;
            $queryListOfAchievements = "SELECT achievement_id FROM achievement_teachers 
            where is_deleted = $isDeleted and teacher_id = $teacherId ORDER BY date_created DESC;";
            $responseListOfAchievements = array();
            $resultListOfAchievements = mysqli_query($this->con, $queryListOfAchievements);
            while ($row = mysqli_fetch_array($resultListOfAchievements)) {
                $achievementId = $row['achievement_id'];
                $isAwarded = $this->getIsAwardedFromAchievementId($achievementId);

                $schoolClassId = $this->getSchoolClassIdFromAchievementId($achievementId);
                $schoolDivId = $this->getSchoolDivIdFromAchievementId($achievementId);

                $title = $this->getTitleFromAchievementId($achievementId);
                $description = $this->getDescriptionFromAchievementId($achievementId);
                $points = $this->getPointsFromAchievementId($achievementId);

                $achievementAbb = $this->getAchievementAbbFromAchievementId($achievementId);
                $achievementImageLink = $this->getAchievementImageLinkFromAchievementId($achievementId);
                $achievementHasImage = $this->getAchievementHasImageFromAchievementId($achievementId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $classDivisionTag = "Class - " . $schoolClassName . ", Division - " . $schoolDivisionName;

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    if ($studentUserHasImage > 0) {
                        $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                        $studentUserAbb = "";
                    } else {
                        $studentUserImageLink = "";
                        $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                    }
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                    $studentUserSubAccountType = "";
                    $studentRollNumber = "";
                }

                if ($isAwarded > 0) {
                    $dateModified = $this->getDateModifiedFromAchievementId($achievementId);
                    $dateModified = new DateTime($dateModified);
                    $dateModified = $dateModified->format('jS F Y');
                } else {
                    $dateModified = "";
                }

                $isCreatedBySchool = 0;

                if (strcasecmp($type, 'teacher') == 0) {
                    if ($isAwarded > 0) {
                        array_push($responseListOfAchievements, array(
                            '1' => $achievementId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $points,
                            '5' => $achievementHasImage,
                            '6' => $achievementImageLink,
                            '7' => $achievementAbb,
                            '8' => $studentUserName,
                            '9' => $dateModified,
                            'a' => $studentUserHasImage,
                            'b' => $studentUserImageLink,
                            'c' => $studentUserAbb,
                            'd' => $studentUserSubAccountType,
                            'e' => $classDivisionTag,
                            'f' => $studentRollNumber,
                            'g' => $isAwarded,
                            'h' => $isCreatedBySchool
                        ));
                    }
                } else {
                    array_push($responseListOfAchievements, array(
                        '1' => $achievementId,
                        '2' => $title,
                        '3' => $description,
                        '4' => $points,
                        '5' => $achievementHasImage,
                        '6' => $achievementImageLink,
                        '7' => $achievementAbb,
                        '8' => $studentUserName,
                        '9' => $dateModified,
                        'a' => $studentUserHasImage,
                        'b' => $studentUserImageLink,
                        'c' => $studentUserAbb,
                        'd' => $studentUserSubAccountType,
                        'e' => $classDivisionTag,
                        'f' => $studentRollNumber,
                        'g' => $isAwarded,
                        'h' => $isCreatedBySchool
                    ));
                }
            }

            if (isset($responseListOfAchievements) &&
                isset($responseAchievementHeader)
            ) {
                $json = array(
                    '1' => $responseAchievementHeader,
                    '2' => $responseListOfAchievements
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function listOfStudentAchievements($studentId)
    {
        try {
            $user = new user();
            $school = new school();
            $teacher = new teacher();
            $achievement = new achievement();

            $achievementPoints = $achievement->myAchievementPointsStudent($studentId);
            $achievementRank = $achievement->myAchievementRankingStudent($studentId);

            $achievementStudentRankingHasImage = 0;
            $achievementStudentRankingImageLink = "";
            $achievementStudentRankingAbb = getOrdinalSuffix($achievementRank);

            if ($achievementRank == 1) {
                $achievementStudentRankingHasImage = 1;
                $achievementStudentRankingImageLink = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRuxidCh08qZOO1DtC3xUhkg4dBi0jJIBprwtOnzQdhZc3gVZX4";
            }

            if ($achievementRank == 2) {
                $achievementStudentRankingHasImage = 1;
                $achievementStudentRankingImageLink = "https://freeiconshop.com/wp-content/uploads/edd/medal-pin-flat.png";
            }

            if ($achievementRank == 3) {
                $achievementStudentRankingHasImage = 1;
                $achievementStudentRankingImageLink = "https://cmkt-image-prd.global.ssl.fastly.net/0.1.0/ps/338896/580/540/m1/fpnw/wm0/141020_-177587441-gold-winner-trophy-cup-flat-icon-.jpg?1423062344&s=457807d4f9542be41fb352e602ce544e";
            }

            $responseAchievementHeader = array(
                '1' => $achievementStudentRankingHasImage,
                '2' => $achievementStudentRankingImageLink,
                '3' => $achievementStudentRankingAbb,
                '4' => $achievementRank,
                '5' => $achievementPoints
            );

            $isDeleted = 0;
            $queryListOfAchievements = "SELECT achievement_id FROM achievement_students 
            where is_deleted = $isDeleted and student_id = $studentId 
            ORDER BY date_created DESC;";
            $responseListOfAchievements = array();
            $resultListOfAchievements = mysqli_query($this->con, $queryListOfAchievements);
            while ($row = mysqli_fetch_array($resultListOfAchievements)) {
                $achievementId = $row['achievement_id'];
                $isAwarded = $this->getIsAwardedFromAchievementId($achievementId);
                if ($isAwarded > 0) {
                    $isDeleted = $this->getIsDeletedFromAchievementId($achievementId);
                    if ($isDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $title = $this->getTitleFromAchievementId($achievementId);
                        $description = $this->getDescriptionFromAchievementId($achievementId);
                        $points = $this->getPointsFromAchievementId($achievementId);

                        $achievementAbb = $this->getAchievementAbbFromAchievementId($achievementId);
                        $achievementImageLink = $this->getAchievementImageLinkFromAchievementId($achievementId);
                        $achievementHasImage = $this->getAchievementHasImageFromAchievementId($achievementId);

                        $createdByTeacher = $this->getCreatedByTeacherFromAchievementId($achievementId);
                        if ($createdByTeacher > 0) {
                            $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                            $teacherUserName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $isAwardedByName = $teacherUserName;

                            $teacherUserHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $teacherUserImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $teacherUserAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                            $isAwardedByHasImage = $teacherUserHasImage;
                            $isAwardedByImageLink = $teacherUserImageLink;
                            $isAwardedByAbb = $teacherUserAbb;

                            $isCreatedBySchool = 0;
                        } else {
                            $schoolId = $this->getSchoolIdFromAchievementId($achievementId);
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $isAwardedByName = $schoolTitle;

                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            $schoolImageLink = $school->getPrimeSchoolTitle($schoolId);

                            $isAwardedByHasImage = $schoolHasImage;
                            $isAwardedByImageLink = $schoolImageLink;
                            $isAwardedByAbb = $schoolAbb;
                            $isCreatedBySchool = 1;
                        }

                        $dateModified = $this->getDateModifiedFromAchievementId($achievementId);
                        $dateModified = new DateTime($dateModified);
                        $dateModified = $dateModified->format('jS F Y');

                        array_push($responseListOfAchievements, array(
                            '1' => $achievementId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $points,
                            '5' => $achievementHasImage,
                            '6' => $achievementImageLink,
                            '7' => $achievementAbb,
                            '8' => $isAwardedByName,
                            '9' => $dateModified,
                            'a' => $isAwardedByHasImage,
                            'b' => $isAwardedByImageLink,
                            'c' => $isAwardedByAbb,
                            'd' => "",
                            'e' => "",
                            'f' => "",
                            'g' => $isAwarded,
                            'h' => $isCreatedBySchool
                        ));
                    }
                }
            }

            if (isset($responseListOfAchievements) &&
                isset($responseAchievementHeader)
            ) {
                $json = array(
                    '1' => $responseAchievementHeader,
                    '2' => $responseListOfAchievements
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function listOfDivisionAchievements($schoolDivId)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $achievementPoints = 0;
            $achievementStudentRankingHasImage = 0;
            $achievementStudentRankingImageLink = "0";

            $responseAchievementHeader = array(
                '1' => $achievementStudentRankingHasImage,
                '2' => $achievementStudentRankingImageLink,
                '3' => "",
                '4' => "",
                '5' => $achievementPoints
            );

            $isDeleted = 0;
            $queryListOfAchievements = "SELECT achievement_id,is_awarded,created_by_teacher,title,
            description,points,achievement_abb,achievement_image_link,achievement_has_image,
            achievement_has_title_image,achievement_title_image_link, date_modified,
            school_class_id FROM achievements where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId ORDER BY date_created DESC;";

            $responseListOfAchievements = array();
            $resultListOfAchievements = mysqli_query($this->con, $queryListOfAchievements);
            while ($row = mysqli_fetch_array($resultListOfAchievements)) {
                $achievementId = $row['achievement_id'];
                $isAwarded = $row['is_awarded'];

                $schoolClassId = $row['school_class_id'];

                $title = $row['title'];
                $description = $row['description'];
                $points = $row['points'];

                $achievementAbb = $row['achievement_abb'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasImage = $row['achievement_has_image'];

                $dateModified = $row['date_modified'];
                $createdByTeacher = $row['created_by_teacher'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $classDivisionTag = "Class - " . $schoolClassName . ", Division - " . $schoolDivisionName;

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    if ($studentUserHasImage > 0) {
                        $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                        $studentUserAbb = "";
                    } else {
                        $studentUserImageLink = "";
                        $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                    }
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                    $studentUserSubAccountType = "";
                    $studentRollNumber = "";
                }

                if ($isAwarded > 0) {
                    $dateModified = new DateTime($dateModified);
                    $dateModified = $dateModified->format('jS F Y');
                } else {
                    $dateModified = "";
                }

                if ($createdByTeacher > 0) {
                    $isCreatedBySchool = 0;
                    $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $classDivisionTag = $classDivisionTag . ", Teacher - " . $teacherName;
                } else {
                    $isCreatedBySchool = 1;
                }

                array_push($responseListOfAchievements, array(
                    '1' => $achievementId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $points,
                    '5' => $achievementHasImage,
                    '6' => $achievementImageLink,
                    '7' => $achievementAbb,
                    '8' => $studentUserName,
                    '9' => $dateModified,
                    'a' => $studentUserHasImage,
                    'b' => $studentUserImageLink,
                    'c' => $studentUserAbb,
                    'd' => $studentUserSubAccountType,
                    'e' => $classDivisionTag,
                    'f' => $studentRollNumber,
                    'g' => $isAwarded,
                    'h' => $isCreatedBySchool
                ));
            }

            if (isset($responseListOfAchievements) &&
                isset($responseAchievementHeader)
            ) {
                $json = array(
                    '1' => $responseAchievementHeader,
                    '2' => $responseListOfAchievements
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function listOfClassAchievements($schoolClassId)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $achievementPoints = 0;
            $achievementStudentRankingHasImage = 0;
            $achievementStudentRankingImageLink = "0";

            $responseAchievementHeader = array(
                '1' => $achievementStudentRankingHasImage,
                '2' => $achievementStudentRankingImageLink,
                '3' => "",
                '4' => "",
                '5' => $achievementPoints
            );

            $isDeleted = 0;
            $queryListOfAchievements = "SELECT achievement_id,is_awarded,created_by_teacher,title,
            description,points,achievement_abb,achievement_image_link,achievement_has_image,
            achievement_has_title_image,achievement_title_image_link, date_modified,
            school_div_id FROM achievements where is_deleted = $isDeleted 
            and school_class_id = $schoolClassId ORDER BY date_created DESC;";

            $responseListOfAchievements = array();
            $resultListOfAchievements = mysqli_query($this->con, $queryListOfAchievements);
            while ($row = mysqli_fetch_array($resultListOfAchievements)) {
                $achievementId = $row['achievement_id'];
                $isAwarded = $row['is_awarded'];

                $schoolDivId = $row['school_div_id'];

                $title = $row['title'];
                $description = $row['description'];
                $points = $row['points'];

                $achievementAbb = $row['achievement_abb'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasImage = $row['achievement_has_image'];

                $dateModified = $row['date_modified'];
                $createdByTeacher = $row['created_by_teacher'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $classDivisionTag = "Class - " . $schoolClassName . ", Division - " . $schoolDivisionName;

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    if ($studentUserHasImage > 0) {
                        $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                        $studentUserAbb = "";
                    } else {
                        $studentUserImageLink = "";
                        $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                    }
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                    $studentUserSubAccountType = "";
                    $studentRollNumber = "";
                }

                if ($isAwarded > 0) {
                    $dateModified = new DateTime($dateModified);
                    $dateModified = $dateModified->format('jS F Y');
                } else {
                    $dateModified = "";
                }

                if ($createdByTeacher > 0) {
                    $isCreatedBySchool = 0;
                    $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $classDivisionTag = $classDivisionTag . ", Teacher - " . $teacherName;
                } else {
                    $isCreatedBySchool = 1;
                }

                array_push($responseListOfAchievements, array(
                    '1' => $achievementId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $points,
                    '5' => $achievementHasImage,
                    '6' => $achievementImageLink,
                    '7' => $achievementAbb,
                    '8' => $studentUserName,
                    '9' => $dateModified,
                    'a' => $studentUserHasImage,
                    'b' => $studentUserImageLink,
                    'c' => $studentUserAbb,
                    'd' => $studentUserSubAccountType,
                    'e' => $classDivisionTag,
                    'f' => $studentRollNumber,
                    'g' => $isAwarded,
                    'h' => $isCreatedBySchool
                ));
            }

            if (isset($responseListOfAchievements) &&
                isset($responseAchievementHeader)
            ) {
                $json = array(
                    '1' => $responseAchievementHeader,
                    '2' => $responseListOfAchievements
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function awardAchievement($achievementId, $studentId)
    {
        try {
            if ($this->getIsDeletedFromAchievementId($achievementId) > 0) {
                return false;
            } else {
                if ($this->getStudentExistsInAchievementStudentsFromAchievementIdAndStudentId($achievementId, $studentId)) {
                    $achievementStudentId = $this->getAchievementStudentIdFromAchievementIdAndStudentId($achievementId, $studentId);
                    $achievementStudentIsDeleted = $this->getIsDeletedFromAchievementStudentId($achievementStudentId);
                    if ($achievementStudentIsDeleted > 0) {
                        if ($this->setIsDeletedFromAchievementStudentId(0, $achievementStudentId)) {
                            $this->notifyStudentAndGuardianOfAchievementAwarded($studentId, $achievementId);
                            $achievementType = $this->getTypeFromAchievementId($achievementId);
                            if (strcasecmp($achievementType, 'teacher') == 0) {
                                $this->notifyTeacherOfAchievementAwarded($studentId, $achievementId);
                            }
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return true;
                    }
                } else {
                    $stmt = $this->con->prepare("INSERT INTO achievement_students (achievement_id, student_id, 
                    is_deleted, date_created, date_modified) VALUES (?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $isDeleted = 0;
                    $stmt->bind_param("iiiss", $achievementId, $studentId, $isDeleted, $dateCreated, $dateCreated);
                    // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    if ($stmt->execute()) {
                        $stmt->close();
                        $isAwarded = 1;
                        $this->setIsAwardedFromAchievementId($isAwarded, $achievementId);
                        $this->notifyStudentAndGuardianOfAchievementAwarded($studentId, $achievementId);
                        $achievementType = $this->getTypeFromAchievementId($achievementId);
                        if (strcasecmp($achievementType, 'teacher') == 0) {
                            $this->notifyTeacherOfAchievementAwarded($studentId, $achievementId);
                        }
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function myAchievementRankingStudent($studentId)
    {
        try {
            $student = new student();
            $general = new general();
            $studentRank = 0;
            $rank = 0;

            $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);
            $isDeleted = 0;
            $queryListOfSchoolClassStudents = "select student_id from prime_students 
            where is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created asc;";
            $resultListOfSchoolClassStudents = mysqli_query($this->con, $queryListOfSchoolClassStudents);
            $arrayOfStudentsAchievementPoints = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolClassStudents)) {
                $currentStudentId = $row['student_id'];
                $currentStudentPoints = $this->myAchievementPointsStudent($currentStudentId);
                array_push($arrayOfStudentsAchievementPoints, array(
                    'student_id' => $currentStudentId,
                    'points' => $currentStudentPoints,
                    'rank' => 0
                ));
            }

            $arrayOfStudentsAchievementPoints = $general->valSortDes($arrayOfStudentsAchievementPoints, 'points');
            $iterator = 0;
            $lastScore = false;
            foreach ($arrayOfStudentsAchievementPoints as $row) {
                $iterator++;
                $currentStudentId = $row['student_id'];
                $currentStudentPoints = $row['points'];
                $currentRank = $row['rank'];

                if ($lastScore != $currentStudentPoints) {
                    $lastScore = $currentStudentPoints;
                    $rank = $iterator;
                }

                if ($currentRank == $rank) {
                    /* Do nothing */
                } else {
                    $row['rank'] = $iterator;
                }

                if ($studentId == $currentStudentId) {
                    $studentRank = $iterator;
                }
            }

            return $studentRank;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function myAchievementPointsStudent($studentId)
    {
        try {
            $isDeleted = 0;
            $queryListOfAchievementsOfStudent = "select achievement_id from achievement_students 
            where is_deleted = $isDeleted and student_id = $studentId order by date_modified asc;";
            $resultListOfAchievementsOfStudent = mysqli_query($this->con, $queryListOfAchievementsOfStudent);
            $totalPoints = 0;
            while ($row = mysqli_fetch_array($resultListOfAchievementsOfStudent)) {
                $achievementId = $row['achievement_id'];
                $points = $this->getPointFromAchievementId($achievementId);
                $totalPoints = $points + $totalPoints;
            }
            return $totalPoints;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function myAchievementPointsTeacher($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT remaining_points, total_points 
            FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($remainingPoints, $totalPoints);
                $stmt->fetch();
                $achievementPoints = array();
                $achievementPoints["remaining_points"] = $remainingPoints;
                $achievementPoints["total_points"] = $totalPoints;
                $stmt->close();
                return $achievementPoints;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolAchievements($schoolId)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $classes = new classes();
            $division = new division();
            $student = new student();

            $achievementPoints = 0;
            $achievementStudentRankingHasImage = 0;
            $achievementStudentRankingImageLink = "0";

            $responseAchievementHeader = array(
                '1' => $achievementStudentRankingHasImage,
                '2' => $achievementStudentRankingImageLink,
                '3' => "",
                '4' => "",
                '5' => $achievementPoints
            );

            $isDeleted = 0;
            $queryListOfAchievements = "SELECT achievement_id,is_awarded,created_by_teacher,title,
            description,points,achievement_abb,achievement_image_link,achievement_has_image,
            achievement_has_title_image,achievement_title_image_link, date_modified,
            school_class_id, school_div_id FROM achievements where is_deleted = $isDeleted 
            and school_id = $schoolId ORDER BY date_created DESC;";

            $responseListOfAchievements = array();
            $resultListOfAchievements = mysqli_query($this->con, $queryListOfAchievements);
            while ($row = mysqli_fetch_array($resultListOfAchievements)) {
                $achievementId = $row['achievement_id'];
                $isAwarded = $row['is_awarded'];

                $schoolClassId = $row['school_class_id'];
                $schoolDivId = $row['school_div_id'];

                $title = $row['title'];
                $description = $row['description'];
                $points = $row['points'];

                $achievementAbb = $row['achievement_abb'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasImage = $row['achievement_has_image'];

                $dateModified = $row['date_modified'];
                $createdByTeacher = $row['created_by_teacher'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $classDivisionTag = "Class - " . $schoolClassName . ", Division - " . $schoolDivisionName;

                if ($isAwarded > 0) {
                    $studentId = $this->getStudentIdFromAchievementId($achievementId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    if ($studentUserHasImage > 0) {
                        $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                        $studentUserAbb = "";
                    } else {
                        $studentUserImageLink = "";
                        $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                    }
                } else {
                    $studentUserName = "";
                    $studentUserHasImage = 0;
                    $studentUserImageLink = "";
                    $studentUserAbb = "";
                    $studentUserSubAccountType = "";
                    $studentRollNumber = "";
                }

                if ($isAwarded > 0) {
                    $dateModified = new DateTime($dateModified);
                    $dateModified = $dateModified->format('jS F Y');
                } else {
                    $dateModified = "";
                }

                if ($createdByTeacher > 0) {
                    $isCreatedBySchool = 0;
                    $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $classDivisionTag = $classDivisionTag . ", Teacher - " . $teacherName;
                } else {
                    $isCreatedBySchool = 1;
                }

                array_push($responseListOfAchievements, array(
                    '1' => $achievementId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $points,
                    '5' => $achievementHasImage,
                    '6' => $achievementImageLink,
                    '7' => $achievementAbb,
                    '8' => $studentUserName,
                    '9' => $dateModified,
                    'a' => $studentUserHasImage,
                    'b' => $studentUserImageLink,
                    'c' => $studentUserAbb,
                    'd' => $studentUserSubAccountType,
                    'e' => $classDivisionTag,
                    'f' => $studentRollNumber,
                    'g' => $isAwarded,
                    'h' => $isCreatedBySchool
                ));
            }

            if (isset($responseListOfAchievements) &&
                isset($responseAchievementHeader)
            ) {
                $json = array(
                    '1' => $responseAchievementHeader,
                    '2' => $responseListOfAchievements
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    public function getPointFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT points FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($points);
                $stmt->fetch();
                $stmt->close();
                return $points;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromAchievementId($isDeleted, $achievementId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE achievements SET is_deleted = ?,date_modified = ? 
            WHERE achievements.achievement_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $achievementId);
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

    public function getIsAwardedFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_awarded FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($isAwarded);
                $stmt->fetch();
                $stmt->close();
                return $isAwarded;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createTeacherInAchievementTeacher($teacherId, $achievementId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO achievement_teachers (achievement_id, 
            teacher_id, is_deleted,date_created,date_modified) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iiiss", $achievementId, $teacherId, $isDeleted, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function getTypeFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT type FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($type);
                $stmt->fetch();
                $stmt->close();
                return $type;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherIdFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM achievement_teachers WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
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

    public function getStudentIdFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM achievement_students WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromAchievementIdAndTeacherId($isDeleted, $achievementId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE achievement_teachers SET is_deleted = ?,
            date_modified = ? WHERE achievement_id = ? AND teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isii", $isDeleted, $dateModified, $achievementId, $teacherId);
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

    public function setIsAwardedFromAchievementId($isAwarded, $achievementId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE achievements SET is_awarded = ?,
            date_modified = ? WHERE achievement_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isAwarded, $dateModified, $achievementId);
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

    private function notifyStudentAndGuardianOfAchievementAwarded($studentId, $achievementId)
    {
        /* SMS SENT */
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Av";
        $sendSms = true;
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();
        $notification = new notifications();
        $teacher = new teacher();
        $achievementTitle = $this->getTitleFromAchievementId($achievementId);
        $achievementHasImage = $this->getAchievementHasImageFromAchievementId($achievementId);
        $achievementImageLink = $this->getAchievementImageLinkFromAchievementId($achievementId);
        $achievementPoints = $this->getPointsFromAchievementId($achievementId);
        $achievementDescription = $this->getDescriptionFromAchievementId($achievementId);
        $achievementType = $this->getTypeFromAchievementId($achievementId);

        $isPrime = true;
        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentName = $student->getStudentNameFromStudentId($studentId);
        $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $typeId = "new_achievement_awarded";
        $lines = array();
        $groupTag = "achievements";
        if (strcasecmp($achievementType, 'teacher') == 0) {
            $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
        } else {
            $teacherName = "";
            $teacherHasImage = 0;
            $teacherImageLink = "";
        }

        $contentTitle = "Congratulations! New achievement received :- " . $achievementTitle;

        if (strcasecmp($achievementType, 'teacher') == 0) {
            if ($teacherHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconImageLink = $teacherImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconImageLink = "";
            }
            $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
            if ($achievementHasImage > 0) {
                $notificationType = 1;
                $imageLink = $achievementImageLink;
                $bigText = "";
            } else {
                $notificationType = 2; // big-text
                $imageLink = "";
                $bigText = $contentText . ".\nDescription : " . $achievementDescription;
            }

            $smsText = $contentTitle . "\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . " \nFrom Aya app";

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $studentUserId, $studentUserPrimeId, $studentId, $studentUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
        } else {
            $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
            $hasLargeIcon = false;
            $largeIconImageLink = "";

            if ($achievementHasImage > 0) {
                $notificationType = 1;
                $imageLink = $achievementImageLink;
                $bigText = "";
            } else {
                $notificationType = 2; // big-text
                $imageLink = "";
                $bigText = $contentText . ".\nDescription : " . $achievementDescription;
            }

            $smsText = $contentTitle . "\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . " \nFrom Aya app";

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $studentUserId, $studentUserPrimeId, $studentId, $studentUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
        }

        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        switch ($numberOfGuardians) {
            case 0: {
                /* Do nothing */
            }
                break;

            case 1: {
                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }

            }
                break;

            case 2: {
                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }


                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }


            }
                break;

            case 3: {
                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }

                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines, $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines, $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }


                $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines, $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";

                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }


            }
                break;

            case 4: {
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    if ($teacherHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconImageLink = $teacherImageLink;
                    } else {
                        $hasLargeIcon = false;
                        $largeIconImageLink = "";
                    }
                    $contentText = "Awarded by - " . $teacherName . ". Points - " . $achievementPoints;
                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";
                } else {
                    $contentText = "Awarded by - " . $schoolTitle . ". Points - " . $achievementPoints;
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";

                    if ($achievementHasImage > 0) {
                        $notificationType = 1;
                        $imageLink = $achievementImageLink;
                        $bigText = "";
                    } else {
                        $notificationType = 2; // big-text
                        $imageLink = "";
                        $bigText = $contentText . ".\nDescription : " . $achievementDescription;
                    }

                    $smsText = $contentTitle . "\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . " \nFrom Aya app";
                }

                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                if (strcasecmp($achievementType, 'teacher') == 0) {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }

                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }


                $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }


                $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);
                $contentTitle = "Congratulations! " . $studentName . " received an achievement :- " . $achievementTitle;
                if (strcasecmp($achievementType, 'teacher') == 0) {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                } else {
                    /* Send notification here */
                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }

            }
                break;

            default: {
                /* Do nothing */
            }
                break;
        }
    }

    public function listOfKidStudentAchievements($studentId)
    {
        try {
            $achievement = new achievement();

            $isDeleted = 0;
            $responseListOfAchievements = array();
            $queryListOfAchievements = "SELECT achievement_id FROM achievement_students 
            where is_deleted = $isDeleted and student_id = $studentId ORDER BY date_created DESC;";
            $resultListOfAchievements = mysqli_query($this->con, $queryListOfAchievements);
            while ($row = mysqli_fetch_array($resultListOfAchievements)) {
                $achievementId = $row['achievement_id'];
                $isAwarded = $achievement->getIsAwardedFromAchievementId($achievementId);
                if ($isAwarded > 0) {
                    $isDeleted = $achievement->getIsDeletedFromAchievementId($achievementId);
                    if ($isDeleted > 0) {
                        /*Do nothing*/
                    } else {
                        $title = $achievement->getTitleFromAchievementId($achievementId);
                        $achievementImageLink = $achievement->getAchievementImageLinkFromAchievementId($achievementId);
                        $achievementHasImage = $achievement->getAchievementHasImageFromAchievementId($achievementId);

                        array_push($responseListOfAchievements, array(
                            '1' => $title,
                            '2' => $achievementHasImage,
                            '3' => $achievementImageLink
                        ));
                    }
                }
            }

            if (isset($responseListOfAchievements)
            ) {
                return $responseListOfAchievements;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "";
            return false;
        }
    }

    private function getDateCreatedFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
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

    private function getDateModifiedFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateModified);
                $stmt->fetch();
                $stmt->close();
                return $dateModified;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByTeacherFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_teacher FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByTeacher);
                $stmt->fetch();
                $stmt->close();
                return $createdByTeacher;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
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

    private function getSchoolIdFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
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

    private function getAchievementHasImageFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT achievement_has_image FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($achievementHasImage);
                $stmt->fetch();
                $stmt->close();
                return $achievementHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAchievementImageLinkFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT achievement_image_link FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($achievementImageLink);
                $stmt->fetch();
                $stmt->close();
                return $achievementImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAchievementAbbFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT achievement_abb FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($achievementAbb);
                $stmt->fetch();
                $stmt->close();
                return $achievementAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPointsFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT points FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($points);
                $stmt->fetch();
                $stmt->close();
                return $points;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDescriptionFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($description);
                $stmt->fetch();
                $stmt->close();
                return $description;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolDivIdFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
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

    private function getSchoolClassIdFromAchievementId($achievementId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM achievements WHERE achievement_id = ?;");
            $stmt->bind_param("i", $achievementId);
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

    private function getStudentExistsInAchievementStudentsFromAchievementIdAndStudentId($achievementId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT achievement_student_id 
            FROM achievement_students WHERE achievement_id = ? AND student_id = ?;");
            $stmt->bind_param("ii", $achievementId, $studentId);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAchievementStudentIdFromAchievementIdAndStudentId($achievementId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT achievement_student_id 
            FROM achievement_students WHERE achievement_id = ? AND student_id = ?;");
            $stmt->bind_param("ii", $achievementId, $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($achievementStudentId);
                $stmt->fetch();
                $stmt->close();
                return $achievementStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromAchievementStudentId($achievementStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted 
            FROM achievement_students WHERE achievement_student_id = ?;");
            $stmt->bind_param("i", $achievementStudentId);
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

    private function setIsDeletedFromAchievementStudentId($int, $achievementStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE achievement_students SET is_deleted = ?, 
            date_modified = ? WHERE achievement_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $achievementStudentId);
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

    private function notifyTeacherOfAchievementAwarded($studentId, $achievementId)
    {
        $achievementType = $this->getTypeFromAchievementId($achievementId);
        if (strcasecmp($achievementType, 'teacher') == 0) {
            /* No SMS SENT */
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Av";
            $smsText = "";
            $sendSms = false;
            $user = new user();
            $school = new school();
            $student = new student();
            $notification = new notifications();
            $teacher = new teacher();
            $achievementTitle = $this->getTitleFromAchievementId($achievementId);
            $achievementHasImage = $this->getAchievementHasImageFromAchievementId($achievementId);
            $achievementImageLink = $this->getAchievementImageLinkFromAchievementId($achievementId);
            $achievementPoints = $this->getPointsFromAchievementId($achievementId);
            $achievementDescription = $this->getDescriptionFromAchievementId($achievementId);
            $isPrime = true;
            $teacherId = $this->getTeacherIdFromAchievementId($achievementId);
            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "achievements";
            $typeId = "new_achievement_awarded";

            $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
            $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);

            $contentTitle = $studentName . " was awarded the achievement - " . $achievementTitle;
            if ($studentHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconImageLink = $studentImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconImageLink = "";
            }
            $contentText = "Points - " . $achievementPoints;
            if ($achievementHasImage > 0) {
                $notificationType = 1;
                $imageLink = $achievementImageLink;
                $bigText = "";
            } else {
                $notificationType = 2; // big-text
                $imageLink = "";
                $bigText = $contentText . ".\nDescription : " . $achievementDescription;
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $teacherUserId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        }
    }

    public function setTeacherAchievementPointsAtLogin($teacherId)
    {
        $classTeacherPoints = 0;
        $subjectTeacherPoints = 0;
        $teacher = new teacher();
        $classTeacher = new classTeacher();
        $division = new division();

        /*Class Teacher*/
        $isCLassTeacher = $classTeacher->checkTeacherIsClassTeacher($teacherId);
        if ($isCLassTeacher > 0) {
            $classTeacherId = $classTeacher->getUnDeletedClassTeacherIdFromTeacherId($teacherId);
            $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
            $numberOfStudentsInDivision = $division->getNumberOfStudentsFromSchoolDivId($schoolDivId);
            /* 250 per student */
            $classTeacherPoints = $numberOfStudentsInDivision * 250;
        }

        /* Subject Teacher */
        $isDeleted = 0;
        $queryListOfTeacherSchoolDivSubjects = "SELECT subject_id, school_div_id FROM school_div_teachers 
        where is_deleted = $isDeleted and teacher_id = $teacherId
            ORDER BY date_created DESC;";
        $resultListOfTeacherSchoolDivSubjects = mysqli_query($this->con, $queryListOfTeacherSchoolDivSubjects);
        while ($row = mysqli_fetch_array($resultListOfTeacherSchoolDivSubjects)) {
            $subjectId = $row['subject_id'];
            $schoolDivId = $row['school_div_id'];
            $queryListOfSubjectStudents = "SELECT subject_student_id FROM subject_students 
            where is_deleted = $isDeleted and subject_id = $subjectId and school_div_id = $schoolDivId
            ORDER BY date_created DESC;";
            $resultListOfSubjectStudents = mysqli_query($this->con, $queryListOfSubjectStudents);
            while ($row = mysqli_fetch_array($resultListOfSubjectStudents)) {
                /* 100 per student */
                $subjectTeacherPoints = $subjectTeacherPoints + 100;
            }
        }

        $totalPoints = $classTeacherPoints + $subjectTeacherPoints;
        $currentTotalPoints = $teacher->getTotalPointsFromTeacherId($teacherId);
        $currentRemainingPoints = $teacher->getRemainingPointsFromTeacherId($teacherId);
        if ($currentTotalPoints == 0) {
            $teacher->setRemainingPointsFromTeacherId($teacherId, $totalPoints);
            $teacher->setTotalPointsFromTeacherId($teacherId, $totalPoints);
        } else {
            if ($currentTotalPoints < $totalPoints) {
                $teacher->setTotalPointsFromTeacherId($teacherId, $totalPoints);
                $newRemainingPoints = $currentRemainingPoints + $totalPoints - $currentTotalPoints;
                $teacher->setRemainingPointsFromTeacherId($teacherId, $newRemainingPoints);
            } else {
                if ($currentTotalPoints > $totalPoints) {
                    $teacher->setTotalPointsFromTeacherId($teacherId, $totalPoints);
                    if ($currentRemainingPoints > 0) {
                        $newRemainingPoints = $currentRemainingPoints - ($currentTotalPoints - $totalPoints);
                        if ($newRemainingPoints >= 0) {
                            $teacher->setRemainingPointsFromTeacherId($teacherId, $newRemainingPoints);
                        }
                    }
                }
            }
        }
    }

    public function getIndividualAchievement($achievementId, $userPrimeId, $userAccountId,
                                             $userSubAccountType, $schoolId)
    {
        try {
            $queryIndividualAchievement = "select achievement_has_image, achievement_image_link, 
            achievement_abb, is_deleted, title, description, achievement_has_title_image, 
            achievement_title_image_link, is_awarded,created_by_teacher, school_div_id, school_class_id, 
            points, created_by_teacher, date_created, date_modified 
            from achievements where achievement_id = $achievementId limit 1;";

            $responseIndividualAchievement = array();
            $user = new user();
            $achievement = new achievement();
            $teacher = new teacher();
            $school = new school();
            $student = new student();
            $classes = new classes();
            $division = new division();

            $resultIndividualAchievement = mysqli_query($this->con, $queryIndividualAchievement);
            while ($row = mysqli_fetch_array($resultIndividualAchievement)) {
                $achievementHasImage = $row['achievement_has_image'];
                $achievementImageLink = $row['achievement_image_link'];
                $achievementHasTitleImage = $row['achievement_has_title_image'];
                $achievementTitleImageLink = $row['achievement_title_image_link'];
                $title = $row['title'];
                $description = $row['description'];
                $abb = $row['achievement_abb'];

                $isDeleted = $row['is_deleted'];
                $isAwarded = $row['is_awarded'];
                $createdByTeacher = $row['created_by_teacher'];

                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];

                $points = $row['points'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                if ($createdByTeacher > 0) {
                    $createdByUserAccountId = $achievement->getTeacherIdFromAchievementId($achievementId);
                    $createdByUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($createdByUserAccountId);
                    $createdByUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($createdByUserAccountId);

                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId,
                        $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId,
                        $createdByUserAccountId, $createdByUserSubAccountType);
                    if ($createdByUserHasImage > 0) {
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId,
                            $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = "";
                    } else {
                        $createdByUserImageLink = "";
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId,
                            $createdByUserAccountId, $createdByUserSubAccountType);
                    }

                    $isCreator = 0;

                    if ($createdByUserPrimeId == $userPrimeId) {
                        if ($createdByUserAccountId == $userAccountId) {
                            if ($createdByUserSubAccountType == $userSubAccountType) {
                                $isCreator = 1;
                            }
                        }
                    }
                } else {
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                        $isCreator = 1;
                    } else {
                        $isCreator = 0;
                    }

                    $createdByUserName = $school->getPrimeSchoolTitle($schoolId);
                    $createdByUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    $createdByUserSubAccountType = "SchoolAdmin";
                    if ($createdByUserHasImage > 0) {
                        $createdByUserImageLink = $school->getPrimeSchoolImage($schoolId);
                        $createdByUserAbb = "";
                    } else {
                        $createdByUserImageLink = "";
                        $createdByUserAbb = $school->getPrimeSchoolAbb($schoolId);
                    }
                }

                if ($isAwarded > 0) {
                    $awardedToStudentUserAccountId = $achievement->getStudentIdFromAchievementId($achievementId);
                    $awardedToStudentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($awardedToStudentUserAccountId);
                    $awardedToStudentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($awardedToStudentUserAccountId);

                    $awardedToStudentUserName = $user->getOfficialUserName($awardedToStudentUserPrimeId,
                        $awardedToStudentUserAccountId, $awardedToStudentUserSubAccountType);
                    $awardedToStudentUserHasImage = $user->getOfficialUserHasPic($awardedToStudentUserPrimeId,
                        $awardedToStudentUserAccountId, $awardedToStudentUserSubAccountType);
                    if ($awardedToStudentUserHasImage > 0) {
                        $awardedToStudentUserImageLink = $user->getOfficialUserPic($awardedToStudentUserPrimeId,
                            $awardedToStudentUserAccountId, $awardedToStudentUserSubAccountType);
                        $awardedToStudentUserAbb = "";
                    } else {
                        $awardedToStudentUserImageLink = "";
                        $awardedToStudentUserAbb = $user->getOfficialUserAbb($awardedToStudentUserPrimeId,
                            $awardedToStudentUserAccountId, $awardedToStudentUserSubAccountType);
                    }
                } else {
                    $awardedToStudentUserName = "";
                    $awardedToStudentUserImageLink = "";
                    $awardedToStudentUserAbb = "";
                    $awardedToStudentUserHasImage = "";
                    $awardedToStudentUserSubAccountType = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                if ($classHasImage > 0) {
                    $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                    $classAbb = "";
                } else {
                    $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                    $classImageLink = "";
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = "";
                } else {
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = "";
                }

                $responseIndividualAchievement = array(
                    '1' => (int)$achievementId,
                    '2' => (int)$achievementHasImage,
                    '3' => $achievementImageLink,

                    '4' => (int)$achievementHasTitleImage,
                    '5' => $achievementTitleImageLink,
                    '6' => $title,
                    '7' => $description,
                    '8' => $abb,

                    '9' => (int)$isDeleted,
                    'a' => (int)$isAwarded,
                    'b' => $createdByTeacher,
                    'c' => (int)$schoolDivId,
                    'd' => (int)$schoolClassId,
                    'e' => $points,

                    'f' => (int)$isCreator,
                    'g' => $createdByUserName,
                    'h' => (int)$createdByUserHasImage,
                    'i' => $createdByUserImageLink,
                    'j' => $createdByUserAbb,
                    'k' => $createdByUserSubAccountType,

                    'l' => $awardedToStudentUserName,
                    'm' => $awardedToStudentUserImageLink,
                    'n' => $awardedToStudentUserAbb,
                    'o' => (int)$awardedToStudentUserHasImage,
                    'p' => $awardedToStudentUserSubAccountType,
                    'q' => $dateCreated,
                    'r' => $dateModified,

                    's' => $className,
                    't' => (int)$classHasImage,
                    'u' => $classImageLink,
                    'v' => $classAbb,

                    'w' => $divisionName,
                    'x' => (int)$divisionHasImage,
                    'y' => $divisionImageLink,
                    'z' => $divisionAbb
                );
            }

            if (isset($responseIndividualAchievement)) {
                return $responseIndividualAchievement;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}


