<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class teacher
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'division.php';
        require_once 'subscription.php';
        require_once 'holiday.php';
        require_once 'school.php';
        require_once 'contacts.php';
        require_once 'achievement.php';
        require_once 'user.php';
        require_once 'employees.php';
        require_once 'medicalEmergency.php';
        require_once 'classTeacher.php';
        require_once 'chat.php';
        require_once 'subject.php';
        require_once 'notifications.php';
        require_once 'guardian.php';
        require_once 'classes.php';
        require_once 'timetable.php';
        require_once 'exam.php';
        require_once 'attendance.php';
        require_once 'settings.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getTeacherProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id, user_sub_account_type, employee_id, school_id, 
            teacher_job_title,teacher_receive_sms_notification,is_class_teacher,teacher_first_name,teacher_middle_name,
            teacher_last_name,teacher_abb,teacher_phone_number,teacher_email_address,teacher_has_image,teacher_image_link,
            contacts_set,can_upload_videos FROM prime_teachers WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherId, $userSubAccountType, $employeeId, $schoolId, $teacherJobTitle, $teacherReceiveSmsNotification, $isClassTeacher,
                    $teacherFirstName, $teacherMiddleName, $teacherLastName, $teacherAbb, $teacherPhoneNumber, $teacherEmailAddress, $teacherHasImage, $teacherImageLink,
                    $contactsSet, $canUploadVideos);
                $stmt->fetch();
                $user = array();

                $division = new division();
                $teacher = new teacher();
                $achievement = new achievement();
                $subscription = new subscription();
                $holiday = new holiday();
                $classTeacher = new classTeacher();
                $contacts = new contacts();
                $employees = new employees();

                $todayDate = getTodayDate();

                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                $trackEmployeeLocationDuringWorkingHours = $subscription->getTrackEmployeeLocationDuringWorkingHoursFromSubscriptionClientId($subscriptionClientId);
                $userHasHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $teacherId, $userSubAccountType);

                $user["track_location"] = false;

                if($trackEmployeeLocationDuringWorkingHours > 0){
                    if($userHasHoliday){
                        /*Do nothing*/
                    }else{
                        $timeRightNow = getServerTimeComplete();
                        $timeRightNow = strtotime($timeRightNow);

                        $startTime = $employees->getShiftStartTimeFromEmployeeId($employeeId);
                        $startTime = strtotime($todayDate." ".$startTime);

                        $endTime = $employees->getShiftEndTimeFromEmployeeId($employeeId);
                        $endTime = strtotime($todayDate." ".$endTime);

                        if($startTime <= $timeRightNow && $timeRightNow <= $endTime){
                            $user["track_location"] = true;
                        }else{
                            /*Do nothing*/
                        }
                    }
                }else{
                    /*Do nothing*/
                }

                $currentUserAccountType = $userSubAccountType;
                if ($isClassTeacher > 0) {
                    $temptUserSubAccountType = "TeacherTypeA";
                } else {
                    $temptUserSubAccountType = "TeacherTypeB";
                }

                if (!strcasecmp($currentUserAccountType, $temptUserSubAccountType) == 0) {
                    $userSubAccountType = $temptUserSubAccountType;
                    $teacher->setUserSubAccountTypeFromTeacherId($temptUserSubAccountType, $teacherId);
                } else {
                    /*Do nothing*/
                }

                if ($employees->getAltHasSupervisorFromEmployeeId($employeeId)) {
                    $hasSupervisor = 1;
                } else {
                    $hasSupervisor = 0;
                }

                /*$hasSupervisor = $employees->getHasSupervisorFromEmployeeId($employeeId);*/

                $user["user_prime_id"] = (int) $userPrimeId;
                $user["teacher_id"] = (int) $teacherId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["employee_id"] = (int) $employeeId;
                $user["school_id"] = (int) $schoolId;
                $user["teacher_job_title"] = (string) $teacherJobTitle;
                $user["teacher_receive_sms_notification"] = (int) $teacherReceiveSmsNotification;
                $user["teacher_first_name"] = (string) $teacherFirstName;
                $user["teacher_middle_name"] = (string) $teacherMiddleName;
                $user["teacher_last_name"] = (string) $teacherLastName;
                $user["teacher_abb"] = (string) $teacherAbb;
                $user["teacher_phone_number"] = (string) $teacherPhoneNumber;
                $user["teacher_email_address"] = (string) $teacherEmailAddress;
                $user["teacher_has_image"] = (int) $teacherHasImage;
                $user["teacher_image_link"] = (string) $teacherImageLink;
                $user["is_class_teacher"] = (int) $isClassTeacher;
                if ($isClassTeacher > 0) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($teacherId);
                    $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                    $divName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $user["class_teacher_division_name"] = (string) $divName;
                    $user["class_teacher_id"] = (int) $classTeacherId;
                } else {
                    $user["class_teacher_division_name"] = "";
                    $user["class_teacher_id"] = 0;
                }
                $user["contacts_set"] = (int) $contactsSet;
                $user["has_supervisor"] = (int) $hasSupervisor;
                $user["can_upload_videos"] = (int) $canUploadVideos;

                $contacts->makeTeacherContacts($teacherId, $userPrimeId, $userSubAccountType);
                $achievement->setTeacherAchievementPointsAtLogin($teacherId);

                $settings = new settings();
                $settings->initializeTeacherSettings($teacherId);

                $stmt->close();
                return $user;
            } else {
                $stmt->close();
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualTeacher($teacherId)
    {
        try {
            $user = new user();
            $school = new school();
            $employee = new employees();
            $medicalInformation = new medicalEmergency();

            $responseListOfPrimeTeacher = array();
            $queryListOfPrimeTeacher = "SELECT teacher_id, employee_id, is_class_teacher, school_id, is_deleted, user_sub_account_type, teacher_receive_sms_notification,
            teacher_activate_app, teacher_first_name, teacher_middle_name, teacher_last_name, teacher_abb, teacher_has_image, teacher_image_link,
            teacher_phone_number, teacher_email_address, teacher_local_address, medical_information_is_uploaded, teacher_job_title, teacher_qualification, 
            teacher_bio, teacher_since, is_public, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_modified,can_upload_videos, skype_id FROM prime_teachers where teacher_id = $teacherId limit 1;";
            $resultListOfPrimeTeacher = mysqli_query($this->con, $queryListOfPrimeTeacher);
            while ($row = mysqli_fetch_array($resultListOfPrimeTeacher)) {
                $teacherId = $row['teacher_id'];
                $employeeId = $row['employee_id'];
                $isClassTeacher = $row['is_class_teacher'];
                $schoolId = $row['school_id'];
                $isDeleted = $row['is_deleted'];
                $userSubAccountType = $row['user_sub_account_type'];
                $teacherReceiveSmsNotification = $row['teacher_receive_sms_notification'];
                $teacherActivateApp = $row['teacher_activate_app'];

                $teacherFirstName = $row['teacher_first_name'];
                $teacherMiddleName = $row['teacher_middle_name'];
                $teacherLastName = $row['teacher_last_name'];
                $teacherAbb = $row['teacher_abb'];
                $teacherHasImage = $row['teacher_has_image'];
                $teacherImageLink = $row['teacher_image_link'];
                $teacherPhoneNumber = $row['teacher_phone_number'];
                $teacherEmailAddress = $row['teacher_email_address'];
                $teacherLocalAddress = $row['teacher_local_address'];

                $medicalInformationIsUploaded = $row['medical_information_is_uploaded'];

                $teacherJobTitle = $row['teacher_job_title'];
                $teacherQualification = $row['teacher_qualification'];
                $teacherBio = $row['teacher_bio'];
                $teacherSince = $row['teacher_since'];

                $isPublic = $row['is_public'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $canUploadVideos = $row['can_upload_videos'];
                $skypeId = $row['skype_id'];

                $employeeRegId = $employee->getEmployeeRegIdFromEmployeeId($employeeId);
                $shiftStartTime = $employee->getShiftStartTimeFromEmployeeId($employeeId);
                $shiftEndTime = $employee->getShiftEndTimeFromEmployeeId($employeeId);
                $numberOfWorkingHours = $employee->getNumberOfShiftHoursFromEmployeeId($employeeId);
                $enableAutoAttendance = $employee->getEmployeeAutoAttendanceFromEmployeeId($employeeId);
                $hasHourlyAttendance = $employee->getHasHourlyAttendanceFromEmployeeId($employeeId);
                $hasPerformanceReviews = $employee->getHasPerformanceReviewsFromEmployeeId($employeeId);
                $employeeSex = $employee->getEmployeeSexFromEmployeeId($employeeId);
                $employeeDateOfBirth = $employee->getDateOfBirthFromEmployeeId($employeeId);

                $employeeDateOfBirth = new DateTime($employeeDateOfBirth);
                $employeeDateOfBirth = $employeeDateOfBirth->format('d-m-Y');

                $teacherSince = new DateTime($teacherSince);
                $teacherSince = $teacherSince->format('d-m-Y');

                $hasSupervisor = $employee->getHasSupervisorFromEmployeeId($employeeId);
                if ($hasSupervisor > 0) {
                    $supervisorEmployeeId = $employee->getSupervisorEmployeeIdFromEmployeeId($employeeId);
                    $supervisorEmployeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($supervisorEmployeeId);
                    $supervisorEmployeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($supervisorEmployeeId);
                    $supervisorEmployeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($supervisorEmployeeId);
                    $supervisorEmployeeUserName = $user->getOfficialUserName($supervisorEmployeeUserPrimeId, $supervisorEmployeeUserAccountId, $supervisorEmployeeUserSubAccountType);
                    $supervisorEmployeeUserHasImage = $user->getOfficialUserHasPic($supervisorEmployeeUserPrimeId, $supervisorEmployeeUserAccountId, $supervisorEmployeeUserSubAccountType);
                    $supervisorEmployeeUserImageLink = $user->getOfficialUserPic($supervisorEmployeeUserPrimeId, $supervisorEmployeeUserAccountId, $supervisorEmployeeUserSubAccountType);
                    $supervisorEmployeeUserAbb = $user->getOfficialUserAbb($supervisorEmployeeUserPrimeId, $supervisorEmployeeUserAccountId, $supervisorEmployeeUserSubAccountType);
                } else {
                    $supervisorEmployeeId = 0;
                    $supervisorEmployeeUserName = "";
                    $supervisorEmployeeUserHasImage = 0;
                    $supervisorEmployeeUserImageLink = "";
                    $supervisorEmployeeUserAbb = "";
                    $supervisorEmployeeUserSubAccountType = "";
                }

                if ($isClassTeacher > 0) {
                    $classTeacher = new classTeacher();
                    $division = new division();
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($teacherId);
                    $classTeacherSchoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($classTeacherSchoolDivId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($classTeacherSchoolDivId);
                    $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($classTeacherSchoolDivId);
                    $schoolDivisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($classTeacherSchoolDivId);
                } else {
                    $schoolDivisionName = "";
                    $schoolDivisionAbb = "";
                    $schoolDivisionHasImage = 0;
                    $schoolDivisionImageLink = "";
                }

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                if($medicalInformationIsUploaded > 0){
                    $familyDoctorName = $medicalInformation->getFamilyDoctorNameFromEmployeeId($employeeId);
                    $familyDoctorPhoneNumber = $medicalInformation->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                    $bloodGroup = $medicalInformation->getBloodGroupFromEmployeeId($employeeId);
                    $allergies = $medicalInformation->getAllergiesFromEmployeeId($employeeId);
                    $specialNeeds = $medicalInformation->getSpecialNeedsFromEmployeeId($employeeId);
                    $emergencyContactName = $medicalInformation->getEmergencyContactNameFromEmployeeId($employeeId);
                    $emergencyContactNumber = $medicalInformation->getEmergencyContactNameFromEmployeeId($employeeId);
                }else{
                    $familyDoctorName = "";
                    $familyDoctorPhoneNumber = "";
                    $bloodGroup = "";
                    $allergies = "";
                    $specialNeeds = "";
                    $emergencyContactName = "";
                    $emergencyContactNumber = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfPrimeTeacher = array(
                    '1' => $teacherId,
                    '2' => $employeeRegId,
                    '3' => $shiftStartTime,
                    '4' => $shiftEndTime,
                    '5' => $numberOfWorkingHours,

                    '6' => $enableAutoAttendance,
                    '7' => $hasHourlyAttendance,
                    '8' => $hasPerformanceReviews,

                    '9' => $hasSupervisor,
                    'a' => $supervisorEmployeeId,
                    'b' => $supervisorEmployeeUserName,
                    'c' => $supervisorEmployeeUserHasImage,
                    'd' => $supervisorEmployeeUserSubAccountType,
                    'e' => $supervisorEmployeeUserImageLink,
                    'f' => $supervisorEmployeeUserAbb,

                    'g' => $userSubAccountType,

                    'h' => $schoolId,
                    'i' => $schoolName,
                    'j' => $schoolAbb,
                    'k' => $schoolHasImage,
                    'l' => $schoolImageLink,

                    'm' => $isClassTeacher,
                    'n' => $schoolDivisionName,
                    'o' => $schoolDivisionAbb,
                    'p' => $schoolDivisionHasImage,
                    'q' => $schoolDivisionImageLink,

                    'r' => $teacherFirstName,
                    's' => $teacherMiddleName,
                    't' => $teacherLastName,
                    'u' => $teacherAbb,
                    'v' => $teacherJobTitle,
                    'w' => $teacherHasImage,
                    'x' => $teacherImageLink,
                    'y' => $teacherPhoneNumber,
                    'z' => $teacherEmailAddress,
                    'a1' => $teacherLocalAddress,
                    'a2' => $employeeSex,

                    'a3' => $isPublic,
                    'a4' => $teacherQualification,
                    'a5' => $teacherBio,
                    'a6' => $teacherSince,

                    'a7' => $medicalInformationIsUploaded,
                    'a8' => $familyDoctorName,
                    'a9' => $familyDoctorPhoneNumber,
                    'b1' => $bloodGroup,
                    'b2' => $allergies,
                    'b3' => $specialNeeds,
                    'b4' => $emergencyContactName,
                    'b5' => $emergencyContactNumber,

                    'b6' => $teacherReceiveSmsNotification,
                    'b7' => $teacherActivateApp,

                    'b8' => $isDeleted,

                    'b9' => $createdByUserName,
                    'c1' => $createdByUserHasImage,
                    'c2' => $createdByUserImageLink,
                    'c3' => $createdByUserAbb,
                    'c4' => $createdByUserSubAccountType,
                    'c5' => $dateCreated,
                    'c6' => $dateModified,

                    'c7' => $employeeDateOfBirth,
                    'c8' => $canUploadVideos,
                    'c9' => $employeeId,

                    'd1' => $skypeId
                );
            }

            if (isset($responseListOfPrimeTeacher)) {
                return $responseListOfPrimeTeacher;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_teachers WHERE teacher_id = ?");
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

    public function getUserPrimeIdFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_teachers WHERE teacher_id = ?");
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

    public function getUserSubAccountTypeFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_teachers WHERE teacher_id = ?");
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

    public function getTeacherHasImageFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_has_image FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherHasImage);
                $stmt->fetch();
                $stmt->close();
                return $teacherHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherImageLinkFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_image_link FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherImageLink);
                $stmt->fetch();
                $stmt->close();
                return $teacherImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherFirstNameFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_first_name FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherFirstName);
                $stmt->fetch();
                $stmt->close();
                return $teacherFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherMiddleNameFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_middle_name FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $teacherMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherLastNameFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_last_name FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherLastName);
                $stmt->fetch();
                $stmt->close();
                return $teacherLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherNameFromTeacherId($userAccountId)
    {
        try {
            $teacherFirstName = $this->getTeacherFirstNameFromTeacherId($userAccountId);
            $teacherLastName = $this->getTeacherLastNameFromTeacherId($userAccountId);
            $teacherMiddleName = substr($this->getTeacherMiddleNameFromTeacherId($userAccountId), 0, 1);

            return $teacherFirstName . " " . $teacherMiddleName . " " . $teacherLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherFullNameFromTeacherId($userAccountId)
    {
        try {
            $teacherFirstName = $this->getTeacherFirstNameFromTeacherId($userAccountId);
            $teacherLastName = $this->getTeacherLastNameFromTeacherId($userAccountId);
            $teacherMiddleName = $this->getTeacherMiddleNameFromTeacherId($userAccountId);

            return $teacherFirstName . " " . $teacherMiddleName . " " . $teacherLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherAbbFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_abb FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherAbb);
                $stmt->fetch();
                $stmt->close();
                return $teacherAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherEmailAddressFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_email_address FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $teacherEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherPhoneNumberFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_phone_number FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $teacherPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherLocalAddressFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_local_address FROM prime_teachers WHERE teacher_id = ?");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $teacherLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE prime_id = ?;");
            $stmt->bind_param("ii", $primeId);
            if ($stmt->execute()) {
                $stmt->bind_result($userAccountId);
                $stmt->fetch();
                $stmt->close();
                return $userAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllTeachers($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();

            $responseListOfPrimeTeachers = array();
            $queryListOfPrimeTeachers = "SELECT teacher_id, school_id, prime_id, user_sub_account_type,
            teacher_receive_sms_notification, teacher_activate_app, teacher_first_name,
            teacher_middle_name, teacher_last_name, teacher_abb, teacher_has_image,
            teacher_image_link, teacher_job_title, date_created 
            FROM prime_teachers where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
            while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {
                $teacherId = $row['teacher_id'];
                $schoolId = $row['school_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $teacherReceiveSmsNotification = $row['teacher_receive_sms_notification'];
                $teacherActivateApp = $row['teacher_activate_app'];

                $teacherFirstName = $row['teacher_first_name'];
                $teacherMiddleName = $row['teacher_middle_name'];
                $teacherLastName = $row['teacher_last_name'];
                $teacherAbb = $row['teacher_abb'];
                $teacherHasImage = $row['teacher_has_image'];
                $teacherImageLink = $row['teacher_image_link'];
                $teacherJobTitle = $row['teacher_job_title'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeTeachers, array(
                    '1' => $teacherId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $teacherJobTitle,
                    '6' => $teacherFirstName . " " . $teacherMiddleName . " " . $teacherLastName,
                    '7' => $teacherAbb,
                    '8' => $teacherHasImage,
                    '9' => $teacherImageLink,
                    'a' => $teacherReceiveSmsNotification,
                    'b' => $teacherActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimeTeachers)) {
                return $responseListOfPrimeTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolTeachers($isDeleted, $selectId)
    {
        try {
            $queryListOfPrimeTeachers = "SELECT teacher_id, prime_id, teacher_abb, teacher_has_image, teacher_image_link, teacher_phone_number, 
            teacher_email_address, teacher_job_title, user_sub_account_type
            FROM prime_teachers where school_id = $selectId and
            is_deleted = $isDeleted ORDER BY teacher_first_name ASC;";
            $responseListOfPrimeTeachers = array();
            $user = new user();
            $teacher = new teacher();

            $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
            while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $userPrimeId = $row['prime_id'];
                $teacherAbb = $row['teacher_abb'];
                $teacherHasImage = $row['teacher_has_image'];
                $teacherImageLink = $row['teacher_image_link'];
                $teacherPhoneNumber = $row['teacher_phone_number'];
                $teacherEmailAddress = $row['teacher_email_address'];
                $teacherJobTitle = $row['teacher_job_title'];
                $teacherUserSubAccountType = $row['user_sub_account_type'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $teacherSubjects = $teacher->getTeacherSubjectListFromTeacherId($teacherId);

                array_push($responseListOfPrimeTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherPhoneNumber,
                    '4' => $teacherEmailAddress,
                    '5' => $teacherAbb,
                    '6' => $teacherJobTitle,
                    '7' => $teacherHasImage,
                    '8' => $teacherImageLink,
                    '9' => $userIsOnline,
                    'a' => $teacherSubjects,
                    'b' => $teacherUserSubAccountType
                ));
            }

            if (isset($responseListOfPrimeTeachers)) {
                return $responseListOfPrimeTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getRemainingPointsFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT remaining_points FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($remainingPoints);
                $stmt->fetch();
                $stmt->close();
                return $remainingPoints;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalPointsFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_points FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalPoints);
                $stmt->fetch();
                $stmt->close();
                return $totalPoints;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setRemainingPointsFromTeacherId($userAccountId, $newRemainingPoints)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET remaining_points = ?,
            date_modified = ? WHERE prime_teachers.teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newRemainingPoints, $dateModified, $userAccountId);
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

    public function setTotalPointsFromTeacherId($userAccountId, $totalPoints)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET total_points = ?,
            date_modified = ? WHERE prime_teachers.teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalPoints, $dateModified, $userAccountId);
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

    public function setUserSubAccountTypeFromTeacherId($userSubAccountType, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET user_sub_account_type = ?,
            date_modified = ? WHERE prime_teachers.teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $userSubAccountType, $dateModified, $teacherId);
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

    public function setIsClassTeacherFromTeacherId($isClassTeacher, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET is_class_teacher = ?,date_modified = ? 
            WHERE prime_teachers.teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isClassTeacher, $dateModified, $teacherId);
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

    public function setEmployeeIdFromTeacherId($teacherId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET employee_id = ?,date_modified = ? 
            WHERE prime_teachers.teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $employeeId, $dateModified, $teacherId);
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

    public function createTeacherEmployeeMedicalInformation($schoolId, $teacherHasImage, $teacherImageLink,
                                                            $teacherFirstName, $teacherMiddleName, $teacherLastName,
                                                            $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                                                            $teacherReceiveSmsNotification, $teacherActivateApp,
                                                            $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                                                            $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                                            $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                                            $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                                            $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType, $canUploadVideos,$skypeId)
    {
        $user = new user();
        $teacher = new teacher();

        $teacherUserSubAccountType = "TeacherTypeA"; /* if class teacher set as type b*/
        /* Check user exists from email */
        if ($user->userExistFromEmailId($teacherEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($teacherEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $teacherUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($teacherUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $teacherUserPrimeId);
                    $isTeacher = 0;
                } else {
                    $isTeacher = $user->getNonDeletedIsTeacherFromUserPrimeId($teacherUserPrimeId);
                }

                if ($isTeacher > 0) {
                    /*Two teacher cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $teacherUserSubAccountType, $teacherUserSubAccountType, $teacherAbb,
                    $teacherFirstName, $teacherMiddleName, $teacherLastName, $employeeSex, $schoolId,
                    $dateOfBirth, $teacherHasImage, $teacherImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $teacherUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $teacherFirstName . " " . $teacherMiddleName . " " . $teacherLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($teacherHasImage > 0) {
                $userGoogleProfilePic = $teacherImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($teacherEmailAddress, $name, $teacherPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)) {
                $userId = $user->getUserIdFromEmailId($teacherEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $teacherUserSubAccountType, $teacherUserSubAccountType, $teacherAbb,
                    $teacherFirstName, $teacherMiddleName, $teacherLastName, $employeeSex, $schoolId,
                    $dateOfBirth, $teacherHasImage, $teacherImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {

                    $teacherUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        $user->setSexFromUserPrimeId($employeeSex, $teacherUserPrimeId);

        /* Create Teacher */
        $contactsSet = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_teachers (prime_id, user_sub_account_type, school_id, 
            teacher_has_image, teacher_image_link, teacher_abb, teacher_first_name, teacher_middle_name, 
            teacher_last_name, teacher_email_address, teacher_phone_number, teacher_local_address,
            teacher_receive_sms_notification, teacher_activate_app,teacher_job_title,
            contacts_set,is_public,teacher_qualification,teacher_bio,teacher_since,medical_information_is_uploaded,
            is_deleted, created_by_user_prime_id, created_by_user_account_id,created_by_user_sub_account_type, date_created, 
            date_modified,total_points,remaining_points,employee_id,is_class_teacher,can_upload_videos, skype_id)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $totalPoints = 0;
            $remainingPoints = 0;
            $employeeTempId = null;
            $isClassTeacher = 0;

            $teacherSince = new DateTime($teacherSince);
            $teacherSince = $teacherSince->format('Y-m-d');

            $stmt->bind_param("isiissssssssiisiisssiiiisssiiiiis",
                $teacherUserPrimeId, $teacherUserSubAccountType,
                $schoolId, $teacherHasImage, $teacherImageLink,
                $teacherAbb, $teacherFirstName, $teacherMiddleName, $teacherLastName, $teacherEmailAddress, $teacherPhoneNumber,
                $teacherLocalAddress, $teacherReceiveSmsNotification, $teacherActivateApp, $teacherJobTitle,
                $contactsSet, $isPublic, $teacherQualification, $teacherBio, $teacherSince, $medicalInformationIsUploaded,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,
                $totalPoints, $remainingPoints, $employeeTempId, $isClassTeacher, $canUploadVideos, $skypeId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $teacherId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeTeacherSettings($teacherId);

                if ($teacherActivateApp > 0) {
                    $chat = new chat();
                    $chat->addFixedChatsTeacher($teacherId, $schoolId);

                    $contacts = new contacts();
                    $contacts->makeTeacherContacts($teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInTeacherWelcomeSmsAndEmail($teacherId, $schoolId, $teacherUserPrimeId, $teacherUserSubAccountType,
                        $teacherFirstName, $teacherLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($teacherReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInTeacherSmsWelcomeSms($teacherId, $schoolId, $teacherUserPrimeId, $teacherUserSubAccountType,
                            $teacherFirstName, $teacherLastName, $schoolTitle);
                    }
                }

                $employees = new employees();
                if ($employees->createEmployee($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType, $schoolId,
                    $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                    $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $dateOfBirth)
                ) {
                    $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    if ($hasSupervisor > 0) {
                        $isDeleted = 0;
                        if ($employees->createUpdateEmployeeSupervisor($schoolId, $employeeId, $supervisorEmployeeId, $isDeleted)) {
                            $employees->notifyEmployeeOfSupervisor($employeeId, $supervisorEmployeeId);
                            $employees->notifySupervisorOfEmployee($supervisorEmployeeId, $employeeId);
                        }
                    }

                    if ($medicalInformationIsUploaded > 0) {
                        $medicalEmergency = new medicalEmergency();
                        $medicalEmergency->createUpdateEmployeeDetailsMedicalEmergency($employeeId, $familyDoctorName, $familyDoctorPhoneNumber,
                            $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber);
                    }
                }

                $teacher->notifyAllTeachersOfNewTeacherAddition($teacherId, $schoolId, $teacherFirstName, $teacherLastName);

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

    public function updateTeacherEmployeeMedicalInformation($teacherId, $teacherHasImage, $teacherImageLink,
                                                            $teacherFirstName, $teacherMiddleName, $teacherLastName,
                                                            $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                                                            $teacherReceiveSmsNotification, $teacherActivateApp, $isDeleted,
                                                            $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                                                            $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                                            $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                                            $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                                            $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType, $canUploadVideos,$skypeId)
    {
        try {
            $user = new user;
            $employees = new employees();
            $teacher = new teacher();

            $currentTeacherEmail = $this->getTeacherEmailAddressFromTeacherId($teacherId);
            $schoolId = $this->getSchoolIdFromTeacherId($teacherId);
            $currentTeacherIsDeleted = $this->getIsDeletedFromTeacherId($teacherId);
            $currentTeacherActivateApp = $this->getTeacherActivateAppFromTeacherId($teacherId);
            $currentTeacherReceiveSmsNotification = $this->getTeacherReceiveSmsNotificationFromTeacherId($teacherId);
            $currentTeacherUserSubAccountType = $this->getUserSubAccountTypeFromTeacherId($teacherId);
            $currentTeacherUserPrimeId = $this->getUserPrimeIdFromTeacherId($teacherId);
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($currentTeacherUserPrimeId, $teacherId, $currentTeacherUserSubAccountType);

            if ($currentTeacherIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($this->setIsDeletedFromTeacherId($isDeleted, $teacherId)) {
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($teacherUserPrimeId);

                        $employees->setIsDeletedFromEmployeeId($isDeleted, $employeeId);
                        $contactsSet = $this->getContactsSetFromTeacherId($teacherId);
                        if ($contactsSet > 0) {
                            $newContactsSet = 0;
                            $this->setContactsSetFromTeacherId($newContactsSet, $teacherId);
                        }
                        $teacher->teacherWasDeletedRemoveTraces($teacherId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            if (strcasecmp($currentTeacherEmail, $teacherEmailAddress) == 0) {
                $teacherUserPrimeId = $this->getUserPrimeIdFromTeacherId($teacherId);

                $currentTeacherSex = $user->getPrimeUserSex($teacherUserPrimeId);
                if (strcasecmp($currentTeacherSex, $employeeSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($employeeSex, $teacherUserPrimeId);
                    $employees->setEmployeeSexFromEmployeeId($employeeSex, $employeeId);
                }

                $stmt = $this->con->prepare("UPDATE prime_teachers SET
                teacher_has_image = ?,teacher_image_link = ?,teacher_abb = ?,teacher_first_name = ?,teacher_middle_name = ?,
                teacher_last_name = ?,teacher_email_address = ?,teacher_phone_number = ?,teacher_local_address = ?,teacher_receive_sms_notification = ?,
                teacher_activate_app = ?,teacher_job_title = ?,is_public = ?,teacher_qualification = ?,teacher_bio = ?,teacher_since = ?,
                medical_information_is_uploaded = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?,can_upload_videos = ?, skype_id = ? 
                WHERE prime_teachers.teacher_id = ?;");
                $dateModified = getServerTimeComplete();

                $teacherSince = new DateTime($teacherSince);
                $teacherSince = $teacherSince->format('Y-m-d');

                $stmt->bind_param("issssssssiisisssiiiissisi", $teacherHasImage, $teacherImageLink,
                    $teacherAbb, $teacherFirstName, $teacherMiddleName, $teacherLastName, $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress,
                    $teacherReceiveSmsNotification, $teacherActivateApp, $teacherJobTitle, $isPublic, $teacherQualification, $teacherBio, $teacherSince, $medicalInformationIsUploaded,
                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $canUploadVideos, $skypeId, $teacherId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $teacherUserSubAccountType = $this->getUserSubAccountTypeFromTeacherId($teacherId);
                    if ($currentTeacherActivateApp > 0) {
                        /* Do nothing */
                        if ($teacherActivateApp == 0) {
                            $contacts = new contacts();
                            $contacts->removeOldContacts($teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                        }
                    } else {
                        if ($teacherActivateApp > 0) {
                            $chat = new chat();
                            $chat->addFixedChatsTeacher($teacherId, $schoolId);

                            $contacts = new contacts();
                            $contacts->makeTeacherContacts($teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);

                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInTeacherWelcomeSmsAndEmail($teacherId, $schoolId, $teacherUserPrimeId, $teacherUserSubAccountType,
                                $teacherFirstName, $teacherLastName, $schoolTitle);
                        }
                    }

                    if ($currentTeacherReceiveSmsNotification > 0) {
                        /* Do nothing */
                    } else {
                        if ($teacherReceiveSmsNotification > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInTeacherSmsWelcomeSms($teacherId, $schoolId, $teacherUserPrimeId, $teacherUserSubAccountType,
                                $teacherFirstName, $teacherLastName, $schoolTitle);
                        }
                    }

                    /* Update employee */
                    $employees->updateEmployee($employeeId, $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType, $employeeRegId,
                        $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                        $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $dateOfBirth);


                    $currentHasSupervisor = $employees->getHasSupervisorFromEmployeeId($employeeId);
                    if ($currentHasSupervisor > 0) {
                        $currentSupervisorEmployeeId = $employees->getSupervisorEmployeeIdFromEmployeeId($employeeId);
                        if ($hasSupervisor > 0) {
                            if ($currentSupervisorEmployeeId == $supervisorEmployeeId) {
                                /* Do nothing */
                            } else {
                                $isSupervisorDeleted = 0;
                                if ($employees->createUpdateEmployeeSupervisor($schoolId, $employeeId, $supervisorEmployeeId, $isSupervisorDeleted)) {
                                    $employees->notifyEmployeeOfSupervisor($employeeId, $supervisorEmployeeId);
                                    $employees->notifySupervisorOfEmployee($supervisorEmployeeId, $employeeId);
                                    $employees->notifyOldSupervisorOfEmployeeSupervisionChange($currentSupervisorEmployeeId, $employeeId);
                                }
                            }
                        } else {
                            $isSupervisorDeleted = 1;
                            if ($employees->createUpdateEmployeeSupervisor($schoolId, $employeeId, $currentSupervisorEmployeeId, $isSupervisorDeleted)) {
                                $employees->notifyEmployeeOfSupervisorSupervisionRemoved($employeeId, $currentSupervisorEmployeeId);
                                $employees->notifySupervisorOfEmployeeSupervisionRemoved($currentSupervisorEmployeeId, $employeeId);
                            }
                        }
                    } else {
                        if ($hasSupervisor > 0) {
                            $isSupervisorDeleted = 0;
                            if ($employees->createUpdateEmployeeSupervisor($schoolId, $employeeId, $supervisorEmployeeId, $isSupervisorDeleted)) {
                                $employees->notifyEmployeeOfSupervisor($employeeId, $supervisorEmployeeId);
                                $employees->notifySupervisorOfEmployee($supervisorEmployeeId, $employeeId);
                            }
                        } else {
                            /* Do nothing */
                        }
                    }

                    if ($medicalInformationIsUploaded > 0) {
                        $medicalEmergency = new medicalEmergency();
                        $medicalEmergency->createUpdateEmployeeDetailsMedicalEmergency($employeeId, $familyDoctorName, $familyDoctorPhoneNumber,
                            $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber);
                    }

                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                if ($user->userExistFromEmailId($teacherEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($teacherEmailAddress);
                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {

                        $teacherUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($teacherUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $teacherUserPrimeId);
                            $isTeacher = 0;
                        } else {
                            $isTeacher = $user->getNonDeletedIsTeacherFromUserPrimeId($teacherUserPrimeId);
                        }

                        if ($isTeacher > 0) {
                            /*Two teachers cannot have the same email id*/
                            return false;
                        } else {
                            $this->setUserPrimeIdFromTeacherId($teacherUserPrimeId, $teacherId);
                            $this->setTeacherEmailAddressFromTeacherId($teacherEmailAddress, $teacherId);

                            if ($this->updateTeacherEmployeeMedicalInformation($teacherId, $teacherHasImage, $teacherImageLink,
                                $teacherFirstName, $teacherMiddleName, $teacherLastName,
                                $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                                $teacherReceiveSmsNotification, $teacherActivateApp, $isDeleted,
                                $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                                $userPrimeId, $userAccountId, $userSubAccountType,$canUploadVideos,$skypeId)) {
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        /* User is not prime just using guest id so make prime*/
                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $currentTeacherUserSubAccountType, $currentTeacherUserSubAccountType, $teacherAbb,
                            $teacherFirstName, $teacherMiddleName, $teacherLastName, $employeeSex, $schoolId,
                            $dateOfBirth, $teacherHasImage, $teacherImageLink,
                            $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $teacherUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromTeacherId($teacherUserPrimeId, $teacherId);
                            $this->setTeacherEmailAddressFromTeacherId($teacherEmailAddress, $teacherId);

                            if ($this->updateTeacherEmployeeMedicalInformation($teacherId, $teacherHasImage, $teacherImageLink,
                                $teacherFirstName, $teacherMiddleName, $teacherLastName,
                                $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                                $teacherReceiveSmsNotification, $teacherActivateApp, $isDeleted,
                                $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                                $userPrimeId, $userAccountId, $userSubAccountType,$canUploadVideos,$skypeId)) {
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                } else {
                    $name = $teacherFirstName . " " . $teacherMiddleName . " " . $teacherLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($teacherHasImage > 0) {
                        $userGoogleProfilePic = $teacherImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($teacherEmailAddress, $name, $teacherPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)) {
                        $userId = $user->getUserIdFromEmailId($teacherEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $currentTeacherUserSubAccountType, $currentTeacherUserSubAccountType, $teacherAbb,
                            $teacherFirstName, $teacherMiddleName, $teacherLastName, $employeeSex, $schoolId,
                            $dateOfBirth, $teacherHasImage, $teacherImageLink,
                            $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $teacherUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromTeacherId($teacherUserPrimeId, $teacherId);
                            $this->setTeacherEmailAddressFromTeacherId($teacherEmailAddress, $teacherId);

                            if ($this->updateTeacherEmployeeMedicalInformation($teacherId, $teacherHasImage, $teacherImageLink,
                                $teacherFirstName, $teacherMiddleName, $teacherLastName,
                                $teacherEmailAddress, $teacherPhoneNumber, $teacherLocalAddress, $teacherAbb, $dateOfBirth,
                                $teacherReceiveSmsNotification, $teacherActivateApp, $isDeleted,
                                $isPublic, $teacherJobTitle, $teacherQualification, $teacherBio, $teacherSince,
                                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $hasSupervisor, $supervisorEmployeeId,
                                $userPrimeId, $userAccountId, $userSubAccountType,$canUploadVideos,$skypeId)) {
                                return true;
                            } else {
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

    public function listOfSubjectTeachers($isDeleted, $subjectId, $schoolId)
    {
        try {
            $queryListOfPrimeTeachers = "SELECT * FROM subject_teachers where school_id = $schoolId and subject_id = $subjectId
            and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeTeachers = array();
            $user = new user();

            $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
            while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {

                $teacherId = $row['teacher_id'];

                $userPrimeId = $this->getUserPrimeIdFromTeacherId($teacherId);
                $userSubAccountType = $this->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherReceiveSmsNotification = $this->getTeacherReceiveSmsNotificationFromTeacherId($teacherId);
                $teacherActivateApp = $this->getTeacherActivateAppFromTeacherId($teacherId);
                $isClassTeacher = $this->getIsClassTeacherFromTeacherId($teacherId);

                $teacherFirstName = $this->getTeacherFirstNameFromTeacherId($teacherId);
                $teacherMiddleName = $this->getTeacherMiddleNameFromTeacherId($teacherId);
                $teacherLastName = $this->getTeacherLastNameFromTeacherId($teacherId);
                $teacherAbb = $this->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $this->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $this->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherPhoneNumber = $this->getTeacherPhoneNumberFromTeacherId($teacherId);
                $teacherEmailAddress = $this->getTeacherEmailAddressFromTeacherId($teacherId);

                $teacherJobTitle = $row['teacher_job_title'];
                $teacherQualification = $row['teacher_qualification'];
                $teacherSince = $row['teacher_since'];

                $isPublic = $row['is_public'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                $userLastSeen = $user->getUserLastSeen($userId);

                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeTeachers, array(
                    'teacher_id' => $teacherId,
                    'user_prime_id' => $userPrimeId,
                    'user_sub_account_type' => $userSubAccountType,
                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,
                    'is_class_teacher' => $isClassTeacher,

                    'teacher_first_name' => $teacherFirstName,
                    'teacher_middle_name' => $teacherMiddleName,
                    'teacher_last_name' => $teacherLastName,
                    'teacher_abb' => $teacherAbb,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'teacher_phone_number' => $teacherPhoneNumber,
                    'teacher_email_address' => $teacherEmailAddress,

                    'teacher_job_title' => $teacherJobTitle,
                    'is_public' => $isPublic,
                    'teacher_qualification' => $teacherQualification,
                    'teacher_since' => $teacherSince,

                    'teacher_receive_sms_notification' => $teacherReceiveSmsNotification,
                    'teacher_activate_app' => $teacherActivateApp,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeTeachers)) {
                return $responseListOfPrimeTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolClassTeachers($isDeleted, $schoolClassId)
    {
        try {
            $queryListOfPrimeTeachers = "SELECT * FROM school_class_teachers where school_class_id = $schoolClassId
            is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeTeachers = array();
            $user = new user();

            $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
            while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {

                $teacherId = $row['teacher_id'];

                $userPrimeId = $this->getUserPrimeIdFromTeacherId($teacherId);
                $userSubAccountType = $this->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherReceiveSmsNotification = $this->getTeacherReceiveSmsNotificationFromTeacherId($teacherId);
                $teacherActivateApp = $this->getTeacherActivateAppFromTeacherId($teacherId);
                $isClassTeacher = $this->getIsClassTeacherFromTeacherId($teacherId);

                $teacherFirstName = $this->getTeacherFirstNameFromTeacherId($teacherId);
                $teacherMiddleName = $this->getTeacherMiddleNameFromTeacherId($teacherId);
                $teacherLastName = $this->getTeacherLastNameFromTeacherId($teacherId);
                $teacherAbb = $this->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $this->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $this->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherPhoneNumber = $this->getTeacherPhoneNumberFromTeacherId($teacherId);
                $teacherEmailAddress = $this->getTeacherEmailAddressFromTeacherId($teacherId);

                $teacherJobTitle = $row['teacher_job_title'];
                $teacherQualification = $row['teacher_qualification'];
                $teacherSince = $row['teacher_since'];

                $isPublic = $row['is_public'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                $userLastSeen = $user->getUserLastSeen($userId);

                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeTeachers, array(
                    'teacher_id' => $teacherId,
                    'user_prime_id' => $userPrimeId,
                    'user_sub_account_type' => $userSubAccountType,
                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,
                    'is_class_teacher' => $isClassTeacher,

                    'teacher_first_name' => $teacherFirstName,
                    'teacher_middle_name' => $teacherMiddleName,
                    'teacher_last_name' => $teacherLastName,
                    'teacher_abb' => $teacherAbb,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'teacher_phone_number' => $teacherPhoneNumber,
                    'teacher_email_address' => $teacherEmailAddress,

                    'teacher_job_title' => $teacherJobTitle,
                    'is_public' => $isPublic,
                    'teacher_qualification' => $teacherQualification,
                    'teacher_since' => $teacherSince,

                    'teacher_receive_sms_notification' => $teacherReceiveSmsNotification,
                    'teacher_activate_app' => $teacherActivateApp,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeTeachers)) {
                return $responseListOfPrimeTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDivisionTeachers($isDeleted, $schoolDivId)
    {
        try {
            $queryListOfPrimeTeachers = "SELECT * FROM school_div_teachers where school_div_id = $schoolDivId
            is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeTeachers = array();
            $user = new user();
            $subject = new subject();

            $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
            while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {

                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $userPrimeId = $this->getUserPrimeIdFromTeacherId($teacherId);
                $userSubAccountType = $this->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherReceiveSmsNotification = $this->getTeacherReceiveSmsNotificationFromTeacherId($teacherId);
                $teacherActivateApp = $this->getTeacherActivateAppFromTeacherId($teacherId);
                $isClassTeacher = $this->getIsClassTeacherFromTeacherId($teacherId);

                $teacherFirstName = $this->getTeacherFirstNameFromTeacherId($teacherId);
                $teacherMiddleName = $this->getTeacherMiddleNameFromTeacherId($teacherId);
                $teacherLastName = $this->getTeacherLastNameFromTeacherId($teacherId);
                $teacherAbb = $this->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $this->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $this->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherPhoneNumber = $this->getTeacherPhoneNumberFromTeacherId($teacherId);
                $teacherEmailAddress = $this->getTeacherEmailAddressFromTeacherId($teacherId);

                $teacherJobTitle = $row['teacher_job_title'];
                $teacherQualification = $row['teacher_qualification'];
                $teacherSince = $row['teacher_since'];

                $isPublic = $row['is_public'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                $userLastSeen = $user->getUserLastSeen($userId);

                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimeTeachers, array(
                    'teacher_id' => $teacherId,
                    'user_prime_id' => $userPrimeId,
                    'user_sub_account_type' => $userSubAccountType,
                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,
                    'is_class_teacher' => $isClassTeacher,

                    'teacher_first_name' => $teacherFirstName,
                    'teacher_middle_name' => $teacherMiddleName,
                    'teacher_last_name' => $teacherLastName,
                    'teacher_abb' => $teacherAbb,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'teacher_phone_number' => $teacherPhoneNumber,
                    'teacher_email_address' => $teacherEmailAddress,

                    'subject_title' => $subjectTitle,
                    'subject_id' => $subjectId,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'teacher_job_title' => $teacherJobTitle,
                    'is_public' => $isPublic,
                    'teacher_qualification' => $teacherQualification,
                    'teacher_since' => $teacherSince,

                    'teacher_receive_sms_notification' => $teacherReceiveSmsNotification,
                    'teacher_activate_app' => $teacherActivateApp,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeTeachers)) {
                return $responseListOfPrimeTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addRemoveSubjectTeacher($subjectId, $teacherId, $schoolId)
    {
        $teacher = new teacher();
        if ($teacher->subjectTeacherExistsFromSubjectIdAndTeacherId($subjectId, $teacherId)) {
            $subjectTeacherId = $teacher->getSubjectTeacherIdFromSubjectIdAndTeacherId($subjectId, $teacherId);
            $isDeleted = $teacher->getIsDeletedFromSubjectTeacherId($subjectTeacherId);
            if ($isDeleted > 0) {
                $newIsDeleted = 0;
                if ($teacher->setIsDeletedFromSubjectTeacherId($newIsDeleted, $subjectTeacherId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $newIsDeleted = 1;
                if ($teacher->setIsDeletedFromSubjectTeacherId($newIsDeleted, $subjectTeacherId)) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO subject_teachers (school_id, teacher_id, subject_id,
                is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $stmt->bind_param("iiiiss", $schoolId, $teacherId, $subjectId, $isDeleted, $dateCreated, $dateCreated);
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
    }

    public function addRemoveSchoolDivSubjectTeacher($schoolDivId, $subjectId, $teacherId, $schoolId)
    {
        if ($this->schoolDivSubjectTeacherExistsFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId)) {
            $schoolDivSubjectTeacherId = $this->getSchoolDivSubjectTeacherIdFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId);
            $isDeleted = $this->getIsDeletedFromSchoolDivSubjectTeacherId($schoolDivSubjectTeacherId);
            if ($isDeleted > 0) {
                $newIsDeleted = 0;
                if ($this->setIsDeletedFromSchoolDivSubjectTeacherId($newIsDeleted, $schoolDivSubjectTeacherId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $newIsDeleted = 1;
                if ($this->setIsDeletedFromSchoolDivSubjectTeacherId($newIsDeleted, $schoolDivSubjectTeacherId)) {
                    $contacts = new contacts();
                    $teacher = new teacher();

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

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
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO school_div_teachers (school_id, teacher_id, subject_id,school_div_id,
                is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $stmt->bind_param("iiiiiss", $schoolId, $teacherId, $subjectId, $schoolDivId, $isDeleted, $dateCreated, $dateCreated);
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
    }

    public function addRemoveSchoolClassTeacher($schoolClassId, $teacherId, $schoolId)
    {
        try {
            $teacher = new teacher();
            if ($teacher->schoolClassTeacherExistsFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId)) {
                $schoolClassTeacherId = $teacher->getSchoolClassTeacherIdFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId);
                $isDeleted = $teacher->getIsDeletedFromSchoolClassTeacherId($schoolClassTeacherId);
                if ($isDeleted > 0) {
                    $newIsDeleted = 0;
                    if ($teacher->setIsDeletedFromSchoolClassTeacherId($newIsDeleted, $schoolClassTeacherId)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $newIsDeleted = 1;
                    if ($teacher->setIsDeletedFromSchoolClassTeacherId($newIsDeleted, $schoolClassTeacherId)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                try {
                    $stmt = $this->con->prepare("INSERT INTO school_class_teachers (school_id, teacher_id, school_class_id,
                    is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $isDeleted = 0;
                    $stmt->bind_param("iiiiss", $schoolId, $teacherId, $schoolClassId, $isDeleted, $dateCreated, $dateCreated);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromTeacherId($teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $teacherId);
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

    public function getTeacherActivateAppFromTeacherId($teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_activate_app FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $teacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $teacherActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherReceiveSmsNotificationFromTeacherId($teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_receive_sms_notification FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $teacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $teacherReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromTeacherId($isDeleted, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET is_deleted = ?, date_modified = ? WHERE teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $teacherId);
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

    private function getContactsSetFromTeacherId($teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contacts_set FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $teacherId);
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

    public function setContactsSetFromTeacherId($contactsSet, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET contacts_set = ?, date_modified = ? WHERE teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $teacherId);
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

    private function setUserPrimeIdFromTeacherId($teacherUserPrimeId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET prime_id = ?, date_modified = ? WHERE teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $teacherUserPrimeId, $dateModified, $teacherId);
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

    public function getIsClassTeacherFromTeacherId($teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_class_teacher FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $teacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($isClassTeacher);
                $stmt->fetch();
                $stmt->close();
                return $isClassTeacher;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfSubjectExistsNonDeletedInTeacherSubjectsSchoolClass($subjectId, $teacherId, $schoolClassId)
    {
        try {
            $teacher = new teacher();
            $result = false;

            $queryDefaultersList = "SELECT school_div_id FROM school_div 
            where school_class_id = $schoolClassId and is_deleted = 0 ORDER BY date_created DESC;";
            $resultDefaultersList = mysqli_query($this->con, $queryDefaultersList);
            while ($row = mysqli_fetch_array($resultDefaultersList)) {
                $schoolDivId = $row['school_div_id'];
                if ($teacher->schoolDivSubjectTeacherExistsNonDeletedFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId)) {
                    $result = true;
                }
            }

            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfSubjectExistsNonDeletedInTeacherSubjects($subjectId, $teacherId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT subject_teacher_id FROM subject_teachers 
            WHERE subject_id = ? AND teacher_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $subjectId, $teacherId, $isDeleted);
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

    private function subjectTeacherExistsFromSubjectIdAndTeacherId($subjectId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_teacher_id FROM subject_teachers WHERE subject_id = ? AND teacher_id = ?;");
            $stmt->bind_param("ii", $subjectId, $teacherId);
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

    private function getSubjectTeacherIdFromSubjectIdAndTeacherId($subjectId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_teacher_id FROM subject_teachers WHERE subject_id = ? AND teacher_id = ?;");
            $stmt->bind_param("ii", $subjectId, $teacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $subjectTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromSubjectTeacherId($subjectTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM subject_teachers WHERE subject_teacher_id = ?;");
            $stmt->bind_param("i", $subjectTeacherId);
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

    private function setIsDeletedFromSubjectTeacherId($isDeleted, $subjectTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subject_teachers SET is_deleted = ?, date_modified = ? WHERE subject_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $subjectTeacherId);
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

    private function schoolDivSubjectTeacherExistsNonDeletedFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_div_teacher_id FROM school_div_teachers 
            WHERE school_div_id = ? AND subject_id = ? AND teacher_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iiii", $schoolDivId, $subjectId, $teacherId, $isDeleted);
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

    private function schoolDivSubjectTeacherExistsFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_teacher_id FROM school_div_teachers WHERE school_div_id = ? AND subject_id = ? AND teacher_id = ?;");
            $stmt->bind_param("iii", $schoolDivId, $subjectId, $teacherId);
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

    private function getSchoolDivSubjectTeacherIdFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_teacher_id FROM school_div_teachers WHERE school_div_id = ? AND subject_id = ? AND teacher_id = ?;");
            $stmt->bind_param("iii", $schoolDivId, $subjectId, $teacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivSubjectTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivSubjectTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromSchoolDivSubjectTeacherId($schoolDivSubjectTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM school_div_teachers WHERE school_div_teacher_id = ?;");
            $stmt->bind_param("i", $schoolDivSubjectTeacherId);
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

    private function setIsDeletedFromSchoolDivSubjectTeacherId($isDeleted, $schoolDivSubjectTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_div_teachers SET is_deleted = ?, date_modified = ?
            WHERE school_div_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolDivSubjectTeacherId);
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

    public function schoolClassTeacherExistsNonDeletedFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_class_teacher_id FROM school_class_teachers 
            WHERE school_class_id = ? AND teacher_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $schoolClassId, $teacherId, $isDeleted);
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

    public function schoolClassTeacherExistsFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_teacher_id FROM school_class_teachers 
            WHERE school_class_id = ? AND teacher_id = ?;");
            $stmt->bind_param("ii", $schoolClassId, $teacherId);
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

    private function getSchoolClassTeacherIdFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_teacher_id FROM school_class_teachers 
            WHERE school_class_id = ? AND teacher_id = ?;");
            $stmt->bind_param("ii", $schoolClassId, $teacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolClassTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $schoolClassTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromSchoolClassTeacherId($schoolClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM school_class_teachers 
            WHERE school_class_teacher_id = ?;");
            $stmt->bind_param("i", $schoolClassTeacherId);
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

    public function classExistsNonDeletedInSchoolClassTeachers($schoolClassId, $teacherId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_class_teacher_id FROM school_class_teachers 
            WHERE school_class_id = ? AND teacher_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $schoolClassId, $teacherId, $isDeleted);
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

    public function getTeacherJobTitleFromTeacherId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_job_title FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherJobTitle);
                $stmt->fetch();
                $stmt->close();
                return $teacherJobTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromSchoolClassTeacherId($isDeleted, $schoolClassTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_class_teachers SET is_deleted = ?, date_modified = ? 
            WHERE school_class_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolClassTeacherId);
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

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeTeachers($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE prime_id = ? 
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

    private function notifyAllTeachersOfNewTeacherAddition($teacherId, $schoolId, $teacherFirstName, $teacherLastName)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_teacher_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $this->getTeacherHasImageFromTeacherId($teacherId);
        $jobTitle = $this->getTeacherJobTitleFromTeacherId($teacherId);

        if ($hasImage > 0) {
            $imageLink = $this->getTeacherImageLinkFromTeacherId($teacherId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $teacherFirstName . " " . $teacherLastName . " has just joined " .
            $schoolTitle . " as a teacher - New teacher addition";
        $contentText = "Job title - " . $jobTitle;

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }
        $isDeleted = 0;
        $queryListOfSchoolTeachers = "select prime_id, teacher_id, user_sub_account_type from prime_teachers 
        where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolTeachers = mysqli_query($this->con, $queryListOfSchoolTeachers);
        while ($row = mysqli_fetch_array($resultListOfSchoolTeachers)) {
            $teacherUserPrimeId = $row['prime_id'];
            $teacherUserAccountId = $row['teacher_id'];
            $teacherUserSubAccountType = $row['user_sub_account_type'];
            $teacherUserUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $teacherUserUserId,
                $userIsPrime, $teacherUserPrimeId, $teacherUserAccountId,
                $teacherUserSubAccountType);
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
        $largeIconAbb = "Sc";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "casual";
        $lines = array();
        $groupTag = "school";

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

    private function getTeacherSubjectListFromTeacherId($teacherId)
    {
        try {
            $subject = new subject();
            $isDeleted = 0;
            $queryListOfTeacherSubjectList = "SELECT subject_id FROM subject_teachers 
            where is_deleted = $isDeleted and teacher_id = $teacherId
            ORDER BY date_created DESC;";
            $teacherSubjects = "";
            $iterator = 0;
            $resultListOfTeacherSubjectList = mysqli_query($this->con, $queryListOfTeacherSubjectList);
            while ($row = mysqli_fetch_array($resultListOfTeacherSubjectList)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $teacherSubjects = $teacherSubjects . ", " . $subjectTitle;
                $iterator++;
            }
            $teacherSubjects = "(" . $iterator . ") " . $teacherSubjects;
            return $teacherSubjects;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function myClass($userAccountId)
    {
        try {
            $classTeacher = new classTeacher();
            $student = new student();
            $user = new user();
            $guardian = new guardian();

            $responseListOfStudentBirthdays = array();
            $responseListOfClassTeacherRequestReplied = array();
            $responseListOfClassTeacherRequestPending = array();

            $responseListOfClassTeacherLeaveApplicationReplied = array();
            $responseListOfClassTeacherLeaveApplicationPending = array();

            $isDeleted = 0;
            if ($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0) {
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);

                $queryListOfStudentBirthdays = "select student_id,roll_number,user_sub_account_type,student_abb,student_has_image,
                student_image_link from prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId 
                and month(date_of_birth) = month(curdate()) and dayofmonth(date_of_birth) = dayofmonth(curdate())
                order by student_first_name asc;";
                $resultListOfStudentBirthdays = mysqli_query($this->con, $queryListOfStudentBirthdays);
                while ($row = mysqli_fetch_array($resultListOfStudentBirthdays)) {
                    $studentId = $row['student_id'];
                    $rollNumber = $row['roll_number'];
                    $userSubAccountType = $row['user_sub_account_type'];
                    $studentAbb = $row['student_abb'];
                    $studentHasImage = $row['student_has_image'];
                    $studentImageLink = $row['student_image_link'];

                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    array_push($responseListOfStudentBirthdays, array(
                        '1' => $studentId,
                        '2' => $studentName,
                        '3' => $studentHasImage,
                        '4' => $studentImageLink,
                        '5' => $studentAbb,
                        '6' => $rollNumber,
                        '7' => $userSubAccountType
                    ));
                }

                $isLeaveApplication = 0;
                $queryListOfClassTeacherRequest = "select request_class_teacher_id, title, description, is_replied,
                is_approved, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                reply_title, date_replied, date_created from request_class_teacher where is_deleted = $isDeleted
                and class_teacher_id = $classTeacherId and is_leave_application = $isLeaveApplication order by date_created desc;";
                $resultListOfClassTeacherRequest = mysqli_query($this->con, $queryListOfClassTeacherRequest);
                while ($row = mysqli_fetch_array($resultListOfClassTeacherRequest)) {
                    $requestClassTeacherId = $row['request_class_teacher_id'];
                    $requestTitle = $row['title'];
                    $requestDescription = $row['description'];
                    $isReplied = $row['is_replied'];
                    $isApproved = $row['is_approved'];
                    $createdByUserPrimeId = $row['created_by_user_prime_id'];
                    $createdByUserAccountId = $row['created_by_user_account_id'];
                    $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                    if ($isReplied > 0) {
                        $replyTitle = $row['reply_title'];
                        $dateReplied = $row['date_replied'];

                        $dateReplied = new DateTime($dateReplied);
                        $dateReplied = $dateReplied->format('jS F l');
                    } else {
                        $replyTitle = "";
                        $dateReplied = "";
                    }

                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                    $dateCreated = $row['date_created'];
                    $dateCreatedTimeStamp = getTimeAgo($dateCreated);

                    $dateCreated = new DateTime($dateCreated);
                    $dateCreated = $dateCreated->format('jS F l');

                    $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                    if (strcasecmp($createdByUserAccountType, 'create') == 0) {
                        $createdByStudentId = $guardian->getStudentIdFromGuardianId($createdByUserAccountId);
                        $studentName = $student->getStudentNameFromStudentId($createdByStudentId);
                        $createdByUserName = $createdByUserName . "\nParent of - " . $studentName;
                    }

                    $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                    $isOnline = $user->getUserOnlineFromUserId($createdByUserId);

                    if ($isReplied > 0) {
                        array_push($responseListOfClassTeacherRequestReplied, array(
                            '1' => $requestClassTeacherId,
                            '2' => $requestTitle,
                            '3' => $requestDescription,
                            '4' => $createdByUserName,
                            '5' => $createdByUserHasImage,
                            '6' => $createdByUserAbb,
                            '7' => $createdByUserImageLink,
                            '8' => $createdByUserSubAccountType,
                            '9' => $dateCreated,
                            'a' => $dateCreatedTimeStamp,
                            'b' => $isApproved,
                            'c' => $replyTitle,
                            'd' => $dateReplied,
                            'h' => $isOnline
                        ));
                    } else {
                        array_push($responseListOfClassTeacherRequestPending, array(
                            '1' => $requestClassTeacherId,
                            '2' => $requestTitle,
                            '3' => $requestDescription,
                            '4' => $createdByUserName,
                            '5' => $createdByUserHasImage,
                            '6' => $createdByUserAbb,
                            '7' => $createdByUserImageLink,
                            '8' => $createdByUserSubAccountType,
                            '9' => $dateCreated,
                            'a' => $dateCreatedTimeStamp,
                            'h' => $isOnline
                        ));
                    }

                    $isLeaveApplication = 1;
                    $queryListOfClassTeacherLeaveApplications = "select request_class_teacher_id, title, description, is_replied,
                    is_approved, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                    reply_title, date_replied, date_created, start_date, end_date from request_class_teacher where is_deleted = $isDeleted
                    and class_teacher_id = $classTeacherId and is_leave_application = $isLeaveApplication order by date_created desc;";
                    $resultListOfClassTeacherLeaveApplications = mysqli_query($this->con, $queryListOfClassTeacherLeaveApplications);
                    while ($row = mysqli_fetch_array($resultListOfClassTeacherLeaveApplications)) {
                        $requestClassTeacherId = $row['request_class_teacher_id'];
                        $requestTitle = $row['title'];
                        $requestDescription = $row['description'];
                        $isReplied = $row['is_replied'];
                        $isApproved = $row['is_approved'];
                        $createdByUserPrimeId = $row['created_by_user_prime_id'];
                        $createdByUserAccountId = $row['created_by_user_account_id'];
                        $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                        $startDate = $row['start_date'];
                        $endDate = $row['end_date'];

                        $date1 = new DateTime($startDate);
                        $date2 = new DateTime($endDate);

                        $numberOfDays = $date2->diff($date1)->format("%a");
                        $from = $date1->format('D, F jS, Y');
                        $to = $date2->format('D, F jS, Y');

                        if ($isReplied > 0) {
                            $replyTitle = $row['reply_title'];
                            $dateReplied = $row['date_replied'];

                            $dateReplied = new DateTime($dateReplied);
                            $dateReplied = $dateReplied->format('jS F l');
                        } else {
                            $replyTitle = "";
                            $dateReplied = "";
                        }

                        $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                        $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                        $dateCreated = $row['date_created'];
                        $dateCreatedTimeStamp = getTimeAgo($dateCreated);

                        $dateCreated = new DateTime($dateCreated);
                        $dateCreated = $dateCreated->format('jS F l');

                        $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);
                        if (strcasecmp($createdByUserAccountType, 'create') == 0) {
                            $createdByStudentId = $guardian->getStudentIdFromGuardianId($createdByUserAccountId);
                            $studentName = $student->getStudentNameFromStudentId($createdByStudentId);
                            $createdByUserName = $createdByUserName . "\nParent of - " . $studentName;
                        }

                        $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                        $isOnline = $user->getUserOnlineFromUserId($createdByUserId);

                        if ($isReplied > 0) {
                            array_push($responseListOfClassTeacherLeaveApplicationReplied, array(
                                '1' => $requestClassTeacherId,
                                '2' => $requestTitle,
                                '3' => $requestDescription,
                                '4' => $createdByUserName,
                                '5' => $createdByUserHasImage,
                                '6' => $createdByUserAbb,
                                '7' => $createdByUserImageLink,
                                '8' => $createdByUserSubAccountType,
                                '9' => $dateCreated,
                                'a' => $dateCreatedTimeStamp,
                                'b' => $isApproved,
                                'c' => $replyTitle,
                                'd' => $dateReplied,
                                'e' => $numberOfDays,
                                'f' => $from,
                                'g' => $to,
                                'h' => $isOnline
                            ));
                        } else {
                            array_push($responseListOfClassTeacherLeaveApplicationPending, array(
                                '1' => $requestClassTeacherId,
                                '2' => $requestTitle,
                                '3' => $requestDescription,
                                '4' => $createdByUserName,
                                '5' => $createdByUserHasImage,
                                '6' => $createdByUserAbb,
                                '7' => $createdByUserImageLink,
                                '8' => $createdByUserSubAccountType,
                                '9' => $dateCreated,
                                'a' => $dateCreatedTimeStamp,
                                'e' => $numberOfDays,
                                'f' => $from,
                                'g' => $to,
                                'h' => $isOnline
                            ));
                        }
                    }

                }
            }

            if (isset($responseListOfStudentBirthdays) &&
                isset($responseListOfClassTeacherRequestPending) &&
                isset($responseListOfClassTeacherRequestReplied) &&
                isset($responseListOfClassTeacherLeaveApplicationReplied) &&
                isset($responseListOfClassTeacherLeaveApplicationPending)
            ) {
                $json = array('1' => $responseListOfStudentBirthdays,
                    '2' => $responseListOfClassTeacherRequestPending,
                    '3' => $responseListOfClassTeacherRequestReplied,
                    '4' => $responseListOfClassTeacherLeaveApplicationPending,
                    '5' => $responseListOfClassTeacherLeaveApplicationReplied);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllTeachers()
    {
        try {
            $teacher = new teacher();
            $school = new school();
            $attendance = new attendance();
            $employees = new employees();
            $user = new user();

            $isDeleted = 0;
            $queryListOfTeachers = "SELECT teacher_id,teacher_has_image,teacher_image_link,teacher_abb
            ,school_id, prime_id, user_sub_account_type FROM prime_teachers where is_deleted = $isDeleted 
            ORDER BY date_created DESC;";
            $responseListOfTeachers = array();

            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $row['teacher_has_image'];
                $teacherImageLink = $row['teacher_image_link'];
                $teacherAbb = $row['teacher_abb'];
                $schoolId = $row['school_id'];
                $teacherDescription = $school->getPrimeSchoolTitle($schoolId);

                $teacherUserPrimeId = $row['prime_id'];
                $teacherUserSubAccountType = $row['user_sub_account_type'];

                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);

                $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                $userId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                array_push($responseListOfTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherDescription,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb,
                    '7' => $teacherUserSubAccountType,
                    '8' => $userIsOnline,
                    '9' => $attendanceToday
                ));
            }

            if (isset($responseListOfTeachers)) {
                return $responseListOfTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolTeachers($selectId)
    {
        try {
            $teacher = new teacher();
            $attendance = new attendance();
            $employees = new employees();
            $user = new user();

            $isDeleted = 0;
            $queryListOfTeachers = "SELECT teacher_id,teacher_has_image,teacher_image_link,teacher_abb
            , prime_id, user_sub_account_type FROM prime_teachers where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY date_created DESC;";
            $responseListOfTeachers = array();

            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $row['teacher_has_image'];
                $teacherImageLink = $row['teacher_image_link'];
                $teacherAbb = $row['teacher_abb'];
                $teacherDescription = $teacher->getTeacherSubjectListFromTeacherId($teacherId);

                $teacherUserPrimeId = $row['prime_id'];
                $teacherUserSubAccountType = $row['user_sub_account_type'];

                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);

                $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                $userId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                array_push($responseListOfTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherDescription,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb,
                    '7' => $teacherUserSubAccountType,
                    '8' => $userIsOnline,
                    '9' => $attendanceToday
                ));
            }

            if (isset($responseListOfTeachers)) {
                return $responseListOfTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectClassTeachers($selectId)
    {
        try {
            $teacher = new teacher();

            $isDeleted = 0;
            $queryListOfTeachers = "SELECT teacher_id FROM school_class_teachers where is_deleted = $isDeleted 
            and school_class_id = $selectId ORDER BY date_created DESC;";
            $responseListOfTeachers = array();

            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherDescription = "";

                array_push($responseListOfTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherDescription,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb
                ));
            }

            if (isset($responseListOfTeachers)) {
                return $responseListOfTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectDivisionTeachers($selectId)
    {
        try {
            $teacher = new teacher();
            $isDeleted = 0;
            $queryListOfTeachers = "SELECT DISTINCT teacher_id FROM school_div_teachers where is_deleted = $isDeleted 
            and school_div_id = $selectId;";
            $responseListOfTeachers = array();

            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherDescription = "";

                array_push($responseListOfTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherDescription,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb
                ));
            }

            if (isset($responseListOfTeachers)) {
                return $responseListOfTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolClassTeachers($selectId)
    {
        try {
            $teacher = new teacher();
            $division = new division();

            $isDeleted = 0;
            $queryListOfTeachers = "SELECT teacher_id, school_div_id FROM class_teacher where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY date_created DESC;";
            $responseListOfTeachers = array();

            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherDescription = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                array_push($responseListOfTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherDescription,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb
                ));
            }

            if (isset($responseListOfTeachers)) {
                return $responseListOfTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherSubjects($teacherId)
    {
        try {
            $subject = new subject();
            $isDeleted = 0;
            $queryListOfTeachersSubjects = "SELECT subject_id FROM subject_teachers where teacher_id = $teacherId 
            and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfTeachersSubjects = array();

            $resultListOfTeachersSubjects = mysqli_query($this->con, $queryListOfTeachersSubjects);
            while ($row = mysqli_fetch_array($resultListOfTeachersSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                array_push($responseListOfTeachersSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectHasImage,
                    '4' => $subjectImageLink,
                    '5' => $subjectAbb
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['2'], $b['2']);
            }

            usort($responseListOfTeachersSubjects, 'compare_name');

            if (isset($responseListOfTeachersSubjects)) {
                return $responseListOfTeachersSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherSchoolDivSubjects($teacherId)
    {
        try {
            $subject = new subject();
            $division = new division();

            $isDeleted = 0;
            $queryListOfTeachersSchoolDivisionSubjects = "SELECT subject_id, school_div_id FROM school_div_teachers where teacher_id = $teacherId 
            and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfTeachersSchoolDivisionSubjects = array();

            $resultListOfTeachersSchoolDivisionSubjects = mysqli_query($this->con, $queryListOfTeachersSchoolDivisionSubjects);
            while ($row = mysqli_fetch_array($resultListOfTeachersSchoolDivisionSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                array_push($responseListOfTeachersSchoolDivisionSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectHasImage,
                    '4' => $subjectImageLink,
                    '5' => $subjectAbb,
                    '6' => $schoolDivId,
                    '7' => $divisionName,
                    '8' => $divisionHasImage,
                    '9' => $divisionImageLink,
                    'a' => $divisionAbb
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['7'], $b['7']);
            }

            usort($responseListOfTeachersSchoolDivisionSubjects, 'compare_name');

            if (isset($responseListOfTeachersSchoolDivisionSubjects)) {
                return $responseListOfTeachersSchoolDivisionSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherClasses($teacherId)
    {
        try {
            $classes = new classes();

            $isDeleted = 0;
            $queryListOfTeachersSchoolClasses = "SELECT school_class_id FROM school_class_teachers where teacher_id = $teacherId 
            and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfTeachersSchoolClasses = array();

            $resultListOfTeachersSchoolClasses = mysqli_query($this->con, $queryListOfTeachersSchoolClasses);
            while ($row = mysqli_fetch_array($resultListOfTeachersSchoolClasses)) {
                $schoolClassId = $row['school_class_id'];
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                if ($classHasImage > 0) {
                    $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                } else {
                    $classImageLink = "";
                }

                array_push($responseListOfTeachersSchoolClasses, array(
                    '1' => $schoolClassId,
                    '2' => $className,
                    '3' => $classHasImage,
                    '4' => $classImageLink,
                    '5' => $classAbb
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['2'], $b['2']);
            }

            usort($responseListOfTeachersSchoolClasses, 'compare_name');

            if (isset($responseListOfTeachersSchoolClasses)) {
                return $responseListOfTeachersSchoolClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addSchoolDivSubjectTeacher($schoolDivId, $subjectId, $teacherId, $schoolId)
    {
        if ($this->schoolDivSubjectTeacherExistsFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId)) {
            $schoolDivSubjectTeacherId = $this->getSchoolDivSubjectTeacherIdFromSchoolDivIdSubjectIdAndTeacherId($schoolDivId, $subjectId, $teacherId);
            $isDeleted = $this->getIsDeletedFromSchoolDivSubjectTeacherId($schoolDivSubjectTeacherId);
            if ($isDeleted > 0) {
                $newIsDeleted = 0;
                if ($this->setIsDeletedFromSchoolDivSubjectTeacherId($newIsDeleted, $schoolDivSubjectTeacherId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO school_div_teachers (school_id, teacher_id, subject_id,school_div_id,
                is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $stmt->bind_param("iiiiiss", $schoolId, $teacherId, $subjectId, $schoolDivId, $isDeleted, $dateCreated, $dateCreated);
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
    }

    public function timetableAndAttendanceTeacher($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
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
            $employees = new employees();
            $holiday = new holiday();
            $exam = new exam();

            $result = array();
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);

            $todayTimetableTeacher = $timetable->todayTimetableTeacher($userPrimeId, $userAccountId, $userSubAccountType);
            $todayAttendanceTeacher = $attendance->todayAttendanceEmployee($schoolId, $employeeId, $userPrimeId,
                $userAccountId, $userSubAccountType);

            $weeksAttendanceTeacher = $attendance->weeksAttendanceEmployee($schoolId, $employeeId, $userPrimeId, $userAccountId, $userSubAccountType);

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
            $dateMonday = $dateMonday->format("Y-m-d");
            $weekStart = $dateMonday;
            $weekStart = new DateTime($weekStart);

            $dateSunday = new DateTime($todayDate);
            $dateSunday->setISODate($year, $week, 7);
            $dateSunday = $dateSunday->format("Y-m-d");
            $weekEnd = $dateSunday;
            $weekEnd = new DateTime($weekEnd);

            $weekAttendanceTitle = "Week no - " . $week . "\n" . $weekStart->format("jS M") . " to " . $weekEnd->format("jS M");

            $result['1'] = $todayTimetableTeacher; // t_and_a_timetable
            $result['2'] = $todayAttendanceTeacher; // t_and_a_today_attendance
            $result['3'] = $weeksAttendanceTeacher; // t_and_a_weeks_attendance
            $result['4'] = $nextHolidayUser; // t_and_a_next_holiday
            $result['5'] = $nextExamUser; // t_and_a_next_exam
            $result['6'] = $listOfBirthdaysToday; // t_and_a_birthdays
            $result['7'] = $isHoliday; // is_holiday
            $result['8'] = $weekAttendanceTitle; // week_attendance_title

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

    public function selectSubjectTeachers($selectId)
    {
        try {
            $teacher = new teacher();
            $isDeleted = 0;
            $queryListOfTeachers = "SELECT teacher_id FROM subject_teachers where is_deleted = $isDeleted 
            and subject_id = $selectId ORDER BY date_created DESC;";
            $responseListOfTeachers = array();

            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherDescription = "";

                array_push($responseListOfTeachers, array(
                    '1' => $teacherId,
                    '2' => $teacherName,
                    '3' => $teacherDescription,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb
                ));
            }

            if (isset($responseListOfTeachers)) {
                return $responseListOfTeachers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM school_div_teachers 
            WHERE school_div_teacher_id = ?;");
            $stmt->bind_param("i", $schoolDivTeacherId);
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

    public function getSchoolDivIdFromSchoolDivTeacherId($schoolDivTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM school_div_teachers 
            WHERE school_div_teacher_id = ?;");
            $stmt->bind_param("i", $schoolDivTeacherId);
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

    private function teacherWasDeletedRemoveTraces($teacherId)
    {
        try {
            $news = new news();
            $news->removeTeacherAllNewsAuthoriser($teacherId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSkypeIdFromTeacherId($teacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT skype_id FROM prime_teachers WHERE teacher_id = ?;");
            $stmt->bind_param("i", $teacherId);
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

    private function setTeacherEmailAddressFromTeacherId($teacherEmailAddress, $teacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_teachers SET teacher_email_address = ?, 
            date_modified = ? WHERE teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $teacherEmailAddress, $dateModified, $teacherId);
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
}

