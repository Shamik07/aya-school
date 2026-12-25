<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class staff
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'school.php';
        require_once 'employees.php';
        require_once 'medicalEmergency.php';
        require_once 'subscription.php';
        require_once 'holiday.php';
        require_once 'contacts.php';
        require_once 'chat.php';
        require_once 'notifications.php';
        require_once 'attendance.php';
        require_once 'settings.php';
        require_once 'schoolBus.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
        /*
         * Staff - Nothing
         * StaffTypeA - HR
         * StaffTypeB - Attendance
         * StaffTypeC - Salary
         * StaffTypeD - All
         * */
    }

    public function getIndividualStaff($staffId)
    {
        try {
            $user = new user();
            $school = new school();
            $employee = new employees();
            $medicalInformation = new medicalEmergency();

            $responseListOfPrimeStaff = array();

            $queryListOfPrimeStaff = "SELECT staff_id, employee_id,  school_id, user_sub_account_type,
            staff_receive_sms_notification, staff_activate_app, staff_first_name,
            staff_middle_name, staff_last_name, staff_abb, staff_has_image,
            staff_image_link, staff_phone_number, staff_email_address, 
            staff_local_address, medical_information_is_uploaded, staff_job_title,
            staff_qualification, staff_bio, staff_since, is_public,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_created, date_modified, is_deleted, skype_id
            FROM prime_staff where staff_id = $staffId limit 1;";
            $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
            while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                $staffId = $row['staff_id'];
                $employeeId = $row['employee_id'];
                $schoolId = $row['school_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $staffReceiveSmsNotification = $row['staff_receive_sms_notification'];
                $staffActivateApp = $row['staff_activate_app'];
                $staffFirstName = $row['staff_first_name'];

                $staffMiddleName = $row['staff_middle_name'];
                $staffLastName = $row['staff_last_name'];
                $staffAbb = $row['staff_abb'];
                $staffHasImage = $row['staff_has_image'];

                $staffImageLink = $row['staff_image_link'];
                $staffPhoneNumber = $row['staff_phone_number'];
                $staffEmailAddress = $row['staff_email_address'];
                $staffLocalAddress = $row['staff_local_address'];

                $medicalInformationIsUploaded = $row['medical_information_is_uploaded'];
                $staffJobTitle = $row['staff_job_title'];
                $staffQualification = $row['staff_qualification'];
                $staffBio = $row['staff_bio'];
                $staffSince = $row['staff_since'];

                $isPublic = $row['is_public'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $isDeleted = $row['is_deleted'];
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

                $employeeDateOfBirth = new DateTime($employeeDateOfBirth);
                $employeeDateOfBirth = $employeeDateOfBirth->format('d-m-Y');

                $staffSince = new DateTime($staffSince);
                $staffSince = $staffSince->format('d-m-Y');

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                if ($medicalInformationIsUploaded > 0) {
                    $familyDoctorName = $medicalInformation->getFamilyDoctorNameFromEmployeeId($employeeId);
                    $familyDoctorPhoneNumber = $medicalInformation->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                    $bloodGroup = $medicalInformation->getBloodGroupFromEmployeeId($employeeId);
                    $allergies = $medicalInformation->getAllergiesFromEmployeeId($employeeId);
                    $specialNeeds = $medicalInformation->getSpecialNeedsFromEmployeeId($employeeId);
                    $emergencyContactName = $medicalInformation->getEmergencyContactNameFromEmployeeId($employeeId);
                    $emergencyContactNumber = $medicalInformation->getEmergencyContactNameFromEmployeeId($employeeId);
                } else {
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

                $responseListOfPrimeStaff = array(
                    '1' => $staffId,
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

                    'r' => $staffFirstName,
                    's' => $staffMiddleName,
                    't' => $staffLastName,
                    'u' => $staffAbb,
                    'v' => $staffJobTitle,
                    'w' => $staffHasImage,
                    'x' => $staffImageLink,
                    'y' => $staffPhoneNumber,
                    'z' => $staffEmailAddress,
                    'a1' => $staffLocalAddress,
                    'a2' => $employeeSex,

                    'a3' => $isPublic,
                    'a4' => $staffQualification,
                    'a5' => $staffBio,
                    'a6' => $staffSince,

                    'a7' => $medicalInformationIsUploaded,
                    'a8' => $familyDoctorName,
                    'a9' => $familyDoctorPhoneNumber,
                    'b1' => $bloodGroup,
                    'b2' => $allergies,
                    'b3' => $specialNeeds,
                    'b4' => $emergencyContactName,
                    'b5' => $emergencyContactNumber,

                    'b6' => $staffReceiveSmsNotification,
                    'b7' => $staffActivateApp,

                    'b8' => $isDeleted,

                    'b9' => $createdByUserName,
                    'c1' => $createdByUserHasImage,
                    'c2' => $createdByUserImageLink,
                    'c3' => $createdByUserAbb,
                    'c4' => $createdByUserSubAccountType,
                    'c5' => $dateCreated,
                    'c6' => $dateModified,

                    'c7' => $employeeDateOfBirth,
                    'c8' => $employeeId,
                    'c9' => $skypeId
                );
            }

            if (isset($responseListOfPrimeStaff)) {
                return $responseListOfPrimeStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function selectStaff($schoolId)
    {
        try {
            $isDeleted = 0;
            $queryListOfPrimeStaff = "SELECT staff_id, prime_id, user_sub_account_type,
            staff_first_name, staff_last_name, staff_abb, staff_has_image,
            staff_image_link, staff_job_title
            FROM prime_staff where school_id = $schoolId and
            is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeStaff = array();
            $user = new user();
            $attendance = new attendance();
            $employees = new employees();

            $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
            while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                $staffId = $row['staff_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $staffFirstName = $row['staff_first_name'];
                $staffLastName = $row['staff_last_name'];
                $staffHasImage = $row['staff_has_image'];
                if ($staffHasImage > 0) {
                    $staffImageLink = $row['staff_image_link'];
                    $staffAbb = "";
                } else {
                    $staffImageLink = "";
                    $staffAbb = $row['staff_abb'];
                }

                $staffJobTitle = $row['staff_job_title'];

                $userName = $staffFirstName . " " . $staffLastName;

                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                    $staffId, $userSubAccountType);

                $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                array_push($responseListOfPrimeStaff, array(
                    '1' => $staffId,
                    '2' => $userName,
                    '3' => $staffJobTitle,
                    '4' => $staffHasImage,
                    '5' => $staffImageLink,
                    '6' => $staffAbb,
                    '7' => $userSubAccountType,
                    '8' => $userIsOnline,
                    '9' => $attendanceToday
                ));
            }

            if (isset($responseListOfPrimeStaff)) {
                return $responseListOfPrimeStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_staff WHERE staff_id = ?;");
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

    public function getUserSubAccountTypeFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_staff WHERE staff_id = ?;");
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

    public function getStaffHasImageFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_has_image FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffHasImage);
                $stmt->fetch();
                $stmt->close();
                return $staffHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffImageLinkFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_image_link FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffImageLink);
                $stmt->fetch();
                $stmt->close();
                return $staffImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffFirstNameFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_first_name FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffFirstName);
                $stmt->fetch();
                $stmt->close();
                return $staffFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffMiddleNameFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_middle_name FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $staffMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffLastNameFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_last_name FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffLastName);
                $stmt->fetch();
                $stmt->close();
                return $staffLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffNameFromStaffId($userAccountId)
    {
        try {
            $staffFirstName = $this->getStaffFirstNameFromStaffId($userAccountId);
            $staffLastName = $this->getStaffLastNameFromStaffId($userAccountId);
            $staffMiddleName = substr($this->getStaffMiddleNameFromStaffId($userAccountId), 0, 1);

            return $staffFirstName . " " . $staffMiddleName . " " . $staffLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffFullNameFromStaffId($userAccountId)
    {
        try {
            $staffFirstName = $this->getStaffFirstNameFromStaffId($userAccountId);
            $staffLastName = $this->getStaffLastNameFromStaffId($userAccountId);
            $staffMiddleName = $this->getStaffMiddleNameFromStaffId($userAccountId);

            return $staffFirstName . " " . $staffMiddleName . " " . $staffLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffAbbFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_abb FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffAbb);
                $stmt->fetch();
                $stmt->close();
                return $staffAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffEmailAddressFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_email_address FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $staffEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffPhoneNumberFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_phone_number FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $staffPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffLocalAddressFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_local_address FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $staffLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffId);
                $stmt->fetch();
                $stmt->close();
                return $staffId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_id, user_sub_account_type, employee_id, school_id, 
            staff_job_title,staff_receive_sms_notification,staff_first_name,staff_middle_name,
            staff_last_name,staff_abb,staff_phone_number,staff_email_address,staff_has_image,staff_image_link,
            contacts_set FROM prime_staff WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffId, $userSubAccountType, $employeeId, $schoolId, $staffJobTitle, $staffReceiveSmsNotification,
                    $staffFirstName, $staffMiddleName, $staffLastName, $staffAbb, $staffPhoneNumber, $staffEmailAddress, $staffHasImage, $staffImageLink,
                    $contactsSet);
                $stmt->fetch();
                $user = array();

                $subscription = new subscription();
                $holiday = new holiday();
                $employees = new employees();
                $schoolBus = new schoolBus();

                $todayDate = getTodayDate();

                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                $trackEmployeeLocationDuringWorkingHours = $subscription->getTrackEmployeeLocationDuringWorkingHoursFromSubscriptionClientId($subscriptionClientId);
                $userHasHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $staffId, $userSubAccountType);
                $hasSupervisor = $employees->getHasSupervisorFromEmployeeId($employeeId);

                $user["track_location"] = false;

                if ($trackEmployeeLocationDuringWorkingHours > 0) {
                    if ($userHasHoliday) {
                        /*Do nothing*/
                    } else {
                        $timeRightNow = getServerTimeComplete();
                        $timeRightNow = strtotime($timeRightNow);

                        $startTime = $employees->getShiftStartTimeFromEmployeeId($employeeId);
                        $startTime = strtotime($todayDate . " " . $startTime);

                        $endTime = $employees->getShiftEndTimeFromEmployeeId($employeeId);
                        $endTime = strtotime($todayDate . " " . $endTime);

                        if ($startTime <= $timeRightNow && $timeRightNow <= $endTime) {
                            $user["track_location"] = true;
                        } else {
                            /*Do nothing*/
                        }
                    }
                } else {
                    /*Do nothing*/
                }

                $isBusDriver = 0;
                $schoolBusId = 0;
                $schoolBusDriverId = 0;

                if ($userHasHoliday) {
                    /*Do nothing*/
                } else {
                    if ($schoolBus->checkIfStaffIdExistsNonDeletedInFromSchoolBusDrivers($staffId)) {
                        $isBusDriver = 1;
                        $schoolBusId = $schoolBus->getNonDeletedSchoolBusIdFromStaffId($staffId);
                        $schoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromStaffId($staffId);
                        $useBusDriverLocation = $schoolBus->getUseBusDriverLocationFromSchoolBusId($schoolBusId);
                        if ($useBusDriverLocation > 0) {
                            $user["track_location"] = true;
                        }
                    }
                }

                $user["user_prime_id"] = (int) $userPrimeId;
                $user["staff_id"] = (int) $staffId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["employee_id"] = (int) $employeeId;
                $user["school_id"] = (int) $schoolId;
                $user["staff_job_title"] = (string) $staffJobTitle;
                $user["staff_receive_sms_notification"] = (int) $staffReceiveSmsNotification;
                $user["staff_first_name"] = (string) $staffFirstName;
                $user["staff_middle_name"] = (string) $staffMiddleName;
                $user["staff_last_name"] = (string) $staffLastName;
                $user["staff_abb"] = (string) $staffAbb;
                $user["staff_phone_number"] = (string) $staffPhoneNumber;
                $user["staff_email_address"] = (string) $staffEmailAddress;
                $user["staff_has_image"] = (int) $staffHasImage;
                $user["staff_image_link"] = (string) $staffImageLink;
                $user["contacts_set"] = (int) $contactsSet;
                $user["has_supervisor"] = (int) $hasSupervisor;
                $user["is_bus_driver"] = (int) $isBusDriver;
                $user["school_bus_id"] = (int) $schoolBusId;
                $user["school_bus_driver_id"] = (int) $schoolBusDriverId;

                $initial = new contacts();
                $initial->makeStaffContacts($staffId, $userPrimeId, $userSubAccountType);

                $settings = new settings();
                $settings->initializeStaffSettings($staffId);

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

    public function listOfAllStaff($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();

            $responseListOfPrimeStaff = array();

            $queryListOfPrimeStaff = "SELECT staff_id, school_id, prime_id, user_sub_account_type,
            staff_receive_sms_notification, staff_activate_app, staff_first_name,
            staff_middle_name, staff_last_name, staff_abb, staff_has_image,
            staff_image_link, staff_job_title, date_created 
            FROM prime_staff where is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
            while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                $staffId = $row['staff_id'];
                $schoolId = $row['school_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $staffReceiveSmsNotification = $row['staff_receive_sms_notification'];
                $staffActivateApp = $row['staff_activate_app'];

                $staffFirstName = $row['staff_first_name'];
                $staffMiddleName = $row['staff_middle_name'];
                $staffLastName = $row['staff_last_name'];
                $staffAbb = $row['staff_abb'];
                $staffHasImage = $row['staff_has_image'];
                $staffImageLink = $row['staff_image_link'];
                $staffJobTitle = $row['staff_job_title'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeStaff, array(
                    '1' => $staffId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $staffJobTitle,
                    '6' => $staffFirstName . " " . $staffMiddleName . " " . $staffLastName,
                    '7' => $staffAbb,
                    '8' => $staffHasImage,
                    '9' => $staffImageLink,
                    'a' => $staffReceiveSmsNotification,
                    'b' => $staffActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimeStaff)) {
                return $responseListOfPrimeStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolStaff($isDeleted, $schoolId)
    {
        try {
            $queryListOfPrimeStaff = "SELECT staff_id, prime_id, staff_abb, staff_has_image, staff_image_link,
            staff_phone_number, staff_phone_number, staff_email_address, staff_job_title, user_sub_account_type
            FROM prime_staff where school_id = $schoolId and is_deleted = $isDeleted ORDER BY staff_first_name ASC;";
            $responseListOfPrimeStaff = array();
            $user = new user();
            $staff = new staff();

            $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
            while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                $staffId = $row['staff_id'];
                $userPrimeId = $row['prime_id'];
                $staffAbb = $row['staff_abb'];
                $staffHasImage = $row['staff_has_image'];
                $staffImageLink = $row['staff_image_link'];
                $staffPhoneNumber = $row['staff_phone_number'];
                $staffEmailAddress = $row['staff_email_address'];
                $staffJobTitle = $row['staff_job_title'];

                $staffUserSubAccountType = $row['user_sub_account_type'];

                $staffName = $staff->getStaffNameFromStaffId($staffId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                array_push($responseListOfPrimeStaff, array(
                    '1' => $staffId,
                    '2' => $staffName,
                    '3' => $staffPhoneNumber,
                    '4' => $staffEmailAddress,
                    '5' => $staffAbb,
                    '6' => $staffJobTitle,
                    '7' => $staffHasImage,
                    '8' => $staffImageLink,
                    '9' => $userIsOnline,
                    'a' => $staffUserSubAccountType
                ));
            }

            if (isset($responseListOfPrimeStaff)) {
                return $responseListOfPrimeStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPrimeIdFromStaffId($staffId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $staffId);
            if ($stmt->execute()) {
                $stmt->bind_result($userPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $userPrimeId;
            } else {
                $stmt->close();
                return FALSE;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return FALSE;
        }
    }

    public function createStaffEmployeeMedicalInformation($schoolId, $staffUserSubAccountType, $staffHasImage, $staffImageLink, $staffAbb,
                                                          $staffFirstName, $staffMiddleName, $staffLastName,
                                                          $staffEmailAddress, $staffPhoneNumber, $staffLocalAddress,
                                                          $staffReceiveSmsNotification, $staffActivateApp, $isPublic,
                                                          $staffJobTitle, $staffQualification, $staffBio, $staffSince,
                                                          $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                                          $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                                          $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                                          $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                                          $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                                          $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        $user = new user();
        /* Check user exists from email */
        if ($user->userExistFromEmailId($staffEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($staffEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $staffUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($staffUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $staffUserPrimeId);
                    $isStaff = 0;
                } else {
                    $isStaff = $user->getNonDeletedIsStaffFromUserPrimeId($staffUserPrimeId);
                }

                if ($isStaff > 0) {
                    /*Two staff cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $staffUserSubAccountType, $staffUserSubAccountType, $staffAbb,
                    $staffFirstName, $staffMiddleName, $staffLastName, $employeeSex, $schoolId,
                    $dateOfBirth, $staffHasImage, $staffImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $staffUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $staffFirstName . " " . $staffMiddleName . " " . $staffLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($staffHasImage > 0) {
                $userGoogleProfilePic = $staffImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($staffEmailAddress, $name, $staffPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)) {
                $userId = $user->getUserIdFromEmailId($staffEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $staffUserSubAccountType, $staffUserSubAccountType, $staffAbb,
                    $staffFirstName, $staffMiddleName, $staffLastName, $employeeSex, $schoolId,
                    $dateOfBirth, $staffHasImage, $staffImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {

                    $staffUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        $user->setSexFromUserPrimeId($employeeSex, $staffUserPrimeId);

        /* Create Staff */
        $contactsSet = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_staff (prime_id, user_sub_account_type, school_id, 
            staff_has_image, staff_image_link, staff_abb, staff_first_name, staff_middle_name, 
            staff_last_name, staff_email_address, staff_phone_number, staff_local_address,
            staff_receive_sms_notification, staff_activate_app,staff_job_title,
            contacts_set,is_public,staff_qualification,staff_bio,staff_since,medical_information_is_uploaded,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, date_modified, employee_id, skype_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $employeeTempId = null;

            $staffSince = new DateTime($staffSince);
            $staffSince = $staffSince->format('Y-m-d');

            $stmt->bind_param("isiissssssssiisiisssiiiisssis",
                $staffUserPrimeId, $staffUserSubAccountType,
                $schoolId, $staffHasImage, $staffImageLink,
                $staffAbb, $staffFirstName, $staffMiddleName, $staffLastName, $staffEmailAddress, $staffPhoneNumber,
                $staffLocalAddress, $staffReceiveSmsNotification, $staffActivateApp, $staffJobTitle,
                $contactsSet, $isPublic, $staffQualification, $staffBio, $staffSince, $medicalInformationIsUploaded,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                $dateCreated, $dateCreated, $employeeTempId, $skypeId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $staffId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeStaffSettings($staffId);

                if ($staffActivateApp > 0) {
                    $chat = new chat();
                    $chat->addFixedChatsStaff($staffId, $schoolId);

                    $contacts = new contacts();
                    $contacts->makeStaffContacts($staffId, $staffUserPrimeId, $staffUserSubAccountType);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInStaffWelcomeSmsAndEmail($staffId, $schoolId, $staffUserPrimeId, $staffUserSubAccountType,
                        $staffFirstName, $staffLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($staffReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInStaffSmsWelcomeSms($staffId, $schoolId, $staffUserPrimeId, $staffUserSubAccountType,
                            $staffFirstName, $staffLastName, $schoolTitle);
                    }
                }

                $employees = new employees();
                if ($employees->createEmployee($staffUserPrimeId, $staffId, $staffUserSubAccountType, $schoolId,
                    $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                    $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $dateOfBirth)
                ) {
                    $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($staffUserPrimeId, $staffId, $staffUserSubAccountType);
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

                $this->notifyAllStaffsOfNewStaffAddition($staffId, $schoolId, $staffFirstName, $staffLastName);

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

    public function updateStaffEmployeeMedicalInformation($staffId, $staffUserSubAccountType, $staffHasImage, $staffImageLink, $staffAbb,
                                                          $staffFirstName, $staffMiddleName, $staffLastName,
                                                          $staffEmailAddress, $staffPhoneNumber, $staffLocalAddress,
                                                          $staffReceiveSmsNotification, $staffActivateApp, $isPublic,
                                                          $staffJobTitle, $staffQualification, $staffBio, $staffSince,
                                                          $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                                          $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                                          $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                                          $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                                          $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                                          $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        try {
            $user = new user();
            $employees = new employees();
            $staff = new staff();

            $currentStaffEmail = $this->getStaffEmailAddressFromStaffId($staffId);
            $schoolId = $this->getSchoolIdFromStaffId($staffId);
            $currentStaffIsDeleted = $this->getIsDeletedFromStaffId($staffId);
            $currentStaffActivateApp = $this->getStaffActivateAppFromStaffId($staffId);
            $currentStaffReceiveSmsNotification = $this->getStaffReceiveSmsNotificationFromStaffId($staffId);
            $currentStaffUserSubAccountType = $this->getUserSubAccountTypeFromStaffId($staffId);
            $currentStaffUserPrimeId = $this->getUserPrimeIdFromStaffId($staffId);
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($currentStaffUserPrimeId, $staffId, $currentStaffUserSubAccountType);

            if ($currentStaffIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($this->setIsDeletedFromStaffId($isDeleted, $staffId)) {
                        $staffUserPrimeId = $staff->getUserPrimeIdFromStaffId($staffId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($staffUserPrimeId);

                        $employees->setIsDeletedFromEmployeeId($isDeleted, $employeeId);
                        $contactsSet = $this->getContactsSetFromStaffId($staffId);
                        if ($contactsSet > 0) {
                            $newContactsSet = 0;
                            $this->setContactsSetFromStaffId($newContactsSet, $staffId);
                        }
                        return true;
                    } else {
                        return false;
                    }
                }
            }


            if (strcasecmp($currentStaffEmail, $staffEmailAddress) == 0) {
                $staffUserPrimeId = $this->getUserPrimeIdFromStaffId($staffId);

                $currentStaffSex = $user->getPrimeUserSex($staffUserPrimeId);
                if (strcasecmp($currentStaffSex, $employeeSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($employeeSex, $staffUserPrimeId);
                    $employees->setEmployeeSexFromEmployeeId($employeeSex, $employeeId);
                }

                $stmt = $this->con->prepare("UPDATE prime_staff SET user_sub_account_type = ?,
                staff_has_image = ?,staff_image_link = ?,staff_abb = ?,staff_first_name = ?,staff_middle_name = ?,
                staff_last_name = ?,staff_email_address = ?,staff_phone_number = ?,staff_local_address = ?,staff_receive_sms_notification = ?,
                staff_activate_app = ?,staff_job_title = ?,is_public = ?,staff_qualification = ?,staff_bio = ?,staff_since = ?,
                medical_information_is_uploaded = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, skype_id = ?
                WHERE prime_staff.staff_id = ?;");
                $dateModified = getServerTimeComplete();

                $staffSince = new DateTime($staffSince);
                $staffSince = $staffSince->format('Y-m-d');

                $stmt->bind_param("sissssssssiisisssiiiisssi", $staffUserSubAccountType, $staffHasImage, $staffImageLink,
                    $staffAbb, $staffFirstName, $staffMiddleName, $staffLastName, $staffEmailAddress, $staffPhoneNumber, $staffLocalAddress,
                    $staffReceiveSmsNotification, $staffActivateApp, $staffJobTitle, $isPublic, $staffQualification, $staffBio, $staffSince, $medicalInformationIsUploaded,
                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $skypeId, $staffId);
                if ($stmt->execute()) {
                    $stmt->close();

                    if ($currentStaffActivateApp > 0) {
                        /* Do nothing */
                        if ($staffActivateApp == 0) {
                            $contacts = new contacts();
                            $contacts->removeOldContacts($staffId, $staffUserPrimeId, $staffUserSubAccountType);
                        }
                    } else {
                        if ($staffActivateApp > 0) {
                            $chat = new chat();
                            $chat->addFixedChatsStaff($staffId, $schoolId);

                            $contacts = new contacts();
                            $contacts->makeStaffContacts($staffId, $staffUserPrimeId, $staffUserSubAccountType);

                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInStaffWelcomeSmsAndEmail($staffId, $schoolId, $staffUserPrimeId, $staffUserSubAccountType,
                                $staffFirstName, $staffLastName, $schoolTitle);
                        }
                    }

                    if ($currentStaffReceiveSmsNotification > 0) {
                        /* Do nothing */
                    } else {
                        if ($staffReceiveSmsNotification > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInStaffSmsWelcomeSms($staffId, $schoolId, $staffUserPrimeId, $staffUserSubAccountType,
                                $staffFirstName, $staffLastName, $schoolTitle);
                        }
                    }

                    /* Update employee */
                    $employees->updateEmployee($employeeId, $staffId, $staffUserPrimeId, $staffUserSubAccountType, $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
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
                if ($user->userExistFromEmailId($staffEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($staffEmailAddress);
                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        $staffUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($staffUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $staffUserPrimeId);
                            $isStaff = 0;
                        } else {
                            $isStaff = $user->getNonDeletedIsStaffFromUserPrimeId($staffUserPrimeId);
                        }

                        if ($isStaff > 0) {
                            /*Two staff cannot have the same email id*/
                            return false;
                        } else {
                            $this->setUserPrimeIdFromStaffId($staffUserPrimeId, $staffId);
                            $this->setStaffEmailAddressFromStaffId($staffEmailAddress, $staffId);

                            if ($this->updateStaffEmployeeMedicalInformation($staffId, $staffUserSubAccountType, $staffHasImage, $staffImageLink, $staffAbb,
                                $staffFirstName, $staffMiddleName, $staffLastName,
                                $staffEmailAddress, $staffPhoneNumber, $staffLocalAddress,
                                $staffReceiveSmsNotification, $staffActivateApp, $isPublic,
                                $staffJobTitle, $staffQualification, $staffBio, $staffSince,
                                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
                            ) {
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
                        if ($user->createNonInitializedUserPrime($userId, $staffUserSubAccountType, $staffUserSubAccountType, $staffAbb,
                            $staffFirstName, $staffMiddleName, $staffLastName, $employeeSex, $schoolId,
                            $dateOfBirth, $staffHasImage, $staffImageLink,
                            $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $staffUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromStaffId($staffUserPrimeId, $staffId);
                            $this->setStaffEmailAddressFromStaffId($staffEmailAddress, $staffId);

                            if ($this->updateStaffEmployeeMedicalInformation($staffId, $staffUserSubAccountType, $staffHasImage, $staffImageLink, $staffAbb,
                                $staffFirstName, $staffMiddleName, $staffLastName,
                                $staffEmailAddress, $staffPhoneNumber, $staffLocalAddress,
                                $staffReceiveSmsNotification, $staffActivateApp, $isPublic,
                                $staffJobTitle, $staffQualification, $staffBio, $staffSince,
                                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)) {
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                } else {
                    $name = $staffFirstName . " " . $staffMiddleName . " " . $staffLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($staffHasImage > 0) {
                        $userGoogleProfilePic = $staffImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($staffEmailAddress, $name, $staffPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)) {
                        $userId = $user->getUserIdFromEmailId($staffEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $staffUserSubAccountType, $staffUserSubAccountType, $staffAbb,
                            $staffFirstName, $staffMiddleName, $staffLastName, $employeeSex, $schoolId,
                            $dateOfBirth, $staffHasImage, $staffImageLink,
                            $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $staffUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromStaffId($staffUserPrimeId, $staffId);
                            $this->setStaffEmailAddressFromStaffId($staffEmailAddress, $staffId);

                            if ($this->updateStaffEmployeeMedicalInformation($staffId, $staffUserSubAccountType, $staffHasImage, $staffImageLink, $staffAbb,
                                $staffFirstName, $staffMiddleName, $staffLastName,
                                $staffEmailAddress, $staffPhoneNumber, $staffLocalAddress,
                                $staffReceiveSmsNotification, $staffActivateApp, $isPublic,
                                $staffJobTitle, $staffQualification, $staffBio, $staffSince,
                                $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
                            ) {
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

    public function getIsDeletedFromStaffId($staffId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $staffId);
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

    private function setIsDeletedFromStaffId($isDeleted, $staffId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_staff SET is_deleted = ?, date_modified = ? WHERE staff_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $staffId);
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

    public function getStaffActivateAppFromStaffId($staffId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_activate_app FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $staffId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $staffActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffReceiveSmsNotificationFromStaffId($staffId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_receive_sms_notification FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $staffId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $staffReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffJobTitleFromStaffId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_job_title FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffJobTitle);
                $stmt->fetch();
                $stmt->close();
                return $staffJobTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeStaff($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE prime_id = ? 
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

    private function setUserPrimeIdFromStaffId($staffUserPrimeId, $staffId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_staff SET prime_id = ?, date_modified = ? WHERE staff_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $staffUserPrimeId, $dateModified, $staffId);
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

    private function getContactsSetFromStaffId($staffId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contacts_set FROM prime_staff WHERE staff_id = ?;");
            $stmt->bind_param("i", $staffId);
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

    public function setContactsSetFromStaffId($contactsSet, $staffId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_staff SET contacts_set = ?, date_modified = ? WHERE staff_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $staffId);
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

    private function notifyAllStaffsOfNewStaffAddition($staffId, $schoolId, $staffFirstName, $staffLastName)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_staff_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $this->getStaffHasImageFromStaffId($staffId);
        $jobTitle = $this->getStaffJobTitleFromStaffId($staffId);

        if ($hasImage > 0) {
            $imageLink = $this->getStaffImageLinkFromStaffId($staffId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $staffFirstName . " " . $staffLastName . " has just joined " . $schoolTitle . " as a staff - New staff addition";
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
        $queryListOfSchoolStaff = "select prime_id, staff_id, user_sub_account_type 
        from prime_staff where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolStaff = mysqli_query($this->con, $queryListOfSchoolStaff);
        while ($row = mysqli_fetch_array($resultListOfSchoolStaff)) {
            $staffUserPrimeId = $row['prime_id'];
            $staffUserAccountId = $row['staff_id'];
            $staffUserSubAccountType = $row['user_sub_account_type'];
            $staffUserUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $staffUserUserId,
                $userIsPrime, $staffUserPrimeId, $staffUserAccountId,
                $staffUserSubAccountType);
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

    public function setEmployeeIdFromStaffId($staffId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_staff SET employee_id = ?,date_modified = ? WHERE prime_staff.staff_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $employeeId, $dateModified, $staffId);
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

    public function selectNonBusStaff($selectId, $schoolId)
    {
        try {
            $user = new user();
            $attendance = new attendance();
            $employees = new employees();
            $schoolBus = new schoolBus();

            if ($schoolBus->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($selectId)) {
                $schoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromSchoolBusId($selectId);
                $currentStaffId = $schoolBus->getStaffIdFromSchoolBusDriverId($schoolBusDriverId);
            } else {
                $currentStaffId = 0;
            }

            $responseListOfPrimeStaff = array();

            $isDeleted = 0;
            $queryListOfPrimeStaff = "SELECT staff_id, prime_id, user_sub_account_type,
            staff_first_name, staff_last_name, staff_abb, staff_has_image,
            staff_image_link, staff_job_title
            FROM prime_staff where school_id = $schoolId and
            is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
            while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                $staffId = $row['staff_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $staffFirstName = $row['staff_first_name'];
                $staffLastName = $row['staff_last_name'];
                $staffHasImage = $row['staff_has_image'];
                if ($staffHasImage > 0) {
                    $staffImageLink = $row['staff_image_link'];
                    $staffAbb = "";
                } else {
                    $staffImageLink = "";
                    $staffAbb = $row['staff_abb'];
                }

                $staffJobTitle = $row['staff_job_title'];

                if ($currentStaffId == $staffId) {
                    /*Do nothing*/
                } else {
                    if ($schoolBus->checkIfStaffIdExistsNonDeletedInFromSchoolBusDrivers($staffId)) {
                        $schoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromStaffId($staffId);
                        $schoolBusId = $schoolBus->getSchoolBusIdFromSchoolBusDriverId($schoolBusDriverId);
                        $schoolBusName = $schoolBus->getBusNameFromSchoolBusId($schoolBusId);
                        $staffJobTitle = $staffJobTitle . "\nCurrently driver for bus - " . $schoolBusName;
                    }

                    $userName = $staffFirstName . " " . $staffLastName;

                    $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId,
                        $staffId, $userSubAccountType);

                    $attendanceToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                    $userId = $user->getUserIdFromPrimeId($userPrimeId);
                    if ($user->isUserOnline($userId)) {
                        $userIsOnline = 1;
                    } else {
                        $userIsOnline = 0;
                    }

                    array_push($responseListOfPrimeStaff, array(
                        '1' => $staffId,
                        '2' => $userName,
                        '3' => $staffJobTitle,
                        '4' => $staffHasImage,
                        '5' => $staffImageLink,
                        '6' => $staffAbb,
                        '7' => $userSubAccountType,
                        '8' => $userIsOnline,
                        '9' => $attendanceToday
                    ));
                }
            }

            if (isset($responseListOfPrimeStaff)) {
                return $responseListOfPrimeStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setStaffEmailAddressFromStaffId($staffEmailAddress, $staffId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_staff SET staff_email_address = ?, 
            date_modified = ? WHERE staff_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $staffEmailAddress, $dateModified, $staffId);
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

