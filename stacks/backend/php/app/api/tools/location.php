<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class location
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'attendance.php';
        require_once 'school.php';
        require_once 'general.php';
        require_once 'student.php';
        require_once 'timetable.php';
        require_once 'division.php';
        require_once 'employees.php';
        require_once 'general.php';
        require_once 'classes.php';
        require_once 'holiday.php';
        require_once 'guardian.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    public function getLocationLatFromUserId($userId)
    {
        try {
            $queryListOfUserLocationLat = "SELECT location_lat FROM location_log WHERE user_id = $userId 
            ORDER BY date_created DESC LIMIT 1;";
            $iterator = 0;
            $locationLat = 0.0;
            $resultListOfUserLocationLat = mysqli_query($this->con, $queryListOfUserLocationLat);
            while ($row = mysqli_fetch_array($resultListOfUserLocationLat)) {
                if ($iterator == 0) {
                    $locationLat = $row['location_lat'];
                }
                $iterator++;
            }
            return $locationLat;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLocationLanFromUserId($userId)
    {
        try {
            $queryListOfUserLocationLan = "SELECT location_lan FROM location_log WHERE user_id = $userId 
            ORDER BY date_created DESC LIMIT 1;";
            $iterator = 0;
            $locationLan = 0.0;
            $resultListOfUserLocationLan = mysqli_query($this->con, $queryListOfUserLocationLan);
            while ($row = mysqli_fetch_array($resultListOfUserLocationLan)) {
                if ($iterator == 0) {
                    $locationLan = $row['location_lan'];
                }
                $iterator++;
            }
            return $locationLan;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLastDateCreatedLocationFromUserId($userId)
    {
        try {
            $queryListOfUserLocationDate = "SELECT date_created FROM location_log WHERE user_id = $userId 
            ORDER BY date_created DESC LIMIT 1;";
            $iterator = 0;
            $dateCreated = "";
            $resultListOfUserLocationDate = mysqli_query($this->con, $queryListOfUserLocationDate);
            while ($row = mysqli_fetch_array($resultListOfUserLocationDate)) {
                if ($iterator == 0) {
                    $dateCreated = $row['date_created'];
                }
                $iterator++;
            }
            return $dateCreated;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsLocation($schoolId)
    {
        try {
            $isDeleted = 0;
            $studentIsExpected = 1;

            $user = new user();
            $attendance = new attendance();
            $school = new school();
            $general = new general();
            $student = new student();
            $timetable = new timetable();
            $division = new division();
            $classes = new classes();
            $holiday = new holiday();
            $location = new location();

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

            $timeRightNow = getServerTimeComplete();
            $todayDate = getTodayDate();

            $responseListOfStudentsLocations = array();

            $queryListOfSchoolDailyAttendance = "SELECT attendance_daily_id,school_div_id FROM attendance_daily WHERE school_id = $schoolId 
            AND is_deleted = $isDeleted AND attendance_time_start <= '$timeRightNow' AND attendance_time_end >= '$timeRightNow';";

            $resultListOfSchoolDailyAttendance = mysqli_query($this->con, $queryListOfSchoolDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfSchoolDailyAttendance)) {
                $attendanceDailyId = $row['attendance_daily_id'];
                $schoolDivId = $row['school_div_id'];
                if ($division->getTrackStudentLocationDuringSchoolHoursFromSchoolDivId($schoolDivId) > 0) {
                    $timetableId = $attendance->getTimetableIdFromAttendanceDailyId($attendanceDailyId);
                    $numberOfLectures = $timetable->getNumberOfLecturesFromTimetableId($timetableId);
                    $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

                    $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                    $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $classDivisionTag = "Class - " . $className . ", Division - " . $divisionName;

                    $queryListOfStudentsDailyAttendance = "select student_id,student_is_present, student_is_late 
                    from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId 
                    and is_deleted = $isDeleted and student_is_expected = $studentIsExpected order by date_created asc;";
                    $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
                    while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                        $studentId = $row['student_id'];
                        $studentIsPresent = $row['student_is_present'];
                        $studentIsLate = $row['student_is_late'];

                        $studentName = $student->getStudentNameFromStudentId($studentId);
                        $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                        $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                        $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                        $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                        $studentLat = $location->getLocationLatFromUserId($studentUserId);
                        $studentLan = $location->getLocationLanFromUserId($studentUserId);

                        $point = array("x" => $studentLat, "y" => $studentLan);

                        $userLocationTestResult = $general->pointInPolygon($point, $polygon);
                        if ($userLocationTestResult) {
                            $isInsideSchool = 1;
                            $distanceTag = "";
                        } else {
                            $isInsideSchool = 0;
                            $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $studentLat, $studentLan);
                        }

                        $attendanceTag = "n";
                        if ($holiday->getStudentHasHolidayFromDate($todayDate, $studentId, $schoolId)) {
                            $attendanceTag = "h"; /*Holiday*/
                        } else {
                            if ($studentIsPresent > 0) {
                                if ($studentIsLate > 0) {
                                    $attendance = 2;
                                } else {
                                    $attendance = 1;
                                }
                            } else {
                                $attendance = 0;
                            }

                            if ($attendanceTaken > 0) {
                                switch ($attendance) {
                                    case 0: {
                                        $attendanceTag = "a"; /*Absent*/
                                    }
                                        break;

                                    case 1: {
                                        $attendanceTag = "p"; /*Present*/
                                    }
                                        break;

                                    case 2: {
                                        $attendanceTag = "l"; /*Late*/
                                    }
                                        break;
                                }
                            } else {
                                $attendanceTag = "n";
                            }
                        }

                        switch ($numberOfLectures) {
                            case 0: {
                                $attendanceStudentLectureTag1 = "0";
                                $attendanceStudentLectureTag2 = "0";
                                $attendanceStudentLectureTag3 = "0";
                                $attendanceStudentLectureTag4 = "0";
                                $attendanceStudentLectureTag5 = "0";
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 1: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = "0";
                                $attendanceStudentLectureTag3 = "0";
                                $attendanceStudentLectureTag4 = "0";
                                $attendanceStudentLectureTag5 = "0";
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 2: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = "0";
                                $attendanceStudentLectureTag4 = "0";
                                $attendanceStudentLectureTag5 = "0";
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 3: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = "0";
                                $attendanceStudentLectureTag5 = "0";
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 4: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = "0";
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 5: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 6: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                                $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 7: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                                $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                                $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 8: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                                $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                                $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                                $attendanceStudentLectureTag8 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 9: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                                $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                                $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                                $attendanceStudentLectureTag8 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                                $attendanceStudentLectureTag9 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 9);
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;

                            case 10: {
                                $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                                $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                                $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                                $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                                $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                                $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                                $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                                $attendanceStudentLectureTag8 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                                $attendanceStudentLectureTag9 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 9);
                                $attendanceStudentLectureTag10 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 10);
                            }
                                break;

                            default: {
                                $attendanceStudentLectureTag1 = "0";
                                $attendanceStudentLectureTag2 = "0";
                                $attendanceStudentLectureTag3 = "0";
                                $attendanceStudentLectureTag4 = "0";
                                $attendanceStudentLectureTag5 = "0";
                                $attendanceStudentLectureTag6 = "0";
                                $attendanceStudentLectureTag7 = "0";
                                $attendanceStudentLectureTag8 = "0";
                                $attendanceStudentLectureTag9 = "0";
                                $attendanceStudentLectureTag10 = "0";
                            }
                                break;
                        }

                        array_push($responseListOfStudentsLocations, array(
                            '1' => $attendanceStudentLectureTag1,
                            '2' => $attendanceStudentLectureTag2,
                            '3' => $attendanceStudentLectureTag3,
                            '4' => $attendanceStudentLectureTag4,
                            '5' => $attendanceStudentLectureTag5,
                            '6' => $attendanceStudentLectureTag6,
                            '7' => $attendanceStudentLectureTag7,
                            '8' => $attendanceStudentLectureTag8,
                            '9' => $attendanceStudentLectureTag9,
                            'a' => $attendanceStudentLectureTag10,
                            'b' => $isInsideSchool,
                            'c' => $attendanceTag,
                            'd' => $studentIsExpected,
                            'e' => $studentName,
                            'f' => $studentHasImage,
                            'g' => $studentImageLink,
                            'h' => $studentAbb,
                            'i' => $studentRollNumber,
                            'j' => $studentUserSubAccountType,
                            'k' => $attendanceTaken,
                            'l' => $numberOfLectures,
                            'm' => $studentId,
                            'n' => $distanceTag,
                            'o' => $classDivisionTag,
                            'p' => $studentLat,
                            'q' => $studentLan
                        ));
                    }
                }
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['e'], $b['e']);
            }

            usort($responseListOfStudentsLocations, 'compare_name');

            if (isset($responseListOfStudentsLocations)) {
                return $responseListOfStudentsLocations;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEmployeesLocation($schoolId)
    {
        try {
            $isDeleted = 0;
            $employee = new employees();
            $user = new user();
            $attendance = new attendance();
            $school = new school();
            $general = new general();
            $holiday = new holiday();
            $location = new location();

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

            $todayDate = getTodayDate();
            $responseListOfEmployeesLocations = array();

            $attendanceDayTag = getTodayDate();
            $attendanceDayTag = new DateTime($attendanceDayTag);

            $attendanceDayTag1 = $attendanceDayTag;
            $attendanceDayTag1->modify('-1 day');
            $attendanceDayTag1 = $attendanceDayTag1->format('Y-m-d');

            $attendanceDayTag2 = $attendanceDayTag;
            $attendanceDayTag2->modify('-2 day');
            $attendanceDayTag2 = $attendanceDayTag2->format('Y-m-d');

            $attendanceDayTag3 = $attendanceDayTag;
            $attendanceDayTag3->modify('-3 day');
            $attendanceDayTag3 = $attendanceDayTag3->format('Y-m-d');

            $attendanceDayTag4 = $attendanceDayTag;
            $attendanceDayTag4->modify('-4 day');
            $attendanceDayTag4 = $attendanceDayTag4->format('Y-m-d');

            $attendanceDayTag5 = $attendanceDayTag;
            $attendanceDayTag5->modify('-5 day');
            $attendanceDayTag5 = $attendanceDayTag5->format('Y-m-d');

            $attendanceDayTag6 = $attendanceDayTag;
            $attendanceDayTag6->modify('-6 day');
            $attendanceDayTag6 = $attendanceDayTag6->format('Y-m-d');

            $attendanceDayTag7 = $attendanceDayTag;
            $attendanceDayTag7->modify('-7 day');
            $attendanceDayTag7 = $attendanceDayTag7->format('Y-m-d');

            $attendanceDayTag8 = $attendanceDayTag;
            $attendanceDayTag8->modify('-8 day');
            $attendanceDayTag8 = $attendanceDayTag8->format('Y-m-d');

            $attendanceDayTag9 = $attendanceDayTag;
            $attendanceDayTag9->modify('-9 day');
            $attendanceDayTag9 = $attendanceDayTag9->format('Y-m-d');

            $attendanceDayTag10 = $attendanceDayTag;
            $attendanceDayTag10->modify('-10 day');
            $attendanceDayTag10 = $attendanceDayTag10->format('Y-m-d');

            $isLive = 1;

            $queryListOfSchoolDailyAttendance = "SELECT employee_attendance_daily_id,attendance_taken FROM employee_attendance_daily 
            WHERE school_id = $schoolId AND is_deleted = $isDeleted AND attendance_date = '$todayDate';";
            $resultListOfSchoolDailyAttendance = mysqli_query($this->con, $queryListOfSchoolDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfSchoolDailyAttendance)) {
                $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                $attendanceTaken = $row['attendance_taken'];

                $queryListOfSchoolDailyAttendanceEmployees = "SELECT employee_list_daily_attendance_id,employee_id,is_present,is_expected 
                ,is_pending,is_late FROM employee_list_daily_attendance WHERE employee_attendance_daily_id = $employeeAttendanceDailyId 
                AND is_deleted = $isDeleted AND is_live = $isLive;";
                $resultListOfSchoolDailyAttendanceEmployees = mysqli_query($this->con, $queryListOfSchoolDailyAttendanceEmployees);
                while ($row = mysqli_fetch_array($resultListOfSchoolDailyAttendanceEmployees)) {
                    $employeeListDailyAttendanceId = $row['employee_list_daily_attendance_id'];
                    $isPending = $row['is_pending'];
                    $employeeId = $row['employee_id'];
                    $isPresent = $row['is_present'];
                    $isExpected = $row['is_expected'];
                    $isLate = $row['is_late'];

                    $shiftStartTime = $employee->getShiftStartTimeFromEmployeeId($employeeId);
                    $shiftStartTime = new DateTime($shiftStartTime);
                    $shiftStartTimeTimeAgo = $shiftStartTime->format('Y-m-d H:i:s');
                    if ($isLive > 0) {
                        $shiftStartTimeTimeAgo = getTimeAgo($shiftStartTimeTimeAgo);
                    } else {
                        if ($isPending > 0) {
                            $shiftStartTimeTimeAgo = getTimeAgo($shiftStartTimeTimeAgo);
                        } else {
                            if ($attendanceTaken > 0) {
                                $shiftStartTimeTimeAgo = getTimeAgo($shiftStartTimeTimeAgo);
                            } else {
                                $shiftStartTimeTimeAgo = getInTime($shiftStartTimeTimeAgo);
                            }
                        }
                    }

                    $shiftStart = $shiftStartTime->format("g:i A");
                    $shiftStartFinal = $shiftStart . " or " . $shiftStartTimeTimeAgo;

                    $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                    $employeeIsOnline = $user->getUserOnlineFromUserId($employeeUserId);
                    //$employeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($employeeUserAccountId, $employeeUserSubAccountType);

                    $employeeName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $employeeHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $employeeImageLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $employeeAbb = $user->getOfficialUserAbb($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                    $employeeLat = $location->getLocationLatFromUserId($employeeUserId);
                    $employeeLan = $location->getLocationLanFromUserId($employeeUserId);

                    $point = array("x" => $employeeLat, "y" => $employeeLan);

                    $userLocationTestResult = $general->pointInPolygon($point, $polygon);
                    if ($userLocationTestResult) {
                        $isInsideSchool = 1;
                        $distanceTag = "";
                    } else {
                        $isInsideSchool = 0;
                        $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $employeeLat, $employeeLan);
                    }

                    $attendanceTag = "n";
                    if ($holiday->getUserHasHolidayFromDate($todayDate, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceTag = "h"; /*Holiday*/
                    } else {
                        if ($isPresent > 0) {
                            if ($isLate > 0) {
                                $attendance = 2;
                            } else {
                                $attendance = 1;
                            }
                        } else {
                            $attendance = 0;
                        }

                        if ($attendanceTaken > 0) {
                            switch ($attendance) {
                                case 0: {
                                    $attendanceTag = "a"; /*Absent*/
                                }
                                    break;

                                case 1: {
                                    $attendanceTag = "p"; /*Present*/
                                }
                                    break;

                                case 2: {
                                    $attendanceTag = "l"; /*Late*/
                                }
                                    break;
                            }
                        } else {
                            $attendanceTag = "n";
                        }
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag1, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay1 = "h";
                        $attendanceEmployeeDayTag1 = strtotime($attendanceDayTag1);
                        $attendanceEmployeeDayTag1 = date('d', $attendanceEmployeeDayTag1);
                    } else {
                        $attendanceEmployeeDay1 = $attendance->employeeDailyAttendanceForDay($employeeId, 1);
                        $attendanceEmployeeDayTag1 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 1);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag2, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay2 = "h";
                        $attendanceEmployeeDayTag2 = strtotime($attendanceDayTag2);
                        $attendanceEmployeeDayTag2 = date('d', $attendanceEmployeeDayTag2);
                    } else {
                        $attendanceEmployeeDay2 = $attendance->employeeDailyAttendanceForDay($employeeId, 2);
                        $attendanceEmployeeDayTag2 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 2);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag3, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay3 = "h";
                        $attendanceEmployeeDayTag3 = strtotime($attendanceDayTag3);
                        $attendanceEmployeeDayTag3 = date('d', $attendanceEmployeeDayTag3);
                    } else {
                        $attendanceEmployeeDay3 = $attendance->employeeDailyAttendanceForDay($employeeId, 3);
                        $attendanceEmployeeDayTag3 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 3);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag4, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay4 = "h";
                        $attendanceEmployeeDayTag4 = strtotime($attendanceDayTag4);
                        $attendanceEmployeeDayTag4 = date('d', $attendanceEmployeeDayTag4);
                    } else {
                        $attendanceEmployeeDay4 = $attendance->employeeDailyAttendanceForDay($employeeId, 4);
                        $attendanceEmployeeDayTag4 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 4);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag5, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay5 = "h";
                        $attendanceEmployeeDayTag5 = strtotime($attendanceDayTag5);
                        $attendanceEmployeeDayTag5 = date('d', $attendanceEmployeeDayTag5);
                    } else {
                        $attendanceEmployeeDay5 = $attendance->employeeDailyAttendanceForDay($employeeId, 5);
                        $attendanceEmployeeDayTag5 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 5);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag6, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay6 = "h";
                        $attendanceEmployeeDayTag6 = strtotime($attendanceDayTag6);
                        $attendanceEmployeeDayTag6 = date('d', $attendanceEmployeeDayTag6);
                    } else {
                        $attendanceEmployeeDay6 = $attendance->employeeDailyAttendanceForDay($employeeId, 6);
                        $attendanceEmployeeDayTag6 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 6);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag7, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay7 = "h";
                        $attendanceEmployeeDayTag7 = strtotime($attendanceDayTag7);
                        $attendanceEmployeeDayTag7 = date('d', $attendanceEmployeeDayTag7);
                    } else {
                        $attendanceEmployeeDay7 = $attendance->employeeDailyAttendanceForDay($employeeId, 7);
                        $attendanceEmployeeDayTag7 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 7);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag8, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay8 = "h";
                        $attendanceEmployeeDayTag8 = strtotime($attendanceDayTag8);
                        $attendanceEmployeeDayTag8 = date('d', $attendanceEmployeeDayTag8);
                    } else {
                        $attendanceEmployeeDay8 = $attendance->employeeDailyAttendanceForDay($employeeId, 8);
                        $attendanceEmployeeDayTag8 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 8);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag9, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay9 = "h";
                        $attendanceEmployeeDayTag9 = strtotime($attendanceDayTag9);
                        $attendanceEmployeeDayTag9 = date('d', $attendanceEmployeeDayTag9);
                    } else {
                        $attendanceEmployeeDay9 = $attendance->employeeDailyAttendanceForDay($employeeId, 9);
                        $attendanceEmployeeDayTag9 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 9);
                    }

                    if ($holiday->getUserHasHolidayFromDate($attendanceDayTag10, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                        $attendanceEmployeeDay10 = "h";
                        $attendanceEmployeeDayTag10 = strtotime($attendanceDayTag10);
                        $attendanceEmployeeDayTag10 = date('d', $attendanceEmployeeDayTag10);
                    } else {
                        $attendanceEmployeeDay10 = $attendance->employeeDailyAttendanceForDay($employeeId, 10);
                        $attendanceEmployeeDayTag10 = $attendance->employeeDailyAttendanceForDayTag($employeeId, 10);
                    }

                    array_push($responseListOfEmployeesLocations, array(
                        '1' => $attendanceEmployeeDay1,
                        '2' => $attendanceEmployeeDay2,
                        '3' => $attendanceEmployeeDay3,
                        '4' => $attendanceEmployeeDay4,
                        '5' => $attendanceEmployeeDay5,
                        '6' => $attendanceEmployeeDay6,
                        '7' => $attendanceEmployeeDay7,
                        '8' => $attendanceEmployeeDay8,
                        '9' => $attendanceEmployeeDay9,
                        'a' => $attendanceEmployeeDay10,

                        'b' => $isInsideSchool,
                        'c' => $attendanceTag,
                        'd' => $isExpected,
                        'e' => $employeeName,
                        'f' => $employeeHasImage,
                        'g' => $employeeImageLink,
                        'h' => $employeeAbb,
                        'i' => $employeeIsOnline,
                        'j' => $employeeUserSubAccountType,
                        'k' => $attendanceTaken,
                        'l' => 10,
                        'm' => $employeeUserAccountId,
                        'n' => $distanceTag,
                        'o' => $shiftStartFinal,
                        'p' => $employeeLat,
                        'q' => $employeeLan,

                        'r' => $attendanceEmployeeDayTag1,
                        's' => $attendanceEmployeeDayTag2,
                        't' => $attendanceEmployeeDayTag3,
                        'u' => $attendanceEmployeeDayTag4,
                        'v' => $attendanceEmployeeDayTag5,
                        'w' => $attendanceEmployeeDayTag6,
                        'x' => $attendanceEmployeeDayTag7,
                        'y' => $attendanceEmployeeDayTag8,
                        'z' => $attendanceEmployeeDayTag9,
                        '0' => $attendanceEmployeeDayTag10
                    ));
                }
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['l'], $b['l']);
            }

            usort($responseListOfEmployeesLocations, 'compare_name');

            if (isset($responseListOfEmployeesLocations)) {
                return $responseListOfEmployeesLocations;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function gpsCoordinates($userId, $lat, $lan)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO location_log (user_id, location_lat, location_lan, date_created) VALUES (?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("idds", $userId, $lat, $lan, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function studentLocation($studentId, $schoolId)
    {
        try {
            $user = new user();
            $school = new school();
            $student = new student();
            $general = new general();
            $location = new location();

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
            if($studentHasImage > 0){
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
            }else{
                $studentImageLink = $user->getPrimeUserSquarePic($studentUserPrimeId);
                if(is_bool($studentImageLink)){
                    $studentImageLink = "";
                }
            }

            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentLat = $location->getLocationLatFromUserId($studentUserId);
            $studentLan = $location->getLocationLanFromUserId($studentUserId);
            $studentLocationDateUpdate = $location->getLastDateCreatedLocationFromUserId($studentUserId);

            if (strcasecmp($studentLocationDateUpdate, '') == 0) {
                $result['location_exists'] = 0;
                $result['last_updated'] = "";
            }else{
                $result['location_exists'] = 1;
                $result['last_updated'] = getTimeAgo($studentLocationDateUpdate);
            }

            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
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
            $point = array("x" => $studentLat, "y" => $studentLan);

            $userLocationTestResult = $general->pointInPolygon($point, $polygon);

            $result = array();
            $result['name'] = $studentName;
            $result['image'] = $studentImageLink;
            $result['in_school'] = $userLocationTestResult;
            $result['lat'] = $studentLat;
            $result['lan'] = $studentLan;

            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDivisionStudentsLocation($schoolDivId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $studentIsExpected = 1;

            $user = new user();
            $attendance = new attendance();
            $school = new school();
            $general = new general();
            $student = new student();
            $timetable = new timetable();
            $holiday = new holiday();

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

            $responseListOfStudentsLocations = array();

            $timeRightNow = getServerTimeComplete();
            $todayDate = getTodayDate();

            $queryListOfSchoolDailyAttendance = "SELECT attendance_daily_id FROM attendance_daily WHERE school_id = $schoolId 
            AND is_deleted = $isDeleted AND attendance_time_start <= '$timeRightNow' AND attendance_time_end >= '$timeRightNow' 
            AND school_div_id = $schoolDivId;";

            $resultListOfSchoolDailyAttendance = mysqli_query($this->con, $queryListOfSchoolDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfSchoolDailyAttendance)) {
                $attendanceDailyId = $row['attendance_daily_id'];
                $timetableId = $attendance->getTimetableIdFromAttendanceDailyId($attendanceDailyId);
                $numberOfLectures = $timetable->getNumberOfLecturesFromTimetableId($timetableId);
                $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

                $queryListOfStudentsDailyAttendance = "select student_id,student_is_present, student_is_late 
                from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId 
                and is_deleted = $isDeleted and student_is_expected = $studentIsExpected order by date_created asc;";
                $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
                while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                    $studentId = $row['student_id'];
                    $studentIsPresent = $row['student_is_present'];
                    $studentIsLate = $row['student_is_late'];

                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                    $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                    $studentLat = $this->getLocationLatFromUserId($studentUserId);
                    $studentLan = $this->getLocationLanFromUserId($studentUserId);

                    $point = array("x" => $studentLat, "y" => $studentLan);

                    $userLocationTestResult = $general->pointInPolygon($point, $polygon);
                    if ($userLocationTestResult) {
                        $isInsideSchool = 1;
                        $distanceTag = "";
                    } else {
                        $isInsideSchool = 0;
                        $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $studentLat, $studentLan);
                    }

                    $attendanceTag = "n";
                    if ($holiday->getStudentHasHolidayFromDate($todayDate, $studentId, $schoolId)) {
                        $attendanceTag = "h"; /*Holiday*/
                    } else {
                        if ($studentIsPresent > 0) {
                            if ($studentIsLate > 0) {
                                $attendance = 2;
                            } else {
                                $attendance = 1;
                            }
                        } else {
                            $attendance = 0;
                        }

                        if ($attendanceTaken > 0) {
                            switch ($attendance) {
                                case 0: {
                                    $attendanceTag = "a"; /*Absent*/
                                }
                                    break;

                                case 1: {
                                    $attendanceTag = "p"; /*Present*/
                                }
                                    break;

                                case 2: {
                                    $attendanceTag = "l"; /*Late*/
                                }
                                    break;
                            }
                        } else {
                            $attendanceTag = "n";
                        }
                    }

                    switch ($numberOfLectures) {
                        case 0: {
                            $attendanceStudentLectureTag1 = "0";
                            $attendanceStudentLectureTag2 = "0";
                            $attendanceStudentLectureTag3 = "0";
                            $attendanceStudentLectureTag4 = "0";
                            $attendanceStudentLectureTag5 = "0";
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 1: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = "0";
                            $attendanceStudentLectureTag3 = "0";
                            $attendanceStudentLectureTag4 = "0";
                            $attendanceStudentLectureTag5 = "0";
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 2: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = "0";
                            $attendanceStudentLectureTag4 = "0";
                            $attendanceStudentLectureTag5 = "0";
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 3: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = "0";
                            $attendanceStudentLectureTag5 = "0";
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 4: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = "0";
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 5: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 6: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                            $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 7: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                            $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                            $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 8: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                            $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                            $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                            $attendanceStudentLectureTag8 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 9: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                            $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                            $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                            $attendanceStudentLectureTag8 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                            $attendanceStudentLectureTag9 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 9);
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;

                        case 10: {
                            $attendanceStudentLectureTag1 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                            $attendanceStudentLectureTag2 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                            $attendanceStudentLectureTag3 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                            $attendanceStudentLectureTag4 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                            $attendanceStudentLectureTag5 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                            $attendanceStudentLectureTag6 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                            $attendanceStudentLectureTag7 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                            $attendanceStudentLectureTag8 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                            $attendanceStudentLectureTag9 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 9);
                            $attendanceStudentLectureTag10 = $attendance->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 10);
                        }
                            break;

                        default: {
                            $attendanceStudentLectureTag1 = "0";
                            $attendanceStudentLectureTag2 = "0";
                            $attendanceStudentLectureTag3 = "0";
                            $attendanceStudentLectureTag4 = "0";
                            $attendanceStudentLectureTag5 = "0";
                            $attendanceStudentLectureTag6 = "0";
                            $attendanceStudentLectureTag7 = "0";
                            $attendanceStudentLectureTag8 = "0";
                            $attendanceStudentLectureTag9 = "0";
                            $attendanceStudentLectureTag10 = "0";
                        }
                            break;
                    }

                    array_push($responseListOfStudentsLocations, array(
                        '1' => $attendanceStudentLectureTag1,
                        '2' => $attendanceStudentLectureTag2,
                        '3' => $attendanceStudentLectureTag3,
                        '4' => $attendanceStudentLectureTag4,
                        '5' => $attendanceStudentLectureTag5,
                        '6' => $attendanceStudentLectureTag6,
                        '7' => $attendanceStudentLectureTag7,
                        '8' => $attendanceStudentLectureTag8,
                        '9' => $attendanceStudentLectureTag9,
                        'a' => $attendanceStudentLectureTag10,
                        'b' => $isInsideSchool,
                        'c' => $attendanceTag,
                        'd' => $studentIsExpected,
                        'e' => $studentName,
                        'f' => $studentHasImage,
                        'g' => $studentImageLink,
                        'h' => $studentAbb,
                        'i' => $studentRollNumber,
                        'j' => $studentUserSubAccountType,
                        'k' => $attendanceTaken,
                        'l' => $numberOfLectures,
                        'm' => $studentId,
                        'n' => $distanceTag,
                        'p' => $studentLat,
                        'q' => $studentLan
                    ));
                }

                $key = 'i';
                $responseListOfStudentsLocations = $general->valSortAsc($responseListOfStudentsLocations, $key);
            }

            if (isset($responseListOfStudentsLocations)) {
                return $responseListOfStudentsLocations;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function guardianTrackLocationSetting($userAccountId)
    {
        try {
            $guardian = new guardian();
            $trackStudentLocation = $guardian->getTrackStudentLocationFromGuardianId($userAccountId);
            if ($trackStudentLocation > 0) {
                $trackStudentLocation = 0;
                if ($guardian->setTrackStudentLocationFromGuardianId($trackStudentLocation, $userAccountId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $trackStudentLocation = 1;
                if ($guardian->setTrackStudentLocationFromGuardianId($trackStudentLocation, $userAccountId)) {
                    return true;
                } else {
                    return false;
                }

            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

