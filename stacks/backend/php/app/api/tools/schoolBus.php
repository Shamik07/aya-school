<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class schoolBus
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'student.php';
        require_once 'subscription.php';
        require_once 'staff.php';
        require_once 'holiday.php';
        require_once 'timetable.php';
        require_once 'location.php';
        require_once 'school.php';
        require_once 'employees.php';
        require_once 'notifications.php';
        require_once 'attendance.php';
        require_once 'division.php';
        require_once 'classes.php';
        require_once 'school.php';
        require_once 'general.php';
        require_once 'attendance.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createSchoolBus($schoolId, $busName, $isOperational, $hasDriver,
                                    $capacity, $modelName, $manufactureName, $dateOfManufacture, $useBusDriverLocation,
                                    $userPrimeId, $userAccountId, $userSubAccountType,
                                    $busHasImage, $busImageLink, $busAbb, $schoolBusDriverStaffId)
    {
        try {
            $lat = 0.0;
            $lan = 0.0;


            $stmt = $this->con->prepare("INSERT INTO school_bus (bus_name, is_operational, has_driver,
            capacity,use_bus_driver_location,manufacture_name,model_name,lat,lan,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,date_of_manufacture,
            bus_has_image,bus_image_link,bus_abb,school_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("siiiissddiiissssissi", $busName, $isOperational, $hasDriver,
                $capacity, $useBusDriverLocation, $manufactureName,
                $modelName, $lat, $lan, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $dateOfManufacture,
                $busHasImage, $busImageLink, $busAbb, $schoolId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $schoolBusId = mysqli_insert_id($this->con);

                $schoolBus = new schoolBus();

                $schoolBus->addRemoveSchoolBusSchoolDriver(
                    $schoolBusDriverStaffId, $schoolBusId, $schoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);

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

    public function updateSchoolBus($schoolBusId, $busName, $isOperational, $hasDriver,
                                    $capacity, $modelName, $manufactureName, $dateOfManufacture, $useBusDriverLocation,
                                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $busHasImage, $busImageLink, $busAbb, $schoolBusDriverStaffId, $schoolId)
    {
        try {

            $stmt = $this->con->prepare("UPDATE school_bus SET bus_name = ?, is_operational = ?, has_driver = ?, 
            capacity = ?, model_name = ?, manufacture_name = ?, 
            date_of_manufacture = ?, use_bus_driver_location = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,
            bus_has_image = ?, bus_image_link = ?, bus_abb = ? 
            WHERE school_bus.school_bus_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("siiisssiiiississi", $busName, $isOperational, $hasDriver,
                $capacity, $modelName, $manufactureName,
                $dateOfManufacture, $useBusDriverLocation,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                $dateModified, $busHasImage, $busImageLink, $busAbb,
                $schoolBusId);

            if ($stmt->execute()) {
                $schoolBus = new schoolBus();
                if ($schoolBus->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($schoolBusId)) {
                    $currentSchoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId);
                    $currentStaffId = $schoolBus->getStaffIdFromSchoolBusDriverId($currentSchoolBusDriverId);

                    if ($currentStaffId == $schoolBusDriverStaffId) {
                        /*Do nothing*/
                    } else {
                        $schoolBus->addRemoveSchoolBusSchoolDriver(
                            $schoolBusDriverStaffId, $schoolBusId, $schoolId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }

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

    public function getBusNameFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT bus_name FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($busName);
                $stmt->fetch();
                $stmt->close();
                return $busName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUseBusDriverLocationFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT use_bus_driver_location FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($useBusDriverLocation);
                $stmt->fetch();
                $stmt->close();
                return $useBusDriverLocation;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLatFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($lat);
                $stmt->fetch();
                $stmt->close();
                return $lat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLanFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($lan);
                $stmt->fetch();
                $stmt->close();
                return $lan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsOperationalFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_operational FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOperational);
                $stmt->fetch();
                $stmt->close();
                return $isOperational;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getManufactureNameFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT manufacture_name FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($manufactureName);
                $stmt->fetch();
                $stmt->close();
                return $manufactureName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getModelNameFromSchoolBusId($schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT model_name FROM school_bus WHERE school_bus_id = ?");
            $stmt->bind_param("i", $schoolBusId);
            if ($stmt->execute()) {
                $stmt->bind_result($modelName);
                $stmt->fetch();
                $stmt->close();
                return $modelName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffIdFromSchoolBusDriverId($schoolBusDriverId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_id FROM school_bus_drivers WHERE school_bus_driver_id = ?;");
            $stmt->bind_param("i", $schoolBusDriverId);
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

    public function getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_bus_driver_id FROM school_bus_drivers WHERE school_bus_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolBusId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($isOperational);
                $stmt->fetch();
                $stmt->close();
                return $isOperational;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedSchoolBusIdFromStaffId($staffId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_bus_id FROM school_bus_drivers 
            WHERE staff_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $staffId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedSchoolBusDriverIdFromStaffId($staffId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_bus_driver_id FROM school_bus_drivers 
            WHERE staff_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $staffId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusDriverId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusDriverId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function mySchoolBus($schoolBusId, $schoolId, $userPrimeId,
                                $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();
        $subscription = new subscription();
        $staff = new staff();
        $holiday = new holiday();
        $timetable = new timetable();
        $location = new location();
        $todayDate = getTodayDate();
        $timeRightNow = getServerTimeComplete();
        $timeRightNow = strtotime($timeRightNow);

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);

        if ($holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $result["result"] = false;
            $result["message"] = "Student has a holiday";
        } else {
            $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
            $timetableStartTime = $timetable->getStartTimeFromTimetableId($timetableId);
            $timetableStartTimeStrtoTime = strtotime($timetableStartTime);

            $timetableStartTime = new DateTime($timetableStartTime);
            $timetableStartTime->modify('- 60 minutes');
            $timetableStartTime = $timetableStartTime->format('Y-m-d H:i:s.u');
            $timetableStartTime = strtotime($timetableStartTime);

            $timetableEndTime = $timetable->getEndTimeFromTimetableId($timetableId);
            $timetableEndTimeStrtoTime = strtotime($timetableEndTime);

            $timetableEndTime = new DateTime($timetableEndTime);
            $timetableEndTime->modify('+ 60 minutes');
            $timetableEndTime = $timetableEndTime->format('Y-m-d H:i:s.u');
            $timetableEndTime = strtotime($timetableEndTime);

            if (($timeRightNow >= $timetableStartTime && $timeRightNow <= $timetableStartTimeStrtoTime) ||
                ($timeRightNow <= $timetableEndTime && $timeRightNow >= $timetableEndTimeStrtoTime)) {
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                if ($subscription->getHasSchoolBusServiceFromSubscriptionClientId($subscriptionClientId) > 0) {
                    $schoolBusName = $this->getBusNameFromSchoolBusId($schoolBusId);
                    $result["bus_name"] = $schoolBusName;
                    if ($this->getIsOperationalFromSchoolBusId($schoolBusId) > 0) {
                        if ($this->getUseBusDriverLocationFromSchoolBusId($schoolBusId) > 0) {
                            $schoolBusDriverId = $this->getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId);
                            $staffId = $this->getStaffIdFromSchoolBusDriverId($schoolBusDriverId);
                            $staffUserPrimeId = $staff->getUserPrimeIdFromStaffId($staffId);
                            $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

                            $locationLat = $location->getLocationLatFromUserId($staffUserId);
                            $locationLan = $location->getLocationLanFromUserId($staffUserId);

                            $result["bus_lat"] = $locationLat;
                            $result["bus_lan"] = $locationLan;
                        } else {
                            $lat = $this->getLatFromSchoolBusId($schoolBusId);
                            $lan = $this->getLanFromSchoolBusId($schoolBusId);
                            $result["bus_lat"] = $lat;
                            $result["bus_lan"] = $lan;
                        }
                    } else {
                        $result["result"] = false;
                        $result["message"] = "Bus is not operational today";
                    }
                } else {
                    $result["result"] = false;
                    $result["message"] = "School does not have bus service";
                }
            } else {
                $result["result"] = false;
                $result["message"] = "Outside school working hours";
            }
        }
        return $result;
    }

    public function checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($schoolBusId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT school_bus_driver_id FROM school_bus_drivers WHERE school_bus_id = ? AND 
            is_deleted = ?;");
            $stmt->bind_param("ii", $schoolBusId, $isDeleted);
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

    public function checkIfStudentExitsNonDeletedInSchoolBusFromSchoolBusIdAndStudentId($schoolBusId, $studentId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT school_bus_student_id FROM school_bus_students WHERE school_bus_id = ? AND 
            is_deleted = ? AND student_id = ?;");
            $stmt->bind_param("iii", $schoolBusId, $isDeleted, $studentId);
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

    private function checkIfStaffIdExistsInFromSchoolBusDrivers($schoolBusId, $staffId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_bus_driver_id FROM school_bus_drivers WHERE school_bus_id = ? AND 
            staff_id = ?;");
            $stmt->bind_param("ii", $schoolBusId, $staffId);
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

    public function checkIfStaffIdExistsNonDeletedInFromSchoolBusDrivers($staffId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_bus_driver_id FROM school_bus_drivers
            WHERE is_deleted = ? AND staff_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $staffId);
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


    private function getSchoolBusDriverIdFromStaffIdAndSchoolBusId($staffId, $schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_bus_driver_id FROM school_bus_drivers WHERE school_bus_id = ? AND staff_id = ?;");
            $stmt->bind_param("ii", $schoolBusId, $staffId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusDriverId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusDriverId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromSchoolBusDriverId($isDeleted, $schoolBusDriverId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_bus_drivers SET is_deleted = ?,date_modified = ? 
            WHERE school_bus_drivers.school_bus_driver_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolBusDriverId);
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

    private function createSchoolBusDriver($schoolBusId, $schoolId, $staffId,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO school_bus_drivers (school_bus_id, staff_id, school_id,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iiiiiisss", $schoolBusId, $staffId, $schoolId, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function addRemoveSchoolBusSchoolDriver($staffId, $schoolBusId, $schoolId,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $subscription = new subscription();
        $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
        if ($subscription->getHasSchoolBusServiceFromSubscriptionClientId($subscriptionClientId) > 0) {
            if ($this->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($schoolBusId)) {
                $schoolBusDriverId = $this->getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId);
                $currentStaffId = $this->getStaffIdFromSchoolBusDriverId($schoolBusDriverId);
                if ($staffId == $currentStaffId) {
                    /*Remove bus driver*/
                    $isDeleted = 1;
                    if ($this->setIsDeletedFromSchoolBusDriverId($isDeleted, $schoolBusDriverId)) {
                        $this->notifyCurrentBusDriverOfRemoval($currentStaffId, $schoolBusId);
                        return true;
                    }else{
                        return false;
                    }
                } else {
                    $isDeleted = 1;
                    if ($this->setIsDeletedFromSchoolBusDriverId($isDeleted, $schoolBusDriverId)) {
                        $this->notifyCurrentBusDriverOfRemoval($currentStaffId, $schoolBusId);
                        if ($this->checkIfStaffIdExistsInFromSchoolBusDrivers($schoolBusId, $staffId)) {
                            $isDeleted = 0;
                            $schoolBusDriverId = $this->getSchoolBusDriverIdFromStaffIdAndSchoolBusId($staffId, $schoolBusId);
                            if ($this->setIsDeletedFromSchoolBusDriverId($isDeleted, $schoolBusDriverId)) {
                                $this->notifyBusDriverOfNewAppointment($staffId, $schoolBusId);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            if ($this->createSchoolBusDriver($schoolBusId, $schoolId, $staffId,
                                $userPrimeId, $userAccountId, $userSubAccountType)
                            ) {
                                $this->notifyBusDriverOfNewAppointment($staffId, $schoolBusId);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            } else {
                if ($this->checkIfStaffIdExistsInFromSchoolBusDrivers($schoolBusId, $staffId)) {
                    $isDeleted = 0;
                    $schoolBusDriverId = $this->getSchoolBusDriverIdFromStaffIdAndSchoolBusId($staffId, $schoolBusId);
                    if ($this->setIsDeletedFromSchoolBusDriverId($isDeleted, $schoolBusDriverId)) {
                        $this->notifyBusDriverOfNewAppointment($staffId, $schoolBusId);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    if ($this->createSchoolBusDriver($schoolBusId, $schoolId, $staffId,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $this->notifyBusDriverOfNewAppointment($staffId, $schoolBusId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public function listOfAllSchoolBuses($isDeleted)
    {
        try {
            $queryListOfAllSchoolBuses = "SELECT * FROM school_bus where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfAllSchoolBuses = array();
            $school = new school();
            $user = new user();

            $resultListOfAllSchoolBuses = mysqli_query($this->con, $queryListOfAllSchoolBuses);
            while ($row = mysqli_fetch_array($resultListOfAllSchoolBuses)) {
                $schoolBusId = $row['school_bus_id'];
                $schoolId = $row['school_id'];
                $busName = $row['bus_name'];
                $isOperational = $row['is_operational'];
                $hasDriver = $row['has_driver'];
                $capacity = $row['capacity'];
                $userBusDriverLocation = $row['user_bus_driver_location'];
                $manufactureName = $row['manufacture_name'];
                $modelName = $row['model_name'];
                $lat = $row['lat'];
                $lan = $row['lan'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateOfManufacture = $row['date_of_manufacture'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImage = $school->getPrimeSchoolImage($schoolId);

                array_push($responseListOfAllSchoolBuses, array(
                    'school_bus_id' => $schoolBusId,
                    'school_id' => $schoolId,
                    'bus_name' => $busName,
                    'is_operational' => $isOperational,
                    'has_driver' => $hasDriver,
                    'capacity' => $capacity,
                    'user_bus_driver_location' => $userBusDriverLocation,
                    'manufacture_name' => $manufactureName,
                    'model_name' => $modelName,
                    'lat' => $lat,
                    'lan' => $lan,
                    'school_title' => $schoolTitle,
                    'school_has_image' => $schoolHasImage,
                    'school_image' => $schoolImage,
                    'date_of_manufacture' => $dateOfManufacture,
                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfAllSchoolBuses)) {
                return $responseListOfAllSchoolBuses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolBuses($schoolId, $isDeleted)
    {
        try {
            $school = new school();
            $general = new general();

            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

            $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
            $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);

            $latX1 = $school->getLatX1FromGuestSchoolId($guestSchoolId);
            $lanX1 = $school->getLanX1FromGuestSchoolId($guestSchoolId);
            $x1 = $latX1 . " " . $lanX1;

            $latX2 = $school->getLatX2FromGuestSchoolId($guestSchoolId);
            $lanX2 = $school->getLanX2FromGuestSchoolId($guestSchoolId);
            $x2 = $latX2 . " " . $lanX2;

            $latX3 = $school->getLatX3FromGuestSchoolId($guestSchoolId);
            $lanX3 = $school->getLanX3FromGuestSchoolId($guestSchoolId);
            $x3 = $latX3 . " " . $lanX3;

            $latX4 = $school->getLatX4FromGuestSchoolId($guestSchoolId);
            $lanX4 = $school->getLanX4FromGuestSchoolId($guestSchoolId);
            $x4 = $latX4 . " " . $lanX4;

            $polygon = array($x1, $x2, $x3, $x4);

            $queryListOfAllSchoolBuses = "SELECT school_bus_id, bus_name, is_operational,
            has_driver, has_driver, capacity, use_bus_driver_location,manufacture_name,
            model_name, bus_abb, bus_has_image, bus_image_link, lat, lan, date_of_manufacture 
            FROM school_bus where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";
            $responseListOfAllSchoolBuses = array();
            $resultListOfAllSchoolBuses = mysqli_query($this->con, $queryListOfAllSchoolBuses);
            while ($row = mysqli_fetch_array($resultListOfAllSchoolBuses)) {
                $schoolBusId = $row['school_bus_id'];
                $busName = $row['bus_name'];
                $isOperational = $row['is_operational'];
                $hasDriver = $row['has_driver'];
                $capacity = $row['capacity'];
                $useBusDriverLocation = $row['use_bus_driver_location'];
                $manufactureName = $row['manufacture_name'];
                $modelName = $row['model_name'];
                $busAbb = $row['bus_abb'];
                $busHasImage = $row['bus_has_image'];
                $busImageLink = $row['bus_image_link'];

                $lat = $row['lat'];
                $lan = $row['lan'];

                $dateOfManufacture = $row['date_of_manufacture'];

                $dateOfManufactureTag = getTimeAgo($dateOfManufacture);

                $dateOfManufacture = new DateTime($dateOfManufacture);
                $dateOfManufacture = $dateOfManufacture->format('jS F l');
                $dateOfManufacture = $dateOfManufacture." or ".$dateOfManufactureTag;

                $point = array("x" => $lat, "y" => $lan);

                $userLocationTestResult = $general->pointInPolygon($point, $polygon);
                if ($userLocationTestResult) {
                    $isInsideSchool = 1;
                    $distanceTag = "";
                } else {
                    $isInsideSchool = 0;
                    $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $lat, $lan);
                }

                array_push($responseListOfAllSchoolBuses, array(
                    '1' => $schoolBusId,
                    '2' => $busName,
                    '3' => $modelName,
                    '4' => $manufactureName,
                    '5' => $isOperational,
                    '6' => $hasDriver,
                    '7' => $busHasImage,
                    '8' => $busImageLink,
                    '9' => $busAbb,
                    'a' => $capacity,

                    'b' => $useBusDriverLocation,
                    'c' => $lat,
                    'd' => $lan,
                    'e' => $distanceTag,
                    'f' => $dateOfManufacture,
                    'g' => $isInsideSchool
                ));
            }

            if (isset($responseListOfAllSchoolBuses)) {
                return $responseListOfAllSchoolBuses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolBusDrivers($isDeleted)
    {
        try {
            $queryListOfAllSchoolBusDrivers = "SELECT * FROM school_bus_drivers where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfAllSchoolBusDrivers = array();
            $user = new user();
            $school = new school();
            $staff = new staff();
            $resultListOfAllSchoolBusDrivers = mysqli_query($this->con, $queryListOfAllSchoolBusDrivers);
            while ($row = mysqli_fetch_array($resultListOfAllSchoolBusDrivers)) {
                $schoolBusDriverId = $row['school_bus_driver_id'];
                $schoolId = $row['school_id'];
                $schoolBusId = $row['school_bus_id'];
                $staffId = $row['staff_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $staffUserPrimeId = $staff->getUserPrimeIdFromStaffId($staffId);
                $staffUserSubAccountType = $staff->getUserSubAccountTypeFromStaffId($staffId);
                $manufactureName = $this->getManufactureNameFromSchoolBusId($schoolBusId);
                $modelName = $this->getModelNameFromSchoolBusId($schoolBusId);

                $staffUserName = $user->getOfficialUserName($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                $staffUserHasImage = $user->getOfficialUserHasPic($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                $staffUserImageLink = $user->getOfficialUserPic($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                $staffUserAbb = $user->getOfficialUserAbb($staffUserPrimeId, $staffId, $staffUserSubAccountType);

                array_push($responseListOfAllSchoolBusDrivers, array(
                    'school_bus_driver_id' => $schoolBusDriverId,
                    'staff_id' => $staffId,
                    'school_title' => $schoolTitle,
                    'manufacture_name' => $manufactureName,
                    'model_name' => $modelName,
                    'staff_name' => $staffUserName,
                    'staff_user_has_image' => $staffUserHasImage,
                    'staff_image_link' => $staffUserImageLink,
                    'staff_user_abb' => $staffUserAbb
                ));
            }

            if (isset($responseListOfAllSchoolBusDrivers)) {
                return $responseListOfAllSchoolBusDrivers;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolBusDrivers($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $staff = new staff();
            $employee = new employees();
            $attendance = new attendance();

            $responseListOfHeaders = array();
            $responseListOfSchoolBusDrivers = array();
            
            $queryListOfSchoolBuses = "SELECT bus_name FROM school_bus where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfSchoolBuses = mysqli_query($this->con, $queryListOfSchoolBuses);
            while ($row = mysqli_fetch_array($resultListOfSchoolBuses)) {
                $busName = $row['bus_name'];
                array_push($responseListOfHeaders, array(
                    '1' => $busName
                ));
            }

            $queryListOfSchoolBusDrivers = "SELECT school_bus_driver_id, school_bus_id, staff_id  
            FROM school_bus_drivers where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";
            $resultListOfSchoolBusDrivers = mysqli_query($this->con, $queryListOfSchoolBusDrivers);
            while ($row = mysqli_fetch_array($resultListOfSchoolBusDrivers)) {
                $schoolBusDriverId = $row['school_bus_driver_id'];
                $schoolBusId = $row['school_bus_id'];
                $staffId = $row['staff_id'];
                $busName = $this->getBusNameFromSchoolBusId($schoolBusId);
                $staffUserPrimeId = $staff->getUserPrimeIdFromStaffId($staffId);
                $staffUserSubAccountType = $staff->getUserSubAccountTypeFromStaffId($staffId);
                $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);
                $isOnline = $user->getUserOnlineFromUserId($staffUserId);
                $employeeId = $employee->getEmployeeIdFromUserAccountIdAndUserSubAccountType($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                $employeeIsPresentToday = $attendance->employeeDailyAttendanceForToday($employeeId);
                $staffUserName = $user->getOfficialUserName($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                $staffUserHasImage = $user->getOfficialUserHasPic($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                if($staffUserHasImage > 0){
                    $staffUserImageLink = $user->getOfficialUserPic($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                    $staffUserAbb = "";
                }else{
                    $staffUserImageLink = "";
                    $staffUserAbb = $user->getOfficialUserAbb($staffUserPrimeId, $staffId, $staffUserSubAccountType);
                }

                $phoneNumber = $staff->getStaffPhoneNumberFromStaffId($staffId);
                
                array_push($responseListOfSchoolBusDrivers, array(
                    '1' => $schoolBusId,
                    '2' => $busName,
                    '3' => $staffId,
                    '4' => $staffUserPrimeId,
                    '5' => $staffUserSubAccountType,
                    '6' => $isOnline,
                    '7' => $employeeIsPresentToday,
                    '8' => $staffUserName,
                    '9' => $staffUserHasImage,
                    'a' => $staffUserImageLink,
                    'b' => $staffUserAbb,
                    'c' => $phoneNumber
                ));
            }

            if (isset($responseListOfSchoolBusDrivers) ||
                isset($responseListOfHeaders)
            ) {
                $json = array('1' => $responseListOfSchoolBusDrivers,
                    '2' => $responseListOfHeaders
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

    public function listOfSchoolBusStudents($schoolBusId, $schoolId)
    {
        try {
            $isDeleted = 0;

            $user = new user();
            $student = new student();
            $classes = new classes();
            $division = new division();
            $attendance = new attendance();

            $responseListOfSchoolBusStudents = array();

            $queryListOfSchoolBusStudents = "SELECT student_id FROM school_bus_students where is_deleted = $isDeleted
            and school_bus_id = $schoolBusId and school_id = $schoolId ORDER BY date_created DESC;";

            $resultListOfSchoolBusStudents = mysqli_query($this->con, $queryListOfSchoolBusStudents);
            while ($row = mysqli_fetch_array($resultListOfSchoolBusStudents)) {
                $studentId = $row['student_id'];

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $student->getStudentUserSubAccountTypeFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                $isOnline = $user->getUserOnlineFromUserId($studentUserId);

                $studentUserName = $user->getOfficialUserName($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                $studentUserHasImage = $user->getOfficialUserHasPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                if ($studentUserHasImage > 0) {
                    $studentUserImageLink = $user->getOfficialUserPic($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                    $studentUserAbb = "";
                } else {
                    $studentUserImageLink = "";
                    $studentUserAbb = $user->getOfficialUserAbb($studentUserPrimeId, $studentId, $studentUserSubAccountType);
                }

                $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);
                $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $studentAddress = $student->getStudentLocalAddressFromStudentId($studentId);

                $studentAttendance = $attendance->studentDailyAttendanceForToday($studentId, $schoolId);

                array_push($responseListOfSchoolBusStudents, array(
                    '1' => $studentId,
                    '2' => $isOnline,
                    '3' => $studentUserName,
                    '4' => $studentUserHasImage,
                    '5' => $studentUserImageLink,
                    '6' => $studentUserAbb,

                    '7' => $className,
                    '8' => $divisionName,
                    '9' => $studentAddress,
                    'a' => $studentAttendance,
                    'b' => $studentUserSubAccountType
                ));
            }

            if (isset($responseListOfSchoolBusStudents)) {
                return $responseListOfSchoolBusStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyCurrentBusDriverOfRemoval($currentStaffId, $schoolBusId)
    {
        $school = new school();
        $user = new user();
        $staff = new staff();

        $typeId = "school_bus_driver_changes";
        $userIsPrime = true;

        $busName = $this->getBusNameFromSchoolBusId($schoolBusId);

        $staffUserPrimeId = $staff->getUserPrimeIdFromStaffId($currentStaffId);
        $staffUserSubAccountType = $staff->getUserSubAccountTypeFromStaffId($currentStaffId);
        $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($staffUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "You are no longer the bus driver of the bus " . $busName . " - School bus driver changes";
        $contentText = "The school " . $schoolTitle . " has made these changes.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $staffUserId,
            $userIsPrime, $staffUserPrimeId, $currentStaffId,
            $staffUserSubAccountType);
    }

    private function notifyBusDriverOfNewAppointment($staffId, $schoolBusId)
    {
        $school = new school();
        $user = new user();
        $staff = new staff();

        $typeId = "school_bus_driver_changes";
        $userIsPrime = true;

        $busName = $this->getBusNameFromSchoolBusId($schoolBusId);

        $staffUserPrimeId = $staff->getUserPrimeIdFromStaffId($staffId);
        $staffUserSubAccountType = $staff->getUserSubAccountTypeFromStaffId($staffId);
        $staffUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($staffUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "You have been assigned as the bus driver of the bus " . $busName . " - School bus driver changes";
        $contentText = "The school " . $schoolTitle . " has made these changes.";

        $messageHasImage = 0;
        $messageImageLink = "";

        $sendSms = false;

        $smsText = "";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $this->sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $staffUserId,
            $userIsPrime, $staffUserPrimeId, $staffId,
            $staffUserSubAccountType);
    }

    private function sendNotificationSimple($sendSms, $smsText, $typeId, $schoolId, $schoolTitle, $contentTitle,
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
        $largeIconAbb = "SC";
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "critical";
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

    public function getIndividualSchoolBus($schoolBusId)
    {
        try {
            $user = new user();
            $schoolBus = new schoolBus();
            $staff = new staff();

            $querySchoolBus = "select bus_name, bus_abb, bus_has_image, bus_image_link, is_operational, has_driver,
            capacity, use_bus_driver_location, manufacture_name,model_name, is_deleted,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_modified from school_bus where school_bus_id = $schoolBusId limit 1;";
            $responseSchoolBus = array();
            $resultSchoolBus = mysqli_query($this->con, $querySchoolBus);
            while ($row = mysqli_fetch_array($resultSchoolBus)) {
                $busName = $row['bus_name'];
                $busAbb = $row['bus_abb'];
                $busImageLink = $row['bus_image_link'];
                $busHasImage = $row['bus_has_image'];


                $isOperational = $row['is_operational'];
                $hasDriver = $row['has_driver'];
                $capacity = $row['capacity'];

                $useBusDriverLocation = $row['use_bus_driver_location'];

                $manufactureName = $row['manufacture_name'];
                $modelName = $row['model_name'];

                $isDeleted = $row['is_deleted'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                if ($schoolBus->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($schoolBusId)) {
                    $schoolBusDriverSelected = 1;
                    $schoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId);

                    $schoolBusDriverStaffId = $schoolBus->getStaffIdFromSchoolBusDriverId($schoolBusDriverId);
                    $schoolBusDriverStaffName = $staff->getStaffNameFromStaffId($schoolBusDriverStaffId);

                    $schoolBusDriverStaffHasImage = $staff->getStaffHasImageFromStaffId($schoolBusDriverStaffId);
                    if ($schoolBusDriverStaffHasImage > 0) {
                        $schoolBusDriverStaffImageLink = $staff->getStaffImageLinkFromStaffId($schoolBusDriverStaffId);
                        $schoolBusDriverStaffAbb = "";
                    } else {
                        $schoolBusDriverStaffImageLink = "";
                        $schoolBusDriverStaffAbb = $staff->getStaffAbbFromStaffId($schoolBusDriverStaffId);
                    }
                } else {
                    $schoolBusDriverSelected = 0;
                    $schoolBusDriverStaffId = 0;
                    $schoolBusDriverStaffName = "";
                    $schoolBusDriverStaffAbb = "";
                    $schoolBusDriverStaffHasImage = 0;
                    $schoolBusDriverStaffImageLink = "";
                }

                $responseSchoolBus = array(
                    '1' => $busName,
                    '2' => $busAbb,
                    '3' => $busHasImage,
                    '4' => $busImageLink,

                    '5' => $isOperational,
                    '6' => $hasDriver,
                    '7' => $capacity,
                    '8' => $useBusDriverLocation,
                    '9' => $manufactureName,
                    'a' => $modelName,

                    'b' => $schoolBusDriverSelected,
                    'c' => $schoolBusDriverStaffId,
                    'd' => $schoolBusDriverStaffName,
                    'e' => $schoolBusDriverStaffHasImage,
                    'f' => $schoolBusDriverStaffImageLink,
                    'g' => $schoolBusDriverStaffAbb,

                    'h' => $isDeleted,

                    'i' => $createdByUserName,
                    'j' => $createdByUserHasImage,
                    'k' => $createdByUserAbb,
                    'l' => $createdByUserImageLink,
                    'm' => $createdByUserSubAccountType,
                    'n' => $dateCreated,
                    'o' => $dateModified
                );
            }

            if (isset($responseSchoolBus)) {
                return $responseSchoolBus;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addRemoveSchoolBusStudent($studentId, $schoolBusId, $schoolId)
    {
        $subscription = new subscription();
        $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
        if ($subscription->getHasSchoolBusServiceFromSubscriptionClientId($subscriptionClientId) > 0) {
            if ($this->checkIfStudentExitsNonDeletedInSchoolBus($schoolBusId)) {
                $currentSchoolBusId = $this->getNonDeletedSchoolBusIdFromStudentId($studentId);
                $schoolBusStudentId = $this->getNonDeletedSchoolBusStudentIdFromStudentIdAndSchoolBusId($studentId,$schoolBusId);
                if ($schoolBusId == $currentSchoolBusId) {
                    $isDeleted = 1;
                    if($this->setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)){
                        return true;
                    }else{
                        return false;
                    }
                } else {
                    $isDeleted = 1;
                    if ($this->setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)) {
                        if ($this->checkIfStudentIdExistsInFromSchoolBusFromSchoolBusId($schoolBusId, $studentId)) {
                            $schoolBusStudentId = $this->getSchoolBusStudentIdFromStudentIdAndSchoolBusId($studentId,$schoolBusId);
                            $isDeleted = $this->getIsDeletedFromSchoolBusStudentId($schoolBusStudentId);
                            if($isDeleted > 0){
                                $isDeleted = 0;
                                if ($this->setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)) {
                                    $this->notifyStudentOfNewSchoolBus($studentId, $schoolBusId);
                                    return true;
                                }else{
                                    return false;
                                }
                            }else{
                                $isDeleted = 1;
                                if ($this->setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)) {
                                    return true;
                                }else{
                                    return false;
                                }
                            }
                        } else {
                            if ($this->createSchoolBusStudent($schoolBusId, $schoolId, $studentId)
                            ) {
                                $this->notifyStudentOfNewSchoolBus($studentId, $schoolBusId);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            } else {
                if ($this->checkIfStudentIdExistsInFromSchoolBusFromSchoolBusId($schoolBusId, $studentId)) {
                    $schoolBusStudentId = $this->getSchoolBusStudentIdFromStudentIdAndSchoolBusId($studentId,$schoolBusId);
                    $isDeleted = $this->getIsDeletedFromSchoolBusStudentId($schoolBusStudentId);
                    if($isDeleted > 0){
                        $isDeleted = 0;
                        if ($this->setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)) {
                            $this->notifyStudentOfNewSchoolBus($studentId, $schoolBusId);
                            return true;
                        }else{
                            return false;
                        }
                    }else{
                        $isDeleted = 1;
                        if ($this->setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)) {
                            return true;
                        }else{
                            return false;
                        }
                    }
                }else{
                    if ($this->createSchoolBusStudent($schoolBusId, $schoolId, $studentId)
                    ) {
                        $this->notifyStudentOfNewSchoolBus($studentId, $schoolBusId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } else {
            return false;
        }
    }

    private function checkIfStudentExitsNonDeletedInSchoolBus($studentId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT school_bus_id FROM school_bus_students WHERE student_id = ? AND 
            is_deleted = ?;");
            $stmt->bind_param("ii", $studentId, $isDeleted);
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

    private function getNonDeletedSchoolBusIdFromStudentId($studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_bus_id FROM school_bus_students 
            WHERE student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $studentId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNonDeletedSchoolBusStudentIdFromStudentIdAndSchoolBusId($studentId, $schoolBusId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_bus_student_id FROM school_bus_students 
            WHERE school_bus_id = ? AND student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $schoolBusId, $studentId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusStudentId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromSchoolBusStudentId($isDeleted, $schoolBusStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_bus_students SET is_deleted = ? 
            WHERE school_bus_students.school_bus_student_id = ?;");
            $stmt->bind_param("isi", $isDeleted, $schoolBusStudentId);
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

    private function createSchoolBusStudent($schoolBusId, $schoolId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO school_bus_students (school_bus_id, student_id, school_id,
            is_deleted, date_created) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iiiis", $schoolBusId, $studentId, $schoolId, $isDeleted,$dateCreated);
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

    private function notifyStudentOfNewSchoolBus($studentId, $schoolBusId)
    {
        $school = new school();
        $user = new user();
        $student = new student();

        $typeId = "school_bus_changes";
        $userIsPrime = true;

        $busName = $this->getBusNameFromSchoolBusId($schoolBusId);

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "You have been assigned a bus for your school commute. You will now use bus " . $busName . " - School bus changes";
        $contentText = "The school " . $schoolTitle . " has made these changes.";

        $sendSms = true;
        $smsText = $contentTitle." .".$contentText." - Sent by ".$schoolTitle.". From - Aya app";

        $guardianContentTitle = $studentName."'s has been assigned a new bus for school commute. Bus '". $busName . "' will now be used for school commute - School bus changes";
        $guardianContentText = "The school " . $schoolTitle . " has made these changes.";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $notificationHasImage = 0;
        $notificationImageLink = "";

        $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText,
            $guardianContentTitle,$guardianContentText,
            $hasLargeIcon, $largeIconLink, $notificationHasImage,
            $notificationImageLink, $studentUserId, $userIsPrime,
            $studentUserPrimeId, $studentId, $studentUserSubAccountType);
    }

    private function sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                                           $smsText, $contentTitle, $contentText,
                                                           $guardianContentTitle,$guardianContentText,
                                                           $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                           $notificationImageLink, $userId, $userIsPrime,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $guardian = new guardian();
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";

            $largeIconAbb = "SC";
            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "critical";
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
            $contentTitle = $guardianContentTitle;
            $contentText = $guardianContentText;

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

    private function checkIfStudentIdExistsInFromSchoolBusFromSchoolBusId($schoolBusId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_bus_student_id FROM school_bus_students WHERE student_id = ? AND 
            school_bus_id = ?;");
            $stmt->bind_param("ii", $studentId, $schoolBusId);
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

    private function getSchoolBusStudentIdFromStudentIdAndSchoolBusId($studentId, $schoolBusId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_bus_student_id FROM school_bus_students 
            WHERE school_bus_id = ? AND student_id = ?;");
            $stmt->bind_param("iii", $schoolBusId, $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusStudentId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromSchoolBusStudentId($schoolBusStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM school_bus_students 
            WHERE school_bus_student_id = ?;");
            $stmt->bind_param("i", $schoolBusStudentId);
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

    public function getSchoolBusIdFromSchoolBusDriverId($schoolBusDriverId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_bus_id FROM school_bus_drivers 
            WHERE school_bus_driver_id = ?");
            $stmt->bind_param("i", $schoolBusDriverId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolBusId);
                $stmt->fetch();
                $stmt->close();
                return $schoolBusId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolBus($schoolId)
    {
        try {
            $school = new school();
            $general = new general();
            $schoolBus = new schoolBus();
            $staff = new staff();

            $responseListOfAllSchoolBuses = array();

            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

            $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
            $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);

            $latX1 = $school->getLatX1FromGuestSchoolId($guestSchoolId);
            $lanX1 = $school->getLanX1FromGuestSchoolId($guestSchoolId);
            $x1 = $latX1 . " " . $lanX1;

            $latX2 = $school->getLatX2FromGuestSchoolId($guestSchoolId);
            $lanX2 = $school->getLanX2FromGuestSchoolId($guestSchoolId);
            $x2 = $latX2 . " " . $lanX2;

            $latX3 = $school->getLatX3FromGuestSchoolId($guestSchoolId);
            $lanX3 = $school->getLanX3FromGuestSchoolId($guestSchoolId);
            $x3 = $latX3 . " " . $lanX3;

            $latX4 = $school->getLatX4FromGuestSchoolId($guestSchoolId);
            $lanX4 = $school->getLanX4FromGuestSchoolId($guestSchoolId);
            $x4 = $latX4 . " " . $lanX4;

            $polygon = array($x1, $x2, $x3, $x4);

            $isDeleted = 0;
            $queryListOfAllSchoolBuses = "SELECT school_bus_id, bus_name, is_operational,
            bus_abb, bus_has_image, bus_image_link, lat, lan
            FROM school_bus where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";

            $resultListOfAllSchoolBuses = mysqli_query($this->con, $queryListOfAllSchoolBuses);
            while ($row = mysqli_fetch_array($resultListOfAllSchoolBuses)) {
                $schoolBusId = $row['school_bus_id'];
                $busName = $row['bus_name'];
                $isOperational = $row['is_operational'];
                $busAbb = $row['bus_abb'];
                $busHasImage = $row['bus_has_image'];
                $busImageLink = $row['bus_image_link'];

                $lat = $row['lat'];
                $lan = $row['lan'];

                if($isOperational > 0){
                    $busTag = "Non-operational";
                }else{
                    $busTag = "Operational";
                }

                if($schoolBus->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($schoolBusId)){
                    $schoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId);
                    $staffId = $schoolBus->getStaffIdFromSchoolBusDriverId($schoolBusDriverId);
                    $driverName = $staff->getStaffNameFromStaffId($staffId);

                    $busTag = $busTag."\n"."Driver - ".$driverName;
                }

                $point = array("x" => $lat, "y" => $lan);

                $userLocationTestResult = $general->pointInPolygon($point, $polygon);
                if ($userLocationTestResult) {
                    $distanceTag = "School";
                } else {
                    $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $lat, $lan);
                }

                $busTag = $busTag."\n"."Location - ".$distanceTag;

                array_push($responseListOfAllSchoolBuses, array(
                    '1' => $schoolBusId,
                    '2' => $busName,
                    '3' => $busTag,
                    '4' => $busHasImage,
                    '5' => $busImageLink,
                    '6' => $busAbb,
                    '7' => "SchoolAdmin"
                ));
            }

            if (isset($responseListOfAllSchoolBuses)) {
                return $responseListOfAllSchoolBuses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllSchoolBus()
    {
        try {
            $school = new school();
            $general = new general();
            $schoolBus = new schoolBus();
            $staff = new staff();

            $responseListOfAllSchoolBuses = array();

            $isDeleted = 0;
            $queryListOfAllSchoolBuses = "SELECT school_bus_id, bus_name, is_operational,
            bus_abb, bus_has_image, bus_image_link, lat, lan, school_id
            FROM school_bus where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfAllSchoolBuses = mysqli_query($this->con, $queryListOfAllSchoolBuses);
            while ($row = mysqli_fetch_array($resultListOfAllSchoolBuses)) {
                $schoolBusId = $row['school_bus_id'];
                $busName = $row['bus_name'];
                $isOperational = $row['is_operational'];
                $busAbb = $row['bus_abb'];
                $busHasImage = $row['bus_has_image'];
                $busImageLink = $row['bus_image_link'];

                $lat = $row['lat'];
                $lan = $row['lan'];

                $schoolId = $row['school_id'];

                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

                $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);

                $latX1 = $school->getLatX1FromGuestSchoolId($guestSchoolId);
                $lanX1 = $school->getLanX1FromGuestSchoolId($guestSchoolId);
                $x1 = $latX1 . " " . $lanX1;

                $latX2 = $school->getLatX2FromGuestSchoolId($guestSchoolId);
                $lanX2 = $school->getLanX2FromGuestSchoolId($guestSchoolId);
                $x2 = $latX2 . " " . $lanX2;

                $latX3 = $school->getLatX3FromGuestSchoolId($guestSchoolId);
                $lanX3 = $school->getLanX3FromGuestSchoolId($guestSchoolId);
                $x3 = $latX3 . " " . $lanX3;

                $latX4 = $school->getLatX4FromGuestSchoolId($guestSchoolId);
                $lanX4 = $school->getLanX4FromGuestSchoolId($guestSchoolId);
                $x4 = $latX4 . " " . $lanX4;

                $polygon = array($x1, $x2, $x3, $x4);

                if($isOperational > 0){
                    $busTag = "Non-operational";
                }else{
                    $busTag = "Operational";
                }

                if($schoolBus->checkIfSchoolBusHasNonDeletedBusDriverFromSchoolBusId($schoolBusId)){
                    $schoolBusDriverId = $schoolBus->getNonDeletedSchoolBusDriverIdFromSchoolBusId($schoolBusId);
                    $staffId = $schoolBus->getStaffIdFromSchoolBusDriverId($schoolBusDriverId);
                    $driverName = $staff->getStaffNameFromStaffId($staffId);

                    $busTag = $busTag."\n"."Driver - ".$driverName;
                }

                $point = array("x" => $lat, "y" => $lan);

                $userLocationTestResult = $general->pointInPolygon($point, $polygon);
                if ($userLocationTestResult) {
                    $distanceTag = "School";
                } else {
                    $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $lat, $lan);
                }

                $busTag = $busTag."\n"."Location - ".$distanceTag;

                array_push($responseListOfAllSchoolBuses, array(
                    '1' => $schoolBusId,
                    '2' => $busName,
                    '3' => $busTag,
                    '4' => $busHasImage,
                    '5' => $busImageLink,
                    '6' => $busAbb,
                    '7' => "SchoolAdmin"
                ));
            }

            if (isset($responseListOfAllSchoolBuses)) {
                return $responseListOfAllSchoolBuses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

}

