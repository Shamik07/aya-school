<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 *
 * Student abb is made during creation updation or student
 */
class student
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'course.php';
        require_once 'contacts.php';
        require_once 'division.php';
        require_once 'user.php';
        require_once 'classes.php';
        require_once 'school.php';
        require_once 'timetable.php';
        require_once 'attendance.php';
        require_once 'holiday.php';
        require_once 'exam.php';
        require_once 'results.php';
        require_once 'teacher.php';
        require_once 'chat.php';
        require_once 'medicalEmergency.php';
        require_once 'guardian.php';
        require_once 'notifications.php';
        require_once 'general.php';
        require_once 'subject.php';
        require_once 'settings.php';
        require_once 'news.php';
        require_once 'schoolBus.php';
        require_once 'classTeacher.php';
        require_once 'chat.php';


        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getStudentProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id, user_sub_account_type, school_student_reg_id, school_id, 
            school_div_id, school_class_id,student_lat,student_lan,location_tracking,
            scrapbook_is_open,is_junior,student_activate_app,is_deleted,student_receive_sms_notification,
            contacts_set, roll_number, student_first_name, student_last_name, student_has_image, student_image_link,
            student_abb FROM prime_students WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId, $userSubAccountType, $schoolStudentRegId, $schoolId,
                    $schoolDivId, $schoolClassId, $studentLat, $studentLan, $locationTracking, $scrapbookIsOpen,
                    $isJunior, $studentActivateApp, $isDeleted, $studentReceiveSmsNotification, $contactsSet,
                    $rollNumber, $studentFirstName, $studentLastName, $studentHasImage, $studentImageLink, $studentAbb);
                $stmt->fetch();
                $user = array();
                $division = new division();
                $classes = new classes();
                $holiday = new holiday();
                $school = new school();
                $classTeacher = new classTeacher();
                $teacher = new teacher();
                $student = new student();
                $guardian = new guardian();
                $users = new user();

                $user["track_location"] = false;

                $todayDate = getTodayDate();

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $trackLocationDuringSchoolHours = $division->getTrackStudentLocationDuringSchoolHoursFromSchoolDivId($schoolDivId);

                if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                    $hasClassTeacher = 1;
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                } else {
                    $teacherName = "";
                    $hasClassTeacher = 0;
                }

                if ($trackLocationDuringSchoolHours > 0) {
                    if ($holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId)) {
                        /*Do nothing*/
                    } else {
                        if ($holiday->getAllHasHolidayFromDate($todayDate, $schoolId)) {
                            /*Do nothing*/
                        } else {
                            $timeRightNow = getServerTimeComplete();
                            $timeRightNow = strtotime($timeRightNow);

                            $startTime = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                            $startTime = strtotime($startTime);

                            $endTime = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                            $endTime = strtotime($endTime);

                            if ($startTime <= $timeRightNow && $timeRightNow <= $endTime) {
                                $user["track_location"] = true;
                            } else {
                                /*Do nothing*/
                            }
                        }
                    }
                }

                if ($locationTracking > 0) {
                    if ($user["track_location"]) {
                        /*Do nothing*/
                    } else {
                        $user["track_location"] = true;
                    }
                }

                $user["user_prime_id"] = (int) $userPrimeId;
                $user["student_id"] = (int) $studentId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["school_student_reg_id"] = (string) $schoolStudentRegId;
                $user["school_id"] = (int) $schoolId;
                $user["school_div_id"] = (int) $schoolDivId;
                $user["school_div_name"] = (string) $schoolDivName;
                $user["school_class_id"] = (int) $schoolClassId;
                $user["school_class_name"] = (string) $schoolClassName;
                $user["roll_number"] = (string) $rollNumber;
                $user["student_has_image"] = (int) $studentHasImage;
                $user["student_image_link"] = (string) $studentImageLink;
                $user["student_abb"] = (string) $studentAbb;
                $user["student_first_name"] = (string) $studentFirstName;
                $user["student_last_name"] = (string) $studentLastName;
                $user["student_receive_sms_notification"] = (int) $studentReceiveSmsNotification;
                $user["has_class_teacher"] = (int) $hasClassTeacher;
                $user["class_teacher_name"] = (string) $teacherName;
                if ($division->getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId)) {
                    if ($division->checkIfStudentIsDivisionMonitorFromStudentId($schoolDivId, $studentId)) {
                        $user["student_can_review_news"] = 1;
                    } else {
                        $user["student_can_review_news"] = 0;
                    }
                } else {
                    $user["student_can_review_news"] = 0;
                }

                $isJunior = $student->getIsJuniorFromStudentId($studentId);
                $user["is_junior"] = $isJunior;
                $user["has_guardian_one"] = 0;
                $user["has_guardian_two"] = 0;
                $user["guardian_one_relationship"] = "";
                $user["guardian_two_relationship"] = "";
                $user["guardian_one_skype_id"] = "";
                $user["guardian_two_skype_id"] = "";
                $user["guardian_one_phone_number"] = "";
                $user["guardian_two_phone_number"] = "";
                $user["guardian_one_has_image"] = 0;
                $user["guardian_two_has_image"] = 0;
                $user["guardian_one_image_link"] = "";
                $user["guardian_two_image_link"] = "";
                $user["chat_active"] = 0;

                if ($isJunior > 0) {
                    $chat = new chat();
                    $user["chat_active"] = $chat->checkIfChatIsActiveFromStudentId($studentId);

                    $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                    if ($numberOfGuardians > 0) {
                        $user["has_guardian_one"] = 1;
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $user["guardian_one_relationship"] = (string) $guardian->getRelationshipFromGuardianId($guardianOneId);
                        $user["guardian_one_skype_id"] = (string) $guardian->getSkypeIdFromGuardianId($guardianOneId);
                        $user["guardian_one_phone_number"] = (string) $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                        $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                        if ($guardianOneHasImage > 0) {
                            $user["guardian_one_has_image"] = 1;
                            $user["guardian_one_image_link"] = (string) $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                        } else {
                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianOneHasImage = $users->getPrimeUserHasImageFromPrimeUserId($guardianOneUserPrimeId);
                            if ($guardianOneHasImage > 0) {
                                $user["guardian_one_image_link"] = $users->getPrimeUserSquarePic($guardianOneUserPrimeId);
                                if (is_bool($user["guardian_one_image_link"])) {
                                    $user["guardian_one_image_link"] = "";
                                    $guardianOneHasImage = 0;
                                }
                            }

                            $user["guardian_one_has_image"] = $guardianOneHasImage;
                        }
                    }

                    if ($numberOfGuardians > 1) {
                        $user["has_guardian_two"] = 1;
                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $user["guardian_two_relationship"] = (string) $guardian->getRelationshipFromGuardianId($guardianTwoId);
                        $user["guardian_two_skype_id"] = (string) $guardian->getSkypeIdFromGuardianId($guardianTwoId);
                        $user["guardian_two_phone_number"] = (string) $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                        $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                        if ($guardianTwoHasImage > 0) {
                            $user["guardian_two_has_image"] = 1;
                            $user["guardian_two_image_link"] = (string) $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                        } else {
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianTwoHasImage = $users->getPrimeUserHasImageFromPrimeUserId($guardianTwoUserPrimeId);
                            if ($guardianTwoHasImage > 0) {
                                $user["guardian_two_image_link"] = $users->getPrimeUserSquarePic($guardianTwoUserPrimeId);
                                if (is_bool($user["guardian_two_image_link"])) {
                                    $user["guardian_two_image_link"] = "";
                                    $guardianTwoHasImage = 0;
                                }
                            }

                            $user["guardian_two_has_image"] = $guardianTwoHasImage;
                        }
                    }
                }

                $contacts = new contacts();
                $contacts->makeStudentContacts($studentId, $userPrimeId, $userSubAccountType, $schoolDivId);

                $settings = new settings();
                $settings->initializeStudentSettings($studentId);


                $stmt->close();
                return $user;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentProfileFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id, user_sub_account_type, school_student_reg_id, school_id, school_div_id, school_class_id,
            student_lat,student_lan,location_tracking FROM prime_students WHERE student_id= ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeId, $userSubAccountType, $schoolStudentRegId, $schoolId, $schoolDivId, $schoolClassId, $studentLat, $studentLan, $locationTracking);
                $stmt->fetch();
                $user = array();
                $user["prime_id"] = $primeId;
                $user["student_id"] = $studentId;
                $user["user_sub_account_type"] = $userSubAccountType;
                $user["school_student_reg_id"] = $schoolStudentRegId;
                $user["school_id"] = $schoolId;
                $user["school_div_id"] = $schoolDivId;
                $user["school_class_id"] = $schoolClassId;
                $user["student_lat"] = $studentLat;
                $user["student_lan"] = $studentLan;
                $user["location_tracking"] = $locationTracking;
                $userDetails = new user();
                $userProfileSquareImage = $userDetails->getPrimeUserSquarePic($primeId);
                $user["user_pic"] = $userProfileSquareImage;
                $userFirstName = $userDetails->getPrimeUserFirstName($primeId);
                $user["user_first_name"] = $userFirstName;
                $userLastName = $userDetails->getPrimeUserFirstName($primeId);
                $user["user_last_name"] = $userLastName;
                $stmt->close();
                return $user;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassIdFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($classId);
                $stmt->fetch();
                $stmt->close();
                return $classId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivIdFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($divId);
                $stmt->fetch();
                $stmt->close();
                return $divId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentUserPrimeIdFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($userPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $userPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentUserSubAccountTypeFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($userSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolStudentRegIdFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_student_reg_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolStudentRegId);
                $stmt->fetch();
                $stmt->close();
                return $schoolStudentRegId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentLatFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_lat FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentLat);
                $stmt->fetch();
                $stmt->close();
                return $studentLat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentLanFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_lan FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentLan);
                $stmt->fetch();
                $stmt->close();
                return $studentLan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function getUserSubAccountTypeFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($userSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentHasImageFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_has_image FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentHasImage);
                $stmt->fetch();
                $stmt->close();
                return $studentHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentImageLinkFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_image_link FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentImageLink);
                $stmt->fetch();
                $stmt->close();
                return $studentImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentFirstNameFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_first_name FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentFirstName);
                $stmt->fetch();
                $stmt->close();
                return $studentFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentMiddleNameFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_middle_name FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $studentMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentLastNameFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_last_name FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentLastName);
                $stmt->fetch();
                $stmt->close();
                return $studentLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentNameFromStudentId($userAccountId)
    {
        try {
            $student = new student();

            $studentFirstName = $student->getStudentFirstNameFromStudentId($userAccountId);
            $studentLastName = $student->getStudentLastNameFromStudentId($userAccountId);
            $studentMiddleName = substr($student->getStudentMiddleNameFromStudentId($userAccountId), 0, 1);

            return $studentFirstName . " " . $studentMiddleName . " " . $studentLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentFullNameFromStudentId($userAccountId)
    {
        try {
            $studentFirstName = $this->getStudentFirstNameFromStudentId($userAccountId);
            $studentLastName = $this->getStudentLastNameFromStudentId($userAccountId);
            $studentMiddleName = $this->getStudentMiddleNameFromStudentId($userAccountId);

            return $studentFirstName . " " . $studentMiddleName . " " . $studentLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentAbbFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_abb FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentAbb);
                $stmt->fetch();
                $stmt->close();
                return $studentAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentEmailAddressFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_email_address FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $studentEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentPhoneNumberFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_phone_number FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $studentPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentLocalAddressFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_local_address FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $studentLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentRollNumberFromStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT roll_number FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($rollNumber);
                $stmt->fetch();
                $stmt->close();
                return $rollNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE prime_id = ?;");
            $stmt->bind_param("i", $primeId);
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

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeStudents($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE prime_id = ? 
            AND is_deleted = ?;");
            $stmt->bind_param("ii", $userPrimeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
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

    public function listOfAllStudents($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();
            $classes = new classes();
            $course = new course();

            $responseListOfPrimeStudents = array();

            $queryListOfPrimeStudents = "SELECT student_id, school_id, school_class_id, user_sub_account_type,
            student_receive_sms_notification, student_activate_app, student_first_name, student_middle_name,
            student_last_name, student_abb, student_has_image, student_image_link, prime_id, date_created
            FROM prime_students where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                $studentId = $row['student_id'];
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $studentReceiveSmsNotification = $row['student_receive_sms_notification'];
                $studentActivateApp = $row['student_activate_app'];
                $studentFirstName = $row['student_first_name'];
                $studentMiddleName = $row['student_middle_name'];
                $studentLastName = $row['student_last_name'];
                $studentAbb = $row['student_abb'];
                $studentHasImage = $row['student_has_image'];
                $studentImageLink = $row['student_image_link'];
                $userPrimeId = $row['prime_id'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolCourseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                $schoolCourseYearName = $course->getCourseYearTitleFromCourseYearId($schoolCourseYearId);
                $courseId = $course->getCourseIdFromCourseYearId($schoolCourseYearId);
                $courseName = $course->getCourseTitleFromCourseId($courseId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }


                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeStudents, array(
                    '1' => $studentId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $courseName . " " . $schoolCourseYearName,
                    '6' => $studentFirstName . " " . $studentMiddleName . " " . $studentLastName,
                    '7' => $studentAbb,
                    '8' => $studentHasImage,
                    '9' => $studentImageLink,
                    'a' => $studentReceiveSmsNotification,
                    'b' => $studentActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimeStudents)) {
                return $responseListOfPrimeStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolStudents($isDeleted, $selectId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT student_id, roll_number, school_class_id, school_div_id, user_sub_account_type,
            student_abb, student_has_image, student_image_link, student_phone_number FROM prime_students where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY student_last_name ASC ;";

            $responseListOfPrimeStudents = array();
            $responseListOfPrimeStudentsHeaders = array();

            $school = new school();
            $division = new division();
            $classes = new classes();
            $course = new course();
            $general = new general();
            $student = new student();

            if ($school->checkIfSchoolOffersMultipleCoursesFromSchoolId($selectId)) {
                /*Header is course name*/
                $queryListOfPrimeStudentsHeaders = "SELECT DISTINCT school_class_id FROM prime_students where is_deleted = $isDeleted 
                and school_id = $selectId;";
                $resultListOfPrimeStudentsHeaders = mysqli_query($this->con, $queryListOfPrimeStudentsHeaders);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudentsHeaders)) {
                    $schoolClassId = $row['school_class_id'];
                    $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                    $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                    $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                    $testArray = array('1' => $courseTitle);

                    if (isset($responseListOfPrimeStudentsHeaders)) {
                        if (in_array($testArray, $responseListOfPrimeStudentsHeaders)) {
                            /*Do nothing course already exists*/
                        } else {
                            array_push($responseListOfPrimeStudentsHeaders, $testArray);
                        }
                    } else {
                        array_push($responseListOfPrimeStudentsHeaders, $testArray);
                    }
                }

                $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                    $studentId = $row['student_id'];
                    $rollNumber = $row['roll_number'];
                    $schoolClassId = $row['school_class_id'];
                    $schoolDivisionId = $row['school_div_id'];
                    $userSubAccountType = $row['user_sub_account_type'];
                    $studentAbb = $row['student_abb'];
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];
                    $studentPhoneNumber = $row['student_phone_number'];

                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                    $schoolCourseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                    $schoolCourseId = $course->getCourseIdFromCourseYearId($schoolCourseYearId);
                    $schoolCourseTitle = $course->getCourseTitleFromCourseId($schoolCourseId);
                    $studentHeaderType = $schoolCourseTitle;

                    array_push($responseListOfPrimeStudents, array(
                        '1' => $studentId,
                        '2' => $studentHeaderType,
                        '3' => $studentName,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentAbb,
                        '7' => $rollNumber,
                        '8' => $userSubAccountType,
                        '9' => $studentPhoneNumber,
                        'a' => $schoolClassName,
                        'b' => $schoolDivisionName,
                        'c' => $schoolDivisionAbb
                    ));
                }

            } else {
                /*Header is class name*/
                $queryListOfPrimeStudentsHeaders = "SELECT DISTINCT school_class_id FROM prime_students where is_deleted = $isDeleted 
                and school_id = $selectId;";
                $resultListOfPrimeStudentsHeaders = mysqli_query($this->con, $queryListOfPrimeStudentsHeaders);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudentsHeaders)) {
                    $schoolClassId = $row['school_class_id'];
                    $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    array_push($responseListOfPrimeStudentsHeaders, array(
                        '1' => $schoolClassName
                    ));
                }

                $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                    $studentId = $row['student_id'];
                    $rollNumber = $row['roll_number'];
                    $schoolClassId = $row['school_class_id'];
                    $schoolDivisionId = $row['school_div_id'];
                    $userSubAccountType = $row['user_sub_account_type'];
                    $studentAbb = $row['student_abb'];
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];
                    $studentPhoneNumber = $row['student_phone_number'];

                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                    $studentHeaderType = $schoolClassName;

                    array_push($responseListOfPrimeStudents, array(
                        '1' => $studentId,
                        '2' => $studentHeaderType,
                        '3' => $studentName,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentAbb,
                        '7' => $rollNumber,
                        '8' => $userSubAccountType,
                        '9' => $studentPhoneNumber,
                        'a' => $schoolClassName,
                        'b' => $schoolDivisionName,
                        'c' => $schoolDivisionAbb
                    ));
                }
            }

            $key = '1';
            $responseListOfPrimeStudentsHeaders = $general->valSortAsc($responseListOfPrimeStudentsHeaders, $key);

            if (isset($responseListOfPrimeStudents) && (isset($responseListOfPrimeStudentsHeaders))
            ) {
                $json = array('students' => $responseListOfPrimeStudents,
                    'headers' => $responseListOfPrimeStudentsHeaders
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

    public function createStudent($studentUserSubAccountType, $schoolStudentRegId, $schoolId, $schoolDivId,
                                  $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink, $studentAbb, $studentFirstName,
                                  $studentMiddleName, $studentLastName, $studentSex, $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                                  $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $canLeaveFeedback,
                                  $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        $user = new user();
        if ($user->userExistFromEmailId($studentEmailAddress)) {
            $userId = $user->getUserIdFromEmailId($studentEmailAddress);
            $isPrime = $user->getIsPrimeFromUserId($userId);
            if ($isPrime > 0) {
                if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                    $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                    $isStudent = $user->getIsStudentFromUserPrimeId($studentUserPrimeId);
                    $isUserDeleted = $user->getIsDeletedFromUserPrimeId($studentUserPrimeId);

                    if ($isStudent > 0) {
                        /* Already Id exists so update and return*/
                        $studentId = $this->getStudentIdFromUserPrimeId($studentUserPrimeId);
                        $isDeleted = 0;
                        if ($this->updateStudent($studentId, $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId,
                            $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink, $studentAbb, $studentFirstName,
                            $studentMiddleName, $studentLastName, $studentSex, $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                            $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $isDeleted, $canLeaveFeedback,
                            $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
                        ) {
                            return true;
                        } else {
                            return false;
                        }
                    }

                    if ($isUserDeleted > 0) {
                        $isUserDeleted = 0;
                        /* Un delete user if deleted in Users table*/
                        $user->setIsDeletedFromUserPrimeId($isUserDeleted, $studentUserPrimeId);
                    } else {
                        /* Do nothing */
                    }
                } else {
                    $userHomeRectangleImageSet = 0;
                    $userHomeRectangleImageLink = "";
                    $userStatus = "";

                    /*Create Prime Account*/
                    if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                        $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                        $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {

                        $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                    } else {
                        return false;
                    }
                }
            } else {
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                    $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                    $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {

                    $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $studentFirstName . " " . $studentMiddleName . " " . $studentLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($studentHasImage > 0) {
                $userGoogleProfilePic = $studentImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($studentEmailAddress, $name, $studentPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)
            ) {
                $userId = $user->getUserIdFromEmailId($studentEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";


                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                    $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                    $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {

                    $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        /* Create student */
        $scrapbookIsOpen = 0;
        $studentLat = 0.0;
        $studentLan = 0.0;
        $contactsSet = 0;
        $isMonitor = 0;
        $medicalInformationIsUploaded = 0;
        $isPromotedToExStudent = 0;

        try {
            $stmt = $this->con->prepare("INSERT INTO prime_students (roll_number, prime_id, user_sub_account_type, school_student_reg_id, scrapbook_is_open,
            school_id, school_div_id, school_class_id, student_lat, student_lan, location_tracking, contacts_set, student_has_image, student_image_link,
            student_abb, student_first_name, student_middle_name, student_last_name, is_junior, student_email_address, student_phone_number, student_local_address,
            student_receive_sms_notification, student_activate_app, date_of_birth, student_sex, medical_information_is_uploaded, is_monitor,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified,
            can_leave_feedback,is_promoted_to_ex_student,skype_id, goals_set) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $rollNumber = 0;
            $goalsSet = 0;

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("iissiiiiddiiisssssisssiissiiiiisssiisi",
                $rollNumber, $studentUserPrimeId, $studentUserSubAccountType, $schoolStudentRegId, $scrapbookIsOpen,
                $schoolId, $schoolDivId, $schoolClassId, $studentLat, $studentLan, $locationTracking, $contactsSet, $studentHasImage, $studentImageLink,
                $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $studentSex, $medicalInformationIsUploaded, $isMonitor, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $canLeaveFeedback, $isPromotedToExStudent, $skypeId, $goalsSet);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $studentId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeStudentSettings($studentId);

                $this->makeDefaultStudentSubjectConnections($studentId, $schoolId, $schoolClassId, $schoolDivId);

                if ($studentActivateApp > 0) {
                    $chat = new chat();
                    $chat->addFixedChatsStudent($studentId, $schoolClassId, $schoolDivId);

                    $contacts = new contacts();
                    $contacts->makeStudentContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType, $schoolDivId);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInStudentWelcomeSmsAndEmail($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                        $studentFirstName, $studentLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($studentReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInStudentSmsWelcomeSms($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                            $studentFirstName, $studentLastName, $schoolTitle);
                    }
                }

                $student = new student();
                $student->generateRollNumbersFromSchoolDivId($schoolDivId);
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

    public function updateStudent($studentId, $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId,
                                  $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink, $studentAbb, $studentFirstName,
                                  $studentMiddleName, $studentLastName, $studentSex, $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                                  $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $isDeleted, $canLeaveFeedback,
                                  $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        try {
            $user = new user;
            $chat = new chat;
            $student = new student();

            $currentStudentEmail = $this->getStudentEmailAddressFromStudentId($studentId);
            $schoolId = $this->getSchoolIdFromStudentId($studentId);

            $currentStudentIsDeleted = $this->getIsDeletedFromStudentId($studentId);
            if ($currentStudentIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($student->setIsDeletedFromStudentId($isDeleted, $studentId)) {
                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($studentUserPrimeId);
                        $student->studentWasDeletedRemoveTraces($studentId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            if ($currentStudentEmail == $studentEmailAddress) {
                $studentUserPrimeId = $this->getStudentUserPrimeIdFromStudentId($studentId);
                $studentSchoolId = $this->getSchoolIdFromStudentId($studentId);

                $currentStudentSex = $user->getPrimeUserSex($studentUserPrimeId);
                if (strcasecmp($currentStudentSex, $studentSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($studentSex, $studentUserPrimeId);
                }

                $currentStudentSchoolClassId = $this->getSchoolClassIdFromStudentId($studentId);
                $currentStudentSchoolDivId = $this->getSchoolDivIdFromStudentId($studentId);

                if ($currentStudentSchoolClassId == $schoolClassId) {
                    /* Do nothing */
                } else {
                    if ($this->setSchoolClassIdFromStudentId($schoolClassId, $studentId)) {
                        /* Remove old student school subject connections */
                        $this->removeDefaultStudentSubjectConnections($studentId, $studentSchoolId, $currentStudentSchoolClassId);

                        /* Make new student school subject connections */
                        $this->makeDefaultStudentSubjectConnections($studentId, $studentSchoolId, $schoolClassId, $schoolDivId);

                        /* Remove old school class fixed chats */
                        $chat->removeSchoolClassFixedChatsStudent($studentId, $currentStudentSchoolClassId);

                        /* Make new school class fixed chats */
                        $chat->addSchoolClassFixedChatsStudent($studentId, $schoolClassId);
                    }
                }

                if ($currentStudentSchoolDivId == $schoolDivId) {
                    /* Do nothing */
                } else {
                    if ($this->setSchoolDivIdFromStudentId($schoolDivId, $studentId)) {

                        $contacts = new contacts();
                        $contacts->removeOldContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType);

                        $contacts->makeStudentContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType, $schoolDivId);

                        /* Remove old school div fixed chats */
                        $chat->removeSchoolDivFixedChatsStudent($studentId, $currentStudentSchoolDivId);

                        /* Make new school div fixed chats */
                        $chat->addSchoolDivFixedChatsStudent($studentId, $schoolDivId);
                    }
                }

                $currentStudentActivateApp = $this->getStudentActivateAppFromStudentId($studentId);
                $currentStudentReceiveSmsNotification = $this->getStudentReceiveSmsNotificationFromStudentId($studentId);

                if ($currentStudentActivateApp > 0) {
                    /* Do nothing */
                } else {
                    if ($studentActivateApp > 0) {
                        if ($this->setStudentActivateAppFromStudentId($studentActivateApp, $studentId)) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInStudentWelcomeSmsAndEmail($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                                $studentFirstName, $studentLastName, $schoolTitle);
                        }
                    }
                }

                if ($currentStudentReceiveSmsNotification > 0) {
                    /* Do nothing */
                } else {
                    if ($studentReceiveSmsNotification > 0) {
                        if ($this->setStudentReceiveSmsNotificationFromStudentId($studentReceiveSmsNotification, $studentId)) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInStudentSmsWelcomeSms($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                                $studentFirstName, $studentLastName, $schoolTitle);
                        }
                    }
                }

                $stmt = $this->con->prepare("UPDATE prime_students SET user_sub_account_type = ?, school_student_reg_id = ?, school_div_id = ?,
                school_class_id = ?,location_tracking = ?,student_has_image = ?,student_image_link = ?,student_abb = ?,student_first_name = ?,student_middle_name = ?,
                student_last_name = ?,student_email_address = ?,student_phone_number = ?,student_local_address = ?,student_receive_sms_notification = ?,
                student_activate_app = ?,date_of_birth = ?,student_sex = ?,is_junior = ?, is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?,can_leave_feedback = ?, skype_id = ? 
                WHERE prime_students.student_id = ?;");
                $dateModified = getServerTimeComplete();

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d');

                $stmt->bind_param("ssiiiissssssssiissiiiissisi", $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId, $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink,
                    $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress, $studentReceiveSmsNotification,
                    $studentActivateApp, $dateOfBirth, $studentSex, $isJunior, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                    $dateModified, $canLeaveFeedback, $skypeId, $studentId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $student = new student();
                    $student->generateRollNumbersFromSchoolDivId($schoolDivId);
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                if ($user->userExistFromEmailId($studentEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($studentEmailAddress);
                    $isPrime = $user->getIsPrimeFromUserId($userId);
                    if ($isPrime > 0) {
                        if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                            $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $isStudent = $user->getIsStudentFromUserPrimeId($studentUserPrimeId);
                            $isUserDeleted = $user->getIsDeletedFromUserPrimeId($studentUserPrimeId);

                            $this->setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId);

                            if ($isStudent > 0) {
                                /* Already Id exists so update and return*/
                                $studentId = $this->getStudentIdFromUserPrimeId($studentUserPrimeId);
                                $isDeleted = 0;
                                if ($this->updateStudent($studentId, $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId,
                                    $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink, $studentAbb, $studentFirstName,
                                    $studentMiddleName, $studentLastName, $studentSex, $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                                    $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $isDeleted, $canLeaveFeedback,
                                    $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
                                ) {
                                    return true;
                                } else {
                                    return false;
                                }
                            }

                            if ($isUserDeleted > 0) {
                                $isUserDeleted = 0;
                                /* Un delete user if deleted in Users table*/
                                $user->setIsDeletedFromUserPrimeId($isUserDeleted, $studentUserPrimeId);
                            } else {
                                /* Do nothing */
                            }
                        } else {
                            $userHomeRectangleImageSet = 0;
                            $userHomeRectangleImageLink = "";
                            $userStatus = "";

                            /*Create Prime Account*/
                            if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                                $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                                $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                                $userPrimeId, $userAccountId, $userSubAccountType)
                            ) {

                                $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                                $this->setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId);
                            } else {
                                return false;
                            }
                        }
                    } else {
                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                            $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                            $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        } else {
                            return false;
                        }
                    }
                } else {
                    $name = $studentFirstName . " " . $studentMiddleName . " " . $studentLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($studentHasImage > 0) {
                        $userGoogleProfilePic = $studentImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($studentEmailAddress, $name, $studentPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)
                    ) {
                        $userId = $user->getUserIdFromEmailId($studentEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                            $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                            $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId);
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }

                $currentStudentSex = $user->getPrimeUserSex($studentUserPrimeId);
                if (strcasecmp($currentStudentSex, $studentSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($studentSex, $studentUserPrimeId);
                }

                $currentStudentSchoolClassId = $this->getSchoolClassIdFromStudentId($studentId);
                $currentStudentSchoolDivId = $this->getSchoolDivIdFromStudentId($studentId);

                if ($currentStudentSchoolClassId == $schoolClassId) {
                    /* Do nothing */
                } else {
                    if ($this->setSchoolClassIdFromStudentId($schoolClassId, $studentId)) {
                        /* Remove old student school subject connections */
                        $this->removeDefaultStudentSubjectConnections($studentId, $schoolId, $currentStudentSchoolClassId);

                        /* Make new student school subject connections */
                        $this->makeDefaultStudentSubjectConnections($studentId, $schoolId, $schoolClassId, $schoolDivId);

                        /* Remove old school class fixed chats */
                        $chat->removeSchoolClassFixedChatsStudent($studentId, $currentStudentSchoolClassId);

                        /* Make new school class fixed chats */
                        $chat->addSchoolClassFixedChatsStudent($studentId, $schoolClassId);
                    }
                }

                if ($currentStudentSchoolDivId == $schoolDivId) {
                    /* Do nothing */
                } else {
                    if ($this->setSchoolDivIdFromStudentId($schoolDivId, $studentId)) {

                        $contacts = new contacts();
                        $contacts->removeOldContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType);

                        $contacts->makeStudentContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType, $schoolDivId);

                        /* Remove old school div fixed chats */
                        $chat->removeSchoolDivFixedChatsStudent($studentId, $currentStudentSchoolDivId);

                        /* Make new school div fixed chats */
                        $chat->addSchoolDivFixedChatsStudent($studentId, $schoolDivId);
                    }
                }

                $stmt = $this->con->prepare("UPDATE prime_students SET user_sub_account_type = ?, school_student_reg_id = ?, school_div_id = ?,
                school_class_id = ?,location_tracking = ?,student_has_image = ?,student_image_link = ?,student_abb = ?,student_first_name = ?,student_middle_name = ?,
                student_last_name = ?,student_email_address = ?,student_phone_number = ?,student_local_address = ?,student_receive_sms_notification = ?,
                student_activate_app = ?,date_of_birth = ?,student_sex = ?,is_junior = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, can_leave_feedback = ?, skype_id = ? 
                WHERE prime_students.$studentId = ?;");
                $dateModified = getServerTimeComplete();

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d');

                $stmt->bind_param("ssiiiissssssssiissiiiissisi", $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId, $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink,
                    $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress, $studentReceiveSmsNotification,
                    $studentActivateApp, $dateOfBirth, $studentSex, $isJunior,
                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $canLeaveFeedback, $skypeId,
                    $studentId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $student = new student();
                    $student->generateRollNumbersFromSchoolDivId($schoolDivId);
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

    public function createStudentGuardianMedicalInformation($studentUserSubAccountType, $schoolStudentRegId, $schoolId, $schoolDivId,
                                                            $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink,
                                                            $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $studentSex,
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
                                                            $guardianOnePhoneNumber, $guardianTwoPhoneNumber,
                                                            $guardianThreePhoneNumber, $guardianFourPhoneNumber,
                                                            $guardianOneUserSubAccountType, $guardianTwoUserSubAccountType,
                                                            $guardianThreeUserSubAccountType, $guardianFourUserSubAccountType,
                                                            $guardianOneAbb, $guardianTwoAbb, $guardianThreeAbb, $guardianFourAbb,
                                                            $guardianOneHasImage, $guardianTwoHasImage, $guardianThreeHasImage, $guardianFourHasImage,
                                                            $guardianOneImageLink, $guardianTwoImageLink, $guardianThreeImageLink, $guardianFourImageLink,
                                                            $guardianOneDateOfBirth, $guardianTwoDateOfBirth, $guardianThreeDateOfBirth, $guardianFourDateOfBirth,
                                                            $guardianOneSex, $guardianTwoSex, $guardianThreeSex, $guardianFourSex,
                                                            $canLeaveFeedback, $guardianOneCanLeaveFeedback, $guardianTwoCanLeaveFeedback,
                                                            $guardianThreeCanLeaveFeedback, $guardianFourCanLeaveFeedback,
                                                            $userPrimeId, $userAccountId, $userSubAccountType,
                                                            $skypeId, $guardianOneSkypeId, $guardianTwoSkypeId, $guardianThreeSkypeId, $guardianFourSkypeId,
                                                            $guardianOneRelationship, $guardianTwoRelationship, $guardianThreeRelationship, $guardianFourRelationship)
    {
        $user = new user();
        /* Check user exists from email */
        if ($user->userExistFromEmailId($studentEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($studentEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($studentUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $studentUserPrimeId);
                    $isStudent = 0;
                }else{
                    $isStudent = $user->getNonDeletedIsStudentFromUserPrimeId($studentUserPrimeId);
                }

                if($isStudent > 0){
                    /*Two student cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                    $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                    $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $studentFirstName . " " . $studentMiddleName . " " . $studentLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($studentHasImage > 0) {
                $userGoogleProfilePic = $studentImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($studentEmailAddress, $name, $studentPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)) {
                $userId = $user->getUserIdFromEmailId($studentEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                    $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                    $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {

                    $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        /* Create student */
        $scrapbookIsOpen = 0;
        $studentLat = 0.0;
        $studentLan = 0.0;
        $contactsSet = 0;
        $isMonitor = 0;
        $isPromotedToExStudent = 0;

        try {
            $stmt = $this->con->prepare("INSERT INTO prime_students (roll_number, prime_id, user_sub_account_type, school_student_reg_id, scrapbook_is_open,
            school_id, school_div_id, school_class_id, student_lat, student_lan, location_tracking, contacts_set, student_has_image, student_image_link,
            student_abb, student_first_name, student_middle_name, student_last_name, is_junior, student_email_address, student_phone_number, student_local_address,
            student_receive_sms_notification, student_activate_app, date_of_birth, student_sex, medical_information_is_uploaded, is_monitor,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified,
            can_leave_feedback, is_promoted_to_ex_student, skype_id, goals_set) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $rollNumber = 0;
            $goalsSet = 0;

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("iissiiiiddiiisssssisssiissiiiiisssiisi",
                $rollNumber, $studentUserPrimeId, $studentUserSubAccountType, $schoolStudentRegId, $scrapbookIsOpen,
                $schoolId, $schoolDivId, $schoolClassId, $studentLat, $studentLan, $locationTracking, $contactsSet, $studentHasImage, $studentImageLink,
                $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $isJunior, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress,
                $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $studentSex, $medicalInformationIsUploaded, $isMonitor, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $canLeaveFeedback, $isPromotedToExStudent, $skypeId, $goalsSet);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $studentId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeStudentSettings($studentId);

                if ($medicalInformationIsUploaded > 0) {
                    $medicalEmergency = new medicalEmergency();
                    $medicalEmergency->createUpdateStudentDetailsMedicalEmergency($studentId, $familyDoctorName, $familyDoctorPhoneNumber,
                        $bloodGroup, $allergies, $specialNeeds);
                }

                $this->makeDefaultStudentSubjectConnections($studentId, $schoolId, $schoolClassId, $schoolDivId);

                if ($studentActivateApp > 0) {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInStudentWelcomeSmsAndEmail($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                        $studentFirstName, $studentLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($studentReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInStudentSmsWelcomeSms($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                            $studentFirstName, $studentLastName, $schoolTitle);
                    }
                }

                $student = new student();
                $student->generateRollNumbersFromSchoolDivId($schoolDivId);

                /*  */
                $guardian = new guardian();
                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);

                switch ($numberOfGuardians) {
                    case 0: {
                        if ($hasGuardianOne > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                                $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                                $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex,
                                $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianOneSkypeId, $guardianOneRelationship);
                        }

                        if ($hasGuardianTwo > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex,
                                $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianTwoSkypeId, $guardianTwoRelationship);
                        }

                        if ($hasGuardianThree > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex,
                                $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianThreeSkypeId, $guardianThreeRelationship);
                        }

                        if ($hasGuardianFour > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianFourSkypeId, $guardianFourRelationship);
                        }
                    }
                        break;

                    case 1: {
                        $guardianOneNumber = 1;
                        if ($hasGuardianOne > 0) {
                            $isOneDeleted = 0;
                        } else {
                            $isOneDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                            $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                            $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                            $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianOneSkypeId, $guardianOneRelationship);


                        if ($hasGuardianTwo > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex,
                                $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianTwoSkypeId, $guardianTwoRelationship);
                        }

                        if ($hasGuardianThree > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex,
                                $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianThreeSkypeId, $guardianThreeRelationship);
                        }

                        if ($hasGuardianFour > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianFourSkypeId, $guardianFourRelationship);
                        }
                    }
                        break;

                    case 2: {
                        $guardianOneNumber = 1;
                        if ($hasGuardianOne > 0) {
                            $isOneDeleted = 0;
                        } else {
                            $isOneDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                            $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                            $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                            $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianOneSkypeId, $guardianOneRelationship);

                        $guardianTwoNumber = 2;
                        if ($hasGuardianTwo > 0) {
                            $isTwoDeleted = 0;
                        } else {
                            $isTwoDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianTwoNumber, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                            $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                            $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex, $isTwoDeleted,
                            $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianTwoSkypeId, $guardianTwoRelationship);

                        if ($hasGuardianThree > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex,
                                $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianThreeSkypeId, $guardianThreeRelationship);
                        }

                        if ($hasGuardianFour > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianFourSkypeId, $guardianFourRelationship);
                        }
                    }
                        break;

                    case 3: {
                        $guardianOneNumber = 1;
                        if ($hasGuardianOne > 0) {
                            $isOneDeleted = 0;
                        } else {
                            $isOneDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                            $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                            $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                            $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianOneSkypeId, $guardianOneRelationship);

                        $guardianTwoNumber = 2;
                        if ($hasGuardianTwo > 0) {
                            $isTwoDeleted = 0;
                        } else {
                            $isTwoDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianTwoNumber, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                            $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                            $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex, $isTwoDeleted,
                            $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianTwoSkypeId, $guardianTwoRelationship);

                        $guardianThreeNumber = 3;
                        if ($hasGuardianThree > 0) {
                            $isThreeDeleted = 0;
                        } else {
                            $isThreeDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianThreeNumber, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                            $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                            $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex, $isThreeDeleted,
                            $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianThreeSkypeId, $guardianThreeRelationship);

                        if ($hasGuardianFour > 0) {
                            $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianFourSkypeId, $guardianFourRelationship);
                        }
                    }
                        break;

                    case 4: {
                        $guardianOneNumber = 1;
                        if ($hasGuardianOne > 0) {
                            $isOneDeleted = 0;
                        } else {
                            $isOneDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                            $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                            $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                            $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianOneSkypeId, $guardianOneRelationship);

                        $guardianTwoNumber = 2;
                        if ($hasGuardianTwo > 0) {
                            $isTwoDeleted = 0;
                        } else {
                            $isTwoDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianTwoNumber, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                            $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                            $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex, $isTwoDeleted,
                            $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianTwoSkypeId, $guardianTwoRelationship);

                        $guardianThreeNumber = 3;
                        if ($hasGuardianThree > 0) {
                            $isThreeDeleted = 0;
                        } else {
                            $isThreeDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianThreeNumber, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                            $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                            $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex, $isThreeDeleted,
                            $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianThreeSkypeId, $guardianThreeRelationship);

                        $guardianFourNumber = 4;
                        if ($hasGuardianFour > 0) {
                            $isFourDeleted = 0;
                        } else {
                            $isFourDeleted = 1;
                        }

                        $guardian->updateGuardianFromGuardianNumber($guardianFourNumber, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                            $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                            $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex, $isFourDeleted,
                            $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                            $guardianFourSkypeId, $guardianFourRelationship);
                    }
                        break;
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

    public function updateStudentGuardianMedicalInformation($studentId, $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId,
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
                                                            $guardianOneAbb, $guardianTwoAbb, $guardianThreeAbb, $guardianFourAbb,
                                                            $guardianOneHasImage, $guardianTwoHasImage, $guardianThreeHasImage, $guardianFourHasImage,
                                                            $guardianOneImageLink, $guardianTwoImageLink, $guardianThreeImageLink, $guardianFourImageLink,
                                                            $guardianOneDateOfBirth, $guardianTwoDateOfBirth, $guardianThreeDateOfBirth, $guardianFourDateOfBirth,
                                                            $guardianOneSex, $guardianTwoSex, $guardianThreeSex, $guardianFourSex,
                                                            $canLeaveFeedback, $guardianOneCanLeaveFeedback, $guardianTwoCanLeaveFeedback,
                                                            $guardianThreeCanLeaveFeedback, $guardianFourCanLeaveFeedback,
                                                            $userPrimeId, $userAccountId, $userSubAccountType, $skypeId,
                                                            $guardianOneSkypeId, $guardianTwoSkypeId, $guardianThreeSkypeId, $guardianFourSkypeId,
                                                            $guardianOneRelationship, $guardianTwoRelationship, $guardianThreeRelationship, $guardianFourRelationship)
    {
        try {
            $user = new user();
            $chat = new chat();
            $student = new student();

            $currentStudentEmail = $student->getStudentEmailAddressFromStudentId($studentId);
            $schoolId = $this->getSchoolIdFromStudentId($studentId);
            $currentStudentIsDeleted = $this->getIsDeletedFromStudentId($studentId);
            if ($currentStudentIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($student->setIsDeletedFromStudentId($isDeleted, $studentId)) {
                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($studentUserPrimeId);

                        $contactsSet = $this->getContactsSetFromStudentId($studentId);
                        if ($contactsSet > 0) {
                            $newContactsSet = 0;
                            $this->setContactsSetFromStudentId($newContactsSet, $studentId);
                        }
                        $student->studentWasDeletedRemoveTraces($studentId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            //if ($currentStudentEmail == $studentEmailAddress)
            if (strcasecmp($currentStudentEmail, $studentEmailAddress) == 0) {
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentSchoolId = $student->getSchoolIdFromStudentId($studentId);

                $currentStudentSex = $user->getPrimeUserSex($studentUserPrimeId);
                if (strcasecmp($currentStudentSex, $studentSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($studentSex, $studentUserPrimeId);
                }

                $currentStudentSchoolClassId = $this->getSchoolClassIdFromStudentId($studentId);
                $currentStudentSchoolDivId = $this->getSchoolDivIdFromStudentId($studentId);

                if ($currentStudentSchoolClassId == $schoolClassId) {
                    /* Do nothing */
                } else {
                    if ($this->setSchoolClassIdFromStudentId($schoolClassId, $studentId)) {
                        /* Remove old student school subject connections */
                        $this->removeDefaultStudentSubjectConnections($studentId, $studentSchoolId, $currentStudentSchoolClassId);

                        /* Make new student school subject connections */
                        $this->makeDefaultStudentSubjectConnections($studentId, $studentSchoolId, $schoolClassId, $schoolDivId);

                        /* Remove old school class fixed chats */
                        $chat->removeSchoolClassFixedChatsStudent($studentId, $currentStudentSchoolClassId);

                        /* Make new school class fixed chats */
                        $chat->addSchoolClassFixedChatsStudent($studentId, $schoolClassId);
                    }
                }

                if ($currentStudentSchoolDivId == $schoolDivId) {
                    /* Do nothing */
                } else {
                    if ($this->setSchoolDivIdFromStudentId($schoolDivId, $studentId)) {

                        $contacts = new contacts();
                        $contacts->removeOldContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType);

                        $contacts->makeStudentContacts($studentId, $studentUserPrimeId, $studentUserSubAccountType, $schoolDivId);

                        /* Remove old school div fixed chats */
                        $chat->removeSchoolDivFixedChatsStudent($studentId, $currentStudentSchoolDivId);

                        /* Make new school div fixed chats */
                        $chat->addSchoolDivFixedChatsStudent($studentId, $schoolDivId);
                    }
                }

                $currentStudentActivateApp = $this->getStudentActivateAppFromStudentId($studentId);
                $currentStudentReceiveSmsNotification = $this->getStudentReceiveSmsNotificationFromStudentId($studentId);

                if ($currentStudentActivateApp > 0) {
                    /* Do nothing */
                } else {
                    if ($studentActivateApp > 0) {
                        if ($this->setStudentActivateAppFromStudentId($studentActivateApp, $studentId)) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInStudentWelcomeSmsAndEmail($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                                $studentFirstName, $studentLastName, $schoolTitle);
                        }
                    }
                }

                if ($currentStudentReceiveSmsNotification > 0) {
                    /* Do nothing */
                } else {
                    if ($studentReceiveSmsNotification > 0) {
                        $school = new school();
                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                        if ($this->setStudentReceiveSmsNotificationFromStudentId($studentReceiveSmsNotification, $studentId)) {
                            $user->sendFirstLoginInStudentSmsWelcomeSms($studentId, $schoolId, $studentUserPrimeId, $studentUserSubAccountType,
                                $studentFirstName, $studentLastName, $schoolTitle);
                        }
                    }
                }

                $stmt = $this->con->prepare("UPDATE prime_students SET user_sub_account_type = ?, school_student_reg_id = ?, school_div_id = ?,
                school_class_id = ?,location_tracking = ?,student_has_image = ?,student_image_link = ?,student_abb = ?,student_first_name = ?,student_middle_name = ?,
                student_last_name = ?,student_email_address = ?,student_phone_number = ?,student_local_address = ?,student_receive_sms_notification = ?,
                student_activate_app = ?,date_of_birth = ?,student_sex = ?,is_junior = ?,medical_information_is_uploaded = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, created_by_user_sub_account_type = ?,date_modified = ?,
                can_leave_feedback = ?, skype_id = ? WHERE prime_students.student_id = ?;");
                $dateModified = getServerTimeComplete();

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d');

                $stmt->bind_param("ssiiiissssssssiissiiiiissisi", $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId, $schoolClassId, $locationTracking, $studentHasImage, $studentImageLink,
                    $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $studentEmailAddress, $studentPhoneNumber, $studentLocalAddress, $studentReceiveSmsNotification,
                    $studentActivateApp, $dateOfBirth, $studentSex, $isJunior, $medicalInformationIsUploaded,
                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $canLeaveFeedback, $skypeId,
                    $studentId);
                if ($stmt->execute()) {
                    $stmt->close();

                    if ($medicalInformationIsUploaded > 0) {
                        $medicalEmergency = new medicalEmergency();
                        $medicalEmergency->createUpdateStudentDetailsMedicalEmergency($studentId, $familyDoctorName, $familyDoctorPhoneNumber,
                            $bloodGroup, $allergies, $specialNeeds);
                    }

                    $student = new student();
                    $student->generateRollNumbersFromSchoolDivId($schoolDivId);

                    $guardian = new guardian();
                    $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);

                    switch ($numberOfGuardians) {
                        case 0: {
                            if ($hasGuardianOne > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                                    $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                                    $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex,
                                    $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianOneSkypeId, $guardianOneRelationship);
                            }

                            if ($hasGuardianTwo > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                    $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                    $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex,
                                    $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianTwoSkypeId, $guardianTwoRelationship);
                            }

                            if ($hasGuardianThree > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                    $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                    $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex,
                                    $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianThreeSkypeId, $guardianThreeRelationship);
                            }

                            if ($hasGuardianFour > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                    $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                    $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                    $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianFourSkypeId, $guardianFourRelationship);
                            }
                        }
                            break;

                        case 1: {
                            $guardianOneNumber = 1;
                            if ($hasGuardianOne > 0) {
                                $isOneDeleted = 0;
                            } else {
                                $isOneDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                                $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                                $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                                $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianOneSkypeId, $guardianOneRelationship);


                            if ($hasGuardianTwo > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                    $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                    $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex,
                                    $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianTwoSkypeId, $guardianTwoRelationship);
                            }

                            if ($hasGuardianThree > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                    $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                    $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex,
                                    $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianThreeSkypeId, $guardianThreeRelationship);
                            }

                            if ($hasGuardianFour > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                    $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                    $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                    $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianFourSkypeId, $guardianFourRelationship);
                            }
                        }
                            break;

                        case 2: {
                            $guardianOneNumber = 1;
                            if ($hasGuardianOne > 0) {
                                $isOneDeleted = 0;
                            } else {
                                $isOneDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                                $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                                $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                                $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianOneSkypeId, $guardianOneRelationship);

                            $guardianTwoNumber = 2;
                            if ($hasGuardianTwo > 0) {
                                $isTwoDeleted = 0;
                            } else {
                                $isTwoDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianTwoNumber, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex, $isTwoDeleted,
                                $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianTwoSkypeId, $guardianTwoRelationship);

                            if ($hasGuardianThree > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                    $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                    $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex,
                                    $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianThreeSkypeId, $guardianThreeRelationship);
                            }

                            if ($hasGuardianFour > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                    $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                    $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                    $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianFourSkypeId, $guardianFourRelationship);
                            }
                        }
                            break;

                        case 3: {
                            $guardianOneNumber = 1;
                            if ($hasGuardianOne > 0) {
                                $isOneDeleted = 0;
                            } else {
                                $isOneDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                                $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                                $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                                $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianOneSkypeId, $guardianOneRelationship);

                            $guardianTwoNumber = 2;
                            if ($hasGuardianTwo > 0) {
                                $isTwoDeleted = 0;
                            } else {
                                $isTwoDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianTwoNumber, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex, $isTwoDeleted,
                                $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianTwoSkypeId, $guardianTwoRelationship);

                            $guardianThreeNumber = 3;
                            if ($hasGuardianThree > 0) {
                                $isThreeDeleted = 0;
                            } else {
                                $isThreeDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianThreeNumber, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex, $isThreeDeleted,
                                $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianThreeSkypeId, $guardianThreeRelationship);

                            if ($hasGuardianFour > 0) {
                                $guardian->createGuardian($schoolId, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                    $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                    $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex,
                                    $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $guardianFourSkypeId, $guardianFourRelationship);
                            }
                        }
                            break;

                        case 4: {
                            $guardianOneNumber = 1;
                            if ($hasGuardianOne > 0) {
                                $isOneDeleted = 0;
                            } else {
                                $isOneDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianOneNumber, $studentId, $guardianOneAppActivate, $guardianOneReceiveSmsNotification, $guardianOneFirstName,
                                $guardianOneMiddleName, $guardianOneLastName, $guardianOneEmailAddress, $guardianOneLocalAddress, $guardianOnePhoneNumber, $guardianOneUserSubAccountType,
                                $guardianOneAbb, $guardianOneHasImage, $guardianOneImageLink, $guardianOneDateOfBirth, $guardianOneSex, $isOneDeleted,
                                $guardianOneCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianOneSkypeId, $guardianOneRelationship);

                            $guardianTwoNumber = 2;
                            if ($hasGuardianTwo > 0) {
                                $isTwoDeleted = 0;
                            } else {
                                $isTwoDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianTwoNumber, $studentId, $guardianTwoAppActivate, $guardianTwoReceiveSmsNotification, $guardianTwoFirstName,
                                $guardianTwoMiddleName, $guardianTwoLastName, $guardianTwoEmailAddress, $guardianTwoLocalAddress, $guardianTwoPhoneNumber, $guardianTwoUserSubAccountType,
                                $guardianTwoAbb, $guardianTwoHasImage, $guardianTwoImageLink, $guardianTwoDateOfBirth, $guardianTwoSex, $isTwoDeleted,
                                $guardianTwoCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianTwoSkypeId, $guardianTwoRelationship);

                            $guardianThreeNumber = 3;
                            if ($hasGuardianThree > 0) {
                                $isThreeDeleted = 0;
                            } else {
                                $isThreeDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianThreeNumber, $studentId, $guardianThreeAppActivate, $guardianThreeReceiveSmsNotification, $guardianThreeFirstName,
                                $guardianThreeMiddleName, $guardianThreeLastName, $guardianThreeEmailAddress, $guardianThreeLocalAddress, $guardianThreePhoneNumber, $guardianThreeUserSubAccountType,
                                $guardianThreeAbb, $guardianThreeHasImage, $guardianThreeImageLink, $guardianThreeDateOfBirth, $guardianThreeSex, $isThreeDeleted,
                                $guardianThreeCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianThreeSkypeId, $guardianThreeRelationship);

                            $guardianFourNumber = 4;
                            if ($hasGuardianFour > 0) {
                                $isFourDeleted = 0;
                            } else {
                                $isFourDeleted = 1;
                            }

                            $guardian->updateGuardianFromGuardianNumber($guardianFourNumber, $studentId, $guardianFourAppActivate, $guardianFourReceiveSmsNotification, $guardianFourFirstName,
                                $guardianFourMiddleName, $guardianFourLastName, $guardianFourEmailAddress, $guardianFourLocalAddress, $guardianFourPhoneNumber, $guardianFourUserSubAccountType,
                                $guardianFourAbb, $guardianFourHasImage, $guardianFourImageLink, $guardianFourDateOfBirth, $guardianFourSex, $isFourDeleted,
                                $guardianFourCanLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianFourSkypeId, $guardianFourRelationship);
                        }
                            break;
                    }

                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                if ($user->userExistFromEmailId($studentEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($studentEmailAddress);

                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($studentUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $studentUserPrimeId);
                            $isStudent = 0;
                        }else{
                            $isStudent = $user->getNonDeletedIsStudentFromUserPrimeId($studentUserPrimeId);
                        }

                        if($isStudent > 0){
                            /*Two student cannot have the same email id*/
                            return false;
                        }else{
                            $this->setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId);
                            $this->setStudentEmailAddressFromStudentId($studentEmailAddress, $studentId);

                            if($this->updateStudentGuardianMedicalInformation(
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
                                $guardianOneRelationship,$guardianTwoRelationship,$guardianThreeRelationship,$guardianFourRelationship)){
                                return true;
                            }else{
                                return false;
                            }
                        }
                    } else {
                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                            $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                            $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId);
                            $this->setStudentEmailAddressFromStudentId($studentEmailAddress, $studentId);

                            if($this->updateStudentGuardianMedicalInformation(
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
                                $guardianOneRelationship,$guardianTwoRelationship,$guardianThreeRelationship,$guardianFourRelationship)){
                                return true;
                            }else{
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                } else {
                    $name = $studentFirstName . " " . $studentMiddleName . " " . $studentLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($studentHasImage > 0) {
                        $userGoogleProfilePic = $studentImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($studentEmailAddress, $name, $studentPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)
                    ) {
                        $userId = $user->getUserIdFromEmailId($studentEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $studentUserSubAccountType, $studentUserSubAccountType, $studentAbb,
                            $studentFirstName, $studentMiddleName, $studentLastName, $studentSex, $schoolId, $dateOfBirth, $studentHasImage,
                            $studentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $studentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId);
                            $this->setStudentEmailAddressFromStudentId($studentEmailAddress, $studentId);

                            if($this->updateStudentGuardianMedicalInformation(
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
                                $guardianOneRelationship,$guardianTwoRelationship,$guardianThreeRelationship,$guardianFourRelationship)){
                                return true;
                            }else{
                                return false;
                            }
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSubjectStudents($isDeleted, $subjectId, $schoolId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT student_id, date_created 
            FROM subject_students where is_deleted = $isDeleted and school_id = $schoolId
            and subject_id = $subjectId ORDER BY date_created DESC;";
            $responseListOfPrimeStudents = array();
            $user = new user();
            $division = new division();
            $classes = new classes();

            $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {

                $studentId = $row['student_id'];
                $dateCreated = $row['date_created'];

                $schoolClassId = $this->getSchoolClassIdFromStudentId($studentId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $schoolDivisionId = $this->getSchoolDivIdFromStudentId($studentId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);

                $studentUserPrimeId = $this->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $this->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);

                array_push($responseListOfPrimeStudents, array(
                    'student_id' => $studentId,

                    'student_name' => $studentUserName,
                    'student_abb' => $studentUserAbb,
                    'student_has_image' => $studentUserHasImage,
                    'student_image_link' => $studentUserImageLink,

                    'school_div_id' => $schoolDivisionId,
                    'school_div_name' => $schoolDivisionName,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeStudents)) {
                return $responseListOfPrimeStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolClassStudents($isDeleted, $schoolClassId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT student_id, date_created FROM prime_students 
            where is_deleted = $isDeleted and school_class_id = $schoolClassId
            ORDER BY date_created DESC;";
            $responseListOfPrimeStudents = array();
            $user = new user();
            $division = new division();
            $classes = new classes();

            $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                $studentId = $row['student_id'];
                $dateCreated = $row['date_created'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $schoolDivisionId = $this->getSchoolDivIdFromStudentId($studentId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);

                $studentUserPrimeId = $this->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $this->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);

                array_push($responseListOfPrimeStudents, array(
                    'student_id' => $studentId,

                    'student_name' => $studentUserName,
                    'student_abb' => $studentUserAbb,
                    'student_has_image' => $studentUserHasImage,
                    'student_image_link' => $studentUserImageLink,

                    'school_div_id' => $schoolDivisionId,
                    'school_div_name' => $schoolDivisionName,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeStudents)) {
                return $responseListOfPrimeStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDivisionStudents($isDeleted, $schoolDivId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT * FROM prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId
            ORDER BY date_created DESC;";
            $responseListOfPrimeStudents = array();
            $user = new user();
            $division = new division();
            $classes = new classes();

            $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                $studentId = $row['student_id'];

                $schoolDivisionId = $this->getSchoolDivIdFromStudentId($studentId);
                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $studentUserPrimeId = $this->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $this->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeStudents, array(
                    'student_id' => $studentId,

                    'student_name' => $studentUserName,
                    'student_abb' => $studentUserAbb,
                    'student_has_image' => $studentUserHasImage,
                    'student_image_link' => $studentUserImageLink,

                    'school_div_id' => $schoolDivisionId,
                    'school_div_name' => $schoolDivisionName,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeStudents)) {
                return $responseListOfPrimeStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolClassIdFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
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

    public function getSchoolDivIdFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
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

    public function listOfSchoolClassSubjectStudents($isDeleted, $schoolClassId, $subjectId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT * FROM subject_students where is_deleted = $isDeleted and school_class_id = $schoolClassId
            and subject_id = $subjectId ORDER BY date_created DESC;";
            $responseListOfPrimeStudents = array();
            $user = new user();
            $division = new division();
            $classes = new classes();

            $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {

                $studentId = $row['student_id'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $schoolDivisionId = $this->getSchoolDivIdFromStudentId($studentId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);

                $studentUserPrimeId = $this->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $this->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeStudents, array(
                    'student_id' => $studentId,

                    'student_name' => $studentUserName,
                    'student_abb' => $studentUserAbb,
                    'student_has_image' => $studentUserHasImage,
                    'student_image_link' => $studentUserImageLink,

                    'school_div_id' => $schoolDivisionId,
                    'school_div_name' => $schoolDivisionName,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeStudents)) {
                return $responseListOfPrimeStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDivisionSubjectStudents($isDeleted, $schoolDivId, $subjectId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT * FROM subject_students where is_deleted = $isDeleted and school_div_id = $schoolDivId
            and subject_id = $subjectId ORDER BY date_created DESC;";
            $responseListOfPrimeStudents = array();
            $user = new user();
            $division = new division();
            $classes = new classes();

            $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {

                $studentId = $row['student_id'];
                $schoolClassId = $row['school_class_id'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $schoolDivisionId = $this->getSchoolDivIdFromStudentId($studentId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);

                $studentUserPrimeId = $this->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $this->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeStudents, array(
                    'student_id' => $studentId,

                    'student_name' => $studentUserName,
                    'student_abb' => $studentUserAbb,
                    'student_has_image' => $studentUserHasImage,
                    'student_image_link' => $studentUserImageLink,

                    'school_div_id' => $schoolDivisionId,
                    'school_div_name' => $schoolDivisionName,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeStudents)) {
                return $responseListOfPrimeStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualStudent($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id, prime_id, user_sub_account_type, school_student_reg_id,
            school_div_id, school_class_id, location_tracking, student_has_image, student_image_link,
            student_abb, student_first_name, student_middle_name, student_last_name, is_junior, student_email_address, student_phone_number, student_local_address,
            student_receive_sms_notification, student_activate_app, date_of_birth, student_sex, medical_information_is_uploaded, is_monitor,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,roll_number, 
            can_leave_feedback, skype_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolId, $studentUserPrimeId, $studentUserSubAccountType, $schoolStudentRegId, $schoolDivId, $schoolClassId, $locationTracking,
                    $studentHasImage, $studentImageLink, $studentAbb, $studentFirstName, $studentMiddleName, $studentLastName, $isJunior, $studentEmailAddress,
                    $studentPhoneNumber, $studentLocalAddress, $studentReceiveSmsNotification, $studentActivateApp, $dateOfBirth, $studentSex, $medicalInformationIsUploaded,
                    $isMonitor, $isDeleted, $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified, $rollNumber,
                    $studentCanLeaveFeedback, $skypeId);
                $stmt->fetch();
                $user = new user();
                $school = new school();
                $course = new course();
                $classes = new classes();
                $division = new division();
                $guardian = new guardian();
                $medicalEmergency = new medicalEmergency();

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('d-m-Y');

                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);

                $hasGuardianOne = 0;
                $hasGuardianTwo = 0;
                $hasGuardianThree = 0;
                $hasGuardianFour = 0;

                $guardianOneAbb = "";
                $guardianTwoAbb = "";
                $guardianThreeAbb = "";
                $guardianFourAbb = "";

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    $schoolAbb = "";
                } else {
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolImageLink = "";
                }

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

                $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                if ($courseYearHasImage > 0) {
                    $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);
                    $courseYearAbb = "";
                } else {
                    $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                    $courseYearImageLink = "";
                }

                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                $courseName = $course->getCourseTitleFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                if ($courseHasImage > 0) {
                    $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                    $courseAbb = "";
                } else {
                    $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                    $courseImageLink = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = "";
                }

                $returnArray["1"] = $schoolClassId;
                $returnArray["2"] = $className;
                $returnArray["3"] = $classAbb;
                $returnArray["4"] = $classImageLink;
                $returnArray["5"] = $classHasImage;

                $returnArray["6"] = $schoolDivId;
                $returnArray["7"] = $divisionName;
                $returnArray["8"] = $divisionAbb;
                $returnArray["9"] = $divisionImageLink;
                $returnArray["a"] = $divisionHasImage;

                $returnArray["b"] = $schoolId;
                $returnArray["c"] = $schoolName;
                $returnArray["d"] = $schoolAbb;
                $returnArray["e"] = $schoolHasImage;
                $returnArray["f"] = $schoolImageLink;

                $returnArray["g"] = $courseId;
                $returnArray["h"] = $courseName;
                $returnArray["i"] = $courseAbb;
                $returnArray["j"] = $courseHasImage;
                $returnArray["k"] = $courseImageLink;

                $returnArray["l"] = $courseYearId;
                $returnArray["m"] = $courseYearName;
                $returnArray["n"] = $courseYearAbb;
                $returnArray["o"] = $courseYearHasImage;
                $returnArray["p"] = $courseYearImageLink;

                $returnArray["q"] = $studentId;
                $returnArray["r"] = $studentUserSubAccountType;
                $returnArray["s"] = $schoolStudentRegId;
                $returnArray["t"] = $locationTracking;
                $returnArray["u"] = $studentHasImage;
                $returnArray["v"] = $studentImageLink;
                $returnArray["w"] = $studentAbb;
                $returnArray["x"] = $studentFirstName;
                $returnArray["y"] = $studentMiddleName;
                $returnArray["z"] = $studentLastName;
                $returnArray["a1"] = $isJunior;
                $returnArray["a2"] = $studentEmailAddress;
                $returnArray["a3"] = $studentPhoneNumber;
                $returnArray["a4"] = $studentLocalAddress;
                $returnArray["a5"] = $studentReceiveSmsNotification;
                $returnArray["a6"] = $studentActivateApp;
                $returnArray["a7"] = $dateOfBirth;
                $returnArray["a8"] = $studentSex;
                $returnArray["a9"] = $medicalInformationIsUploaded;
                $returnArray["b1"] = $isMonitor;

                if ($medicalInformationIsUploaded > 0) {
                    $familyDoctorName = $medicalEmergency->getStudentFamilyDoctorNameFromStudentId($studentId);
                    $familyDoctorPhoneNumber = $medicalEmergency->getStudentFamilyDoctorPhoneNumberFromStudentId($studentId);
                    $bloodGroup = $medicalEmergency->getStudentBloodGroupFromStudentId($studentId);
                    $allergies = $medicalEmergency->getStudentAllergiesFromStudentId($studentId);
                    $specialNeeds = $medicalEmergency->getStudentSpecialRequirementsFromStudentId($studentId);

                    $returnArray["b2"] = $familyDoctorName;
                    $returnArray["b3"] = $familyDoctorPhoneNumber;
                    $returnArray["b4"] = $bloodGroup;
                    $returnArray["b5"] = $allergies;
                    $returnArray["b6"] = $specialNeeds;
                } else {
                    $returnArray["b2"] = "";
                    $returnArray["b3"] = "";
                    $returnArray["b4"] = "";
                    $returnArray["b5"] = "";
                    $returnArray["b6"] = "";
                }

                if ($numberOfGuardians > 0) {
                    $hasGuardianOne = 1;
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneAppActivate = $guardian->getGuardianAppActivateFromGuardianId($guardianOneId);
                    $guardianOneReceiveSmsNotification = $guardian->getGuardianReceiveSmsNotificationFromGuardianId($guardianOneId);
                    $guardianOneFirstName = $guardian->getGuardianFirstNameFromGuardianId($guardianOneId);
                    $guardianOneMiddleName = $guardian->getGuardianMiddleNameFromGuardianId($guardianOneId);
                    $guardianOneLastName = $guardian->getGuardianLastNameFromGuardianId($guardianOneId);
                    $guardianOneEmailAddress = $guardian->getGuardianEmailAddressFromGuardianId($guardianOneId);
                    $guardianOneLocalAddress = $guardian->getGuardianLocalAddressFromGuardianId($guardianOneId);
                    $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                    $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                    $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneDateOfBirth = $user->getDateOfBirthFromUserPrimeId($guardianOneUserPrimeId);
                    $guardianOneSex = $user->getPrimeUserSex($guardianOneUserPrimeId);
                    $guardianOneCanLeaveFeedback = $guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId);

                    $guardianOneSkypeId = $guardian->getSkypeIdFromGuardianId($guardianOneId);
                    $guardianOneRelationship = $guardian->getRelationshipFromGuardianId($guardianOneId);

                    $returnArray["b7"] = $guardianOneAppActivate;
                    $returnArray["b8"] = $guardianOneReceiveSmsNotification;
                    $returnArray["b9"] = $guardianOneFirstName;
                    $returnArray["c1"] = $guardianOneMiddleName;
                    $returnArray["c2"] = $guardianOneLastName;
                    $returnArray["c3"] = $guardianOneEmailAddress;
                    $returnArray["c4"] = $guardianOneLocalAddress;
                    $returnArray["c5"] = $guardianOnePhoneNumber;
                    $returnArray["c6"] = $guardianOneUserSubAccountType;

                    $returnArray["c7"] = $guardianOneHasImage;
                    $returnArray["c8"] = $guardianOneImageLink;
                    $returnArray["c9"] = $guardianOneDateOfBirth;
                    $returnArray["d1"] = $guardianOneSex;
                    $returnArray["d2"] = $guardianOneCanLeaveFeedback;

                    $returnArray["k1"] = $guardianOneSkypeId;
                    $returnArray["k2"] = $guardianOneRelationship;
                } else {
                    $returnArray["b7"] = 0;
                    $returnArray["b8"] = 0;
                    $returnArray["b9"] = "";
                    $returnArray["c1"] = "";
                    $returnArray["c2"] = "";
                    $returnArray["c3"] = "";
                    $returnArray["c4"] = "";
                    $returnArray["c5"] = "";
                    $returnArray["c6"] = "";

                    $returnArray["c7"] = 0;
                    $returnArray["c8"] = "";
                    $returnArray["c9"] = "";
                    $returnArray["d1"] = "";
                    $returnArray["d2"] = 1;

                    $returnArray["k1"] = "";
                    $returnArray["k2"] = "";
                }

                if ($numberOfGuardians > 1) {
                    $hasGuardianTwo = 1;

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoAppActivate = $guardian->getGuardianAppActivateFromGuardianId($guardianTwoId);
                    $guardianTwoReceiveSmsNotification = $guardian->getGuardianReceiveSmsNotificationFromGuardianId($guardianTwoId);
                    $guardianTwoFirstName = $guardian->getGuardianFirstNameFromGuardianId($guardianTwoId);
                    $guardianTwoMiddleName = $guardian->getGuardianMiddleNameFromGuardianId($guardianTwoId);
                    $guardianTwoLastName = $guardian->getGuardianLastNameFromGuardianId($guardianTwoId);
                    $guardianTwoEmailAddress = $guardian->getGuardianEmailAddressFromGuardianId($guardianTwoId);
                    $guardianTwoLocalAddress = $guardian->getGuardianLocalAddressFromGuardianId($guardianTwoId);
                    $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                    $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                    $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoDateOfBirth = $user->getDateOfBirthFromUserPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoSex = $user->getPrimeUserSex($guardianTwoUserPrimeId);
                    $guardianTwoCanLeaveFeedback = $guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId);

                    $guardianTwoSkypeId = $guardian->getSkypeIdFromGuardianId($guardianTwoId);
                    $guardianTwoRelationship = $guardian->getRelationshipFromGuardianId($guardianTwoId);

                    $returnArray["d3"] = $guardianTwoAppActivate;
                    $returnArray["d4"] = $guardianTwoReceiveSmsNotification;
                    $returnArray["d5"] = $guardianTwoFirstName;
                    $returnArray["d6"] = $guardianTwoMiddleName;
                    $returnArray["d7"] = $guardianTwoLastName;
                    $returnArray["d8"] = $guardianTwoEmailAddress;
                    $returnArray["d9"] = $guardianTwoLocalAddress;
                    $returnArray["e1"] = $guardianTwoPhoneNumber;
                    $returnArray["e2"] = $guardianTwoUserSubAccountType;

                    $returnArray["e3"] = $guardianTwoHasImage;
                    $returnArray["e4"] = $guardianTwoImageLink;
                    $returnArray["e5"] = $guardianTwoDateOfBirth;
                    $returnArray["e6"] = $guardianTwoSex;
                    $returnArray["e7"] = $guardianTwoCanLeaveFeedback;

                    $returnArray["k3"] = $guardianTwoSkypeId;
                    $returnArray["k4"] = $guardianTwoRelationship;
                } else {
                    $returnArray["d3"] = 0;
                    $returnArray["d4"] = 0;
                    $returnArray["d5"] = "";
                    $returnArray["d6"] = "";
                    $returnArray["d7"] = "";
                    $returnArray["d8"] = "";
                    $returnArray["d9"] = "";
                    $returnArray["e1"] = "";
                    $returnArray["e2"] = "";

                    $returnArray["e3"] = 0;
                    $returnArray["e4"] = "";
                    $returnArray["e5"] = "";
                    $returnArray["e6"] = "";
                    $returnArray["e7"] = 1;

                    $returnArray["k3"] = "";
                    $returnArray["k4"] = "";
                }

                if ($numberOfGuardians > 2) {
                    $hasGuardianThree = 1;

                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeAppActivate = $guardian->getGuardianAppActivateFromGuardianId($guardianThreeId);
                    $guardianThreeReceiveSmsNotification = $guardian->getGuardianReceiveSmsNotificationFromGuardianId($guardianThreeId);
                    $guardianThreeFirstName = $guardian->getGuardianFirstNameFromGuardianId($guardianThreeId);
                    $guardianThreeMiddleName = $guardian->getGuardianMiddleNameFromGuardianId($guardianThreeId);
                    $guardianThreeLastName = $guardian->getGuardianLastNameFromGuardianId($guardianThreeId);
                    $guardianThreeEmailAddress = $guardian->getGuardianEmailAddressFromGuardianId($guardianThreeId);
                    $guardianThreeLocalAddress = $guardian->getGuardianLocalAddressFromGuardianId($guardianThreeId);
                    $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                    $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                    $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeDateOfBirth = $user->getDateOfBirthFromUserPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeSex = $user->getPrimeUserSex($guardianThreeUserPrimeId);
                    $guardianThreeCanLeaveFeedback = $guardian->getCanLeaveFeedbackFromGuardianId($guardianThreeId);

                    $guardianThreeSkypeId = $guardian->getSkypeIdFromGuardianId($guardianThreeId);
                    $guardianThreeRelationship = $guardian->getRelationshipFromGuardianId($guardianThreeId);

                    $returnArray["e8"] = $guardianThreeAppActivate;
                    $returnArray["e9"] = $guardianThreeReceiveSmsNotification;
                    $returnArray["f1"] = $guardianThreeFirstName;
                    $returnArray["f2"] = $guardianThreeMiddleName;
                    $returnArray["f3"] = $guardianThreeLastName;
                    $returnArray["f4"] = $guardianThreeEmailAddress;
                    $returnArray["f5"] = $guardianThreeLocalAddress;
                    $returnArray["f6"] = $guardianThreePhoneNumber;
                    $returnArray["f7"] = $guardianThreeUserSubAccountType;

                    $returnArray["f8"] = $guardianThreeHasImage;
                    $returnArray["f9"] = $guardianThreeImageLink;
                    $returnArray["g1"] = $guardianThreeDateOfBirth;
                    $returnArray["g2"] = $guardianThreeSex;
                    $returnArray["g3"] = $guardianThreeCanLeaveFeedback;

                    $returnArray["k5"] = $guardianThreeSkypeId;
                    $returnArray["k6"] = $guardianThreeRelationship;
                } else {
                    $returnArray["e8"] = 0;
                    $returnArray["e9"] = 0;
                    $returnArray["f1"] = "";
                    $returnArray["f2"] = "";
                    $returnArray["f3"] = "";
                    $returnArray["f4"] = "";
                    $returnArray["f5"] = "";
                    $returnArray["f6"] = "";
                    $returnArray["f7"] = "";

                    $returnArray["f8"] = 0;
                    $returnArray["f9"] = "";
                    $returnArray["g1"] = "";
                    $returnArray["g2"] = "";
                    $returnArray["g3"] = 1;

                    $returnArray["k5"] = "";
                    $returnArray["k6"] = "";
                }

                if ($numberOfGuardians > 3) {
                    $hasGuardianFour = 1;

                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                    $guardianFourAppActivate = $guardian->getGuardianAppActivateFromGuardianId($guardianFourId);
                    $guardianFourReceiveSmsNotification = $guardian->getGuardianReceiveSmsNotificationFromGuardianId($guardianFourId);
                    $guardianFourFirstName = $guardian->getGuardianFirstNameFromGuardianId($guardianFourId);
                    $guardianFourMiddleName = $guardian->getGuardianMiddleNameFromGuardianId($guardianFourId);
                    $guardianFourLastName = $guardian->getGuardianLastNameFromGuardianId($guardianFourId);
                    $guardianFourEmailAddress = $guardian->getGuardianEmailAddressFromGuardianId($guardianFourId);
                    $guardianFourLocalAddress = $guardian->getGuardianLocalAddressFromGuardianId($guardianFourId);
                    $guardianFourPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianFourId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $guardianFourHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianFourId);
                    $guardianFourImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianFourId);
                    $guardianFourAbb = $guardian->getGuardianAbbFromGuardianId($guardianFourId);
                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourDateOfBirth = $user->getDateOfBirthFromUserPrimeId($guardianFourUserPrimeId);
                    $guardianFourSex = $user->getPrimeUserSex($guardianFourUserPrimeId);
                    $guardianFourCanLeaveFeedback = $guardian->getCanLeaveFeedbackFromGuardianId($guardianFourId);

                    $guardianFourSkypeId = $guardian->getSkypeIdFromGuardianId($guardianFourId);
                    $guardianFourRelationship = $guardian->getRelationshipFromGuardianId($guardianFourId);

                    $returnArray["g4"] = $guardianFourAppActivate;
                    $returnArray["g5"] = $guardianFourReceiveSmsNotification;
                    $returnArray["g6"] = $guardianFourFirstName;
                    $returnArray["g7"] = $guardianFourMiddleName;
                    $returnArray["g8"] = $guardianFourLastName;
                    $returnArray["g9"] = $guardianFourEmailAddress;
                    $returnArray["h1"] = $guardianFourLocalAddress;
                    $returnArray["h2"] = $guardianFourPhoneNumber;
                    $returnArray["h3"] = $guardianFourUserSubAccountType;

                    $returnArray["h4"] = $guardianFourHasImage;
                    $returnArray["h5"] = $guardianFourImageLink;
                    $returnArray["h6"] = $guardianFourDateOfBirth;
                    $returnArray["h7"] = $guardianFourSex;
                    $returnArray["h8"] = $guardianFourCanLeaveFeedback;

                    $returnArray["k7"] = $guardianFourSkypeId;
                    $returnArray["k8"] = $guardianFourRelationship;
                } else {
                    $returnArray["g4"] = 0;
                    $returnArray["g5"] = 0;
                    $returnArray["g6"] = "";
                    $returnArray["g7"] = "";
                    $returnArray["g8"] = "";
                    $returnArray["g9"] = "";
                    $returnArray["h1"] = "";
                    $returnArray["h2"] = "";
                    $returnArray["h3"] = "";

                    $returnArray["h4"] = 0;
                    $returnArray["h5"] = "";
                    $returnArray["h6"] = "";
                    $returnArray["h7"] = "";
                    $returnArray["h8"] = 1;

                    $returnArray["k7"] = "";
                    $returnArray["k8"] = "";
                }

                $returnArray["h9"] = $isDeleted;

                $returnArray["i1"] = $createdByUserName;
                $returnArray["i2"] = $createdByUserHasImage;
                $returnArray["i3"] = $createdByUserImageLink;
                $returnArray["i4"] = $createdByUserAbb;
                $returnArray["i5"] = $createdByUserSubAccountType;
                $returnArray["i6"] = $dateCreated;
                $returnArray["i7"] = $dateModified;

                $returnArray["i8"] = $hasGuardianOne;
                $returnArray["i9"] = $hasGuardianTwo;
                $returnArray["j1"] = $hasGuardianThree;
                $returnArray["j2"] = $hasGuardianFour;

                $returnArray["j3"] = $guardianOneAbb;
                $returnArray["j4"] = $guardianTwoAbb;
                $returnArray["j5"] = $guardianThreeAbb;
                $returnArray["j6"] = $guardianFourAbb;

                $returnArray["j7"] = $studentCanLeaveFeedback;
                $returnArray["j8"] = $rollNumber;
                $returnArray["j9"] = $skypeId;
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

    private function makeDefaultStudentSubjectConnections($studentId, $schoolId, $schoolClassId, $schoolDivId)
    {
        try {
            $isDeleted = 0;
            $classes = new classes();
            $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
            $queryListOfSubjects = "SELECT subject_id FROM subjects where is_deleted = $isDeleted 
            and course_year_id = $courseYearId ORDER BY date_created DESC;";

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $this->createStudentSubjectConnection($studentId, $subjectId,
                    $schoolId, $schoolClassId, $schoolDivId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setSchoolClassIdFromStudentId($schoolClassId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET school_class_id = ?, date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $schoolClassId, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function removeDefaultStudentSubjectConnections($studentId, $schoolId, $schoolClassId)
    {
        try {
            $isDeleted = 0;
            $queryListOfSubjects = "SELECT subject_student_id FROM subject_students 
            where is_deleted = $isDeleted and school_class_id = $schoolClassId
            and student_id = $studentId and school_id = $schoolId ORDER BY date_created DESC;";

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectStudentId = $row['subject_student_id'];
                $newIsDeleted = 1;
                $this->setIsDeletedFromSubjectStudentId($newIsDeleted, $subjectStudentId);
                $this->setIsDeletedFromSubjectStudentIdOfStudentGoals($newIsDeleted, $subjectStudentId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setSchoolDivIdFromStudentId($schoolDivId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET school_div_id = ?, 
            date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $schoolDivId, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentActivateAppFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_activate_app FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $studentActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentReceiveSmsNotificationFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_receive_sms_notification FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $studentReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setStudentActivateAppFromStudentId($studentActivateApp, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET student_activate_app = ?, 
            date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $studentActivateApp, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setStudentReceiveSmsNotificationFromStudentId($studentReceiveSmsNotification, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET student_receive_sms_notification = ?, date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $studentReceiveSmsNotification, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUserPrimeIdFromStudentId($studentUserPrimeId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET prime_id = ?, date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $studentUserPrimeId, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createStudentSubjectConnection($studentId, $subjectId, $schoolId, $schoolClassId, $schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subject_students (student_id,subject_id,school_id, 
            school_class_id,school_div_id,is_deleted,is_deleted_by_student,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiiiiiiss", $studentId, $subjectId, $schoolId, $schoolClassId,
                $schoolDivId, $isDeleted, $isDeleted, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $subjectStudentId = mysqli_insert_id($this->con);
                $stmt->close();
                
                $stmt = $this->con->prepare("INSERT INTO student_goals (student_id,subject_student_id,target, 
                predicted,is_deleted,date_goal) VALUES (?,?,?,?,?,?);");
                $target = 0;
                $predicted = 0;
                $stmt->bind_param("iiiiis", $studentId, $subjectStudentId, $target,
                    $predicted, $isDeleted, $dateCreated);
                $stmt->execute();
                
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

    private function setIsDeletedFromSubjectStudentId($newIsDeleted, $subjectStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subject_students SET is_deleted = ?, date_modified = ? 
            WHERE subject_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $subjectStudentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromSubjectStudentIdOfStudentGoals($newIsDeleted, $subjectStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE student_goals SET is_deleted = ? WHERE subject_student_id = ?;");
            $stmt->bind_param("ii", $newIsDeleted, $subjectStudentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setContactsSetFromStudentId($contactsSet, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET contacts_set = ?, date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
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

    private function setIsDeletedFromStudentId($isDeleted, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET is_deleted = ?, date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setRollNumberFromStudentId($rollNumber, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET roll_number = ?, date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $rollNumber, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getContactsSetFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contacts_set FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($contactsSet);
                $stmt->fetch();
                $stmt->close();
                return $contactsSet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCanLeaveFeedbackFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT can_leave_feedback FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($canLeaveFeedback);
                $stmt->fetch();
                $stmt->close();
                return $canLeaveFeedback;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function timetableAndAttendanceStudent($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*
         * listTAndATimetableModel
         * listTAndATodayAttendanceModel
         * listTAndAWeeksAttendanceModel
         * listTAndANextHolidayModel
         * listTAndANextExamModel
         * listTAndABirthdaysModel
         * */

        try {
            $contacts = new contacts();
            $timetable = new timetable();
            $attendance = new attendance();
            $holiday = new holiday();
            $exam = new exam();

            $result = array();

            $todayTimetableStudent = $timetable->todayTimetableStudent($userPrimeId, $userAccountId, $userSubAccountType);
            $todayAttendanceStudent = $attendance->todayAttendanceStudent($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $weeksAttendanceStudent = $attendance->weeksAttendanceStudent($userPrimeId, $userAccountId, $userSubAccountType);
            $nextHolidayUser = $holiday->nextHoliday($userPrimeId, $userAccountId, $userSubAccountType);
            $nextExamUser = $exam->nextExamPaper($userPrimeId, $userAccountId, $userSubAccountType);
            $listOfBirthdaysToday = $contacts->listOfBirthdaysToday($userPrimeId, $userAccountId, $userSubAccountType);

            $todayDate = getTodayDate();
            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
            } else {
                $isHoliday = 0;
            }

            $year = new DateTime($todayDate);
            $year = $year->format('Y');

            $week = new DateTime($todayDate);
            $week = $week->format('W');

            $dateMonday = new DateTime($todayDate);
            $dateMonday->setISODate($year, $week, 1);
            $dateMonday = $dateMonday->format('Y/m/d');
            $weekStart = $dateMonday;
            $weekStart = new DateTime($weekStart);

            $dateSunday = new DateTime($todayDate);
            $dateSunday->setISODate($year, $week, 7);
            $dateSunday = $dateSunday->format('Y/m/d');
            $weekEnd = $dateSunday;
            $weekEnd = new DateTime($weekEnd);

            $weekAttendanceTitle = "Week no - " . $week . "\n" . $weekStart->format('jS M') . " to " . $weekEnd->format('jS M');

            $result['1'] = $todayTimetableStudent; // t_and_a_timetable
            $result['2'] = $todayAttendanceStudent; // t_and_a_today_attendance
            $result['3'] = $weeksAttendanceStudent; // t_and_a_weeks_attendance
            $result['4'] = $nextHolidayUser; // t_and_a_next_holiday
            $result['5'] = $nextExamUser; // t_and_a_next_exam
            $result['6'] = $listOfBirthdaysToday; // t_and_a_birthdays
            $result['7'] = $isHoliday; // is_holiday
            $result['8'] = (string) $weekAttendanceTitle; // week_attendance_title

            if (isset($result)) {
                return $result;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentAppActivateFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_activate_app FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $studentActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function generateRollNumbersFromSchoolDivId($schoolDivId)
    {
        $division = new division();
        $student = new student();
        $isDeleted = 0;
        $rollNumbersBasedOnLastName = $division->getRollNumbersBasedOnLastNameFromSchoolDivisionId($schoolDivId);
        if ($rollNumbersBasedOnLastName > 0) {
            $queryListOfSchoolDivStudents = "select student_id,school_id,roll_number,student_first_name,student_has_image,student_image_link from prime_students 
            where is_deleted = $isDeleted and school_div_id = $schoolDivId order by student_last_name asc, student_first_name asc, student_middle_name asc;";
            $resultListOfSchoolDivStudents = mysqli_query($this->con, $queryListOfSchoolDivStudents);
            $iterator = 1;
            while ($row = mysqli_fetch_array($resultListOfSchoolDivStudents)) {
                $studentId = $row['student_id'];
                $schoolId = $row['school_id'];
                $rollNumber = $row['roll_number'];
                $studentFirstName = $row['student_first_name'];
                $studentHasImage = $row['student_has_image'];
                $studentImageLink = $row['student_image_link'];
                if ($rollNumber == $iterator) {
                    /* Do nothing */
                } else {
                    $student->setRollNumberFromStudentId($iterator, $studentId);
                    $student->notifyStudentOfRollNumberChange($studentId, $iterator, $schoolId,
                        $studentFirstName, $studentHasImage,
                        $studentImageLink, $schoolDivId);
                }
                $iterator++;
            }
        } else {
            $queryListOfSchoolDivStudents = "select student_id,school_id,roll_number,student_first_name,student_has_image,student_image_link 
            from prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId 
            order by student_first_name asc, student_last_name asc, student_middle_name asc;";
            $resultListOfSchoolDivStudents = mysqli_query($this->con, $queryListOfSchoolDivStudents);
            $iterator = 1;
            while ($row = mysqli_fetch_array($resultListOfSchoolDivStudents)) {
                $studentId = $row['student_id'];
                $schoolId = $row['school_id'];
                $rollNumber = $row['roll_number'];
                $studentFirstName = $row['student_first_name'];
                $studentHasImage = $row['student_has_image'];
                $studentImageLink = $row['student_image_link'];
                if ($rollNumber == $iterator) {
                    /* Do nothing */
                } else {
                    $student->setRollNumberFromStudentId($iterator, $studentId);
                    $student->notifyStudentOfRollNumberChange($studentId, $iterator, $schoolId,
                        $studentFirstName, $studentHasImage,
                        $studentImageLink, $schoolDivId);
                }
                $iterator++;
            }
        }
    }

    private function notifyStudentOfRollNumberChange($studentId, $iterator, $schoolId,
                                                     $studentFirstName, $studentHasImage,
                                                     $studentImageLink, $schoolDivId)
    {
        $division = new division();
        $user = new user();
        $school = new school();

        $typeId = "roll_number_changes";

        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $contentTitle = "You roll number in the division " . $schoolDivName . " has been changed, It is now " . $iterator . " - Roll number changed";
        $contentText = "";

        $contentTitleA = $studentFirstName . "'s roll number in the division " . $schoolDivName . " has been changed, It is now " . $iterator . " - Roll number changed";

        $notificationHasImage = 0;
        $notificationImageLink = "";

        $userIsPrime = true;
        if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        if ($studentHasImage > 0) {
            $hasLargeIconA = true;
            $largeIconLinkA = $studentImageLink;
        } else {
            $hasLargeIconA = false;
            $largeIconLinkA = "";
        }

        $sendSms = false;
        $smsText = "";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $isDeleted = 0;
        $appActivated = 1;
        $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
        where is_deleted = $isDeleted and student_id = $studentId
        and student_activate_app = $appActivated order by date_created;";
        $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
        while ($row = mysqli_fetch_array($resultListOfStudents)) {
            $studentId = $row['student_id'];
            $studentUserPrimeId = $row['prime_id'];
            $studentUserSubAccountType = $row['user_sub_account_type'];
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType,
                $contentTitleA, $hasLargeIconA, $largeIconLinkA);
        }
    }


    private function sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                                           $smsText, $contentTitle, $contentText,
                                                           $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                           $notificationImageLink, $userId, $userIsPrime,
                                                           $userPrimeId, $userAccountId, $userSubAccountType,
                                                           $contentTitleA, $hasLargeIconA, $largeIconLinkA)
    {
        try {
            $user = new user();
            $guardian = new guardian();
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Sc";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "school";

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
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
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
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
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
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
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
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);

                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitleA, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIconA, $largeIconLinkA, $lines,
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

    public function examsAndResultsStudent($schoolId, $userAccountId)
    {
        try {
            $subject = new subject();
            $exam = new exam();
            $user = new user();
            $results = new results();
            $classTeacher = new classTeacher();
            $teacher = new teacher();
            $student = new student();
            $timeRightNow = getServerTimeComplete();

            $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
            $isDeleted = 0;
            $isConducted = 0;

            $responseListOfUpComingSchoolMainExams = array();
            $responseListOfUpComingSchoolExams = array();

            $responseListOfRecentMainExamResults = array();
            $responseListOfRecentExamResults = array();

            /* Upcoming School Main Exams */
            $queryListOfUpComingSchoolMainExams = "select exam_main_id, max_score, passing_score, title, description,
            exam_start_date, exam_end_date, exam_main_abb, exam_main_has_image, exam_main_image_link, one_day_notification_sent
            from exam_main where school_id = $schoolId and is_deleted = $isDeleted
            and conducted = $isConducted and school_div_id = $schoolDivId order by exam_start_date asc;";

            $resultListOfUpComingSchoolMainExams = mysqli_query($this->con, $queryListOfUpComingSchoolMainExams);

            while ($row = mysqli_fetch_array($resultListOfUpComingSchoolMainExams)) {
                $examMainId = $row['exam_main_id'];
                $numberOfExams = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);
                if ($numberOfExams > 0) {
                    $examMaxScore = $row['max_score'];
                    $examPassingScore = $row['passing_score'];
                    $examTitle = $row['title'];
                    $examDescription = $row['description'];
                    $examStartDate = $row['exam_start_date'];
                    $examEndDate = $row['exam_end_date'];
                    $examMainAbb = $row['exam_main_abb'];
                    $examMainHasImage = $row['exam_main_has_image'];
                    $examMainImageLink = $row['exam_main_image_link'];
                    $examOneDayNotificationSent = $row['one_day_notification_sent'];
                    $numberOfExams = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);

                    $timeFirst = strtotime($timeRightNow);
                    $timeSecond = strtotime($examStartDate);
                    $differenceInSeconds = $timeSecond - $timeFirst;
                    $differenceInMilliSeconds = $differenceInSeconds * 1000;

                    $timeThird = strtotime($examEndDate);

                    if ($timeFirst >= $timeSecond && $timeFirst <= $timeThird) {
                        $examState = 1;  /* Live */
                        $numberOfExamsLeft = $exam->getNumberOfExamsLeftInMainExamFromExamMainId($examMainId);
                        $differenceInMilliSeconds = 0;
                        $examInTime = getTimeAgo($examStartDate);
                    } else {
                        $examState = 0;  /* Upcoming */
                        $numberOfExamsLeft = $numberOfExams;
                        $examInTime = getInTime($examStartDate);
                    }

                    if ($examOneDayNotificationSent > 0) {
                        $daysLeft = 0;
                    } else {
                        $date1 = $examStartDate;
                        $date2 = $timeRightNow;

                        $d1 = new DateTime($date1);
                        $d2 = new DateTime($date2);

                        $diff = $d2->diff($d1);
                        $daysLeft = $diff->days;
                    }

                    $nextMainExamExamId = $exam->getNextMainExamExamIdFromExamMainId($examMainId);
                    $nextExamTitle = $exam->getTitleFromExamId($nextMainExamExamId);
                    $nextExamDate = $exam->getExamStartTimeFromExamId($nextMainExamExamId);

                    array_push($responseListOfUpComingSchoolMainExams, array(
                        '1' => $examMainId,
                        '2' => $examState,

                        '3' => $examMaxScore,
                        '4' => $examPassingScore,

                        '5' => $examTitle,
                        '6' => $examDescription,

                        '7' => $daysLeft,
                        '8' => $examStartDate,
                        '9' => $examEndDate,

                        'a' => $examMainAbb,
                        'b' => $examMainHasImage,
                        'c' => $examMainImageLink,

                        'd' => $differenceInMilliSeconds,

                        'e' => $numberOfExams,
                        'f' => $numberOfExamsLeft,
                        'g' => $nextExamDate,
                        'h' => $nextExamTitle,
                        'i' => $examInTime
                    ));
                }
            }

            /* Upcoming School Exams */
            $queryListOfUpComingSchoolExams = "select exam_id, subject_id, exam_type, max_score, passing_score,
            exam_start_time, exam_end_time, days_left, title, description, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type, is_exam_main
            from exam where school_id = $schoolId and is_deleted = $isDeleted
            and exam_conducted = $isConducted and school_div_id = $schoolDivId order by exam_start_time asc;";

            $resultListOfUpComingSchoolExams = mysqli_query($this->con, $queryListOfUpComingSchoolExams);

            while ($row = mysqli_fetch_array($resultListOfUpComingSchoolExams)) {
                $examId = $row['exam_id'];
                $subjectId = $row['subject_id'];
                $examType = $row['exam_type'];
                $examMaxScore = $row['max_score'];
                $examPassingScore = $row['passing_score'];
                $examStartTime = $row['exam_start_time'];
                $examEndTime = $row['exam_end_time'];
                $examDaysLeft = $row['days_left'];
                $examTitle = $row['title'];
                $examDescription = $row['description'];
                $examCreatedByUserPrimeId = $row['created_by_user_prime_id'];
                $examCreatedByUserAccountId = $row['created_by_user_account_id'];
                $examCreatedByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $examIsMainExam = $row['is_exam_main'];

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                if (strcasecmp($examType, 'school') == 0) {
                    $examExamMainId = $exam->getExamMainIdFromExamId($examId);
                    $examExamMainTitle = $exam->getTitleFromExamMainId($examExamMainId);
                    $createdBy = "School";
                } else {
                    $examExamMainTitle = "";
                    $examTeacherName = $user->getOfficialUserName($examCreatedByUserPrimeId, $examCreatedByUserAccountId, $examCreatedByUserSubAccountType);
                    $createdBy = $examTeacherName;
                }

                $paperSet = 1; // since this is school created exam .. for practice exam check

                $timeFirst = strtotime($timeRightNow);
                $timeSecond = strtotime($examStartTime);
                $differenceInSeconds = $timeSecond - $timeFirst;
                $differenceInMilliSeconds = $differenceInSeconds * 1000;

                $timeThird = strtotime($examEndTime);

                if ($timeFirst >= $timeSecond && $timeFirst <= $timeThird) {
                    $examState = 1;  /* Live */
                    $examInTime = getTimeAgo($examStartTime);
                    $differenceInMilliSeconds = 0;
                } else {
                    $examState = 0;  /* Upcoming */
                    $examInTime = getInTime($examStartTime);
                }

                $examStartDate = new DateTime($examStartTime);
                $examStartDate = $examStartDate->format('jS F l');

                $examFrom = new DateTime($examStartTime);
                $examFrom = $examFrom->format('g:i a');

                $examTo = new DateTime($examEndTime);
                $examTo = $examTo->format('g:i a');

                $time1 = strtotime($examStartTime);
                $time2 = strtotime($examEndTime);

                $duration = $time2 - $time1;
                if ($duration > 3600) {
                    $temp = round($duration / 3600);
                    $hour = floor($temp);
                    $minutes = $temp - $hour;

                    if ($hour > 1) {
                        if ($minutes > 0) {
                            $duration = $hour . " hours and " . $minutes . " mins";
                        } else {
                            $duration = $hour . " hours";
                        }
                    } else {
                        if ($minutes > 0) {
                            $duration = $hour . " hour and " . $minutes . " mins";
                        } else {
                            $duration = $hour . " hour";
                        }
                    }
                } else {
                    $duration = $duration . " mins";
                }

                $numberOfStudents = $exam->getNumberOfStudentsFromExamId($examId);

                array_push($responseListOfUpComingSchoolExams, array(
                    '1' => $examId,
                    '2' => $examTitle,
                    '3' => $numberOfStudents,
                    '4' => $examState,
                    '5' => $examIsMainExam,
                    '6' => $examExamMainTitle,

                    '7' => $subjectTitle,
                    '8' => $subjectAbb,
                    '9' => $subjectHasImage,
                    'a' => $subjectImageLink,

                    'b' => $examPassingScore,
                    'c' => $examMaxScore,

                    'd' => $examFrom,
                    'e' => $examTo,
                    'f' => $examStartDate,
                    'g' => $examDaysLeft,
                    'h' => $paperSet,
                    'i' => $createdBy,
                    'j' => $duration,
                    'k' => $examDescription,
                    'l' => $differenceInMilliSeconds
                ));
            }

            /* Recent Main Exam Results */
            $isDeleted = 0;
            $resultUploaded = 1;
            $queryListOfRecentMainExamResults = "SELECT exam_main_result_id, class_teacher_id, teachers_comment_title, rank,
            overall, teacher_has_commented, date_modified FROM exam_main_results where results_uploaded = $resultUploaded and
            school_id = $schoolId and student_id = $userAccountId and is_deleted = $isDeleted order by date_modified asc;";

            $resultListOfRecentMainExamResults = mysqli_query($this->con, $queryListOfRecentMainExamResults);
            while ($row = mysqli_fetch_array($resultListOfRecentMainExamResults)) {
                $examMainResultId = $row['exam_main_result_id'];
                $classTeacherId = $row['class_teacher_id'];
                $teacherCommentTitle = $row['teachers_comment_title'];
                $rank = $row['rank'];
                $overall = $row['overall'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $dateModified = $row['date_modified'];

                $examMainId = $results->getExamMainIdFromExamMainResultId($examMainResultId);
                $examTitle = $exam->getTitleFromExamMainId($examMainId);
                $examStartTime = $exam->getExamStartDateFromExamMainId($examMainId);


                $dateModified = new DateTime($dateModified);
                $dateModified = $dateModified->format('jS F l');

                $examConductedOn = new DateTime($examStartTime);
                $examConductedOn = $examConductedOn->format('jS F l');

                $examMainPassingMarks = $exam->getPassingScoreFromExamMainId($examMainId);
                $examMainMaxMarks = $exam->getMaxScoreFromExamMainId($examMainId);

                $numberOfStudents = $exam->getNumberOfStudentsFromExamMainId($examMainId);
                $numberOfExams = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);

                if ($teacherHasCommented > 0) {
                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                } else {
                    $teacherName = "";
                }

                $examMainResultsUploaded = $exam->getExamResultsUploadedFromExamMainId($examMainId);
                if ($examMainResultsUploaded > 0) {
                    $allPapersChecked = "Yes";
                } else {
                    $allPapersChecked = "No";
                }

                array_push($responseListOfRecentMainExamResults, array(
                    '1' => $examMainResultId,
                    '2' => $examTitle,

                    '4' => $overall,

                    '6' => $rank,
                    '7' => $examMainPassingMarks,
                    '8' => $examMainMaxMarks,

                    'a' => $examConductedOn,
                    'b' => $dateModified,
                    'c' => $numberOfStudents,
                    'd' => $allPapersChecked,
                    'e' => $numberOfExams,

                    'g' => $teacherHasCommented,
                    'h' => $teacherCommentTitle,
                    'i' => $teacherName
                ));
            }

            /* Recent Exam Results */
            $isDeleted = 0;
            $resultUploaded = 1;
            $queryListOfRecentExamResults = "SELECT exam_result_id, subject_id, rank, obtained_score, 
            teacher_id, date_modified, teacher_comment_title, teacher_has_commented FROM exam_results where result_uploaded = $resultUploaded and
            school_id = $schoolId and student_id = $userAccountId and is_deleted = $isDeleted order by date_modified asc;";

            $resultListOfRecentExamResults = mysqli_query($this->con, $queryListOfRecentExamResults);

            while ($row = mysqli_fetch_array($resultListOfRecentExamResults)) {
                $examResultId = $row['exam_result_id'];
                $subjectId = $row['subject_id'];
                $rank = $row['rank'];
                $obtainedScore = $row['obtained_score'];
                $teacherId = $row['teacher_id'];
                $dateModified = $row['date_modified'];
                $teacherCommentTitle = $row['teacher_comment_title'];
                $teacherHasCommented = $row['teacher_has_commented'];

                $dateModified = new DateTime($dateModified);
                $dateModified = $dateModified->format('jS F l');

                $examId = $results->getExamIdFromExamResultId($examResultId);
                $examPassingMarks = $exam->getPassingScoreFromExamId($examId);
                $examMaxMarks = $exam->getMaxScoreFromExamId($examId);
                $examTitle = $exam->getTitleFromExamId($examId);
                $isExamMain = $exam->getIsExamMainFromExamId($examId);
                if ($isExamMain > 0) {
                    $examMainId = $exam->getExamMainIdFromExamId($examId);
                    $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                } else {
                    $examMainTitle = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);
                $examStartTime = new DateTime($examStartTime);
                $examStartTime = $examStartTime->modify("d-m-Y H:i");

                $examConductedOn = new DateTime($examStartTime);
                $examConductedOn = $examConductedOn->format('jS F l');

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $numberOfStudents = $exam->getNumberOfStudentsFromExamId($examId);

                if ($teacherHasCommented > 0) {
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                } else {
                    $teacherName = "";
                }

                $examMainResultsUploaded = $exam->getExamResultsUploadedFromExamId($examId);
                if ($examMainResultsUploaded > 0) {
                    $allPapersChecked = "Yes";
                } else {
                    $allPapersChecked = "No";
                }

                array_push($responseListOfRecentExamResults, array(
                    '1' => $examResultId,
                    '2' => $examTitle,
                    '3' => $isExamMain,
                    '4' => $obtainedScore,
                    '5' => $examMainTitle,
                    '6' => $rank,
                    '7' => $examPassingMarks,
                    '8' => $examMaxMarks,

                    'a' => $examConductedOn,
                    'b' => $dateModified,
                    'c' => $numberOfStudents,
                    'd' => $allPapersChecked,
                    'e' => 0,
                    'f' => $subjectName,
                    'g' => $teacherHasCommented,
                    'h' => $teacherCommentTitle,
                    'i' => $teacherName
                ));
            }

            if (isset($responseListOfUpComingSchoolMainExams) &&
                isset($responseListOfUpComingSchoolExams) &&
                isset($responseListOfRecentMainExamResults) &&
                isset($responseListOfRecentExamResults)
            ) {
                $json = array('1' => $responseListOfUpComingSchoolMainExams,
                    '2' => $responseListOfUpComingSchoolExams,
                    '3' => $responseListOfRecentMainExamResults,
                    '4' => $responseListOfRecentExamResults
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

    public function selectSchoolStudent($schoolId)
    {
        try {
            $users = new user();
            $attendance = new attendance();

            $isDeleted = 0;
            $queryListOfStudents = "SELECT student_id,student_has_image,student_image_link, student_abb, 
            student_first_name, student_last_name, user_sub_account_type,prime_id FROM prime_students 
            where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfStudents = array();

            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                $studentUserPrimeId = $row['prime_id'];
                $studentHasImage = $row['student_has_image'];
                $studentImageLink = $row['student_image_link'];
                $studentAbb = $row['student_abb'];
                $studentFirstName = $row['student_first_name'];
                $studentLastName = $row['student_last_name'];
                $studentUserSubAccountType = $row['user_sub_account_type'];
                $studentName = $studentFirstName . " " . $studentLastName;
                $studentAttendance = $attendance->studentDailyAttendanceForToday($studentId, $schoolId);
                $studentDescription = "";
                $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);
                if ($users->isUserOnline($studentUserId)) {
                    $studentUserIsOnline = 1;
                } else {
                    $studentUserIsOnline = 0;
                }

                array_push($responseListOfStudents, array(
                    '1' => $studentId,
                    '2' => $studentName,
                    '3' => $studentDescription,
                    '4' => $studentHasImage,
                    '5' => $studentImageLink,
                    '6' => $studentAbb,
                    '7' => $studentUserSubAccountType,
                    '8' => $studentUserIsOnline,
                    '9' => $studentAttendance
                ));
            }

            if (isset($responseListOfStudents)) {
                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolDivisionStudent($schoolId, $selectId)
    {
        try {
            $users = new user();
            $attendance = new attendance();

            $isDeleted = 0;
            $queryListOfStudents = "SELECT student_id,student_has_image,student_image_link, student_abb, 
            student_first_name, student_last_name, user_sub_account_type,prime_id FROM prime_students 
            where is_deleted = $isDeleted and school_div_id = $selectId and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfStudents = array();

            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                $studentUserPrimeId = $row['prime_id'];
                $studentHasImage = $row['student_has_image'];
                $studentImageLink = $row['student_image_link'];
                $studentAbb = $row['student_abb'];
                $studentFirstName = $row['student_first_name'];
                $studentLastName = $row['student_last_name'];
                $studentUserSubAccountType = $row['user_sub_account_type'];
                $studentName = $studentFirstName . " " . $studentLastName;
                $studentAttendance = $attendance->studentDailyAttendanceForToday($studentId, $schoolId);
                $studentDescription = "";
                $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);
                if ($users->isUserOnline($studentUserId)) {
                    $studentUserIsOnline = 1;
                } else {
                    $studentUserIsOnline = 0;
                }

                array_push($responseListOfStudents, array(
                    '1' => $studentId,
                    '2' => $studentName,
                    '3' => $studentDescription,
                    '4' => $studentHasImage,
                    '5' => $studentImageLink,
                    '6' => $studentAbb,
                    '7' => $studentUserSubAccountType,
                    '8' => $studentUserIsOnline,
                    '9' => $studentAttendance
                ));
            }

            if (isset($responseListOfStudents)) {
                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectTeacherDivisionStudent($schoolId, $userAccountId, $selectId)
    {
        try {
            $subject = new subject();
            $users = new user();
            $attendance = new attendance();

            $isDeleted = 0;
            $responseListOfStudents = array();

            $queryListOfTeacherDivisionSubjects = "SELECT subject_id FROM school_div_teachers 
            where is_deleted = $isDeleted and school_div_id = $selectId and teacher_id = $userAccountId 
            and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfTeacherDivisionSubjects = mysqli_query($this->con, $queryListOfTeacherDivisionSubjects);
            while ($row = mysqli_fetch_array($resultListOfTeacherDivisionSubjects)) {
                $subjectId = $row['subject_id'];
                $queryListOfStudents = "SELECT student_id,student_has_image,student_image_link, student_abb, 
                student_first_name, student_last_name, user_sub_account_type,prime_id FROM prime_students 
                where is_deleted = $isDeleted and school_div_id = $selectId and school_id = $schoolId
                ORDER BY date_created DESC;";
                $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                while ($row = mysqli_fetch_array($resultListOfStudents)) {
                    $studentId = $row['student_id'];
                    if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                        $studentUserPrimeId = $row['prime_id'];
                        $studentHasImage = $row['student_has_image'];
                        $studentImageLink = $row['student_image_link'];
                        $studentAbb = $row['student_abb'];
                        $studentFirstName = $row['student_first_name'];
                        $studentLastName = $row['student_last_name'];
                        $studentUserSubAccountType = $row['user_sub_account_type'];
                        $studentName = $studentFirstName . " " . $studentLastName;
                        $studentAttendance = $attendance->studentDailyAttendanceForToday($studentId, $schoolId);
                        $studentDescription = "";
                        $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);
                        if ($users->isUserOnline($studentUserId)) {
                            $studentUserIsOnline = 1;
                        } else {
                            $studentUserIsOnline = 0;
                        }

                        array_push($responseListOfStudents, array(
                            '1' => $studentId,
                            '2' => $studentName,
                            '3' => $studentDescription,
                            '4' => $studentHasImage,
                            '5' => $studentImageLink,
                            '6' => $studentAbb,
                            '7' => $studentUserSubAccountType,
                            '8' => $studentUserIsOnline,
                            '9' => $studentAttendance
                        ));
                    }
                }
            }

            if (isset($responseListOfStudents)) {
                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolTeacherStudents($isDeleted, $userAccountId)
    {
        try {
            $responseListOfPrimeStudents = array();
            $responseListOfPrimeStudentsHeaders = array();

            $division = new division();
            $classes = new classes();
            $general = new general();
            $student = new student();

            $queryListOfPrimeStudentsHeaders = "SELECT DISTINCT school_div_id FROM school_div_teachers where is_deleted = $isDeleted 
                and teacher_id = $userAccountId;";
            $resultListOfPrimeStudentsHeaders = mysqli_query($this->con, $queryListOfPrimeStudentsHeaders);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentsHeaders)) {
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                array_push($responseListOfPrimeStudentsHeaders, array(
                    '1' => $divisionName
                ));

                $queryListOfPrimeStudents = "SELECT student_id, roll_number, school_class_id,  user_sub_account_type,
                student_abb, student_has_image, student_image_link, student_phone_number FROM prime_students 
                where is_deleted = $isDeleted and school_div_id = $schoolDivId ORDER BY roll_number ASC ;";
                $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                    $studentId = $row['student_id'];
                    $rollNumber = $row['roll_number'];
                    $schoolClassId = $row['school_class_id'];
                    $userSubAccountType = $row['user_sub_account_type'];
                    $studentAbb = $row['student_abb'];
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];
                    $studentPhoneNumber = $row['student_phone_number'];

                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $studentHeaderType = $divisionName;

                    array_push($responseListOfPrimeStudents, array(
                        '1' => $studentId,
                        '2' => $studentHeaderType,
                        '3' => $studentName,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentAbb,
                        '7' => $rollNumber,
                        '8' => $userSubAccountType,
                        '9' => $studentPhoneNumber,
                        'a' => $schoolClassName,
                        'b' => $divisionName,
                        'c' => $divisionAbb
                    ));
                }
            }

            $key = '1';
            $responseListOfPrimeStudentsHeaders = $general->valSortAsc($responseListOfPrimeStudentsHeaders, $key);

            if (isset($responseListOfPrimeStudents) && (isset($responseListOfPrimeStudentsHeaders))
            ) {
                $json = array('students' => $responseListOfPrimeStudents,
                    'headers' => $responseListOfPrimeStudentsHeaders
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

    public function selectSchoolDivisionMonitorStudent($schoolId, $selectId)
    {
        try {
            $users = new user();
            $attendance = new attendance();
            $division = new division();

            $isDeleted = 0;
            $queryListOfStudents = "SELECT student_id,student_has_image,student_image_link, student_abb, 
            student_first_name, student_last_name, user_sub_account_type,prime_id FROM prime_students 
            where is_deleted = $isDeleted and school_div_id = $selectId and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfStudents = array();

            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                if ($division->checkIfStudentIsDivisionMonitorFromStudentId($selectId, $studentId)) {
                    /*Do nothing*/
                } else {
                    $studentUserPrimeId = $row['prime_id'];
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];
                    $studentAbb = $row['student_abb'];
                    $studentFirstName = $row['student_first_name'];
                    $studentLastName = $row['student_last_name'];
                    $studentUserSubAccountType = $row['user_sub_account_type'];
                    $studentName = $studentFirstName . " " . $studentLastName;
                    $studentAttendance = $attendance->studentDailyAttendanceForToday($studentId, $schoolId);
                    $studentDescription = "";
                    $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);
                    if ($users->isUserOnline($studentUserId)) {
                        $studentUserIsOnline = 1;
                    } else {
                        $studentUserIsOnline = 0;
                    }

                    array_push($responseListOfStudents, array(
                        '1' => $studentId,
                        '2' => $studentName,
                        '3' => $studentDescription,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentAbb,
                        '7' => $studentUserSubAccountType,
                        '8' => $studentUserIsOnline,
                        '9' => $studentAttendance
                    ));
                }
            }

            if (isset($responseListOfStudents)) {
                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function studentWasDeletedRemoveTraces($studentId)
    {
        try {
            $news = new news();
            $news->removeStudentAllNewsAuthoriser($studentId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolBusStudent($schoolId, $selectId)
    {
        try {
            $users = new user();
            $attendance = new attendance();
            $schoolBus = new schoolBus();

            $isDeleted = 0;
            $queryListOfStudents = "SELECT student_id,student_has_image,student_image_link, student_abb, 
            student_first_name, student_last_name, user_sub_account_type,prime_id,student_local_address FROM prime_students 
            where is_deleted = $isDeleted and school_div_id = $selectId and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfStudents = array();

            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                $studentId = $row['student_id'];
                if ($schoolBus->checkIfStudentExitsNonDeletedInSchoolBusFromSchoolBusIdAndStudentId($selectId, $studentId)) {
                    /*Do nothing*/
                } else {
                    $studentUserPrimeId = $row['prime_id'];
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];
                    $studentAbb = $row['student_abb'];
                    $studentFirstName = $row['student_first_name'];
                    $studentLastName = $row['student_last_name'];
                    $studentUserSubAccountType = $row['user_sub_account_type'];
                    $studentLocalAddress = $row['student_local_address'];

                    $studentName = $studentFirstName . " " . $studentLastName;
                    $studentAttendance = $attendance->studentDailyAttendanceForToday($studentId, $schoolId);
                    $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);
                    if ($users->isUserOnline($studentUserId)) {
                        $studentUserIsOnline = 1;
                    } else {
                        $studentUserIsOnline = 0;
                    }

                    array_push($responseListOfStudents, array(
                        '1' => $studentId,
                        '2' => $studentName,
                        '3' => $studentLocalAddress,
                        '4' => $studentHasImage,
                        '5' => $studentImageLink,
                        '6' => $studentAbb,
                        '7' => $studentUserSubAccountType,
                        '8' => $studentUserIsOnline,
                        '9' => $studentAttendance
                    ));
                }
            }

            if (isset($responseListOfStudents)) {
                return $responseListOfStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function myParents($studentId)
    {
        try {
            $user = new user();

            $isDeleted = 0;
            $responseListOfPrimeGuardians = array();
            $queryListOfPrimeGuardians = "SELECT guardian_id, user_sub_account_type, guardian_phone_number, guardian_abb, 
            guardian_has_image, guardian_image_link, prime_id, guardian_first_name, guardian_last_name, guardian_app_activate
            FROM prime_guardians where student_id = $studentId and is_deleted = $isDeleted
            ORDER BY guardian_first_name ASC;";
            $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                $guardianId = $row['guardian_id'];
                $guardianUserSubAccountType = $row['user_sub_account_type'];
                $guardianPhoneNumber = $row['guardian_phone_number'];
                $guardianAbb = $row['guardian_abb'];
                $guardianHasImage = $row['guardian_has_image'];
                $guardianImageLink = $row['guardian_image_link'];
                $guardianUserPrimeId = $row['prime_id'];
                $guardianFirstName = $row['guardian_first_name'];
                $guardianLasName = $row['guardian_last_name'];
                $appActivated = $row['guardian_app_activate'];

                $guardianName = $guardianFirstName . " " . $guardianLasName;

                $guardianUserId = $user->getUserIdFromPrimeId($guardianUserPrimeId);
                $guardianEmail = $user->getEmailIdFromUserId($guardianUserId);

                array_push($responseListOfPrimeGuardians, array(
                    '1' => $guardianId,
                    '2' => $guardianUserPrimeId,

                    '3' => $guardianName,
                    '4' => $guardianHasImage,
                    '5' => $guardianImageLink,
                    '6' => $guardianAbb,

                    '7' => $appActivated,
                    '8' => $guardianUserSubAccountType,
                    '9' => $guardianPhoneNumber,
                    'a' => $guardianEmail
                ));
            }

            if (isset($responseListOfPrimeGuardians)) {
                return $responseListOfPrimeGuardians;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function promoteStudentToExStudent($studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType,
                                              $studentUserUserId, $userIsPrime)
    {
        try {
            $student = new student();
            $user = new user();
            if ($student->setIsDeletedFromStudentId(1, $studentUserAccountId)) {
                $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($studentUserPrimeId);

                /*Remove Guardian accounts*/
                $isDeleted = 0;
                $queryListOfPrimeGuardians = "SELECT guardian_id, user_sub_account_type, guardian_phone_number, guardian_abb, 
                guardian_has_image, guardian_image_link, prime_id, guardian_first_name, guardian_last_name, guardian_app_activate
                FROM prime_guardians where student_id = $studentUserAccountId and is_deleted = $isDeleted
                ORDER BY guardian_first_name ASC;";
                $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
                while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                    $guardianId = $row['guardian_id'];
                    $guardianUserSubAccountType = $row['user_sub_account_type'];
                    $guardianUserPrimeId = $row['prime_id'];
                    $appActivated = $row['guardian_app_activate'];


                }

                /*Remove Respective chats accounts*/

                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsJuniorFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_junior FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($isJunior);
                $stmt->fetch();
                $stmt->close();
                return $isJunior;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyTeachers($schoolDivId)
    {
        try {
            $isDeleted = 0;
            $teacher = new teacher();
            $user = new user();

            $responseListOfMyTeachers = array();
            $queryListOfMyTeachers = "SELECT DISTINCT teacher_id FROM school_div_teachers 
            where school_div_id = $schoolDivId and is_deleted = $isDeleted
                ORDER BY date_modified ASC;";
            $resultListOfMyTeachers = mysqli_query($this->con, $queryListOfMyTeachers);
            while ($row = mysqli_fetch_array($resultListOfMyTeachers)) {
                $teacherId = $row['teacher_id'];
                if($teacher->getIsDeletedFromTeacherId($teacherId) > 0){
                    /*Do nothing*/
                }else{
                    $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    } else {
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherImageLink = $user->getPrimeUserSquarePic($teacherUserPrimeId);
                        if (is_bool($teacherImageLink)) {
                            $teacherImageLink = "";
                        }
                    }

                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherSkypeId = $teacher->getSkypeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    array_push($responseListOfMyTeachers, array(
                        '1' => $teacherName,
                        '2' => $teacherSkypeId,
                        '3' => $teacherImageLink,
                        '4' => $teacherUserSubAccountType
                    ));
                }
            }

            if (isset($responseListOfMyTeachers)) {
                return $responseListOfMyTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyStudents($schoolDivId,$userAccountId)
    {
        try {
            $isDeleted = 0;
            $user = new user();

            $responseListOfMyStudents = array();
            $queryListOfMyStudents = "SELECT student_has_image, student_image_link, user_sub_account_type,
                skype_id, student_first_name, student_last_name, prime_id, student_id 
                FROM prime_students where school_div_id = $schoolDivId 
                and is_deleted = $isDeleted ORDER BY date_modified ASC;";
            $resultListOfMyStudents = mysqli_query($this->con, $queryListOfMyStudents);
            while ($row = mysqli_fetch_array($resultListOfMyStudents)) {
                $studentId = $row['student_id'];
                if($studentId == $userAccountId){
                    /*Do nothing*/
                }else{
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];
                    $studentUserSubAccountType = $row['user_sub_account_type'];
                    $studentSkypeId = $row['skype_id'];
                    $studentFirstName = $row['student_first_name'];
                    $studentLastName = $row['student_last_name'];
                    $studentUserPrimeId = $row['prime_id'];

                    $studentName = $studentFirstName . " " . $studentLastName;

                    if ($studentHasImage > 0) {
                        /*Do nothing*/
                    } else {
                        $studentImageLink = $user->getPrimeUserSquarePic($studentUserPrimeId);
                        if (is_bool($studentImageLink)) {
                            $studentImageLink = "";
                        }
                    }

                    array_push($responseListOfMyStudents, array(
                        '1' => $studentName,
                        '2' => $studentSkypeId,
                        '3' => $studentImageLink,
                        '4' => $studentUserSubAccountType
                    ));
                }
            }

            if (isset($responseListOfMyStudents)) {
                return $responseListOfMyStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSkypeIdFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT skype_id FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($skypeId);
                $stmt->fetch();
                $stmt->close();
                return $skypeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGoalsSetFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT goals_set FROM prime_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($goalsSet);
                $stmt->fetch();
                $stmt->close();
                return $goalsSet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setStudentEmailAddressFromStudentId($studentEmailAddress, $studentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_students SET student_email_address = ?, 
            date_modified = ? WHERE student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $studentEmailAddress, $dateModified, $studentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentDocuments($isDeleted, $studentId)
    {
        try {
            $responseListOfStudentDocuments = array();
            $queryListOfStudentDocuments = "SELECT student_document_id, has_image, image_link,
            has_text, text, is_deleted, date_created, has_document, document_link FROM student_documents 
            where student_id = $studentId and is_deleted = $isDeleted;";
            $resultListOfStudentDocuments = mysqli_query($this->con, $queryListOfStudentDocuments);
            while ($row = mysqli_fetch_array($resultListOfStudentDocuments)) {
                $studentDocumentId = $row['student_document_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $hasText = $row['has_text'];
                $text = $row['text'];
                $hasDocument = $row['has_document'];
                $documentLink = $row['document_link'];
                $isDeleted = $row['is_deleted'];
                $dateCreated = $row['date_created'];
                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfStudentDocuments, array(
                    '1' => $studentDocumentId,
                    '2' => $hasImage,
                    '3' => $imageLink,
                    '4' => $hasText,
                    '5' => $text,
                    '6' => $isDeleted,
                    '7' => $dateCreatedTag,
                    '8' => $hasDocument,
                    '9' => $documentLink,
                ));
            }

            if (isset($responseListOfStudentDocuments)) {
                return $responseListOfStudentDocuments;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createStudentDocument($studentId, $hasText, $text, $hasImage,
                                          $imageLink, $hasDocument, $documentLink)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO student_documents (student_id, has_text, text,
            has_image,image_link,is_deleted,date_created,date_modified, has_document, document_link) 
            VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iisisissis", $studentId, $hasText, $text, $hasImage, $imageLink,
                $isDeleted, $dateCreated, $dateCreated, $hasDocument, $documentLink);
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

    public function updateStudentDocument($studentDocumentId, $hasText, $text, $hasImage,
                                          $imageLink, $isDeleted, $hasDocument, $documentLink)
    {
        try {
            $stmt = $this->con->prepare("UPDATE student_documents SET has_text = ?, text = ?, has_image = ?,
            image_link = ?, is_deleted = ?,date_modified = ?, has_document = ?, document_link = ? 
            WHERE student_documents.student_document_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isisisisi", $hasText, $text, $hasImage, $imageLink, $isDeleted,
                $dateModified,  $hasDocument, $documentLink, $studentDocumentId);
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

