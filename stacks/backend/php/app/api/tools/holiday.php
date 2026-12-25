<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class holiday
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'classes.php';
        require_once 'division.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'teacher.php';
        require_once 'school.php';
        require_once 'notifications.php';
        require_once 'subscription.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createAllHoliday($schoolId, $holidayTitle, $holidayDescription,
                                     $holidayHasImage, $holidayImageLink, $numberOfDays,
                                     $holidayFromDate, $holidayToDate,
                                     $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "all";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();
                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_all (holiday_id) VALUES (?);");
                $stmt->bind_param("i", $holidayId);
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

    public function createSchoolHoliday($schoolId, $holidayTitle, $holidayDescription,
                                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                                        $holidayFromDate, $holidayToDate,
                                        $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "school";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();
                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_school (holiday_id) VALUES (?);");
                $stmt->bind_param("i", $holidayId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createClassHoliday($schoolClassId, $schoolId, $holidayTitle, $holidayDescription,
                                       $holidayHasImage, $holidayImageLink, $numberOfDays,
                                       $holidayFromDate, $holidayToDate,
                                       $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "class";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_class (holiday_id,school_class_id) 
                VALUES (?,?);");
                $stmt->bind_param("ii", $holidayId, $schoolClassId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createDivisionHoliday($schoolDivId, $schoolId, $holidayTitle, $holidayDescription,
                                          $holidayHasImage, $holidayImageLink, $numberOfDays,
                                          $holidayFromDate, $holidayToDate,
                                          $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "division";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_division (holiday_id,school_div_id) VALUES (?,?);");
                $stmt->bind_param("ii", $holidayId, $schoolDivId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createStudentsHoliday($schoolId, $holidayTitle, $holidayDescription,
                                          $holidayHasImage, $holidayImageLink, $numberOfDays,
                                          $holidayFromDate, $holidayToDate,
                                          $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "students";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_students (holiday_id) VALUES (?);");
                $stmt->bind_param("i", $holidayId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createTeachersHoliday($schoolId, $holidayTitle, $holidayDescription,
                                          $holidayHasImage, $holidayImageLink, $numberOfDays,
                                          $holidayFromDate, $holidayToDate,
                                          $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "teachers";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();
                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_teachers (holiday_id) VALUES (?);");
                $stmt->bind_param("i", $holidayId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createStaffHoliday($schoolId, $holidayTitle, $holidayDescription,
                                       $holidayHasImage, $holidayImageLink, $numberOfDays,
                                       $holidayFromDate, $holidayToDate,
                                       $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "staff";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_staff (holiday_id) VALUES (?);");
                $stmt->bind_param("i", $holidayId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createIndividualHoliday($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType,
                                            $schoolId, $holidayTitle, $holidayDescription,
                                            $holidayHasImage, $holidayImageLink, $numberOfDays,
                                            $holidayFromDate, $holidayToDate,
                                            $userPrimeId, $userAccountId, $userSubAccountType, $isLeaveApplication, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "individual";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();
                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_individual (holiday_id,user_prime_id,
                user_account_id,user_sub_account_type,is_leave_application) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiisi", $holidayId, $individualUserPrimeId, $individualUserAccountId,
                    $individualUserSubAccountType, $isLeaveApplication); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();

                if ($isLeaveApplication > 0) {
                    /* Do nothing notification is sent in hr*/
                } else {
                    $this->notifyIndividualUserOfHolidayGiven($schoolId, $holidayTitle,
                        $holidayDescription, $numberOfDays, $holidayFromDate, $holidayToDate,
                        $individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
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

    public function createIndividualHolidayAndReturnHolidayIndividualId($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType,
                                                                        $schoolId, $holidayTitle, $holidayDescription,
                                                                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                                                                        $holidayFromDate, $holidayToDate, $userPrimeId, $userAccountId,
                                                                        $userSubAccountType, $isLeaveApplication, $isRegular)
    {
        /* create entry in main holiday */
        try {
            $stmt = $this->con->prepare("INSERT INTO holidays (school_id, holiday_title, holiday_description, holiday_from_date, 
            holiday_to_date, holiday_has_image,holiday_image_link,notification_sent,holiday_done,holiday_type,number_of_days,is_deleted,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified,is_regular) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $notificationSent = 0;
            $holidayDone = 0;
            $holidayType = "individual";

            $dateCreated = getServerTimeComplete();

            $holidayFromDate = new DateTime($holidayFromDate);
            $holidayFromDate = $holidayFromDate->format("Y-m-d");

            $holidayToDate = new DateTime($holidayToDate);
            $holidayToDate = $holidayToDate->format("Y-m-d");

            $stmt->bind_param("issssisiisiiiisssi", $schoolId, $holidayTitle, $holidayDescription, $holidayFromDate,
                $holidayToDate, $holidayHasImage, $holidayImageLink, $notificationSent, $holidayDone, $holidayType, $numberOfDays, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $isRegular); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $holidayId = mysqli_insert_id($this->con);
                $stmt->close();
                /* Create entry in sub holiday table */
                $stmt = $this->con->prepare("INSERT INTO holiday_individual (holiday_id,user_prime_id,
                user_account_id,user_sub_account_type,is_leave_application) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiisi", $holidayId, $individualUserPrimeId, $individualUserAccountId,
                    $individualUserSubAccountType, $isLeaveApplication); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $holidayIndividualId = mysqli_insert_id($this->con);
                    $stmt->close();
                    return $holidayIndividualId;
                } else {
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

    public function getNotificationSentFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_sent FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function getHolidayDoneFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_done FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayDone);
                $stmt->fetch();
                $stmt->close();
                return $holidayDone;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHolidayFromDateFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_from_date FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayFromDate);
                $stmt->fetch();
                $stmt->close();
                return $holidayFromDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHolidayToDateFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_to_date FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayToDate);
                $stmt->fetch();
                $stmt->close();
                return $holidayToDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolClassIdFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM holiday_class WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function getSchoolDivIdFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM holiday_division WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function getIndividualUserPrimeIdFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM holiday_individual WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function getIndividualUserAccountIdFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM holiday_individual WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function getIndividualUserSubAccountTypeFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM holiday_individual WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    private function getHolidayIndividualIdFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_individual_id FROM holiday_individual WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayIndividualId);
                $stmt->fetch();
                $stmt->close();
                return $holidayIndividualId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsLeaveApplicationFromHolidayIndividualId($holidayIndividualId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_leave_application FROM holiday_individual WHERE holiday_individual_id = ?;");
            $stmt->bind_param("i", $holidayIndividualId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLeaveApplication);
                $stmt->fetch();
                $stmt->close();
                return $isLeaveApplication;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function updateAllHoliday($holidayId, $holidayTitle, $holidayDescription,
                                     $holidayHasImage, $holidayImageLink, $numberOfDays,
                                     $holidayFromDate, $holidayToDate, $isDeleted,
                                     $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,
                created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?,is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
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

    public function updateSchoolHoliday($holidayId, $holidayTitle, $holidayDescription,
                                        $holidayHasImage, $holidayImageLink, $numberOfDays,
                                        $holidayFromDate, $holidayToDate, $isDeleted,
                                        $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {
            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {
            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,
                created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?,is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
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

    public function updateClassHoliday($holidayId, $schoolClassId, $holidayTitle, $holidayDescription,
                                       $holidayHasImage, $holidayImageLink, $numberOfDays,
                                       $holidayFromDate, $holidayToDate, $isDeleted,
                                       $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
                    $stmt = $this->con->prepare("UPDATE holiday_class SET school_class_id = ?
                    WHERE holiday_class.holiday_id = ?;");

                    $stmt->bind_param("ii", $schoolClassId, $holidayId);
                    //Executing the statement
                    $stmt->execute();
                    //Closing the statement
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

    public function updateDivisionHoliday($holidayId, $schoolDivId, $holidayTitle, $holidayDescription,
                                          $holidayHasImage, $holidayImageLink, $numberOfDays,
                                          $holidayFromDate, $holidayToDate, $isDeleted,
                                          $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?,is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
                    $stmt = $this->con->prepare("UPDATE holiday_division SET school_div_id = ?
                    WHERE holiday_division.holiday_id = ?;");

                    $stmt->bind_param("ii", $schoolDivId, $holidayId);
                    //Executing the statement
                    $stmt->execute();
                    //Closing the statement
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

    public function updateStudentsHoliday($holidayId, $holidayTitle, $holidayDescription,
                                          $holidayHasImage, $holidayImageLink, $numberOfDays,
                                          $holidayFromDate, $holidayToDate, $isDeleted,
                                          $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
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

    public function updateTeachersHoliday($holidayId, $holidayTitle, $holidayDescription,
                                          $holidayHasImage, $holidayImageLink, $numberOfDays,
                                          $holidayFromDate, $holidayToDate, $isDeleted,
                                          $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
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

    public function updateStaffHoliday($holidayId, $holidayTitle, $holidayDescription,
                                       $holidayHasImage, $holidayImageLink, $numberOfDays,
                                       $holidayFromDate, $holidayToDate, $isDeleted,
                                       $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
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

    public function updateIndividualHoliday($holidayId, $individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType,
                                            $holidayTitle, $holidayDescription,
                                            $holidayHasImage, $holidayImageLink, $numberOfDays,
                                            $holidayFromDate, $holidayToDate, $isDeleted,
                                            $userPrimeId, $userAccountId, $userSubAccountType, $isRegular)
    {
        if ($this->getHolidayDoneFromHolidayId($holidayId) > 0) {

            return false;
        } elseif ($this->getNotificationSentFromHolidayId($holidayId) > 0) {

            return false;
        } else {
            try {
                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE holidays SET holiday_title = ?, holiday_description = ?, 
                holiday_from_date = ?, holiday_to_date = ?, holiday_has_image = ?, holiday_image_link = ?, 
                number_of_days = ?, is_deleted = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, is_regular = ? WHERE holidays.holiday_id = ?;");

                $dateModified = getServerTimeComplete();

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("Y-m-d");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("Y-m-d");

                $stmt->bind_param("ssssisiiiissii", $holidayTitle, $holidayDescription, $holidayFromDate, $holidayToDate, $holidayHasImage,
                    $holidayImageLink, $numberOfDays, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                    $isRegular, $holidayId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $stmt->close();
                    /* Update Sub Holiday table if needed */
                    $stmt = $this->con->prepare("UPDATE holiday_individual SET user_prime_id = ?, user_account_id = ?,user_sub_account_type = ?
                    WHERE holiday_individual.holiday_id = ?;");

                    $stmt->bind_param("iisi", $individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType, $holidayId);
                    //Executing the statement
                    $stmt->execute();
                    //Closing the statement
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

    public function listOfHolidays($type, $schoolId,
                                   $isDeleted, $showRegular)
    {
        try {
            $holiday = new holiday();
            $todayDate = getTodayDate();

            if ($showRegular > 0) {
                $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days
                from holidays where is_deleted = $isDeleted and school_id = $schoolId and holiday_type = '$type'
                order by holidays.holiday_from_date asc;";
            } else {
                $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days
                from holidays where is_deleted = $isDeleted and school_id = $schoolId and holiday_type = '$type'
                and is_regular = 0 order by holidays.holiday_from_date desc;";
            }


            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                $holidayId = $row['holiday_id'];
                $holidayTitle = $row['holiday_title'];
                $holidayDescription = $row['holiday_description'];
                $holidayFromDate = $row['holiday_from_date'];
                $holidayToDate = $row['holiday_to_date'];
                $holidayHasImage = $row['holiday_has_image'];
                $holidayImageLink = $row['holiday_image_link'];
                $holidayDone = $row['holiday_done'];
                $holidayNumberOfDays = $row['number_of_days'];

                if ($holidayDone > 0) {
                    $holidayDaysToHoliday = "";
                    $holidayDone = 1;
                } else {
                    $holidayDone = 0;
                    $earlier = new DateTime($todayDate);
                    $later = new DateTime($holidayFromDate);
                    $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                }

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("jS, D M Y");

                $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $type);
                $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $type);
                $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $type);
                if ($holidaySentUserHasImage > 0) {
                    $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $type);
                } else {
                    $holidaySentUserImageLink = "";
                }

                $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $type);

                array_push($responseListOfHolidays, array(
                    '1' => $holidayId,
                    '2' => $holidayTitle,
                    '3' => $holidayDescription,
                    '4' => $holidayHasImage,
                    '5' => $holidayImageLink,
                    '6' => $holidayFromDate,
                    '7' => $holidayToDate,
                    '8' => $holidaySentToName,
                    '9' => $holidaySentUserAccountType,
                    'a' => $holidaySentUserHasImage,
                    'b' => $holidaySentUserImageLink,
                    'c' => $holidaySentUserAbb,
                    'd' => $holidayDone,
                    'e' => $holidayNumberOfDays,
                    'f' => $holidayDaysToHoliday
                ));
            }

            if (isset($responseListOfHolidays)) {
                return $responseListOfHolidays;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyHolidays($schoolId, $userPrimeId, $userAccountId,
                                     $userSubAccountType, $showRegular)
    {
        $user = new user();
        $holiday = new holiday();
        $student = new student();
        $guardian = new guardian();

        $responseListOfHolidays = array();

        $isDeleted = 0;
        $addHoliday = false;

        $todayDate = getTodayDate();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch (strtolower($userAccountType)) {
            case "student": {
                $studentSchoolClassId = $student->getSchoolClassIdFromStudentId($userAccountId);
                $studentSchoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);

                if ($showRegular > 0) {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and 
                    (holiday_type = 'all' or holiday_type = 'school' or holiday_type = 'class'
                    or holiday_type = 'division' or holiday_type = 'students' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                } else {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and is_regular = 0 and 
                    (holiday_type = 'all' or holiday_type = 'school' or holiday_type = 'class'
                    or holiday_type = 'division' or holiday_type = 'students' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                }

                $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);

                while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                    $holidayId = $row['holiday_id'];
                    $holidayType = $row['holiday_type'];
                    switch (strtolower($holidayType)) {
                        case "all": {
                            $addHoliday = true;
                        }
                            break;

                        case "school": {
                            $addHoliday = true;
                        }
                            break;

                        case "class": {
                            $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                            if ($schoolClassId == $studentSchoolClassId) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        case "division": {
                            $schoolDivId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                            if ($schoolDivId == $studentSchoolDivId) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        case "students": {
                            $addHoliday = true;
                        }
                            break;

                        case "teachers": {
                            $addHoliday = false;
                        }
                            break;

                        case "staff": {
                            $addHoliday = false;
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                            $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                            $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId and
                                $individualUserAccountId == $userAccountId and
                                $individualUserAccountType == $userAccountType
                            ) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        default: {
                            $addHoliday = false;
                        }
                            break;
                    }

                    if ($addHoliday) {
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $holidayDone = $row['holiday_done'];
                        $holidayNumberOfDays = $row['number_of_days'];

                        if ($holidayDone > 0) {
                            $holidayDaysToHoliday = "";
                        } else {
                            $earlier = new DateTime($todayDate);
                            $later = new DateTime($holidayFromDate);
                            $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                        }

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format("jS, D M Y");

                        $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        if ($holidaySentUserHasImage > 0) {
                            $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        } else {
                            $holidaySentUserImageLink = "";
                        }

                        $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $holidayType);

                        array_push($responseListOfHolidays, array(
                            '1' => $holidayId,
                            '2' => $holidayTitle,
                            '3' => $holidayDescription,
                            '4' => $holidayHasImage,
                            '5' => $holidayImageLink,
                            '6' => $holidayFromDate,
                            '7' => $holidayToDate,
                            '8' => $holidaySentToName,
                            '9' => $holidaySentUserAccountType,
                            'a' => $holidaySentUserHasImage,
                            'b' => $holidaySentUserImageLink,
                            'c' => $holidaySentUserAbb,
                            'd' => $holidayDone,
                            'e' => $holidayNumberOfDays,
                            'f' => $holidayDaysToHoliday
                        ));
                    }
                }
            }
                break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);

                $studentSchoolClassId = $student->getSchoolClassIdFromStudentId($studentId);
                $studentSchoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                if ($showRegular > 0) {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and 
                    (holiday_type = 'all' or holiday_type = 'school' or holiday_type = 'class'
                    or holiday_type = 'division' or holiday_type = 'students' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                } else {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and is_regular = 0 and 
                    (holiday_type = 'all' or holiday_type = 'school' or holiday_type = 'class'
                    or holiday_type = 'division' or holiday_type = 'students' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                }

                $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);

                while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                    $holidayId = $row['holiday_id'];
                    $holidayType = $row['holiday_type'];
                    switch (strtolower($holidayType)) {
                        case "all": {
                            $addHoliday = true;
                        }
                            break;

                        case "school": {
                            $addHoliday = true;
                        }
                            break;

                        case "class": {
                            $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                            if ($schoolClassId == $studentSchoolClassId) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        case "division": {
                            $schoolDivId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                            if ($schoolDivId == $studentSchoolDivId) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        case "students": {
                            $addHoliday = true;
                        }
                            break;

                        case "teachers": {
                            $addHoliday = false;
                        }
                            break;

                        case "staff": {
                            $addHoliday = false;
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                            $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                            $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            $studentUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($studentUserSubAccountType);

                            if ($individualUserPrimeId == $studentUserPrimeId and
                                $individualUserAccountId == $studentId and
                                $individualUserAccountType == $studentUserAccountType
                            ) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        default: {
                            $addHoliday = false;
                        }
                            break;
                    }

                    if ($addHoliday) {
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $holidayDone = $row['holiday_done'];
                        $holidayNumberOfDays = $row['number_of_days'];

                        if ($holidayDone > 0) {
                            $holidayDaysToHoliday = "";
                        } else {
                            $earlier = new DateTime($todayDate);
                            $later = new DateTime($holidayFromDate);
                            $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                        }

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format("jS, D M Y");

                        $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        if ($holidaySentUserHasImage > 0) {
                            $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        } else {
                            $holidaySentUserImageLink = "";
                        }

                        $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $holidayType);

                        array_push($responseListOfHolidays, array(
                            '1' => $holidayId,
                            '2' => $holidayTitle,
                            '3' => $holidayDescription,
                            '4' => $holidayHasImage,
                            '5' => $holidayImageLink,
                            '6' => $holidayFromDate,
                            '7' => $holidayToDate,
                            '8' => $holidaySentToName,
                            '9' => $holidaySentUserAccountType,
                            'a' => $holidaySentUserHasImage,
                            'b' => $holidaySentUserImageLink,
                            'c' => $holidaySentUserAbb,
                            'd' => $holidayDone,
                            'e' => $holidayNumberOfDays,
                            'f' => $holidayDaysToHoliday
                        ));
                    }
                }
            }
                break;

            case "teacher": {
                if ($showRegular > 0) {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and 
                    (holiday_type = 'all' or holiday_type = 'teachers' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                } else {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and is_regular = 0 and 
                    (holiday_type = 'all' or holiday_type = 'teachers' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                }

                $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
                while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                    $holidayId = $row['holiday_id'];
                    $holidayType = $row['holiday_type'];
                    switch (strtolower($holidayType)) {
                        case "all": {
                            $addHoliday = true;
                        }
                            break;

                        case "school": {
                            $addHoliday = false;
                        }
                            break;

                        case "class": {
                            $addHoliday = false;
                        }
                            break;

                        case "division": {
                            $addHoliday = false;
                        }
                            break;

                        case "students": {
                            $addHoliday = false;
                        }
                            break;

                        case "teachers": {
                            $addHoliday = true;
                        }
                            break;

                        case "staff": {
                            $addHoliday = false;
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                            $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                            $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId and
                                $individualUserAccountId == $userAccountId and
                                $individualUserAccountType == $userAccountType
                            ) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        default: {
                            $addHoliday = false;
                        }
                            break;
                    }

                    if ($addHoliday) {
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $holidayDone = $row['holiday_done'];
                        $holidayNumberOfDays = $row['number_of_days'];

                        if ($holidayDone > 0) {
                            $holidayDaysToHoliday = "";
                        } else {
                            $earlier = new DateTime($todayDate);
                            $later = new DateTime($holidayFromDate);
                            $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                        }

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format("jS, D M Y");

                        $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        if ($holidaySentUserHasImage > 0) {
                            $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        } else {
                            $holidaySentUserImageLink = "";
                        }

                        $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $holidayType);

                        array_push($responseListOfHolidays, array(
                            '1' => $holidayId,
                            '2' => $holidayTitle,
                            '3' => $holidayDescription,
                            '4' => $holidayHasImage,
                            '5' => $holidayImageLink,
                            '6' => $holidayFromDate,
                            '7' => $holidayToDate,
                            '8' => $holidaySentToName,
                            '9' => $holidaySentUserAccountType,
                            'a' => $holidaySentUserHasImage,
                            'b' => $holidaySentUserImageLink,
                            'c' => $holidaySentUserAbb,
                            'd' => $holidayDone,
                            'e' => $holidayNumberOfDays,
                            'f' => $holidayDaysToHoliday
                        ));
                    }
                }
            }
                break;

            case "staff": {
                if ($showRegular > 0) {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and 
                    (holiday_type = 'all' or holiday_type = 'staff' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                } else {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and is_regular = 0 and 
                    (holiday_type = 'all' or holiday_type = 'staff' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                }

                $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
                while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                    $holidayId = $row['holiday_id'];
                    $holidayType = $row['holiday_type'];
                    switch (strtolower($holidayType)) {
                        case "all": {
                            $addHoliday = true;
                        }
                            break;

                        case "school": {
                            $addHoliday = false;
                        }
                            break;

                        case "class": {
                            $addHoliday = false;
                        }
                            break;

                        case "division": {
                            $addHoliday = false;
                        }
                            break;

                        case "students": {
                            $addHoliday = false;
                        }
                            break;

                        case "teachers": {
                            $addHoliday = false;
                        }
                            break;

                        case "staff": {
                            $addHoliday = true;
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                            $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                            $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId and
                                $individualUserAccountId == $userAccountId and
                                $individualUserAccountType == $userAccountType
                            ) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        default: {
                            $addHoliday = false;
                        }
                            break;
                    }

                    if ($addHoliday) {
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $holidayDone = $row['holiday_done'];
                        $holidayNumberOfDays = $row['number_of_days'];

                        if ($holidayDone > 0) {
                            $holidayDaysToHoliday = "";
                        } else {
                            $earlier = new DateTime($todayDate);
                            $later = new DateTime($holidayFromDate);
                            $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                        }

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format("jS, D M Y");

                        $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        if ($holidaySentUserHasImage > 0) {
                            $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        } else {
                            $holidaySentUserImageLink = "";
                        }

                        $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $holidayType);

                        array_push($responseListOfHolidays, array(
                            '1' => $holidayId,
                            '2' => $holidayTitle,
                            '3' => $holidayDescription,
                            '4' => $holidayHasImage,
                            '5' => $holidayImageLink,
                            '6' => $holidayFromDate,
                            '7' => $holidayToDate,
                            '8' => $holidaySentToName,
                            '9' => $holidaySentUserAccountType,
                            'a' => $holidaySentUserHasImage,
                            'b' => $holidaySentUserImageLink,
                            'c' => $holidaySentUserAbb,
                            'd' => $holidayDone,
                            'e' => $holidayNumberOfDays,
                            'f' => $holidayDaysToHoliday
                        ));
                    }
                }
            }
                break;

            case "principal":
            case "trustee": {
                if ($showRegular > 0) {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and 
                    (holiday_type = 'all' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                } else {
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and is_regular = 0 and 
                    (holiday_type = 'all' or holiday_type = 'individual')
                    order by holidays.holiday_from_date asc;";
                }

                $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
                while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                    $holidayId = $row['holiday_id'];
                    $holidayType = $row['holiday_type'];
                    switch (strtolower($holidayType)) {
                        case "all": {
                            $addHoliday = true;
                        }
                            break;

                        case "school": {
                            $addHoliday = false;
                        }
                            break;

                        case "class": {
                            $addHoliday = false;
                        }
                            break;

                        case "division": {
                            $addHoliday = false;
                        }
                            break;

                        case "students": {
                            $addHoliday = false;
                        }
                            break;

                        case "teachers": {
                            $addHoliday = false;
                        }
                            break;

                        case "staff": {
                            $addHoliday = false;
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                            $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                            $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId and
                                $individualUserAccountId == $userAccountId and
                                $individualUserAccountType == $userAccountType
                            ) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        default: {
                            $addHoliday = false;
                        }
                            break;
                    }

                    if ($addHoliday) {
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $holidayDone = $row['holiday_done'];
                        $holidayNumberOfDays = $row['number_of_days'];

                        if ($holidayDone > 0) {
                            $holidayDaysToHoliday = "";
                        } else {
                            $earlier = new DateTime($todayDate);
                            $later = new DateTime($holidayFromDate);
                            $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                        }

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format("jS, D M Y");

                        $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        if ($holidaySentUserHasImage > 0) {
                            $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        } else {
                            $holidaySentUserImageLink = "";
                        }

                        $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $holidayType);

                        array_push($responseListOfHolidays, array(
                            '1' => $holidayId,
                            '2' => $holidayTitle,
                            '3' => $holidayDescription,
                            '4' => $holidayHasImage,
                            '5' => $holidayImageLink,
                            '6' => $holidayFromDate,
                            '7' => $holidayToDate,
                            '8' => $holidaySentToName,
                            '9' => $holidaySentUserAccountType,
                            'a' => $holidaySentUserHasImage,
                            'b' => $holidaySentUserImageLink,
                            'c' => $holidaySentUserAbb,
                            'd' => $holidayDone,
                            'e' => $holidayNumberOfDays,
                            'f' => $holidayDaysToHoliday
                        ));
                    }
                }
            }
                break;

            case "exstudent": {
                if($showRegular > 0){
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and holiday_type = 'all'
                    order by holidays.holiday_from_date asc;";
                }else{
                    $queryListOfHolidays = "select holiday_id, holiday_title, holiday_description, holiday_from_date,
                    holiday_from_date, holiday_to_date, holiday_has_image, holiday_image_link, holiday_done, number_of_days, 
                    holiday_type from holidays where is_deleted = $isDeleted and school_id = $schoolId and is_regular = 0 
                    and holiday_type = 'all' order by holidays.holiday_from_date asc;";
                }

                $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
                while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                    $holidayId = $row['holiday_id'];
                    $holidayType = $row['holiday_type'];
                    switch (strtolower($holidayType)) {
                        case "all": {
                            $addHoliday = true;
                        }
                            break;

                        case "school": {
                            $addHoliday = false;
                        }
                            break;

                        case "class": {
                            $addHoliday = false;
                        }
                            break;

                        case "division": {
                            $addHoliday = false;
                        }
                            break;

                        case "students": {
                            $addHoliday = false;
                        }
                            break;

                        case "teachers": {
                            $addHoliday = false;
                        }
                            break;

                        case "staff": {
                            $addHoliday = false;
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                            $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                            $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId and
                                $individualUserAccountId == $userAccountId and
                                $individualUserAccountType == $userAccountType
                            ) {
                                $addHoliday = true;
                            } else {
                                $addHoliday = false;
                            }
                        }
                            break;

                        default: {
                            $addHoliday = false;
                        }
                            break;
                    }

                    if ($addHoliday) {
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $holidayDone = $row['holiday_done'];
                        $holidayNumberOfDays = $row['number_of_days'];

                        if ($holidayDone > 0) {
                            $holidayDaysToHoliday = "";
                        } else {
                            $earlier = new DateTime($todayDate);
                            $later = new DateTime($holidayFromDate);
                            $holidayDaysToHoliday = $later->diff($earlier)->format("%a");
                        }

                        $holidayFromDate = new DateTime($holidayFromDate);
                        $holidayFromDate = $holidayFromDate->format("jS, D M Y");

                        $holidayToDate = new DateTime($holidayToDate);
                        $holidayToDate = $holidayToDate->format("jS, D M Y");

                        $holidaySentToName = $holiday->getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserAccountType = $holiday->getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        $holidaySentUserHasImage = $holiday->getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        if ($holidaySentUserHasImage > 0) {
                            $holidaySentUserImageLink = $holiday->getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $holidayType);
                        } else {
                            $holidaySentUserImageLink = "";
                        }

                        $holidaySentUserAbb = $holiday->getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $holidayType);

                        array_push($responseListOfHolidays, array(
                            '1' => $holidayId,
                            '2' => $holidayTitle,
                            '3' => $holidayDescription,
                            '4' => $holidayHasImage,
                            '5' => $holidayImageLink,
                            '6' => $holidayFromDate,
                            '7' => $holidayToDate,
                            '8' => $holidaySentToName,
                            '9' => $holidaySentUserAccountType,
                            'a' => $holidaySentUserHasImage,
                            'b' => $holidaySentUserImageLink,
                            'c' => $holidaySentUserAbb,
                            'd' => $holidayDone,
                            'e' => $holidayNumberOfDays,
                            'f' => $holidayDaysToHoliday
                        ));
                    }
                }
            }
                break;
        }

        if (isset($responseListOfHolidays)) {
            return $responseListOfHolidays;
        } else {
            return false;
        }
    }

    public function listOfSchoolHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => 0,
                    'holiday_icon_image_link' => "",
                    'holiday_icon_abb' => "HOL",
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $class = new classes();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                $schoolClassId = $this->getSchoolClassIdFromHolidayId($row['holiday_id']);
                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => $schoolClassHasImage,
                    'holiday_icon_image_link' => $schoolClassImageLink,
                    'holiday_icon_abb' => $schoolClassAbb,
                    'holiday_school_class_id' => $schoolClassId,
                    'holiday_school_class_name' => $schoolClassName,
                    'holiday_school_class_has_image' => $schoolClassHasImage,
                    'holiday_school_class_image_link' => $schoolClassImageLink,
                    'holiday_school_class_abb' => $schoolClassAbb,
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDivisionHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $division = new division();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                $schoolDivId = $this->getSchoolDivIdFromHolidayId($row['holiday_id']);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => $schoolDivHasImage,
                    'holiday_icon_image_link' => $schoolDivImageLink,
                    'holiday_icon_abb' => $schoolDivAbb,
                    'holiday_school_div_id' => $schoolDivId,
                    'holiday_school_div_name' => $schoolDivName,
                    'holiday_school_div_has_image' => $schoolDivHasImage,
                    'holiday_school_div_image_link' => $schoolDivImageLink,
                    'holiday_school_div_abb' => $schoolDivAbb,
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentsHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => 0,
                    'holiday_icon_image_link' => "",
                    'holiday_icon_abb' => "HOL",
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeachersHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => 0,
                    'holiday_icon_image_link' => "",
                    'holiday_icon_abb' => "HOL",
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStaffHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => 0,
                    'holiday_icon_image_link' => "",
                    'holiday_icon_abb' => "HOL",
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfIndividualHoliday($schoolId, $isDeleted)
    {
        try {
            $user = new user();

            $queryListOfHolidays = "select * from holidays where is_deleted = $isDeleted and school_id = $schoolId order by holiday_from_date desc;";
            $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
            $responseListOfHolidays = array();

            while ($row = mysqli_fetch_array($resultListOfHolidays)) {

                $individualUserPrimeId = $this->getIndividualUserPrimeIdFromHolidayId($row['holiday_id']);
                $individualUserAccountId = $this->getIndividualUserAccountIdFromHolidayId($row['holiday_id']);
                $individualUserSubAccountType = $this->getIndividualUserSubAccountTypeFromHolidayId($row['holiday_id']);
                $individualUserHasImage = $user->getOfficialUserHasPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                $individualUserImageLink = $user->getOfficialUserPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                $individualUserName = $user->getOfficialUserName($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                $individualUserAbb = $user->getOfficialUserAbb($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);

                array_push($responseListOfHolidays, array(
                    'holiday_id' => $row['holiday_id'],
                    'holiday_title' => $row['holiday_title'],
                    'holiday_description' => $row['holiday_description'],
                    'holiday_from_date' => $row['holiday_from_date'],
                    'holiday_to_date' => $row['holiday_to_date'],
                    'holiday_has_image' => $row['holiday_has_image'],
                    'holiday_image_link' => $row['holiday_image_link'],
                    'holiday_notification_sent' => $row['notification_sent'],
                    'holiday_done' => $row['holiday_done'],
                    'holiday_type' => $row['holiday_type'],
                    'holiday_number_of_days' => $row['number_of_days'],
                    'holiday_is_deleted' => $row['is_deleted'],
                    'holiday_icon_has_image' => $individualUserHasImage,
                    'holiday_icon_image_link' => $individualUserImageLink,
                    'holiday_icon_abb' => $individualUserAbb,
                    'holiday_individual_user_prime_id' => $individualUserPrimeId,
                    'holiday_individual_user_account_id' => $individualUserAccountId,
                    'holiday_individual_user_sub_account_type' => $individualUserSubAccountType,
                    'holiday_individual_user_name' => $individualUserName,
                    'holiday_individual_user_has_image' => $individualUserHasImage,
                    'holiday_individual_user_image_link' => $individualUserImageLink,
                    'holiday_individual_user_abb' => $individualUserAbb,
                    'holiday_created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'holiday_created_by_user_account_id' => $row['created_by_user_account_id'],
                    'holiday_created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'holiday_created_by_user_name' => $user->getOfficialUserName($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_has_image' => $user->getOfficialUserHasPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_image_link' => $user->getOfficialUserPic($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type']),
                    'holiday_created_by_user_abb' => $user->getOfficialUserAbb($row['created_by_user_prime_id'], $row['created_by_user_account_id'], $row['created_by_user_sub_account_type'])
                ));
            }

            if (isset($responseListOfHolidays)) {
                $json = array('list_of_holidays' => $responseListOfHolidays);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserHasJustHolidayNoLeaveFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        //$holidayClassType = "class";
        //$holidayDivisionType = "division";
        $holidayStudentsType = "students";
        $holidayTeacherType = "teachers";
        $holidayStaffType = "staff";
        //$holidayIndividualType = "individual";
        $isDeleted = 0;
        $tempStrtTimeTodayDate = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        switch ($userAccountType) {
            case "student": {
                /*check all students and school*/
                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType,
                        $holidaySchoolType, $holidayStudentsType, $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check class*/
                        {
                            $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                            $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
                            } else {
                                /*check division*/
                                {
                                    $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                                    $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                                    $holidayDetector = 0;
                                    while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                        if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return true;
                                    } else {
                                        /*check individual*/
                                        {
                                            $queryListOfIndividualHolidays = "select holiday_id,is_leave_application from holiday_individual where user_prime_id = $userPrimeId;";
                                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                            $holidayDetector = 0;
                                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                                if ($row['is_leave_application'] > 0) {
                                                    /*Do nothing*/
                                                } else {
                                                    date_default_timezone_set('Asia/Kolkata');
                                                    $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                                    $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                                    if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                                        $holidayDetector++;
                                                        if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                            $holidayDetector--;
                                                        }
                                                    }
                                                }

                                            }
                                            if ($holidayDetector > 0) {
                                                /*Yes its a holiday*/
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        }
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
                break;

            case "guardian": {
                /*check all students and school*/
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($studentId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType,
                        $holidaySchoolType, $holidayStudentsType, $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check class*/
                        {
                            $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                            $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
                            } else {
                                /*check division*/
                                {
                                    $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                                    $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                                    $holidayDetector = 0;
                                    while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                        if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return true;
                                    } else {
                                        /*check individual*/
                                        {
                                            $queryListOfIndividualHolidays = "select holiday_id,is_leave_application from holiday_individual where user_prime_id = $studentUserPrimeId;";
                                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                            $holidayDetector = 0;
                                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                                if ($row['is_leave_application'] > 0) {
                                                    /*Do nothing*/
                                                } else {
                                                    date_default_timezone_set('Asia/Kolkata');
                                                    $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                                    $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                                    if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                                        $holidayDetector++;
                                                        if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                            $holidayDetector--;
                                                        }
                                                    }
                                                }

                                            }
                                            if ($holidayDetector > 0) {
                                                /*Yes its a holiday*/
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        }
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
                break;

            case "teacher": {
                /*check all teachers and school*/
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType,
                        $holidaySchoolType, $holidayTeacherType, $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id,is_leave_application from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                if ($row['is_leave_application'] > 0) {
                                    /*Do nothing*/
                                } else {
                                    date_default_timezone_set('Asia/Kolkata');
                                    $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                    $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                    if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                        $holidayDetector++;
                                        if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                            $holidayDetector--;
                                        }
                                    }
                                }

                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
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
                break;

            case "staff": {
                /*check all staff*/
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iissss", $schoolId, $isDeleted,
                        $holidayAllType, $holidayStaffType, $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id,is_leave_application from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                if ($row['is_leave_application'] > 0) {
                                    /*Do nothing*/
                                } else {
                                    date_default_timezone_set('Asia/Kolkata');
                                    $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                    $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                    if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                        $holidayDetector++;
                                        if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                            $holidayDetector--;
                                        }
                                    }
                                }

                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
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
                break;

            case "principal": {
                /*check all staff*/
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iissss", $schoolId, $isDeleted, $holidayAllType,
                        $holidayStaffType, $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id,is_leave_application from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                if ($row['is_leave_application'] > 0) {
                                    /*Do nothing*/
                                } else {
                                    date_default_timezone_set('Asia/Kolkata');
                                    $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                    $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                    if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                        $holidayDetector++;
                                        if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                            $holidayDetector--;
                                        }
                                    }
                                }

                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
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
                break;

            default: {

            }
                return false;
        }
    }

    public function getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        //$holidayClassType = "class";
        //$holidayDivisionType = "division";
        $holidayStudentsType = "students";
        $holidayTeacherType = "teachers";
        $holidayStaffType = "staff";
        //$holidayIndividualType = "individual";
        $isDeleted = 0;

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        $tempStrtTimeTodayDate = strtotime($todayDate);

        switch ($userAccountType) {
            case "student": {
                /*check all students and school*/
                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType, $holidaySchoolType, $holidayStudentsType,
                        $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check class*/
                        {
                            $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                            $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
                            } else {
                                /*check division*/
                                {
                                    $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                                    $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                                    $holidayDetector = 0;
                                    while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                        if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return true;
                                    } else {
                                        /*check individual*/
                                        {
                                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                            $holidayDetector = 0;
                                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                                date_default_timezone_set('Asia/Kolkata');
                                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                                    $holidayDetector++;
                                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                        $holidayDetector--;
                                                    }
                                                }
                                            }
                                            if ($holidayDetector > 0) {
                                                /*Yes its a holiday*/
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        }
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
                break;

            case "guardian": {
                /*check all students and school*/
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($studentId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType, $holidaySchoolType, $holidayStudentsType,
                        $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check class*/
                        {
                            $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                            $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
                            } else {
                                /*check division*/
                                {
                                    $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                                    $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                                    $holidayDetector = 0;
                                    while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                        if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return true;
                                    } else {
                                        /*check individual*/
                                        {
                                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $studentUserPrimeId;";
                                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                            $holidayDetector = 0;
                                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                                date_default_timezone_set('Asia/Kolkata');
                                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                                    $holidayDetector++;
                                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                        $holidayDetector--;
                                                    }
                                                }
                                            }
                                            if ($holidayDetector > 0) {
                                                /*Yes its a holiday*/
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        }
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
                break;

            case "teacher": {
                /*check all teachers and school*/
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType, $holidaySchoolType, $holidayTeacherType,
                        $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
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
                break;

            case "staff": {
                /*check all staff*/
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iissss", $schoolId, $isDeleted, $holidayAllType, $holidayStaffType,
                        $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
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
                break;

            case "principal": {
                /*check all staff*/
                try {
                    $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
                    $stmt->bind_param("iissss", $schoolId, $isDeleted, $holidayAllType,
                        $holidayStaffType, $todayDate, $todayDate);
                    $stmt->execute();
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        $stmt->close();
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));
                                if ($holidayFromDate <= $tempStrtTimeTodayDate and $holidayToDate > $tempStrtTimeTodayDate) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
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
                break;

            default: {

            }
                return false;
        }
    }

    public function getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        //$holidayClassType = "class";
        //$holidayDivisionType = "division";
        $holidayStudentsType = "students";
        $holidayTeacherType = "teachers";
        $holidayStaffType = "staff";
        //$holidayIndividualType = "individual";
        $isDeleted = 0;
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        switch ($userAccountType) {
            case "student": {
                /*check all students and school*/
                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);

                try {
                    $queryListOfSchoolHolidays = "SELECT holiday_id, holiday_from_date, holiday_to_date FROM holidays 
                    WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
                    $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($row['holiday_from_date']);
                        $holidayToDate = strtotime($row['holiday_to_date']);

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        return $returnHolidayId;
                    } else {
                        /*check class*/
                        {
                            $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                            $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
                            } else {
                                /*check division*/
                                {
                                    $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                                    $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                                    $holidayDetector = 0;
                                    $returnHolidayId = 0;
                                    while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            } else if ($holidayDetector == 1) {
                                                $returnHolidayId = $row['holiday_id'];
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return $returnHolidayId;
                                    } else {
                                        /*check individual*/
                                        {
                                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                            $holidayDetector = 0;
                                            $returnHolidayId = 0;
                                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                                date_default_timezone_set('Asia/Kolkata');
                                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                                    $holidayDetector++;
                                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                        $holidayDetector--;
                                                    } else if ($holidayDetector == 1) {
                                                        $returnHolidayId = $row['holiday_id'];
                                                    }
                                                }
                                            }
                                            if ($holidayDetector > 0) {
                                                /*Yes its a holiday*/
                                                return $returnHolidayId;
                                            } else {
                                                return false;
                                            }
                                        }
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
                break;

            case "guardian": {
                /*check all students and school*/
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($studentId);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                try {
                    $queryListOfSchoolHolidays = "SELECT holiday_id, holiday_from_date, holiday_to_date FROM holidays 
                    WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
                    $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($row['holiday_from_date']);
                        $holidayToDate = strtotime($row['holiday_to_date']);

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        return $returnHolidayId;
                    } else {
                        /*check class*/
                        {
                            $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                            $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
                            } else {
                                /*check division*/
                                {
                                    $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                                    $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                                    $holidayDetector = 0;
                                    $returnHolidayId = 0;
                                    while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            } else if ($holidayDetector == 1) {
                                                $returnHolidayId = $row['holiday_id'];
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return $returnHolidayId;
                                    } else {
                                        /*check individual*/
                                        {
                                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $studentUserPrimeId;";
                                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                            $holidayDetector = 0;
                                            $returnHolidayId = 0;
                                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                                date_default_timezone_set('Asia/Kolkata');
                                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                                    $holidayDetector++;
                                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                        $holidayDetector--;
                                                    } else if ($holidayDetector == 1) {
                                                        $returnHolidayId = $row['holiday_id'];
                                                    }
                                                }
                                            }
                                            if ($holidayDetector > 0) {
                                                /*Yes its a holiday*/
                                                return $returnHolidayId;
                                            } else {
                                                return false;
                                            }
                                        }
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
                break;

            case "teacher": {
                /*check all teachers and school*/
                try {
                    $queryListOfSchoolHolidays = "SELECT holiday_id, holiday_from_date, holiday_to_date FROM holidays 
                    WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayTeacherType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
                    $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($row['holiday_from_date']);
                        $holidayToDate = strtotime($row['holiday_to_date']);

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        return $returnHolidayId;
                    } else {
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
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
                break;

            case "staff": {
                /*check all staff*/
                try {
                    $queryListOfSchoolHolidays = "SELECT holiday_id, holiday_from_date, holiday_to_date FROM holidays 
                    WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidayStaffType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
                    $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($row['holiday_from_date']);
                        $holidayToDate = strtotime($row['holiday_to_date']);

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        return $returnHolidayId;
                    } else {
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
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
                break;

            case "principal": {
                /*check all staff*/
                try {
                    $queryListOfSchoolHolidays = "SELECT holiday_id, holiday_from_date, holiday_to_date FROM holidays 
                    WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidayStaffType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
                    $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($row['holiday_from_date']);
                        $holidayToDate = strtotime($row['holiday_to_date']);

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        return $returnHolidayId;
                    } else {
                        /*check individual*/
                        {
                            $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $userPrimeId;";
                            $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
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
                break;

            default: {

            }
                return false;
        }
    }

    public function getHolidayTitleFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_title FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayTitle);
                $stmt->fetch();
                $stmt->close();
                return $holidayTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHolidayDescriptionFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_description FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayDescription);
                $stmt->fetch();
                $stmt->close();
                return $holidayDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHolidayHasImageFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_has_image FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayHasImage);
                $stmt->fetch();
                $stmt->close();
                return $holidayHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHolidayImageLinkFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_image_link FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayImageLink);
                $stmt->fetch();
                $stmt->close();
                return $holidayImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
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

    public function getAllHasHolidayFromDate($todayDate, $schoolId)
    {
        /*check all students and school*/
        $holidayAllType = "all";

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND holiday_type = ? AND (holiday_from_date <= ? AND holiday_to_date > ?) ORDER BY holiday_from_date;");
            $stmt->bind_param("iisss", $schoolId, $isDeleted, $holidayAllType, $todayDate, $todayDate);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    /*Yes its a holiday*/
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

    public function getSchoolHasHolidayFromDate($todayDate, $schoolId)
    {
        /*check all students and school*/
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= '$todayDate' 
                    AND holiday_to_date > '$todayDate') ORDER BY holiday_from_date;");
            $stmt->bind_param("iisss", $schoolId, $isDeleted, $holidayAllType, $holidaySchoolType, $holidayStudentsType);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    /*Yes its a holiday*/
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

    public function getSchoolHolidayIdFromDate($todayDate, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $isDeleted = 0;

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_id,holiday_from_date,holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            $returnHolidayId = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDate and $holidayToDate > $todayDate) {
                    $holidayDetector++;
                    if ($holidayDetector == 1) {
                        $returnHolidayId = $row['holiday_id'];
                    }
                }
            }
            if ($holidayDetector > 0) {
                return $returnHolidayId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolClassHasHolidayFromDate($todayDate, $schoolClassId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $isDeleted = 0;
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_id,holiday_from_date,holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                    $holidayDetector++;
                }
            }
            if ($holidayDetector > 0) {
                return true;
            } else {
                /*check class*/
                {
                    $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                    $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                    $holidayDetector = 0;
                    while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return true;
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

    public function getSchoolClassHolidayIdFromDate($todayDate, $schoolClassId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $isDeleted = 0;
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_id,holiday_from_date,holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            $returnHolidayId = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                    $holidayDetector++;
                    if ($holidayDetector == 1) {
                        $returnHolidayId = $row['holiday_id'];
                    }
                }
            }
            if ($holidayDetector > 0) {
                return $returnHolidayId;
            } else {
                /*check class*/
                {
                    $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                    $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            } else if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return $returnHolidayId;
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

    public function getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $isDeleted = 0;
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_from_date,holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                    $holidayDetector++;
                }
            }
            if ($holidayDetector > 0) {
                return true;
            } else {
                /*check class*/
                {
                    $division = new division();
                    $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                    $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                    $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                    $holidayDetector = 0;
                    while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        /*check division*/
                        {
                            $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                            $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
                            } else {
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

    public function getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $isDeleted = 0;
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_id,holiday_from_date,holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            $returnHolidayId = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                    $holidayDetector++;
                    if ($holidayDetector == 1) {
                        $returnHolidayId = $row['holiday_id'];
                    }
                }
            }
            if ($holidayDetector > 0) {
                return $returnHolidayId;
            } else {
                /*check class*/
                {
                    $division = new division();
                    $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                    $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                    $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            } else if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return $returnHolidayId;
                    } else {
                        /*check division*/
                        {
                            $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                            $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
                            } else {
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

    public function getTeacherHasHolidayFromDate($todayDate, $teacherId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayTeacherType = "teachers";
        $isDeleted = 0;
        $teacher = new teacher();
        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? AND holiday_to_date > ?);");
            $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType, $holidaySchoolType, $holidayTeacherType, $todayDate, $todayDate);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                $stmt->close();
                /*Yes its a holiday*/
                return true;
            } else {
                $stmt->close();
                /*check individual*/
                {
                    $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $teacherUserPrimeId;";
                    $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                    $holidayDetector = 0;
                    while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return true;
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

    public function getTeacherHolidayIdFromDate($todayDate, $teacherId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayTeacherType = "teachers";
        $isDeleted = 0;
        $teacher = new teacher();
        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_id, holiday_from_date, holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayTeacherType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            $returnHolidayId = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                    $holidayDetector++;
                    if ($holidayDetector == 1) {
                        $returnHolidayId = $row['holiday_id'];
                    }
                }
            }
            if ($holidayDetector > 0) {
                return $returnHolidayId;
            } else {
                /*check individual*/
                {
                    $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $teacherUserPrimeId;";
                    $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            } else if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return $returnHolidayId;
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

    public function getStudentHasHolidayFromDate($todayDate, $studentId, $schoolId)
    {
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $student = new student();
        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $schoolClassId = $student->getClassIdFromStudentId($studentId);
        $schoolDivId = $student->getDivIdFromStudentId($studentId);
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $stmt = $this->con->prepare("SELECT holiday_id FROM holidays WHERE school_id = ? AND is_deleted = ?
                    AND (holiday_type = ? OR holiday_type = ? OR holiday_type = ?) AND (holiday_from_date <= ? 
                    AND holiday_to_date > ?);");
            $stmt->bind_param("iisssss", $schoolId, $isDeleted, $holidayAllType,
                $holidaySchoolType, $holidayStudentsType, $todayDate, $todayDate);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                $stmt->close();
                /*Yes its a holiday*/
                return true;
            } else {
                $stmt->close();
                /*check class*/
                {
                    $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                    $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                    $holidayDetector = 0;
                    while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return true;
                    } else {
                        /*check division*/
                        {
                            $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                            $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                            $holidayDetector = 0;
                            while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return true;
                            } else {
                                /*check individual*/
                                {
                                    $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $studentUserPrimeId;";
                                    $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                    $holidayDetector = 0;
                                    while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return true;
                                    } else {
                                        return false;
                                    }
                                }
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

    public function getStudentHolidayIdFromDate($todayDate, $studentId, $schoolId)
    {
        $isDeleted = 0;
        $holidayAllType = "all";
        $holidaySchoolType = "school";
        $holidayStudentsType = "students";
        $student = new student();
        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $schoolClassId = $student->getClassIdFromStudentId($studentId);
        $schoolDivId = $student->getDivIdFromStudentId($studentId);
        $todayDateStrToTime = strtotime($todayDate);

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d");

        try {
            $queryListOfSchoolHolidays = "SELECT holiday_id,holiday_from_date,holiday_to_date FROM holidays WHERE school_id = $schoolId AND is_deleted = $isDeleted
                    AND (holiday_type = '$holidayAllType' OR holiday_type = '$holidaySchoolType' OR holiday_type = '$holidayStudentsType') 
                    AND (holiday_from_date <= '$todayDate' AND holiday_to_date > '$todayDate') order by holiday_from_date;";
            $resultListOfSchoolHolidays = mysqli_query($this->con, $queryListOfSchoolHolidays);
            $holidayDetector = 0;
            $returnHolidayId = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolHolidays)) {
                date_default_timezone_set('Asia/Kolkata');
                $holidayFromDate = strtotime($row['holiday_from_date']);
                $holidayToDate = strtotime($row['holiday_to_date']);

                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                    $holidayDetector++;
                    if ($holidayDetector == 1) {
                        $returnHolidayId = $row['holiday_id'];
                    }
                }
            }
            if ($holidayDetector > 0) {
                return $returnHolidayId;
            } else {
                /*check class*/
                {
                    $queryListOfClassHolidays = "select holiday_id from holiday_class where school_class_id = $schoolClassId;";
                    $resultListOfClassHolidays = mysqli_query($this->con, $queryListOfClassHolidays);
                    $holidayDetector = 0;
                    $returnHolidayId = 0;
                    while ($row = mysqli_fetch_array($resultListOfClassHolidays)) {
                        date_default_timezone_set('Asia/Kolkata');
                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                            $holidayDetector++;
                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                $holidayDetector--;
                            } else if ($holidayDetector == 1) {
                                $returnHolidayId = $row['holiday_id'];
                            }
                        }
                    }
                    if ($holidayDetector > 0) {
                        /*Yes its a holiday*/
                        return $returnHolidayId;
                    } else {
                        /*check division*/
                        {
                            $queryListOfDivisionHolidays = "select holiday_id from holiday_division where school_div_id = $schoolDivId;";
                            $resultListOfDivisionHolidays = mysqli_query($this->con, $queryListOfDivisionHolidays);
                            $holidayDetector = 0;
                            $returnHolidayId = 0;
                            while ($row = mysqli_fetch_array($resultListOfDivisionHolidays)) {
                                date_default_timezone_set('Asia/Kolkata');
                                $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                    $holidayDetector++;
                                    if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                        $holidayDetector--;
                                    } else if ($holidayDetector == 1) {
                                        $returnHolidayId = $row['holiday_id'];
                                    }
                                }
                            }
                            if ($holidayDetector > 0) {
                                /*Yes its a holiday*/
                                return $returnHolidayId;
                            } else {
                                /*check individual*/
                                {
                                    $queryListOfIndividualHolidays = "select holiday_id from holiday_individual where user_prime_id = $studentUserPrimeId;";
                                    $resultListOfIndividualHolidays = mysqli_query($this->con, $queryListOfIndividualHolidays);
                                    $holidayDetector = 0;
                                    $returnHolidayId = 0;
                                    while ($row = mysqli_fetch_array($resultListOfIndividualHolidays)) {
                                        date_default_timezone_set('Asia/Kolkata');
                                        $holidayFromDate = strtotime($this->getHolidayFromDateFromHolidayId($row['holiday_id']));
                                        $holidayToDate = strtotime($this->getHolidayToDateFromHolidayId($row['holiday_id']));

                                        if ($holidayFromDate <= $todayDateStrToTime and $holidayToDate > $todayDateStrToTime) {
                                            $holidayDetector++;
                                            if ($this->getIsDeletedFromHolidayId($row['holiday_id']) > 0) {
                                                $holidayDetector--;
                                            } else if ($holidayDetector == 1) {
                                                $returnHolidayId = $row['holiday_id'];
                                            }
                                        }
                                    }
                                    if ($holidayDetector > 0) {
                                        /*Yes its a holiday*/
                                        return $returnHolidayId;
                                    } else {
                                        return false;
                                    }
                                }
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

    private function notifyIndividualUserOfHolidayGiven($schoolId, $holidayTitle, $holidayDescription,
                                                        $numberOfDays, $holidayFromDate, $holidayToDate,
                                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        switch ($userAccountType) {
            case "student": {
                /* SMS SENT */
                $user = new user();
                $school = new school();
                $student = new student();
                $guardian = new guardian();
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $notification = new notifications();
                $isDismissible = 1;
                $dateExpiry = getServerTimeComplete();
                $activityTag = "";
                $largeIconAbb = "Hol";
                $sendSms = true;

                $fromDate = new DateTime($holidayFromDate);
                $dayFrom = date('l', $fromDate);
                $dayDateFrom = date("jS", $fromDate);
                $monthFrom = date("M", $fromDate);
                $fromDate = $fromDate->format("d/m/Y");

                $toDate = new DateTime($holidayToDate);
                $dayTo = date('l', $toDate);
                $dayDateTo = date("jS", $toDate);
                $monthTo = date("M", $toDate);
                $toDate = $toDate->format("d/m/Y");

                $studentName = $student->getStudentNameFromStudentId($userAccountId);
                $smsText = "Holiday appointed - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
                    "Total number of " . $numberOfDays . " by " . $schoolTitle;
                $isPrime = true;
                $badgeNumber = 0;
                $launchActivity = "SplashActivity";
                $notificationChannelId = "important";
                $typeId = "holiday_appointed";
                $lines = array();
                $groupTag = "holiday";

                $contentTitle = "Holiday appointed - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;
                $notificationType = 0; // normal
                if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";
                }


                $bigText = "";
                $imageLink = "";
                $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;

                /* Send notification here */
                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                /* Guardian */
                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($userAccountId);

                $smsText = "Holiday appointed for " . $studentName . "- From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
                    "Total number of " . $numberOfDays . " by " . $schoolTitle;
                $contentTitle = "Holiday appointed for " . $studentName . "- From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;
                $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;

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
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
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
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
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
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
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
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);
                        $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                        $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                        $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    }
                        break;

                    default: {
                        /* Do nothing */
                    }
                        break;
                }
            }
                break;

            case "teacher":
            case "staff":
            case "principal": {
                /* SMS SENT */
                $user = new user();
                $school = new school();
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $notification = new notifications();
                $isDismissible = 1;
                $dateExpiry = getServerTimeComplete();
                $activityTag = "";
                $largeIconAbb = "Hol";
                $sendSms = true;

                $fromDate = new DateTime($holidayFromDate);
                $dayFrom = date('l', $fromDate);
                $dayDateFrom = date("jS", $fromDate);
                $monthFrom = date("M", $fromDate);
                $fromDate = $fromDate->format("d/m/Y");

                $toDate = new DateTime($holidayToDate);
                $dayTo = date('l', $toDate);
                $dayDateTo = date("jS", $toDate);
                $monthTo = date("M", $toDate);
                $toDate = $toDate->format("d/m/Y");

                $smsText = "Holiday appointed - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
                    "Total number of " . $numberOfDays . " by " . $schoolTitle;
                $isPrime = true;
                $badgeNumber = 0;
                $launchActivity = "SplashActivity";
                $notificationChannelId = "important";
                $typeId = "holiday_appointed";
                $lines = array();
                $groupTag = "holiday";

                $contentTitle = "Holiday appointed - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;
                $notificationType = 0; // normal
                if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";
                }


                $bigText = "";
                $imageLink = "";
                $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;


                /* Send notification here */
                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
            }
                break;

            default: {
                /* SMS SENT */
                $user = new user();
                $school = new school();
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $notification = new notifications();
                $isDismissible = 1;
                $dateExpiry = getServerTimeComplete();
                $activityTag = "";
                $largeIconAbb = "Hol";
                $sendSms = true;

                $fromDate = new DateTime($holidayFromDate);
                $dayFrom = date('l', $fromDate);
                $dayDateFrom = date("jS", $fromDate);
                $monthFrom = date("M", $fromDate);
                $fromDate = $fromDate->format("d/m/Y");

                $toDate = new DateTime($holidayToDate);
                $dayTo = date('l', $toDate);
                $dayDateTo = date("jS", $toDate);
                $monthTo = date("M", $toDate);
                $toDate = $toDate->format("d/m/Y");

                $smsText = "Holiday appointed - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
                    "Total number of " . $numberOfDays . " by " . $schoolTitle;
                $isPrime = true;
                $badgeNumber = 0;
                $launchActivity = "SplashActivity";
                $notificationChannelId = "important";
                $typeId = "holiday_appointed";
                $lines = array();
                $groupTag = "holiday";

                $contentTitle = "Holiday appointed - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;
                $notificationType = 0; // normal
                if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconImageLink = "";
                }


                $bigText = "";
                $imageLink = "";
                $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;


                /* Send notification here */
                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
            }
                break;
        }

    }

    public function nextHoliday($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $holiday = new holiday();
        $isHoliday = 0;
        $date = getTodayDate();
        $date = new DateTime($date);
        $date->modify('+1 day');
        $date = $date->format('Y-m-d');
        $holidayArray = array();
        for ($iterator = 0; $iterator <= 364; $iterator++) {
            if ($this->getUserHasHolidayFromDate($date, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $holidayId = $this->getHolidayIdFromDate($date, $userPrimeId, $userAccountId, $userSubAccountType);
                $holidayFromDate = $this->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $this->getHolidayToDateFromHolidayId($holidayId);

                $strtTimeDate = strtotime($date);
                $strtTimeFromDate = strtotime($holidayFromDate);
                $strtTimeToDate = strtotime($holidayToDate);
                if ($strtTimeFromDate <= $strtTimeDate && $strtTimeDate <= $strtTimeToDate) {
                    $date = new DateTime($date);
                    $date->modify('+1 day');
                    $date = $date->format('Y-m-d');
                    $isHoliday = 0;
                } else {
                    $iterator = 367;
                    $isHoliday = 1;
                    $holidayTitle = $this->getHolidayTitleFromHolidayId($holidayId);
                    $holidayDescription = $this->getHolidayDescriptionFromHolidayId($holidayId);


                    $holidayFromDate = new DateTime($holidayFromDate);
                    $holidayFromDate = $holidayFromDate->format('jS F l');


                    $holidayToDate = new DateTime($holidayToDate);
                    $holidayToDate = $holidayToDate->format('jS F l');

                    $date = getTodayDate();
                    $date1 = new DateTime($date);
                    $date2 = new DateTime($holidayFromDate);
                    $numberOfDaysLeft = $date2->diff($date1)->format('%a');

                    $holidayHasImage = $this->getHolidayHasImageFromHolidayId($holidayId);
                    $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                    $holidayType = $this->getHolidayTypeFromHolidayId($holidayId);
                    $holidayNumberOfDays = $this->getNumberOfDaysFromHolidayId($holidayId);
                    $holidayIconHasImage = 0;
                    $holidayIconImageLink = "";
                    $holidayAbb = "HOL";
                    $holidayArray = array(
                        '1' => $isHoliday, // is_holiday
                        '2' => $holidayId, // holiday_id
                        '3' => $holidayTitle, // holiday_title
                        '4' => $holidayDescription, // holiday_description
                        '5' => $holidayFromDate, // holiday_from_date
                        '6' => $holidayToDate, // holiday_to_date
                        '7' => $holidayHasImage, // holiday_has_image
                        '8' => $holidayImageLink, // holiday_image_link
                        '9' => $holidayType, // holiday_type
                        'a' => $holidayNumberOfDays, // holiday_number_of_days
                        'b' => $holidayIconHasImage, // holiday_icon_has_image
                        'c' => $holidayIconImageLink, // holiday_icon_image_link
                        'd' => $holidayAbb, // holiday_icon_abb
                        'e' => $numberOfDaysLeft // number_of_days_left
                    );
                }
            } else {
                $date = new DateTime($date);
                $date->modify('+1 day');
                $date = $date->format('Y-m-d');
                $isHoliday = 0;
            }
        }
        if ($isHoliday == 0) {
            $holidayArray = array(
                '1' => $isHoliday);
        }

        return $holidayArray;
    }

    public function getHolidayTypeFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT holiday_type FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($holidayType);
                $stmt->fetch();
                $stmt->close();
                return $holidayType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfDaysFromHolidayId($holidayId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_days FROM holidays WHERE holiday_id = ?;");
            $stmt->bind_param("i", $holidayId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfDays);
                $stmt->fetch();
                $stmt->close();
                return $numberOfDays;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function holidayNotificationsManager()
    {
        $subscription = new subscription();
        $isDeleted = 0;
        $timeRightNow = getServerTimeComplete();
        $timeRightNow = new DateTime($timeRightNow);
        $timeRightNow = $timeRightNow->format("Y-m-d H:i:s.u");
        $timeRightNow = strtotime($timeRightNow);
        $queryListOfPrimeSchools = "select school_id, working_hours_start_time, working_hours_end_time 
        from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $workingHoursStartTime = $row['working_hours_start_time'];
                $workingHoursStartTime = new DateTime($workingHoursStartTime);
                $workingHoursStartTime->modify('-3 hours');
                $workingHoursStartTime = $workingHoursStartTime->format("Y-m-d H:i:s.u");
                $workingHoursStartTime = strtotime($workingHoursStartTime);

                $workingHoursEndTime = $row['working_hours_end_time'];
                $workingHoursEndTime = new DateTime($workingHoursEndTime);
                $workingHoursEndTime = $workingHoursEndTime->format("Y-m-d H:i:s.u");
                $workingHoursEndTime = strtotime($workingHoursEndTime);
                $holidayDone = 0;
                $notificationSent = 0;
                if ($timeRightNow > $workingHoursStartTime and $timeRightNow < $workingHoursEndTime) {
                    $todayDate = getTodayDate();
                    $todayDate = new DateTime($todayDate);
                    $todayDate = $todayDate->format("Y-m-d");

                    $queryListOfHolidays = "select holiday_id, holiday_type, holiday_title, holiday_description, holiday_has_image,
                    holiday_image_link, number_of_days, holiday_from_date, holiday_to_date
                    from holidays where is_deleted = $isDeleted and holiday_done = $holidayDone
                    and notification_sent = $notificationSent and holiday_from_date <= '$todayDate' and holiday_to_date > '$todayDate'
                    and school_id = $schoolId;";
                    $resultListOfHolidays = mysqli_query($this->con, $queryListOfHolidays);
                    while ($row = mysqli_fetch_array($resultListOfHolidays)) {
                        $holidayId = $row['holiday_id'];
                        $holidayType = $row['holiday_type'];
                        $holidayTitle = $row['holiday_title'];
                        $holidayDescription = $row['holiday_description'];
                        $holidayHasImage = $row['holiday_has_image'];
                        $holidayImageLink = $row['holiday_image_link'];
                        $numberOfDays = $row['number_of_days'];
                        $holidayFromDate = $row['holiday_from_date'];
                        $holidayToDate = $row['holiday_to_date'];

                        if ($this->setHolidayDoneFromHolidayId(1, $holidayId)) {
                            $this->sendRespectiveHolidayNotification($schoolId, $holidayId, $holidayType, $holidayTitle,
                                $holidayDescription, $holidayHasImage, $holidayImageLink,
                                $numberOfDays, $holidayFromDate, $holidayToDate);
                        }
                    }
                }
            }
        }
    }

    public function sendRespectiveHolidayNotification($schoolId, $holidayId, $holidayType, $holidayTitle, $holidayDescription,
                                                      $holidayHasImage, $holidayImageLink, $numberOfDays, $holidayFromDate, $holidayToDate)
    {
        $isDeleted = 0;
        switch ($holidayType) {
            case "all": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    /*Students*/
                    $queryListOfPrimeStudents = "select prime_id, student_id, user_sub_account_type from prime_students where is_deleted = $isDeleted;";
                    $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['student_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }

                    /*Teachers*/
                    $queryListOfPrimeTeachers = "select prime_id, teacher_id, user_sub_account_type from prime_teachers where is_deleted = $isDeleted;";
                    $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
                    while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['teacher_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }

                    /*Staff*/
                    $queryListOfPrimeStaff = "select prime_id, staff_id, user_sub_account_type from prime_staff where is_deleted = $isDeleted;";
                    $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['staff_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }

                    /*Principal*/
                    $queryListOfPrimePrincipal = "select prime_id, principal_id, user_sub_account_type from prime_principals where is_deleted = $isDeleted;";
                    $resultListOfPrimePrincipal = mysqli_query($this->con, $queryListOfPrimePrincipal);
                    while ($row = mysqli_fetch_array($resultListOfPrimePrincipal)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['principal_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }

                    /*Trustee*/
                    $queryListOfPrimeTrustee = "select user_prime_id, trustee_id, user_sub_account_type from prime_trustee where is_deleted = $isDeleted;";
                    $resultListOfPrimeTrustee = mysqli_query($this->con, $queryListOfPrimeTrustee);
                    while ($row = mysqli_fetch_array($resultListOfPrimeTrustee)) {
                        $userPrimeId = $row['user_prime_id'];
                        $userAccountId = $row['trustee_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "school": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    /*Students*/
                    $queryListOfPrimeStudents = "select prime_id, student_id, user_sub_account_type from prime_students where is_deleted = $isDeleted;";
                    $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['student_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }

                    /*Teachers*/
                    $queryListOfPrimeTeachers = "select prime_id, teacher_id, user_sub_account_type from prime_teachers where is_deleted = $isDeleted;";
                    $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
                    while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['teacher_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "class": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    $schoolClassId = $this->getSchoolClassIdFromHolidayId($holidayId);
                    /*Students*/
                    $queryListOfPrimeStudents = "select prime_id, student_id, user_sub_account_type from prime_students 
                    where is_deleted = $isDeleted and school_class_id = $schoolClassId;";
                    $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['student_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "division": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    $schoolDivId = $this->getSchoolDivIdFromHolidayId($holidayId);
                    /*Students*/
                    $queryListOfPrimeStudents = "select prime_id, student_id, user_sub_account_type from prime_students
                    where is_deleted = $isDeleted and school_div_id = $schoolDivId;";
                    $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['student_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "students": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    /*Students*/
                    $queryListOfPrimeStudents = "select prime_id, student_id, user_sub_account_type from prime_students where is_deleted = $isDeleted;";
                    $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['student_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "teachers": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    /*Teachers*/
                    $queryListOfPrimeTeachers = "select prime_id, teacher_id, user_sub_account_type from prime_teachers where is_deleted = $isDeleted;";
                    $resultListOfPrimeTeachers = mysqli_query($this->con, $queryListOfPrimeTeachers);
                    while ($row = mysqli_fetch_array($resultListOfPrimeTeachers)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['teacher_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "staff": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    /*Staff*/
                    $queryListOfPrimeStaff = "select prime_id, staff_id, user_sub_account_type from prime_staff where is_deleted = $isDeleted;";
                    $resultListOfPrimeStaff = mysqli_query($this->con, $queryListOfPrimeStaff);
                    while ($row = mysqli_fetch_array($resultListOfPrimeStaff)) {
                        $userPrimeId = $row['prime_id'];
                        $userAccountId = $row['staff_id'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            case "individual": {
                if ($this->setNotificationSentFromHolidayId(1, $holidayId)) {
                    $user = new user();
                    $userPrimeId = $this->getIndividualUserPrimeIdFromHolidayId($holidayId);
                    $userAccountId = $this->getIndividualUserAccountIdFromHolidayId($holidayId);
                    $userSubAccountType = $this->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

                    if (strcasecmp($userAccountType, 'student') == 0) {
                        $this->sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $this->sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                            $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }
            }
                break;

            default: {
                /* Do nothing */
            }
                break;
        }
    }

    public function sendNotificationNonStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                                                        $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Hol";
        $sendSms = true;

        $fromDate = new DateTime($holidayFromDate);
        $dayFrom = date('l', $fromDate);
        $dayDateFrom = date("jS", $fromDate);
        $monthFrom = date("M", $fromDate);
        $fromDate = $fromDate->format("d/m/Y");

        $toDate = new DateTime($holidayToDate);
        $dayTo = date('l', $toDate);
        $dayDateTo = date("jS", $toDate);
        $monthTo = date("M", $toDate);
        $toDate = $toDate->format("d/m/Y");

        $smsText = "Holiday Today ! " . $holidayTitle . " - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
            "Total number of " . $numberOfDays . " by " . $schoolTitle;
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $typeId = "holiday_today";
        $lines = array();
        $groupTag = "holiday";

        $contentTitle = "Holiday Today ! " . $holidayTitle . " - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        if ($holidayHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $holidayImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function sendNotificationStudentOfHoliday($schoolId, $holidayFromDate, $holidayToDate, $numberOfDays,
                                                     $holidayTitle, $holidayDescription, $holidayHasImage, $holidayImageLink,
                                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Hol";
        $sendSms = true;

        $fromDate = new DateTime($holidayFromDate);
        $dayFrom = date('l', $fromDate);
        $dayDateFrom = date("jS", $fromDate);
        $monthFrom = date("M", $fromDate);
        $fromDate = $fromDate->format("d/m/Y");

        $toDate = new DateTime($holidayToDate);
        $dayTo = date('l', $toDate);
        $dayDateTo = date("jS", $toDate);
        $monthTo = date("M", $toDate);
        $toDate = $toDate->format("d/m/Y");
        $studentName = $student->getStudentNameFromStudentId($userAccountId);
        $smsText = "Holiday Today ! " . $holidayTitle . " - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
            "Total number of " . $numberOfDays . " by " . $schoolTitle;
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $typeId = "holiday_today";
        $lines = array();
        $groupTag = "holiday";

        $contentTitle = "Holiday Today ! " . $holidayTitle . " - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        if ($holidayHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $holidayImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($userAccountId);

        $smsText = "Holiday Today for " . $studentName . ". " . $holidayTitle . " - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo . "\n" .
            "Total number of " . $numberOfDays . " by " . $schoolTitle;
        $contentTitle = "Holiday Today for " . $studentName . ". " . $holidayTitle . " - From " . $dayFrom . " " . $dayDateFrom . " of " . $monthFrom . " To " . $dayTo . " " . $dayDateTo . " of " . $monthTo;
        $contentText = "Holiday title - " . $holidayTitle . "\nDescription - " . $holidayDescription . "\nFrom - " . $fromDate . "To - " . $toDate;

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
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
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
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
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
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);
                $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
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
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($userAccountId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($userAccountId);
                $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                $guardianFourId = $guardian->getGuardianFourIdFromStudentId($userAccountId);
                $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            }
                break;

            default: {
                /* Do nothing */
            }
                break;
        }
    }

    public function setHolidayDoneFromHolidayId($holidayDone, $holidayId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE holidays SET holiday_done = ?, date_modified = ? WHERE holiday_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $holidayDone, $dateModified, $holidayId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setNotificationSentFromHolidayId($notificationSent, $holidayId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE holidays SET notification_sent = ?, date_modified = ? WHERE holiday_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $notificationSent, $dateModified, $holidayId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualHoliday($holidayId)
    {
        try {
            $user = new user();
            $school = new school();
            $class = new classes();
            $division = new division();
            $holiday = new holiday();

            $returnArray = array();

            $queryListOfHolidayDetails = "select holiday_title, holiday_description, holiday_has_image,holiday_image_link,
            holiday_type,holiday_done,holiday_from_date,holiday_to_date,notification_sent,number_of_days,school_id,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
            date_created,date_modified,is_regular from holidays where holiday_id = $holidayId limit 1;";
            $resultListOfHolidayDetails = mysqli_query($this->con, $queryListOfHolidayDetails);
            while ($row = mysqli_fetch_array($resultListOfHolidayDetails)) {
                $schoolId = $row['school_id'];
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $holidayType = $row['holiday_type'];
                if (strcasecmp($holidayType, 'class') == 0) {
                    $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                    $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                    $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                    $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                } else {
                    $schoolClassId = 0;
                    $schoolClassName = "";
                    $schoolClassAbb = "";
                    $schoolClassHasImage = 0;
                    $schoolClassImageLink = "";
                }

                if (strcasecmp($holidayType, 'division') == 0) {
                    $schoolDivisionId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);
                } else {
                    $schoolDivisionId = 0;
                    $schoolDivisionName = "";
                    $schoolDivisionAbb = "";
                    $schoolDivisionHasImage = 0;
                    $schoolDivisionImageLink = "";
                }

                if (strcasecmp($holidayType, 'individual') == 0) {
                    $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                    $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                    $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);

                    $individualUserName = $user->getOfficialUserName($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                    $individualUserHasImage = $user->getOfficialUserHasPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                    $individualUserImageLink = $user->getOfficialUserPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                    $individualUserAbb = $user->getOfficialUserAbb($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                } else {
                    $individualUserPrimeId = 0;
                    $individualUserAccountId = 0;
                    $individualUserSubAccountType = "";

                    $individualUserName = "";
                    $individualUserHasImage = 0;
                    $individualUserImageLink = "";
                    $individualUserAbb = "";
                }

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $isDeleted = $row['is_deleted'];

                $holidayTitle = $row['holiday_title'];
                $holidayDescription = $row['holiday_description'];
                $holidayHasImage = $row['holiday_has_image'];
                $holidayImageLink = $row['holiday_image_link'];
                $holidayDone = $row['holiday_done'];
                $holidayFromDate = $row['holiday_from_date'];

                $holidayToDate = $row['holiday_to_date'];
                $notificationSent = $row['notification_sent'];
                $numberOfDays = $row['number_of_days'];
                $isRegular = $row['is_regular'];

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format("d-m-Y");

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format("d-m-Y");

                $returnArray["1"] = $holidayId;

                $returnArray["2"] = $schoolClassId;
                $returnArray["3"] = $schoolClassName;
                $returnArray["4"] = $schoolClassAbb;
                $returnArray["5"] = $schoolClassHasImage;
                $returnArray["6"] = $schoolClassImageLink;

                $returnArray["7"] = $schoolName;
                $returnArray["8"] = $schoolAbb;
                $returnArray["9"] = $schoolHasImage;
                $returnArray["a"] = $schoolImageLink;

                $returnArray["c"] = $schoolDivisionId;
                $returnArray["d"] = $schoolDivisionName;
                $returnArray["e"] = $schoolDivisionAbb;
                $returnArray["f"] = $schoolDivisionHasImage;
                $returnArray["g"] = $schoolDivisionImageLink;

                $returnArray["h"] = $individualUserPrimeId;
                $returnArray["i"] = $individualUserAccountId;
                $returnArray["j"] = $individualUserSubAccountType;

                $returnArray["k"] = $individualUserName;
                $returnArray["l"] = $individualUserHasImage;
                $returnArray["m"] = $individualUserImageLink;
                $returnArray["n"] = $individualUserAbb;

                $returnArray["o"] = $holidayTitle;
                $returnArray["p"] = $holidayDescription;
                $returnArray["q"] = $holidayHasImage;
                $returnArray["r"] = $holidayImageLink;
                $returnArray["s"] = $holidayType;
                $returnArray["t"] = $holidayDone;
                $returnArray["u"] = $holidayFromDate;
                $returnArray["v"] = $holidayToDate;
                $returnArray["w"] = $notificationSent;
                $returnArray["x"] = $numberOfDays;

                $returnArray["y"] = $isDeleted;

                $returnArray["z"] = $createdByUserName;
                $returnArray["a1"] = $createdByUserHasImage;
                $returnArray["a2"] = $createdByUserImageLink;
                $returnArray["a3"] = $createdByUserAbb;
                $returnArray["a4"] = $createdByUserSubAccountType;
                $returnArray["a5"] = $dateCreated;
                $returnArray["a6"] = $dateModified;
                $returnArray["a7"] = $isRegular;
            }

            if (isset($returnArray)) {
                return $returnArray;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHolidaySentToNameFromHolidayIdAndHolidayType($holidayId, $type)
    {
        $holiday = new holiday();
        $class = new classes();
        $division = new division();
        $user = new user();

        $holidaySentToName = "";
        switch (strtolower($type)) {
            case "all": {
                $holidaySentToName = "Entire institute";
            }
                break;

            case "school": {
                $holidaySentToName = "Students and teachers of the institute";
            }
                break;

            case "class": {
                $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                $className = $class->getClassNameFromSchoolClassId($schoolClassId);
                $holidaySentToName = "Students of class - " . $className;
            }
                break;

            case "division": {
                $schoolDivId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $holidaySentToName = "Students of division - " . $divisionName;
            }
                break;

            case "students": {
                $holidaySentToName = "Students of the institute";
            }
                break;

            case "teachers": {
                $holidaySentToName = "Teachers of the institute";
            }
                break;

            case "staff": {
                $holidaySentToName = "Staff of the institute";
            }
                break;

            case "individual": {
                $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);

                $individualUserName = $user->getOfficialUserName($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);

                $holidayIndividualId = $holiday->getHolidayIndividualIdFromHolidayId($holidayId);
                $isLeaveApplication = $holiday->getIsLeaveApplicationFromHolidayIndividualId($holidayIndividualId);

                if ($isLeaveApplication > 0) {
                    $holidaySentToName = "(Leave) " . $individualUserName;
                } else {
                    $holidaySentToName = "(Holiday) " . $individualUserName;
                }
            }
                break;
        }
        return $holidaySentToName;
    }

    private function getHolidaySentToUserAccountTypeFromHolidayIdAndHolidayType($holidayId, $type)
    {
        $holiday = new holiday();
        $user = new user();

        $holidaySentToUserAccountType = "";
        switch (strtolower($type)) {
            case "all": {
                $holidaySentToUserAccountType = "SchoolAdmin";
            }
                break;

            case "school": {
                $holidaySentToUserAccountType = "SchoolAdmin";
            }
                break;

            case "class": {
                $holidaySentToUserAccountType = "SchoolAdmin";
            }
                break;

            case "division": {
                $holidaySentToUserAccountType = "SchoolAdmin";
            }
                break;

            case "students": {
                $holidaySentToUserAccountType = "Student";
            }
                break;

            case "teachers": {
                $holidaySentToUserAccountType = "Teacher";
            }
                break;

            case "staff": {
                $holidaySentToUserAccountType = "Staff";
            }
                break;

            case "individual": {
                $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                $holidaySentToUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);
            }
                break;
        }
        return $holidaySentToUserAccountType;
    }

    private function getHolidaySentToUserHasImageFromHolidayIdAndHolidayType($holidayId, $type)
    {
        $holiday = new holiday();
        $class = new classes();
        $division = new division();
        $user = new user();
        $school = new school();

        $schoolId = $holiday->getSchoolIdFromHolidayId($holidayId);

        $holidaySentToUserHasImage = "";
        switch (strtolower($type)) {
            case "all": {
                $holidaySentToUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
            }
                break;

            case "school": {
                $holidaySentToUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
            }
                break;

            case "class": {
                $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                $classHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $holidaySentToUserHasImage = $classHasImage;
            }
                break;

            case "division": {
                $schoolDivId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $holidaySentToUserHasImage = $divisionHasImage;
            }
                break;

            case "students": {
                $holidaySentToUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
            }
                break;

            case "teachers": {
                $holidaySentToUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
            }
                break;

            case "staff": {
                $holidaySentToUserHasImage = $school->getPrimeSchoolHasImage($schoolId);
            }
                break;

            case "individual": {
                $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                $individualUserHasPic = $user->getOfficialUserHasPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);

                $holidaySentToUserHasImage = $individualUserHasPic;
            }
                break;
        }
        return $holidaySentToUserHasImage;
    }

    private function getHolidaySentToUserImageLinkFromHolidayIdAndHolidayType($holidayId, $type)
    {
        $holiday = new holiday();
        $class = new classes();
        $division = new division();
        $user = new user();
        $school = new school();

        $schoolId = $holiday->getSchoolIdFromHolidayId($holidayId);

        $holidaySentToUserImageLink = "";
        switch (strtolower($type)) {
            case "all": {
                $holidaySentToUserImageLink = $school->getPrimeSchoolImage($schoolId);
            }
                break;

            case "school": {
                $holidaySentToUserImageLink = $school->getPrimeSchoolImage($schoolId);
            }
                break;

            case "class": {
                $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                $classImage = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $holidaySentToUserImageLink = $classImage;
            }
                break;

            case "division": {
                $schoolDivId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $holidaySentToUserImageLink = $divisionImageLink;
            }
                break;

            case "students": {
                $holidaySentToUserImageLink = $school->getPrimeSchoolImage($schoolId);
            }
                break;

            case "teachers": {
                $holidaySentToUserImageLink = $school->getPrimeSchoolImage($schoolId);
            }
                break;

            case "staff": {
                $holidaySentToUserImageLink = $school->getPrimeSchoolImage($schoolId);
            }
                break;

            case "individual": {
                $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                $individualUserImageLink = $user->getOfficialUserPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);

                $holidaySentToUserImageLink = $individualUserImageLink;
            }
                break;
        }
        return $holidaySentToUserImageLink;
    }

    private function getHolidaySentToUserAbbFromHolidayIdAndHolidayType($holidayId, $type)
    {
        $holiday = new holiday();
        $class = new classes();
        $division = new division();
        $user = new user();
        $school = new school();

        $schoolId = $holiday->getSchoolIdFromHolidayId($holidayId);

        $holidaySentToUserAbb = "";
        switch (strtolower($type)) {
            case "all": {
                $holidaySentToUserAbb = $school->getPrimeSchoolAbb($schoolId);
            }
                break;

            case "school": {
                $holidaySentToUserAbb = $school->getPrimeSchoolAbb($schoolId);
            }
                break;

            case "class": {
                $schoolClassId = $holiday->getSchoolClassIdFromHolidayId($holidayId);
                $classImage = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $holidaySentToUserAbb = $classImage;
            }
                break;

            case "division": {
                $schoolDivId = $holiday->getSchoolDivIdFromHolidayId($holidayId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $holidaySentToUserAbb = $divisionAbb;
            }
                break;

            case "students": {
                $holidaySentToUserAbb = $school->getPrimeSchoolAbb($schoolId);
            }
                break;

            case "teachers": {
                $holidaySentToUserAbb = $school->getPrimeSchoolAbb($schoolId);
            }
                break;

            case "staff": {
                $holidaySentToUserAbb = $school->getPrimeSchoolAbb($schoolId);
            }
                break;

            case "individual": {
                $individualUserPrimeId = $holiday->getIndividualUserPrimeIdFromHolidayId($holidayId);
                $individualUserAccountId = $holiday->getIndividualUserAccountIdFromHolidayId($holidayId);
                $individualUserSubAccountType = $holiday->getIndividualUserSubAccountTypeFromHolidayId($holidayId);
                $individualUserAbb = $user->getOfficialUserAbb($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);

                $holidaySentToUserAbb = $individualUserAbb;
            }
                break;
        }
        return $holidaySentToUserAbb;
    }


}

