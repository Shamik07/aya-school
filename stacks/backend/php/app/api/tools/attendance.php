<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class attendance
{
    private $con;

    //Class constructor
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'teacher.php';
        require_once 'division.php';
        require_once 'holiday.php';
        require_once 'student.php';
        require_once 'timetable.php';
        require_once 'employees.php';
        require_once 'school.php';
        require_once 'classTeacher.php';
        require_once 'subject.php';
        require_once 'subscription.php';
        require_once 'feedback.php';
        require_once 'general.php';
        require_once 'classroom.php';
        require_once 'notifications.php';
        require_once 'guardian.php';
        require_once 'time.php';
        require_once 'schoolAdmin.php';
        require_once 'session.php';
        require_once 'classes.php';
        require_once 'notice.php';
        require_once 'general.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    public function getAttendancePeriodIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_period_id FROM attendance_period WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendancePeriodId);
                $stmt->fetch();
                $stmt->close();
                return $attendancePeriodId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedAttendancePeriodIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_id FROM attendance_period WHERE timetable_daily_id = ? AND is_deleted = ?");
            $stmt->bind_param("ii", $timetableDailyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($attendancePeriodId);
                $stmt->fetch();
                $stmt->close();
                return $attendancePeriodId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassTeacherDailyAttendance($userAccountId, $schoolId)
    {
        /* Today and Previous */
        try {
            $teacher = new teacher();
            $classTeacher = new classTeacher();
            if ($teacher->getIsClassTeacherFromTeacherId($userAccountId)) {
                if ($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                    $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                    $todayDate = getTodayDate();
                    $division = new division();

                    $tomorrowDate = getTodayDate();
                    $tomorrowDate = new DateTime($tomorrowDate);
                    $tomorrowDate->modify('+1 day');
                    $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

                    $todayDate = new DateTime($todayDate);
                    $todayDate = $todayDate->format("Y-m-d H:i:s.u");

                    $responseListOfDailyAttendance = array();

                    $isDeleted = 0;

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                    $queryListOfDailyAttendanceToday = "select is_deleted, attendance_daily_id, attendance_title, attendance_total,
                    attendance_present, attendance_absent, attendance_taken, attendance_time_start, attendance_time_end 
                    from attendance_daily where school_div_id = $schoolDivId and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
                    and attendance_time_end < '$tomorrowDate' order by attendance_time_start desc;";
                    $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
                    while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                        $attendanceIsDeleted = $row['is_deleted'];
                        if ($attendanceIsDeleted > 0) {
                            /* Do Nothing*/
                        } else {
                            $attendanceDailyId = $row['attendance_daily_id'];
                            $attendanceTitle = $row['attendance_title'];
                            $attendanceTotal = $row['attendance_total'];
                            $attendancePresent = $row['attendance_present'];
                            $attendanceAbsent = $row['attendance_absent'];
                            $attendanceTaken = $row['attendance_taken'];
                            $attendanceTimeStart = $row['attendance_time_start'];
                            $attendanceTimeEnd = $row['attendance_time_end'];

                            $attendanceTimeStart = new DateTime($attendanceTimeStart);
                            $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                            $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                            $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                            array_push($responseListOfDailyAttendance, array(
                                '1' => $attendanceDailyId,
                                '2' => $attendanceTitle,
                                '3' => $divisionName,
                                '4' => $divisionHasImage,
                                '5' => $divisionImageLink,
                                '6' => $divisionAbb,
                                '7' => $attendanceTaken,
                                '8' => $attendanceTimeStart,
                                '9' => $attendanceTimeEnd,
                                'a' => $attendanceTotal,
                                'b' => $attendancePresent,
                                'c' => $attendanceAbsent,
                                'd' => 1
                            ));
                        }
                    }

                    $todayDateComplete = getTodayDate();
                    $todayDateComplete = new DateTime($todayDateComplete);
                    $todayDateComplete = $todayDateComplete->format("Y-m-d H:i:s.u");

                    $queryListOfDailyAttendancePrevious = "select is_deleted, attendance_daily_id, attendance_title, attendance_total, 
                    attendance_present, attendance_absent, attendance_taken, attendance_time_start, attendance_time_end 
                    from attendance_daily where school_div_id = $schoolDivId and is_deleted = $isDeleted and attendance_time_end < '$todayDateComplete'
                    order by attendance_time_start desc;";
                    $resultListOfDailyAttendancePrevious = mysqli_query($this->con, $queryListOfDailyAttendancePrevious);
                    while ($row = mysqli_fetch_array($resultListOfDailyAttendancePrevious)) {
                        $attendanceIsDeleted = $row['is_deleted'];
                        if ($attendanceIsDeleted > 0) {
                            /* Do Nothing*/
                        } else {
                            $attendanceDailyId = $row['attendance_daily_id'];
                            $attendanceTitle = $row['attendance_title'];
                            $attendanceTotal = $row['attendance_total'];
                            $attendancePresent = $row['attendance_present'];
                            $attendanceAbsent = $row['attendance_absent'];
                            $attendanceTaken = $row['attendance_taken'];
                            $attendanceTimeStart = $row['attendance_time_start'];
                            $attendanceTimeEnd = $row['attendance_time_end'];

                            $attendanceTimeStart = new DateTime($attendanceTimeStart);
                            $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                            $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                            $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                            array_push($responseListOfDailyAttendance, array(
                                '1' => $attendanceDailyId,
                                '2' => $attendanceTitle,
                                '3' => $divisionName,
                                '4' => $divisionHasImage,
                                '5' => $divisionImageLink,
                                '6' => $divisionAbb,
                                '7' => $attendanceTaken,
                                '8' => $attendanceTimeStart,
                                '9' => $attendanceTimeEnd,
                                'a' => $attendanceTotal,
                                'b' => $attendancePresent,
                                'c' => $attendanceAbsent,
                                'd' => 0
                            ));
                        }
                    }

                    $holiday = new holiday();
                    $isHoliday = $holiday->getTeacherHasHolidayFromDate($todayDate, $userAccountId, $schoolId);

                    $holidayIconHasImage = 0;
                    $holidayIconImageLink = "";
                    $holidayIconAbb = "HOL";

                    if ($isHoliday) {
                        $isHoliday = 1;
                        $holidayId = $holiday->getTeacherHolidayIdFromDate($todayDate, $userAccountId, $schoolId);
                        $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                        $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                        $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                        $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                        $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                        $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                        $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format('D, jS M');

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format('D, jS M');
                    } else {
                        $isHoliday = 0;
                        $holidayId = 0;
                        $holidayTitle = "";
                        $holidayDescription = "";
                        $holidayHasImage = 0;
                        $holidayImageLink = "";
                        $holidayFromDate = "";
                        $holidayToDate = "";
                        $holidayNumberOfDays = 0;
                    }

                    $responseHoliday = array(
                        '1' => $isHoliday,
                        '2' => $holidayId,
                        '3' => $holidayTitle,
                        '4' => $holidayDescription,
                        '5' => $holidayHasImage,
                        '6' => $holidayImageLink,
                        '7' => $holidayIconHasImage,
                        '8' => $holidayIconImageLink,
                        '9' => $holidayIconAbb,
                        'a' => $holidayFromDate,
                        'b' => $holidayToDate,
                        'c' => $holidayNumberOfDays
                    );

                    if (isset($responseListOfDailyAttendance) &&
                        isset($responseHoliday)
                    ) {
                        $json = array('daily_attendance' => $responseListOfDailyAttendance,
                            'holiday' => $responseHoliday
                        );
                        return $json;
                    } else {
                        return false;
                    }
                } else {
                    return "";
                }
            } else {
                return "";
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDivisionsDailyAttendance($schoolId)
    {
        /* Today and Previous */
        try {
            $division = new division();

            $tomorrowDate = getTodayDate();
            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $responseListOfDailyAttendance = array();

            $isDeleted = 0;
            $queryListOfDailyAttendanceToday = "select is_deleted, attendance_daily_id, attendance_title, attendance_total, attendance_present,
            attendance_absent, attendance_taken, attendance_time_start, attendance_time_end, school_div_id from attendance_daily 
            where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
            and attendance_time_end < '$tomorrowDate' order by attendance_time_start desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $attendanceIsDeleted = $row['is_deleted'];
                if ($attendanceIsDeleted > 0) {
                } else {
                    $attendanceDailyId = $row['attendance_daily_id'];
                    $attendanceTitle = $row['attendance_title'];
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];
                    $attendanceAbsent = $row['attendance_absent'];
                    $attendanceTaken = $row['attendance_taken'];
                    $attendanceTimeStart = $row['attendance_time_start'];
                    $attendanceTimeEnd = $row['attendance_time_end'];

                    $attendanceSchoolDivId = $row['school_div_id'];
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($attendanceSchoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($attendanceSchoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($attendanceSchoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($attendanceSchoolDivId);

                    $attendanceTimeStart = new DateTime($attendanceTimeStart);
                    $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                    $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                    $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                    array_push($responseListOfDailyAttendance, array(
                        '1' => $attendanceDailyId,
                        '2' => $attendanceTitle,
                        '3' => $divisionName,
                        '4' => $divisionHasImage,
                        '5' => $divisionImageLink,
                        '6' => $divisionAbb,
                        '7' => $attendanceTaken,
                        '8' => $attendanceTimeStart,
                        '9' => $attendanceTimeEnd,
                        'a' => $attendanceTotal,
                        'b' => $attendancePresent,
                        'c' => $attendanceAbsent,
                        'd' => 1
                    ));
                }
            }

            $todayDateComplete = getTodayDate();
            $todayDateComplete = new DateTime($todayDateComplete);
            $todayDateComplete = $todayDateComplete->format("Y-m-d H:i:s.u");

            $queryListOfDailyAttendancePrevious = "select is_deleted, attendance_daily_id, attendance_title, attendance_total, 
            attendance_present, attendance_absent, attendance_taken, attendance_time_start, attendance_time_end, school_div_id 
            from attendance_daily where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_end < '$todayDateComplete'
            order by attendance_time_start desc;";
            $resultListOfDailyAttendancePrevious = mysqli_query($this->con, $queryListOfDailyAttendancePrevious);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendancePrevious)) {
                $attendanceIsDeleted = $row['is_deleted'];
                if ($attendanceIsDeleted > 0) {
                } else {
                    $attendanceDailyId = $row['attendance_daily_id'];
                    $attendanceTitle = $row['attendance_title'];
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];
                    $attendanceAbsent = $row['attendance_absent'];
                    $attendanceTaken = $row['attendance_taken'];
                    $attendanceTimeStart = $row['attendance_time_start'];
                    $attendanceTimeEnd = $row['attendance_time_end'];

                    $attendanceSchoolDivId = $row['school_div_id'];
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($attendanceSchoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($attendanceSchoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($attendanceSchoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($attendanceSchoolDivId);

                    $attendanceTimeStart = new DateTime($attendanceTimeStart);
                    $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                    $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                    $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                    array_push($responseListOfDailyAttendance, array(
                        '1' => $attendanceDailyId,
                        '2' => $attendanceTitle,
                        '3' => $divisionName,
                        '4' => $divisionHasImage,
                        '5' => $divisionImageLink,
                        '6' => $divisionAbb,
                        '7' => $attendanceTaken,
                        '8' => $attendanceTimeStart,
                        '9' => $attendanceTimeEnd,
                        'a' => $attendanceTotal,
                        'b' => $attendancePresent,
                        'c' => $attendanceAbsent,
                        'd' => 0
                    ));
                }
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFromDate = "";
                $holidayToDate = "";
                $holidayNumberOfDays = 0;
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayIconHasImage,
                '8' => $holidayIconImageLink,
                '9' => $holidayIconAbb,
                'a' => $holidayFromDate,
                'b' => $holidayToDate,
                'c' => $holidayNumberOfDays
            );

            if (isset($responseListOfDailyAttendance) &&
                isset($responseHoliday)
            ) {
                $json = array('daily_attendance' => $responseListOfDailyAttendance,
                    'holiday' => $responseHoliday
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

    public function listOfSchoolEmployeesDailyAttendance($schoolId)
    {
        /* Today and Previous */
        try {
            $school = new school();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            $responseListOfDailyAttendance = array();

            $isDeleted = 0;

            $queryListOfDailyAttendanceToday = "select is_deleted, employee_attendance_daily_id, attendance_title, attendance_total, attendance_present,
            attendance_absent, attendance_taken, attendance_date from employee_attendance_daily 
            where school_id = $schoolId and is_deleted = $isDeleted and employee_attendance_daily.attendance_date = '$todayDate' 
            order by date_created desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $attendanceIsDeleted = $row['is_deleted'];
                if ($attendanceIsDeleted > 0) {
                    /* Do Nothing*/
                } else {
                    $attendanceId = $row['employee_attendance_daily_id'];
                    $attendanceTitle = $row['attendance_title'];
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];
                    $attendanceAbsent = $row['attendance_absent'];
                    $attendanceTaken = $row['attendance_taken'];
                    $attendanceForDate = $row['attendance_date'];

                    $attendanceTimeStart = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                    $attendanceTimeEnd = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                    $attendanceDate = strtotime($attendanceForDate);
                    $dayOfMonth = date('d', $attendanceDate);

                    $attendanceTimeStart = new DateTime($attendanceTimeStart);
                    $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                    $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                    $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";

                    array_push($responseListOfDailyAttendance, array(
                        '1' => $attendanceId,
                        '2' => $attendanceTitle,
                        '3' => $divisionName,
                        '4' => $divisionHasImage,
                        '5' => $divisionImageLink,
                        '6' => $dayOfMonth,
                        '7' => $attendanceTaken,
                        '8' => $attendanceTimeStart,
                        '9' => $attendanceTimeEnd,
                        'a' => $attendanceTotal,
                        'b' => $attendancePresent,
                        'c' => $attendanceAbsent,
                        'd' => 1
                    ));
                }
            }

            $queryListOfDailyAttendancePrevious = "select is_deleted, employee_attendance_daily_id, attendance_title, attendance_total, attendance_present,
            attendance_absent, attendance_taken, attendance_date from employee_attendance_daily where school_id = $schoolId and is_deleted = $isDeleted 
            and employee_attendance_daily.attendance_date < '$todayDate' order by employee_attendance_daily.attendance_date desc;";

            $resultListOfDailyAttendancePrevious = mysqli_query($this->con, $queryListOfDailyAttendancePrevious);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendancePrevious)) {
                $attendanceIsDeleted = $row['is_deleted'];
                if ($attendanceIsDeleted > 0) {
                    /* Do Nothing*/
                } else {
                    $attendanceId = $row['employee_attendance_daily_id'];
                    $attendanceTitle = $row['attendance_title'];
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];
                    $attendanceAbsent = $row['attendance_absent'];
                    $attendanceTaken = $row['attendance_taken'];
                    $attendanceForDate = $row['attendance_date'];

                    $attendanceTimeStart = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                    $attendanceTimeEnd = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                    $attendanceDate = strtotime($attendanceForDate);
                    $dayOfMonth = date('d', $attendanceDate);

                    $attendanceTimeStart = new DateTime($attendanceTimeStart);
                    $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                    $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                    $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";

                    array_push($responseListOfDailyAttendance, array(
                        '1' => $attendanceId,
                        '2' => $attendanceTitle,
                        '3' => $divisionName,
                        '4' => $divisionHasImage,
                        '5' => $divisionImageLink,
                        '6' => $dayOfMonth,
                        '7' => $attendanceTaken,
                        '8' => $attendanceTimeStart,
                        '9' => $attendanceTimeEnd,
                        'a' => $attendanceTotal,
                        'b' => $attendancePresent,
                        'c' => $attendanceAbsent,
                        'd' => 0
                    ));
                }
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getAllHasHolidayFromDate($todayDate, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getAllHasHolidayFromDate($todayDate, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFromDate = "";
                $holidayToDate = "";
                $holidayNumberOfDays = 0;
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayIconHasImage,
                '8' => $holidayIconImageLink,
                '9' => $holidayIconAbb,
                'a' => $holidayFromDate,
                'b' => $holidayToDate,
                'c' => $holidayNumberOfDays
            );

            if (isset($responseListOfDailyAttendance) &&
                isset($responseHoliday)
            ) {
                $json = array('daily_attendance' => $responseListOfDailyAttendance,
                    'holiday' => $responseHoliday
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

    public function listOfTeacherPeriodAttendance($userAccountId, $schoolId)
    {
        try {
            $division = new division();
            $subject = new subject();
            $timetable = new timetable();
            $attendance = new attendance();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $tomorrowDate = getTodayDate();
            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

            $responseListOfDailyAttendance = array();

            $isDeleted = 0;

            $queryListOfDailyAttendanceToday = "select attendance_period_id, attendance_title ,attendance_taken, 
            attendance_time_start, attendance_time_end, timetable_daily_id 
            from attendance_period where teacher_id = $userAccountId and is_deleted = $isDeleted 
            and attendance_time_start >= '$todayDate' and attendance_time_end <= '$tomorrowDate' order by attendance_time_start desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $timetableDailyId = $row['timetable_daily_id'];

                $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);

                if ($isBreak > 0) {
                    $subjectTitle = "";
                } else {
                    $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                }


                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                $periodNumber = getOrdinalSuffix($periodNumber);

                array_push($responseListOfDailyAttendance, array(
                    '1' => $attendancePeriodId,
                    '2' => $attendanceTitle,
                    '3' => $divisionName,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb,
                    '7' => $attendanceTaken,
                    '8' => $attendanceTimeStart,
                    '9' => $attendanceTimeEnd,
                    'a' => $attendanceTotal,
                    'b' => $attendancePresent,
                    'c' => $attendanceAbsent,
                    'd' => 1,
                    'e' => $periodNumber,
                    'f' => $subjectTitle
                ));
            }

            $queryListOfDailyAttendancePrevious = "select attendance_period_id, attendance_title, attendance_taken, 
            attendance_time_start, attendance_time_end, timetable_daily_id 
            from attendance_period where teacher_id = $userAccountId and is_deleted = $isDeleted 
            and attendance_time_end <= '$todayDate' order by attendance_time_start desc limit 100;";
            $resultListOfDailyAttendancePrevious = mysqli_query($this->con, $queryListOfDailyAttendancePrevious);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendancePrevious)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $timetableDailyId = $row['timetable_daily_id'];

                $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);

                if ($isBreak > 0) {
                    $subjectTitle = "";
                } else {
                    $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                $periodNumber = getOrdinalSuffix($periodNumber);

                array_push($responseListOfDailyAttendance, array(
                    '1' => $attendancePeriodId,
                    '2' => $attendanceTitle,
                    '3' => $divisionName,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb,
                    '7' => $attendanceTaken,
                    '8' => $attendanceTimeStart,
                    '9' => $attendanceTimeEnd,
                    'a' => $attendanceTotal,
                    'b' => $attendancePresent,
                    'c' => $attendanceAbsent,
                    'd' => 0,
                    'e' => $periodNumber,
                    'f' => $subjectTitle
                ));
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getTeacherHasHolidayFromDate($todayDate, $userAccountId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getTeacherHolidayIdFromDate($todayDate, $userAccountId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFromDate = "";
                $holidayToDate = "";
                $holidayNumberOfDays = 0;
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayIconHasImage,
                '8' => $holidayIconImageLink,
                '9' => $holidayIconAbb,
                'a' => $holidayFromDate,
                'b' => $holidayToDate,
                'c' => $holidayNumberOfDays
            );

            if (isset($responseListOfDailyAttendance) &&
                isset($responseHoliday)
            ) {
                $json = array('lecture_attendance' => $responseListOfDailyAttendance,
                    'holiday' => $responseHoliday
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

    public function listOfSchoolDivisionsPeriodAttendance($schoolId)
    {
        try {
            $division = new division();
            $timetable = new timetable();
            $subject = new subject();
            $attendance = new attendance();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $tomorrowDate = getTodayDate();
            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

            $responseListOfLectureAttendance = array();

            $isDeleted = 0;

            $queryListOfPeriodAttendanceToday = "select attendance_period_id, attendance_title, attendance_taken, 
            attendance_time_start, attendance_time_end, timetable_daily_id from attendance_period where school_id = $schoolId 
            and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
            and attendance_time_end <= '$tomorrowDate' order by attendance_time_start desc;";
            $resultListOfPeriodAttendanceToday = mysqli_query($this->con, $queryListOfPeriodAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfPeriodAttendanceToday)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $timetableDailyId = $row['timetable_daily_id'];

                $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);

                if ($isBreak > 0) {
                    $subjectTitle = "";
                } else {
                    $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                $periodNumber = getOrdinalSuffix($periodNumber);

                array_push($responseListOfLectureAttendance, array(
                    '1' => $attendancePeriodId,
                    '2' => $attendanceTitle,
                    '3' => $divisionName,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb,
                    '7' => $attendanceTaken,
                    '8' => $attendanceTimeStart,
                    '9' => $attendanceTimeEnd,
                    'a' => $attendanceTotal,
                    'b' => $attendancePresent,
                    'c' => $attendanceAbsent,
                    'd' => 1,
                    'e' => $periodNumber,
                    'f' => $subjectTitle
                ));
            }

            $queryListOfPeriodAttendancePrevious = "select attendance_period_id, attendance_title,
            attendance_taken, attendance_time_start, attendance_time_end, timetable_daily_id from attendance_period 
            where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_end <= '$todayDate' 
            order by attendance_time_start desc limit 100;";
            $resultListOfPeriodAttendancePrevious = mysqli_query($this->con, $queryListOfPeriodAttendancePrevious);
            while ($row = mysqli_fetch_array($resultListOfPeriodAttendancePrevious)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $timetableDailyId = $row['timetable_daily_id'];

                $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);

                if ($isBreak > 0) {
                    $subjectTitle = "";
                } else {
                    $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                }


                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                $periodNumber = getOrdinalSuffix($periodNumber);

                array_push($responseListOfLectureAttendance, array(
                    '1' => $attendancePeriodId,
                    '2' => $attendanceTitle,
                    '3' => $divisionName,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb,
                    '7' => $attendanceTaken,
                    '8' => $attendanceTimeStart,
                    '9' => $attendanceTimeEnd,
                    'a' => $attendanceTotal,
                    'b' => $attendancePresent,
                    'c' => $attendanceAbsent,
                    'd' => 0,
                    'e' => $periodNumber,
                    'f' => $subjectTitle
                ));
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFromDate = "";
                $holidayToDate = "";
                $holidayNumberOfDays = 0;
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayIconHasImage,
                '8' => $holidayIconImageLink,
                '9' => $holidayIconAbb,
                'a' => $holidayFromDate,
                'b' => $holidayToDate,
                'c' => $holidayNumberOfDays
            );

            if (isset($responseListOfLectureAttendance) &&
                isset($responseHoliday)
            ) {
                $json = array('lecture_attendance' => $responseListOfLectureAttendance,
                    'holiday' => $responseHoliday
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

    public function getCurrentAttendancePeriodIdFromSchoolId($schoolId)
    {
        try {
            /*TEST*/
            $isDeleted = 0;
            $timeRightNow = getServerTimeComplete();
            $stmt = $this->con->prepare("SELECT attendance_period_id FROM attendance_period WHERE school_id = ? and is_deleted = ?
            and attendance_time_start <= '$timeRightNow' and attendance_time_end >= '$timeRightNow';");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($currentAttendancePeriodId);
                $stmt->fetch();
                $stmt->close();
                return $currentAttendancePeriodId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCurrentEmployeeAttendanceHourlyIdFromSchoolId($schoolId)
    {
        try {
            /*TEST*/
            $isDeleted = 0;
            $timeRightNow = getServerTimeComplete();
            $stmt = $this->con->prepare("SELECT employee_attendance_hourly_id FROM employee_attendance_hourly WHERE school_id = ? and is_deleted = ?
            and attendance_time_start <= '$timeRightNow' and attendance_time_end >= '$timeRightNow';");
            $stmt->bind_param("ii", $schoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($currentEmployeeAttendanceHourlyId);
                $stmt->fetch();
                $stmt->close();
                return $currentEmployeeAttendanceHourlyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolEmployeesHourlyAttendance($schoolId)
    {
        /* Today and Previous */
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $tomorrowDate = getTodayDate();
            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

            $currentHourStart = getServerTimeComplete();
            $currentHourStart = new DateTime($currentHourStart);
            $currentHourStart = $currentHourStart->format('Y-m-d H');
            $currentHourStart = $currentHourStart . ".00:00.000000";
            $currentHourStart = new DateTime($currentHourStart);
            $currentHourStart = $currentHourStart->format("Y-m-d H:i:s.u");

            $currentHourEnd = getServerTimeComplete();
            $currentHourEnd = new DateTime($currentHourEnd);
            $currentHourEnd = $currentHourEnd->format('Y-m-d H');
            $currentHourEnd = $currentHourEnd . ".00:00.000000";
            $currentHourEnd = new DateTime($currentHourEnd);
            $currentHourEnd->modify('+1 hour');
            $currentHourEnd = $currentHourEnd->format("Y-m-d H:i:s.u");

            $attendance = new attendance();

            $responseListOfHourlyAttendance = array();

            $isDeleted = 0;
            $queryListOfHourlyEmployeesAttendanceCurrent = "select employee_attendance_hourly_id, attendance_title, 
            attendance_taken, attendance_time_start, attendance_time_end 
            from employee_attendance_hourly where school_id = $schoolId and is_deleted = $isDeleted 
            and attendance_time_start <= '$currentHourStart' and attendance_time_end >= '$currentHourEnd' order by attendance_time_start asc;";
            $resultListOfHourlyEmployeesAttendanceCurrent = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendanceCurrent);

            while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendanceCurrent)) {
                $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $attendanceForHour = strtotime($attendanceTimeStart);
                $hourOfAttendance = date('H', $attendanceForHour);

                $attendanceTotal = $attendance->getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                $attendancePresent = $attendance->getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $dateTag = $attendanceTimeStart->format('jS M');
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                array_push($responseListOfHourlyAttendance, array(
                    '1' => $employeeAttendanceHourlyId,
                    '2' => $attendanceTitle,
                    '3' => $attendanceTaken,
                    '4' => $attendanceTimeStart,
                    '5' => $attendanceTimeEnd,
                    '6' => $attendanceTotal,
                    '7' => $attendancePresent,
                    '8' => $attendanceAbsent,
                    '9' => $hourOfAttendance,
                    'a' => 0,
                    'b' => $dateTag
                ));
            }

            $queryListOfHourlyEmployeesAttendanceToday = "select employee_attendance_hourly_id, attendance_title,
            attendance_taken, attendance_time_start, attendance_time_end from employee_attendance_hourly where school_id = $schoolId 
            and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
            and attendance_time_end <= '$tomorrowDate' order by attendance_time_start asc;";
            $resultListOfHourlyEmployeesAttendanceToday = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendanceToday);

            while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendanceToday)) {
                $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $attendanceForHour = strtotime($attendanceTimeStart);
                $hourOfAttendance = date('H', $attendanceForHour);

                $attendanceTotal = $attendance->getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                $attendancePresent = $attendance->getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $dateTag = $attendanceTimeStart->format('jS M');
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                array_push($responseListOfHourlyAttendance, array(
                    '1' => $employeeAttendanceHourlyId,
                    '2' => $attendanceTitle,
                    '3' => $attendanceTaken,
                    '4' => $attendanceTimeStart,
                    '5' => $attendanceTimeEnd,
                    '6' => $attendanceTotal,
                    '7' => $attendancePresent,
                    '8' => $attendanceAbsent,
                    '9' => $hourOfAttendance,
                    'a' => 1,
                    'b' => $dateTag
                ));
            }

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");
            $isDeleted = 0;
            $queryListOfHourlyEmployeesAttendancePrevious = "select employee_attendance_hourly_id, attendance_title, 
            attendance_taken, attendance_time_start, attendance_time_end 
            from employee_attendance_hourly where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_end < '$todayDate'
            order by attendance_time_start desc limit 100;";
            $resultListOfHourlyEmployeesAttendancePrevious = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendancePrevious);

            while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendancePrevious)) {
                $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                $attendanceTitle = $row['attendance_title'];
                $attendanceTaken = $row['attendance_taken'];
                $attendanceTimeStart = $row['attendance_time_start'];
                $attendanceTimeEnd = $row['attendance_time_end'];
                $attendanceForHour = strtotime($attendanceTimeStart);
                $hourOfAttendance = date('H', $attendanceForHour);

                $attendanceTotal = $attendance->getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                $attendancePresent = $attendance->getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                $attendanceAbsent = $attendanceTotal - $attendancePresent;

                $attendanceTimeStart = new DateTime($attendanceTimeStart);
                $dateTag = $attendanceTimeStart->format('jS M');
                $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                array_push($responseListOfHourlyAttendance, array(
                    '1' => $employeeAttendanceHourlyId,
                    '2' => $attendanceTitle,
                    '3' => $attendanceTaken,
                    '4' => $attendanceTimeStart,
                    '5' => $attendanceTimeEnd,
                    '6' => $attendanceTotal,
                    '7' => $attendancePresent,
                    '8' => $attendanceAbsent,
                    '9' => $hourOfAttendance,
                    'a' => 2,
                    'b' => $dateTag
                ));
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getAllHasHolidayFromDate($todayDate, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getAllHasHolidayFromDate($todayDate, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFromDate = "";
                $holidayToDate = "";
                $holidayNumberOfDays = 0;
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayIconHasImage,
                '8' => $holidayIconImageLink,
                '9' => $holidayIconAbb,
                'a' => $holidayFromDate,
                'b' => $holidayToDate,
                'c' => $holidayNumberOfDays
            );

            if (isset($responseListOfHourlyAttendance) &&
                isset($responseHoliday)
            ) {
                $json = array('hourly_attendance' => $responseListOfHourlyAttendance,
                    'holiday' => $responseHoliday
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

    public function listOfStudentsDailyAttendance($attendanceDailyId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $attendance = new attendance();
            $student = new student();
            $holiday = new holiday();
            $general = new general();

            $attendanceDayTag1 = getTodayDate();
            $attendanceDayTag1 = new DateTime($attendanceDayTag1);
            $attendanceDayTag1->modify('-1 day');
            $attendanceDayTag1 = $attendanceDayTag1->format('Y-m-d');

            $attendanceDayTag2 = getTodayDate();
            $attendanceDayTag2 = new DateTime($attendanceDayTag2);
            $attendanceDayTag2->modify('-2 day');
            $attendanceDayTag2 = $attendanceDayTag2->format('Y-m-d');

            $attendanceDayTag3 = getTodayDate();
            $attendanceDayTag3 = new DateTime($attendanceDayTag3);
            $attendanceDayTag3->modify('-3 day');
            $attendanceDayTag3 = $attendanceDayTag3->format('Y-m-d');

            $attendanceDayTag4 = getTodayDate();
            $attendanceDayTag4 = new DateTime($attendanceDayTag4);
            $attendanceDayTag4->modify('-4 day');
            $attendanceDayTag4 = $attendanceDayTag4->format('Y-m-d');

            $attendanceDayTag5 = getTodayDate();
            $attendanceDayTag5 = new DateTime($attendanceDayTag5);
            $attendanceDayTag5->modify('-5 day');
            $attendanceDayTag5 = $attendanceDayTag5->format('Y-m-d');

            $attendanceDayTag6 = getTodayDate();
            $attendanceDayTag6 = new DateTime($attendanceDayTag6);
            $attendanceDayTag6->modify('-6 day');
            $attendanceDayTag6 = $attendanceDayTag6->format('Y-m-d');

            $attendanceDayTag7 = getTodayDate();
            $attendanceDayTag7 = new DateTime($attendanceDayTag7);
            $attendanceDayTag7->modify('-7 day');
            $attendanceDayTag7 = $attendanceDayTag7->format('Y-m-d');

            $attendanceDayTag8 = getTodayDate();
            $attendanceDayTag8 = new DateTime($attendanceDayTag8);
            $attendanceDayTag8->modify('-8 day');
            $attendanceDayTag8 = $attendanceDayTag8->format('Y-m-d');

            $attendanceDayTag9 = getTodayDate();
            $attendanceDayTag9 = new DateTime($attendanceDayTag9);
            $attendanceDayTag9->modify('-9 day');
            $attendanceDayTag9 = $attendanceDayTag9->format('Y-m-d');

            $attendanceDayTag10 = getTodayDate();
            $attendanceDayTag10 = new DateTime($attendanceDayTag10);
            $attendanceDayTag10->modify('-10 day');
            $attendanceDayTag10 = $attendanceDayTag10->format('Y-m-d');

            $responseListOfStudentsDailyAttendance = array();
            $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

            $queryListOfStudentsDailyAttendance = "select attendance_daily_student_list_id,student_id,student_is_present,
            student_is_expected from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId 
            and is_deleted = $isDeleted order by date_created asc;";
            $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                $attendanceDailyStudentListId = $row['attendance_daily_student_list_id'];
                $studentId = $row['student_id'];
                $studentIsPresent = $row['student_is_present'];
                $studentIsExpected = $row['student_is_expected'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag1, $studentId, $schoolId)) {
                    $attendanceStudentDay1 = "h";
                    $attendanceStudentDayTag1 = strtotime($attendanceDayTag1);
                    $attendanceStudentDayTag1 = date('d', $attendanceStudentDayTag1);
                } else {
                    $attendanceStudentDay1 = $this->studentDailyAttendanceForDay($studentId, 1);
                    $attendanceStudentDayTag1 = $this->studentDailyAttendanceForDayTag($studentId, 1);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag2, $studentId, $schoolId)) {
                    $attendanceStudentDay2 = "h";
                    $attendanceStudentDayTag2 = strtotime($attendanceDayTag2);
                    $attendanceStudentDayTag2 = date('d', $attendanceStudentDayTag2);
                } else {
                    $attendanceStudentDay2 = $this->studentDailyAttendanceForDay($studentId, 2);
                    $attendanceStudentDayTag2 = $this->studentDailyAttendanceForDayTag($studentId, 2);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag3, $studentId, $schoolId)) {
                    $attendanceStudentDay3 = "h";
                    $attendanceStudentDayTag3 = strtotime($attendanceDayTag3);
                    $attendanceStudentDayTag3 = date('d', $attendanceStudentDayTag3);
                } else {
                    $attendanceStudentDay3 = $this->studentDailyAttendanceForDay($studentId, 3);
                    $attendanceStudentDayTag3 = $this->studentDailyAttendanceForDayTag($studentId, 3);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag4, $studentId, $schoolId)) {
                    $attendanceStudentDay4 = "h";
                    $attendanceStudentDayTag4 = strtotime($attendanceDayTag4);
                    $attendanceStudentDayTag4 = date('d', $attendanceStudentDayTag4);
                } else {
                    $attendanceStudentDay4 = $this->studentDailyAttendanceForDay($studentId, 4);
                    $attendanceStudentDayTag4 = $this->studentDailyAttendanceForDayTag($studentId, 4);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag5, $studentId, $schoolId)) {
                    $attendanceStudentDay5 = "h";
                    $attendanceStudentDayTag5 = strtotime($attendanceDayTag5);
                    $attendanceStudentDayTag5 = date('d', $attendanceStudentDayTag5);
                } else {
                    $attendanceStudentDay5 = $this->studentDailyAttendanceForDay($studentId, 5);
                    $attendanceStudentDayTag5 = $this->studentDailyAttendanceForDayTag($studentId, 5);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag6, $studentId, $schoolId)) {
                    $attendanceStudentDay6 = "h";
                    $attendanceStudentDayTag6 = strtotime($attendanceDayTag6);
                    $attendanceStudentDayTag6 = date('d', $attendanceStudentDayTag6);
                } else {
                    $attendanceStudentDay6 = $this->studentDailyAttendanceForDay($studentId, 6);
                    $attendanceStudentDayTag6 = $this->studentDailyAttendanceForDayTag($studentId, 6);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag7, $studentId, $schoolId)) {
                    $attendanceStudentDay7 = "h";
                    $attendanceStudentDayTag7 = strtotime($attendanceDayTag7);
                    $attendanceStudentDayTag7 = date('d', $attendanceStudentDayTag7);
                } else {
                    $attendanceStudentDay7 = $this->studentDailyAttendanceForDay($studentId, 7);
                    $attendanceStudentDayTag7 = $this->studentDailyAttendanceForDayTag($studentId, 7);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag8, $studentId, $schoolId)) {
                    $attendanceStudentDay8 = "h";
                    $attendanceStudentDayTag8 = strtotime($attendanceDayTag8);
                    $attendanceStudentDayTag8 = date('d', $attendanceStudentDayTag8);
                } else {
                    $attendanceStudentDay8 = $this->studentDailyAttendanceForDay($studentId, 8);
                    $attendanceStudentDayTag8 = $this->studentDailyAttendanceForDayTag($studentId, 8);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag9, $studentId, $schoolId)) {
                    $attendanceStudentDay9 = "h";
                    $attendanceStudentDayTag9 = strtotime($attendanceDayTag9);
                    $attendanceStudentDayTag9 = date('d', $attendanceStudentDayTag9);
                } else {
                    $attendanceStudentDay9 = $this->studentDailyAttendanceForDay($studentId, 9);
                    $attendanceStudentDayTag9 = $this->studentDailyAttendanceForDayTag($studentId, 9);
                }

                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag10, $studentId, $schoolId)) {
                    $attendanceStudentDay10 = "h";
                    $attendanceStudentDayTag10 = strtotime($attendanceDayTag10);
                    $attendanceStudentDayTag10 = date('d', $attendanceStudentDayTag10);
                } else {
                    $attendanceStudentDay10 = $this->studentDailyAttendanceForDay($studentId, 10);
                    $attendanceStudentDayTag10 = $this->studentDailyAttendanceForDayTag($studentId, 10);
                }

                array_push($responseListOfStudentsDailyAttendance, array(
                    '1' => $attendanceStudentDay1,
                    '2' => $attendanceStudentDay2,
                    '3' => $attendanceStudentDay3,
                    '4' => $attendanceStudentDay4,
                    '5' => $attendanceStudentDay5,
                    '6' => $attendanceStudentDay6,
                    '7' => $attendanceStudentDay7,
                    '8' => $attendanceStudentDay8,
                    '9' => $attendanceStudentDay9,
                    'a' => $attendanceStudentDay10,

                    'b' => $attendanceStudentDayTag1,
                    'c' => $attendanceStudentDayTag2,
                    'd' => $attendanceStudentDayTag3,
                    'e' => $attendanceStudentDayTag4,
                    'f' => $attendanceStudentDayTag5,
                    'g' => $attendanceStudentDayTag6,
                    'h' => $attendanceStudentDayTag7,
                    'i' => $attendanceStudentDayTag8,
                    'j' => $attendanceStudentDayTag9,
                    'k' => $attendanceStudentDayTag10,

                    'l' => $studentName,
                    'm' => $studentAbb,
                    'n' => $studentHasImage,
                    'o' => $studentImageLink,
                    'p' => $studentUserSubAccountType,
                    'q' => $studentIsExpected,
                    'r' => $studentRollNumber,
                    's' => $attendanceDailyStudentListId,
                    't' => $attendanceTaken,
                    'u' => $studentIsPresent
                ));
            }

            $key = 'r';
            $responseListOfStudentsDailyAttendance = $general->valSortAsc($responseListOfStudentsDailyAttendance, $key);

            if (isset($responseListOfStudentsDailyAttendance)) {
                return $responseListOfStudentsDailyAttendance;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsPeriodAttendance($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $student = new student();
            $timetable = new timetable();
            $attendance = new attendance();
            $general = new general();

            $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
            $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
            $numberOfLectures = $timetable->getNumberOfLecturesFromTimetableId($timetableId);
            $attendanceTaken = $attendance->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);

            $queryListOfStudentsPeriodAttendance = "select attendance_period_student_list_id, student_id,
            student_is_present, student_is_expected from attendance_period_student_list where attendance_period_id = $attendancePeriodId 
            and is_deleted = $isDeleted order by date_created asc;";
            $resultListOfStudentsPeriodAttendance = mysqli_query($this->con, $queryListOfStudentsPeriodAttendance);
            $responseListOfStudentsPeriodAttendance = array();
            while ($row = mysqli_fetch_array($resultListOfStudentsPeriodAttendance)) {
                $attendancePeriodStudentListId = $row['attendance_period_student_list_id'];
                $studentId = $row['student_id'];
                $studentIsPresent = $row['student_is_present'];
                $studentIsExpected = $row['student_is_expected'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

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
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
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
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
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
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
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
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = "0";
                        $attendanceStudentLectureTag6 = "0";
                        $attendanceStudentLectureTag7 = "0";
                        $attendanceStudentLectureTag8 = "0";
                        $attendanceStudentLectureTag9 = "0";
                        $attendanceStudentLectureTag10 = "0";
                    }
                        break;

                    case 5: {
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                        $attendanceStudentLectureTag6 = "0";
                        $attendanceStudentLectureTag7 = "0";
                        $attendanceStudentLectureTag8 = "0";
                        $attendanceStudentLectureTag9 = "0";
                        $attendanceStudentLectureTag10 = "0";
                    }
                        break;

                    case 6: {
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                        $attendanceStudentLectureTag6 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                        $attendanceStudentLectureTag7 = "0";
                        $attendanceStudentLectureTag8 = "0";
                        $attendanceStudentLectureTag9 = "0";
                        $attendanceStudentLectureTag10 = "0";
                    }
                        break;

                    case 7: {
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                        $attendanceStudentLectureTag6 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                        $attendanceStudentLectureTag7 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                        $attendanceStudentLectureTag8 = "0";
                        $attendanceStudentLectureTag9 = "0";
                        $attendanceStudentLectureTag10 = "0";
                    }
                        break;

                    case 8: {
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                        $attendanceStudentLectureTag6 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                        $attendanceStudentLectureTag7 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                        $attendanceStudentLectureTag8 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                        $attendanceStudentLectureTag9 = "0";
                        $attendanceStudentLectureTag10 = "0";
                    }
                        break;

                    case 9: {
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                        $attendanceStudentLectureTag6 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                        $attendanceStudentLectureTag7 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                        $attendanceStudentLectureTag8 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                        $attendanceStudentLectureTag9 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 9);
                        $attendanceStudentLectureTag10 = "0";
                    }
                        break;

                    case 10: {
                        $attendanceStudentLectureTag1 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 1);
                        $attendanceStudentLectureTag2 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 2);
                        $attendanceStudentLectureTag3 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 3);
                        $attendanceStudentLectureTag4 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 4);
                        $attendanceStudentLectureTag5 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 5);
                        $attendanceStudentLectureTag6 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 6);
                        $attendanceStudentLectureTag7 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 7);
                        $attendanceStudentLectureTag8 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 8);
                        $attendanceStudentLectureTag9 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 9);
                        $attendanceStudentLectureTag10 = $this->studentPeriodAttendanceForPeriodTag($timetableId, $studentId, 10);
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

                array_push($responseListOfStudentsPeriodAttendance, array(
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
                    'b' => $attendancePeriodStudentListId,
                    'c' => $studentIsPresent,
                    'd' => $studentIsExpected,
                    'e' => $studentName,
                    'f' => $studentHasImage,
                    'g' => $studentImageLink,
                    'h' => $studentAbb,
                    'i' => $studentRollNumber,
                    'j' => $studentUserSubAccountType,
                    'k' => $attendanceTaken,
                    'l' => $numberOfLectures
                ));
            }

            $key = 'i';
            $responseListOfStudentsPeriodAttendance = $general->valSortAsc($responseListOfStudentsPeriodAttendance, $key);

            if (isset($responseListOfStudentsPeriodAttendance)) {
                return $responseListOfStudentsPeriodAttendance;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEmployeesDailyAttendance($employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $attendance = new attendance();
            $employee = new employees();
            $user = new user();
            $holiday = new holiday();

            $attendanceDate = $attendance->getAttendanceForDateFromEmployeeListDailyAttendanceId($employeeAttendanceDailyId);
            $attendanceTodayDate = getTodayDate();
            $attendanceDateStrt = strtotime($attendanceDate);
            $attendanceTodayDate = strtotime($attendanceTodayDate);
            if ($attendanceTodayDate > $attendanceDateStrt) {
                $isExpired = 1;
            } else {
                $isExpired = 0;
            }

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

            $responseListOfEmployeesDailyAttendance = array();
            $attendanceTaken = $attendance->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);

            $queryListOfEmployeesDailyAttendance = "select is_live,employee_list_daily_attendance_id,employee_id,is_present,is_expected 
            ,is_pending,is_late from employee_list_daily_attendance where employee_attendance_daily_id = $employeeAttendanceDailyId 
            and is_deleted = $isDeleted order by date_created asc;";
            $resultListOfEmployeesDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfEmployeesDailyAttendance)) {
                /* Shift has started - set pending to 1 once is_live = 1 */
                /*Two headers pending(anything greater than 10 mins is late) and live*/
                $isLive = $row['is_live'];
                $isPending = $row['is_pending'];

                $employeeListDailyAttendanceId = $row['employee_list_daily_attendance_id'];
                $employeeId = $row['employee_id'];
                $isPresent = $row['is_present'];
                $isExpected = $row['is_expected'];
                $isLate = $row['is_late'];

                $shiftStartTime = $employee->getShiftStartTimeFromEmployeeId($employeeId);
                if ($isExpired > 0) {
                    $shiftStartTime = $attendanceDate . " " . $shiftStartTime;
                    $shiftStartTime = new DateTime($shiftStartTime);
                    $shiftStartTimeTimeAgo = $shiftStartTime->format('Y-m-d H:i:s');
                    $shiftStartFinal = getTimeAgo($shiftStartTimeTimeAgo);
                } else {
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
                }

                $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);

                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                $employeeIsOnline = $user->getUserOnlineFromUserId($employeeUserId);
                $employeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($employeeUserAccountId, $employeeUserSubAccountType);

                $employeeName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                $employeeHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                $employeeImageLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                $employeeAbb = $user->getOfficialUserAbb($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag1, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay1 = "h";
                    $attendanceEmployeeDayTag1 = strtotime($attendanceDayTag1);
                    $attendanceEmployeeDayTag1 = date('d', $attendanceEmployeeDayTag1);
                } else {
                    $attendanceEmployeeDay1 = $this->employeeDailyAttendanceForDay($employeeId, 1);
                    $attendanceEmployeeDayTag1 = $this->employeeDailyAttendanceForDayTag($employeeId, 1);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag2, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay2 = "h";
                    $attendanceEmployeeDayTag2 = strtotime($attendanceDayTag2);
                    $attendanceEmployeeDayTag2 = date('d', $attendanceEmployeeDayTag2);
                } else {
                    $attendanceEmployeeDay2 = $this->employeeDailyAttendanceForDay($employeeId, 2);
                    $attendanceEmployeeDayTag2 = $this->employeeDailyAttendanceForDayTag($employeeId, 2);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag3, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay3 = "h";
                    $attendanceEmployeeDayTag3 = strtotime($attendanceDayTag3);
                    $attendanceEmployeeDayTag3 = date('d', $attendanceEmployeeDayTag3);
                } else {
                    $attendanceEmployeeDay3 = $this->employeeDailyAttendanceForDay($employeeId, 3);
                    $attendanceEmployeeDayTag3 = $this->employeeDailyAttendanceForDayTag($employeeId, 3);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag4, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay4 = "h";
                    $attendanceEmployeeDayTag4 = strtotime($attendanceDayTag4);
                    $attendanceEmployeeDayTag4 = date('d', $attendanceEmployeeDayTag4);
                } else {
                    $attendanceEmployeeDay4 = $this->employeeDailyAttendanceForDay($employeeId, 4);
                    $attendanceEmployeeDayTag4 = $this->employeeDailyAttendanceForDayTag($employeeId, 4);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag5, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay5 = "h";
                    $attendanceEmployeeDayTag5 = strtotime($attendanceDayTag5);
                    $attendanceEmployeeDayTag5 = date('d', $attendanceEmployeeDayTag5);
                } else {
                    $attendanceEmployeeDay5 = $this->employeeDailyAttendanceForDay($employeeId, 5);
                    $attendanceEmployeeDayTag5 = $this->employeeDailyAttendanceForDayTag($employeeId, 5);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag6, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay6 = "h";
                    $attendanceEmployeeDayTag6 = strtotime($attendanceDayTag6);
                    $attendanceEmployeeDayTag6 = date('d', $attendanceEmployeeDayTag6);
                } else {
                    $attendanceEmployeeDay6 = $this->employeeDailyAttendanceForDay($employeeId, 6);
                    $attendanceEmployeeDayTag6 = $this->employeeDailyAttendanceForDayTag($employeeId, 6);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag7, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay7 = "h";
                    $attendanceEmployeeDayTag7 = strtotime($attendanceDayTag7);
                    $attendanceEmployeeDayTag7 = date('d', $attendanceEmployeeDayTag7);
                } else {
                    $attendanceEmployeeDay7 = $this->employeeDailyAttendanceForDay($employeeId, 7);
                    $attendanceEmployeeDayTag7 = $this->employeeDailyAttendanceForDayTag($employeeId, 7);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag8, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay8 = "h";
                    $attendanceEmployeeDayTag8 = strtotime($attendanceDayTag8);
                    $attendanceEmployeeDayTag8 = date('d', $attendanceEmployeeDayTag8);
                } else {
                    $attendanceEmployeeDay8 = $this->employeeDailyAttendanceForDay($employeeId, 8);
                    $attendanceEmployeeDayTag8 = $this->employeeDailyAttendanceForDayTag($employeeId, 8);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag9, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay9 = "h";
                    $attendanceEmployeeDayTag9 = strtotime($attendanceDayTag9);
                    $attendanceEmployeeDayTag9 = date('d', $attendanceEmployeeDayTag9);
                } else {
                    $attendanceEmployeeDay9 = $this->employeeDailyAttendanceForDay($employeeId, 9);
                    $attendanceEmployeeDayTag9 = $this->employeeDailyAttendanceForDayTag($employeeId, 9);
                }

                if ($holiday->getUserHasHolidayFromDate($attendanceDayTag10, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                    $attendanceEmployeeDay10 = "h";
                    $attendanceEmployeeDayTag10 = strtotime($attendanceDayTag10);
                    $attendanceEmployeeDayTag10 = date('d', $attendanceEmployeeDayTag10);
                } else {
                    $attendanceEmployeeDay10 = $this->employeeDailyAttendanceForDay($employeeId, 10);
                    $attendanceEmployeeDayTag10 = $this->employeeDailyAttendanceForDayTag($employeeId, 10);
                }

                array_push($responseListOfEmployeesDailyAttendance, array(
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

                    'b' => $attendanceEmployeeDayTag1,
                    'c' => $attendanceEmployeeDayTag2,
                    'd' => $attendanceEmployeeDayTag3,
                    'e' => $attendanceEmployeeDayTag4,
                    'f' => $attendanceEmployeeDayTag5,
                    'g' => $attendanceEmployeeDayTag6,
                    'h' => $attendanceEmployeeDayTag7,
                    'i' => $attendanceEmployeeDayTag8,
                    'j' => $attendanceEmployeeDayTag9,
                    'k' => $attendanceEmployeeDayTag10,

                    'l' => $employeeName,
                    'm' => $employeeAbb,
                    'n' => $employeeHasImage,
                    'o' => $employeeImageLink,
                    'p' => $employeeUserSubAccountType,
                    'q' => $isExpected,
                    'r' => $employeeJobTitle,
                    's' => $employeeListDailyAttendanceId,
                    't' => $attendanceTaken,
                    'u' => $isPresent,
                    'v' => $shiftStartFinal,
                    'w' => $employeeIsOnline,
                    'x' => $isExpired,
                    'y' => $isPending,
                    'z' => $isLive,
                    '0' => $isLate
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['l'], $b['l']);
            }

            usort($responseListOfEmployeesDailyAttendance, 'compare_name');

            if (isset($responseListOfEmployeesDailyAttendance)) {
                return $responseListOfEmployeesDailyAttendance;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEmployeesHourlyAttendance($employeeAttendanceHourlyId)
    {
        try {
            $employee = new employees();
            $user = new user();
            $attendance = new attendance();

            $isDeleted = 0;
            $isLive = 1;

            $queryListOfEmployeesHourlyAttendance = "select is_live,employee_list_hourly_attendance_id,employee_list_daily_attendance_id,
            employee_id,attendance_hour,is_present,is_expected from employee_list_hourly_attendance 
            where employee_attendance_hourly_id = $employeeAttendanceHourlyId 
            and is_deleted = $isDeleted and is_live = $isLive order by date_created asc;";
            $resultListOfEmployeesHourlyAttendance = mysqli_query($this->con, $queryListOfEmployeesHourlyAttendance);
            $responseListOfEmployeesHourlyAttendance = array();

            $attendanceTaken = $attendance->getAttendanceTakenFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
            while ($row = mysqli_fetch_array($resultListOfEmployeesHourlyAttendance)) {
                $isLive = $row['is_live']; /* Shift has started - set pending to 1 once is_live = 1 */
                if ($isLive > 0) {
                    $employeeListHourlyAttendanceId = $row['employee_list_hourly_attendance_id'];
                    $employeeListDailyAttendanceId = $row['employee_list_daily_attendance_id'];
                    $employeeId = $row['employee_id'];
                    $attendanceHour = $row['attendance_hour'];
                    $isPresent = $row['is_present'];
                    $isExpected = $row['is_expected'];

                    $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                    $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                    $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);

                    $shiftStartTime = $employee->getShiftStartTimeFromEmployeeId($employeeId);
                    $shiftStartTime = new DateTime($shiftStartTime);

                    $shiftStartTimeTimeAgo = $shiftStartTime->format('Y-m-d H:i:s');
                    $shiftStartTimeTimeAgo = getTimeAgo($shiftStartTimeTimeAgo);

                    $shiftStart = $shiftStartTime->format("g:i A");

                    $shiftStartFinal = $shiftStart . " or " . $shiftStartTimeTimeAgo;

                    $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                    $employeeIsOnline = $user->getUserOnlineFromUserId($employeeUserId);
                    $employeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($employeeUserAccountId, $employeeUserSubAccountType);

                    $employeeName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $employeeHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $employeeImageLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $employeeAbb = $user->getOfficialUserAbb($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                    $numberOfShiftHours = $employee->getNumberOfShiftHoursFromEmployeeId($employeeId);

                    switch ($numberOfShiftHours) {
                        case 0: {
                            $attendanceEmployeeHour1 = 2;
                            $attendanceEmployeeHour2 = 2;
                            $attendanceEmployeeHour3 = 2;
                            $attendanceEmployeeHour4 = 2;
                            $attendanceEmployeeHour5 = 2;
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = "0";
                            $attendanceEmployeeHourTag2 = "0";
                            $attendanceEmployeeHourTag3 = "0";
                            $attendanceEmployeeHourTag4 = "0";
                            $attendanceEmployeeHourTag5 = "0";
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 1: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = 2;
                            $attendanceEmployeeHour3 = 2;
                            $attendanceEmployeeHour4 = 2;
                            $attendanceEmployeeHour5 = 2;
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = "0";
                            $attendanceEmployeeHourTag3 = "0";
                            $attendanceEmployeeHourTag4 = "0";
                            $attendanceEmployeeHourTag5 = "0";
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 2: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = 2;
                            $attendanceEmployeeHour4 = 2;
                            $attendanceEmployeeHour5 = 2;
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = "0";
                            $attendanceEmployeeHourTag4 = "0";
                            $attendanceEmployeeHourTag5 = "0";
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 3: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = 2;
                            $attendanceEmployeeHour5 = 2;
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = "0";
                            $attendanceEmployeeHourTag5 = "0";
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 4: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = 2;
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = "0";
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 5: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 6: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHour6 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHourTag6 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 7: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHour6 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHour7 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHourTag6 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHourTag7 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 8: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHour6 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHour7 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHour8 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 8);
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHourTag6 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHourTag7 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHourTag8 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 8);
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 9: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHour6 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHour7 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHour8 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 8);
                            $attendanceEmployeeHour9 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 9);
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHourTag6 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHourTag7 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHourTag8 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 8);
                            $attendanceEmployeeHourTag9 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 9);
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;

                        case 10: {
                            $attendanceEmployeeHour1 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHour2 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHour3 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHour4 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHour5 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHour6 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHour7 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHour8 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 8);
                            $attendanceEmployeeHour9 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 9);
                            $attendanceEmployeeHour10 = $this->employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, 10);

                            $attendanceEmployeeHourTag1 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 1);
                            $attendanceEmployeeHourTag2 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 2);
                            $attendanceEmployeeHourTag3 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 3);
                            $attendanceEmployeeHourTag4 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 4);
                            $attendanceEmployeeHourTag5 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 5);
                            $attendanceEmployeeHourTag6 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 6);
                            $attendanceEmployeeHourTag7 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 7);
                            $attendanceEmployeeHourTag8 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 8);
                            $attendanceEmployeeHourTag9 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 9);
                            $attendanceEmployeeHourTag10 = $this->employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, 10);
                        }
                            break;

                        default: {
                            $attendanceEmployeeHour1 = 2;
                            $attendanceEmployeeHour2 = 2;
                            $attendanceEmployeeHour3 = 2;
                            $attendanceEmployeeHour4 = 2;
                            $attendanceEmployeeHour5 = 2;
                            $attendanceEmployeeHour6 = 2;
                            $attendanceEmployeeHour7 = 2;
                            $attendanceEmployeeHour8 = 2;
                            $attendanceEmployeeHour9 = 2;
                            $attendanceEmployeeHour10 = 2;

                            $attendanceEmployeeHourTag1 = "0";
                            $attendanceEmployeeHourTag2 = "0";
                            $attendanceEmployeeHourTag3 = "0";
                            $attendanceEmployeeHourTag4 = "0";
                            $attendanceEmployeeHourTag5 = "0";
                            $attendanceEmployeeHourTag6 = "0";
                            $attendanceEmployeeHourTag7 = "0";
                            $attendanceEmployeeHourTag8 = "0";
                            $attendanceEmployeeHourTag9 = "0";
                            $attendanceEmployeeHourTag10 = "0";
                        }
                            break;
                    }

                    array_push($responseListOfEmployeesHourlyAttendance, array(
                        '1' => $attendanceEmployeeHour1,
                        '2' => $attendanceEmployeeHour2,
                        '3' => $attendanceEmployeeHour3,
                        '4' => $attendanceEmployeeHour4,
                        '5' => $attendanceEmployeeHour5,
                        '6' => $attendanceEmployeeHour6,
                        '7' => $attendanceEmployeeHour7,
                        '8' => $attendanceEmployeeHour8,
                        '9' => $attendanceEmployeeHour9,
                        'a' => $attendanceEmployeeHour10,

                        'b' => $attendanceEmployeeHourTag1,
                        'c' => $attendanceEmployeeHourTag2,
                        'd' => $attendanceEmployeeHourTag3,
                        'e' => $attendanceEmployeeHourTag4,
                        'f' => $attendanceEmployeeHourTag5,
                        'g' => $attendanceEmployeeHourTag6,
                        'h' => $attendanceEmployeeHourTag7,
                        'i' => $attendanceEmployeeHourTag8,
                        'j' => $attendanceEmployeeHourTag9,
                        'k' => $attendanceEmployeeHourTag10,

                        'l' => $employeeName,
                        'm' => $employeeAbb,
                        'n' => $employeeHasImage,
                        'o' => $employeeImageLink,
                        'p' => $employeeUserSubAccountType,
                        'q' => $isExpected,
                        'r' => $employeeJobTitle,
                        's' => $employeeListHourlyAttendanceId,
                        't' => $attendanceTaken,
                        'u' => $isPresent,
                        'v' => $shiftStartFinal,
                        'w' => $employeeIsOnline,
                        'x' => $attendanceHour,
                        'y' => $numberOfShiftHours
                    ));
                }
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['l'], $b['l']);
            }

            usort($responseListOfEmployeesHourlyAttendance, 'compare_name');

            if (isset($responseListOfEmployeesHourlyAttendance)) {
                return $responseListOfEmployeesHourlyAttendance;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function studentDailyAttendanceForDay($studentId, $int)
    {
        try {
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            $attendanceFunction = new attendance();

            $queryListOfStudentsDailyAttendance = "select student_is_present, student_is_late, attendance_daily_id from attendance_daily_student_list 
            where student_id = $studentId and date < '$todayDate' and is_deleted = $isDeleted order by date desc limit $int;";
            $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
            $iterator = 1;
            $resultAttendance = "n";
            while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                $studentIsPresent = $row['student_is_present'];
                $studentIsLate = $row['student_is_late'];
                if ($studentIsPresent > 0) {
                    if ($studentIsLate > 0) {
                        $attendance = 2;
                    } else {
                        $attendance = 1;
                    }
                } else {
                    $attendance = 0;
                }

                if ($iterator == $int) {
                    $attendanceDailyId = $row['attendance_daily_id'];
                    $attendanceTaken = $attendanceFunction->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                    if ($attendanceTaken > 0) {
                        switch ($attendance) {
                            case 0: {
                                $resultAttendance = "a"; /*Absent*/
                            }
                                break;

                            case 1: {
                                $resultAttendance = "p"; /*Present*/
                            }
                                break;

                            case 2: {
                                $resultAttendance = "l"; /*Late*/
                            }
                                break;
                        }
                    } else {
                        $resultAttendance = "n";
                    }
                }
                $iterator++;
            }
            return $resultAttendance;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function studentDailyAttendanceForDayTag($studentId, $int)
    {
        try {
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');
            $queryListOfStudentsDailyAttendance = "select date from attendance_daily_student_list where student_id = $studentId and date < '$todayDate'
            and is_deleted = $isDeleted order by date desc limit $int;";
            $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
            $iterator = 1;
            $dayOfMonth = 0;
            while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                if ($iterator == $int) {
                    $date = $row['date'];
                    $attendanceDate = strtotime($date);
                    $dayOfMonth = date('d', $attendanceDate);
                }
                $iterator++;
            }
            return $dayOfMonth;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_daily_id FROM attendance_period WHERE attendance_period_id = ?;");
            $stmt->bind_param("i", $attendancePeriodId);
            if ($stmt->execute()) {
                $stmt->bind_result($timetableDailyId);
                $stmt->fetch();
                $stmt->close();
                return $timetableDailyId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentPeriodAttendanceForPeriod($timetableId, $studentId, $int)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentsDailyAttendance = "select timetable_daily_id from timetable_daily where timetable_id = $timetableId and 
            is_deleted = $isDeleted order by period_number asc;";
            $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
            $iterator = 1;
            $studentIsPresent = 0;
            while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                if ($iterator == $int) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                    $attendancePeriodStudentListId = $this->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $studentId);
                    $studentIsPresent = $this->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                }
                $iterator++;
            }
            return $studentIsPresent;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentDailyAttendanceForToday($studentId, $schoolId)
    {
        try {
            /*Legend
            $resultAttendance = 0 - NA
            $resultAttendance = 1 - Absent
            $resultAttendance = 2 - Present
            $resultAttendance = 3 - Late
            $resultAttendance = 4 - Pending
            $resultAttendance = 5 - Holiday
            */


            $isDeleted = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            $holiday = new holiday();

            $resultAttendance = 0;
            if ($holiday->getStudentHasHolidayFromDate($todayDate, $studentId, $schoolId)) {
                $resultAttendance = 5;
                return $resultAttendance;
            } else {
                $attendance = new attendance();
                $queryListOfEmployeesDailyAttendance = "select student_is_present, student_is_late, attendance_daily_id 
                from attendance_daily_student_list where student_id = $studentId and date = '$todayDate' 
                and is_deleted = $isDeleted order by date desc;";
                $resultListOfEmployeesDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesDailyAttendance);
                while ($row = mysqli_fetch_array($resultListOfEmployeesDailyAttendance)) {
                    $attendanceDailyId = $row['attendance_daily_id'];
                    $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                    if ($attendanceTaken == 0) {
                        $resultAttendance = 4;
                    } else {
                        $studentIsPresent = $row['student_is_present']; //
                        $studentIsLate = $row['student_is_late'];
                        if ($studentIsPresent > 0) {
                            if ($studentIsLate > 0) {
                                $resultAttendance = 3;
                            } else {
                                $resultAttendance = 2;
                            }
                        } else {
                            $resultAttendance = 1;
                        }
                    }
                }
                return $resultAttendance;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeeDailyAttendanceForToday($employeeId)
    {
        try {
            $holiday = new holiday();
            $employees = new employees();

            /*Legend
            $resultAttendance = 0 - Absent
            $resultAttendance = 1 - Present
            $resultAttendance = 2 - Late
            $resultAttendance = 3 - Pending
            $resultAttendance = 4 - Holiday
            $resultAttendance = 5 - NA
            */
            $isDeleted = 0;
            $isLive = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');


            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

            if ($holiday->getUserHasHolidayFromDate($todayDate, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                $attendance = 4;
                return $attendance;
            } else {
                $queryListOfEmployeesDailyAttendance = "select is_pending, is_present, is_late from employee_list_daily_attendance 
                where employee_id = $employeeId and attendance_for_date = '$todayDate'
                and is_deleted = $isDeleted and is_live = $isLive order by attendance_for_date desc;";
                $resultListOfEmployeesDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesDailyAttendance);
                $attendance = 5;
                while ($row = mysqli_fetch_array($resultListOfEmployeesDailyAttendance)) {
                    $isPending = $row['is_pending'];
                    if ($isPending > 0) {
                        $attendance = 3;
                    } else {
                        $employeeIsPresent = $row['is_present']; //
                        $employeeIsLate = $row['is_late'];
                        if ($employeeIsPresent > 0) {
                            if ($employeeIsLate > 0) {
                                $attendance = 2;
                            } else {
                                $attendance = 1;
                            }
                        } else {
                            $attendance = 0;
                        }
                    }
                }
                return $attendance;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeeDailyAttendanceForDay($employeeId, $int)
    {
        try {
            $isDeleted = 0;
            $isLive = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            $attendanceFunction = new attendance();

            $queryListOfEmployeesDailyAttendance = "select is_present,is_late,employee_attendance_daily_id from employee_list_daily_attendance 
            where employee_id = $employeeId and attendance_for_date < '$todayDate'
            and is_deleted = $isDeleted and is_live = $isLive order by attendance_for_date desc;";
            $resultListOfEmployeesDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesDailyAttendance);
            $iterator = 1;
            $resultAttendance = "n";
            while ($row = mysqli_fetch_array($resultListOfEmployeesDailyAttendance)) {
                $employeeIsPresent = $row['is_present'];
                $employeeIsLate = $row['is_late'];
                if ($employeeIsPresent > 0) {
                    if ($employeeIsLate > 0) {
                        $attendance = 2;
                    } else {
                        $attendance = 1;
                    }
                } else {
                    $attendance = 0;
                }

                if ($iterator == $int) {
                    $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                    $attendanceTaken = $attendanceFunction->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
                    if ($attendanceTaken > 0) {
                        switch ($attendance) {
                            case 0: {
                                $resultAttendance = "a"; /*Absent*/
                            }
                                break;

                            case 1: {
                                $resultAttendance = "p"; /*Present*/
                            }
                                break;

                            case 2: {
                                $resultAttendance = "l"; /*Late*/
                            }
                                break;
                        }
                    } else {
                        $resultAttendance = "n";
                    }
                }
                $iterator++;
            }
            return $resultAttendance;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeeDailyAttendanceForDayTag($employeeId, $int)
    {
        try {
            $isDeleted = 0;
            $isLive = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            $queryListOfEmployeesDailyAttendance = "select attendance_for_date from employee_list_daily_attendance where employee_id = $employeeId 
            and attendance_for_date < '$todayDate' and is_deleted = $isDeleted and is_live = $isLive order by attendance_for_date desc;";
            $resultListOfEmployeesDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesDailyAttendance);
            $iterator = 1;
            $dayOfMonth = 0;
            while ($row = mysqli_fetch_array($resultListOfEmployeesDailyAttendance)) {
                if ($iterator == $int) {
                    $date = $row['attendance_for_date'];
                    $attendanceDate = strtotime($date);
                    $dayOfMonth = date('d', $attendanceDate);
                }

                $iterator++;
            }
            return $dayOfMonth;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeeHourlyAttendanceForHour($employeeListDailyAttendanceId, $employeeId, $int)
    {
        try {
            $isDeleted = 0;
            $isLive = 1;
            $attendanceFunction = new attendance();

            $queryListOfEmployeesHourlyAttendance = "select is_present, is_late, employee_attendance_hourly_id from employee_list_hourly_attendance 
            where employee_id = $employeeId and employee_list_daily_attendance_id = $employeeListDailyAttendanceId
            and is_deleted = $isDeleted and is_live = $isLive order by attendance_hour asc;";
            $resultListOfEmployeesHourlyAttendance = mysqli_query($this->con, $queryListOfEmployeesHourlyAttendance);
            $iterator = 1;
            $resultAttendance = "n";
            while ($row = mysqli_fetch_array($resultListOfEmployeesHourlyAttendance)) {
                $employeeIsPresent = $row['is_present'];
                $employeeIsLate = $row['is_late'];
                if ($employeeIsPresent > 0) {
                    if ($employeeIsLate > 0) {
                        $attendance = 2;
                    } else {
                        $attendance = 1;
                    }
                } else {
                    $attendance = 0;
                }

                if ($iterator == $int) {
                    $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                    $attendanceTaken = $attendanceFunction->getAttendanceTakenFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                    if ($attendanceTaken > 0) {
                        switch ($attendance) {
                            case 0: {
                                $resultAttendance = "a"; /*Absent*/
                            }
                                break;

                            case 1: {
                                $resultAttendance = "p"; /*Present*/
                            }
                                break;

                            case 2: {
                                $resultAttendance = "l"; /*Late*/
                            }
                                break;
                        }
                    } else {
                        $resultAttendance = "n";
                    }
                }

                $iterator++;
            }
            return $resultAttendance;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeeHourlyAttendanceForHourTag($employeeListDailyAttendanceId, $employeeId, $int)
    {
        try {
            $isDeleted = 0;
            $isLive = 1;
            $queryListOfEmployeesHourlyAttendance = "select attendance_hour from employee_list_hourly_attendance where employee_id = $employeeId 
            and employee_list_daily_attendance_id = $employeeListDailyAttendanceId and is_deleted = $isDeleted and is_live = $isLive order by attendance_hour asc;";
            $resultListOfEmployeesHourlyAttendance = mysqli_query($this->con, $queryListOfEmployeesHourlyAttendance);
            $iterator = 1;
            $attendanceHour = 0;
            while ($row = mysqli_fetch_array($resultListOfEmployeesHourlyAttendance)) {
                if ($iterator == $int) {
                    $attendanceHour = $row['attendance_hour'];
                }
                $iterator++;
            }
            return $attendanceHour;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list WHERE attendance_period_id = ? AND student_id = ? AND 
            is_deleted = ?;");
            $stmt->bind_param("iii", $attendancePeriodId, $studentId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($attendancePeriodStudentListId);
                $stmt->fetch();
                $stmt->close();
                return $attendancePeriodStudentListId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_is_present FROM attendance_period_student_list WHERE attendance_period_student_list_id = ?;");
            $stmt->bind_param("i", $attendancePeriodStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentIsPresent);
                $stmt->fetch();
                $stmt->close();
                return $studentIsPresent;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_is_late FROM attendance_period_student_list WHERE attendance_period_student_list_id = ?;");
            $stmt->bind_param("i", $attendancePeriodStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentIsLate);
                $stmt->fetch();
                $stmt->close();
                return $studentIsLate;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id FROM attendance_daily_student_list WHERE attendance_daily_id = ? AND student_id = ? AND 
            is_deleted = ?;");
            $stmt->bind_param("iii", $attendanceDailyId, $studentId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceDailyStudentListId);
                $stmt->fetch();
                $stmt->close();
                return $attendanceDailyStudentListId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIsPresentFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_is_present FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentIsPresent);
                $stmt->fetch();
                $stmt->close();
                return $studentIsPresent;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIsLateFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_is_late FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentIsLate);
                $stmt->fetch();
                $stmt->close();
                return $studentIsLate;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function todayAttendanceStudent($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*
         * 0 - Absent
         * 1 - Present
         * 2 - Late
         * 3 - Not Taken
         * */

        $todayDate = getTodayDate();
        $student = new student();
        $timetable = new timetable();
        $attendance = new attendance();

        $totalNumberOfLectures = 0;

        $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
        $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

        try {
            $isDeleted = 0;
            $holiday = new holiday();
            $responseListOfTodaysAttendance = array();

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($isHoliday) {
            } else {
                $queryListOfTodaysAttendance = "select timetable_daily_id, is_over, is_in_process, is_break 
                from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and timetable_id = $timetableId order by period_number asc;";
                $resultListOfTodaysAttendance = mysqli_query($this->con, $queryListOfTodaysAttendance);
                $periodNumber = 1;
                while ($row = mysqli_fetch_array($resultListOfTodaysAttendance)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isOver = $row['is_over'];
                    $isInProcess = $row['is_in_process'];
                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $attendanceDailyId = $attendance->getAttendanceDailyIdFromTimetableId($timetableId);
                        $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            if ($isInProcess > 0) {
                                $lectureState = 1;
                            } else {
                                $lectureState = 2;
                            }
                        }

                        if ($attendanceTaken > 0) {
                            if ($this->studentExistsNonDeletedInAttendanceDailyStudentListFromAttendanceDailyIdAndStudentId($attendanceDailyId, $userAccountId)) {
                                $attendanceDailyStudentListId = $this->getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $userAccountId);
                                $studentIsPresent = $this->getStudentIsPresentFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                                if ($studentIsPresent > 0) {
                                    $studentIsLate = $this->getStudentIsLateFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                                    if ($studentIsLate > 0) {
                                        $studentAttendance = 2;
                                    } else {
                                        $studentAttendance = 1;
                                    }
                                } else {
                                    $studentAttendance = 0;
                                }

                                array_push($responseListOfTodaysAttendance, array(
                                    '1' => $periodNumber, // lecture_number
                                    '2' => $studentAttendance, // lecture_attendance
                                    '3' => $lectureState // lecture_state
                                ));
                                $periodNumber++;
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            array_push($responseListOfTodaysAttendance, array(
                                '1' => $periodNumber, // lecture_number
                                '2' => 3, // lecture_attendance
                                '3' => $lectureState // lecture_state
                            ));
                            $periodNumber++;
                        }
                    } else {
                        $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                        $attendanceTaken = $this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);

                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            if ($isInProcess > 0) {
                                $lectureState = 1;
                            } else {
                                $lectureState = 2;
                            }
                        }

                        if ($attendanceTaken > 0) {
                            if ($this->studentExistsNonDeletedInAttendancePeriodStudentListFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId)) {
                                $attendancePeriodStudentListId = $this->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId);
                                $studentIsPresent = $this->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                if ($studentIsPresent > 0) {
                                    $studentIsLate = $this->getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                    if ($studentIsLate > 0) {
                                        $studentAttendance = 2;
                                    } else {
                                        $studentAttendance = 1;
                                    }
                                } else {
                                    $studentAttendance = 0;
                                }

                                array_push($responseListOfTodaysAttendance, array(
                                    '1' => $periodNumber, // lecture_number
                                    '2' => $studentAttendance, // lecture_attendance
                                    '3' => $lectureState // lecture_state
                                ));
                                $periodNumber++;
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            array_push($responseListOfTodaysAttendance, array(
                                '1' => $periodNumber, // lecture_number
                                '2' => 3, // lecture_attendance
                                '3' => $lectureState // lecture_state
                            ));
                            $periodNumber++;
                        }
                    }
                }
                $totalNumberOfLectures = $periodNumber - 1;
            }

            $checkInActive = $this->verifyCheckInActive($schoolId, $userPrimeId,
                $userAccountId, $userSubAccountType);

            $isActive = $checkInActive['is_active'];
            if (is_bool($isActive)) {
                if ($isActive) {
                    $isActive = 1;
                } else {
                    $isActive = 0;
                }
            }
            $checkInType = $checkInActive['check_in_type'];
            $checkInId = $checkInActive['check_in_id'];
            $message = $checkInActive['message'];

            $result = array(
                '1' => $totalNumberOfLectures, // number_of_lectures
                '2' => $responseListOfTodaysAttendance, // t_and_a_attendance_lectures
                '3' => $isActive, // is_check_in_active
                '4' => $checkInType, // check_in_type
                '5' => $checkInId, // check_in_id
                '6' => $message // checking_message
            );
            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAttendanceStateFromTimetableDailyIdAndStudentId($userAccountId, $timetableDailyId)
    {
        try {
            /*
             * 0 - Absent
             * 1 - Present
             * 2 - Late
             * 3 - Not Taken
             * */
            $attendance = new attendance();
            $timetable = new timetable();

            $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
            $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);
            if ($isBreak > 0) {
                $attendanceDailyId = $attendance->getAttendanceDailyIdFromTimetableId($timetableId);
                $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

                if ($attendanceTaken > 0) {
                    if ($this->studentExistsNonDeletedInAttendanceDailyStudentListFromAttendanceDailyIdAndStudentId($attendanceDailyId, $userAccountId)) {
                        $attendanceDailyStudentListId = $this->getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $userAccountId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                        if ($studentIsPresent > 0) {
                            $studentIsLate = $this->getStudentIsLateFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                            if ($studentIsLate > 0) {
                                $studentAttendance = 2;
                            } else {
                                $studentAttendance = 1;
                            }
                        } else {
                            $studentAttendance = 0;
                        }
                    } else {
                        $studentAttendance = 3;
                    }
                } else {
                    $studentAttendance = 3;
                }
            } else {
                $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);

                if ($attendanceTaken > 0) {
                    if ($this->studentExistsNonDeletedInAttendancePeriodStudentListFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId)) {
                        $attendancePeriodStudentListId = $this->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                        if ($studentIsPresent > 0) {
                            $studentIsLate = $this->getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                            if ($studentIsLate > 0) {
                                $studentAttendance = 2;
                            } else {
                                $studentAttendance = 1;
                            }
                        } else {
                            $studentAttendance = 0;
                        }
                    } else {
                        $studentAttendance = 3;
                    }
                } else {
                    $studentAttendance = 3;
                }
            }
            return $studentAttendance;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function weeksAttendanceStudent($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $student = new student();
        $timetable = new timetable();
        $holiday = new holiday();

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);

        $responseListOfWeeksAttendance = array();

        $year = getTodayDate();
        $year = new DateTime($year);
        $year = $year->format('Y');

        $week = getTodayDate();
        $week = new DateTime($week);
        $week = $week->format('W');

        $dateMonday = getTodayDate();
        $dateMonday = new DateTime($dateMonday);
        $dateMonday->setISODate($year, $week, 1);
        $dateMonday = $dateMonday->format("Y-m-d");

        $dateTuesday = getTodayDate();
        $dateTuesday = new DateTime($dateTuesday);
        $dateTuesday->setISODate($year, $week, 2);
        $dateTuesday = $dateTuesday->format("Y-m-d");

        $dateWednesday = getTodayDate();
        $dateWednesday = new DateTime($dateWednesday);
        $dateWednesday->setISODate($year, $week, 3);
        $dateWednesday = $dateWednesday->format("Y-m-d");

        $dateThursday = getTodayDate();
        $dateThursday = new DateTime($dateThursday);
        $dateThursday->setISODate($year, $week, 4);
        $dateThursday = $dateThursday->format("Y-m-d");

        $dateFriday = getTodayDate();
        $dateFriday = new DateTime($dateFriday);
        $dateFriday->setISODate($year, $week, 5);
        $dateFriday = $dateFriday->format("Y-m-d");

        $dateSaturday = getTodayDate();
        $dateSaturday = new DateTime($dateSaturday);
        $dateSaturday->setISODate($year, $week, 6);
        $dateSaturday = $dateSaturday->format("Y-m-d");

        $dateSunday = getTodayDate();
        $dateSunday = new DateTime($dateSunday);
        $dateSunday->setISODate($year, $week, 7);
        $dateSunday = $dateSunday->format("Y-m-d");

        $timetableMondayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateMonday);
        $timetableTuesdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateTuesday);
        $timetableWednesdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateWednesday);
        $timetableThursdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateThursday);
        $timetableFridayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateFriday);
        $timetableSaturdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateSaturday);
        $timetableSundayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateSunday);

        /*Monday*/
        $tempDateMonday = $dateMonday;
        $dateMonday = new DateTime($dateMonday);
        $dateMonday = $dateMonday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateMonday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateMonday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableMondayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableMondayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateMonday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateMonday, // day_number
                                '2' => 0, // day_state
                                '3' => 0 // attendance_state
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateMonday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateMonday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateMonday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }


        /*Tuesday*/
        $tempDateTuesday = $dateTuesday;
        $dateTuesday = new DateTime($dateTuesday);
        $dateTuesday = $dateTuesday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateTuesday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateTuesday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableTuesdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableTuesdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateTuesday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateTuesday, // day_number
                                '2' => 0, // day_state
                                '3' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateTuesday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateTuesday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateTuesday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }


        /*Wednesday*/
        $tempDateWednesday = $dateWednesday;
        $dateWednesday = new DateTime($dateWednesday);
        $dateWednesday = $dateWednesday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateWednesday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateWednesday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableWednesdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableWednesdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateWednesday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateWednesday, // day_number
                                '2' => 0, // day_state
                                '3' => 0 // attendance_state
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateWednesday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateWednesday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateWednesday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }


        /*Thursday*/
        $tempDateThursday = $dateThursday;
        $dateThursday = new DateTime($dateThursday);
        $dateThursday = $dateThursday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateThursday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateThursday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableThursdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableThursdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateThursday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateThursday, // day_number
                                '2' => 0, // day_state
                                '3' => 0 // attendance_state
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateThursday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateThursday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateThursday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }


        /*Friday*/
        $tempDateFriday = $dateFriday;
        $dateFriday = new DateTime($dateFriday);
        $dateFriday = $dateFriday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateFriday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateFriday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableFridayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableFridayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateFriday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateFriday, // day_number
                                '2' => 0, // day_state
                                '3' => 0 // attendance_state
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateFriday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateFriday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateFriday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }


        /*Saturday*/
        $tempDateSaturday = $dateSaturday;
        $dateSaturday = new DateTime($dateSaturday);
        $dateSaturday = $dateSaturday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateSaturday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateSaturday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableSaturdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableSaturdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateSaturday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateSaturday, // day_number
                                '2' => 0, // day_state
                                '3' => 0 // attendance_state
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateSaturday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateSaturday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateSaturday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }


        /*Sunday*/
        $tempDateSunday = $dateSunday;
        $dateSunday = new DateTime($dateSunday);
        $dateSunday = $dateSunday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($tempDateSunday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dateSunday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableSundayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableSundayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateSunday, // day_number
                                '2' => 0, // day_state
                                '3' => 1 // attendance_state
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                '1' => $dateSunday, // day_number
                                '2' => 0, // day_state
                                '3' => 0 // attendance_state
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            '1' => $dateSunday, // day_number
                            '2' => 1, // day_state
                            '3' => 1 // attendance_state
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dateSunday, // day_number
                        '2' => 1, // day_state
                        '3' => 1 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dateSunday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        }

        $result = array(
            '1' => $responseListOfWeeksAttendance, // t_and_a_weeks_attendance
        );

        return $result;
    }

    public function todayAttendance($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*
         * 0 - Absent
         * 1 - Present
         * 2 - Late
         * 3 - Not Taken
         * */

        $todayDate = getTodayDate();
        $student = new student();
        $timetable = new timetable();
        $totalNumberOfLectures = 0;

        $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
        $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
        try {
            $isDeleted = 0;
            $holiday = new holiday();
            $responseListOfTodaysAttendance = array();

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";

                $queryListOfTodaysAttendance = "select timetable_daily_id from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId
                    and timetable_id = $timetableId order by period_number desc;";
                $resultListOfTodaysAttendance = mysqli_query($this->con, $queryListOfTodaysAttendance);
                $periodNumber = 1;
                while ($row = mysqli_fetch_array($resultListOfTodaysAttendance)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                    $attendanceTaken = $this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);
                    if ($attendanceTaken > 0) {
                        if ($this->studentExistsNonDeletedInAttendancePeriodStudentListFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId)) {
                            $attendancePeriodStudentListId = $this->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId);
                            $studentIsPresent = $this->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                            if ($studentIsPresent > 0) {
                                $studentIsLate = $this->getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                if ($studentIsLate > 0) {
                                    $studentAttendance = 2;
                                } else {
                                    $studentAttendance = 1;
                                }
                            } else {
                                $studentAttendance = 0;
                            }

                            array_push($responseListOfTodaysAttendance, array(
                                'lecture_number' => $periodNumber,
                                'lecture_attendance' => $studentAttendance
                            ));
                            $periodNumber++;
                        } else {
                            /*Do nothing*/
                        }
                    } else {
                        array_push($responseListOfTodaysAttendance, array(
                            'lecture_number' => $periodNumber,
                            'lecture_attendance' => 3
                        ));
                        $periodNumber++;
                    }
                }
                $totalNumberOfLectures = $periodNumber - 1;
            }


            $result = array(
                'number_of_lectures' => $totalNumberOfLectures,
                'is_a_holiday' => $isHoliday,
                'holiday_title' => $holidayTitle,
                'holiday_from' => $holidayFrom,
                'holiday_to' => $holidayTo,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                't_and_a_todays_attendance' => $responseListOfTodaysAttendance
            );

            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function weeksAttendance($weekNumber, $userAccountId)
    {
        $student = new student();
        $timetable = new timetable();

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);

        $responseListOfWeeksAttendance = array();
        $todayDate = getTodayDate();

        $year = new DateTime($todayDate);
        $year = $year->format('Y');

        $week = new DateTime($weekNumber);
        $week = $week->format('W');

        $dateMonday = new DateTime($todayDate);
        $weekStart = $dateMonday;
        $dateMonday->setISODate($year, $week, 1);
        $dateMonday = $dateMonday->format("Y-m-d");

        $dateTuesday = new DateTime($todayDate);
        $dateTuesday->setISODate($year, $week, 2);
        $dateTuesday = $dateTuesday->format("Y-m-d");

        $dateWednesday = new DateTime($todayDate);
        $dateWednesday->setISODate($year, $week, 3);
        $dateWednesday = $dateWednesday->format("Y-m-d");

        $dateThursday = new DateTime($todayDate);
        $dateThursday->setISODate($year, $week, 4);
        $dateThursday = $dateThursday->format("Y-m-d");

        $dateFriday = new DateTime($todayDate);
        $dateFriday->setISODate($year, $week, 5);
        $dateFriday = $dateFriday->format("Y-m-d");

        $dateSaturday = new DateTime($todayDate);
        $dateSaturday->setISODate($year, $week, 6);
        $dateSaturday = $dateSaturday->format("Y-m-d");

        $dateSunday = new DateTime($todayDate);
        $weekEnd = $dateSunday;
        $dateSunday->setISODate($year, $week, 7);
        $dateSunday = $dateSunday->format("Y-m-d");

        $title = "Week no - " . $week . " " . $weekStart->format('jS M') . " to " . $weekEnd->format('jS M');

        $timetableMondayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateMonday);
        $timetableTuesdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateTuesday);
        $timetableWednesdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateWednesday);
        $timetableThursdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateThursday);
        $timetableFridayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateFriday);
        $timetableSaturdayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateSaturday);
        $timetableSundayId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dateSunday);

        /*Monday*/
        $dateMonday = new DateTime($dateMonday);
        $dateMonday = $dateMonday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableMondayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateMonday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableMondayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableMondayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateMonday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateMonday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateMonday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateMonday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateMonday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        /*Tuesday*/
        $dateTuesday = new DateTime($dateTuesday);
        $dateTuesday = $dateTuesday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableTuesdayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateTuesday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableTuesdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableTuesdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateTuesday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateTuesday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateTuesday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateTuesday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateTuesday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        /*Wednesday*/
        $dateWednesday = new DateTime($dateWednesday);
        $dateWednesday = $dateWednesday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableWednesdayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateWednesday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableWednesdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableWednesdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateWednesday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateWednesday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateWednesday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateWednesday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateWednesday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        /*Thursday*/
        $dateThursday = new DateTime($dateThursday);
        $dateThursday = $dateThursday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableThursdayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateThursday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableThursdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableThursdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateThursday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateThursday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateThursday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateThursday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateThursday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        /*Friday*/
        $dateFriday = new DateTime($dateFriday);
        $dateFriday = $dateFriday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableFridayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateFriday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableFridayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableFridayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateFriday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateFriday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateFriday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateFriday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateFriday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        /*Saturday*/
        $dateSaturday = new DateTime($dateSaturday);
        $dateSaturday = $dateSaturday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableSaturdayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateSaturday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableSaturdayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableSaturdayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateSaturday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateSaturday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateSaturday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateSaturday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateSaturday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        /*Sunday*/
        $dateSunday = new DateTime($dateSunday);
        $dateSunday = $dateSunday->format('d');
        if ($timetable->getIsHolidayFromTimetableId($timetableSundayId) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                'date' => $dateSunday,
                'day_state' => 2,
                'attendance' => 1
            ));
        } else {
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableSundayId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableSundayId);
                $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                if ($attendanceTaken > 0) {
                    if ($this->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)) {
                        $attendanceStudentDailyListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                        $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId);
                        if ($studentIsPresent > 0) {
                            /*Present*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateSunday,
                                'day_state' => 0,
                                'attendance' => 1
                            ));
                        } else {
                            /*Absent*/
                            array_push($responseListOfWeeksAttendance, array(
                                'date' => $dateSunday,
                                'day_state' => 0,
                                'attendance' => 0
                            ));
                        }
                    } else {
                        /*Not taken or Future*/
                        array_push($responseListOfWeeksAttendance, array(
                            'date' => $dateSunday,
                            'day_state' => 1,
                            'attendance' => 1
                        ));
                    }
                } else {
                    /*Not taken or Future*/
                    array_push($responseListOfWeeksAttendance, array(
                        'date' => $dateSunday,
                        'day_state' => 1,
                        'attendance' => 1
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    'date' => $dateSunday,
                    'day_state' => 1,
                    'attendance' => 1
                ));
            }
        }


        $result = array(
            'title' => $title,
            't_and_a_weeks_attendance' => $responseListOfWeeksAttendance,
        );

        return $result;
    }

    public function generateAttendancePeriodStudentList()
    {
        $student = new student();
        $attendance = new attendance();
        $division = new division();

        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format('Y-m-d');

        $isHoliday = 0;
        $queryListOfTodayTimetable = "select school_div_id, timetable_id, school_id from timetable 
        where timetable_date = '$todayDate' and is_holiday = $isHoliday;";
        $resultListOfTodayTimetable = mysqli_query($this->con, $queryListOfTodayTimetable);
        while ($row = mysqli_fetch_array($resultListOfTodayTimetable)) {
            $schoolDivId = $row['school_div_id'];
            $timetableId = $row['timetable_id'];
            $schoolId = $row['school_id'];
            $isDeleted = 0;
            $isBreak = 0;
            $queryListOfTodayTimetableDaily = "select timetable_daily_id, teacher_id, subject_id from timetable_daily 
            where timetable_id = $timetableId and is_deleted = $isDeleted and is_break = $isBreak;";
            $resultListOfTodayTimetableDaily = mysqli_query($this->con, $queryListOfTodayTimetableDaily);
            while ($row = mysqli_fetch_array($resultListOfTodayTimetableDaily)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $teacherId = $row['teacher_id'];
                $subjectId = $row['subject_id'];
                if ($this->checkNonDeletedTimetableDailyIdExistsInAttendancePeriod($timetableDailyId)) {
                    $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                    $isDeleted = 0;
                    $defaultAttendancePresent = $division->getDefaultAttendancePresentFromSchoolDivId($schoolDivId);
                    $queryListOfSubjectStudents = "select student_id from subject_students where subject_id = $subjectId and (is_deleted = $isDeleted 
                        or is_deleted_by_student = $isDeleted) and school_div_id = $schoolDivId;";
                    $resultListOfSubjectStudents = mysqli_query($this->con, $queryListOfSubjectStudents);
                    while ($row = mysqli_fetch_array($resultListOfSubjectStudents)) {
                        $studentId = $row['student_id'];
                        $isDeleted = $student->getIsDeletedFromStudentId($studentId);
                        if ($isDeleted == 0) {
                            if ($attendance->checkIfStudentExistsInAttendancePeriodStudentListFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId)) {
                                $attendancePeriodStudentListId = $this->getAttendancePeriodStudentListIdFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId);
                                $studentIsDeleted = $this->getIsDeletedFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                if ($studentIsDeleted > 0) {
                                    $studentIsDeleted = 0;
                                    $attendance->setIsDeletedPresentFromAttendancePeriodStudentListId($studentIsDeleted, $attendancePeriodStudentListId);
                                }
                            } else {
                                $attendance->createAttendancePeriodStudentEntry($schoolId, $studentId, $schoolDivId,
                                    $attendancePeriodId, $timetableDailyId, $defaultAttendancePresent);
                            }
                        } else {
                            if ($attendance->checkIfStudentExistsInAttendancePeriodStudentListFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId)) {
                                $attendancePeriodStudentListId = $this->getAttendancePeriodStudentListIdFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId);
                                $studentIsDeleted = $this->getIsDeletedFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                if ($studentIsDeleted == 0) {
                                    $studentIsDeleted = 1;
                                    $attendance->setIsDeletedPresentFromAttendancePeriodStudentListId($studentIsDeleted, $attendancePeriodStudentListId);
                                }
                            }
                        }
                    }
                } else {
                    if ($attendance->createAttendancePeriod($schoolId, $subjectId, $teacherId, $timetableDailyId, $schoolDivId)) {
                        $defaultAttendancePresent = $division->getDefaultAttendancePresentFromSchoolDivId($schoolDivId);
                        $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                        $isDeleted = 0;
                        $queryListOfSubjectStudents = "select student_id from subject_students where subject_id = $subjectId and (is_deleted = $isDeleted 
                        or is_deleted_by_student = $isDeleted) and school_div_id = $schoolDivId;";
                        $resultListOfSubjectStudents = mysqli_query($this->con, $queryListOfSubjectStudents);
                        while ($row = mysqli_fetch_array($resultListOfSubjectStudents)) {
                            $studentId = $row['student_id'];
                            $isDeleted = $student->getIsDeletedFromStudentId($studentId);
                            if ($isDeleted == 0) {
                                $attendance->createAttendancePeriodStudentEntry($schoolId, $studentId, $schoolDivId,
                                    $attendancePeriodId, $timetableDailyId, $defaultAttendancePresent);
                            }
                        }
                    }
                }
            }
        }
    }

    public function generateAttendanceDailyStudentList()
    {
        $division = new division();

        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format('Y-m-d');

        $isHoliday = 0;
        $queryListOfTodayTimetable = "select school_div_id, timetable_id, school_id from timetable 
        where timetable_date = '$todayDate' and is_holiday = $isHoliday;";
        $resultListOfTodayTimetable = mysqli_query($this->con, $queryListOfTodayTimetable);
        while ($row = mysqli_fetch_array($resultListOfTodayTimetable)) {
            $schoolDivId = $row['school_div_id'];
            $timetableId = $row['timetable_id'];
            $schoolId = $row['school_id'];
            $isDeleted = 0;

            /* Check if timetable id exists in attendance daily*/
            if ($this->checkTimetableIdExistsInAttendanceDaily($timetableId)) {
                $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableId);
                $isDeletedAttendanceDailyId = $this->getIsDeletedFromAttendanceDailyId($attendanceDailyId);
                if ($isDeletedAttendanceDailyId > 0) {
                    $newIsDeleted = 0;
                    $this->setIsDeletedFromAttendanceDailyId($newIsDeleted, $attendanceDailyId);
                }
            } else {
                /* Create entry in attendance_daily */
                if ($this->createAttendanceDaily($schoolId, $schoolDivId, $timetableId)) {
                    $defaultAttendancePresent = $division->getDefaultAttendancePresentFromSchoolDivId($schoolDivId);
                    $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableId);
                    $queryListOfStudentsOfDivision = "select student_id from prime_students where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                    $resultListOfStudentsOfDivision = mysqli_query($this->con, $queryListOfStudentsOfDivision);
                    while ($row = mysqli_fetch_array($resultListOfStudentsOfDivision)) {
                        $studentId = $row['student_id'];
                        $this->createAttendanceDailyStudentEntry($studentId, $schoolDivId, $schoolId,
                            $attendanceDailyId, $defaultAttendancePresent);
                    }
                } else {

                }
            }
        }
    }

    public function generateEmployeeHourlyAttendanceList()
    {
        $school = new school();
        $todayDate = getTodayDate();

        $isDeleted = 0;
        $queryListOfTodayEmployeeAttendanceDaily = "select employee_attendance_daily_id, school_id from employee_attendance_daily 
        where is_deleted = $isDeleted and attendance_date = '$todayDate';";
        $resultListOfTodayEmployeeAttendanceDaily = mysqli_query($this->con, $queryListOfTodayEmployeeAttendanceDaily);
        while ($row = mysqli_fetch_array($resultListOfTodayEmployeeAttendanceDaily)) {
            $employeeDailyAttendanceId = $row['employee_attendance_daily_id'];
            $schoolId = $row['school_id'];
            $hasHourlyAttendance = 1;
            $iterator = 0;

            /* Check if school has hourly attendance for employees */
            $queryListOfSchoolEmployees = "select has_hourly_attendance from employees where is_deleted = $isDeleted and school_id = $schoolId 
            and has_hourly_attendance = $hasHourlyAttendance order by shift_start_time asc;";
            $resultListOfSchoolEmployees = mysqli_query($this->con, $queryListOfSchoolEmployees);
            while ($row = mysqli_fetch_array($resultListOfSchoolEmployees)) {
                $hasHourlyAttendance = $row['has_hourly_attendance'];
                if ($hasHourlyAttendance > 0) {
                    $iterator++;
                }
            }

            if ($iterator > 0) {
                /* School has hourly attendance for employees */
                /* Now build hours */
                $workingHoursStartTime = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                $numberOfWorkingHours = $school->getNumberOfWorkingHoursFromPrimeSchoolId($schoolId);


                $todayDate = new DateTime($todayDate);
                $todayDate = $todayDate->format('Y-m-d');

                $todaysWorkingHoursStartTime = $todayDate . " " . $workingHoursStartTime . '.000000';

                $hourTag = 1;
                while ($numberOfWorkingHours > 0) {
                    $nextWorkingHoursStartTime = new DateTime($todaysWorkingHoursStartTime);
                    $nextWorkingHoursStartTime->modify('+60 minutes');
                    $nextWorkingHoursStartTime = $nextWorkingHoursStartTime->format("Y-m-d H:i:s.u");

                    $this->createEmployeeAttendanceHourly($schoolId, $employeeDailyAttendanceId, $hourTag, $todaysWorkingHoursStartTime,
                        $nextWorkingHoursStartTime);
                    $numberOfWorkingHours--;
                    $todaysWorkingHoursStartTime = $nextWorkingHoursStartTime;
                    $hourTag++;
                }
            }
        }
    }

    public function generateEmployeeDailyAttendanceList()
    {
        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format('Y-m-d');

        $holiday = new holiday();
        $user = new user();
        $isDeleted = 0;
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            if ($holiday->getAllHasHolidayFromDate($todayDate, $schoolId)) {
                /*Do nothing*/
            } else {
                /*Check if schoolId and todayDate exists in employee daily attendance*/
                if ($this->checkSchoolIdAndDateExistsInEmployeeAttendanceDaily($schoolId, $todayDate)) {
                    $employeeAttendanceDailyId = $this->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $todayDate);
                    $isDeletedEmployeeAttendanceDailyId = $this->getIsDeletedFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
                    if ($isDeletedEmployeeAttendanceDailyId > 0) {
                        $newIsDeleted = 0;
                        $this->setIsDeletedFromEmployeeAttendanceDailyId($newIsDeleted, $employeeAttendanceDailyId);
                    }

                    $queryListOfEmployees = "select user_prime_id, user_account_id, user_sub_account_type, employee_id
                        from employees where is_deleted = $isDeleted and school_id = $schoolId;";
                    $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
                    $iterator = 0;
                    while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                        $userPrimeId = $row['user_prime_id'];
                        $userAccountId = $row['user_account_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $employeeId = $row['employee_id'];
                        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                        if ($user->getIsDeletedFromUserAccountIdAndUserAccountType($userAccountId, $userAccountType) == 0) {
                            if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId)) {
                                /*Do nothing*/
                            } else {
                                $this->createAttendanceDailyEmployeeEntry($employeeId, $userPrimeId, $userAccountId,
                                    $userSubAccountType, $employeeAttendanceDailyId);
                            }
                            $iterator++;
                        }
                    }
                    $this->setAttendanceTotalFromEmployeeAttendanceDailyId($iterator, $employeeAttendanceDailyId);
                } else {
                    /* Create entry in employee_attendance_daily */
                    if ($this->createEmployeeAttendanceDaily($schoolId, $todayDate)) {
                        $employeeAttendanceDailyId = $this->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $todayDate);
                        $queryListOfEmployees = "select user_prime_id, user_account_id, user_sub_account_type, employee_id
                        from employees where is_deleted = $isDeleted and school_id = $schoolId;";
                        $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
                        $iterator = 0;
                        while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                            $userPrimeId = $row['user_prime_id'];
                            $userAccountId = $row['user_account_id'];
                            $userSubAccountType = $row['user_sub_account_type'];
                            $employeeId = $row['employee_id'];
                            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                            if ($user->getIsDeletedFromUserAccountIdAndUserAccountType($userAccountId, $userAccountType) == 0) {
                                $this->createAttendanceDailyEmployeeEntry($employeeId, $userPrimeId, $userAccountId,
                                    $userSubAccountType, $employeeAttendanceDailyId);
                                $iterator++;
                            }
                        }
                        $this->setAttendanceTotalFromEmployeeAttendanceDailyId($iterator, $employeeAttendanceDailyId);
                    }
                }
            }
        }
    }

    private function createAttendanceDaily($schoolId, $schoolDivId, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO attendance_daily (school_id, school_div_id, timetable_id, attendance_title, attendance_total, 
            attendance_present, attendance_absent,attendance_taken,attendance_notification_sent,
            is_deleted, attendance_taken_by_user_prime_id,attendance_taken_by_user_account_id,attendance_taken_by_user_sub_account_type,attendance_time_start,
            attendance_time_end,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $division = new division();
            $timetable = new timetable();
            $subscription = new subscription();
            $schoolAdmin = new schoolAdmin();
            $school = new school();

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $schoolAdminId = $subscription->getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId);
            $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
            $schoolAdminUserAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);

            $dateCreated = getServerTimeComplete();
            $attendanceTakenUserPrimeId = $schoolAdminUserPrimeId;
            $attendanceTakenUserAccountId = $schoolAdminId;
            $attendanceTakenUserSubAccountType = $schoolAdminUserAccountType;
            $attendanceTotal = $division->getNumberOfStudentsFromSchoolDivId($schoolDivId);
            $attendancePresent = 0;
            $attendanceAbsent = 0;
            $attendanceTaken = 0;
            $isDeleted = 0;
            $timetableDate = $timetable->getDateFromTimetableId($timetableId);
            $timetableDate = new DateTime($timetableDate);

            $day = $timetableDate->format('l');
            $month = $timetableDate->format('M');
            $dayDate = $timetableDate->format('jS');

            $timetableDate = $timetableDate->format("Y-m-d");

            $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $attendanceTitle = $schoolDivisionName . " " . $day . " " . $month . " " . $dayDate;
            $attendanceNotificationSent = 0;
            $numberOfLectures = $timetable->getNumberOfLecturesFromTimetableId($timetableId);
            if ($numberOfLectures > 0) {
                $attendanceTimeStart = $timetable->getStartTimeFromTimetableId($timetableId);
                $attendanceTimeEnd = $timetable->getEndTimeFromTimetableId($timetableId);
            } else {
                $attendanceTimeStart = $timetableDate . " " . $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                $attendanceTimeEnd = $timetableDate . " " . $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                $timetable->setStartTimeWithTimetableId($attendanceTimeStart, $timetableId);
                $timetable->setEndTimeWithTimetableId($attendanceTimeEnd, $timetableId);
            }


            $stmt->bind_param("iiisiiiiiiiisssss", $schoolId, $schoolDivId, $timetableId, $attendanceTitle, $attendanceTotal,
                $attendancePresent, $attendanceAbsent, $attendanceTaken, $attendanceNotificationSent,
                $isDeleted, $attendanceTakenUserPrimeId, $attendanceTakenUserAccountId, $attendanceTakenUserSubAccountType, $attendanceTimeStart,
                $attendanceTimeEnd, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function getAttendanceDailyIdFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_daily_id FROM attendance_daily WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceDailyId);
                $stmt->fetch();
                $stmt->close();
                return $attendanceDailyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherIdFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM attendance_period WHERE attendance_period_id = ?;");
            $stmt->bind_param("i", $attendancePeriodId);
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

    private function getNonDeletedAttendanceDailyIdFromTimetableId($timetableId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_id FROM attendance_daily WHERE timetable_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $timetableId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceDailyId);
                $stmt->fetch();
                $stmt->close();
                return $attendanceDailyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createAttendanceDailyStudentEntry($studentId, $schoolDivId, $schoolId,
                                                      $attendanceDailyId, $defaultAttendancePresent)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO attendance_daily_student_list (attendance_daily_id, school_div_id, class_teacher_id, 
            date,is_deleted, student_id, student_is_present,student_is_late,student_is_expected,date_created,date_modified,check_in_submitted,school_id,
            school_class_id,school_over_notification_sent) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $classTeacher = new classTeacher();
            $holiday = new holiday();
            $division = new division();
            if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            } else {
                $classTeacherId = null;
            }
            $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
            $todayDate = getTodayDate();
            $isDeleted = 0;
            $studentIsPresent = $defaultAttendancePresent;
            $studentIsLate = 0;
            $checkInSubmitted = 0;
            $schoolOverNotificationSent = 0;
            if ($holiday->getStudentHasHolidayFromDate($todayDate, $studentId, $schoolId)) {
                $studentIsExpected = 0;
            } else {
                $studentIsExpected = 1;
            }

            $stmt->bind_param("iiisiiiiissiiii", $attendanceDailyId, $schoolDivId, $classTeacherId,
                $todayDate, $isDeleted, $studentId, $studentIsPresent, $studentIsLate, $studentIsExpected,
                $dateCreated, $dateCreated, $checkInSubmitted, $schoolId, $schoolClassId,
                $schoolOverNotificationSent);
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

    private function checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeDailyAttendanceId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_id = ? AND employee_attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $employeeDailyAttendanceId, $isDeleted);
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

    private function checkTimetableIdExistsInAttendanceDaily($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_daily_id FROM attendance_daily WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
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

    private function checkNonDeletedTimetableIdExistsInAttendanceDaily($timetableId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_id FROM attendance_daily WHERE timetable_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $timetableId, $isDeleted);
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

    private function getIsDeletedFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM attendance_daily WHERE attendance_daily_id = ?;");
            $stmt->bind_param("i", $attendanceDailyId);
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

    private function setIsDeletedFromAttendanceDailyId($newIsDeleted, $attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_daily SET is_deleted = ?, date_modified = ? WHERE attendance_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $attendanceDailyId);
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

    private function checkNonDeletedTimetableDailyIdExistsInAttendancePeriod($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_period_id FROM attendance_period WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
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

    private function getIsDeletedFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM attendance_period WHERE attendance_period_id = ?;");
            $stmt->bind_param("i", $attendancePeriodId);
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

    private function getIsDeletedFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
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

    private function createAttendancePeriod($schoolId, $subjectId, $teacherId, $timetableDailyId, $schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO attendance_period (school_id, teacher_id, timetable_daily_id, attendance_title, attendance_total, 
            attendance_present, attendance_absent,attendance_taken,attendance_notification_sent,
            is_deleted,	attendance_time_start,attendance_time_end, date_created,date_modified,
            attendance_taken_by_user_prime_id,attendance_taken_by_user_account_id,
            attendance_taken_by_user_sub_account_type) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $division = new division();
            $timetable = new timetable();
            $subject = new subject();
            $subscription = new subscription();
            $schoolAdmin = new schoolAdmin();

            $dateCreated = getServerTimeComplete();
            $attendanceTotal = $subject->getNumberOfStudentsFromSubjectIdAndSchoolDivId($subjectId, $schoolDivId);
            $attendancePresent = 0;
            $attendanceAbsent = 0;
            $attendanceTaken = 0;
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);

            $day = $todayDate->format('l');
            $month = $todayDate->format('M');
            $dayDate = $todayDate->format('jS');

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
            $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $attendanceTitle = $subjectTitle . " " . $schoolDivisionName . " " . $day . " " . $month . " " . $dayDate;
            $attendanceNotificationSent = 0;
            $attendanceTimeStart = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
            $attendanceTimeEnd = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $schoolAdminId = $subscription->getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId);
            $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
            $schoolAdminUserAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);

            $stmt->bind_param("iiisiiiiiissssiis", $schoolId, $teacherId, $timetableDailyId,
                $attendanceTitle, $attendanceTotal, $attendancePresent, $attendanceAbsent, $attendanceTaken,
                $attendanceNotificationSent, $isDeleted, $attendanceTimeStart, $attendanceTimeEnd, $dateCreated,
                $dateCreated, $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    private function createAttendancePeriodStudentEntry($schoolId, $studentId, $schoolDivId,
                                                        $attendancePeriodId, $timetableDailyId,
                                                        $defaultAttendancePresent)
    {
        try {
            $timetable = new timetable();
            $holiday = new holiday();
            $division = new division();

            $stmt = $this->con->prepare("INSERT INTO attendance_period_student_list (attendance_period_id, school_div_id, period_number, 
            date,is_deleted, student_id, student_is_present,student_is_late,student_is_expected,date_created,date_modified,
            check_in_submitted,subject_id,school_id,school_class_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $dateCreated = getServerTimeComplete();
            $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
            $todayDate = getTodayDate();
            $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
            $isDeleted = 0;
            $studentIsPresent = $defaultAttendancePresent;
            $studentIsLate = 0;
            $checkInSubmitted = 0;
            $studentIsExpected = $holiday->getStudentHasHolidayFromDate($todayDate, $studentId, $schoolId);
            if ($studentIsExpected) {
                $studentIsExpected = 0;
            } else {
                $studentIsExpected = 1;
            }

            $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);

            $stmt->bind_param("iiisiiiiissiiii", $attendancePeriodId, $schoolDivId, $periodNumber,
                $todayDate, $isDeleted, $studentId, $studentIsPresent, $studentIsLate, $studentIsExpected,
                $dateCreated, $dateCreated, $checkInSubmitted, $subjectId, $schoolId, $schoolClassId);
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

    private function createEmployeeAttendanceDaily($schoolId, $todayDate)
    {
        try {
            $subscription = new subscription();
            $schoolAdmin = new schoolAdmin();

            $stmt = $this->con->prepare("INSERT INTO employee_attendance_daily (school_id, attendance_title, attendance_total, 
            attendance_present, attendance_absent,attendance_taken,attendance_date,attendance_notification_sent,
            is_deleted,	attendance_taken_by_user_prime_id,attendance_taken_by_user_account_id,attendance_taken_by_user_sub_account_type,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $attendanceNotificationSent = 0;
            $attendanceTotal = 0;
            $attendancePresent = 0;
            $attendanceAbsent = 0;
            $attendanceTaken = 0;
            $isDeleted = 0;
            $todayDate = new DateTime($todayDate);

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $schoolAdminId = $subscription->getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId);
            $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
            $schoolAdminUserAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);

            $day = $todayDate->format('l');
            $month = $todayDate->format('M');
            $dayDate = $todayDate->format('jS');

            $attendanceTitle = $day . " " . $month . " " . $dayDate;
            $attendanceDate = getTodayDate();

            $stmt->bind_param("isiiiisiiiisss", $schoolId, $attendanceTitle, $attendanceTotal,
                $attendancePresent, $attendanceAbsent, $attendanceTaken, $attendanceDate, $attendanceNotificationSent,
                $isDeleted, $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserAccountType,
                $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    private function createAttendanceDailyEmployeeEntry($employeeId, $userPrimeId, $userAccountId,
                                                        $userSubAccountType, $employeeAttendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO employee_list_daily_attendance (employee_attendance_daily_id, employee_id, 
            attendance_for_date,attendance_taken_at, is_present, is_live,is_late,is_expected,is_pending,manually_set,is_deleted,
            teacher_daily_lecture_notification_sent,date_created,date_modified,check_in_submitted,
            notification_sent,shift_over_notification_sent) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $teacherDailyLectureNotificationSent = 0;
            $notificationSent = 0;
            $isDeleted = 0;
            $isPresent = 0;
            $isLate = 0;
            $isPending = 1;
            $manuallySet = 0;
            $checkInSubmitted = 0;
            $shiftOverNotificationSent = 0;
            $isLive = 0;
            if ($holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $isExpected = 0;
            } else {
                $isExpected = 1;
            }


            $stmt->bind_param("iissiiiiiiiissiii", $employeeAttendanceDailyId, $employeeId,
                $todayDate, $dateCreated, $isPresent, $isLive, $isLate, $isExpected,
                $isPending, $manuallySet, $isDeleted, $teacherDailyLectureNotificationSent,
                $dateCreated, $dateCreated, $checkInSubmitted, $notificationSent, $shiftOverNotificationSent);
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

    public function getTeacherDailyLectureNotificationSentFromAttendanceDateAndEmployeeId($attendanceForDate, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_daily_lecture_notification_sent 
            FROM employee_list_daily_attendance WHERE attendance_for_date = '$attendanceForDate' AND employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherDailyLectureNotificationSent);
                $stmt->fetch();
                $stmt->close();
                return $teacherDailyLectureNotificationSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setTeacherDailyLectureNotificationSentFromAttendanceDateAndEmployeeId($teacherDailyLectureNotificationSent, $attendanceForDate, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET teacher_daily_lecture_notification_sent = ?, 
            date_modified = ? WHERE attendance_for_date = '$attendanceForDate' AND employee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $teacherDailyLectureNotificationSent, $dateModified, $employeeId);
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

    public function checkIfDailyAttendanceListHasBeenGenerateFromSchoolIdAndDate($schoolId, $date)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_attendance_daily_id FROM employee_attendance_daily 
            WHERE school_id = ? AND attendance_date = '$date';");
            $stmt->bind_param("i", $schoolId);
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

    private function createEmployeeAttendanceHourly($schoolId, $employeeDailyAttendanceId, $hourTag,
                                                    $todaysWorkingHoursStartTime, $nextWorkingHoursStartTime)
    {
        try {
            $subscription = new subscription();
            $schoolAdmin = new schoolAdmin();

            $stmt = $this->con->prepare("INSERT INTO employee_attendance_hourly (employee_attendance_daily_id, school_id, 
            attendance_title,attendance_total, attendance_present, attendance_absent,attendance_taken,attendance_time_start,attendance_time_end,
            attendance_notification_sent,is_deleted,attendance_taken_by_user_prime_id,attendance_taken_by_user_account_id,attendance_taken_by_user_sub_account_type,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $todayDate = getTodayDate();
            $isDeleted = 0;
            $todayDate = new DateTime($todayDate);

            $day = $todayDate->format('l');
            $month = $todayDate->format('M');
            $dayDate = $todayDate->format('jS');

            $suffixedHourTag = getOrdinalSuffix($hourTag);
            $attendanceTitle = $suffixedHourTag . " hour, " . $day . " " . $month . " " . $dayDate;
            $attendanceTotal = 0;
            $attendancePresent = 0;
            $attendanceAbsent = 0;
            $attendanceTaken = 0;
            $attendanceNotificationSent = 0;

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $schoolAdminId = $subscription->getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId);
            $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
            $schoolAdminUserAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);


            $stmt->bind_param("iisiiiissiiiisss", $employeeDailyAttendanceId, $schoolId,
                $attendanceTitle, $attendanceTotal, $attendancePresent, $attendanceAbsent, $attendanceTaken, $todaysWorkingHoursStartTime, $nextWorkingHoursStartTime,
                $attendanceNotificationSent, $isDeleted, $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserAccountType,
                $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $employeeAttendanceHourlyId = mysqli_insert_id($this->con);
                $hasHourlyAttendance = 1;
                $iterator = 0;
                $queryListOfEmployees = "select shift_start_time, shift_end_time, employee_id from employees 
                where is_deleted = $isDeleted and school_id = $schoolId and has_hourly_attendance = $hasHourlyAttendance;";
                $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
                while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                    $shiftStartTime = $row['shift_start_time'];
                    $shiftEndTime = $row['shift_end_time'];
                    $employeeId = $row['employee_id'];

                    $todayDate = getTodayDate();
                    $employeeShiftStartTime = $todayDate . " " . $shiftStartTime . ".000000";
                    $employeeShiftEndTime = $todayDate . " " . $shiftEndTime . ".000000";

                    $employeeShiftStartTimeVariable = strtotime($employeeShiftStartTime);
                    $employeeShiftEndTimeVariable = strtotime($employeeShiftEndTime);

                    $todaysWorkingHoursStartTimeVariable = strtotime($todaysWorkingHoursStartTime);
                    $nextWorkingHoursStartTimeVariable = strtotime($nextWorkingHoursStartTime);

                    if ($employeeShiftStartTimeVariable <= $todaysWorkingHoursStartTimeVariable && $employeeShiftEndTimeVariable >= $nextWorkingHoursStartTimeVariable) {
                        if ($this->createAttendanceHourlyEmployeeEntry($employeeId, $employeeAttendanceHourlyId, $employeeDailyAttendanceId,
                            $todaysWorkingHoursStartTime, $nextWorkingHoursStartTime)
                        ) {
                            $iterator++;
                        }
                    }

                    $this->setAttendanceTotalFromEmployeeAttendanceHourlyId($iterator, $employeeAttendanceHourlyId);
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

    private function createAttendanceHourlyEmployeeEntry($employeeId, $employeeAttendanceHourlyId, $employeeDailyAttendanceId,
                                                         $todaysWorkingHoursStartTime, $nextWorkingHoursStartTime)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO employee_list_hourly_attendance (employee_attendance_hourly_id, employee_list_daily_attendance_id,
            employee_id, attendance_hour,attendance_taken_at, is_present, is_live,is_late,is_expected,is_pending,manually_set,is_deleted,start_time,ending_time,
            date_created,date_modified,check_in_submitted,notification_sent) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $holiday = new holiday();
            $employee = new employees();
            $todayDate = getTodayDate();
            $isDeleted = 0;
            $isPresent = 0;
            $isLate = 0;
            $isPending = 1;
            $manuallySet = 0;
            $notificationSent = 0;
            $isLive = 0;
            $checkInSubmitted = 0;
            $userPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
            $userAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
            $userSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
            if ($holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $isExpected = 1;
            } else {
                $isExpected = 0;
            }

            $attendanceHourTag = $this->getAttendanceHourTagFromEmployeeDailyAttendanceId($employeeDailyAttendanceId);

            $stmt->bind_param("iiiisiiiiiiissssii", $employeeAttendanceHourlyId, $employeeDailyAttendanceId, $employeeId,
                $attendanceHourTag, $dateCreated, $isPresent, $isLive, $isLate, $isExpected, $isPending, $manuallySet, $isDeleted,
                $todaysWorkingHoursStartTime, $nextWorkingHoursStartTime, $dateCreated, $dateCreated, $checkInSubmitted, $notificationSent); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    private function getAttendanceHourTagFromEmployeeDailyAttendanceId($employeeDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfHours = $stmt->num_rows;
                $stmt->close();
                return $numberOfHours + 1;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setAttendanceTotalFromEmployeeAttendanceHourlyId($iterator, $employeeAttendanceHourlyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_attendance_hourly SET attendance_total = ?, date_modified = ? 
            WHERE employee_attendance_hourly_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $employeeAttendanceHourlyId);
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

    private function checkSchoolIdAndDateExistsInEmployeeAttendanceDaily($schoolId, $todayDate)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_attendance_daily_id FROM employee_attendance_daily 
            WHERE school_id = ? AND attendance_date = '$todayDate';");
            $stmt->bind_param("i", $schoolId);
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

    private function getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $todayDate)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_attendance_daily_id FROM employee_attendance_daily 
            WHERE school_id = ? AND attendance_date = '$todayDate';");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeAttendanceDailyId);
                $stmt->fetch();
                $stmt->close();
                return $employeeAttendanceDailyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM employee_attendance_daily WHERE employee_attendance_daily_id = ?;");
            $stmt->bind_param("i", $employeeAttendanceDailyId);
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

    public function getSchoolOverNotificationSentFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_over_notification_sent 
            FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolOverNotificationSent);
                $stmt->fetch();
                $stmt->close();
                return $schoolOverNotificationSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setSchoolOverNotificationSentFromAttendanceDailyStudentListId($schoolOverNotificationSent, $attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_daily_student_list SET school_over_notification_sent = ?, date_modified = ? 
            WHERE attendance_daily_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $schoolOverNotificationSent, $dateModified, $attendanceDailyStudentListId);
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

    private function setIsDeletedFromEmployeeAttendanceDailyId($newIsDeleted, $employeeAttendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_attendance_daily SET is_deleted = ?, date_modified = ? 
            WHERE employee_attendance_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $employeeAttendanceDailyId);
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

    private function setAttendanceTotalFromEmployeeAttendanceDailyId($iterator, $employeeAttendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_attendance_daily SET attendance_total = ?, date_modified = ? 
            WHERE employee_attendance_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $employeeAttendanceDailyId);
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

    private function studentExistsNonDeletedInAttendancePeriodStudentListFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list 
            WHERE student_id = ? AND attendance_period_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $userAccountId, $attendancePeriodId, $isDeleted);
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

    private function studentExistsNonDeletedInAttendanceDailyStudentListFromAttendanceDailyIdAndStudentId($attendanceDailyId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id FROM attendance_daily_student_list 
            WHERE student_id = ? AND attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $userAccountId, $attendanceDailyId, $isDeleted);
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

    private function getAttendanceTakenFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_taken FROM attendance_period WHERE attendance_period_id = ?;");
            $stmt->bind_param("i", $attendancePeriodId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceTaken);
                $stmt->fetch();
                $stmt->close();
                return $attendanceTaken;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfStudentExistsInAttendancePeriodStudentListFromStudentIdAndAttendancePeriodId($userAccountId, $attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list 
            WHERE student_id = ? AND attendance_period_id = ?;");
            $stmt->bind_param("ii", $userAccountId, $attendancePeriodId);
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

    private function getAttendancePeriodStudentListIdFromStudentIdAndAttendancePeriodId($userAccountId, $attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list 
            WHERE student_id = ? AND attendance_period_id = ?;");
            $stmt->bind_param("ii", $userAccountId, $attendancePeriodId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendancePeriodStudentListId);
                $stmt->fetch();
                $stmt->close();
                return $attendancePeriodStudentListId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfNonDeletedEmployeeExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($employeeId, $employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_id = ? AND employee_attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $employeeAttendanceDailyId, $isDeleted);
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

    private function getNonDeletedEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_id = ? AND employee_attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $employeeAttendanceDailyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeListDailyAttendanceId);
                $stmt->fetch();
                $stmt->close();
                return $employeeListDailyAttendanceId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id FROM attendance_daily_student_list 
            WHERE student_id = ? AND attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $userAccountId, $attendanceDailyId, $isDeleted);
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

    private function getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id FROM attendance_daily_student_list 
            WHERE student_id = ? AND attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $userAccountId, $attendanceDailyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceDailyStudentListId);
                $stmt->fetch();
                $stmt->close();
                return $attendanceDailyStudentListId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getStudentIsPresentFromAttendanceStudentDailyListId($attendanceStudentDailyListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_is_present FROM attendance_daily_student_list 
            WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceStudentDailyListId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentIsPresent);
                $stmt->fetch();
                $stmt->close();
                return $studentIsPresent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIsLateFromAttendanceStudentDailyListId($attendanceStudentDailyListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_is_late FROM attendance_daily_student_list 
            WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceStudentDailyListId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentIsLate);
                $stmt->fetch();
                $stmt->close();
                return $studentIsLate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAttendanceTakenFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_taken FROM attendance_daily WHERE attendance_daily_id = ?;");
            $stmt->bind_param("i", $attendanceDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceTaken);
                $stmt->fetch();
                $stmt->close();
                return $attendanceTaken;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAttendanceDailyIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_daily_id FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceDailyId);
                $stmt->fetch();
                $stmt->close();
                return $attendanceDailyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function schoolTimetableHasStartedManageAttendance($schoolId, $timetableId, $schoolDivId)
    {
        $subscription = new subscription();
        $division = new division();
        $teacher = new teacher();
        $classTeacher = new classTeacher();

        $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
        $autoConfirmStudentLocationAttendance = $subscription->getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId);

        if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
            /*Do nothing*/
        } else {
            if ($this->checkNonDeletedTimetableIdExistsInAttendanceDaily($timetableId)) {
                $attendanceDailyId = $this->getNonDeletedAttendanceDailyIdFromTimetableId($timetableId);
                $autoAttendance = $division->getAutoAttendanceFromSchoolDivId($schoolDivId);
                if ($division->getClassTeacherSelectedFromSchoolDivId($schoolDivId) > 0) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    if ($autoConfirmStudentLocationAttendance > 0) {
                        /*Do nothing*/
                    } else {
                        $this->notifyClassTeacherOfDailyAttendance($autoAttendance, $schoolId, $schoolDivId, $attendanceDailyId,
                            $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                    }
                }

                if ($autoAttendance > 0) {
                    $this->notifyStudentsOfCheckInForDailyAttendance($schoolId, $attendanceDailyId);
                }
            } else {
                /* Create entry in attendance_daily */
                if ($this->createAttendanceDaily($schoolId, $schoolDivId, $timetableId)) {
                    $attendanceDailyId = $this->getNonDeletedAttendanceDailyIdFromTimetableId($timetableId);
                    $autoAttendance = $division->getAutoAttendanceFromSchoolDivId($schoolDivId);

                    if ($autoAttendance > 0) {
                        $this->notifyStudentsOfCheckInForDailyAttendance($schoolId, $attendanceDailyId);
                    }

                    $defaultAttendancePresent = $division->getDefaultAttendancePresentFromSchoolDivId($schoolDivId);

                    $isDeleted = 0;
                    $queryListOfStudentsOfDivision = "select student_id from prime_students where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                    $resultListOfStudentsOfDivision = mysqli_query($this->con, $queryListOfStudentsOfDivision);
                    while ($row = mysqli_fetch_array($resultListOfStudentsOfDivision)) {
                        $studentId = $row['student_id'];
                        $this->createAttendanceDailyStudentEntry($studentId, $schoolDivId, $schoolId,
                            $attendanceDailyId, $defaultAttendancePresent);
                    }

                    if ($division->getClassTeacherSelectedFromSchoolDivId($schoolDivId) > 0) {
                        $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                        $attendanceDailyId = $this->getNonDeletedAttendanceDailyIdFromTimetableId($timetableId);

                        if ($autoConfirmStudentLocationAttendance > 0) {
                            /*Do nothing*/
                        } else {
                            $this->notifyClassTeacherOfDailyAttendance($autoAttendance, $schoolId, $schoolDivId, $attendanceDailyId,
                                $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                        }
                    }
                }
            }
        }
    }

    public function lectureHasStartedManageAttendance($schoolId, $schoolDivId, $subjectId,
                                                      $teacherId, $timetableDailyId,
                                                      $startTimeFix, $endTimeFix)
    {
        $division = new division();
        $teacher = new teacher();
        $subscription = new subscription();

        $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
        $autoConfirmStudentLocationAttendance = $subscription->getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId);

        if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $autoAttendance = $division->getAutoAttendanceFromSchoolDivId($schoolDivId);

            if ($this->checkNonDeletedTimetableDailyIdExistsInAttendancePeriod($timetableDailyId)) {
                $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);

                if ($autoAttendance > 0) {
                    $this->notifyStudentsOfCheckInForPeriodAttendance($schoolId, $attendancePeriodId,
                        $subjectId, $startTimeFix, $endTimeFix);
                }

                if ($autoConfirmStudentLocationAttendance > 0) {
                    /*Do nothing*/
                } else {
                    $this->notifyTeacherOfPeriodAttendance($autoAttendance, $schoolId, $schoolDivId, $attendancePeriodId,
                        $subjectId, $startTimeFix, $endTimeFix,
                        $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                }
            } else {
                if ($this->createAttendancePeriod($schoolId, $subjectId, $teacherId, $timetableDailyId, $schoolDivId)) {
                    $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                    $defaultAttendancePresent = $division->getDefaultAttendancePresentFromSchoolDivId($schoolDivId);
                    $isDeleted = 0;
                    $queryListOfSubjectStudents = "select student_id from subject_students where subject_id = $subjectId and (is_deleted = $isDeleted 
                        or is_deleted_by_student = $isDeleted) and school_div_id = $schoolDivId;";
                    $resultListOfSubjectStudents = mysqli_query($this->con, $queryListOfSubjectStudents);
                    while ($row = mysqli_fetch_array($resultListOfSubjectStudents)) {
                        $studentId = $row['student_id'];
                        $this->createAttendancePeriodStudentEntry($schoolId, $studentId, $schoolDivId,
                            $attendancePeriodId, $timetableDailyId, $defaultAttendancePresent);
                    }

                    if ($autoAttendance > 0) {
                        $this->notifyStudentsOfCheckInForPeriodAttendance($schoolId, $attendancePeriodId,
                            $subjectId, $startTimeFix, $endTimeFix);
                    }

                    if ($autoConfirmStudentLocationAttendance > 0) {
                        /*Do nothing*/
                    } else {
                        $this->notifyTeacherOfPeriodAttendance($autoAttendance, $schoolId, $schoolDivId, $attendancePeriodId,
                            $subjectId, $startTimeFix, $endTimeFix,
                            $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                    }
                }
            }
        } else {
            /*Do nothing*/
        }
    }

    public function lectureIsOverManageAttendance($schoolId, $schoolDivId, $subjectId,
                                                  $teacherId, $timetableDailyId,
                                                  $startTimeFix, $endTimeFix)
    {
        $division = new division();
        $teacher = new teacher();
        $subscription = new subscription();

        $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
        $autoConfirmStudentLocationAttendance = $subscription->getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId);

        if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            if ($this->checkNonDeletedTimetableDailyIdExistsInAttendancePeriod($timetableDailyId)) {
                $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);

                if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                    /*Do nothing*/
                } else {
                    if ($autoConfirmStudentLocationAttendance > 0) {
                        /*Do nothing*/
                    } else {
                        $this->notifyTeacherOfPeriodAttendancePending($schoolId, $schoolDivId, $attendancePeriodId,
                            $subjectId, $startTimeFix, $endTimeFix,
                            $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                    }
                }

            } else {
                if ($this->createAttendancePeriod($schoolId, $subjectId, $teacherId, $timetableDailyId, $schoolDivId)) {
                    $defaultAttendancePresent = $division->getDefaultAttendancePresentFromSchoolDivId($schoolDivId);
                    $attendancePeriodId = $this->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                    $isDeleted = 0;
                    $queryListOfSubjectStudents = "select student_id from subject_students where subject_id = $subjectId and (is_deleted = $isDeleted 
                        or is_deleted_by_student = $isDeleted) and school_div_id = $schoolDivId;";
                    $resultListOfSubjectStudents = mysqli_query($this->con, $queryListOfSubjectStudents);
                    while ($row = mysqli_fetch_array($resultListOfSubjectStudents)) {
                        $studentId = $row['student_id'];
                        $this->createAttendancePeriodStudentEntry($schoolId, $studentId, $schoolDivId,
                            $attendancePeriodId, $timetableDailyId, $defaultAttendancePresent);
                    }

                    if ($autoConfirmStudentLocationAttendance > 0) {
                        /*Do nothing*/
                    } else {
                        $this->notifyTeacherOfPeriodAttendancePending($schoolId, $schoolDivId, $attendancePeriodId,
                            $subjectId, $startTimeFix, $endTimeFix,
                            $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                    }
                }
            }
        } else {
            /*Do nothing*/
        }
    }

    public function takeStudentDailyAttendance($isPresent, $attendanceDailyStudentListId)
    {
        if ($this->getIsDeletedFromAttendanceDailyStudentListId($attendanceDailyStudentListId) > 0) {
            return false;
        } else {
            $attendanceDailyId = $this->getAttendanceDailyIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
            $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
            if ($attendanceTaken > 0) {
                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow->modify('- 5 mins');
                $timeRightNow = $timeRightNow->format("Y-m-d H:i:s.u");
                $timeRightNow = strtotime($timeRightNow);

                $dateModified = $this->getDateModifiedFromAttendanceDailyId($attendanceDailyId);
                $dateModified = new DateTime($dateModified);
                $dateModified = $dateModified->format("Y-m-d H:i:s.u");
                $dateModified = strtotime($dateModified);

                $currentStudentIsPresent = $this->getStudentIsPresentFromAttendanceDailyStudentListId($attendanceDailyStudentListId);

                if ($dateModified >= $timeRightNow) {
                    /*Is a correction*/

                    if ($currentStudentIsPresent == $isPresent) {
                        /*Do nothing*/
                        return true;
                    } else {
                        if ($this->setStudentIsPresentFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId)) {
                            $this->notifyStudentOfDailyAttendanceCorrection($isPresent, $attendanceDailyStudentListId);
                            $feedback = new feedback();
                            $feedback->checkFeedbackListFromAttendanceDailyId($attendanceDailyId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    /*Is late*/
                    if ($currentStudentIsPresent == $isPresent) {
                        /*Do nothing*/
                        return true;
                    } else {
                        if ($isPresent > 0) {
                            /*Is late*/
                            if ($this->setStudentIsPresentFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId)) {
                                $this->setStudentIsLateFromFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId);
                                $this->notifyStudentOfDailyAttendanceMarkedAsLate($attendanceDailyStudentListId);
                                $feedback = new feedback();
                                $feedback->checkFeedbackListFromAttendanceDailyId($attendanceDailyId);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            if ($this->setStudentIsPresentFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId)) {
                                $this->notifyStudentOfDailyAttendanceCorrection($isPresent, $attendanceDailyStudentListId);
                                $feedback = new feedback();
                                $feedback->checkFeedbackListFromAttendanceDailyId($attendanceDailyId);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    }
                }

            } else {
                if ($this->setStudentIsPresentFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId)) {
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    public function takeStudentPeriodAttendance($isPresent, $attendancePeriodStudentListId)
    {
        if ($this->getIsDeletedFromAttendancePeriodStudentListId($attendancePeriodStudentListId) > 0) {
            return false;
        } else {
            $attendancePeriodId = $this->getAttendancePeriodIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
            $attendanceTaken = $this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);
            if ($attendanceTaken > 0) {
                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow->modify('- 5 mins');
                $timeRightNow = $timeRightNow->format("Y-m-d H:i:s.u");
                $timeRightNow = strtotime($timeRightNow);

                $dateModified = $this->getDateModifiedFromAttendancePeriodId($attendancePeriodId);
                $dateModified = new DateTime($dateModified);
                $dateModified = $dateModified->format("Y-m-d H:i:s.u");
                $dateModified = strtotime($dateModified);

                $currentStudentIsPresent = $this->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);

                if ($dateModified >= $timeRightNow) {
                    /*Is a correction*/

                    if ($currentStudentIsPresent == $isPresent) {
                        /*Do nothing*/
                        return true;
                    } else {
                        if ($this->setStudentIsPresentFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId)) {
                            $this->notifyStudentOfPeriodAttendanceCorrection($isPresent, $attendancePeriodStudentListId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    /*Is late*/
                    if ($currentStudentIsPresent == $isPresent) {
                        /*Do nothing*/
                        return true;
                    } else {
                        $attendance = new attendance();
                        $student = new student();
                        $feedback = new feedback();
                        $division = new division();

                        if ($isPresent > 0) {
                            /*Is late*/
                            if ($attendance->setStudentIsPresentFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId)) {
                                $attendance->setStudentIsLateFromFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId);
                                $attendance->notifyStudentOfPeriodAttendanceMarkedAsLate($attendancePeriodStudentListId);

                                $studentId = $attendance->getStudentIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

                                if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                                    $feedback->checkFeedbackListFromAttendancePeriodId($attendancePeriodId);
                                }
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            if ($attendance->setStudentIsPresentFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId)) {
                                $attendance->notifyStudentOfPeriodAttendanceCorrection($isPresent, $attendancePeriodStudentListId);

                                $studentId = $attendance->getStudentIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

                                if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                                    $feedback->checkFeedbackListFromAttendancePeriodId($attendancePeriodId);
                                }
                                return true;
                            } else {
                                return false;
                            }
                        }
                    }
                }

            } else {
                if ($this->setStudentIsPresentFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId)) {
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    public function userCompleteStudentDailyAttendance($attendanceDailyId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getIsDeletedFromAttendanceDailyId($attendanceDailyId) > 0) {
            return false;
        } else {
            $currentAttendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

            $stmt = $this->con->prepare("UPDATE attendance_daily SET attendance_total = ?, attendance_present = ?, attendance_absent = ?, 
                attendance_taken = ?, date_modified = ?,attendance_notification_sent = ?, attendance_taken_by_user_prime_id = ?,
                attendance_taken_by_user_account_id = ?, attendance_taken_by_user_sub_account_type = ?
                WHERE attendance_daily.attendance_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendanceDailyId($attendanceDailyId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromAttendanceDailyId($attendanceDailyId);
            $attendanceAbsent = $this->getCalculatedAttendanceAbsentFromAttendanceDailyId($attendanceDailyId);
            $attendanceTaken = 1;
            $attendanceNotificationSent = 1;

            $stmt->bind_param("iiiisiiisi", $attendanceTotal, $attendancePresent, $attendanceAbsent,
                $attendanceTaken, $dateModified, $attendanceNotificationSent, $userPrimeId, $userAccountId,
                $userSubAccountType, $attendanceDailyId);

            if ($stmt->execute()) {
                $stmt->close();
                $feedback = new feedback();
                if ($currentAttendanceTaken == $attendanceTaken) {
                    $feedback->checkFeedbackListFromAttendanceDailyId($attendanceDailyId);
                } else {
                    $division = new division();
                    $schoolDivId = $this->getSchoolDivIdFromAttendanceDailyId($attendanceDailyId);
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        /*Do nothing*/
                        $this->notifyHasLectureAttendanceStudentsOfDailyAttendanceFromAttendanceDailyId($attendanceDailyId, true);
                    } else {
                        $feedback->generateFeedbackListFromAttendanceDailyId($attendanceDailyId);
                        $this->notifyStudentsOfDailyAttendanceFromAttendanceDailyId($attendanceDailyId, true);
                    }
                    $this->setBreakAttendanceOfStudentsFromAttendanceDailyId($attendanceDailyId);
                }

                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function completeStudentDailyAttendance($attendanceDailyId)
    {
        if ($this->getIsDeletedFromAttendanceDailyId($attendanceDailyId) > 0) {
            return false;
        } else {
            $currentAttendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

            $stmt = $this->con->prepare("UPDATE attendance_daily SET attendance_total = ?, attendance_present = ?, attendance_absent = ?, 
                attendance_taken = ?, date_modified = ?,attendance_notification_sent = ? WHERE attendance_daily.attendance_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendanceDailyId($attendanceDailyId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromAttendanceDailyId($attendanceDailyId);
            $attendanceAbsent = $this->getCalculatedAttendanceAbsentFromAttendanceDailyId($attendanceDailyId);
            $attendanceTaken = 1;
            $attendanceNotificationSent = 1;

            $stmt->bind_param("iiiisii", $attendanceTotal, $attendancePresent, $attendanceAbsent,
                $attendanceTaken, $dateModified, $attendanceNotificationSent, $attendanceDailyId);

            if ($stmt->execute()) {
                $stmt->close();
                $feedback = new feedback();
                if ($currentAttendanceTaken == $attendanceTaken) {
                    $feedback->checkFeedbackListFromAttendanceDailyId($attendanceDailyId);
                } else {
                    $division = new division();
                    $schoolDivId = $this->getSchoolDivIdFromAttendanceDailyId($attendanceDailyId);
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        /*Do nothing*/
                        $this->notifyHasLectureAttendanceStudentsOfDailyAttendanceFromAttendanceDailyId($attendanceDailyId, true);
                    } else {
                        $feedback->generateFeedbackListFromAttendanceDailyId($attendanceDailyId);
                        $this->notifyStudentsOfDailyAttendanceFromAttendanceDailyId($attendanceDailyId, true);
                    }
                    $this->setBreakAttendanceOfStudentsFromAttendanceDailyId($attendanceDailyId);
                }
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function userCompleteStudentPeriodAttendance($schoolId, $attendancePeriodId, $userPrimeId,
                                                        $userAccountId, $userSubAccountType)
    {
        if ($this->getIsDeletedFromAttendancePeriodId($attendancePeriodId) > 0) {
            return false;
        } else {
            $currentAttendanceTaken = $this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);
            $stmt = $this->con->prepare("UPDATE attendance_period SET attendance_total = ?, attendance_present = ?, attendance_absent = ?, 
                attendance_taken = ?, date_modified = ?,attendance_notification_sent = ? ,attendance_taken_by_user_prime_id = ?,
                attendance_taken_by_user_account_id = ?, attendance_taken_by_user_sub_account_type = ?
                WHERE attendance_period.attendance_period_id = ?;");
            $dateModified = getServerTimeComplete();
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
            $attendanceAbsent = $this->getCalculatedAttendanceAbsentFromAttendancePeriodId($attendancePeriodId);
            $attendanceTaken = 1;
            $attendanceNotificationSent = 1;

            $stmt->bind_param("iiiisiiisi", $attendanceTotal, $attendancePresent, $attendanceAbsent,
                $attendanceTaken, $dateModified, $attendanceNotificationSent, $userPrimeId,
                $userAccountId, $userSubAccountType, $attendancePeriodId);

            if ($stmt->execute()) {
                $stmt->close();
                $feedback = new feedback();
                $timetable = new timetable();
                $division = new division();
                $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                if ($attendanceTaken == $currentAttendanceTaken) {
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        $feedback->checkFeedbackListFromAttendancePeriodId($attendancePeriodId);
                    } else {
                        /*Do nothing*/
                    }
                } else {
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        $feedback->generateFeedbackListFromAttendancePeriodId($attendancePeriodId);
                        $this->notifyStudentsOfPeriodAttendanceFromAttendancePeriodId($schoolId, $attendancePeriodId, true);
                    } else {
                        /*Do nothing*/
                    }
                }
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function completeStudentPeriodAttendance($schoolId, $attendancePeriodId)
    {
        if ($this->getIsDeletedFromAttendancePeriodId($attendancePeriodId) > 0) {
            return false;
        } else {
            $currentAttendanceTaken = $this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);
            $stmt = $this->con->prepare("UPDATE attendance_period SET attendance_total = ?, attendance_present = ?, attendance_absent = ?, 
                attendance_taken = ?, date_modified = ?,attendance_notification_sent = ? WHERE attendance_period.attendance_period_id = ?;");
            $dateModified = getServerTimeComplete();
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
            $attendanceAbsent = $this->getCalculatedAttendanceAbsentFromAttendancePeriodId($attendancePeriodId);
            $attendanceTaken = 1;
            $attendanceNotificationSent = 1;

            $stmt->bind_param("iiiisii", $attendanceTotal, $attendancePresent, $attendanceAbsent,
                $attendanceTaken, $dateModified, $attendanceNotificationSent, $attendancePeriodId);

            if ($stmt->execute()) {
                $stmt->close();
                $feedback = new feedback();
                $timetable = new timetable();
                $division = new division();
                $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                if ($attendanceTaken == $currentAttendanceTaken) {
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        $feedback->checkFeedbackListFromAttendancePeriodId($attendancePeriodId);
                    } else {
                        /*Do nothing*/
                    }
                } else {
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        $feedback->generateFeedbackListFromAttendancePeriodId($attendancePeriodId);
                        $this->notifyStudentsOfPeriodAttendanceFromAttendancePeriodId($schoolId, $attendancePeriodId, true);
                    } else {
                        /*Do nothing*/
                    }
                }
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function takeEmployeeDailyAttendance($manuallySet, $isPresent, $employeeListDailyAttendanceId)
    {
        if ($this->getIsDeletedFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId) > 0) {
            return false;
        } else {
            if ($this->setManuallySetFromEmployeeListDailyAttendanceId($manuallySet, $employeeListDailyAttendanceId)) {
                $attendanceTakenAt = getServerTimeComplete();
                $this->setAttendanceTakenAtFromEmployeeListDailyAttendanceId($attendanceTakenAt, $employeeListDailyAttendanceId);

                $notificationSent = $this->getNotificationSentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                $isPending = 0;
                $this->setIsPendingFromEmployeeListDailyAttendanceId($isPending, $employeeListDailyAttendanceId);
                if ($notificationSent > 0) {
                    $timeRightNow = getServerTimeComplete();
                    $timeRightNow = new DateTime($timeRightNow);
                    $timeRightNow->modify('- 5 mins'); /*Anything less than 5 mins is late*/
                    $timeRightNow = $timeRightNow->format("Y-m-d H:i:s.u");
                    $timeRightNow = strtotime($timeRightNow);

                    $dateModified = $this->getDateModifiedFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                    $dateModified = new DateTime($dateModified);
                    $dateModified = $dateModified->format("Y-m-d H:i:s.u");
                    $dateModified = strtotime($dateModified);

                    $currentEmployeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);

                    if ($dateModified >= $timeRightNow) {
                        /*Is a correction*/

                        if ($currentEmployeeIsPresent == $isPresent) {
                            /*Do nothing*/
                            return true;
                        } else {
                            if ($this->setIsPresentFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)) {
                                $this->notifyEmployeeOfDailyAttendanceCorrection($isPresent, $employeeListDailyAttendanceId);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        /*Is late*/
                        if ($currentEmployeeIsPresent == $isPresent) {
                            /*Do nothing*/
                            return true;
                        } else {
                            if ($isPresent > 0) {
                                /*Is late*/
                                if ($this->setIsPresentFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)) {
                                    $this->setIsLateFromFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId);
                                    $this->notifyEmployeeOfDailyAttendanceMarkedAsLate($employeeListDailyAttendanceId);
                                    return true;
                                } else {
                                    return false;
                                }
                            } else {
                                if ($this->setIsPresentFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)) {
                                    $this->notifyEmployeeOfDailyAttendanceCorrection($isPresent, $employeeListDailyAttendanceId);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        }
                    }

                } else {
                    if ($this->setIsPresentFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }
    }

    public function takeEmployeeHourlyAttendance($manuallySet, $isPresent, $employeeListHourlyAttendanceId)
    {
        if ($this->getIsDeletedFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId) > 0) {
            return false;
        } else {
            if ($this->setManuallySetFromEmployeeListHourlyAttendanceId($manuallySet, $employeeListHourlyAttendanceId)) {
                $attendanceTakenAt = getServerTimeComplete();
                $this->setAttendanceTakenAtFromEmployeeListHourlyAttendanceId($attendanceTakenAt, $employeeListHourlyAttendanceId);

                $notificationSent = $this->getNotificationSentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
                $isPending = 0;
                $this->setIsPendingFromEmployeeListHourlyAttendanceId($isPending, $employeeListHourlyAttendanceId);
                if ($notificationSent > 0) {
                    $timeRightNow = getServerTimeComplete();
                    $timeRightNow = new DateTime($timeRightNow);
                    $timeRightNow->modify('- 45 mins');
                    $timeRightNow = $timeRightNow->format("Y-m-d H:i:s.u");
                    $timeRightNow = strtotime($timeRightNow);

                    $dateModified = $this->getDateModifiedFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
                    $dateModified = new DateTime($dateModified);
                    $dateModified = $dateModified->format("Y-m-d H:i:s.u");
                    $dateModified = strtotime($dateModified);

                    $currentIsPresent = $this->getIsPresentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);

                    if ($dateModified >= $timeRightNow) {
                        /*Is a correction*/

                        if ($currentIsPresent == $isPresent) {
                            /*Do nothing*/
                            return true;
                        } else {
                            if ($this->setIsPresentFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)) {
                                $this->notifyEmployeeOfHourlyAttendanceCorrection($isPresent, $employeeListHourlyAttendanceId);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        /*Is late*/
                        if ($currentIsPresent == $isPresent) {
                            /*Do nothing*/
                            return true;
                        } else {
                            if ($isPresent > 0) {
                                /*Is late*/
                                if ($this->setIsPresentFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)) {
                                    $this->setIsLateFromFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId);
                                    $this->notifyEmployeeOfHourlyAttendanceMarkedAsLate($employeeListHourlyAttendanceId);
                                    return true;
                                } else {
                                    return false;
                                }
                            } else {
                                if ($this->setIsPresentFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)) {
                                    $this->notifyEmployeeOfHourlyAttendanceCorrection($isPresent, $employeeListHourlyAttendanceId);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    if ($this->setIsPresentFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }
    }

    public function completeEmployeeDailyAttendance($schoolId, $employeeAttendanceDailyId)
    {
        if ($this->getIsDeletedFromEmployeeAttendanceDailyId($employeeAttendanceDailyId) > 0) {
            return false;
        } else {
            $stmt = $this->con->prepare("UPDATE employee_attendance_daily SET attendance_total = ?, attendance_present = ?, attendance_absent = ?, 
                attendance_taken = ?, date_modified = ? WHERE employee_attendance_daily.employee_attendance_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
            $attendanceAbsent = $this->getCalculatedAttendanceAbsentFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
            $attendanceTaken = 1;

            $stmt->bind_param("iiiisi", $attendanceTotal, $attendancePresent, $attendanceAbsent,
                $attendanceTaken, $dateModified, $employeeAttendanceDailyId);

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyNonPendingEmployeesOfDailyAttendanceFromEmployeeAttendanceDailyId($schoolId, $employeeAttendanceDailyId);
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function completeEmployeeHourlyAttendance($schoolId, $employeeAttendanceHourlyId)
    {
        if ($this->getIsDeletedFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId) > 0) {
            return false;
        } else {
            $stmt = $this->con->prepare("UPDATE employee_attendance_hourly SET attendance_total = ?, attendance_present = ?, attendance_absent = ?, 
                attendance_taken = ?, date_modified = ? WHERE employee_attendance_hourly.employee_attendance_hourly_id = ?;");
            $dateModified = getServerTimeComplete();
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
            $attendanceAbsent = $this->getCalculatedAttendanceAbsentFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
            $attendanceTaken = 1;

            $stmt->bind_param("iiiisi", $attendanceTotal, $attendancePresent, $attendanceAbsent,
                $attendanceTaken, $dateModified, $employeeAttendanceHourlyId);

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifyNonPendingEmployeesOfHourlyAttendanceFromEmployeeAttendanceHourlyId($schoolId, $employeeAttendanceHourlyId);
                return true;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    public function verifyCheckInActive($schoolId, $userPrimeId,
                                        $userAccountId, $userSubAccountType)
    {
        $subscription = new subscription();
        $user = new user();
        $student = new student();
        $division = new division();
        $timetable = new timetable();
        $holiday = new holiday();
        $employees = new employees();
        $date = getTodayDate();
        $result = array(
            'is_active' => false,
            'check_in_type' => "",
            'check_in_id' => 0,
            'message' => "No check in required");

        $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
        if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
            switch ($user->getUserAccountTypeFromUserSubAccountType($userSubAccountType)) {
                case "student": {
                    $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
                    $autoAttendance = $division->getAutoAttendanceFromSchoolDivId($schoolDivId);
                    $hasLectureAttendance = $division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId);

                    if ($autoAttendance > 0) {
                        $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $date);
                        $attendanceDailyId = $this->getAttendanceDailyIdFromTimetableId($timetableId);
                        $attendanceTaken = $this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                        if ($timetable->getIsHolidayFromTimetableId($timetableId) > 0) {
                            $result = array(
                                'is_active' => false,
                                'check_in_type' => "",
                                'check_in_id' => 0,
                                'message' => "No check in required");
                        } else {
                            if ($attendanceTaken > 0) {
                                $result = array(
                                    'is_active' => false,
                                    'check_in_type' => "",
                                    'check_in_id' => 0,
                                    'message' => "No check in required");
                            } else {
                                $attendanceDailyStudentListId = $this->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($userAccountId, $attendanceDailyId);
                                $studentIsPresent = $this->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                                if ($studentIsPresent > 0) {
                                    if ($hasLectureAttendance > 0) {
                                        if ($timetable->checkIfLectureIsInProcessFromTimetableId($timetableId)) {
                                            $timetableDailyId = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableId);
                                            $attendancePeriodId = $this->getNonDeletedAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                                            if ($this->studentExistsNonDeletedInAttendancePeriodStudentListFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId)) {
                                                $attendancePeriodStudentListId = $this->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $userAccountId);
                                                if ($this->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId) > 0) {
                                                    $result = array(
                                                        'is_active' => false,
                                                        'check_in_type' => "",
                                                        'check_in_id' => 0,
                                                        'message' => "No check in required");
                                                } else {
                                                    if ($this->getCheckInSubmittedFromAttendancePeriodStudentListId($attendancePeriodStudentListId) > 0) {
                                                        $result = array(
                                                            'is_active' => true,
                                                            'check_in_type' => "student_period_attendance",
                                                            'check_in_id' => $attendancePeriodStudentListId,
                                                            'message' => "Check in for lecture attendance was found outside classroom/campus. Click to resubmit if this is wrong");
                                                    } else {
                                                        $result = array(
                                                            'is_active' => true,
                                                            'check_in_type' => "student_period_attendance",
                                                            'check_in_id' => $attendancePeriodStudentListId,
                                                            'message' => "Check in required for lecture attendance");
                                                    }
                                                }
                                            } else {
                                                $result = array(
                                                    'is_active' => false,
                                                    'check_in_type' => "",
                                                    'check_in_id' => 0,
                                                    'message' => "No check in required");
                                            }
                                        } else {
                                            $result = array(
                                                'is_active' => false,
                                                'check_in_type' => "",
                                                'check_in_id' => 0,
                                                'message' => "No check in required");
                                        }
                                    } else {
                                        $result = array(
                                            'is_active' => false,
                                            'check_in_type' => "",
                                            'check_in_id' => 0,
                                            'message' => "No check in required");
                                    }
                                } else {
                                    if ($this->getCheckInSubmittedFromAttendanceDailyStudentListId($attendanceDailyStudentListId) > 0) {
                                        $result = array(
                                            'is_active' => true,
                                            'check_in_type' => "student_daily_attendance",
                                            'check_in_id' => $attendanceDailyStudentListId,
                                            'message' => "Check in for daily attendance was found outside campus. Click to resubmit if this is wrong");
                                    } else {
                                        $result = array(
                                            'is_active' => true,
                                            'check_in_type' => "student_daily_attendance",
                                            'check_in_id' => $attendanceDailyStudentListId,
                                            'message' => "Check in required for daily attendance");
                                    }
                                }
                            }
                        }
                    } else {
                        $result = array(
                            'is_active' => false,
                            'check_in_type' => "",
                            'check_in_id' => 0,
                            'message' => "No check in required");
                    }
                }
                    break;

                case "teacher":
                case "staff":
                case "principal": {
                    if ($holiday->getUserHasHolidayFromDate($date, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $result = array(
                            'is_active' => false,
                            'check_in_type' => "",
                            'check_in_id' => 0,
                            'message' => "No check in required");
                    } else {
                        $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
                        if ($employees->getEnableAutoAttendanceFromEmployeeId($employeeId) > 0) {
                            if ($this->checkIfNonDeletedIsLiveEmployeeListDailyAttendanceIdExistsFromEmployeeId($employeeId)) {
                                $employeeListDailyAttendanceId = $this->getNonDeletedIsLiveEmployeeListDailyAttendanceIdFromFromEmployeeId($employeeId);
                                if ($this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId) > 0) {
                                    /*Check hourly*/
                                    if ($employees->getHasHourlyAttendanceFromEmployeeId($employeeId) > 0) {
                                        if ($this->checkIfNonDeletedIsLiveEmployeeListHourlyAttendanceIdExistsFromEmployeeId($employeeId)) {
                                            $employeeListHourlyAttendanceId = $this->getNonDeletedIsLiveEmployeeListHourlyAttendanceIdFromEmployeeId($employeeId);
                                            if ($this->getIsPresentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId) > 0) {
                                                $result = array(
                                                    'is_active' => false,
                                                    'check_in_type' => "",
                                                    'check_in_id' => 0,
                                                    'message' => "No check in required");
                                            } else {
                                                if ($this->getManuallySetFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId) > 0) {
                                                    $result = array(
                                                        'is_active' => false,
                                                        'check_in_type' => "",
                                                        'check_in_id' => 0,
                                                        'message' => "No check in required. Attendance was set manually. Contact authorities if there are any corrections");
                                                } else {
                                                    if ($this->getCheckInSubmittedFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId) > 0) {
                                                        $result = array(
                                                            'is_active' => true,
                                                            'check_in_type' => "employee_hourly_attendance",
                                                            'check_in_id' => $employeeListHourlyAttendanceId,
                                                            'message' => "Check in for hourly attendance was found outside campus. Click to resubmit if this is wrong");
                                                    } else {
                                                        $result = array(
                                                            'is_active' => true,
                                                            'check_in_type' => "employee_hourly_attendance",
                                                            'check_in_id' => $employeeListHourlyAttendanceId,
                                                            'message' => "Check in for hourly attendance.");
                                                    }
                                                }
                                            }
                                        } else {
                                            $result = array(
                                                'is_active' => false,
                                                'check_in_type' => "",
                                                'check_in_id' => 0,
                                                'message' => "No check in required");
                                        }
                                    } else {
                                        $result = array(
                                            'is_active' => false,
                                            'check_in_type' => "",
                                            'check_in_id' => 0,
                                            'message' => "No check in required");
                                    }
                                } else {
                                    if ($this->getManuallySetFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId) > 0) {
                                        $result = array(
                                            'is_active' => false,
                                            'check_in_type' => "",
                                            'check_in_id' => 0,
                                            'message' => "No check in required. Attendance was set manually. Contact authorities if there are any corrections");
                                    } else {
                                        if ($this->getCheckInSubmittedFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId) > 0) {
                                            $result = array(
                                                'is_active' => true,
                                                'check_in_type' => "employee_daily_attendance",
                                                'check_in_id' => $employeeListDailyAttendanceId,
                                                'message' => "Check in for daily attendance was found outside campus. Click to resubmit if this is wrong");
                                        } else {
                                            $result = array(
                                                'is_active' => true,
                                                'check_in_type' => "employee_daily_attendance",
                                                'check_in_id' => $employeeListDailyAttendanceId,
                                                'message' => "Check in required for daily attendance");
                                        }
                                    }
                                }
                            } else {
                                $result = array(
                                    'is_active' => false,
                                    'check_in_type' => "",
                                    'check_in_id' => 0,
                                    'message' => "No check in required");
                            }
                        } else {
                            $result = array(
                                'is_active' => false,
                                'check_in_type' => "",
                                'check_in_id' => 0,
                                'message' => "No check in required");
                        }
                    }
                }
                    break;
            }
        }

        return $result;
    }

    public function submitCheckIn($schoolId, $checkInType, $checkInId,
                                  $userLat, $userLong, $userPrimeId,
                                  $userAccountId, $userSubAccountType)
    {
        $attendance = new attendance();
        $school = new school();
        $general = new general();
        $timetable = new timetable();
        $classRoom = new classroom();

        $resultVerifyCheckIn = $attendance->verifyCheckInActive($schoolId, $userPrimeId,
            $userAccountId, $userSubAccountType);
        $verifyCheckIsActive = $resultVerifyCheckIn['is_active'];
        $verifyCheckInType = $resultVerifyCheckIn['check_in_type'];
        $verifyCheckInId = $resultVerifyCheckIn['check_in_id'];

        if (!$verifyCheckIsActive) {
            $result = array(
                'result' => false,
                'location_result' => false,
                'location' => "Check-in expired. Contact school");
            return $result;
        } else {
            if (strcasecmp($verifyCheckInType, $checkInType) == 0) {
                if ($checkInId == $verifyCheckInId) {
                    $result = array(
                        'result' => false,
                        'location_result' => false,
                        'location' => "Location found outside campus");

                    switch ($checkInType) {
                        case "student_daily_attendance": {
                            $attendanceDailyStudentListId = $checkInId;
                            $attendanceDailyId = $this->getAttendanceDailyIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                            if ($this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId) > 0) {
                                $result = array(
                                    'result' => true,
                                    'location_result' => false,
                                    'location' => "Attendance has already been taken. Contact your teacher to make changes");
                            } else {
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
                                $point = array("x" => $userLat, "y" => $userLong);

                                $userLocationTestResult = $general->pointInPolygon($point, $polygon);

                                if ($userLocationTestResult) {
                                    $studentIsPresent = 1;
                                } else {
                                    $studentIsPresent = 0;
                                }

                                $checkInSubmitted = 1;
                                if ($this->setStudentIsPresentFromAttendanceDailyStudentListId($studentIsPresent, $attendanceDailyStudentListId)) {
                                    $this->setCheckInSubmittedFromAttendanceDailyStudentListId($checkInSubmitted, $attendanceDailyStudentListId);
                                    if ($studentIsPresent > 0) {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => true,
                                            'location' => "Location found inside campus");
                                    } else {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => false,
                                            'location' => "Location found outside campus");
                                    }
                                } else {
                                    $result = array(
                                        'result' => false,
                                        'location_result' => false,
                                        'location' => "Location found outside campus");
                                }
                            }
                        }
                            return $result;

                        case "student_period_attendance": {
                            $attendancePeriodStudentListId = $checkInId;
                            $attendancePeriodId = $this->getAttendancePeriodIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                            if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                                $result = array(
                                    'result' => true,
                                    'location_result' => false,
                                    'location' => "Attendance has already been taken. Contact your teacher to make changes");
                            } else {
                                $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
                                $classRoomLocationId = $timetable->getClassRoomLocationIdFromTimetableDailyId($timetableDailyId);

                                $latX1 = $classRoom->getX1LatFromClassRoomLocationId($classRoomLocationId);
                                $lanX1 = $classRoom->getX1LanFromClassRoomLocationId($classRoomLocationId);
                                $x1 = $latX1 . " " . $lanX1;

                                $latX2 = $classRoom->getX2LatFromClassRoomLocationId($classRoomLocationId);
                                $lanX2 = $classRoom->getX2LanFromClassRoomLocationId($classRoomLocationId);
                                $x2 = $latX2 . " " . $lanX2;

                                $latX3 = $classRoom->getX3LatFromClassRoomLocationId($classRoomLocationId);
                                $lanX3 = $classRoom->getX3LanFromClassRoomLocationId($classRoomLocationId);
                                $x3 = $latX3 . " " . $lanX3;

                                $latX4 = $classRoom->getX4LatFromClassRoomLocationId($classRoomLocationId);
                                $lanX4 = $classRoom->getX4LanFromClassRoomLocationId($classRoomLocationId);
                                $x4 = $latX4 . " " . $lanX4;

                                $polygon = array($x1, $x2, $x3, $x4);
                                $point = array("x" => $userLat, "y" => $userLong);

                                $userLocationTestResult = $general->pointInPolygon($point, $polygon);

                                if ($userLocationTestResult) {
                                    $studentIsPresent = 1;
                                } else {
                                    $studentIsPresent = 0;
                                }

                                $checkInSubmitted = 1;
                                if ($this->setStudentIsPresentFromAttendancePeriodStudentListId($studentIsPresent, $attendancePeriodStudentListId)) {
                                    $this->setCheckInSubmittedFromAttendancePeriodStudentListId($checkInSubmitted, $attendancePeriodStudentListId);
                                    if ($studentIsPresent > 0) {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => true,
                                            'location' => "Location found inside class room");
                                    } else {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => false,
                                            'location' => "Location found outside class room");
                                    }
                                } else {
                                    $result = array(
                                        'result' => false,
                                        'location_result' => false,
                                        'location' => "Location found outside class room");
                                }
                            }
                        }
                            return $result;

                        case "employee_daily_attendance": {
                            $employeeListDailyAttendanceId = $checkInId;
                            if ($this->getNotificationSentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId) > 0) {
                                $result = array(
                                    'result' => true,
                                    'location_result' => false,
                                    'location' => "Attendance has already been taken. Contact superiors to make changes");
                            } else {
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
                                $point = array("x" => $userLat, "y" => $userLong);

                                $userLocationTestResult = $general->pointInPolygon($point, $polygon);

                                if ($userLocationTestResult) {
                                    $isPresent = 1;
                                } else {
                                    $isPresent = 0;
                                }

                                $checkInSubmitted = 1;
                                if ($this->setIsPresentFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)) {
                                    $this->setCheckInSubmittedFromEmployeeListDailyAttendanceId($checkInSubmitted, $employeeListDailyAttendanceId);
                                    if ($isPresent > 0) {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => true,
                                            'location' => "Location found inside campus");
                                    } else {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => false,
                                            'location' => "Location found outside campus");
                                    }
                                } else {
                                    $result = array(
                                        'result' => false,
                                        'location_result' => false,
                                        'location' => "Location found outside campus");
                                }
                            }
                        }
                            return $result;

                        case "employee_hourly_attendance": {
                            $employeeListHourlyAttendanceId = $checkInId;
                            if ($this->getNotificationSentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId) > 0) {
                                $result = array(
                                    'result' => true,
                                    'location_result' => false,
                                    'location' => "Attendance has already been taken. Contact superiors to make changes");
                            } else {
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
                                $point = array("x" => $userLat, "y" => $userLong);

                                $userLocationTestResult = $general->pointInPolygon($point, $polygon);

                                if ($userLocationTestResult) {
                                    $isPresent = 1;
                                } else {
                                    $isPresent = 0;
                                }

                                $checkInSubmitted = 1;
                                if ($this->setIsPresentFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)) {
                                    $this->setCheckInSubmittedFromEmployeeListHourlyAttendanceId($checkInSubmitted, $employeeListHourlyAttendanceId);
                                    if ($isPresent > 0) {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => true,
                                            'location' => "Location found inside campus");
                                    } else {
                                        $result = array(
                                            'result' => true,
                                            'location_result' => false,
                                            'location' => "Location found outside campus");
                                    }
                                } else {
                                    $result = array(
                                        'result' => false,
                                        'location_result' => false,
                                        'location' => "Location found outside campus");
                                }
                            }
                        }
                            return $result;

                        default: {
                            return $result;
                        }
                    }
                } else {
                    $result = array(
                        'result' => false,
                        'location_result' => false,
                        'location' => "Check-in expired. Contact school");
                    return $result;
                }
            } else {
                $result = array(
                    'result' => false,
                    'location_result' => false,
                    'location' => "Check-in expired. Contact school");
                return $result;
            }
        }
    }

    public function testStudentAttendance()
    {
        $subscription = new subscription();
        $division = new division();
        $isDeleted = 0;
        $attendanceTaken = 0;
        $isBreak = 0;
        $timeRightNow = getServerTimeComplete();
        $timeRightNowPre5mins = new DateTime($timeRightNow);
        $timeRightNowPre5mins->modify('-5 mins');
        $timeRightNowPre5mins = $timeRightNowPre5mins->format("Y-m-d H:i:s.u");

        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $autoConfirmStudentLocationAttendance = $subscription->getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId);
                if ($autoConfirmStudentLocationAttendance > 0) {
                    $isHoliday = 0;
                    $queryListOfTimetables = "select timetable_id from timetable where school_id = $schoolId and start_time >= '$timeRightNowPre5mins' and is_holiday = $isHoliday;";
                    $resultListOfTimetables = mysqli_query($this->con, $queryListOfTimetables);
                    while ($row = mysqli_fetch_array($resultListOfTimetables)) {
                        $timetableId = $row['timetable_id'];

                        $queryListOfAttendanceDaily = "select attendance_daily_id from attendance_daily where school_id = $schoolId and timetable_id = $timetableId 
                        and is_deleted = $isDeleted and attendance_taken = $attendanceTaken;";
                        $resultListOfAttendanceDaily = mysqli_query($this->con, $queryListOfAttendanceDaily);
                        while ($row = mysqli_fetch_array($resultListOfAttendanceDaily)) {
                            $attendanceDailyId = $row['attendance_daily_id'];
                            $this->completeStudentDailyAttendance($attendanceDailyId);
                        }

                        $queryListOfTimetableDaily = "select timetable_daily_id from timetable_daily where school_id = $schoolId and timetable_id = $timetableId 
                        and is_deleted = $isDeleted and is_break = $isBreak and start_time >= '$timeRightNowPre5mins';";
                        $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                        while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                            $timetableDailyId = $row['timetable_daily_id'];

                            $queryListOfAttendancePeriod = "select attendance_period_id from attendance_period where school_id = $schoolId 
                            and timetable_daily_id = $timetableDailyId and is_deleted = $isDeleted and attendance_taken = $attendanceTaken;";
                            $resultListOfAttendancePeriod = mysqli_query($this->con, $queryListOfAttendancePeriod);
                            while ($row = mysqli_fetch_array($resultListOfAttendancePeriod)) {
                                $attendancePeriodId = $row['attendance_period_id'];
                                $this->completeStudentPeriodAttendance($schoolId, $attendancePeriodId);
                            }
                        }
                    }
                }

                $isHoliday = 0;
                $queryListOfTimetables = "select timetable_id, school_div_id from timetable where school_id = $schoolId 
                and start_time >= '$timeRightNowPre5mins' and is_holiday = $isHoliday;";
                $resultListOfTimetables = mysqli_query($this->con, $queryListOfTimetables);
                while ($row = mysqli_fetch_array($resultListOfTimetables)) {
                    $timetableId = $row['timetable_id'];
                    $schoolDivId = $row['school_div_id'];
                    if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId) > 0) {
                        /*Do nothing*/
                    } else {
                        $queryListOfAttendanceDaily = "select attendance_daily_id from attendance_daily where school_id = $schoolId and timetable_id = $timetableId 
                        and is_deleted = $isDeleted and attendance_taken = $attendanceTaken;";
                        $resultListOfAttendanceDaily = mysqli_query($this->con, $queryListOfAttendanceDaily);
                        while ($row = mysqli_fetch_array($resultListOfAttendanceDaily)) {
                            $attendanceDailyId = $row['attendance_daily_id'];
                            if ($this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId) > 0) {
                                $queryListOfTimetableDaily = "select timetable_daily_id from timetable_daily where school_id = $schoolId and timetable_id = $timetableId 
                                and is_deleted = $isDeleted and is_break = $isBreak and start_time >= '$timeRightNowPre5mins';";
                                $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                                while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                                    $timetableDailyId = $row['timetable_daily_id'];

                                    $queryListOfAttendancePeriod = "select attendance_period_id from attendance_period where school_id = $schoolId 
                                    and timetable_daily_id = $timetableDailyId and is_deleted = $isDeleted and attendance_taken = $attendanceTaken;";
                                    $resultListOfAttendancePeriod = mysqli_query($this->con, $queryListOfAttendancePeriod);
                                    while ($row = mysqli_fetch_array($resultListOfAttendancePeriod)) {
                                        $attendancePeriodId = $row['attendance_period_id'];
                                        $this->completeStudentPeriodAttendance($schoolId, $attendancePeriodId);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public function testEmployeeDailyAndHourlyAttendanceAreLive()
    {
        $subscription = new subscription();
        $employees = new employees();
        $isDeleted = 0;
        $manuallySet = 0;

        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        $timeRightNowPre5mins = getServerTimeComplete();
        $timeRightNowPre5mins = new DateTime($timeRightNowPre5mins);
        $timeRightNowPre5mins->modify('-5 mins');
        $timeRightNowPre5mins = $timeRightNowPre5mins->format("Y-m-d H:i:s.u");
        $timeRightNowPre5mins = strtotime($timeRightNowPre5mins);

        $timeRightNow = getServerTimeComplete();
        $timeRightNow = strtotime($timeRightNow);

        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $autoConfirmEmployeeLocationAttendance = $subscription->getAutoConfirmEmployeeLocationAttendanceFromSubscriptionClientId($subscriptionClientId);

                $queryListOfEmployeeAttendance = "select employee_attendance_daily_id from employee_attendance_daily where school_id = $schoolId
                and is_deleted = $isDeleted and attendance_date = '$todayDate';";
                $resultListOfEmployeeAttendance = mysqli_query($this->con, $queryListOfEmployeeAttendance);
                while ($row = mysqli_fetch_array($resultListOfEmployeeAttendance)) {
                    $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];

                    $queryListOfEmployeeListDailyAttendance = "select employee_list_daily_attendance_id, employee_id, 
                    is_live, is_pending, notification_sent ,shift_over_notification_sent from employee_list_daily_attendance 
                    where is_deleted = $isDeleted and employee_attendance_daily_id = $employeeAttendanceDailyId 
                    and manually_set = $manuallySet;";
                    $resultListOfEmployeeListDailyAttendance = mysqli_query($this->con, $queryListOfEmployeeListDailyAttendance);
                    while ($row = mysqli_fetch_array($resultListOfEmployeeListDailyAttendance)) {
                        $employeeListDailyAttendanceId = $row['employee_list_daily_attendance_id'];
                        $employeeId = $row['employee_id'];
                        $isLive = $row['is_live'];
                        $isPending = $row['is_pending'];
                        $notificationSent = $row['notification_sent'];
                        $shiftOverNotificationSent = $row['shift_over_notification_sent'];

                        $startTime = $employees->getShiftStartTimeFromEmployeeId($employeeId);
                        $modStartTime = $todayDate . " " . $startTime;
                        $modStartTime = strtotime($modStartTime);

                        $endTime = $employees->getShiftEndTimeFromEmployeeId($employeeId);
                        $modEndTime = $todayDate . " " . $endTime;
                        $modEndTime = strtotime($modEndTime);

                        if ($isLive == 0 && $isPending == 1) {
                            if ($modStartTime <= $timeRightNow && $modEndTime >= $timeRightNow) {
                                $newIsPending = 0;
                                $newIsLive = 1;
                                if ($this->setIsLiveFromEmployeeListDailyAttendanceId($newIsLive, $employeeListDailyAttendanceId)) {
                                    $this->setIsPendingFromEmployeeListDailyAttendanceId($newIsPending, $employeeListDailyAttendanceId);
                                    if ($employees->getEnableAutoAttendanceFromEmployeeId($employeeId) > 0) {
                                        $this->notifyEmployeeOfCheckInRequiredIn5minutesForDailyAttendance($employeeListDailyAttendanceId, $employeeId, $schoolId);
                                    }
                                }
                            }
                        }

                        if ($isLive == 1 && $isPending == 0) {
                            if ($notificationSent > 0) {
                                /*Do nothing*/
                            } else {
                                if ($modStartTime <= $timeRightNowPre5mins) {
                                    if ($autoConfirmEmployeeLocationAttendance > 0) {
                                        $isPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                                        $manuallySet = 0;
                                        $this->takeEmployeeDailyAttendance($manuallySet, $isPresent, $employeeListDailyAttendanceId);
                                        $this->completeEmployeeDailyAttendance($schoolId, $employeeAttendanceDailyId);
                                    }
                                }
                            }

                            if ($timeRightNow >= $modEndTime) {
                                $newIsLive = 0;
                                if ($this->setIsLiveFromEmployeeListDailyAttendanceId($newIsLive, $employeeListDailyAttendanceId)) {
                                    if ($shiftOverNotificationSent == 0) {
                                        if ($this->setShiftOverNotificationSentFromEmployeeListDailyAttendanceId(1, $employeeListDailyAttendanceId)) {
                                            $this->notifyEmployeeOfShiftOver($employeeId, $schoolId);
                                        }
                                    }
                                }
                            }
                        }

                        $queryListOfEmployeeHourlyAttendance = "select employee_list_hourly_attendance_id, employee_attendance_hourly_id, employee_id,
                        is_live, is_pending, notification_sent from employee_list_hourly_attendance 
                        where employee_list_daily_attendance_id = $employeeListDailyAttendanceId 
                        and is_deleted = $isDeleted and manually_set = $manuallySet;";
                        $resultListOfEmployeeHourlyAttendance = mysqli_query($this->con, $queryListOfEmployeeHourlyAttendance);
                        while ($row = mysqli_fetch_array($resultListOfEmployeeHourlyAttendance)) {
                            $employeeListHourlyAttendanceId = $row['employee_list_hourly_attendance_id'];
                            $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                            $employeeId = $row['employee_id'];
                            $isLive = $row['is_live'];
                            $isPending = $row['is_pending'];
                            $notificationSent = $row['notification_sent'];

                            $startTime = $employees->getShiftStartTimeFromEmployeeId($employeeId);
                            $modStartTime = $todayDate . " " . $startTime;
                            $modStartTime = strtotime($modStartTime);

                            $endTime = $employees->getShiftEndTimeFromEmployeeId($employeeId);
                            $modEndTime = $todayDate . " " . $endTime;
                            $modEndTime = strtotime($modEndTime);

                            if ($isLive == 0 && $isPending == 1) {
                                if ($modStartTime <= $timeRightNow && $modEndTime >= $timeRightNow) {
                                    $newIsPending = 0;
                                    $newIsLive = 1;
                                    if ($this->setIsLiveFromEmployeeListHourlyAttendanceId($newIsLive, $employeeListHourlyAttendanceId)) {
                                        $this->setIsPendingFromEmployeeListHourlyAttendanceId($newIsPending, $employeeListHourlyAttendanceId);
                                        if ($employees->getEnableAutoAttendanceFromEmployeeId($employeeId) > 0) {
                                            $this->notifyEmployeeOfCheckInRequiredIn35minutesForHourlyAttendance($employeeListHourlyAttendanceId,
                                                $employeeId, $schoolId);
                                        }
                                    }
                                }
                            }

                            if ($isLive == 1 && $isPending == 0) {
                                if ($notificationSent > 0) {
                                    /*Do nothing*/
                                } else {
                                    if ($modStartTime <= $timeRightNowPre5mins) {
                                        if ($autoConfirmEmployeeLocationAttendance > 0) {
                                            $isPresent = $this->getIsPresentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
                                            $manuallySet = 0;
                                            $this->takeEmployeeHourlyAttendance($manuallySet, $isPresent, $employeeListHourlyAttendanceId);
                                            $this->completeEmployeeHourlyAttendance($schoolId, $employeeAttendanceHourlyId);
                                        }
                                    }
                                }

                                if ($timeRightNow >= $modEndTime) {
                                    $newIsLive = 0;
                                    $this->setIsLiveFromEmployeeListHourlyAttendanceId($newIsLive, $employeeListHourlyAttendanceId);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public function vsDivisionAttendance($userAccountId)
    {
        $student = new student();
        $division = new division();
        $divisionAttendance = 0.0;
        $isDeleted = 0;

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
        if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId)) {
            $iterator = 0;
            $studentAttendanceTotal = 0;
            $queryListOfAttendancePeriodStudentList = "select attendance_period_id, student_is_present from attendance_period_student_list 
            where student_id = $userAccountId and school_div_id = $schoolDivId and is_deleted = $isDeleted;";
            $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $studentIsPresent = $row['student_is_present'];
                if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                    $iterator++;
                    if ($studentIsPresent > 0) {
                        $studentAttendanceTotal++;
                    }
                    $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
                    $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
                    $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                    if ($divisionAttendance == 0.0) {
                        $divisionAttendance = $attendanceRatio;
                    } else {
                        $divisionAttendance = $attendanceRatio + $divisionAttendance;
                        $divisionAttendance = round($divisionAttendance / 2, 2);
                    }
                }
            }
            $userAttendance = round($studentAttendanceTotal / $iterator, 2);
        } else {
            $iterator = 0;
            $studentAttendanceTotal = 0;
            $queryListOfAttendanceDailyStudentList = "select attendance_daily_id, student_is_present from attendance_daily_student_list 
            where student_id = $userAccountId and school_div_id = $schoolDivId and is_deleted = $isDeleted;";
            $resultListOfAttendanceDailyStudentList = mysqli_query($this->con, $queryListOfAttendanceDailyStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendanceDailyStudentList)) {
                $attendanceDailyId = $row['attendance_daily_id'];
                $studentIsPresent = $row['student_is_present'];
                if ($this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId) > 0) {
                    $iterator++;
                    if ($studentIsPresent > 0) {
                        $studentAttendanceTotal++;
                    }
                    $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendanceDailyId($attendanceDailyId);
                    $attendancePresent = $this->getCalculatedAttendancePresentFromAttendanceDailyId($attendanceDailyId);
                    $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                    if ($divisionAttendance == 0.0) {
                        $divisionAttendance = $attendanceRatio;
                    } else {
                        $divisionAttendance = $attendanceRatio + $divisionAttendance;
                        $divisionAttendance = round($divisionAttendance / 2, 2);
                    }
                }
            }
            $userAttendance = round($studentAttendanceTotal / $iterator, 2);
        }

        $result = array(
            'result' => false,
            'user' => $userAttendance,
            'division' => $divisionAttendance);
        return $result;
    }

    public function vsDivisionSubjectAttendance($userAccountId, $subjectId)
    {
        $student = new student();
        $divisionAttendance = 0.0;
        $isDeleted = 0;

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
        $iterator = 0;
        $studentAttendanceTotal = 0;
        $queryListOfAttendancePeriodStudentList = "select attendance_period_id, student_is_present from attendance_period_student_list where student_id = $userAccountId 
                            and subject_id = $subjectId and school_div_id = $schoolDivId and is_deleted = $isDeleted;";
        $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
        while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
            $attendancePeriodId = $row['attendance_period_id'];
            $studentIsPresent = $row['student_is_present'];
            if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                $iterator++;
                if ($studentIsPresent > 0) {
                    $studentAttendanceTotal++;
                }
                $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
                $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
                $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                if ($divisionAttendance == 0.0) {
                    $divisionAttendance = $attendanceRatio;
                } else {
                    $divisionAttendance = $attendanceRatio + $divisionAttendance;
                    $divisionAttendance = round($divisionAttendance / 2, 2);
                }
            }
        }
        $userAttendance = round($studentAttendanceTotal / $iterator, 2);

        $result = array(
            'result' => false,
            'user' => $userAttendance,
            'division' => $divisionAttendance);
        return $result;
    }

    public function vsClassAttendance($userAccountId)
    {
        $student = new student();
        $division = new division();
        $divisionAttendance = 0.0;
        $isDeleted = 0;

        $schoolClassId = $student->getSchoolClassIdFromStudentId($userAccountId);
        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
        if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId)) {
            $iterator = 0;
            $studentAttendanceTotal = 0;
            $queryListOfAttendancePeriodStudentList = "select attendance_period_id, student_is_present, student_id from attendance_period_student_list 
            where school_class_id = $schoolClassId and is_deleted = $isDeleted;";
            $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $studentIsPresent = $row['student_is_present'];
                $studentId = $row['student_id'];
                if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                    if ($studentId == $userAccountId) {
                        $iterator++;
                        if ($studentIsPresent > 0) {
                            $studentAttendanceTotal++;
                        }
                    }

                    $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
                    $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
                    $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                    if ($divisionAttendance == 0.0) {
                        $divisionAttendance = $attendanceRatio;
                    } else {
                        $divisionAttendance = $attendanceRatio + $divisionAttendance;
                        $divisionAttendance = round($divisionAttendance / 2, 2);
                    }
                }
            }
            $userAttendance = round($studentAttendanceTotal / $iterator, 2);
        } else {
            $iterator = 0;
            $studentAttendanceTotal = 0;
            $queryListOfAttendanceDailyStudentList = "select attendance_daily_id, student_is_present, student_id from attendance_daily_student_list 
            where school_class_id = $schoolClassId and is_deleted = $isDeleted;";
            $resultListOfAttendanceDailyStudentList = mysqli_query($this->con, $queryListOfAttendanceDailyStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendanceDailyStudentList)) {
                $attendanceDailyId = $row['attendance_daily_id'];
                $studentIsPresent = $row['student_is_present'];
                $studentId = $row['student_id'];
                if ($this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId) > 0) {
                    if ($studentId == $userAccountId) {
                        $iterator++;
                        if ($studentIsPresent > 0) {
                            $studentAttendanceTotal++;
                        }
                    }
                    $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendanceDailyId($attendanceDailyId);
                    $attendancePresent = $this->getCalculatedAttendancePresentFromAttendanceDailyId($attendanceDailyId);
                    $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                    if ($divisionAttendance == 0.0) {
                        $divisionAttendance = $attendanceRatio;
                    } else {
                        $divisionAttendance = $attendanceRatio + $divisionAttendance;
                        $divisionAttendance = round($divisionAttendance / 2, 2);
                    }
                }
            }
            $userAttendance = round($studentAttendanceTotal / $iterator, 2);
        }

        $result = array(
            'result' => false,
            'user' => $userAttendance,
            'division' => $divisionAttendance);
        return $result;
    }

    public function vsClassSubjectAttendance($userAccountId, $subjectId)
    {
        $student = new student();
        $divisionAttendance = 0.0;
        $isDeleted = 0;

        $schoolClassId = $student->getSchoolClassIdFromStudentId($userAccountId);

        $iterator = 0;
        $studentAttendanceTotal = 0;
        $queryListOfAttendancePeriodStudentList = "select attendance_period_id, student_is_present, student_id from attendance_period_student_list 
        where school_class_id = $schoolClassId and subject_id = $subjectId and is_deleted = $isDeleted;";
        $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
        while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
            $attendancePeriodId = $row['attendance_period_id'];
            $studentIsPresent = $row['student_is_present'];
            $studentId = $row['student_id'];
            if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                if ($studentId == $userAccountId) {
                    $iterator++;
                    if ($studentIsPresent > 0) {
                        $studentAttendanceTotal++;
                    }
                }

                $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
                $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
                $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                if ($divisionAttendance == 0.0) {
                    $divisionAttendance = $attendanceRatio;
                } else {
                    $divisionAttendance = $attendanceRatio + $divisionAttendance;
                    $divisionAttendance = round($divisionAttendance / 2, 2);
                }
            }
        }
        $userAttendance = round($studentAttendanceTotal / $iterator, 2);

        $result = array(
            'result' => false,
            'user' => $userAttendance,
            'division' => $divisionAttendance);
        return $result;
    }

    public function vsSchoolAttendance($schoolId, $userAccountId)
    {
        $student = new student();
        $division = new division();
        $divisionAttendance = 0.0;
        $isDeleted = 0;

        $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
        if ($division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId)) {
            $iterator = 0;
            $studentAttendanceTotal = 0;
            $queryListOfAttendancePeriodStudentList = "select attendance_period_id, student_is_present, student_id from attendance_period_student_list 
            where school_id = $schoolId and is_deleted = $isDeleted;";
            $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
                $attendancePeriodId = $row['attendance_period_id'];
                $studentIsPresent = $row['student_is_present'];
                $studentId = $row['student_id'];
                if ($this->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId) > 0) {
                    if ($studentId == $userAccountId) {
                        $iterator++;
                        if ($studentIsPresent > 0) {
                            $studentAttendanceTotal++;
                        }
                    }

                    $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId);
                    $attendancePresent = $this->getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId);
                    $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                    if ($divisionAttendance == 0.0) {
                        $divisionAttendance = $attendanceRatio;
                    } else {
                        $divisionAttendance = $attendanceRatio + $divisionAttendance;
                        $divisionAttendance = round($divisionAttendance / 2, 2);
                    }
                }
            }
            $userAttendance = round($studentAttendanceTotal / $iterator, 2);
        } else {
            $iterator = 0;
            $studentAttendanceTotal = 0;
            $queryListOfAttendanceDailyStudentList = "select attendance_daily_id, student_is_present, student_id from attendance_daily_student_list 
            where school_id = $schoolId and is_deleted = $isDeleted;";
            $resultListOfAttendanceDailyStudentList = mysqli_query($this->con, $queryListOfAttendanceDailyStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendanceDailyStudentList)) {
                $attendanceDailyId = $row['attendance_daily_id'];
                $studentIsPresent = $row['student_is_present'];
                $studentId = $row['student_id'];
                if ($this->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId) > 0) {
                    if ($studentId == $userAccountId) {
                        $iterator++;
                        if ($studentIsPresent > 0) {
                            $studentAttendanceTotal++;
                        }
                    }
                    $attendanceTotal = $this->getCalculatedAttendanceTotalFromAttendanceDailyId($attendanceDailyId);
                    $attendancePresent = $this->getCalculatedAttendancePresentFromAttendanceDailyId($attendanceDailyId);
                    $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
                    if ($divisionAttendance == 0.0) {
                        $divisionAttendance = $attendanceRatio;
                    } else {
                        $divisionAttendance = $attendanceRatio + $divisionAttendance;
                        $divisionAttendance = round($divisionAttendance / 2, 2);
                    }
                }
            }
            $userAttendance = round($studentAttendanceTotal / $iterator, 2);
        }

        $result = array(
            'result' => false,
            'user' => $userAttendance,
            'division' => $divisionAttendance);
        return $result;
    }

    public function vsSchoolEmployeesAttendance($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $employees = new employees();
        $schoolAttendance = 0.0;
        $isDeleted = 0;
        $notificationSent = 1;
        $iterator = 0;
        $employeeAttendanceTotal = 0;
        $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
        $queryListOfEmployeeListDailyAttendance = "select employee_attendance_daily_id, is_present from employee_list_daily_attendance where is_deleted = $isDeleted
                    and employee_id = $employeeId and notification_sent = $notificationSent;";
        $resultListOfEmployeeListDailyAttendance = mysqli_query($this->con, $queryListOfEmployeeListDailyAttendance);
        while ($row = mysqli_fetch_array($resultListOfEmployeeListDailyAttendance)) {
            $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
            $isPresent = $row['is_present'];;
            $iterator++;
            if ($isPresent > 0) {
                $employeeAttendanceTotal++;
            }
            $attendanceTotal = $this->getCalculatedAttendanceTotalFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
            $attendancePresent = $this->getCalculatedAttendancePresentFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);
            $attendanceRatio = round($attendancePresent / $attendanceTotal, 2);
            if ($schoolAttendance == 0.0) {
                $schoolAttendance = $attendanceRatio;
            } else {
                $schoolAttendance = $attendanceRatio + $schoolAttendance;
                $schoolAttendance = round($schoolAttendance / 2, 2);
            }
        }
        $userAttendance = round($employeeAttendanceTotal / $iterator, 2);

        $result = array(
            'result' => false,
            'user' => $userAttendance,
            'school' => $schoolAttendance);
        return $result;
    }

    private function getDateModifiedFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM attendance_daily WHERE attendance_daily_id = ?;");
            $stmt->bind_param("i", $attendanceDailyId);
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

    private function setStudentIsPresentFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_daily_student_list SET student_is_present = ?,date_modified = ? 
            WHERE attendance_daily_student_list.attendance_daily_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $attendanceDailyStudentListId);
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

    private function setIsDeletedPresentFromAttendancePeriodStudentListId($isDelete, $attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_period_student_list SET is_deleted = ?,date_modified = ? 
            WHERE attendance_period_student_list.attendance_period_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDelete, $dateModified, $attendancePeriodStudentListId);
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

    private function getIsDeletedFromAttendancePeriodStudentListId($attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM attendance_period_student_list WHERE attendance_period_student_list_id = ?;");
            $stmt->bind_param("i", $attendancePeriodStudentListId);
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

    private function getAttendancePeriodIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_period_id FROM attendance_period_student_list WHERE attendance_period_student_list_id = ?;");
            $stmt->bind_param("i", $attendancePeriodStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendancePeriodId);
                $stmt->fetch();
                $stmt->close();
                return $attendancePeriodId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateModifiedFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM attendance_period WHERE attendance_period_id = ?;");
            $stmt->bind_param("i", $attendancePeriodId);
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

    private function setStudentIsPresentFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_period_student_list SET student_is_present = ?,date_modified = ? 
            WHERE attendance_period_student_list.attendance_period_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $attendancePeriodStudentListId);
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

    private function setStudentIsLateFromFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_period_student_list SET student_is_late = ?,date_modified = ? 
            WHERE attendance_period_student_list.attendance_period_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $attendancePeriodStudentListId);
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

    private function getCalculatedAttendanceTotalFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id 
            FROM attendance_daily_student_list WHERE attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $attendanceDailyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendancePresentFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $studentIsPresent = 1;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id 
            FROM attendance_daily_student_list WHERE attendance_daily_id = ? AND is_deleted = ?
            AND student_is_present = ?;");
            $stmt->bind_param("iii", $attendanceDailyId, $isDeleted, $studentIsPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendanceAbsentFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $studentIsPresent = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id 
            FROM attendance_daily_student_list WHERE attendance_daily_id = ? AND is_deleted = ?
            AND student_is_present = ?;");
            $stmt->bind_param("iii", $attendanceDailyId, $isDeleted, $studentIsPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolDivIdFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM attendance_daily WHERE attendance_daily_id = ?;");
            $stmt->bind_param("i", $attendanceDailyId);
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

    private function getCalculatedAttendanceTotalFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list WHERE attendance_period_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $attendancePeriodId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendancePresentFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $studentIsPresent = 1;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list WHERE attendance_period_id = ? AND is_deleted = ?
            AND student_is_present = ?;");
            $stmt->bind_param("iii", $attendancePeriodId, $isDeleted, $studentIsPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendanceAbsentFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $studentIsPresent = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list WHERE attendance_period_id = ? AND is_deleted = ?
            AND student_is_present = ?;");
            $stmt->bind_param("iii", $attendancePeriodId, $isDeleted, $studentIsPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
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

    private function getAttendanceTakenAtFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_taken_at FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceTakenAt);
                $stmt->fetch();
                $stmt->close();
                return $attendanceTakenAt;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_present FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPresent);
                $stmt->fetch();
                $stmt->close();
                return $isPresent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsPresentFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET is_present = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $employeeListDailyAttendanceId);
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

    private function getIsLateFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_late FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLate);
                $stmt->fetch();
                $stmt->close();
                return $isLate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsLateFromFromEmployeeListDailyAttendanceId($isPresent, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET is_late = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $employeeListDailyAttendanceId);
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

    private function getIsDeletedFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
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

    private function getIsPresentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_present FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPresent);
                $stmt->fetch();
                $stmt->close();
                return $isPresent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsPresentFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET is_present = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setIsLateFromFromEmployeeListHourlyAttendanceId($isPresent, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET is_late = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $employeeListHourlyAttendanceId);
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

    private function getCalculatedAttendanceTotalFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $isPending = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_attendance_daily_id = ? AND is_deleted = ? AND is_pending = ?;");
            $stmt->bind_param("iii", $employeeAttendanceDailyId, $isDeleted, $isPending);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendancePresentFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $isPending = 0;
            $isPresent = 1;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_attendance_daily_id = ? AND is_deleted = ? AND is_pending = ? AND is_present = ?;");
            $stmt->bind_param("iiii", $employeeAttendanceDailyId, $isDeleted, $isPending, $isPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendanceAbsentFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $isPending = 0;
            $isPresent = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_attendance_daily_id = ? AND is_deleted = ? AND is_pending = ? AND is_present = ?;");
            $stmt->bind_param("iiii", $employeeAttendanceDailyId, $isDeleted, $isPending, $isPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM employee_attendance_hourly WHERE employee_attendance_hourly_id = ?;");
            $stmt->bind_param("i", $employeeAttendanceHourlyId);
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

    private function getCalculatedAttendanceTotalFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $isDeleted = 0;
            $isPending = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_attendance_hourly_id = ? AND is_deleted = ? AND is_pending = ?;");
            $stmt->bind_param("iii", $employeeAttendanceHourlyId, $isDeleted, $isPending);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendancePresentFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $isDeleted = 0;
            $isPending = 0;
            $isPresent = 1;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_attendance_hourly_id = ? AND is_deleted = ? AND is_pending = ? AND is_present = ?;");
            $stmt->bind_param("iiii", $employeeAttendanceHourlyId, $isDeleted, $isPending, $isPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCalculatedAttendanceAbsentFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $isDeleted = 0;
            $isPending = 0;
            $isPresent = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_attendance_hourly_id = ? AND is_deleted = ? AND is_pending = ? AND is_present = ?;");
            $stmt->bind_param("iiii", $employeeAttendanceHourlyId, $isDeleted, $isPending, $isPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $result = $stmt->num_rows;
                $stmt->close();
                return $result;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCheckInSubmittedFromAttendancePeriodStudentListId($attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT check_in_submitted FROM attendance_period_student_list WHERE attendance_period_student_list_id = ?;");
            $stmt->bind_param("i", $attendancePeriodStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($checkInSubmitted);
                $stmt->fetch();
                $stmt->close();
                return $checkInSubmitted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCheckInSubmittedFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT check_in_submitted FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($checkInSubmitted);
                $stmt->fetch();
                $stmt->close();
                return $checkInSubmitted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfNonDeletedIsLiveEmployeeListDailyAttendanceIdExistsFromEmployeeId($employeeId)
    {
        try {
            $isLive = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance WHERE employee_id = ? 
            AND is_live = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $isLive, $isDeleted);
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

    private function getNonDeletedIsLiveEmployeeListDailyAttendanceIdFromFromEmployeeId($employeeId)
    {
        try {
            $isLive = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance WHERE employee_id = ? 
            AND is_live = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $isLive, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeListDailyAttendanceId);
                $stmt->fetch();
                $stmt->close();
                return $employeeListDailyAttendanceId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfNonDeletedIsLiveEmployeeListHourlyAttendanceIdExistsFromEmployeeId($employeeId)
    {
        try {
            $isLive = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance WHERE employee_id = ? 
            AND is_live = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $isLive, $isDeleted);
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

    private function getNonDeletedIsLiveEmployeeListHourlyAttendanceIdFromEmployeeId($employeeId)
    {
        try {
            $isLive = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance WHERE employee_id = ? 
            AND is_live = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $isLive, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeListDailyAttendanceId);
                $stmt->fetch();
                $stmt->close();
                return $employeeListDailyAttendanceId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getManuallySetFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT manually_set FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($manuallySet);
                $stmt->fetch();
                $stmt->close();
                return $manuallySet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCheckInSubmittedFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT check_in_submitted FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($checkInSubmitted);
                $stmt->fetch();
                $stmt->close();
                return $checkInSubmitted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getManuallySetFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT manually_set FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($manuallySet);
                $stmt->fetch();
                $stmt->close();
                return $manuallySet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCheckInSubmittedFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT check_in_submitted FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($checkInSubmitted);
                $stmt->fetch();
                $stmt->close();
                return $checkInSubmitted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationSentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_sent FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationSent);
                $stmt->fetch();
                $stmt->close();
                return $notificationSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateModifiedFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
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

    private function getNotificationSentFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_sent FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationSent);
                $stmt->fetch();
                $stmt->close();
                return $notificationSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDateModifiedFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_modified FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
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

    private function getStartTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_time FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($startTime);
                $stmt->fetch();
                $stmt->close();
                return $startTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM attendance_daily WHERE attendance_daily_id = ?;");
            $stmt->bind_param("i", $attendanceDailyId);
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

    public function getTimetableIdFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_id FROM attendance_daily WHERE attendance_daily_id = ?;");
            $stmt->bind_param("i", $attendanceDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($timetableId);
                $stmt->fetch();
                $stmt->close();
                return $timetableId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM attendance_daily_student_list WHERE attendance_daily_student_list_id = ?;");
            $stmt->bind_param("i", $attendanceDailyStudentListId);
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

    public function getSchoolIdFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM attendance_period WHERE attendance_period_id = ?;");
            $stmt->bind_param("i", $attendancePeriodId);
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

    private function getStudentIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM attendance_period_student_list WHERE attendance_period_student_list_id = ?;");
            $stmt->bind_param("i", $attendancePeriodStudentListId);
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

    private function getEndTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ending_time FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($endTime);
                $stmt->fetch();
                $stmt->close();
                return $endTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEmployeeIdFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAttendanceForDateFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_for_date FROM employee_list_daily_attendance WHERE employee_list_daily_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceForDate);
                $stmt->fetch();
                $stmt->close();
                return $attendanceForDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAttendanceDateFromEmployeeAttendanceDailyId($employeeDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_date FROM employee_attendance_daily WHERE employee_attendance_daily_id = ?;");
            $stmt->bind_param("i", $employeeDailyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceForDate);
                $stmt->fetch();
                $stmt->close();
                return $attendanceForDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEmployeeIdFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_id FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeListHourlyAttendanceId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeId);
                $stmt->fetch();
                $stmt->close();
                return $employeeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setStudentIsLateFromFromAttendanceDailyStudentListId($isPresent, $attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_daily_student_list SET student_is_late = ?,date_modified = ? 
            WHERE attendance_daily_student_list.attendance_daily_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPresent, $dateModified, $attendanceDailyStudentListId);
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

    private function setManuallySetFromEmployeeListDailyAttendanceId($manuallySet, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET manually_set = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $manuallySet, $dateModified, $employeeListDailyAttendanceId);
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

    private function setIsPendingFromEmployeeListDailyAttendanceId($isPending, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET is_pending = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPending, $dateModified, $employeeListDailyAttendanceId);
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

    private function setManuallySetFromEmployeeListHourlyAttendanceId($manuallySet, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET manually_set = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $manuallySet, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setIsPendingFromEmployeeListHourlyAttendanceId($isPending, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET is_pending = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPending, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setCheckInSubmittedFromAttendanceDailyStudentListId($checkInSubmitted, $attendanceDailyStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_daily_student_list SET check_in_submitted = ?,date_modified = ? 
            WHERE attendance_daily_student_list.attendance_daily_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $checkInSubmitted, $dateModified, $attendanceDailyStudentListId);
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

    private function setCheckInSubmittedFromAttendancePeriodStudentListId($checkInSubmitted, $attendancePeriodStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE attendance_period_student_list SET check_in_submitted = ?,date_modified = ? 
            WHERE attendance_period_student_list.attendance_period_student_list_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $checkInSubmitted, $dateModified, $attendancePeriodStudentListId);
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

    private function setCheckInSubmittedFromEmployeeListDailyAttendanceId($checkInSubmitted, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET check_in_submitted = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $checkInSubmitted, $dateModified, $employeeListDailyAttendanceId);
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

    private function setCheckInSubmittedFromEmployeeListHourlyAttendanceId($checkInSubmitted, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET check_in_submitted = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $checkInSubmitted, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setShiftOverNotificationSentFromEmployeeListDailyAttendanceId($shiftOverNotificationSent, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET shift_over_notification_sent = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $shiftOverNotificationSent, $dateModified, $employeeListDailyAttendanceId);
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

    private function setIsLiveFromEmployeeListDailyAttendanceId($newIsLive, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET is_live = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsLive, $dateModified, $employeeListDailyAttendanceId);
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

    private function setIsLiveFromEmployeeListHourlyAttendanceId($newIsLive, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET is_live = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsLive, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setAttendanceTakenAtFromEmployeeListHourlyAttendanceId($attendanceTakenAt, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET attendance_taken_at = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $attendanceTakenAt, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setAttendanceTakenAtFromEmployeeListDailyAttendanceId($attendanceTakenAt, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET attendance_taken_at = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $attendanceTakenAt, $dateModified, $employeeListDailyAttendanceId);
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

    private function setNotificationSentFromEmployeeListHourlyAttendanceId($newNotificationSent, $employeeListHourlyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_hourly_attendance SET notification_sent = ?,date_modified = ? 
            WHERE employee_list_hourly_attendance.employee_list_hourly_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newNotificationSent, $dateModified, $employeeListHourlyAttendanceId);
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

    private function setNotificationSentFromEmployeeListDailyAttendanceId($newNotificationSent, $employeeListDailyAttendanceId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE employee_list_daily_attendance SET notification_sent = ?,date_modified = ? 
            WHERE employee_list_daily_attendance.employee_list_daily_attendance_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newNotificationSent, $dateModified, $employeeListDailyAttendanceId);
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

    public function studentPeriodAttendanceForPeriodTag($timetableId, $studentId, $int)
    {
        try {
            $attendance = new attendance();
            $timetable = new timetable();

            $isDeleted = 0;
            $result = "n";/*na*/
            $queryListOfStudentsDailyAttendance = "select timetable_daily_id from timetable_daily where timetable_id = $timetableId and 
            is_deleted = $isDeleted order by period_number asc;";
            $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
            $iterator = 1;
            $timetableDailyId = 0;
            while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                if ($iterator == $int) {
                    $timetableDailyId = $row['timetable_daily_id'];
                }
                $iterator++;
            }

            if ($timetableDailyId > 0) {
                $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);
                if ($isBreak > 0) {
                    $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                    $attendanceDailyId = $attendance->getAttendanceDailyIdFromTimetableId($timetableId);
                    $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);
                    if ($attendanceTaken > 0) {
                        if ($this->studentExistsNonDeletedInAttendanceDailyStudentListFromAttendanceDailyIdAndStudentId($attendanceDailyId, $studentId)) {
                            $attendanceDailyStudentListId = $this->getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $studentId);
                            $studentIsPresent = $this->getStudentIsPresentFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                            if ($studentIsPresent > 0) {
                                $studentIsLate = $this->getStudentIsLateFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                                if ($studentIsLate > 0) {
                                    $result = "l";/*late*/
                                } else {
                                    $result = "p";/*present*/
                                }
                            } else {
                                $result = "a";/*absent*/
                            }
                        } else {
                            $result = "n";/*na*/
                        }
                    } else {
                        if ($timetable->getLectureIsInProcessFromTimetableDailyId($timetableDailyId) > 0) {
                            $result = "c";/*current*/
                        } else {
                            if ($timetable->getLectureIsOverFromTimetableDailyId($timetableDailyId) > 0) {
                                $result = "n";/*na*/
                            } else {
                                $result = "f";/*future*/
                            }
                        }
                    }
                } else {
                    $attendancePeriodId = $attendance->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                    $attendanceTaken = $attendance->getAttendanceTakenFromAttendancePeriodId($attendancePeriodId);
                    if ($attendanceTaken > 0) {
                        $attendancePeriodStudentListId = $attendance->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $studentId);
                        $studentIsPresent = $attendance->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                        if ($studentIsPresent > 0) {
                            $studentIsLate = $attendance->getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                            if ($studentIsLate > 0) {
                                $result = "l";/*late*/
                            } else {
                                $result = "p";/*present*/
                            }
                        } else {
                            $result = "a";/*absent*/
                        }
                    } else {
                        if ($timetable->getLectureIsInProcessFromTimetableDailyId($timetableDailyId) > 0) {
                            $result = "c";/*current*/
                        } else {
                            if ($timetable->getLectureIsOverFromTimetableDailyId($timetableDailyId) > 0) {
                                $result = "n";/*na*/
                            } else {
                                $result = "f";/*future*/
                            }
                        }
                    }
                }
            }
            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyNonPendingEmployeesOfHourlyAttendanceFromEmployeeAttendanceHourlyId($schoolId, $employeeAttendanceHourlyId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "employee_hourly_attendance";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";
            $smsText = "";

            $userIsPrime = 1;
            $isDeleted = 0;
            $isPending = 0;
            $notificationSent = 0;
            $queryListOfEmployeesOfHourlyAttendance = "select employee_list_hourly_attendance_id, employee_id, is_late, is_present,
            start_time, ending_time from employee_list_hourly_attendance where is_deleted = $isDeleted and is_pending = $isPending 
            and employee_list_hourly_attendance_id = $employeeAttendanceHourlyId and notification_sent = $notificationSent order by date_modified asc;";
            $resultListOfEmployeesOfHourlyAttendance = mysqli_query($this->con, $queryListOfEmployeesOfHourlyAttendance);
            while ($row = mysqli_fetch_array($resultListOfEmployeesOfHourlyAttendance)) {
                $employeeListHourlyAttendanceId = $row['employee_list_hourly_attendance_id'];
                $employeeId = $row['employee_id'];
                $isLate = $row['is_late'];
                $isPresent = $row['is_present'];

                $startTime = $row['start_time'];
                $endTime = $row['ending_time'];

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format("g:i A");

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format("g:i A");

                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $newNotificationSent = 1;

                if ($isPresent > 0) {
                    if ($isLate > 0) {
                        $contentTitle = "Your attendance was marked LATE - Employee hourly attendance.";
                        $contentText = "You were marked LATE for the attendance between " . $startTime . " and " . $endTime;
                    } else {
                        $contentTitle = "Your attendance was marked PRESENT - Employee hourly attendance.";
                        $contentText = "You were marked PRESENT for the attendance between " . $startTime . " and " . $endTime;
                    }
                } else {
                    $contentTitle = "Your attendance was marked ABSENT - Employee hourly attendance.";
                    $contentText = "You were marked ABSENT for the attendance between " . $startTime . " and " . $endTime;
                }

                if ($this->setNotificationSentFromEmployeeListHourlyAttendanceId($newNotificationSent, $employeeListHourlyAttendanceId)) {

                    $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $employeeUserId, $userIsPrime,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyNonPendingEmployeesOfDailyAttendanceFromEmployeeAttendanceDailyId($schoolId, $employeeAttendanceDailyId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "employee_daily_attendance";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;
            $isDeleted = 0;
            $isPending = 0;
            $notificationSent = 0;
            $queryListOfEmployeesOfDailyAttendance = "select employee_list_daily_attendance_id, employee_id, is_late, is_present, attendance_for_date 
            from employee_list_daily_attendance where is_deleted = $isDeleted and is_pending = $isPending 
            and employee_list_daily_attendance_id = $employeeAttendanceDailyId and notification_sent = $notificationSent order by date_modified asc;";
            $resultListOfEmployeesOfDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesOfDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfEmployeesOfDailyAttendance)) {
                $employeeListDailyAttendanceId = $row['employee_list_daily_attendance_id'];
                $employeeId = $row['employee_id'];
                $isLate = $row['is_late'];
                $isPresent = $row['is_present'];
                $attendanceForDate = $row['attendance_for_date'];

                $attendanceForDate = new DateTime($attendanceForDate);
                $attendanceForDate = $attendanceForDate->format('l, F j Y');

                $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
                $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
                $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
                $newNotificationSent = 1;

                if ($isPresent > 0) {
                    if ($isLate > 0) {
                        $contentTitle = "Your attendance was marked LATE - Employee daily attendance.";
                        $contentText = "You were marked LATE for the attendance of " . $attendanceForDate;
                    } else {
                        $contentTitle = "Your attendance was marked PRESENT - Employee daily attendance.";
                        $contentText = "You were marked PRESENT for the attendance of " . $attendanceForDate;
                    }
                } else {
                    $contentTitle = "Your attendance was marked ABSENT - Employee daily attendance.";
                    $contentText = "You were marked ABSENT for the attendance of " . $attendanceForDate;
                }

                $smsText = "Employee daily attendance -\n" .
                    $contentText . "\n" .
                    "Sent by - " . $schoolTitle . "\nFrom Aya app";

                if ($this->setNotificationSentFromEmployeeListDailyAttendanceId($newNotificationSent, $employeeListDailyAttendanceId)) {

                    $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $employeeUserId, $userIsPrime,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfDailyAttendanceCorrection($isPresent, $employeeListDailyAttendanceId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "employee_daily_attendance";
            $employeeId = $this->getEmployeeIdFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($employeeUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $attendanceForDate = $this->getAttendanceForDateFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
            $attendanceForDate = new DateTime($attendanceForDate);
            $attendanceForDate = $attendanceForDate->format('l, F j Y');

            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $newNotificationSent = 1;

            if ($isPresent > 0) {
                $contentTitle = "Attendance correction, You are now marked PRESENT - Employee daily attendance.";
                $contentText = "Attendance correction, You are now marked PRESENT for the attendance of " . $attendanceForDate;
            } else {
                $contentTitle = "Attendance correction, You are now marked ABSENT - Employee daily attendance.";
                $contentText = "Attendance correction, You are now marked ABSENT for the attendance of " . $attendanceForDate;
            }

            $smsText = "Attendance correction -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            if ($this->setNotificationSentFromEmployeeListDailyAttendanceId($newNotificationSent, $employeeListDailyAttendanceId)) {

                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $employeeUserId, $userIsPrime,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfHourlyAttendanceCorrection($isPresent, $employeeListHourlyAttendanceId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "employee_hourly_attendance";
            $employeeId = $this->getEmployeeIdFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($employeeUserPrimeId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";
            $smsText = "";

            $userIsPrime = 1;

            $startTime = $this->getStartTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $this->getEndTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $newNotificationSent = 1;

            if ($isPresent > 0) {
                $contentTitle = "Attendance correction, You are now marked PRESENT - Employee hourly attendance.";
                $contentText = "Attendance correction, You are now marked PRESENT for the attendance between " . $startTime . " and " . $endTime;
            } else {
                $contentTitle = "Attendance correction, You are now marked ABSENT - Employee hourly attendance.";
                $contentText = "Attendance correction, You are now marked ABSENT for the attendance between " . $startTime . " and " . $endTime;
            }

            if ($this->setNotificationSentFromEmployeeListHourlyAttendanceId($newNotificationSent, $employeeListHourlyAttendanceId)) {

                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $employeeUserId, $userIsPrime,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfDailyAttendanceMarkedAsLate($employeeListDailyAttendanceId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "employee_daily_attendance";
            $employeeId = $this->getEmployeeIdFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($employeeUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $attendanceForDate = $this->getAttendanceForDateFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
            $attendanceForDate = new DateTime($attendanceForDate);
            $attendanceForDate = $attendanceForDate->format('l, F j Y');

            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $newNotificationSent = 1;

            $contentTitle = "Your attendance was marked LATE - Employee daily attendance.";
            $contentText = "You were marked LATE for the attendance of " . $attendanceForDate;

            $smsText = "Employee daily attendance -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            if ($this->setNotificationSentFromEmployeeListDailyAttendanceId($newNotificationSent, $employeeListDailyAttendanceId)) {

                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $employeeUserId, $userIsPrime,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfHourlyAttendanceMarkedAsLate($employeeListHourlyAttendanceId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "employee_hourly_attendance";
            $employeeId = $this->getEmployeeIdFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($employeeUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $startTime = $this->getStartTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $this->getEndTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $newNotificationSent = 1;

            $contentTitle = "Your attendance was marked LATE - Employee hourly attendance.";
            $contentText = "You were marked LATE for the attendance between " . $startTime . " and " . $endTime;
            $smsText = "Employee hourly attendance -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . ".\nFrom Aya app";

            if ($this->setNotificationSentFromEmployeeListHourlyAttendanceId($newNotificationSent, $employeeListHourlyAttendanceId)) {
                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $employeeUserId, $userIsPrime,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyStudentsOfPeriodAttendanceFromAttendancePeriodId($schoolId, $attendancePeriodId, $addToDefaultersList)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();
            $subject = new subject();
            $division = new division();
            $classes = new classes();

            $typeId = "student_lecture_attendance";
            $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
            $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $subjectWiseDefaulterList = 0;

            if ($addToDefaultersList) {
                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                $generateDefaultersList = $classes->getGenerateDefaultersListFromSchoolClassId($schoolClassId);
                if ($generateDefaultersList > 0) {
                    $subjectWiseDefaulterList = $classes->getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId);
                    if ($subjectWiseDefaulterList > 0) {
                        $generateDefaultersList = 1;
                    } else {
                        $generateDefaultersList = 0;
                    }
                }

                if ($generateDefaultersList > 0) {
                    if($subjectWiseDefaulterList > 0){
                        $defaultersListId = $classes->getActiveDefaultersListIdFromSchoolClassIdAndSubjectId($schoolClassId,$subjectId);
                    }else{
                        $defaultersListId = 0;
                    }
                } else {
                    $defaultersListId = 0;
                }
            } else {
                $defaultersListId = 0;
            }

            $userIsPrime = 1;
            $isDeleted = 0;
            $queryListOfStudentOfPeriodAttendance = "select student_id, student_is_late, student_is_present from attendance_period_student_list 
            where is_deleted = $isDeleted and attendance_period_id = $attendancePeriodId order by date_modified asc;";
            $resultListOfStudentOfPeriodAttendance = mysqli_query($this->con, $queryListOfStudentOfPeriodAttendance);
            while ($row = mysqli_fetch_array($resultListOfStudentOfPeriodAttendance)) {
                $studentId = $row['student_id'];
                $isLate = $row['student_is_late'];
                $isPresent = $row['student_is_present'];

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                if ($isPresent > 0) {
                    if ($isLate > 0) {
                        $contentTitle = "Your attendance was marked LATE for " . $subjectTitle . " - Lecture attendance.";
                        $contentText = "You were marked LATE for the " . $subjectTitle . " lecture attendance between " . $startTime . " and " . $endTime;
                    } else {
                        $contentTitle = "Your attendance was marked PRESENT for " . $subjectTitle . " - Lecture attendance.";
                        $contentText = "You were marked PRESENT for the " . $subjectTitle . " lecture attendance between " . $startTime . " and " . $endTime;
                    }
                } else {
                    $contentTitle = "Your attendance was marked ABSENT for " . $subjectTitle . " - Lecture attendance.";
                    $contentText = "You were marked ABSENT for the " . $subjectTitle . " lecture attendance between " . $startTime . " and " . $endTime;
                }

                if ($defaultersListId > 0) {
                    if ($classes->checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)) {
                        $defaultersListStudentId = $classes->getDefaultersListStudentIdFromStudentId($defaultersListId, $schoolId, $studentId);
                        if ($isPresent > 0) {
                            $classes->addRemoveDefaulterListCounter($defaultersListStudentId, 1);
                        } else {
                            $classes->addRemoveDefaulterListCounter($defaultersListStudentId, 0);
                        }
                    } else {
                        $classes->createDefaultersListStudentEntryFromStudentId($defaultersListId,
                            $schoolId, $studentId, $isPresent);
                    }
                }

                $smsText = "Lecture attendance -\n" .
                    $contentText . "\n" .
                    "Sent by - " . $schoolTitle . "\nFrom Aya app";

                $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $studentUserId, $userIsPrime,
                    $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyHasLectureAttendanceStudentsOfDailyAttendanceFromAttendanceDailyId($attendanceDailyId, $addToDefaulterList)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();

            $attendance = new attendance();
            $division = new division();
            $classes = new classes();

            $typeId = "student_daily_attendance";
            $schoolId = $this->getSchoolIdFromAttendanceDailyId($attendanceDailyId);
            $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

            $attendanceDate = $timetable->getDateFromTimetableId($timetableId);
            $attendanceDate = new DateTime($attendanceDate);
            $attendanceDate = $attendanceDate->format('jS l M');

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($addToDefaulterList) {
                $schoolDivId = $attendance->getSchoolDivIdFromAttendanceDailyId($attendanceDailyId);
                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                $generateDefaultersList = $classes->getGenerateDefaultersListFromSchoolClassId($schoolClassId);
                if ($generateDefaultersList > 0) {
                    $subjectWiseDefaulterList = $classes->getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId);
                    if ($subjectWiseDefaulterList > 0) {
                        $generateDefaultersList = 0;
                    }
                }

                if ($generateDefaultersList > 0) {
                    $defaultersListId = $classes->getActiveDefaultersListIdFromSchoolClassId($schoolClassId);
                } else {
                    $defaultersListId = 0;
                }
            } else {
                $defaultersListId = 0;
            }

            $userIsPrime = 1;
            $isDeleted = 0;
            $queryListOfStudentsOfDailyAttendance = "select student_id, student_is_late, student_is_present from attendance_daily_student_list 
            where is_deleted = $isDeleted and attendance_daily_id = $attendanceDailyId order by date_modified asc;";
            $resultListOfStudentsOfDailyAttendance = mysqli_query($this->con, $queryListOfStudentsOfDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfStudentsOfDailyAttendance)) {
                $studentId = $row['student_id'];
                $isLate = $row['student_is_late'];
                $isPresent = $row['student_is_present'];

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                if ($isPresent > 0) {
                    if ($isLate > 0) {
                        $contentTitle = "You were marked LATE in overall daily attendance - Daily attendance.";
                        $contentText = "You were marked LATE for the daily attendance for the date of " . $attendanceDate;
                    } else {
                        $contentTitle = "You were marked PRESENT in overall daily attendance - Daily attendance.";
                        $contentText = "You were marked PRESENT for the daily attendance for the date of " . $attendanceDate;
                    }
                } else {
                    $contentTitle = "You were marked ABSENT in overall daily attendance - Daily attendance.";
                    $contentText = "You were marked ABSENT for the daily attendance for the date of " . $attendanceDate;
                }

                if ($defaultersListId > 0) {
                    if ($classes->checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)) {
                        $defaultersListStudentId = $classes->getDefaultersListStudentIdFromStudentId($defaultersListId,
                            $schoolId, $studentId);

                        if ($isPresent > 0) {
                            $classes->addRemoveDefaulterListCounter($defaultersListStudentId, 1);
                        } else {
                            $classes->addRemoveDefaulterListCounter($defaultersListStudentId, 0);
                        }
                    } else {
                        $classes->createDefaultersListStudentEntryFromStudentId($defaultersListId,
                            $schoolId, $studentId, $isPresent);
                    }
                }

                $smsText = "Daily attendance -\n" .
                    $contentText . "\n" .
                    "Sent by - " . $schoolTitle . "\nFrom Aya app";

                $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $studentUserId, $userIsPrime,
                    $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyStudentsOfDailyAttendanceFromAttendanceDailyId($attendanceDailyId, $addToDefaulterList)
    {
        try {
            $attendance = new attendance();
            $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

            if ($attendanceTaken > 0) {
                $student = new student();
                $user = new user();
                $school = new school();
                $timetable = new timetable();
                $division = new division();
                $classes = new classes();

                $typeId = "student_daily_attendance";
                $schoolId = $this->getSchoolIdFromAttendanceDailyId($attendanceDailyId);
                $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

                $attendanceDate = $timetable->getDateFromTimetableId($timetableId);
                $attendanceDate = new DateTime($attendanceDate);
                $attendanceDate = $attendanceDate->format('jS l M');

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }
                $sendSms = true;
                $notificationHasImage = 0;
                $notificationImageLink = "";

                if ($addToDefaulterList) {
                    $schoolDivId = $attendance->getSchoolDivIdFromAttendanceDailyId($attendanceDailyId);
                    $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                    $generateDefaultersList = $classes->getGenerateDefaultersListFromSchoolClassId($schoolClassId);
                    if ($generateDefaultersList > 0) {
                        $subjectWiseDefaulterList = $classes->getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId);
                        if ($subjectWiseDefaulterList > 0) {
                            $generateDefaultersList = 0;
                        }
                    }

                    if ($generateDefaultersList > 0) {
                        $defaultersListId = $classes->getActiveDefaultersListIdFromSchoolClassId($schoolClassId);
                    } else {
                        $defaultersListId = 0;
                    }
                } else {
                    $defaultersListId = 0;
                }


                $userIsPrime = 1;
                $isDeleted = 0;
                $queryListOfStudentsOfDailyAttendance = "select student_id, student_is_late, student_is_present from attendance_daily_student_list 
                where is_deleted = $isDeleted and attendance_daily_id = $attendanceDailyId order by date_modified asc;";
                $resultListOfStudentsOfDailyAttendance = mysqli_query($this->con, $queryListOfStudentsOfDailyAttendance);
                while ($row = mysqli_fetch_array($resultListOfStudentsOfDailyAttendance)) {
                    $studentId = $row['student_id'];
                    $isLate = $row['student_is_late'];
                    $isPresent = $row['student_is_present'];

                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                    if ($isPresent > 0) {
                        if ($isLate > 0) {
                            $contentTitle = "You were marked LATE in today's attendance - Daily attendance.";
                            $contentText = "You were marked LATE for today's attendance for the date of " . $attendanceDate;
                        } else {
                            $contentTitle = "You were marked PRESENT in today's attendance - Daily attendance.";
                            $contentText = "You were marked PRESENT for today's attendance for the date of " . $attendanceDate;
                        }
                    } else {
                        $contentTitle = "You were marked ABSENT in today's attendance - Daily attendance.";
                        $contentText = "You were marked ABSENT for today's attendance for the date of " . $attendanceDate;
                    }

                    if ($defaultersListId > 0) {
                        if ($classes->checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)) {
                            $defaultersListStudentId = $classes->getDefaultersListStudentIdFromStudentId($defaultersListId,
                                $schoolId, $studentId);

                            if ($isPresent > 0) {
                                $classes->addRemoveDefaulterListCounter($defaultersListStudentId, 1);
                            } else {
                                $classes->addRemoveDefaulterListCounter($defaultersListStudentId, 0);
                            }
                        } else {
                            $classes->createDefaultersListStudentEntryFromStudentId($defaultersListId,
                                $schoolId, $studentId, $isPresent);
                        }
                    }

                    $smsText = "Daily attendance -\n" .
                        $contentText . "\n" .
                        "Sent by - " . $schoolTitle . "\nFrom Aya app";

                    $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $studentUserId, $userIsPrime,
                        $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                }
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfDailyAttendanceCorrection($isPresent, $attendanceDailyStudentListId)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();

            $attendance = new attendance();
            $division = new division();
            $classes = new classes();

            $typeId = "student_daily_attendance";
            $attendanceDailyId = $this->getAttendanceDailyIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
            $schoolId = $this->getSchoolIdFromAttendanceDailyId($attendanceDailyId);
            $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

            $attendanceDate = $timetable->getDateFromTimetableId($timetableId);
            $attendanceDate = new DateTime($attendanceDate);
            $attendanceDate = $attendanceDate->format('jS l M');

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $studentId = $this->getStudentIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $schoolDivId = $attendance->getSchoolDivIdFromAttendanceDailyId($attendanceDailyId);
            $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
            $generateDefaultersList = $classes->getGenerateDefaultersListFromSchoolClassId($schoolClassId);
            if ($generateDefaultersList > 0) {
                $subjectWiseDefaulterList = $classes->getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId);
                if ($subjectWiseDefaulterList > 0) {
                    $generateDefaultersList = 0;
                }
            }

            if ($generateDefaultersList > 0) {
                $defaultersListId = $classes->getActiveDefaultersListIdFromSchoolClassId($schoolClassId);
            } else {
                $defaultersListId = 0;
            }

            if ($defaultersListId > 0) {
                if ($classes->checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)) {
                    $defaultersListStudentId = $classes->getDefaultersListStudentIdFromStudentId($defaultersListId,
                        $schoolId, $studentId);
                    $classes->correctDefaulterListEntry($defaultersListStudentId, $isPresent);
                }
            }

            if ($isPresent > 0) {
                $contentTitle = "Attendance correction, You are now marked PRESENT in today's attendance - Daily attendance.";
                $contentText = "You are now marked PRESENT for the date of " . $attendanceDate;
            } else {
                $contentTitle = "Attendance correction, You are now marked ABSENT in today's attendance - Daily attendance.";
                $contentText = "You are now marked ABSENT for the date of " . $attendanceDate;
            }

            $smsText = "Attendance correction -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfPeriodAttendanceCorrection($isPresent, $attendancePeriodStudentListId)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();
            $subject = new subject();
            $division = new division();
            $classes = new classes();

            $typeId = "student_lecture_attendance";
            $attendancePeriodId = $this->getAttendancePeriodIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
            $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
            $schoolId = $this->getSchoolIdFromAttendancePeriodId($attendancePeriodId);
            $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $studentId = $this->getStudentIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $subjectWiseDefaulterList = 0;

            $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
            $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
            $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
            $generateDefaultersList = $classes->getGenerateDefaultersListFromSchoolClassId($schoolClassId);
            if ($generateDefaultersList > 0) {
                $subjectWiseDefaulterList = $classes->getSubjectWiseDefaulterListIntervalFromSchoolClassId($schoolClassId);
                if ($subjectWiseDefaulterList > 0) {
                    $generateDefaultersList = 1;
                } else {
                    $generateDefaultersList = 0;
                }
            }

            if ($generateDefaultersList > 0) {
                if($subjectWiseDefaulterList > 0){
                    $defaultersListId = $classes->getActiveDefaultersListIdFromSchoolClassIdAndSubjectId($schoolClassId,$subjectId);
                }else{
                    $defaultersListId = 0;
                }
            } else {
                $defaultersListId = 0;
            }

            if ($isPresent > 0) {
                $contentTitle = "Attendance correction, You are now marked PRESENT for " . $subjectTitle . " - Lecture attendance.";
                $contentText = "You are now marked PRESENT for the " . $subjectTitle . " lecture attendance between " . $startTime . " and " . $endTime;
            } else {
                $contentTitle = "Attendance correction, You are now marked ABSENT for " . $subjectTitle . " - Lecture attendance.";
                $contentText = "You are now marked ABSENT for the " . $subjectTitle . " lecture attendance between " . $startTime . " and " . $endTime;
            }

            if ($defaultersListId > 0) {
                if ($classes->checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)) {
                    $defaultersListStudentId = $classes->getDefaultersListStudentIdFromStudentId($defaultersListId, $schoolId, $studentId);
                    $classes->correctDefaulterListEntry($defaultersListStudentId, $isPresent);
                }
            }

            $smsText = "Attendance correction -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfDailyAttendanceMarkedAsLate($attendanceDailyStudentListId)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();
            $typeId = "student_daily_attendance";
            $attendanceDailyId = $this->getAttendanceDailyIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
            $schoolId = $this->getSchoolIdFromAttendanceDailyId($attendanceDailyId);
            $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

            $attendanceDate = $timetable->getDateFromTimetableId($timetableId);
            $attendanceDate = new DateTime($attendanceDate);
            $attendanceDate = $attendanceDate->format('jS l M');

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $studentId = $this->getStudentIdFromAttendanceDailyStudentListId($attendanceDailyStudentListId);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $contentTitle = "Your attendance was marked LATE - Daily attendance.";
            $contentText = "You were marked LATE for the date of " . $attendanceDate;

            $smsText = "Daily attendance -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfPeriodAttendanceMarkedAsLate($attendancePeriodStudentListId)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();
            $subject = new subject();
            $typeId = "student_lecture_attendance";
            $attendancePeriodId = $this->getAttendancePeriodIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
            $timetableDailyId = $this->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
            $schoolId = $this->getSchoolIdFromAttendancePeriodId($attendancePeriodId);
            $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $studentId = $this->getStudentIdFromAttendancePeriodStudentListId($attendancePeriodStudentListId);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $contentTitle = "Your attendance was marked as LATE - Lecture attendance.";
            $contentText = "You were marked LATE for the " . $subjectTitle . " lecture attendance. Lecture was from " . $startTime . " to " . $endTime;

            $smsText = "Lecture attendance -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            $this->sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClassTeacherOfDailyAttendance($autoAttendance, $schoolId, $schoolDivId, $attendanceDailyId,
                                                         $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $timetable = new timetable();
            $division = new division();
            $typeId = "class_teacher_daily_attendance";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $schoolId = $this->getSchoolIdFromAttendanceDailyId($attendanceDailyId);
            $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

            $divisionTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

            $attendanceDate = $timetable->getDateFromTimetableId($timetableId);
            $attendanceDate = new DateTime($attendanceDate);
            $attendanceDate = $attendanceDate->format('jS l M');

            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            if ($divisionHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

            if ($autoAttendance > 0) {
                $contentTitle = "You need to confirm division " . $divisionTitle . "'s attendance - Class teacher attendance.";
                $contentText = "School has auto attendance enabled ! Please confirm attendance after 5 minutes to allow students to provide their check-ins. 
                Attendance is for the date of " . $attendanceDate;
            } else {
                $contentTitle = "You need to take division " . $divisionTitle . "'s attendance - Class teacher attendance.";
                $contentText = "Attendance is for the date of " . $attendanceDate;
            }

            $smsText = $contentText . ". Sent by - " . $schoolTitle;

            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $teacherUserId, $userIsPrime,
                $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyTeacherOfPeriodAttendance($autoAttendance, $schoolId, $schoolDivId, $attendancePeriodId,
                                                     $subjectId, $startTimeFix, $endTimeFix,
                                                     $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $division = new division();
            $subject = new subject();
            $typeId = "teacher_lecture_attendance";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $schoolId = $this->getSchoolIdFromAttendancePeriodId($attendancePeriodId);

            $divisionTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $startTime = $startTimeFix;
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $endTimeFix;
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            if ($divisionHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

            if ($autoAttendance > 0) {
                $contentTitle = "You need to confirm division " . $divisionTitle . "'s attendance for lecture of " . $subjectTitle . " - Teacher lecture attendance.";
                $contentText = "School has auto attendance enabled ! Please confirm attendance after 5 minutes to allow students to provide their check-ins. 
                Attendance is for the lecture which started at " . $startTime . " and ends at " . $endTime;
            } else {
                $contentTitle = "You need to take division " . $divisionTitle . "'s attendance for lecture of " . $subjectTitle . " - Teacher lecture attendance.";
                $contentText = "Attendance is for the lecture which started at " . $startTime . " and ends at " . $endTime;
            }

            $smsText = $contentText . ". Sent by - " . $schoolTitle;

            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $teacherUserId, $userIsPrime,
                $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyTeacherOfPeriodAttendancePending($schoolId, $schoolDivId, $attendancePeriodId,
                                                            $subjectId, $startTimeFix, $endTimeFix, $teacherId,
                                                            $teacherUserPrimeId, $teacherUserSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $division = new division();
            $subject = new subject();
            $typeId = "teacher_lecture_attendance";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $schoolId = $this->getSchoolIdFromAttendancePeriodId($attendancePeriodId);

            $divisionTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $startTime = $startTimeFix;
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $endTimeFix;
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            if ($divisionHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

            $contentTitle = "Attendance pending! You need to take division " . $divisionTitle . "'s attendance for lecture of " . $subjectTitle . " - Teacher lecture attendance pending.";
            $contentText = "Attendance is for the lecture which started at " . $startTime . " and ends at " . $endTime;

            $smsText = $contentText . ". Sent by - " . $schoolTitle;

            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $teacherUserId, $userIsPrime,
                $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentsOfCheckInForDailyAttendance($schoolId, $attendanceDailyId)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $timetable = new timetable();
            $typeId = "check_in_required_student_daily_attendance";

            $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

            $attendanceDate = $timetable->getDateFromTimetableId($timetableId);
            $attendanceDate = new DateTime($attendanceDate);
            $attendanceDate = $attendanceDate->format('jS l M');

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;
            $isDeleted = 0;
            $checkInSubmitted = 0;
            $queryListOfStudentsOfDailyAttendance = "select student_id from attendance_daily_student_list where is_deleted = $isDeleted
            and check_in_submitted = $checkInSubmitted and attendance_daily_id = $attendanceDailyId order by date_modified asc;";
            $resultListOfStudentsOfDailyAttendance = mysqli_query($this->con, $queryListOfStudentsOfDailyAttendance);
            while ($row = mysqli_fetch_array($resultListOfStudentsOfDailyAttendance)) {
                $studentId = $row['student_id'];

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                $contentTitle = "Check in requested - Daily attendance.";
                $contentText = "You have been asked to provide your location to determine your daily attendance for the date of " . $attendanceDate . ". 
                You need to provide your check-in in under 5 minutes or you will marked as LATE or ABSENT. 
                Please open the app, In the home section under the T & A tab you will find a blue color ' Check In Requested ' button. Please click on it. 
                If you are unable to provide your location please contact your class teacher as soon as possible.";

                $smsText = $contentText . ". Sent by - " . $schoolTitle;

                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $studentUserId, $userIsPrime,
                    $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentsOfCheckInForPeriodAttendance($schoolId, $attendancePeriodId,
                                                                $subjectId, $startTimeFix, $endTimeFix)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $subject = new subject();
            $typeId = "check_in_required_student_lecture_attendance";

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $startTime = $startTimeFix;
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $endTimeFix;
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;
            $isDeleted = 0;
            $queryListOfStudentOfPeriodAttendance = "select student_id from attendance_period_student_list where is_deleted = $isDeleted
            and attendance_period_id = $attendancePeriodId order by date_modified asc;";
            $resultListOfStudentOfPeriodAttendance = mysqli_query($this->con, $queryListOfStudentOfPeriodAttendance);
            while ($row = mysqli_fetch_array($resultListOfStudentOfPeriodAttendance)) {
                $studentId = $row['student_id'];

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                $contentTitle = "Check in requested for the lecture of " . $subjectTitle . " - Lecture attendance.";
                $contentText = "You have been asked to provide your location to determine your lecture attendance for the lecture of " . $subjectTitle . ".
                You need to provide your check-in in under 5 minutes or you will marked as LATE or ABSENT. 
                Please open the app, In the home section under the T & A tab you will find a blue color ' Check In Requested ' button. Please click on it. 
                If you are unable to provide your location please contact your subject teacher as soon as possible. The lecture starts at " . $startTime .
                    " and ends at " . $endTime . ".";

                $smsText = $contentText . ". Sent by - " . $schoolTitle;

                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $studentUserId, $userIsPrime,
                    $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfCheckInRequiredIn5minutesForDailyAttendance($employeeListDailyAttendanceId, $employeeId, $schoolId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "check_in_required_employee_daily_attendance";

            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $attendanceForDate = $this->getAttendanceForDateFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
            $attendanceForDate = new DateTime($attendanceForDate);
            $attendanceForDate = $attendanceForDate->format('l, F j Y');

            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

            $contentTitle = "Check in requested - Daily attendance.";
            $contentText = "You have been asked to provide your location to determine your daily attendance for the date of " . $attendanceForDate . ". 
                You need to provide your check-in in under 5 minutes or you will marked as LATE or ABSENT. 
                Please open the app, In the home section under the Work tab you will find a blue color ' Check In Requested ' button. Please click on it. 
                If you are unable to provide your location please contact your supervisor as soon as possible.";

            $smsText = $contentText . ". Sent by - " . $schoolTitle;

            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $employeeUserId, $userIsPrime,
                $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfCheckInRequiredIn35minutesForHourlyAttendance($employeeListHourlyAttendanceId, $employeeId, $schoolId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "check_in_required_employee_hourly_attendance";

            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
            if ($schoolHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = false;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $startTime = $this->getStartTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format("g:i A");

            $endTime = $this->getEndTimeFromEmployeeListHourlyAttendanceId($employeeListHourlyAttendanceId);
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format("g:i A");

            $contentTitle = "Check in requested - Hourly attendance.";
            $contentText = "You have been asked to provide your location to determine your hourly attendance for 
                the hour starting from " . $startTime . " and ending at " . $endTime . ". 
                You need to provide your check-in in under 45 minutes or you will marked as LATE or ABSENT. 
                Please open the app, In the home section under the Work tab you will find a blue color ' Check In Requested ' button. Please click on it. 
                If you are unable to provide your location please contact your supervisor as soon as possible.";

            $smsText = $contentText . ". Sent by - " . $schoolTitle;

            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $employeeUserId, $userIsPrime,
                $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEmployeeOfShiftOver($employeeId, $schoolId)
    {
        try {
            $employees = new employees();
            $user = new user();
            $school = new school();
            $typeId = "shift_over";

            $employeeUserPrimeId = $employees->getUserPrimeIdFromEmployeeId($employeeId);
            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
            $employeeUserAccountId = $employees->getUserAccountIdFromEmployeeId($employeeId);
            $employeeUserSubAccountType = $employees->getUserSubAccountTypeFromEmployeeId($employeeId);
            $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

            $lastNotificationDate = $this->getLastShiftOverNotificationDate($employeeUserAccountId, $employeeUserAccountType);
            if (strcasecmp($lastNotificationDate, '') == 0) {
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }
                $sendSms = false;
                $notificationHasImage = 0;
                $notificationImageLink = "";

                $userIsPrime = 1;

                $attendanceForDate = getTodayDate();
                $attendanceForDate = new DateTime($attendanceForDate);
                $attendanceForDate = $attendanceForDate->format('l, F j Y');


                $contentTitle = "Shift over !";
                $contentText = "You work shift for the date of " . $attendanceForDate . " is over. Thank you !";

                $smsText = $contentText . ". Sent by - " . $schoolTitle;

                $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $employeeUserId, $userIsPrime,
                    $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                return true;
            } else {
                $lastNotificationDate = new DateTime($lastNotificationDate);
                $lastNotificationDate = $lastNotificationDate->format('Y-m-d');
                $lastNotificationDate = strtotime($lastNotificationDate);

                $todayDate = getTodayDate();
                $todayDate = strtotime($todayDate);

                if ($lastNotificationDate == $todayDate) {
                    return false;
                } else if ($lastNotificationDate > $todayDate) {
                    return false;
                } else {
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $hasLargeIcon = true;
                        $largeIconLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $hasLargeIcon = false;
                        $largeIconLink = "";
                    }
                    $sendSms = false;
                    $notificationHasImage = 0;
                    $notificationImageLink = "";

                    $userIsPrime = 1;

                    $attendanceForDate = getTodayDate();
                    $attendanceForDate = new DateTime($attendanceForDate);
                    $attendanceForDate = $attendanceForDate->format('l, F j Y');


                    $contentTitle = "Shift over !";
                    $contentText = "You work shift for the date of " . $attendanceForDate . " is over. Thank you !";

                    $smsText = $contentText . ". Sent by - " . $schoolTitle;

                    $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $employeeUserId, $userIsPrime,
                        $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                    return true;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyStudentAndParentOfSubjectDefaulterList($studentId, $schoolId, $dateCreated, $defaulterListInterval,
                                                                 $totalLectures, $lecturesAttended, $attendancePercentage,
                                                                 $subjectId, $defaulterAttendanceCutOff, $schoolClassId,
                                                                 $defaultersListEndDate)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $subject = new subject();
            $attendance = new attendance();
            $classes = new classes();

            $typeId = "student_attendance_defaulters_list";

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $startTime = new DateTime($dateCreated);
            $startTime = $startTime->format("jS l M");

            $endTime = new DateTime($defaultersListEndDate);
            $endTime = $endTime->format("jS l M");

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $classTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
            $academicYearEnd = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

            if($defaulterListInterval > 1){
                $defaulterListInterval = $defaulterListInterval." months";
            }else{
                $defaulterListInterval = "1 month";
            }

            $contentTitle = "You have been listed on the defaulters list for failing to achieve attendance for the lectures of subject " . $subjectTitle . " - Attendance defaulters list.";
            $contentText = "Your attendance for the time period " . $startTime . " to " . $endTime . " has been " . $attendancePercentage . "%\nYou have attended " . $lecturesAttended .
                " lectures out of a possible " . $totalLectures . ". Attendance cutoff of class " . $classTitle . " is "
                . $defaulterAttendanceCutOff . "%".". List is for a period of ".$defaulterListInterval;

            $smsText = "Attendance defaulters list -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            $attendance->sendSimpleStudentGuardianNotificationAndNotice($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType, $academicYearEnd);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyStudentAndParentOfDefaulterList($studentId, $schoolId, $dateCreated, $defaulterListInterval,
                                                          $totalLectures, $lecturesAttended, $attendancePercentage,
                                                          $defaulterAttendanceCutOff, $schoolClassId, $defaultersListEndDate)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();
            $attendance = new attendance();
            $classes = new classes();

            $typeId = "student_attendance_defaulters_list";

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $startTime = new DateTime($dateCreated);
            $startTime = $startTime->format("jS l M");

            $endTime = new DateTime($defaultersListEndDate);
            $endTime = $endTime->format("jS l M");

            $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
            if ($classHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $classTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
            $academicYearEnd = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

            if($defaulterListInterval > 1){
                $defaulterListInterval = $defaulterListInterval." months";
            }else{
                $defaulterListInterval = "1 month";
            }

            $contentTitle = "You have been listed on the defaulters list for failing to achieve attendance in class " . $classTitle . " - Attendance defaulters list.";
            $contentText = "Your attendance for the time period " . $startTime . " to " . $endTime . " has been " . $attendancePercentage . "%\nYou have attended " . $lecturesAttended .
                " days out of a possible " . $totalLectures . ". Attendance cutoff of class " . $classTitle . " is " . $defaulterAttendanceCutOff . "%".
                ". List is for a period of ".$defaulterListInterval;

            $smsText = "Attendance defaulters list -\n" .
                $contentText . "\n" .
                "Sent by - " . $schoolTitle . "\nFrom Aya app";

            $attendance->sendSimpleStudentGuardianNotificationAndNotice($typeId, $schoolId, $schoolTitle, $sendSms,
                $smsText, $contentTitle, $contentText,
                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                $notificationImageLink, $studentUserId, $userIsPrime,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType, $academicYearEnd);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifySchoolAdminOfClassSubjectDefaulterList($iterator, $schoolId, $dateCreated, $defaulterListInterval,
                                                                 $schoolClassId, $subjectId, $defaultersListEndDate)
    {
        try {
            $user = new user();
            $school = new school();
            $classes = new classes();
            $attendance = new attendance();
            $subject = new subject();
            $teacher = new teacher();

            $typeId = "class_defaulters_list";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $classTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $startTime = new DateTime($dateCreated);
            $startTime = $startTime->format("jS l M");

            $endTime = new DateTime($defaultersListEndDate);
            $endTime = $endTime->format("jS l M");

            $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
            if ($classHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            if($defaulterListInterval > 1){
                $defaulterListInterval = $defaulterListInterval." months";
            }else{
                $defaulterListInterval = "1 month";
            }

            $contentTitle = "Attendance defaulters list of class " . $classTitle . " for subject of " . $subjectTitle .
                " is ready - Attendance defaulters list.";
            $contentText = "List is for the period of " . $startTime . " to " . $endTime . ". " . $iterator . " students have made it to the list".
                ". List is for a period of ".$defaulterListInterval;

            $smsText = $contentText . ". Sent by - " . $schoolTitle. "\nFrom Aya app";

            $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type 
            from prime_school_admin where school_id = $schoolId
            and is_deleted = 0 order by date_created desc;";
            $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminId = $row['school_admin_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];

                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $attendance->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $schoolAdminUserId, $userIsPrime,
                    $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
            }

            $queryListOfDivisions = "select school_div_id from school_div 
            where school_class_id = $schoolClassId and school_id = $schoolId
            and is_deleted = 0 order by date_created desc;";
            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];

                $queryListOfTeachers = "select teacher_id from school_div_teachers 
                where school_id = $schoolId and school_div_id = $schoolDivId
                and subject_id = $subjectId and is_deleted = 0 order by date_created desc;";
                $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                    $teacherId = $row['teacher_id'];
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

                    $attendance->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $teacherUserId, $userIsPrime,
                        $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function notifySchoolAdminOfClassDefaulterList($iterator, $schoolId, $dateCreated,
                                                          $defaulterListInterval, $schoolClassId,
                                                          $defaultersListEndDate)
    {
        try {
            $user = new user();
            $school = new school();
            $classes = new classes();
            $attendance = new attendance();
            $teacher = new teacher();

            $typeId = "class_defaulters_list";
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $classTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);

            $startTime = new DateTime($dateCreated);
            $startTime = $startTime->format("jS l M");

            $endTime = new DateTime($defaultersListEndDate);
            $endTime = $endTime->format("jS l M");

            $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
            if ($classHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }
            $sendSms = true;
            $notificationHasImage = 0;
            $notificationImageLink = "";

            $userIsPrime = 1;

            if($defaulterListInterval > 1){
                $defaulterListInterval = $defaulterListInterval." months";
            }else{
                $defaulterListInterval = "1 month";
            }

            $contentTitle = "Attendance defaulters list of class " . $classTitle .
                " is ready - Attendance defaulters list.";
            $contentText = "List is for the period of " . $startTime . " to " . $endTime . ". " . $iterator
                . " students have made it to the list".". List is for a period of ".$defaulterListInterval;

            $smsText = $contentText . ". Sent by - " . $schoolTitle. "\nFrom Aya app";

            $queryListOfSchoolAdmins = "select school_admin_id, prime_id, user_sub_account_type 
            from prime_school_admin where school_id = $schoolId
            and is_deleted = 0 order by date_created desc limit 1;";
            $resultListOfSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfSchoolAdmins)) {
                $schoolAdminUserPrimeId = $row['prime_id'];
                $schoolAdminId = $row['school_admin_id'];
                $schoolAdminUserSubAccountType = $row['user_sub_account_type'];

                $schoolAdminUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);

                $attendance->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                    $smsText, $contentTitle, $contentText,
                    $hasLargeIcon, $largeIconLink, $notificationHasImage,
                    $notificationImageLink, $schoolAdminUserId, $userIsPrime,
                    $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
            }

            $queryListOfDivisions = "select school_div_id from school_div 
            where school_class_id = $schoolClassId and school_id = $schoolId
            and is_deleted = 0 order by date_created desc;";
            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];

                $queryListOfTeachers = "select teacher_id from class_teacher 
                where school_id = $schoolId and school_div_id = $schoolDivId
                and is_deleted = 0 order by date_created desc;";
                $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                    $teacherId = $row['teacher_id'];
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

                    $attendance->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                        $smsText, $contentTitle, $contentText,
                        $hasLargeIcon, $largeIconLink, $notificationHasImage,
                        $notificationImageLink, $teacherUserId, $userIsPrime,
                        $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function sendSimpleNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                           $smsText, $contentTitle, $contentText,
                                           $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                           $notificationImageLink, $userId, $userIsPrime,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "At";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "attendance";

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

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function sendInBoxNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                          $smsText, $contentTitle, $contentText,
                                          $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "At";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "attendance";
            $notificationType = 3; // inbox-style
            $imageLink = "";
            $bigText = "";
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function sendSimpleStudentGuardianNotification($typeId, $schoolId, $schoolTitle, $sendSms,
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
            $largeIconAbb = "At";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "attendance";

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

    public function sendSimpleStudentGuardianNotificationAndNotice($typeId, $schoolId, $schoolTitle, $sendSms,
                                                                   $smsText, $contentTitle, $contentText,
                                                                   $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                                                   $notificationImageLink, $userId, $userIsPrime,
                                                                   $userPrimeId, $userAccountId, $userSubAccountType,
                                                                   $academicYearEnd)
    {
        try {
            $user = new user();
            $guardian = new guardian();
            $student = new student();
            $notification = new notifications();
            $notice = new notice();
            $subscription = new subscription();
            $schoolAdmin = new schoolAdmin();

            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "At";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $lines = array();
            $groupTag = "attendance";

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

            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $schoolAdminId = $subscription->getMainSchoolAdminIdFromSubscriptionClientId($subscriptionClientId);
            $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
            $schoolAdminUserSubAccountType = $schoolAdmin->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);

            $notifyExpiryDate = new DateTime($academicYearEnd);
            $notifyExpiryDate = $notifyExpiryDate->format('Y-m-d');

            $notifyExpiryTime = new DateTime($academicYearEnd);
            $notifyExpiryTime = $notifyExpiryTime->format('g:i a');

            $notifySentDate = getTodayDate();

            $notifySentTime = new DateTime($notifySentDate);
            $notifySentTime = $notifySentTime->format('g:i a');

            $notifyHasImage = 0;
            $notifyImageLink = "";

            $notice->createIndividualNotice($userPrimeId, $userAccountId, $userSubAccountType, $schoolId,
                $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);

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

                    $notice->createIndividualNotice($guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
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

                    $notice->createIndividualNotice($guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $notice->createIndividualNotice($guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);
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

                    $notice->createIndividualNotice($guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $notice->createIndividualNotice($guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $notice->createIndividualNotice($guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);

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

                    $notice->createIndividualNotice($guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);

                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $notice->createIndividualNotice($guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);

                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $notice->createIndividualNotice($guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);

                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $notice->createIndividualNotice($guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType, $schoolId,
                        $contentTitle, $contentText, $notifyHasImage, $notifyImageLink,
                        $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                        $schoolAdminUserPrimeId, $schoolAdminId, $schoolAdminUserSubAccountType);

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

    public function listOfTeacherAbsentees($userAccountId, $schoolId)
    {
        try {
            $teacher = new teacher();

            if ($teacher->getIsClassTeacherFromTeacherId($userAccountId) > 0) {
                $classTeacher = new classTeacher();
                if ($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                    $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);

                    $student = new student();
                    $division = new division();
                    $holiday = new holiday();
                    $user = new user();
                    $todayDate = getTodayDate();
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $tomorrowDate = $tomorrowDate->format('Y-m-d');
                    $todayDate = $todayDate->format('Y-m-d');
                    $attendanceTaken = 1;
                    $typeDaily = 1;
                    $studentIsPresent = 0;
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

                    $responseListOfAbsentees = array();
                    $responseListOfAbsenteesHeaders = array();

                    array_push($responseListOfAbsenteesHeaders, array(
                        '1' => "Students"
                    ));

                    $isDeleted = 0;
                    $queryListOfDailyAttendanceToday = "select is_deleted, attendance_daily_id from attendance_daily where school_id = $schoolId 
                    and is_deleted = $isDeleted and attendance_time_start >= '$todayDate' and school_div_id = $schoolDivId
                    and attendance_time_end <= '$tomorrowDate' and attendance_taken = $attendanceTaken order by attendance_time_start desc;";
                    $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
                    while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                        $attendanceIsDeleted = $row['is_deleted'];
                        if ($attendanceIsDeleted > 0) {
                        } else {
                            $attendanceDailyId = $row['attendance_daily_id'];
                            $queryListOfStudentsDailyAttendance = "select attendance_daily_student_list_id, student_id,
                            student_is_expected from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId 
                            and student_is_present = $studentIsPresent and is_deleted = $isDeleted order by date_created asc;";
                            $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
                            while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                                $studentId = $row['student_id'];
                                $studentIsExpected = $row['student_is_expected'];
                                $studentName = $student->getStudentNameFromStudentId($studentId);
                                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);

                                $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                                $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag1, $studentId, $schoolId)) {
                                    $attendanceStudentDay1 = "h";
                                    $attendanceStudentDayTag1 = strtotime($attendanceDayTag1);
                                    $attendanceStudentDayTag1 = date('d', $attendanceStudentDayTag1);
                                } else {
                                    $attendanceStudentDay1 = $this->studentDailyAttendanceForDay($studentId, 1);
                                    $attendanceStudentDayTag1 = $this->studentDailyAttendanceForDayTag($studentId, 1);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag2, $studentId, $schoolId)) {
                                    $attendanceStudentDay2 = "h";
                                    $attendanceStudentDayTag2 = strtotime($attendanceDayTag2);
                                    $attendanceStudentDayTag2 = date('d', $attendanceStudentDayTag2);
                                } else {
                                    $attendanceStudentDay2 = $this->studentDailyAttendanceForDay($studentId, 2);
                                    $attendanceStudentDayTag2 = $this->studentDailyAttendanceForDayTag($studentId, 2);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag3, $studentId, $schoolId)) {
                                    $attendanceStudentDay3 = "h";
                                    $attendanceStudentDayTag3 = strtotime($attendanceDayTag3);
                                    $attendanceStudentDayTag3 = date('d', $attendanceStudentDayTag3);
                                } else {
                                    $attendanceStudentDay3 = $this->studentDailyAttendanceForDay($studentId, 3);
                                    $attendanceStudentDayTag3 = $this->studentDailyAttendanceForDayTag($studentId, 3);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag4, $studentId, $schoolId)) {
                                    $attendanceStudentDay4 = "h";
                                    $attendanceStudentDayTag4 = strtotime($attendanceDayTag4);
                                    $attendanceStudentDayTag4 = date('d', $attendanceStudentDayTag4);
                                } else {
                                    $attendanceStudentDay4 = $this->studentDailyAttendanceForDay($studentId, 4);
                                    $attendanceStudentDayTag4 = $this->studentDailyAttendanceForDayTag($studentId, 4);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag5, $studentId, $schoolId)) {
                                    $attendanceStudentDay5 = "h";
                                    $attendanceStudentDayTag5 = strtotime($attendanceDayTag5);
                                    $attendanceStudentDayTag5 = date('d', $attendanceStudentDayTag5);
                                } else {
                                    $attendanceStudentDay5 = $this->studentDailyAttendanceForDay($studentId, 5);
                                    $attendanceStudentDayTag5 = $this->studentDailyAttendanceForDayTag($studentId, 5);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag6, $studentId, $schoolId)) {
                                    $attendanceStudentDay6 = "h";
                                    $attendanceStudentDayTag6 = strtotime($attendanceDayTag6);
                                    $attendanceStudentDayTag6 = date('d', $attendanceStudentDayTag6);
                                } else {
                                    $attendanceStudentDay6 = $this->studentDailyAttendanceForDay($studentId, 6);
                                    $attendanceStudentDayTag6 = $this->studentDailyAttendanceForDayTag($studentId, 6);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag7, $studentId, $schoolId)) {
                                    $attendanceStudentDay7 = "h";
                                    $attendanceStudentDayTag7 = strtotime($attendanceDayTag7);
                                    $attendanceStudentDayTag7 = date('d', $attendanceStudentDayTag7);
                                } else {
                                    $attendanceStudentDay7 = $this->studentDailyAttendanceForDay($studentId, 7);
                                    $attendanceStudentDayTag7 = $this->studentDailyAttendanceForDayTag($studentId, 7);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag8, $studentId, $schoolId)) {
                                    $attendanceStudentDay8 = "h";
                                    $attendanceStudentDayTag8 = strtotime($attendanceDayTag8);
                                    $attendanceStudentDayTag8 = date('d', $attendanceStudentDayTag8);
                                } else {
                                    $attendanceStudentDay8 = $this->studentDailyAttendanceForDay($studentId, 8);
                                    $attendanceStudentDayTag8 = $this->studentDailyAttendanceForDayTag($studentId, 8);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag9, $studentId, $schoolId)) {
                                    $attendanceStudentDay9 = "h";
                                    $attendanceStudentDayTag9 = strtotime($attendanceDayTag9);
                                    $attendanceStudentDayTag9 = date('d', $attendanceStudentDayTag9);
                                } else {
                                    $attendanceStudentDay9 = $this->studentDailyAttendanceForDay($studentId, 9);
                                    $attendanceStudentDayTag9 = $this->studentDailyAttendanceForDayTag($studentId, 9);
                                }

                                if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag10, $studentId, $schoolId)) {
                                    $attendanceStudentDay10 = "h";
                                    $attendanceStudentDayTag10 = strtotime($attendanceDayTag10);
                                    $attendanceStudentDayTag10 = date('d', $attendanceStudentDayTag10);
                                } else {
                                    $attendanceStudentDay10 = $this->studentDailyAttendanceForDay($studentId, 10);
                                    $attendanceStudentDayTag10 = $this->studentDailyAttendanceForDayTag($studentId, 10);
                                }

                                array_push($responseListOfAbsentees, array(
                                    '1' => $attendanceStudentDay1,
                                    '2' => $attendanceStudentDay2,
                                    '3' => $attendanceStudentDay3,
                                    '4' => $attendanceStudentDay4,
                                    '5' => $attendanceStudentDay5,
                                    '6' => $attendanceStudentDay6,
                                    '7' => $attendanceStudentDay7,
                                    '8' => $attendanceStudentDay8,
                                    '9' => $attendanceStudentDay9,
                                    'a' => $attendanceStudentDay10,

                                    'b' => $attendanceStudentDayTag1,
                                    'c' => $attendanceStudentDayTag2,
                                    'd' => $attendanceStudentDayTag3,
                                    'e' => $attendanceStudentDayTag4,
                                    'f' => $attendanceStudentDayTag5,
                                    'g' => $attendanceStudentDayTag6,
                                    'h' => $attendanceStudentDayTag7,
                                    'i' => $attendanceStudentDayTag8,
                                    'j' => $attendanceStudentDayTag9,
                                    'k' => $attendanceStudentDayTag10,

                                    'l' => $studentName,
                                    'm' => $divisionName,
                                    'n' => $studentAbb,
                                    'o' => $studentHasImage,
                                    'p' => $studentImageLink,
                                    'q' => $studentUserSubAccountType,
                                    'r' => $studentUserPrimeId,
                                    's' => $studentId,
                                    't' => $studentIsOnline,
                                    'u' => $typeDaily,
                                    'v' => $studentIsExpected,
                                    'w' => $studentRollNumber,

                                    'x' => "Students",
                                    'y' => $attendanceDailyId
                                ));
                            }
                        }
                    }


                    function compare_name($a, $b)
                    {
                        return strnatcmp($a['l'], $b['l']);
                    }

                    usort($responseListOfAbsentees, 'compare_name');

                    if (isset($responseListOfAbsentees)
                        && (isset($responseListOfAbsenteesHeaders))
                    ) {
                        $json = array('list_of_absentees' => $responseListOfAbsentees,
                            'headers' => $responseListOfAbsenteesHeaders
                        );
                        return $json;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolAbsentees($schoolId)
    {
        try {
            $student = new student();
            $division = new division();
            $holiday = new holiday();
            $user = new user();
            $employee = new employees();
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $tomorrowDate = $todayDate;
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d');
            $todayDate = $todayDate->format('Y-m-d');
            $attendanceTaken = 1;
            $typeDaily = 1;
            $studentIsPresent = 0;
            $isLive = 1;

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

            $responseListOfAbsentees = array();
            $responseListOfAbsenteesHeaders = array();

            array_push($responseListOfAbsenteesHeaders, array(
                '1' => "Students"
            ));

            array_push($responseListOfAbsenteesHeaders, array(
                '1' => "Employees"
            ));

            $isDeleted = 0;
            $queryListOfDailyAttendanceToday = "select is_deleted, attendance_daily_id from attendance_daily where school_id = $schoolId 
            and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
            and attendance_time_end <= '$tomorrowDate' and attendance_taken = $attendanceTaken order by attendance_time_start desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $attendanceIsDeleted = $row['is_deleted'];
                if ($attendanceIsDeleted > 0) {
                } else {
                    $attendanceDailyId = $row['attendance_daily_id'];
                    $queryListOfStudentsDailyAttendance = "select attendance_daily_student_list_id, student_id,
                    student_is_expected from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId 
                    and student_is_present = $studentIsPresent and is_deleted = $isDeleted order by date_created asc;";
                    $resultListOfStudentsDailyAttendance = mysqli_query($this->con, $queryListOfStudentsDailyAttendance);
                    while ($row = mysqli_fetch_array($resultListOfStudentsDailyAttendance)) {
                        $studentId = $row['student_id'];
                        $studentIsExpected = $row['student_is_expected'];
                        $studentName = $student->getStudentNameFromStudentId($studentId);
                        $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                        $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                        $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                        $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);

                        $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                        $studentIsOnline = $user->getUserOnlineFromUserId($studentUserId);

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag1, $studentId, $schoolId)) {
                            $attendanceStudentDay1 = "h";
                            $attendanceStudentDayTag1 = strtotime($attendanceDayTag1);
                            $attendanceStudentDayTag1 = date('d', $attendanceStudentDayTag1);
                        } else {
                            $attendanceStudentDay1 = $this->studentDailyAttendanceForDay($studentId, 1);
                            $attendanceStudentDayTag1 = $this->studentDailyAttendanceForDayTag($studentId, 1);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag2, $studentId, $schoolId)) {
                            $attendanceStudentDay2 = "h";
                            $attendanceStudentDayTag2 = strtotime($attendanceDayTag2);
                            $attendanceStudentDayTag2 = date('d', $attendanceStudentDayTag2);
                        } else {
                            $attendanceStudentDay2 = $this->studentDailyAttendanceForDay($studentId, 2);
                            $attendanceStudentDayTag2 = $this->studentDailyAttendanceForDayTag($studentId, 2);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag3, $studentId, $schoolId)) {
                            $attendanceStudentDay3 = "h";
                            $attendanceStudentDayTag3 = strtotime($attendanceDayTag3);
                            $attendanceStudentDayTag3 = date('d', $attendanceStudentDayTag3);
                        } else {
                            $attendanceStudentDay3 = $this->studentDailyAttendanceForDay($studentId, 3);
                            $attendanceStudentDayTag3 = $this->studentDailyAttendanceForDayTag($studentId, 3);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag4, $studentId, $schoolId)) {
                            $attendanceStudentDay4 = "h";
                            $attendanceStudentDayTag4 = strtotime($attendanceDayTag4);
                            $attendanceStudentDayTag4 = date('d', $attendanceStudentDayTag4);
                        } else {
                            $attendanceStudentDay4 = $this->studentDailyAttendanceForDay($studentId, 4);
                            $attendanceStudentDayTag4 = $this->studentDailyAttendanceForDayTag($studentId, 4);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag5, $studentId, $schoolId)) {
                            $attendanceStudentDay5 = "h";
                            $attendanceStudentDayTag5 = strtotime($attendanceDayTag5);
                            $attendanceStudentDayTag5 = date('d', $attendanceStudentDayTag5);
                        } else {
                            $attendanceStudentDay5 = $this->studentDailyAttendanceForDay($studentId, 5);
                            $attendanceStudentDayTag5 = $this->studentDailyAttendanceForDayTag($studentId, 5);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag6, $studentId, $schoolId)) {
                            $attendanceStudentDay6 = "h";
                            $attendanceStudentDayTag6 = strtotime($attendanceDayTag6);
                            $attendanceStudentDayTag6 = date('d', $attendanceStudentDayTag6);
                        } else {
                            $attendanceStudentDay6 = $this->studentDailyAttendanceForDay($studentId, 6);
                            $attendanceStudentDayTag6 = $this->studentDailyAttendanceForDayTag($studentId, 6);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag7, $studentId, $schoolId)) {
                            $attendanceStudentDay7 = "h";
                            $attendanceStudentDayTag7 = strtotime($attendanceDayTag7);
                            $attendanceStudentDayTag7 = date('d', $attendanceStudentDayTag7);
                        } else {
                            $attendanceStudentDay7 = $this->studentDailyAttendanceForDay($studentId, 7);
                            $attendanceStudentDayTag7 = $this->studentDailyAttendanceForDayTag($studentId, 7);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag8, $studentId, $schoolId)) {
                            $attendanceStudentDay8 = "h";
                            $attendanceStudentDayTag8 = strtotime($attendanceDayTag8);
                            $attendanceStudentDayTag8 = date('d', $attendanceStudentDayTag8);
                        } else {
                            $attendanceStudentDay8 = $this->studentDailyAttendanceForDay($studentId, 8);
                            $attendanceStudentDayTag8 = $this->studentDailyAttendanceForDayTag($studentId, 8);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag9, $studentId, $schoolId)) {
                            $attendanceStudentDay9 = "h";
                            $attendanceStudentDayTag9 = strtotime($attendanceDayTag9);
                            $attendanceStudentDayTag9 = date('d', $attendanceStudentDayTag9);
                        } else {
                            $attendanceStudentDay9 = $this->studentDailyAttendanceForDay($studentId, 9);
                            $attendanceStudentDayTag9 = $this->studentDailyAttendanceForDayTag($studentId, 9);
                        }

                        if ($holiday->getStudentHasHolidayFromDate($attendanceDayTag10, $studentId, $schoolId)) {
                            $attendanceStudentDay10 = "h";
                            $attendanceStudentDayTag10 = strtotime($attendanceDayTag10);
                            $attendanceStudentDayTag10 = date('d', $attendanceStudentDayTag10);
                        } else {
                            $attendanceStudentDay10 = $this->studentDailyAttendanceForDay($studentId, 10);
                            $attendanceStudentDayTag10 = $this->studentDailyAttendanceForDayTag($studentId, 10);
                        }

                        array_push($responseListOfAbsentees, array(
                            '1' => $attendanceStudentDay1,
                            '2' => $attendanceStudentDay2,
                            '3' => $attendanceStudentDay3,
                            '4' => $attendanceStudentDay4,
                            '5' => $attendanceStudentDay5,
                            '6' => $attendanceStudentDay6,
                            '7' => $attendanceStudentDay7,
                            '8' => $attendanceStudentDay8,
                            '9' => $attendanceStudentDay9,
                            'a' => $attendanceStudentDay10,

                            'b' => $attendanceStudentDayTag1,
                            'c' => $attendanceStudentDayTag2,
                            'd' => $attendanceStudentDayTag3,
                            'e' => $attendanceStudentDayTag4,
                            'f' => $attendanceStudentDayTag5,
                            'g' => $attendanceStudentDayTag6,
                            'h' => $attendanceStudentDayTag7,
                            'i' => $attendanceStudentDayTag8,
                            'j' => $attendanceStudentDayTag9,
                            'k' => $attendanceStudentDayTag10,

                            'l' => $studentName,
                            'm' => $divisionName,
                            'n' => $studentAbb,
                            'o' => $studentHasImage,
                            'p' => $studentImageLink,
                            'q' => $studentUserSubAccountType,
                            'r' => $studentUserPrimeId,
                            's' => $studentId,
                            't' => $studentIsOnline,
                            'u' => $typeDaily,
                            'v' => $studentIsExpected,
                            'w' => $studentRollNumber,

                            'x' => "Students",
                            'y' => $attendanceDailyId
                        ));
                    }
                }
            }

            $queryListOfDailyAttendanceToday = "select is_deleted,employee_attendance_daily_id 
            from employee_attendance_daily where school_id = $schoolId and is_deleted = $isDeleted 
            and employee_attendance_daily.attendance_date = '$todayDate'
            and attendance_taken = $attendanceTaken order by date_created desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $attendanceIsDeleted = $row['is_deleted'];
                if ($attendanceIsDeleted > 0) {
                    /* Do Nothing*/
                } else {
                    $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                    $queryListOfEmployeesDailyAttendance = "select is_live, employee_id, is_expected from employee_list_daily_attendance 
                    where employee_attendance_daily_id = $employeeAttendanceDailyId 
                    and is_deleted = $isDeleted and is_live = $isLive order by date_created asc;";
                    $resultListOfEmployeesDailyAttendance = mysqli_query($this->con, $queryListOfEmployeesDailyAttendance);
                    while ($row = mysqli_fetch_array($resultListOfEmployeesDailyAttendance)) {
                        $isLive = $row['is_live']; /* Shift has started - set pending to 1 once is_live = 1 */
                        if ($isLive > 0) {
                            $employeeId = $row['employee_id'];
                            $employeeUserPrimeId = $employee->getUserPrimeIdFromEmployeeId($employeeId);
                            $employeeUserAccountId = $employee->getUserAccountIdFromEmployeeId($employeeId);
                            $employeeUserSubAccountType = $employee->getUserSubAccountTypeFromEmployeeId($employeeId);
                            $isExpected = $row['is_expected'];
                            $employeeName = $user->getOfficialUserName($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                            $employeeHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                            $employeeImageLink = $user->getOfficialUserPic($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);
                            $employeeAbb = $user->getOfficialUserAbb($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                            $employeeUserId = $user->getUserIdFromPrimeId($employeeUserPrimeId);
                            $employeeIsOnline = $user->getUserOnlineFromUserId($employeeUserId);
                            $employeeJobTitle = $employee->getJobTitleFromEmployeeUserDetails($employeeUserAccountId, $employeeUserSubAccountType);

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag1, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay1 = "h";
                                $attendanceEmployeeDayTag1 = strtotime($attendanceDayTag1);
                                $attendanceEmployeeDayTag1 = date('d', $attendanceEmployeeDayTag1);
                            } else {
                                $attendanceEmployeeDay1 = $this->employeeDailyAttendanceForDay($employeeId, 1);
                                $attendanceEmployeeDayTag1 = $this->employeeDailyAttendanceForDayTag($employeeId, 1);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag2, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay2 = "h";
                                $attendanceEmployeeDayTag2 = strtotime($attendanceDayTag2);
                                $attendanceEmployeeDayTag2 = date('d', $attendanceEmployeeDayTag2);
                            } else {
                                $attendanceEmployeeDay2 = $this->employeeDailyAttendanceForDay($employeeId, 2);
                                $attendanceEmployeeDayTag2 = $this->employeeDailyAttendanceForDayTag($employeeId, 2);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag3, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay3 = "h";
                                $attendanceEmployeeDayTag3 = strtotime($attendanceDayTag3);
                                $attendanceEmployeeDayTag3 = date('d', $attendanceEmployeeDayTag3);
                            } else {
                                $attendanceEmployeeDay3 = $this->employeeDailyAttendanceForDay($employeeId, 3);
                                $attendanceEmployeeDayTag3 = $this->employeeDailyAttendanceForDayTag($employeeId, 3);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag4, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay4 = "h";
                                $attendanceEmployeeDayTag4 = strtotime($attendanceDayTag4);
                                $attendanceEmployeeDayTag4 = date('d', $attendanceEmployeeDayTag4);
                            } else {
                                $attendanceEmployeeDay4 = $this->employeeDailyAttendanceForDay($employeeId, 4);
                                $attendanceEmployeeDayTag4 = $this->employeeDailyAttendanceForDayTag($employeeId, 4);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag5, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay5 = "h";
                                $attendanceEmployeeDayTag5 = strtotime($attendanceDayTag5);
                                $attendanceEmployeeDayTag5 = date('d', $attendanceEmployeeDayTag5);
                            } else {
                                $attendanceEmployeeDay5 = $this->employeeDailyAttendanceForDay($employeeId, 5);
                                $attendanceEmployeeDayTag5 = $this->employeeDailyAttendanceForDayTag($employeeId, 5);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag6, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay6 = "h";
                                $attendanceEmployeeDayTag6 = strtotime($attendanceDayTag6);
                                $attendanceEmployeeDayTag6 = date('d', $attendanceEmployeeDayTag6);
                            } else {
                                $attendanceEmployeeDay6 = $this->employeeDailyAttendanceForDay($employeeId, 6);
                                $attendanceEmployeeDayTag6 = $this->employeeDailyAttendanceForDayTag($employeeId, 6);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag7, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay7 = "h";
                                $attendanceEmployeeDayTag7 = strtotime($attendanceDayTag7);
                                $attendanceEmployeeDayTag7 = date('d', $attendanceEmployeeDayTag7);
                            } else {
                                $attendanceEmployeeDay7 = $this->employeeDailyAttendanceForDay($employeeId, 7);
                                $attendanceEmployeeDayTag7 = $this->employeeDailyAttendanceForDayTag($employeeId, 7);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag8, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay8 = "h";
                                $attendanceEmployeeDayTag8 = strtotime($attendanceDayTag8);
                                $attendanceEmployeeDayTag8 = date('d', $attendanceEmployeeDayTag8);
                            } else {
                                $attendanceEmployeeDay8 = $this->employeeDailyAttendanceForDay($employeeId, 8);
                                $attendanceEmployeeDayTag8 = $this->employeeDailyAttendanceForDayTag($employeeId, 8);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag9, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay9 = "h";
                                $attendanceEmployeeDayTag9 = strtotime($attendanceDayTag9);
                                $attendanceEmployeeDayTag9 = date('d', $attendanceEmployeeDayTag9);
                            } else {
                                $attendanceEmployeeDay9 = $this->employeeDailyAttendanceForDay($employeeId, 9);
                                $attendanceEmployeeDayTag9 = $this->employeeDailyAttendanceForDayTag($employeeId, 9);
                            }

                            if ($holiday->getUserHasHolidayFromDate($attendanceDayTag10, $employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType)) {
                                $attendanceEmployeeDay10 = "h";
                                $attendanceEmployeeDayTag10 = strtotime($attendanceDayTag10);
                                $attendanceEmployeeDayTag10 = date('d', $attendanceEmployeeDayTag10);
                            } else {
                                $attendanceEmployeeDay10 = $this->employeeDailyAttendanceForDay($employeeId, 10);
                                $attendanceEmployeeDayTag10 = $this->employeeDailyAttendanceForDayTag($employeeId, 10);
                            }

                            array_push($responseListOfAbsentees, array(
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

                                'b' => $attendanceEmployeeDayTag1,
                                'c' => $attendanceEmployeeDayTag2,
                                'd' => $attendanceEmployeeDayTag3,
                                'e' => $attendanceEmployeeDayTag4,
                                'f' => $attendanceEmployeeDayTag5,
                                'g' => $attendanceEmployeeDayTag6,
                                'h' => $attendanceEmployeeDayTag7,
                                'i' => $attendanceEmployeeDayTag8,
                                'j' => $attendanceEmployeeDayTag9,
                                'k' => $attendanceEmployeeDayTag10,

                                'l' => $employeeName,
                                'm' => $employeeJobTitle,
                                'n' => $employeeAbb,
                                'o' => $employeeHasImage,
                                'p' => $employeeImageLink,
                                'q' => $employeeUserSubAccountType,
                                'r' => $employeeUserPrimeId,
                                's' => $employeeId,
                                't' => $employeeIsOnline,
                                'u' => $typeDaily,
                                'v' => $isExpected,
                                'w' => "",

                                'x' => "Employees",
                                'y' => $employeeAttendanceDailyId
                            ));
                        }
                    }
                }
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['l'], $b['l']);
            }

            usort($responseListOfAbsentees, 'compare_name');

            if (isset($responseListOfAbsentees)
                && (isset($responseListOfAbsenteesHeaders))
            ) {
                $json = array('list_of_absentees' => $responseListOfAbsentees,
                    'headers' => $responseListOfAbsenteesHeaders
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

    private function getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_taken FROM employee_attendance_daily WHERE employee_attendance_daily_id = ?;");
            $stmt->bind_param("i", $employeeAttendanceDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceTaken);
                $stmt->fetch();
                $stmt->close();
                return $attendanceTaken;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAttendanceTakenFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_taken FROM employee_attendance_hourly WHERE employee_attendance_hourly_id = ?;");
            $stmt->bind_param("i", $employeeAttendanceHourlyId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceTaken);
                $stmt->fetch();
                $stmt->close();
                return $attendanceTaken;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function todayAttendanceEmployee($schoolId, $employeeId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*
         * 0 - Absent
         * 1 - Present
         * 2 - Late
         * 3 - Not Taken
         * */

        $todayDate = getTodayDate();
        $numberOfHours = 0;

        try {
            $isDeleted = 0;
            $holiday = new holiday();
            $attendance = new attendance();

            $responseListOfTodaysAttendance = array();

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($isHoliday) {
            } else {
                $employDailyAttendanceId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $todayDate);

                $queryListOfTodaysAttendance = "select is_present, is_late, is_live, is_pending, attendance_hour 
                from employee_list_hourly_attendance where is_deleted = $isDeleted and employee_id = $employeeId and 
                employee_list_daily_attendance_id = $employDailyAttendanceId order by attendance_hour asc;";
                $resultListOfTodaysAttendance = mysqli_query($this->con, $queryListOfTodaysAttendance);
                $periodNumber = 1;
                while ($row = mysqli_fetch_array($resultListOfTodaysAttendance)) {
                    $isPresent = $row['is_present'];
                    $isLate = $row['is_late'];
                    $isPending = $row['is_pending'];
                    $isLive = $row['is_live'];
                    $attendanceHour = $row['attendance_hour'];

                    if ($isPending > 0) {
                        $lectureState = 0;
                    } else {
                        if ($isLive > 0) {
                            $lectureState = 1;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    if ($isPending == 0) {
                        if ($isPresent > 0) {
                            if ($isLate > 0) {
                                $employeeAttendance = 2;
                            } else {
                                $employeeAttendance = 1;
                            }
                        } else {
                            $employeeAttendance = 0;
                        }
                        array_push($responseListOfTodaysAttendance, array(
                            '1' => $periodNumber,
                            '2' => $employeeAttendance,
                            '3' => $lectureState
                        ));
                    } else {
                        array_push($responseListOfTodaysAttendance, array(
                            '1' => $attendanceHour, // lecture_number
                            '2' => 3, // lecture_attendance
                            '3' => $lectureState // lecture_state
                        ));
                    }
                    $numberOfHours++;
                }
            }

            $checkInActive = $this->verifyCheckInActive($schoolId, $userPrimeId,
                $userAccountId, $userSubAccountType);

            $isActive = $checkInActive['is_active'];
            if (is_bool($isActive)) {
                if ($isActive) {
                    $isActive = 1;
                } else {
                    $isActive = 0;
                }
            }
            $checkInType = $checkInActive['check_in_type'];
            $checkInId = $checkInActive['check_in_id'];
            $message = $checkInActive['message'];

            $result = array(
                '1' => $numberOfHours,
                '2' => $responseListOfTodaysAttendance, // t_and_a_attendance_lectures
                '3' => $isActive,
                '4' => $checkInType,
                '5' => $checkInId,
                '6' => $message
            );
            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function weeksAttendanceEmployee($schoolId, $employeeId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $attendance = new attendance();
        $holiday = new holiday();

        $responseListOfWeeksAttendance = array();

        $year = getTodayDate();
        $year = new DateTime($year);
        $year = $year->format('Y');

        $week = getTodayDate();
        $week = new DateTime($week);
        $week = $week->format('W');

        $dateMonday = getTodayDate();
        $dateMonday = new DateTime($dateMonday);
        $dateMonday->setISODate($year, $week, 1);
        $dateMonday = $dateMonday->format("Y-m-d");

        $dateTuesday = getTodayDate();
        $dateTuesday = new DateTime($dateTuesday);
        $dateTuesday->setISODate($year, $week, 2);
        $dateTuesday = $dateTuesday->format("Y-m-d");

        $dateWednesday = getTodayDate();
        $dateWednesday = new DateTime($dateWednesday);
        $dateWednesday->setISODate($year, $week, 3);
        $dateWednesday = $dateWednesday->format("Y-m-d");

        $dateThursday = getTodayDate();
        $dateThursday = new DateTime($dateThursday);
        $dateThursday->setISODate($year, $week, 4);
        $dateThursday = $dateThursday->format("Y-m-d");

        $dateFriday = getTodayDate();
        $dateFriday = new DateTime($dateFriday);
        $dateFriday->setISODate($year, $week, 5);
        $dateFriday = $dateFriday->format("Y-m-d");

        $dateSaturday = getTodayDate();
        $dateSaturday = new DateTime($dateSaturday);
        $dateSaturday->setISODate($year, $week, 6);
        $dateSaturday = $dateSaturday->format("Y-m-d");

        $dateSunday = getTodayDate();
        $dateSunday = new DateTime($dateSunday);
        $dateSunday->setISODate($year, $week, 7);
        $dateSunday = $dateSunday->format("Y-m-d");

        $employeeAttendanceMondayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateMonday);
        $employeeAttendanceTuesdayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateTuesday);
        $employeeAttendanceWednesdayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateWednesday);
        $employeeAttendanceThursdayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateThursday);
        $employeeAttendanceFridayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateFriday);
        $employeeAttendanceSaturdayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateSaturday);
        $employeeAttendanceSundayId = $attendance->getEmployeeAttendanceDailyIdFromSchoolIdAndDate($schoolId, $dateSunday);

        /*Monday*/
        $dayNumberMonday = new DateTime($dateMonday);
        $dayNumberMonday = $dayNumberMonday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateMonday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberMonday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceMondayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberMonday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceMondayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceMondayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceMondayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberMonday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberMonday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberMonday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberMonday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }


        /*Tuesday*/
        $dayNumberTuesday = new DateTime($dateTuesday);
        $dayNumberTuesday = $dayNumberTuesday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateTuesday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberTuesday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceTuesdayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberTuesday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceTuesdayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceTuesdayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceTuesdayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberTuesday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberTuesday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberTuesday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberTuesday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }


        /*Wednesday*/
        $dayNumberWednesday = new DateTime($dateWednesday);
        $dayNumberWednesday = $dayNumberWednesday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateWednesday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberWednesday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceWednesdayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberWednesday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceWednesdayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceWednesdayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceWednesdayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberWednesday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberWednesday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberWednesday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberWednesday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }


        /*Thursday*/
        $dayNumberThursday = new DateTime($dateThursday);
        $dayNumberThursday = $dayNumberThursday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateThursday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberThursday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceThursdayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberThursday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceThursdayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceThursdayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceThursdayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberThursday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberThursday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberThursday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberThursday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }


        /*Friday*/
        $dayNumberFriday = new DateTime($dateFriday);
        $dayNumberFriday = $dayNumberFriday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateFriday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberFriday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceFridayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberFriday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceFridayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceFridayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceFridayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberFriday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberFriday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberFriday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberFriday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }


        /*Saturday*/
        $dayNumberSaturday = new DateTime($dateSaturday);
        $dayNumberSaturday = $dayNumberSaturday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateSaturday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberSaturday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceSaturdayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberSaturday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceSaturdayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceSaturdayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceSaturdayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberSaturday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberSaturday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberSaturday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberSaturday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }


        /*Sunday*/
        $dayNumberSunday = new DateTime($dateSunday);
        $dayNumberSunday = $dayNumberSunday->format('d');
        if ($holiday->getUserHasJustHolidayNoLeaveFromDate($dateSunday, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
            /*Holiday*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberSunday, // day_number
                '2' => 2, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($employeeAttendanceSundayId == null) {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberSunday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        } else if ($this->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceSundayId)) {
            $attendanceTaken = $this->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceSundayId);
            if ($attendanceTaken > 0) {
                $employeeListDailyAttendanceId = $this->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceSundayId);
                $employeeIsPresent = $this->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                if ($employeeIsPresent > 0) {
                    /*Present*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberSunday, // day_number
                        '2' => 0, // day_state
                        '3' => 1 // attendance_state
                    ));
                } else {
                    /*Absent*/
                    array_push($responseListOfWeeksAttendance, array(
                        '1' => $dayNumberSunday, // day_number
                        '2' => 0, // day_state
                        '3' => 0 // attendance_state
                    ));
                }
            } else {
                /*Not taken or Future*/
                array_push($responseListOfWeeksAttendance, array(
                    '1' => $dayNumberSunday, // day_number
                    '2' => 1, // day_state
                    '3' => 1 // attendance_state
                ));
            }
        } else {
            /*Not taken or Future*/
            array_push($responseListOfWeeksAttendance, array(
                '1' => $dayNumberSunday, // day_number
                '2' => 1, // day_state
                '3' => 1 // attendance_state
            ));
        }

        $result = array(
            '1' => $responseListOfWeeksAttendance, // t_and_a_weeks_attendance
        );

        return $result;
    }

    private function getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_attendance_daily_id = ? AND employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeAttendanceDailyId, $employeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeListDailyAttendanceId);
                $stmt->fetch();
                $stmt->close();
                return $employeeListDailyAttendanceId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setBreakAttendanceOfStudentsFromAttendanceDailyId($attendanceDailyId)
    {
        $isDeleted = 0;
        $timetableId = $this->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

        $queryListOfTimetableDaily = "select timetable_daily_id from timetable_daily where is_deleted = $isDeleted 
            and timetable_id = $timetableId and is_break = 1 order by date_modified asc;";
        $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
        while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
            $timetableDailyIdId = $row['timetable_daily_id'];

            $queryListOfPeriodAttendance = "select attendance_period_id from attendance_period
                where is_deleted = $isDeleted and timetable_daily_id = $timetableDailyIdId order by date_modified asc;";
            $resultListOfPeriodAttendance = mysqli_query($this->con, $queryListOfPeriodAttendance);
            while ($row = mysqli_fetch_array($resultListOfPeriodAttendance)) {
                $attendancePeriodId = $row['attendance_period_id'];

                $queryListOfStudentsOfDailyAttendance = "select student_id, student_is_present from attendance_daily_student_list 
                    where is_deleted = $isDeleted and attendance_daily_id = $attendanceDailyId order by date_modified asc;";
                $resultListOfStudentsOfDailyAttendance = mysqli_query($this->con, $queryListOfStudentsOfDailyAttendance);
                while ($row = mysqli_fetch_array($resultListOfStudentsOfDailyAttendance)) {
                    $studentId = $row['student_id'];
                    $isPresent = $row['student_is_present'];

                    $queryListOfStudentsOfPeriodAttendance = "select attendance_period_student_list_id from attendance_period_student_list
                        where is_deleted = $isDeleted and attendance_period_id = $attendancePeriodId and student_id = $studentId 
                        order by date_modified asc;";
                    $resultListOfStudentsOfPeriodAttendance = mysqli_query($this->con, $queryListOfStudentsOfPeriodAttendance);
                    while ($row = mysqli_fetch_array($resultListOfStudentsOfPeriodAttendance)) {
                        $attendancePeriodStudentListId = $row['attendance_period_student_list_id'];
                        $this->setStudentIsPresentFromAttendancePeriodStudentListId($isPresent, $attendancePeriodStudentListId);
                    }
                }
            }
        }
    }

    private function getLastShiftOverNotificationDate($employeeUserAccountId, $employeeUserAccountType)
    {
        $dateCreated = "";
        switch ($employeeUserAccountType) {
            case "staff": {
                $queryListOfLastNotification = "select date_created from notifications_staff
                        where staff_id = $employeeUserAccountId and type_id = 'shift_over' order by date_created desc limit 1;";
                $resultListOfLastNotification = mysqli_query($this->con, $queryListOfLastNotification);
                while ($row = mysqli_fetch_array($resultListOfLastNotification)) {
                    $dateCreated = $row['date_created'];
                }
            }
                break;

            case "principal": {
                $queryListOfLastNotification = "select date_created from notifications_principals
                        where principal_id = $employeeUserAccountId and type_id = 'shift_over' order by date_created desc limit 1;";
                $resultListOfLastNotification = mysqli_query($this->con, $queryListOfLastNotification);
                while ($row = mysqli_fetch_array($resultListOfLastNotification)) {
                    $dateCreated = $row['date_created'];
                }
            }
                break;

            case "teacher": {
                $queryListOfLastNotification = "select date_created from notifications_teachers
                        where teacher_id = $employeeUserAccountId and type_id = 'shift_over' order by date_created desc limit 1;";
                $resultListOfLastNotification = mysqli_query($this->con, $queryListOfLastNotification);
                while ($row = mysqli_fetch_array($resultListOfLastNotification)) {
                    $dateCreated = $row['date_created'];
                }
            }
                break;
        }

        return $dateCreated;
    }

    public function getLastSchoolOverNotificationDate($studentId)
    {
        $dateCreated = "";
        $queryListOfLastNotification = "select date_created from notifications_students
                        where student_id = $studentId and type_id = 'school_is_over' 
                        order by date_created desc limit 1;";
        $resultListOfLastNotification = mysqli_query($this->con, $queryListOfLastNotification);
        while ($row = mysqli_fetch_array($resultListOfLastNotification)) {
            $dateCreated = $row['date_created'];
        }
        return $dateCreated;
    }

    private function getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list 
            WHERE attendance_period_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $attendancePeriodId, $isDeleted);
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

    private function getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $isPresent = 1;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list 
            WHERE attendance_period_id = ? AND is_deleted = ? AND student_is_present = ?;");
            $stmt->bind_param("iii", $attendancePeriodId, $isDeleted, $isPresent);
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

    public function getEmployeeAttendanceTotalBetweenTwoDates($attendanceStartDate, $attendanceEndDate, $employeeId)
    {
        $incrementer = 0;
        $isDeleted = 0;

        $queryListOfEmployeePerformanceReviews = "SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            where employee_id = $employeeId and attendance_for_date >= '$attendanceStartDate' 
            and attendance_for_date < '$attendanceEndDate' and is_deleted = $isDeleted ORDER BY date_created DESC;";
        $resultListOfEmployeePerformanceReviews = mysqli_query($this->con, $queryListOfEmployeePerformanceReviews);
        while ($row = mysqli_fetch_array($resultListOfEmployeePerformanceReviews)) {
            $incrementer++;
        }

        return $incrementer;
    }

    public function getEmployeeAttendancePresentBetweenTwoDates($attendanceStartDate, $attendanceEndDate, $employeeId)
    {
        $incrementer = 0;
        $isDeleted = 0;
        $isPresent = 1;

        $queryListOfEmployeePerformanceReviews = "SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            where employee_id = $employeeId and attendance_for_date >= '$attendanceStartDate' 
            and attendance_for_date < '$attendanceEndDate' and is_deleted = $isDeleted and is_present = $isPresent
            ORDER BY date_created DESC;";
        $resultListOfEmployeePerformanceReviews = mysqli_query($this->con, $queryListOfEmployeePerformanceReviews);
        while ($row = mysqli_fetch_array($resultListOfEmployeePerformanceReviews)) {
            $incrementer++;
        }

        return $incrementer;
    }

    public function getNumberOfPendingAttendanceDailyFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            $tomorrowDate = $todayDate;

            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $iterator = 0;
            $queryListOfAttendance = "select attendance_daily_id from attendance_daily where school_id = $schoolId 
            and is_deleted = 0 and attendance_taken = 0 and attendance_time_start >= '$todayDate' 
            and attendance_time_end < '$tomorrowDate';";
            $resultListOfAttendance = mysqli_query($this->con, $queryListOfAttendance);
            while ($row = mysqli_fetch_array($resultListOfAttendance)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPendingAttendanceLectureFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            $tomorrowDate = $todayDate;

            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $iterator = 0;
            $queryListOfAttendance = "select attendance_period_id from attendance_period where school_id = $schoolId 
            and is_deleted = 0 and attendance_taken = 0 and attendance_time_start >= '$todayDate' 
            and attendance_time_end < '$tomorrowDate';";
            $resultListOfAttendance = mysqli_query($this->con, $queryListOfAttendance);
            while ($row = mysqli_fetch_array($resultListOfAttendance)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPendingAttendanceDailyEmployeesFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();

            $iterator = 0;
            $queryListOfAttendance = "select attendance_total from employee_attendance_daily where school_id = $schoolId 
            and is_deleted = 0 and attendance_taken = 0 and  attendance_date <= '$todayDate';";
            $resultListOfAttendance = mysqli_query($this->con, $queryListOfAttendance);
            while ($row = mysqli_fetch_array($resultListOfAttendance)) {
                $attendanceTotal = $row['attendance_total'];
                $iterator = $attendanceTotal + $iterator;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPendingAttendanceHourlyEmployeesFromSchoolId($schoolId)
    {
        try {
            $todayDate = getServerTimeComplete();

            $iterator = 0;
            $queryListOfAttendance = "select attendance_total from employee_attendance_hourly where school_id = $schoolId 
            and is_deleted = 0 and attendance_taken = 0 and attendance_time_start <= '$todayDate';";
            $resultListOfAttendance = mysqli_query($this->con, $queryListOfAttendance);
            while ($row = mysqli_fetch_array($resultListOfAttendance)) {
                $attendanceTotal = $row['attendance_total'];
                $iterator = $attendanceTotal + $iterator;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfAbsenteeStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $attendanceTaken = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $tomorrowDate = $todayDate;
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d');
            $todayDate = $todayDate->format('Y-m-d');

            $iterator = 0;
            $queryListOfDailyAttendanceToday = "select is_deleted, attendance_daily_id from attendance_daily where school_id = $schoolId 
            and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
            and attendance_time_end <= '$tomorrowDate' and attendance_taken = $attendanceTaken order by attendance_time_start desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfAbsenteeEmployeesFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $attendanceTaken = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            $iterator = 0;
            $queryListOfDailyAttendanceToday = "select is_deleted,employee_attendance_daily_id 
            from employee_attendance_daily where school_id = $schoolId and is_deleted = $isDeleted 
            and attendance_date = '$todayDate' and attendance_taken = $attendanceTaken order by date_created desc;";
            $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
            while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentDefaultersList($studentId, $schoolId)
    {
        try {
            $student = new student();
            $classes = new classes();
            $subject = new subject();

            $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);
            $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
            $defaulterListInterval = $classes->getDefaulterListIntervalFromSchoolClassId($schoolClassId);

            $responseDefaultersList = array();

            $queryDefaultersList = "SELECT defaulters_list_id, is_final, date_created, is_subject, subject_id 
            FROM defaulters_list where school_class_id = $schoolClassId ORDER BY date_created DESC;";
            $resultDefaultersList = mysqli_query($this->con, $queryDefaultersList);
            while ($row = mysqli_fetch_array($resultDefaultersList)) {
                $defaultersListId = $row['defaulters_list_id'];
                $isFinal = $row['is_final'];
                $dateCreated = $row['date_created'];

                $isSubject = $row['is_subject'];
                $subjectId = $row['subject_id'];

                $startTime = new DateTime($dateCreated);
                $startTime->modify('-' . $defaulterListInterval . ' month');
                $startTime = $startTime->format("jS l M");

                $endTime = new DateTime($dateCreated);
                $endTime = $endTime->format("jS l M");

                $numberOfStudents = $classes->getNumberOfStudentsFromDefaultersListId($defaultersListId);

                if($isSubject > 0){
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $title = $subjectTitle." - Class " . $className . " defaulter list from " . $startTime . " to " . $endTime;
                }else{
                    $title = "Class " . $className . " defaulter list from " . $startTime . " to " . $endTime;
                }

                if ($classes->checkIfStudentIdExistsInDefaultersListStudents($defaultersListId, $schoolId, $studentId)) {
                    $studentExistsInDefaultersList = 1;
                } else {
                    $studentExistsInDefaultersList = 0;
                }

                array_push($responseDefaultersList, array(
                    '1' => $defaultersListId,
                    '2' => $isFinal,

                    '3' => $startTime,
                    '4' => $endTime,
                    '5' => $numberOfStudents,
                    '6' => $title,

                    '7' => $studentExistsInDefaultersList
                ));
            }

            if (isset($responseDefaultersList)) {
                return $responseDefaultersList;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function defaultersListStudents($defaultersListId)
    {
        try {
            $student = new student();
            $classes = new classes();
            $general = new general();

            $schoolClassId = $classes->getSchoolClassIdFromDefaultersListId($defaultersListId);
            $defaulterAttendanceCutOff = $classes->getDefaulterAttendanceCutOffFromSchoolClassId($schoolClassId);

            $responseDefaultersList = array();

            $queryDefaultersStudentsList = "SELECT defaulters_list_student_id, student_id, total_lectures,
                lectures_attended FROM defaulters_list_students 
                where defaulters_list_id = $defaultersListId ORDER BY lectures_attended ASC;";
            $resultDefaultersStudentsList = mysqli_query($this->con, $queryDefaultersStudentsList);
            while ($row = mysqli_fetch_array($resultDefaultersStudentsList)) {
                $defaultersListStudentId = $row['defaulters_list_student_id'];
                $studentId = $row['student_id'];
                $totalLectures = $row['total_lectures'];
                $lecturesAttended = $row['lectures_attended'];

                if ($lecturesAttended == $totalLectures) {
                    /*Do nothing*/
                } else {
                    $attendancePercentage = ($lecturesAttended / $totalLectures) * 100;
                    $attendancePercentage = round($attendancePercentage, 0);
                    if ($attendancePercentage > $defaulterAttendanceCutOff) {
                        /*Do nothing*/
                    } else {
                        $studentName = $student->getStudentNameFromStudentId($studentId);
                        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                        $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                        $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                        $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                        $studentPhoneNumber = $student->getStudentPhoneNumberFromStudentId($studentId);

                        array_push($responseDefaultersList, array(
                            '1' => $defaultersListStudentId,
                            '2' => $studentId,

                            '3' => $totalLectures,
                            '4' => $lecturesAttended,
                            '5' => $studentName,
                            '6' => $studentUserSubAccountType,

                            '7' => $studentAbb,
                            '8' => $studentHasImage,
                            '9' => $studentImageLink,
                            'a' => $studentPhoneNumber,
                            'b' => $attendancePercentage
                        ));
                    }
                }
            }

            if (isset($responseDefaultersList)) {
                $key = 'b';
                $responseDefaultersList = $general->valSortAsc($responseDefaultersList, $key);

                return $responseDefaultersList;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function teacherDefaultersList($schoolId, $teacherId)
    {
        try {
            $classes = new classes();
            $subject = new subject();
            $teacher = new teacher();
            $classTeacher = new classTeacher();
            $division = new division();

            $responseDefaultersList = array();

            $queryDefaultersList = "SELECT defaulters_list_id, is_final, date_created, school_class_id, is_subject, subject_id  
            FROM defaulters_list where school_id = $schoolId ORDER BY date_created DESC;";
            $resultDefaultersList = mysqli_query($this->con, $queryDefaultersList);
            while ($row = mysqli_fetch_array($resultDefaultersList)) {
                $defaultersListId = $row['defaulters_list_id'];
                $isFinal = $row['is_final'];
                $dateCreated = $row['date_created'];
                $schoolClassId = $row['school_class_id'];

                $isSubject = $row['is_subject'];
                $subjectId = $row['subject_id'];

                if ($teacher->schoolClassTeacherExistsNonDeletedFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId)) {
                    $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $defaulterListInterval = $classes->getDefaulterListIntervalFromSchoolClassId($schoolClassId);

                    $startTime = new DateTime($dateCreated);
                    $startTime->modify('-' . $defaulterListInterval . ' month');
                    $startTime = $startTime->format("jS l M");

                    $endTime = new DateTime($dateCreated);
                    $endTime = $endTime->format("jS l M");

                    $numberOfStudents = $classes->getNumberOfStudentsFromDefaultersListId($defaultersListId);

                    if($isSubject > 0){
                        if ($teacher->checkIfSubjectExistsNonDeletedInTeacherSubjectsSchoolClass($subjectId, $teacherId, $schoolClassId)) {
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                            $title = $subjectTitle . " - Class " . $className . " defaulter list from " . $startTime . " to " . $endTime;

                            array_push($responseDefaultersList, array(
                                '1' => $defaultersListId,
                                '2' => $isFinal,

                                '3' => $startTime,
                                '4' => $endTime,
                                '5' => $numberOfStudents,
                                '6' => $title
                            ));
                        }
                    }else{
                        if ($classTeacher->checkTeacherIsClassTeacher($teacherId) > 0) {
                            $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($teacherId);
                            $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                            $currentSchoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                            if ($currentSchoolClassId == $schoolClassId) {
                                $title = "Class - " . $className . " defaulter list from " . $startTime . " to " . $endTime;
                                array_push($responseDefaultersList, array(
                                    '1' => $defaultersListId,
                                    '2' => $isFinal,

                                    '3' => $startTime,
                                    '4' => $endTime,
                                    '5' => $numberOfStudents,
                                    '6' => $title
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseDefaultersList)) {
                return $responseDefaultersList;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function schoolDefaultersList($schoolId)
    {
        try {
            $classes = new classes();
            $subject = new subject();

            $responseDefaultersList = array();

            $queryDefaultersList = "SELECT defaulters_list_id, is_final, date_created, school_class_id, is_subject, subject_id 
             FROM defaulters_list where school_id = $schoolId ORDER BY date_created DESC;";
            $resultDefaultersList = mysqli_query($this->con, $queryDefaultersList);
            while ($row = mysqli_fetch_array($resultDefaultersList)) {
                $defaultersListId = $row['defaulters_list_id'];
                $isFinal = $row['is_final'];
                $dateCreated = $row['date_created'];
                $schoolClassId = $row['school_class_id'];

                $isSubject = $row['is_subject'];
                $subjectId = $row['subject_id'];

                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $defaulterListInterval = $classes->getDefaulterListIntervalFromSchoolClassId($schoolClassId);

                $startTime = new DateTime($dateCreated);
                $startTime->modify('-' . $defaulterListInterval . ' month');
                $startTime = $startTime->format("jS l M");

                $endTime = new DateTime($dateCreated);
                $endTime = $endTime->format("jS l M");

                $numberOfStudents = $classes->getNumberOfStudentsFromDefaultersListId($defaultersListId);

                if($isSubject > 0){
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $title = $subjectTitle . " - Class " . $className . " defaulter list from " . $startTime . " to " . $endTime;

                    array_push($responseDefaultersList, array(
                        '1' => $defaultersListId,
                        '2' => $isFinal,

                        '3' => $startTime,
                        '4' => $endTime,
                        '5' => $numberOfStudents,
                        '6' => $title
                    ));
                } else {
                    $title = "Class - " . $className . " defaulter list from " . $startTime . " to " . $endTime;
                    array_push($responseDefaultersList, array(
                        '1' => $defaultersListId,
                        '2' => $isFinal,

                        '3' => $startTime,
                        '4' => $endTime,
                        '5' => $numberOfStudents,
                        '6' => $title
                    ));
                }
            }

            if (isset($responseDefaultersList)) {
                return $responseDefaultersList;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function downloadDefaulterStudentsList($defaultersListId)
    {
        try {
            $student = new student();
            $classes = new classes();
            $school = new school();
            $division = new division();
            $general = new general();

            $schoolClassId = $classes->getSchoolClassIdFromDefaultersListId($defaultersListId);
            $schoolId = $classes->getSchoolIdFromSchoolClassId($schoolClassId);
            $defaulterAttendanceCutOff = $classes->getDefaulterAttendanceCutOffFromSchoolClassId($schoolClassId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
            $dateCreated = $classes->getDateCreatedFromDefaultersListId($defaultersListId);
            $defaulterListInterval = $classes->getDefaulterListIntervalFromSchoolClassId($schoolClassId);

            $startTime = new DateTime($dateCreated);
            $startTime->modify('-' . $defaulterListInterval . ' month');
            $startTime = $startTime->format("jS l M");

            $endTime = new DateTime($dateCreated);
            $endTime = $endTime->format("jS l M");

            $title = "class_".$className."_from_".$startTime."_to_".$endTime;

            $responseDefaultersList = array();
            $iterator = 0;

                $queryDefaultersStudentsList = "SELECT defaulters_list_student_id, student_id, total_lectures,
                lectures_attended FROM defaulters_list_students 
                where defaulters_list_id = $defaultersListId ORDER BY lectures_attended ASC ;";
                $resultDefaultersStudentsList = mysqli_query($this->con, $queryDefaultersStudentsList);
                while ($row = mysqli_fetch_array($resultDefaultersStudentsList)) {
                    $iterator++;

                    $studentId = $row['student_id'];
                    $totalLectures = $row['total_lectures'];
                    $lecturesAttended = $row['lectures_attended'];

                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $studentPhoneNumber = $student->getStudentPhoneNumberFromStudentId($studentId);
                    $studentSchoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($studentSchoolDivId);

                    if ($lecturesAttended == $totalLectures) {
                        /*Do nothing*/
                    } else {
                        $attendancePercentage = ($lecturesAttended / $totalLectures) * 100;
                        $attendancePercentage = round($attendancePercentage, 0);
                        if ($attendancePercentage > $defaulterAttendanceCutOff) {
                            /*Do nothing*/
                        } else {
                            array_push($responseDefaultersList, array(
                                'No' => $iterator,
                                'Name' => $studentName,
                                'Division' => $divisionName,
                                'Total lectures' => $totalLectures,
                                'Lectures attended' => $lecturesAttended,
                                'Attendance Percentage' => $attendancePercentage,
                                'Phone number' => $studentPhoneNumber,
                            ));
                        }
                    }
                }

                $key = 'Attendance Percentage';
                $responseDefaultersList = $general->valSortAsc($responseDefaultersList, $key);


            if (isset($responseDefaultersList)) {
                function cleanData(&$str)
                {
                    if ($str == 't') $str = 'TRUE';
                    if ($str == 'f') $str = 'FALSE';
                    if (preg_match("/^0/", $str) || preg_match("/^\+?\d{8,}$/", $str) || preg_match("/^\d{4}.\d{1,2}.\d{1,2}/", $str)) {
                        $str = "'$str";
                    }
                    if (strstr($str, '"')) $str = '"' . str_replace('"', '""', $str) . '"';
                }

                // filename for download
                $filename = "aya_" . $schoolTitle . "_attendance_defaulters_list_for_" . $title . "_at_" . date('d/m/Y') . ".csv";
                $filename = preg_replace('/\s+/', '_', $filename);

                header("Content-Disposition: attachment; filename=\"$filename\"");
                header("Content-Type: text/csv");

                $out = fopen("php://output", 'w');

                $flag = false;
                foreach ($responseDefaultersList as $row) {
                    if (!$flag) {
                        // display field/column names as first row
                        fputcsv($out, array_keys($row), ',', '"');
                        $flag = true;
                    }
                    array_walk($row, __NAMESPACE__ . '\cleanData');
                    fputcsv($out, array_values($row), ',', '"');
                }

                fclose($out);
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfStudentsFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id FROM attendance_daily_student_list 
            WHERE attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $attendanceDailyId, $isDeleted);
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

    private function getTotalNumberOfPresentStudentsFromAttendanceDailyId($attendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $isPresent = 1;
            $stmt = $this->con->prepare("SELECT attendance_daily_student_list_id FROM attendance_daily_student_list 
            WHERE attendance_daily_id = ? AND is_deleted = ? AND student_is_present = ?;");
            $stmt->bind_param("iii", $attendanceDailyId, $isDeleted, $isPresent);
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

    private function getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_attendance_hourly_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $employeeAttendanceHourlyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfEmployees = $stmt->num_rows;
                $stmt->close();
                return $numberOfEmployees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId)
    {
        try {
            $isDeleted = 0;
            $isPresent = 1;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_attendance_hourly_id = ? AND is_deleted = ? AND is_present = ?;");
            $stmt->bind_param("iii", $employeeAttendanceHourlyId, $isDeleted, $isPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfEmployees = $stmt->num_rows;
                $stmt->close();
                return $numberOfEmployees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfEmployeesFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_attendance_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $employeeAttendanceDailyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfEmployees = $stmt->num_rows;
                $stmt->close();
                return $numberOfEmployees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfPresentEmployeesFromEmployeeAttendanceDailyId($employeeAttendanceDailyId)
    {
        try {
            $isDeleted = 0;
            $isPresent = 1;
            $stmt = $this->con->prepare("SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance 
            WHERE employee_attendance_daily_id = ? AND is_deleted = ? AND is_present = ?;");
            $stmt->bind_param("iii", $employeeAttendanceDailyId, $isDeleted, $isPresent);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfEmployees = $stmt->num_rows;
                $stmt->close();
                return $numberOfEmployees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfNonDeletedStudentExistsInAttendancePeriodStudentListFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT attendance_period_student_list_id FROM attendance_period_student_list 
            WHERE student_id = ? AND attendance_period_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $studentId, $attendancePeriodId, $isDeleted);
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

    private function checkEmployeeIdExistsNonDeletedInEmployeeAttendanceHourlyListFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeHourlyAttendanceId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_id = ? AND employee_attendance_hourly_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeId, $employeeHourlyAttendanceId, $isDeleted);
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

    private function getEmployeeListHourlyAttendanceIdFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT employee_list_hourly_attendance_id FROM employee_list_hourly_attendance 
            WHERE employee_attendance_hourly_id = ? AND employee_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $employeeAttendanceHourlyId, $employeeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeListHourlyAttendanceId);
                $stmt->fetch();
                $stmt->close();
                return $employeeListHourlyAttendanceId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsLateFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_late FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeAttendanceHourlyListId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLate);
                $stmt->fetch();
                $stmt->close();
                return $isLate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAttendanceTakenAtFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_taken_at FROM employee_list_hourly_attendance WHERE employee_list_hourly_attendance_id = ?;");
            $stmt->bind_param("i", $employeeAttendanceHourlyListId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendanceTakenAt);
                $stmt->fetch();
                $stmt->close();
                return $attendanceTakenAt;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function evaluateStudentAttendance($schoolId, $studentId)
    {
        try {
            $teacher = new teacher();
            $subject = new subject();
            $timetable = new timetable();
            $student = new student();
            $attendance = new attendance();

            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);

            $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
            $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);

            $responseListOfStudentOverall = array();
            $responseListOfStudentSubjectTeacher = array();


            /* Overall */
            {
                $isDeleted = 0;
                $attendanceTaken = 1;
                $queryListOfStudentOverall = "select attendance_daily_id, attendance_total, attendance_present from attendance_daily 
                where school_div_id = $schoolDivId and is_deleted = $isDeleted and attendance_taken = $attendanceTaken 
                order by date_created desc";
                $resultListOfStudentOverall = mysqli_query($this->con, $queryListOfStudentOverall);
                $totalOverall = 0;
                $totalOverallStudentAttendance = 0;
                $totalOverallDivisionAttendancePercentage = 0;

                while ($row = mysqli_fetch_array($resultListOfStudentOverall)) {
                    $attendanceDailyId = $row['attendance_daily_id'];
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];

                    if ($attendance->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($studentId, $attendanceDailyId)) {
                        $attendanceDailyStudentListId = $attendance->getNonDeletedAttendanceDailyStudentListIdFromStudentIdAndAttendanceDailyId($studentId, $attendanceDailyId);
                        $studentIsPresent = $attendance->getStudentIsPresentFromAttendanceDailyStudentListId($attendanceDailyStudentListId);
                        if ($studentIsPresent > 0) {
                            $totalOverallStudentAttendance++;
                        }

                        if ($attendancePresent > 0 &&
                            $attendanceTotal > 0 &&
                            $attendanceTotal >= $attendancePresent
                        ) {
                            $totalOverallAttendancePercentage = ($attendancePresent / $attendanceTotal) * 100;
                            $totalOverallAttendancePercentage = round($totalOverallAttendancePercentage);
                        } else {
                            $totalOverallAttendancePercentage = 0;
                        }

                        $totalOverallDivisionAttendancePercentage = $totalOverallDivisionAttendancePercentage + $totalOverallAttendancePercentage;
                        $totalOverall++;
                    }
                }

                if ($totalOverallDivisionAttendancePercentage > 0 &&
                    $totalOverall > 0
                ) {
                    $totalOverallDivisionAttendancePercentage = round($totalOverallDivisionAttendancePercentage / $totalOverall);
                } else {
                    $totalOverallDivisionAttendancePercentage = 0;
                }

                if ($totalOverallStudentAttendance > 0 &&
                    $totalOverall > 0
                ) {
                    $totalOverallStudentAttendancePercentage = ($totalOverallStudentAttendance / $totalOverall) * 100;
                    $totalOverallStudentAttendancePercentage = round($totalOverallStudentAttendancePercentage);
                } else {
                    $totalOverallStudentAttendancePercentage = 0;
                }


                $isDeleted = 0;
                $totalOverallClass = 0;
                $totalOverallClassAttendancePercentage = 0;
                $queryListOfDivisions = "select school_div_id from school_div 
                where school_class_id = $schoolClassId and is_deleted = $isDeleted;";
                $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
                while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                    $tempSchoolDivId = $row['school_div_id'];
                    $isDeleted = 0;
                    $attendanceTaken = 1;
                    $queryListOfDivisionOverall = "select attendance_total, attendance_present from attendance_daily 
                    where school_div_id = $tempSchoolDivId and is_deleted = $isDeleted and attendance_taken = $attendanceTaken 
                    order by date_created desc";
                    $resultListOfDivisionOverall = mysqli_query($this->con, $queryListOfDivisionOverall);
                    while ($row = mysqli_fetch_array($resultListOfDivisionOverall)) {
                        $attendanceTotal = $row['attendance_total'];
                        $attendancePresent = $row['attendance_present'];

                        if ($attendancePresent > 0 &&
                            $attendanceTotal > 0 &&
                            $attendanceTotal >= $attendancePresent
                        ) {
                            $totalOverallAttendancePercentage = ($attendancePresent / $attendanceTotal) * 100;
                            $totalOverallAttendancePercentage = round($totalOverallAttendancePercentage);
                        } else {
                            $totalOverallAttendancePercentage = 0;
                        }

                        $totalOverallClassAttendancePercentage = $totalOverallClassAttendancePercentage + $totalOverallAttendancePercentage;
                        $totalOverallClass++;
                    }
                }

                if ($totalOverallClassAttendancePercentage > 0 &&
                    $totalOverallClass > 0
                ) {
                    $totalOverallClassAttendancePercentage = round($totalOverallClassAttendancePercentage / $totalOverallClass);
                } else {
                    $totalOverallClassAttendancePercentage = 0;
                }

                $isDeleted = 0;
                $attendanceTaken = 1;
                $totalOverallSchool = 0;
                $totalOverallSchoolAttendancePercentage = 0;
                $queryListOfSchoolOverall = "select attendance_total, attendance_present from attendance_daily 
                where school_id = $schoolId and is_deleted = $isDeleted and attendance_taken = $attendanceTaken 
                order by date_created desc";
                $resultListOfSchoolOverall = mysqli_query($this->con, $queryListOfSchoolOverall);
                while ($row = mysqli_fetch_array($resultListOfSchoolOverall)) {
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];

                    if ($attendancePresent > 0 &&
                        $attendanceTotal > 0 &&
                        $attendanceTotal >= $attendancePresent
                    ) {
                        $totalOverallAttendancePercentage = ($attendancePresent / $attendanceTotal) * 100;
                        $totalOverallAttendancePercentage = round($totalOverallAttendancePercentage);
                    } else {
                        $totalOverallAttendancePercentage = 0;
                    }

                    $totalOverallSchoolAttendancePercentage = $totalOverallSchoolAttendancePercentage + $totalOverallAttendancePercentage;
                    $totalOverallSchool++;
                }

                if ($totalOverallSchoolAttendancePercentage > 0 &&
                    $totalOverallSchool > 0
                ) {
                    $totalOverallSchoolAttendancePercentage = round($totalOverallSchoolAttendancePercentage / $totalOverallSchool);
                } else {
                    $totalOverallSchoolAttendancePercentage = 0;
                }

                array_push($responseListOfStudentOverall, array(
                    '1' => $totalOverall,
                    '2' => $totalOverallStudentAttendance,
                    '3' => $totalOverallStudentAttendancePercentage,
                    '4' => $totalOverallDivisionAttendancePercentage,
                    '5' => $totalOverallClassAttendancePercentage,
                    '6' => $totalOverallSchoolAttendancePercentage,
                    '7' => $studentFirstName,
                    '8' => $studentUserSubAccountType
                ));
            }

            /* Subject + Teachers */
            {
                $isDeleted = 0;
                $queryListOfStudentSubjectTeacher = "select teacher_id, subject_id from school_div_teachers 
                where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                $resultListOfStudentSubjectTeacher = mysqli_query($this->con, $queryListOfStudentSubjectTeacher);

                while ($row = mysqli_fetch_array($resultListOfStudentSubjectTeacher)) {
                    $teacherId = $row['teacher_id'];
                    $subjectId = $row['subject_id'];
                    if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                            $teacherAbb = "";
                        } else {
                            $teacherImageLink = "";
                            $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        }

                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $totalSubject = 0;
                        $totalSubjectStudentAttendance = 0;
                        $totalSubjectDivisionAttendancePercentage = 0;
                        $queryStudentSubjectAttendance = "select attendance_period_id, student_is_present from attendance_period_student_list where 
                        student_id = $studentId and subject_id = $subjectId and is_deleted = $isDeleted";
                        $resultStudentSubjectAttendance = mysqli_query($this->con, $queryStudentSubjectAttendance);
                        while ($row = mysqli_fetch_array($resultStudentSubjectAttendance)) {
                            $attendancePeriodId = $row['attendance_period_id'];
                            $studentIsPresent = $row['student_is_present'];
                            $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
                            $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);
                            if ($isBreak > 0) {
                                /*Do nothing*/
                            } else {
                                $currentTeacherId = $timetable->getTeacherIdFromTimetableDailyId($timetableDailyId);
                                if ($currentTeacherId == $teacherId) {
                                    if ($studentIsPresent > 0) {
                                        $totalSubjectStudentAttendance++;
                                    }

                                    $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                                    $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);

                                    if ($attendancePresent > 0 &&
                                        $attendanceTotal > 0 &&
                                        $attendanceTotal >= $attendancePresent
                                    ) {
                                        $totalSubjectAttendancePercentage = ($attendancePresent / $attendanceTotal) * 100;
                                        $totalSubjectAttendancePercentage = round($totalSubjectAttendancePercentage);
                                    } else {
                                        $totalSubjectAttendancePercentage = 0;
                                    }

                                    $totalSubjectDivisionAttendancePercentage = $totalSubjectDivisionAttendancePercentage + $totalSubjectAttendancePercentage;
                                    $totalSubject++;
                                }
                            }
                        }

                        if ($totalSubjectDivisionAttendancePercentage > 0 &&
                            $totalSubject > 0
                        ) {
                            $totalSubjectDivisionAttendancePercentage = round($totalSubjectDivisionAttendancePercentage / $totalSubject);
                        } else {
                            $totalSubjectDivisionAttendancePercentage = 0;
                        }

                        if ($totalSubjectStudentAttendance > 0 &&
                            $totalSubject > 0
                        ) {
                            $totalSubjectStudentAttendancePercentage = ($totalSubjectStudentAttendance / $totalSubject);
                            $totalSubjectStudentAttendancePercentage = round($totalSubjectStudentAttendancePercentage * 100);
                        } else {
                            $totalSubjectStudentAttendancePercentage = 0;
                        }

                        $totalSubjectClass = 0;
                        $totalSubjectClassAttendancePercentage = 0;
                        $queryStudentSubjectClassAttendance = "select attendance_period_id from attendance_period_student_list where 
                        school_class_id = $schoolClassId and subject_id = $subjectId and is_deleted = $isDeleted";
                        $resultStudentSubjectClassAttendance = mysqli_query($this->con, $queryStudentSubjectClassAttendance);
                        while ($row = mysqli_fetch_array($resultStudentSubjectClassAttendance)) {
                            $attendancePeriodId = $row['attendance_period_id'];
                            $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
                            $isBreak = $timetable->getIsBreakFromTimetableDailyId($timetableDailyId);
                            if ($isBreak > 0) {
                                /*Do nothing*/
                            } else {
                                $currentTeacherId = $timetable->getTeacherIdFromTimetableDailyId($timetableDailyId);
                                if ($currentTeacherId == $teacherId) {
                                    $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                                    $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);

                                    if ($attendancePresent > 0 &&
                                        $attendanceTotal > 0 &&
                                        $attendanceTotal >= $attendancePresent
                                    ) {
                                        $totalSubjectCurrentDivisionAttendancePercentage = $attendancePresent / $attendanceTotal;
                                        $totalSubjectCurrentDivisionAttendancePercentage = round($totalSubjectCurrentDivisionAttendancePercentage * 100);
                                    } else {
                                        $totalSubjectCurrentDivisionAttendancePercentage = 0;
                                    }

                                    $totalSubjectClassAttendancePercentage = $totalSubjectClassAttendancePercentage + $totalSubjectCurrentDivisionAttendancePercentage;
                                    $totalSubjectClass++;
                                }
                            }
                        }

                        if ($totalSubjectClassAttendancePercentage > 0 &&
                            $totalSubjectClass > 0
                        ) {
                            $totalSubjectClassAttendancePercentage = round($totalSubjectClassAttendancePercentage / $totalSubjectClass);
                        } else {
                            $totalSubjectClassAttendancePercentage = 0;
                        }

                        array_push($responseListOfStudentSubjectTeacher, array(
                            '1' => $totalSubject,
                            '2' => $totalSubjectStudentAttendance,
                            '3' => $totalSubjectStudentAttendancePercentage,
                            '4' => $totalSubjectDivisionAttendancePercentage,
                            '5' => $totalSubjectClassAttendancePercentage,
                            '6' => $subjectTitle,
                            '7' => $teacherName,
                            '8' => $teacherHasImage,
                            '9' => $teacherAbb,
                            'a' => $teacherImageLink,
                            'b' => $teacherId,
                            'c' => $teacherUserPrimeId,
                            'd' => $teacherUserSubAccountType,
                            'e' => $studentFirstName,
                            'f' => $studentUserSubAccountType
                        ));
                    }
                }
            }

            if (isset($responseListOfStudentOverall) ||
                (isset($responseListOfStudentSubjectTeacher))
            ) {
                $json = array(
                    '1' => $responseListOfStudentOverall,
                    '2' => $responseListOfStudentSubjectTeacher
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

    public function studentAttendance($schoolId, $studentId)
    {
        try {
            $teacher = new teacher();
            $subject = new subject();
            $student = new student();
            $attendance = new attendance();
            $division = new division();
            $session = new session();

            $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
            $hasLectureAttendance = $division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId);

            $tomorrowDate = getTodayDate();
            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

            $todayDate = getTodayDate();
            $timetableTodayDate = $todayDate;
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

            $responseListOfLectureAttendanceHeaders = array();
            $responseListOfLectureAttendance = array();
            $responseListOfDailyAttendance = array();

            if ($hasLectureAttendance > 0) {
                $isDeleted = 0;
                $queryListOfTimetable = "select timetable_id from timetable where timetable_date = '$timetableTodayDate' and school_div_id = $schoolDivId";
                $resultListOfTimetable = mysqli_query($this->con, $queryListOfTimetable);
                while ($row = mysqli_fetch_array($resultListOfTimetable)) {
                    $timetableId = $row['timetable_id'];
                    $queryListOfTimetableDaily = "select timetable_daily_id, period_number, subject_id, is_break, teacher_id from timetable_daily 
                    where timetable_id = $timetableId and is_deleted = $isDeleted and start_time >= '$todayDate' and end_time <= '$tomorrowDate' 
                    order by start_time desc;";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $periodNumber = $row['period_number'];
                        $subjectId = $row['subject_id'];
                        $isBreak = $row['is_break'];
                        $teacherId = $row['teacher_id'];
                        if ($isBreak > 0) {
                            /*Do nothing*/
                        } else {
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                            if ($subjectHasImage > 0) {
                                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                                $subjectAbb = "";
                            } else {
                                $subjectImageLink = "";
                                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                            }

                            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                            $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                            if ($teacherHasImage > 0) {
                                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                                $teacherAbb = "";
                            } else {
                                $teacherImageLink = "";
                                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                            }

                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);

                            $queryListOfPeriodAttendanceToday = "select attendance_period_id, attendance_title, attendance_taken, 
                            attendance_time_start, attendance_time_end from attendance_period where school_id = $schoolId 
                            and is_deleted = $isDeleted and  timetable_daily_id = $timetableDailyId;";
                            $resultListOfPeriodAttendanceToday = mysqli_query($this->con, $queryListOfPeriodAttendanceToday);
                            while ($row = mysqli_fetch_array($resultListOfPeriodAttendanceToday)) {
                                $attendancePeriodId = $row['attendance_period_id'];
                                $attendanceTitle = $row['attendance_title'];
                                $attendanceTaken = $row['attendance_taken'];
                                $attendanceTimeStart = $row['attendance_time_start'];
                                $attendanceTimeEnd = $row['attendance_time_end'];

                                if ($attendance->checkIfNonDeletedStudentExistsInAttendancePeriodStudentListFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId)) {
                                    $attendancePeriodStudentListId = $attendance->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $studentId);
                                    $studentIsPresent = $attendance->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                    if ($studentIsPresent > 0) {
                                        $studentIsLate = $attendance->getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                        if ($studentIsLate > 0) {
                                            $attendanceState = 2;
                                            $lateBy = "";
                                        } else {
                                            $attendanceState = 1;
                                            $lateBy = "";
                                        }
                                    } else {
                                        $attendanceState = 0;
                                        $lateBy = "";
                                    }

                                    $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                                    $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);
                                    $attendanceAbsent = $attendanceTotal - $attendancePresent;

                                    $attendanceTimeStart = new DateTime($attendanceTimeStart);
                                    $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                                    $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                                    $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                                    $periodNumber = getOrdinalSuffix($periodNumber);

                                    array_push($responseListOfLectureAttendance, array(
                                        '2' => $attendanceTitle,
                                        '3' => $teacherName,
                                        '4' => $teacherHasImage,
                                        '5' => $teacherImageLink,
                                        '6' => $teacherAbb,
                                        '7' => $attendanceTaken,
                                        '8' => $attendanceTimeStart,
                                        '9' => $attendanceTimeEnd,
                                        'a' => $attendanceTotal,
                                        'b' => $attendancePresent,
                                        'c' => $attendanceAbsent,
                                        'd' => 1,
                                        'e' => $periodNumber,
                                        'f' => $subjectTitle,
                                        'g' => $attendanceState,
                                        'h' => $subjectImageLink,
                                        'i' => $subjectAbb,
                                        'j' => $subjectHasImage,
                                        'k' => $sessionId,
                                        'l' => $lateBy
                                    ));
                                }
                            }
                        }
                    }
                }

                $isDeleted = 0;
                $queryListOfTimetable = "select timetable_id, timetable_date from timetable where timetable_date < '$timetableTodayDate' 
                and school_div_id = $schoolDivId order by timetable_date desc limit 200;";
                $resultListOfTimetable = mysqli_query($this->con, $queryListOfTimetable);
                while ($row = mysqli_fetch_array($resultListOfTimetable)) {
                    $timetableId = $row['timetable_id'];
                    $timetableDate = $row['timetable_date'];

                    $timetableDate = new DateTime($timetableDate);
                    $timetableDate = $timetableDate->format("jS, D M");

                    $attendanceDailyId = $attendance->getAttendanceDailyIdFromTimetableId($timetableId);
                    $attendanceTaken = $attendance->getAttendanceTakenFromAttendanceDailyId($attendanceDailyId);

                    if ($attendanceTaken > 0) {
                        if ($attendance->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($studentId, $attendanceDailyId)) {
                            $attendanceDailyStudentListId = $attendance->getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $studentId);
                            $studentIsPresent = $attendance->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                            if ($studentIsPresent > 0) {
                                $studentIsLate = $attendance->getStudentIsLateFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                                if ($studentIsLate > 0) {
                                    $attendanceState = 2;
                                } else {
                                    $attendanceState = 1;
                                }
                            } else {
                                $attendanceState = 0;
                            }
                        } else {
                            /*Na*/
                            $attendanceState = 4;
                        }
                    } else {
                        /*Fu*/
                        $attendanceState = 3;
                    }

                    array_push($responseListOfLectureAttendanceHeaders, array(
                        '1' => $timetableDate,
                        '2' => $attendanceState
                    ));

                    $queryListOfTimetableDaily = "select timetable_daily_id, period_number, subject_id, is_break, teacher_id from timetable_daily 
                    where timetable_id = $timetableId and is_deleted = $isDeleted order by start_time desc;";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $periodNumber = $row['period_number'];
                        $subjectId = $row['subject_id'];
                        $isBreak = $row['is_break'];
                        $teacherId = $row['teacher_id'];
                        if ($isBreak > 0) {
                            /*Do nothing*/
                        } else {
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                            if ($subjectHasImage > 0) {
                                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                                $subjectAbb = "";
                            } else {
                                $subjectImageLink = "";
                                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                            }

                            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                            $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                            if ($teacherHasImage > 0) {
                                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                                $teacherAbb = "";
                            } else {
                                $teacherImageLink = "";
                                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                            }

                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);

                            $queryListOfPeriodAttendancePrevious = "select attendance_period_id, attendance_title, attendance_taken, 
                            attendance_time_start, attendance_time_end from attendance_period where school_id = $schoolId 
                            and is_deleted = $isDeleted and timetable_daily_id = $timetableDailyId order by attendance_time_start desc;";
                            $resultListOfPeriodAttendancePrevious = mysqli_query($this->con, $queryListOfPeriodAttendancePrevious);
                            while ($row = mysqli_fetch_array($resultListOfPeriodAttendancePrevious)) {
                                $attendancePeriodId = $row['attendance_period_id'];
                                $attendanceTitle = $row['attendance_title'];
                                $attendanceTaken = $row['attendance_taken'];
                                $attendanceTimeStart = $row['attendance_time_start'];
                                $attendanceTimeEnd = $row['attendance_time_end'];

                                if ($attendance->checkIfNonDeletedStudentExistsInAttendancePeriodStudentListFromStudentIdAndAttendancePeriodId($studentId, $attendancePeriodId)) {
                                    $attendancePeriodStudentListId = $attendance->getNonDeletedAttendancePeriodStudentListIdFromAttendancePeriodIdAndStudentId($attendancePeriodId, $studentId);
                                    $studentIsPresent = $attendance->getStudentIsPresentFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                    if ($studentIsPresent > 0) {
                                        $studentIsLate = $attendance->getStudentIsLateFromAttendancePeriodStudentListId($attendancePeriodStudentListId);
                                        if ($studentIsLate > 0) {
                                            $attendanceState = 2;
                                            $lateBy = "";
                                        } else {
                                            $attendanceState = 1;
                                            $lateBy = "";
                                        }
                                    } else {
                                        $attendanceState = 0;
                                        $lateBy = "";
                                    }

                                    $attendanceTotal = $attendance->getTotalNumberOfStudentsFromAttendancePeriodId($attendancePeriodId);
                                    $attendancePresent = $attendance->getTotalNumberOfPresentStudentsFromAttendancePeriodId($attendancePeriodId);
                                    $attendanceAbsent = $attendanceTotal - $attendancePresent;

                                    $attendanceTimeStart = new DateTime($attendanceTimeStart);
                                    $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                                    $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                                    $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                                    $periodNumber = getOrdinalSuffix($periodNumber);

                                    array_push($responseListOfLectureAttendance, array(
                                        '2' => $attendanceTitle,
                                        '3' => $teacherName,
                                        '4' => $teacherHasImage,
                                        '5' => $teacherImageLink,
                                        '6' => $teacherAbb,
                                        '7' => $attendanceTaken,
                                        '8' => $attendanceTimeStart,
                                        '9' => $attendanceTimeEnd,
                                        'a' => $attendanceTotal,
                                        'b' => $attendancePresent,
                                        'c' => $attendanceAbsent,
                                        'd' => 0,
                                        'e' => $periodNumber,
                                        'f' => $subjectTitle,
                                        'g' => $attendanceState,
                                        'h' => $subjectImageLink,
                                        'i' => $subjectAbb,
                                        'j' => $subjectHasImage,
                                        'k' => $sessionId,
                                        'l' => $lateBy,
                                        'm' => $timetableDate
                                    ));
                                }
                            }
                        }
                    }
                }
            } else {
                $isDeleted = 0;
                $queryListOfDailyAttendanceToday = "select is_deleted, attendance_daily_id, attendance_title, attendance_total, attendance_present,
                attendance_absent, attendance_taken, attendance_time_start, attendance_time_end from attendance_daily 
                where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
                and attendance_time_end < '$tomorrowDate' and school_div_id = $schoolDivId order by attendance_time_start desc;";
                $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
                while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                    $attendanceIsDeleted = $row['is_deleted'];
                    if ($attendanceIsDeleted > 0) {
                    } else {
                        $attendanceDailyId = $row['attendance_daily_id'];
                        $attendanceTitle = $row['attendance_title'];
                        $attendanceTotal = $row['attendance_total'];
                        $attendancePresent = $row['attendance_present'];
                        $attendanceAbsent = $row['attendance_absent'];
                        $attendanceTaken = $row['attendance_taken'];
                        $attendanceTimeStart = $row['attendance_time_start'];
                        $attendanceTimeEnd = $row['attendance_time_end'];

                        $attendanceTimeStart = new DateTime($attendanceTimeStart);
                        $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                        $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                        $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                        if ($attendance->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($studentId, $attendanceDailyId)) {
                            $attendanceDailyStudentListId = $attendance->getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $studentId);
                            $studentIsPresent = $attendance->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                            if ($studentIsPresent > 0) {
                                $studentIsLate = $attendance->getStudentIsLateFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                                if ($studentIsLate > 0) {
                                    $attendanceState = 2;
                                    $lateBy = "";
                                } else {
                                    $attendanceState = 1;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 0;
                                $lateBy = "";
                            }
                        } else {
                            $attendanceState = 3;
                            $lateBy = "";
                        }

                        array_push($responseListOfDailyAttendance, array(
                            '2' => $attendanceTitle,
                            '3' => $divisionName,
                            '4' => $divisionHasImage,
                            '5' => $divisionImageLink,
                            '6' => $divisionAbb,
                            '7' => $attendanceTaken,
                            '8' => $attendanceTimeStart,
                            '9' => $attendanceTimeEnd,
                            'a' => $attendanceTotal,
                            'b' => $attendancePresent,
                            'c' => $attendanceAbsent,
                            'd' => 1,
                            'e' => $attendanceState,
                            'f' => $lateBy
                        ));
                    }
                }

                $isDeleted = 0;
                $queryListOfDailyAttendancePrevious = "select is_deleted, attendance_daily_id, attendance_title, attendance_total, attendance_present,
                attendance_absent, attendance_taken, attendance_time_start, attendance_time_end from attendance_daily 
                where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_start < '$todayDate'
                and school_div_id = $schoolDivId order by attendance_time_start desc;";
                $resultListOfDailyAttendancePrevious = mysqli_query($this->con, $queryListOfDailyAttendancePrevious);
                while ($row = mysqli_fetch_array($resultListOfDailyAttendancePrevious)) {
                    $attendanceIsDeleted = $row['is_deleted'];
                    if ($attendanceIsDeleted > 0) {
                    } else {
                        $attendanceDailyId = $row['attendance_daily_id'];
                        $attendanceTitle = $row['attendance_title'];
                        $attendanceTotal = $row['attendance_total'];
                        $attendancePresent = $row['attendance_present'];
                        $attendanceAbsent = $row['attendance_absent'];
                        $attendanceTaken = $row['attendance_taken'];
                        $attendanceTimeStart = $row['attendance_time_start'];
                        $attendanceTimeEnd = $row['attendance_time_end'];

                        $attendanceSchoolDivId = $schoolDivId;
                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($attendanceSchoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($attendanceSchoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($attendanceSchoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($attendanceSchoolDivId);

                        $attendanceTimeStart = new DateTime($attendanceTimeStart);
                        $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                        $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                        $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                        if ($attendance->checkIfNonDeletedStudentExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($studentId, $attendanceDailyId)) {
                            $attendanceDailyStudentListId = $attendance->getNonDeletedAttendanceDailyStudentListIdFromAttendanceDailyIdAndStudentId($attendanceDailyId, $studentId);
                            $studentIsPresent = $attendance->getStudentIsPresentFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                            if ($studentIsPresent > 0) {
                                $studentIsLate = $attendance->getStudentIsLateFromAttendanceStudentDailyListId($attendanceDailyStudentListId);
                                if ($studentIsLate > 0) {
                                    $attendanceState = 2;
                                    $lateBy = "";
                                } else {
                                    $attendanceState = 1;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 0;
                                $lateBy = "";
                            }
                        } else {
                            $attendanceState = 3;
                            $lateBy = "";
                        }

                        array_push($responseListOfDailyAttendance, array(
                            '2' => $attendanceTitle,
                            '3' => $divisionName,
                            '4' => $divisionHasImage,
                            '5' => $divisionImageLink,
                            '6' => $divisionAbb,
                            '7' => $attendanceTaken,
                            '8' => $attendanceTimeStart,
                            '9' => $attendanceTimeEnd,
                            'a' => $attendanceTotal,
                            'b' => $attendancePresent,
                            'c' => $attendanceAbsent,
                            'd' => 0,
                            'e' => $attendanceState,
                            'f' => $lateBy
                        ));
                    }
                }
            }

            if ($hasLectureAttendance > 0) {
                if (isset($responseListOfLectureAttendance)
                ) {
                    $json = array('1' => $hasLectureAttendance,
                        '2' => $responseListOfLectureAttendance,
                        '4' => $responseListOfLectureAttendanceHeaders
                    );
                    return $json;
                } else {
                    return false;
                }
            } else {
                if (isset($responseListOfDailyAttendance)
                ) {
                    $json = array('1' => $hasLectureAttendance,
                        '3' => $responseListOfDailyAttendance
                    );
                    return $json;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function employeeAttendance($schoolId, $employeeUserAccountId, $employeeUserSubAccountType)
    {
        try {
            $school = new school();
            $employees = new employees();
            $user = new user();
            $attendance = new attendance();
            $general = new general();

            $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

            $employeeUserPrimeId = 0;
            switch ($employeeUserAccountType) {
                case 'teacher': {
                    $teacher = new teacher();
                    $employeeUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($employeeUserAccountId);
                }
                    break;

                case 'staff': {
                    $staff = new staff();
                    $employeeUserPrimeId = $staff->getUserPrimeIdFromStaffId($employeeUserAccountId);
                }
                    break;

                case 'principal': {
                    $principal = new principal();
                    $employeeUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($employeeUserAccountId);
                }
                    break;

                default: {
                    return false;
                }
                    break;
            }

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d');

            if ($employeeUserPrimeId > 0) {
                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                $responseListOfDailyAttendance = array();
                $responseListOfHourlyAttendance = array();

                $hasHourlyAttendance = $employees->getHasHourlyAttendanceFromEmployeeId($employeeId);

                if ($hasHourlyAttendance > 0) {
                    $todayDate = getTodayDate();
                    $todayDate = new DateTime($todayDate);
                    $todayDate = $todayDate->format("Y-m-d H:i:s.u");

                    $tomorrowDate = getTodayDate();
                    $tomorrowDate = new DateTime($tomorrowDate);
                    $tomorrowDate->modify('+1 day');
                    $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

                    $currentHourStart = getServerTimeComplete();
                    $currentHourStart = new DateTime($currentHourStart);
                    $currentHourStart = $currentHourStart->format('Y-m-d H');
                    $currentHourStart = $currentHourStart . ".00:00.000000";
                    $currentHourStart = new DateTime($currentHourStart);
                    $currentHourStart = $currentHourStart->format("Y-m-d H:i:s.u");

                    $currentHourEnd = getServerTimeComplete();
                    $currentHourEnd = new DateTime($currentHourEnd);
                    $currentHourEnd = $currentHourEnd->format('Y-m-d H');
                    $currentHourEnd = $currentHourEnd . ".00:00.000000";
                    $currentHourEnd = new DateTime($currentHourEnd);
                    $currentHourEnd->modify('+1 hour');
                    $currentHourEnd = $currentHourEnd->format("Y-m-d H:i:s.u");

                    $isDeleted = 0;
                    $queryListOfHourlyEmployeesAttendanceCurrent = "select employee_attendance_hourly_id, attendance_title, 
                    attendance_taken, attendance_time_start, attendance_time_end 
                    from employee_attendance_hourly where school_id = $schoolId and is_deleted = $isDeleted 
                    and attendance_time_start <= '$currentHourStart' and attendance_time_end >= '$currentHourEnd' order by attendance_time_start asc;";
                    $resultListOfHourlyEmployeesAttendanceCurrent = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendanceCurrent);

                    while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendanceCurrent)) {
                        $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                        $attendanceTitle = $row['attendance_title'];
                        $attendanceTaken = $row['attendance_taken'];
                        $attendanceTimeStart = $row['attendance_time_start'];
                        $attendanceTimeEnd = $row['attendance_time_end'];
                        $attendanceForHour = strtotime($attendanceTimeStart);
                        $hourOfAttendance = date('H', $attendanceForHour);

                        $shiftStartTime = $attendanceTimeStart;

                        $attendanceTotal = $attendance->getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                        $attendancePresent = $attendance->getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                        $attendanceAbsent = $attendanceTotal - $attendancePresent;

                        $attendanceTimeStart = new DateTime($attendanceTimeStart);
                        $dateTag = $attendanceTimeStart->format('jS M');
                        $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                        $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                        $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                        if ($attendance->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceHourlyListFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId)) {
                            $employeeAttendanceHourlyListId = $attendance->getEmployeeListHourlyAttendanceIdFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId);

                            $employeeIsPresent = $attendance->getIsPresentFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);
                            if ($employeeIsPresent > 0) {
                                $employeeIsLate = $attendance->getIsLateFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);
                                if ($employeeIsLate > 0) {
                                    $attendanceState = 2;

                                    $attendanceTakenAt = $attendance->getAttendanceTakenAtFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);

                                    $lateBy = strtotime($attendanceTakenAt) - strtotime($shiftStartTime);
                                    $lateBy = $general->secondsToHumanReadable($lateBy, 2);
                                } else {
                                    $attendanceState = 1;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 0;
                                $lateBy = "";
                            }

                            array_push($responseListOfHourlyAttendance, array(
                                '2' => $attendanceTitle,
                                '3' => $attendanceTaken,
                                '4' => $attendanceTimeStart,
                                '5' => $attendanceTimeEnd,
                                '6' => $attendanceTotal,
                                '7' => $attendancePresent,
                                '8' => $attendanceAbsent,
                                '9' => $hourOfAttendance,
                                'a' => 2,
                                'b' => $dateTag,
                                'c' => $attendanceState,
                                'd' => $lateBy
                            ));
                        }
                    }

                    $queryListOfHourlyEmployeesAttendanceToday = "select employee_attendance_hourly_id, attendance_title,
                    attendance_taken, attendance_time_start, attendance_time_end from employee_attendance_hourly where school_id = $schoolId 
                    and is_deleted = $isDeleted and attendance_time_start >= '$todayDate'
                    and attendance_time_end <= '$tomorrowDate' order by attendance_time_start asc;";
                    $resultListOfHourlyEmployeesAttendanceToday = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendanceToday);

                    while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendanceToday)) {
                        $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                        $attendanceTitle = $row['attendance_title'];
                        $attendanceTaken = $row['attendance_taken'];
                        $attendanceTimeStart = $row['attendance_time_start'];
                        $attendanceTimeEnd = $row['attendance_time_end'];
                        $attendanceForHour = strtotime($attendanceTimeStart);
                        $hourOfAttendance = date('H', $attendanceForHour);

                        $shiftStartTime = $attendanceTimeStart;

                        $attendanceTotal = $attendance->getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                        $attendancePresent = $attendance->getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                        $attendanceAbsent = $attendanceTotal - $attendancePresent;

                        $attendanceTimeStart = new DateTime($attendanceTimeStart);
                        $dateTag = $attendanceTimeStart->format('jS M');
                        $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                        $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                        $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                        if ($attendance->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceHourlyListFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId)) {
                            $employeeAttendanceHourlyListId = $attendance->getEmployeeListHourlyAttendanceIdFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId);

                            $employeeIsPresent = $attendance->getIsPresentFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);
                            if ($employeeIsPresent > 0) {
                                $employeeIsLate = $attendance->getIsLateFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);
                                if ($employeeIsLate > 0) {
                                    $attendanceState = 2;

                                    $attendanceTakenAt = $attendance->getAttendanceTakenAtFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);

                                    $lateBy = strtotime($attendanceTakenAt) - strtotime($shiftStartTime);
                                    $lateBy = $general->secondsToHumanReadable($lateBy, 2);
                                } else {
                                    $attendanceState = 1;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 0;
                                $lateBy = "";
                            }

                            array_push($responseListOfHourlyAttendance, array(
                                '2' => $attendanceTitle,
                                '3' => $attendanceTaken,
                                '4' => $attendanceTimeStart,
                                '5' => $attendanceTimeEnd,
                                '6' => $attendanceTotal,
                                '7' => $attendancePresent,
                                '8' => $attendanceAbsent,
                                '9' => $hourOfAttendance,
                                'a' => 1,
                                'b' => $dateTag,
                                'c' => $attendanceState,
                                'd' => $lateBy
                            ));
                        }
                    }

                    $queryListOfHourlyEmployeesAttendancePreviousHeaders = "select distinct employee_attendance_daily_id 
                    from employee_attendance_hourly where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_end < '$todayDate'
                    order by attendance_time_start desc limit 100;";
                    $resultListOfHourlyEmployeesAttendancePreviousHeaders = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendancePreviousHeaders);
                    while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendancePreviousHeaders)) {
                        $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                        $attendanceDate = $attendance->getAttendanceDateFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);

                        $attendanceTaken = $attendance->getAttendanceTakenFromEmployeeAttendanceDailyId($employeeAttendanceDailyId);

                        if ($attendanceTaken > 0) {
                            if ($attendance->checkIfNonDeletedEmployeeExistsInAttendanceDailyStudentListFromStudentIdAndAttendanceDailyId($employeeId, $employeeAttendanceDailyId)) {
                                $employeeListDailyAttendanceId = $attendance->getNonDeletedEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId);
                                $studentIsPresent = $attendance->getIsPresentFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                                if ($studentIsPresent > 0) {
                                    $studentIsLate = $attendance->getIsLateFromEmployeeListDailyAttendanceId($employeeListDailyAttendanceId);
                                    if ($studentIsLate > 0) {
                                        $attendanceState = 2;
                                    } else {
                                        $attendanceState = 1;
                                    }
                                } else {
                                    $attendanceState = 0;
                                }
                            } else {
                                /*Na*/
                                $attendanceState = 4;
                            }
                        } else {
                            /*Fu*/
                            $attendanceState = 3;
                        }


                        $attendanceDate = new DateTime($attendanceDate);
                        $attendanceDate = $attendanceDate->format('jS M');

                        array_push($responseListOfHourlyAttendanceHeaders, array(
                            '1' => $attendanceDate,
                            '2' => $attendanceState
                        ));
                    }

                    $isDeleted = 0;
                    $queryListOfHourlyEmployeesAttendancePrevious = "select employee_attendance_hourly_id, attendance_title, 
                    attendance_taken, attendance_time_start, attendance_time_end 
                    from employee_attendance_hourly where school_id = $schoolId and is_deleted = $isDeleted and attendance_time_end < '$todayDate'
                    order by attendance_time_start desc limit 100;";
                    $resultListOfHourlyEmployeesAttendancePrevious = mysqli_query($this->con, $queryListOfHourlyEmployeesAttendancePrevious);

                    while ($row = mysqli_fetch_array($resultListOfHourlyEmployeesAttendancePrevious)) {
                        $employeeAttendanceHourlyId = $row['employee_attendance_hourly_id'];
                        $attendanceTitle = $row['attendance_title'];
                        $attendanceTaken = $row['attendance_taken'];
                        $attendanceTimeStart = $row['attendance_time_start'];
                        $attendanceTimeEnd = $row['attendance_time_end'];

                        $attendanceForHour = strtotime($attendanceTimeStart);
                        $hourOfAttendance = date('H', $attendanceForHour);

                        $shiftStartTime = $attendanceTimeStart;

                        $attendanceTotal = $attendance->getTotalNumberOfEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                        $attendancePresent = $attendance->getTotalNumberOfPresentEmployeesFromEmployeeAttendanceHourlyId($employeeAttendanceHourlyId);
                        $attendanceAbsent = $attendanceTotal - $attendancePresent;

                        $attendanceTimeStart = new DateTime($attendanceTimeStart);
                        $dateTag = $attendanceTimeStart->format('jS M');
                        $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                        $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                        $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                        if ($attendance->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceHourlyListFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId)) {
                            $employeeAttendanceHourlyListId = $attendance->getEmployeeListHourlyAttendanceIdFromEmployeeIdAndEmployeeAttendanceHourlyId($employeeId, $employeeAttendanceHourlyId);

                            $employeeIsPresent = $attendance->getIsPresentFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);
                            if ($employeeIsPresent > 0) {
                                $employeeIsLate = $attendance->getIsLateFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);
                                if ($employeeIsLate > 0) {
                                    $attendanceState = 2;

                                    $attendanceTakenAt = $attendance->getAttendanceTakenAtFromEmployeeListHourlyAttendanceId($employeeAttendanceHourlyListId);

                                    $lateBy = strtotime($attendanceTakenAt) - strtotime($shiftStartTime);
                                    $lateBy = $general->secondsToHumanReadable($lateBy, 2);
                                } else {
                                    $attendanceState = 1;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 0;
                                $lateBy = "";
                            }

                            array_push($responseListOfHourlyAttendance, array(
                                '2' => $attendanceTitle,
                                '3' => $attendanceTaken,
                                '4' => $attendanceTimeStart,
                                '5' => $attendanceTimeEnd,
                                '6' => $attendanceTotal,
                                '7' => $attendancePresent,
                                '8' => $attendanceAbsent,
                                '9' => $hourOfAttendance,
                                'a' => 0,
                                'b' => $dateTag,
                                'c' => $attendanceState,
                                'd' => $lateBy
                            ));
                        }
                    }
                } else {
                    $isDeleted = 0;
                    $queryListOfDailyAttendanceToday = "select is_deleted, employee_attendance_daily_id, attendance_title, attendance_total, attendance_present,
                    attendance_absent, attendance_taken, attendance_date from employee_attendance_daily where school_id = $schoolId 
                    and is_deleted = $isDeleted and employee_attendance_daily.attendance_date = '$todayDate' 
                    order by date_created desc;";
                    $resultListOfDailyAttendanceToday = mysqli_query($this->con, $queryListOfDailyAttendanceToday);
                    while ($row = mysqli_fetch_array($resultListOfDailyAttendanceToday)) {
                        $attendanceIsDeleted = $row['is_deleted'];
                        if ($attendanceIsDeleted > 0) {
                            /* Do Nothing*/
                        } else {
                            $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                            $attendanceTitle = $row['attendance_title'];
                            $attendanceTotal = $row['attendance_total'];
                            $attendancePresent = $row['attendance_present'];
                            $attendanceAbsent = $row['attendance_absent'];
                            $attendanceTaken = $row['attendance_taken'];
                            $attendanceForDate = $row['attendance_date'];

                            $attendanceTimeStart = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                            $attendanceTimeEnd = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                            $attendanceDate = strtotime($attendanceForDate);
                            $dayOfMonth = date('d', $attendanceDate);

                            $attendanceTimeStart = new DateTime($attendanceTimeStart);
                            $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                            $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                            $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                            if ($attendance->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId)) {
                                $employeeAttendanceDailyListId = $attendance->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId);

                                $employeeIsPresent = $attendance->getIsPresentFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                                if ($employeeIsPresent > 0) {
                                    $employeeIsLate = $attendance->getIsLateFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                                    if ($employeeIsLate > 0) {
                                        $attendanceState = 2;

                                        $attendanceTakenAt = $attendance->getAttendanceTakenAtFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                                        $shiftStartTime = $employees->getShiftStartTimeFromEmployeeId($employeeId);
                                        $shiftStartTime = $attendanceForDate . " " . $shiftStartTime;

                                        $lateBy = strtotime($attendanceTakenAt) - strtotime($shiftStartTime);
                                        $lateBy = $general->secondsToHumanReadable($lateBy, 2);
                                    } else {
                                        $attendanceState = 1;
                                        $lateBy = "";
                                    }
                                } else {
                                    $attendanceState = 0;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 3;
                                $lateBy = "";
                            }

                            array_push($responseListOfDailyAttendance, array(
                                '2' => $attendanceTitle,
                                '3' => $dayOfMonth,
                                '4' => $attendanceTaken,
                                '5' => $attendanceTimeStart,
                                '6' => $attendanceTimeEnd,
                                '7' => $attendanceTotal,
                                '8' => $attendancePresent,
                                '9' => $attendanceAbsent,
                                'a' => 1,
                                'b' => $attendanceState,
                                'c' => $lateBy
                            ));
                        }
                    }

                    $queryListOfDailyAttendancePrevious = "select is_deleted, employee_attendance_daily_id, attendance_title, attendance_total, attendance_present,
                    attendance_absent, attendance_taken, attendance_date from employee_attendance_daily where school_id = $schoolId and is_deleted = $isDeleted 
                    and employee_attendance_daily.attendance_date < '$todayDate' order by employee_attendance_daily.attendance_date desc;";

                    $resultListOfDailyAttendancePrevious = mysqli_query($this->con, $queryListOfDailyAttendancePrevious);
                    while ($row = mysqli_fetch_array($resultListOfDailyAttendancePrevious)) {
                        $attendanceIsDeleted = $row['is_deleted'];
                        if ($attendanceIsDeleted > 0) {
                            /* Do Nothing*/
                        } else {
                            $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                            $attendanceTitle = $row['attendance_title'];
                            $attendanceTotal = $row['attendance_total'];
                            $attendancePresent = $row['attendance_present'];
                            $attendanceAbsent = $row['attendance_absent'];
                            $attendanceTaken = $row['attendance_taken'];
                            $attendanceForDate = $row['attendance_date'];

                            $attendanceTimeStart = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
                            $attendanceTimeEnd = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
                            $attendanceDate = strtotime($attendanceForDate);
                            $dayOfMonth = date('d', $attendanceDate);

                            $attendanceTimeStart = new DateTime($attendanceTimeStart);
                            $attendanceTimeStart = $attendanceTimeStart->format("g:i A");

                            $attendanceTimeEnd = new DateTime($attendanceTimeEnd);
                            $attendanceTimeEnd = $attendanceTimeEnd->format("g:i A");

                            if ($attendance->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId)) {
                                $employeeAttendanceDailyListId = $attendance->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId);

                                $employeeIsPresent = $attendance->getIsPresentFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                                if ($employeeIsPresent > 0) {
                                    $employeeIsLate = $attendance->getIsLateFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                                    if ($employeeIsLate > 0) {
                                        $attendanceState = 2;

                                        $attendanceTakenAt = $attendance->getAttendanceTakenAtFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                                        $shiftStartTime = $employees->getShiftStartTimeFromEmployeeId($employeeId);
                                        $shiftStartTime = $attendanceForDate . " " . $shiftStartTime;

                                        $lateBy = strtotime($attendanceTakenAt) - strtotime($shiftStartTime);
                                        $lateBy = $general->secondsToHumanReadable($lateBy, 2);
                                    } else {
                                        $attendanceState = 1;
                                        $lateBy = "";
                                    }
                                } else {
                                    $attendanceState = 0;
                                    $lateBy = "";
                                }
                            } else {
                                $attendanceState = 3;
                                $lateBy = "";
                            }

                            array_push($responseListOfDailyAttendance, array(
                                '2' => $attendanceTitle,
                                '3' => $dayOfMonth,
                                '4' => $attendanceTaken,
                                '5' => $attendanceTimeStart,
                                '6' => $attendanceTimeEnd,
                                '7' => $attendanceTotal,
                                '8' => $attendancePresent,
                                '9' => $attendanceAbsent,
                                'a' => 0,
                                'b' => $attendanceState,
                                'c' => $lateBy
                            ));
                        }
                    }
                }

                if ($hasHourlyAttendance > 0) {
                    if (isset($responseListOfHourlyAttendance)
                    ) {
                        $json = array('1' => $hasHourlyAttendance,
                            '2' => $responseListOfHourlyAttendance
                        );
                        return $json;
                    } else {
                        return false;
                    }
                } else {
                    if (isset($responseListOfDailyAttendance)
                    ) {
                        $json = array('1' => $hasHourlyAttendance,
                            '3' => $responseListOfDailyAttendance
                        );
                        return $json;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function evaluateEmployeeAttendance($schoolId, $employeeUserAccountId, $employeeUserSubAccountType)
    {
        try {
            $attendance = new attendance();
            $user = new user();
            $employees = new employees();

            $employeeUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

            if (strcasecmp($employeeUserAccountType, 'teacher') == 0) {
                $teacher = new teacher();
                $employeeUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($employeeUserAccountId);
                $employeeUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($employeeUserAccountId);
            }else if(strcasecmp($employeeUserAccountType, 'staff') == 0){
                $staff = new staff();
                $employeeUserPrimeId = $staff->getUserPrimeIdFromStaffId($employeeUserAccountId);
                $employeeUserSubAccountType = $staff->getUserSubAccountTypeFromStaffId($employeeUserAccountId);
            }else if(strcasecmp($employeeUserAccountType, 'principal') == 0){
                $principal = new principal();
                $employeeUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($employeeUserAccountId);
                $employeeUserSubAccountType = $principal->getUserSubAccountTypeFromPrincipalId($employeeUserAccountId);
            }else {
                return false;
            }

            if ($employeeUserPrimeId > 0) {
                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                $isDeleted = 0;
                $attendanceTaken = 1;
                $queryListOfEmployeeOverall = "select employee_attendance_daily_id, attendance_total, attendance_present from employee_attendance_daily 
                where school_id = $schoolId and is_deleted = $isDeleted and attendance_taken = $attendanceTaken 
                order by date_created desc";
                $resultListOfEmployeeOverall = mysqli_query($this->con, $queryListOfEmployeeOverall);
                $totalOverall = 0;
                $totalOverallEmployeeAttendance = 0;
                $totalOverallSchoolAttendancePercentage = 0;

                while ($row = mysqli_fetch_array($resultListOfEmployeeOverall)) {
                    $employeeAttendanceDailyId = $row['employee_attendance_daily_id'];
                    $attendanceTotal = $row['attendance_total'];
                    $attendancePresent = $row['attendance_present'];

                    if ($attendance->checkEmployeeIdExistsNonDeletedInEmployeeAttendanceDailyListFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId)) {
                        $employeeAttendanceDailyListId = $attendance->getEmployeeListDailyAttendanceIdFromEmployeeIdAndEmployeeAttendanceDailyId($employeeId, $employeeAttendanceDailyId);

                        $employeeIsPresent = $attendance->getIsPresentFromEmployeeListDailyAttendanceId($employeeAttendanceDailyListId);
                        if ($employeeIsPresent > 0) {
                            $totalOverallEmployeeAttendance++;
                        }

                        $totalOverallAttendancePercentage = $attendancePresent / $attendanceTotal;
                        $totalOverallAttendancePercentage = round($totalOverallAttendancePercentage * 100);

                        $totalOverallSchoolAttendancePercentage = $totalOverallSchoolAttendancePercentage + $totalOverallAttendancePercentage;
                        $totalOverall++;
                    }
                }

                $totalOverallSchoolAttendancePercentage = round($totalOverallSchoolAttendancePercentage / $totalOverall);

                $totalOverallEmployeeAttendancePercentage = ($totalOverallEmployeeAttendance / $totalOverall);
                $totalOverallEmployeeAttendancePercentage = round($totalOverallEmployeeAttendancePercentage * 100);

                $responseListOfEmployeeOverall = array(
                    '1' => $totalOverall,
                    '2' => $totalOverallEmployeeAttendance,
                    '3' => $totalOverallEmployeeAttendancePercentage,
                    '4' => $totalOverallSchoolAttendancePercentage
                );

                return $responseListOfEmployeeOverall;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

