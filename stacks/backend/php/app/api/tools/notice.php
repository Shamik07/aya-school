<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class notice
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'classes.php';
        require_once 'division.php';
        require_once 'subject.php';
        require_once 'subscription.php';
        require_once 'school.php';
        require_once 'classTeacher.php';
        require_once 'teacher.php';
        require_once 'guardian.php';
        require_once 'student.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createSchoolNotice($schoolId, $title, $description,
                                       $notifyHasImage, $notifyImageLink, $notifySentDate,
                                       $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "school";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();
                $stmt = $this->con->prepare("INSERT INTO notify_school (notify_id) VALUES (?);");
                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createClassNotice($receiverId, $schoolId, $title, $description,
                                      $notifyHasImage, $notifyImageLink, $notifySentDate,
                                      $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                      $sendToStudents, $sendToGuardians, $sendToTeacher,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "class";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_class (notify_id,school_class_id,
                send_to_guardians,send_to_students,send_to_teachers) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiii", $notifyId, $receiverId,
                    $sendToStudents, $sendToGuardians, $sendToTeacher); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createDivisionNotice($receiverId, $schoolId, $title, $description,
                                         $notifyHasImage, $notifyImageLink, $notifySentDate,
                                         $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                         $sendToStudents, $sendToGuardians, $sendToTeacher,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "division";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_div (notify_id,school_div_id,
                send_to_guardians,send_to_students,send_to_teachers) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiii", $notifyId, $receiverId,
                    $sendToStudents, $sendToGuardians, $sendToTeacher); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createClassTeacherNotice($receiverId, $schoolId, $title, $description,
                                             $notifyHasImage, $notifyImageLink, $notifySentDate,
                                             $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                             $sendToStudents, $sendToGuardians,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "class_teacher";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_class_teacher (notify_id,class_teacher_id,
                send_to_students,send_to_guardians) VALUES (?,?,?,?);");

                $stmt->bind_param("iiii", $notifyId, $receiverId, $sendToStudents, $sendToGuardians); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createSubjectTeacherNotice($receiverId, $schoolId, $title, $description,
                                               $notifyHasImage, $notifyImageLink, $notifySentDate,
                                               $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                               $sendToStudents, $sendToGuardians,
                                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "subject_teacher";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();
                $stmt = $this->con->prepare("INSERT INTO notify_subject_teacher (notify_id,school_div_teacher_id,
                send_to_students,send_to_guardians) VALUES (?,?,?,?);");
                $stmt->bind_param("iiii", $notifyId, $receiverId, $sendToStudents, $sendToGuardians);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createStudentsNotice($schoolId, $title, $description,
                                         $notifyHasImage, $notifyImageLink, $notifySentDate,
                                         $notifySentTime, $notifyExpiryDate, $notifyExpiryTime, $sendToGuardians,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "students";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_students (notify_id,send_to_guardians) VALUES (?,?);");
                $stmt->bind_param("i", $notifyId, $sendToGuardians); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createTeachersNotice($schoolId, $title, $description,
                                         $notifyHasImage, $notifyImageLink, $notifySentDate,
                                         $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "teachers";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_teachers (notify_id) VALUES (?);");
                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createStaffNotice($schoolId, $title, $description,
                                      $notifyHasImage, $notifyImageLink, $notifySentDate,
                                      $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "staff";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_staff (notify_id) VALUES (?);");
                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createEmployeesNotice($schoolId, $title, $description,
                                          $notifyHasImage, $notifyImageLink, $notifySentDate,
                                          $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "employees";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_employees (notify_id) VALUES (?);");
                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createGuardiansNotice($schoolId, $title, $description,
                                          $notifyHasImage, $notifyImageLink, $notifySentDate,
                                          $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "guardians";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();
                $stmt = $this->con->prepare("INSERT INTO notify_guardians (notify_id) VALUES (?);");

                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createExStudentsNotice($schoolId, $title, $description,
                                           $notifyHasImage, $notifyImageLink, $notifySentDate,
                                           $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "ex_students";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_ex_students (notify_id) VALUES (?);");

                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createIndividualNotice($receiverId, $receiverUserAccountId, $receiverUserSubAccountType, $schoolId,
                                           $title, $description, $notifyHasImage, $notifyImageLink,
                                           $notifySentDate, $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "individual";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO notify_individual (notify_id,individual_user_prime_id,individual_user_account_id,
                individual_user_sub_account_type) VALUES (?,?,?,?);");

                $stmt->bind_param("iiis", $notifyId, $receiverId, $receiverUserAccountId, $receiverUserSubAccountType); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createAllClassTeachersNotice($schoolId, $title, $description,
                                                 $notifyHasImage, $notifyImageLink, $notifySentDate,
                                                 $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "all_class_teachers";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();
                $stmt = $this->con->prepare("INSERT INTO notify_all_class_teachers (notify_id) VALUES (?);");
                $stmt->bind_param("i", $notifyId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createAllSubjectTeachersNotice($receiverId, $schoolId, $title, $description,
                                                   $notifyHasImage, $notifyImageLink, $notifySentDate,
                                                   $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO notify (school_id,title, description, notify_has_image, notify_image_link,
            notify_sent_date,notify_expiry_date,notify_sent,is_deleted,is_expired,notify_type, notify_created_by_user_prime_id, 
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $notifySent = 0;
            $notifyType = "all_subject_teachers";

            $notifySentDate = new DateTime($notifySentDate);
            $notifySentDate = $notifySentDate->format("Y-m-d");

            $notifyExpiryDate = new DateTime($notifyExpiryDate);
            $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

            $sentDate = $notifySentDate ." ". $notifySentTime;
            $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

            $sentDate = new DateTime($sentDate);
            $sentDate = $sentDate->format("Y-m-d H:i:s.u");

            $expiryDate = new DateTime($expiryDate);
            $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

            $stmt->bind_param("ississsiiisiisss", $schoolId, $title, $description, $notifyHasImage, $notifyImageLink,
                $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $notifyId = mysqli_insert_id($this->con);
                $stmt->close();
                $stmt = $this->con->prepare("INSERT INTO notify_all_subject_teachers (notify_id,subject_id) VALUES (?,?);");
                $stmt->bind_param("ii", $notifyId, $receiverId);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function updateSchoolNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                       $notifyHasImage, $notifyImageLink, $notifySentDate,
                                       $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "school";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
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

    public function updateClassNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                                      $notifyHasImage, $notifyImageLink, $notifySentDate,
                                      $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                      $sendToStudents, $sendToGuardians, $sendToTeacher,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "class";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    $stmt->close();
                    $stmt = $this->con->prepare("UPDATE notify_class SET school_class_id = ?, send_to_students = ?, 
                    send_to_guardians = ?, send_to_teachers = ? WHERE notify_class.notify_id = ?;");
                    $stmt->bind_param("iiiii", $receiverId, $sendToStudents, $sendToGuardians, $sendToTeacher, $notifyId);
                    $stmt->execute();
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

    public function updateDivisionNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                                         $notifyHasImage, $notifyImageLink, $notifySentDate,
                                         $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                         $sendToStudents, $sendToGuardians, $sendToTeacher,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "division";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    $stmt->close();

                    $stmt = $this->con->prepare("UPDATE notify_div SET school_div_id = ?, send_to_students = ?, 
                    send_to_guardians = ?, send_to_teachers = ? WHERE notify_div.notify_id = ?;");
                    $stmt->bind_param("iiiii", $receiverId, $sendToStudents, $sendToGuardians, $sendToTeacher, $notifyId);
                    $stmt->execute();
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

    public function updateClassTeacherNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                                             $notifyHasImage, $notifyImageLink, $notifySentDate,
                                             $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                             $sendToStudents, $sendToGuardians,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "class_teacher";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    $stmt->close();

                    $stmt = $this->con->prepare("UPDATE notify_class_teacher SET class_teacher_id = ?, 
                    send_to_students = ?, send_to_guardians = ? WHERE notify_class_teacher.notify_id = ?;");
                    $stmt->bind_param("iiii", $receiverId, $sendToStudents, $sendToGuardians, $notifyId);
                    $stmt->execute();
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

    public function updateSubjectTeacherNotice($notifyId, $isDeleted, $receiverId, $schoolId, $title, $description,
                                               $notifyHasImage, $notifyImageLink, $notifySentDate,
                                               $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                               $sendToStudents, $sendToGuardians,
                                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "subject_teacher";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    $stmt->close();

                    $stmt = $this->con->prepare("UPDATE notify_subject_teacher SET school_div_teacher_id = ? 
                    ,send_to_students = ?, send_to_guardians = ? WHERE notify_subject_teacher.notify_id = ?;");
                    $stmt->bind_param("iiii", $receiverId, $sendToStudents, $sendToGuardians, $notifyId);
                    $stmt->execute();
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

    public function updateStudentsNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                         $notifyHasImage, $notifyImageLink, $notifySentDate,
                                         $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                         $sendToGuardians, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "students";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    $stmt->close();

                    $stmt = $this->con->prepare("UPDATE notify_students SET send_to_guardians = ? 
                    WHERE notify_students.notify_id = ?");
                    $stmt->bind_param("ii", $sendToGuardians, $notifyId);
                    $stmt->execute();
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

    public function updateTeachersNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                         $notifyHasImage, $notifyImageLink, $notifySentDate,
                                         $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "teachers";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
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

    public function updateStaffNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                      $notifyHasImage, $notifyImageLink, $notifySentDate,
                                      $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "staff";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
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

    public function updateEmployeesNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                          $notifyHasImage, $notifyImageLink, $notifySentDate,
                                          $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "employees";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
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

    public function updateGuardiansNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                          $notifyHasImage, $notifyImageLink, $notifySentDate,
                                          $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "guardians";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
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

    public function updateExStudentsNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                           $notifyHasImage, $notifyImageLink, $notifySentDate,
                                           $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "ex_students";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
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

    public function updateIndividualNotice($notifyId, $isDeleted, $receiverId, $receiverUserAccountId, $receiverUserSubAccountType,
                                           $schoolId, $title, $description,
                                           $notifyHasImage, $notifyImageLink, $notifySentDate,
                                           $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "individual";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    $stmt->close();

                    $stmt = $this->con->prepare("UPDATE notify_individual SET individual_user_prime_id = ?, individual_user_account_id = ?, individual_user_sub_account_type = ? 
                WHERE notify_individual.notify_id = ?");

                    $stmt->bind_param("iisi", $receiverId, $receiverUserAccountId, $receiverUserSubAccountType, $notifyId);
                    $stmt->execute();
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

    public function updateAllClassTeachersNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                                 $notifyHasImage, $notifyImageLink, $notifySentDate,
                                                 $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                                 $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "all_class_teachers";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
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

    public function updateAllSubjectTeachersNotice($notifyId, $isDeleted, $schoolId, $title, $description,
                                                   $notifyHasImage, $notifyImageLink, $notifySentDate,
                                                   $notifySentTime, $notifyExpiryDate, $notifyExpiryTime,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotifySentFromNotifyId($notifyId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE notify SET school_id = ?, title = ?, description = ?, notify_has_image = ?,
                notify_image_link = ?,notify_sent_date = ?,notify_expiry_date = ?,notify_sent = ?,is_deleted = ?,is_expired = ?,notify_type = ?, 
                notify_created_by_user_prime_id = ?, notify_created_by_user_account_id = ?, notify_created_by_user_sub_account_type = ?,
                date_modified = ? WHERE notify.notify_id = ?;");

                $dateModified = getServerTimeComplete();

                $notifySentDate = new DateTime($notifySentDate);
                $notifySentDate = $notifySentDate->format("Y-m-d");

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $notifyExpiryDate = $notifyExpiryDate->format("Y-m-d");

                $sentDate = $notifySentDate ." ". $notifySentTime;
                $expiryDate = $notifyExpiryDate ." ". $notifyExpiryTime;

                $sentDate = new DateTime($sentDate);
                $sentDate = $sentDate->format("Y-m-d H:i:s.u");

                $expiryDate = new DateTime($expiryDate);
                $expiryDate = $expiryDate->format("Y-m-d H:i:s.u");

                $isExpired = 0;
                $notifySent = 0;
                $notifyType = "all_subject_teachers";

                $stmt->bind_param("ississsiiisiissi",
                    $schoolId, $title, $description, $notifyHasImage,
                    $notifyImageLink, $sentDate, $expiryDate, $notifySent, $isDeleted, $isExpired, $notifyType,
                    $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $notifyId);

                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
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

    public function listOfNotices($schoolId, $isDeleted, $noticeType,
                                  $userAccountId, $userSubAccountType)
    {
        try {
            $school = new school();
            $classes = new classes();
            $division = new division();
            $user = new user();
            $notice = new notice();

            switch (strtolower($noticeType)) {
                case "sent_school": {
                    $noticeSent = 1;
                    $noticeIsExpired = 0;
                    $noticeType = "school";

                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,notify_sent_date,date_created 
                    from notify where is_deleted = $isDeleted and school_id = $schoolId 
                    and notify_type = '$noticeType' and notify_sent = $noticeSent and is_expired = $noticeIsExpired
                    order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $noticeSentTo = "";
                    $noticeSentToUserAbb = "";
                    $noticeSentToUserHasImage = "";
                    $noticeSentToUserImageLink = "";
                    $noticeSentToUserAccountType = "";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "school": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,notify_sent_date,
                    notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted and school_id = $schoolId 
                    and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "class": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $schoolClassId = $notice->getSchoolClassIdFromNotifyId($noticeId);
                        $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                        $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                        $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                        if ($classHasImage > 0) {
                            $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                        } else {
                            $classImageLink = "";
                        }

                        $noticeSentTo = $className;
                        $noticeSentToUserAbb = $classAbb;
                        $noticeSentToUserHasImage = $classHasImage;
                        $noticeSentToUserImageLink = $classImageLink;
                        $noticeSentToUserAccountType = "SchoolAdmin";
                        $sendToGuardians = $notice->getSendToGuardiansClassNoticeFromNotifyId($noticeId);
                        $sendToStudents = $notice->getSendToStudentsClassNoticeFromNotifyId($noticeId);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "division": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $schoolDivId = $notice->getSchoolDivIdFromNotifyId($noticeId);
                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        if ($divisionHasImage > 0) {
                            $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        } else {
                            $divisionImageLink = "";
                        }

                        $noticeSentTo = $divisionName;
                        $noticeSentToUserAbb = $divisionAbb;
                        $noticeSentToUserHasImage = $divisionHasImage;
                        $noticeSentToUserImageLink = $divisionImageLink;
                        $noticeSentToUserAccountType = "SchoolAdmin";
                        $sendToGuardians = $notice->getSendToGuardiansClassNoticeFromNotifyId($noticeId);
                        $sendToStudents = $notice->getSendToStudentsClassNoticeFromNotifyId($noticeId);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "students": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,notify_sent_date,
                    notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted and school_id = $schoolId 
                    and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToStudents = 1;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $sendToGuardians = $notice->getSendToGuardiansNotifyStudentsNoticeFromNotifyId($noticeId);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "teachers": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "guardians": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "ex_students": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "staff": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "employee": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "SchoolAdmin";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "individual": {
                    $sendToGuardians = 0;
                    $sendToStudents = 0;
                    $responseListOfNotices = array();

                    $queryListOfIndividualNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";
                    $resultListOfIndividualNotices = mysqli_query($this->con, $queryListOfIndividualNotices);
                    while ($row = mysqli_fetch_array($resultListOfIndividualNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                        $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                        $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);

                        $noticeSentTo = $user->getOfficialUserName($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                        $noticeSentToUserAbb = $user->getOfficialUserAbb($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                        $noticeSentToUserHasImage = $user->getOfficialUserHasPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                        if ($noticeSentToUserHasImage > 0) {
                            $noticeSentToUserImageLink = $user->getOfficialUserPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType);
                        } else {
                            $noticeSentToUserImageLink = "";
                        }

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $individualUserSubAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "all_class_teachers": {
                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                    $responseListOfNotices = array();

                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                    if ($schoolHasImage > 0) {
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    } else {
                        $schoolImageLink = "";
                    }

                    $noticeSentTo = $schoolTitle;
                    $noticeSentToUserAbb = $schoolAbb;
                    $noticeSentToUserHasImage = $schoolHasImage;
                    $noticeSentToUserImageLink = $schoolImageLink;
                    $noticeSentToUserAccountType = "Teacher";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "all_subject_teachers": {
                    $responseListOfNotices = array();

                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_sent,is_expired,date_created from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = '$noticeType' order by notify_sent_date desc;";

                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);

                    $noticeSentToUserAccountType = "Teacher";
                    $sendToGuardians = 0;
                    $sendToStudents = 0;

                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                        $noticeId = $row['notify_id'];
                        $noticeTitle = $row['title'];
                        $noticeDescription = $row['description'];
                        $noticeHasImage = $row['notify_has_image'];
                        $noticeImageLink = $row['notify_image_link'];
                        $noticeSentDate = $row['notify_sent_date'];
                        $noticeSent = $row['notify_sent'];
                        $noticeIsExpired = $row['is_expired'];
                        $dateCreated = $row['date_created'];
                        $dateCreated = getTimeAgo($dateCreated);

                        $subjectId = $notice->getSubjectIdFromNotifyId($noticeId);
                        $subject = new subject();
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        if ($subjectHasImage > 0) {
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        } else {
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        }

                        $noticeSentTo = $subjectTitle;
                        $noticeSentToUserAbb = $subjectAbb;
                        $noticeSentToUserHasImage = $subjectHasImage;
                        $noticeSentToUserImageLink = $subjectImageLink;

                        $noticeSentDate = new DateTime($noticeSentDate);
                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                        array_push($responseListOfNotices, array(
                            '1' => $noticeId,
                            '2' => $noticeTitle,
                            '3' => $noticeDescription,
                            '4' => $noticeHasImage,
                            '5' => $noticeImageLink,
                            '6' => $noticeSentDate,

                            '7' => $noticeSentTo,
                            '8' => $noticeSentToUserAccountType,
                            '9' => $noticeSentToUserAbb,
                            'a' => $noticeSentToUserHasImage,
                            'b' => $noticeSentToUserImageLink,

                            'c' => $sendToGuardians,
                            'd' => $sendToStudents,
                            'e' => $noticeSent,
                            'f' => $noticeIsExpired,
                            'g' => $dateCreated
                        ));
                    }
                }
                    break;

                case "class_teacher": {
                    $responseListOfNotices = array();

                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    if (strcasecmp($userAccountType, 'teacher') == 0) {
                        $classTeacher = new classTeacher();
                        if ($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0) {
                            $classTeacherId = $classTeacher->getUnDeletedClassTeacherIdFromTeacherId($userAccountId);
                            $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                            $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                            if ($divisionHasImage > 0) {
                                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                            } else {
                                $divisionImageLink = "";
                            }

                            $noticeSentTo = $divisionName;
                            $noticeSentToUserAbb = $divisionAbb;
                            $noticeSentToUserHasImage = $divisionHasImage;
                            $noticeSentToUserImageLink = $divisionImageLink;
                            $noticeSentToUserAccountType = "Teacher";

                            $queryListOfClassTeacherNotices = "select notify_id,send_to_students,send_to_guardians 
                            from notify_class_teacher where class_teacher_id = $classTeacherId;";
                            $resultListOfClassTeacherNotices = mysqli_query($this->con, $queryListOfClassTeacherNotices);
                            while ($row = mysqli_fetch_array($resultListOfClassTeacherNotices)) {
                                $noticeId = $row['notify_id'];
                                $sendToStudents = $row['send_to_students'];
                                $sendToGuardians = $row['send_to_guardians'];

                                $currentIsDeleted = $notice->getIsDeletedFromNotifyId($noticeId);
                                if ($currentIsDeleted == $isDeleted) {
                                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_has_image,
                                    notify_image_link,notify_sent_date,notify_sent,is_expired,date_created 
                                    from notify where notify_id = $noticeId;";

                                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                                        $noticeTitle = $row['title'];
                                        $noticeDescription = $row['description'];
                                        $noticeHasImage = $row['notify_has_image'];
                                        $noticeImageLink = $row['notify_image_link'];
                                        $noticeSentDate = $row['notify_sent_date'];
                                        $noticeSent = $row['notify_sent'];
                                        $noticeIsExpired = $row['is_expired'];
                                        $dateCreated = $row['date_created'];
                                        $dateCreated = getTimeAgo($dateCreated);

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentTo,
                                            '8' => $noticeSentToUserAccountType,
                                            '9' => $noticeSentToUserAbb,
                                            'a' => $noticeSentToUserHasImage,
                                            'b' => $noticeSentToUserImageLink,

                                            'c' => $sendToGuardians,
                                            'd' => $sendToStudents,
                                            'e' => $noticeSent,
                                            'f' => $noticeIsExpired,
                                            'g' => $dateCreated
                                        ));
                                    }
                                }
                            }
                        }
                    }
                }break;

                case "subject_teacher": {
                    $responseListOfNotices = array();
                    $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                    if (strcasecmp($userAccountType, 'teacher') == 0) {
                        $queryListOfTeacherSubjectDivisions = "select school_div_teacher_id,subject_id,school_div_id from school_div_teachers 
                        where teacher_id = $userAccountId and is_deleted = 0 order by date_created asc;";
                        $resultListOfTeacherSubjectDivisions = mysqli_query($this->con, $queryListOfTeacherSubjectDivisions);
                        while ($row = mysqli_fetch_array($resultListOfTeacherSubjectDivisions)) {
                            $schoolDivTeacherId = $row['school_div_teacher_id'];
                            $subjectId = $row['subject_id'];
                            $schoolDivId = $row['school_div_id'];

                            $subject = new subject();
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                            $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                            if ($divisionHasImage > 0) {
                                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                            } else {
                                $divisionImageLink = "";
                            }

                            $noticeSentTo = $divisionName . " - " . $subjectTitle;
                            $noticeSentToUserAbb = $divisionAbb;
                            $noticeSentToUserHasImage = $divisionHasImage;
                            $noticeSentToUserImageLink = $divisionImageLink;
                            $noticeSentToUserAccountType = "Teacher";

                            $queryListOfSubjectTeacherNotices = "select notify_id,send_to_students,send_to_guardians from notify_subject_teacher where school_div_teacher_id = $schoolDivTeacherId;";
                            $resultListOfSubjectTeacherNotices = mysqli_query($this->con, $queryListOfSubjectTeacherNotices);
                            while ($row = mysqli_fetch_array($resultListOfSubjectTeacherNotices)) {
                                $noticeId = $row['notify_id'];
                                $sendToStudents = $row['send_to_students'];
                                $sendToGuardians = $row['send_to_guardians'];

                                $currentIsDeleted = $notice->getIsDeletedFromNotifyId($noticeId);
                                if ($currentIsDeleted == $isDeleted) {
                                    $queryListOfNotices = "select notify_id,title,description,notify_has_image,
                                    notify_has_image,notify_image_link,notify_sent_date,notify_sent,is_expired,date_created 
                                    from notify where notify_id = $noticeId;";

                                    $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                                    while ($row = mysqli_fetch_array($resultListOfNotices)) {
                                        $noticeTitle = $row['title'];
                                        $noticeDescription = $row['description'];
                                        $noticeHasImage = $row['notify_has_image'];
                                        $noticeImageLink = $row['notify_image_link'];
                                        $noticeSentDate = $row['notify_sent_date'];
                                        $noticeSent = $row['notify_sent'];
                                        $noticeIsExpired = $row['is_expired'];
                                        $dateCreated = $row['date_created'];
                                        $dateCreated = getTimeAgo($dateCreated);

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentTo,
                                            '8' => $noticeSentToUserAccountType,
                                            '9' => $noticeSentToUserAbb,
                                            'a' => $noticeSentToUserHasImage,
                                            'b' => $noticeSentToUserImageLink,

                                            'c' => $sendToGuardians,
                                            'd' => $sendToStudents,
                                            'e' => $noticeSent,
                                            'f' => $noticeIsExpired,
                                            'g' => $dateCreated
                                        ));
                                    }
                                }
                            }
                        }
                    }
                }
                    break;
            }

            if (isset($responseListOfNotices)) {
                return $responseListOfNotices;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolNotice($schoolId,$isDeleted,$showExpired)
    {
        try {
            $school = new school();
            $noticeType = "school";
            $responseListOfNotices = array();

            if($showExpired > 0){
                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and notify_type = 'school'
                    order by notify_sent_date desc;";
            }else{
                $isExpired = 0;
                $noticeSent = 1;
                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and notify_type = 'school' order by notify_sent_date desc;";
            }

            $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
            while ($row = mysqli_fetch_array($resultListOfNotices)) {
                $noticeId = $row['notify_id'];
                $noticeTitle = $row['title'];
                $noticeDescription = $row['description'];
                $noticeHasImage = $row['notify_has_image'];
                $noticeImageLink = $row['notify_image_link'];
                $noticeSentDate = $row['notify_sent_date'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $schoolImageLink = "";
                } else {
                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                }

                $noticeSentBy = $schoolTitle;
                $noticeSentByUserAbb = $schoolAbb;
                $noticeSentByUserHasImage = $schoolHasImage;
                $noticeSentByUserImageLink = $schoolImageLink;
                $noticeSentByUserAccountType = "SchoolAdmin";
                $noticeSentDate = new DateTime($noticeSentDate);
                $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                array_push($responseListOfNotices, array(
                    '1' => $noticeId,
                    '2' => $noticeTitle,
                    '3' => $noticeDescription,
                    '4' => $noticeHasImage,
                    '5' => $noticeImageLink,
                    '6' => $noticeSentDate,

                    '7' => $noticeSentBy,
                    '8' => $noticeSentByUserAccountType,
                    '9' => $noticeSentByUserAbb,
                    'a' => $noticeSentByUserHasImage,
                    'b' => $noticeSentByUserImageLink,
                    'c' => $noticeType
                ));
            }

            if (isset($responseListOfNotices)) {
                return $responseListOfNotices;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $class = new classes();
            $notifyType = "class";

            $queryListOfClassNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId 
            and notify_type = $notifyType order by notify_sent_date desc;";

            $resultListOfClassNotice = mysqli_query($this->con, $queryListOfClassNotice);
            $responseListOfClassNotice = array();

            while ($row = mysqli_fetch_array($resultListOfClassNotice)) {
                $schoolClassId = $this->getSchoolClassIdFromNotifyId($row['notify_id']);
                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfClassNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_school_class_id' => $schoolClassId,
                    'notify_school_class_name' => $class->getClassNameFromSchoolClassId($schoolClassId),
                    'notify_school_class_abb' => $class->getClassAbbFromSchoolClassId($schoolClassId),
                    'notify_school_class_has_image' => $class->getClassHasImageFromSchoolClassId($schoolClassId),
                    'notify_school_class_image_link' => $class->getClassImageLinkFromSchoolClassId($schoolClassId),
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfClassNotice)) {
                $json = array('list_of_class_notice' => $responseListOfClassNotice);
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

    public function listOfDivisionNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $division = new division();
            $notifyType = "division";

            $queryListOfDivisionNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfDivisionNotice = mysqli_query($this->con, $queryListOfDivisionNotice);
            $responseListOfDivisionNotice = array();

            while ($row = mysqli_fetch_array($resultListOfDivisionNotice)) {

                $schoolDivisionId = $this->getSchoolDivIdFromNotifyId($row['notify_id']);
                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfDivisionNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_school_div_id' => $schoolDivisionId,
                    'notify_school_div_name' => $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId),
                    'notify_school_div_abb' => $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId),
                    'notify_school_div_has_image' => $division->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId),
                    'notify_school_div_image_link' => $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId),
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfClassNotice)) {
                $json = array('list_of_division_notice' => $responseListOfClassNotice);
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

    public function listOfStudentsNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "students";

            $queryListOfStudentsNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId 
            and notify_type = $notifyType order by notify_sent_date desc;";

            $resultListOfStudentsNotice = mysqli_query($this->con, $queryListOfStudentsNotice);
            $responseListOfStudentsNotice = array();

            while ($row = mysqli_fetch_array($resultListOfStudentsNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfStudentsNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfStudentsNotice)) {
                $json = array('list_of_student_notice' => $responseListOfStudentsNotice);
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

    public function listOfTeachersNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "teachers";

            $queryListOfTeachersNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfTeachersNotice = mysqli_query($this->con, $queryListOfTeachersNotice);

            $responseListOfTeachersNotice = array();

            while ($row = mysqli_fetch_array($resultListOfTeachersNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfTeachersNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfTeachersNotice)) {
                $json = array('list_of_teacher_notice' => $responseListOfTeachersNotice);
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

    public function listOfClassTeacherNotice($schoolId, $userPrimeId, $userAccountId, $userSubAccountType, $isDeleted)
    {
        try {
            $notifyType = "class_teacher";

            $queryListOfStudentsNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType 
            and notify_created_by_user_prime_id = $userPrimeId and notify_created_by_user_account_id = $userAccountId and notify_created_by_user_sub_account_type = $userSubAccountType
            order by notify_sent_date desc;";

            $resultListOfStudentsNotice = mysqli_query($this->con, $queryListOfStudentsNotice);

            $responseListOfStudentsNotice = array();

            while ($row = mysqli_fetch_array($resultListOfStudentsNotice)) {

                array_push($responseListOfStudentsNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified']
                ));
            }

            if (isset($responseListOfStudentsNotice)) {
                $json = array('list_of_class_teacher_notice' => $responseListOfStudentsNotice);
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

    public function listOfSubjectTeacherNotice($schoolId, $userPrimeId, $userAccountId, $userSubAccountType, $isDeleted)
    {
        try {
            $division = new division();
            $subject = new subject();
            $notifyType = "subject_teacher";

            $queryListOfSubjectTeacherNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType 
            and notify_created_by_user_prime_id = $userPrimeId and notify_created_by_user_account_id = $userAccountId and notify_created_by_user_sub_account_type = $userSubAccountType
            order by notify_sent_date desc;";

            $resultListOfSubjectTeacherNotice = mysqli_query($this->con, $queryListOfSubjectTeacherNotice);

            $responseListOfSubjectTeacherNotice = array();

            while ($row = mysqli_fetch_array($resultListOfSubjectTeacherNotice)) {

                $schoolDivTeacherId = $this->getSchoolDivTeacherIdFromNotifyId($row['notify_id']);
                $subjectId = $division->getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId);
                $schoolDivisionId = $division->getDivisionIdFromSchoolDivTeacherId($schoolDivTeacherId);

                array_push($responseListOfSubjectTeacherNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_subject_id' => $subjectId,
                    'notify_subject_has_image' => $subject->getSubjectHasImageFromSubjectId($subjectId),
                    'notify_subject_image' => $subject->getSubjectImageLinkFromSubjectId($subjectId),
                    'notify_subject_title' => $subject->getSubjectTitleFromSubjectId($subjectId),
                    'notify_subject_abb' => $subject->getSubjectAbbFromSubjectId($subjectId),
                    'notify_division_id' => $schoolDivisionId,
                    'notify_division_has_image' => $division->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId),
                    'notify_division_image_link' => $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId),
                    'notify_division_name' => $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId),
                    'notify_division_abb' => $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId)
                ));
            }

            if (isset($responseListOfSubjectTeacherNotice)) {
                $json = array('list_of_subject_teacher_notice' => $responseListOfSubjectTeacherNotice);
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

    public function listOfGuardiansNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "guardians";

            $queryListOfGuardiansNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfGuardiansNotice = mysqli_query($this->con, $queryListOfGuardiansNotice);

            $responseListOfGuardiansNotice = array();

            while ($row = mysqli_fetch_array($resultListOfGuardiansNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfGuardiansNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfGuardiansNotice)) {
                $json = array('list_of_guardians_notice' => $responseListOfGuardiansNotice);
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

    public function listOfExStudentsNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "ex_students";

            $queryListOfExStudentsNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfExStudentsNotice = mysqli_query($this->con, $queryListOfExStudentsNotice);

            $responseListOfExStudentsNotice = array();

            while ($row = mysqli_fetch_array($resultListOfExStudentsNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfExStudentsNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfExStudentsNotice)) {
                $json = array('list_of_ex_students_notice' => $responseListOfExStudentsNotice);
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

    public function listOfStaffNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "staff";

            $queryListOfStaffNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfStaffNotice = mysqli_query($this->con, $queryListOfStaffNotice);

            $responseListOfStaffNotice = array();

            while ($row = mysqli_fetch_array($resultListOfStaffNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfStaffNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfStaffNotice)) {
                $json = array('list_of_staff_notice' => $responseListOfStaffNotice);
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

    public function listOfEmployeesNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "employees";

            $queryListOfSchoolNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfSchoolNotice = mysqli_query($this->con, $queryListOfSchoolNotice);

            $responseListOfSchoolNotice = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfSchoolNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfSchoolNotice)) {
                $json = array('list_of_employees_notice' => $responseListOfSchoolNotice);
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

    public function listOfIndividualNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "individual";

            $queryListOfIndividualNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfIndividualNotice = mysqli_query($this->con, $queryListOfIndividualNotice);

            $responseListOfIndividualNotice = array();

            while ($row = mysqli_fetch_array($resultListOfIndividualNotice)) {

                $individualUserPrimeId = $this->getIndividualUserPrimeIdFromNotifyId($row['notify_id']);
                $individualUserAccountId = $this->getIndividualUserAccountIdFromNotifyId($row['notify_id']);
                $individualUserSubAccountType = $this->getIndividualUserSubAccountTypeFromNotifyId($row['notify_id']);

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfIndividualNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_individual_user_prime_id' => $individualUserPrimeId,
                    'notify_individual_user_account_id' => $individualUserAccountId,
                    'notify_individual_user_sub_account_type' => $individualUserSubAccountType,
                    'notify_individual_user_name' => $user->getOfficialUserName($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType),
                    'notify_individual_user_abb' => $user->getOfficialUserAbb($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType),
                    'notify_individual_user_has_image' => $user->getOfficialUserHasPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType),
                    'notify_individual_user_image_link' => $user->getOfficialUserPic($individualUserPrimeId, $individualUserAccountId, $individualUserSubAccountType),
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfIndividualNotice)) {
                $json = array('list_of_individual_notice' => $responseListOfIndividualNotice);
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

    public function listOfAllClassTeachersNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $notifyType = "all_class_teachers";

            $queryListOfStudentsNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfStudentsNotice = mysqli_query($this->con, $queryListOfStudentsNotice);

            $responseListOfClassTeachersNotice = array();

            while ($row = mysqli_fetch_array($resultListOfStudentsNotice)) {

                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                array_push($responseListOfClassTeachersNotice, array(
                    'notify_id' => $row['notify_id'],
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfClassTeachersNotice)) {
                $json = array('list_of_all_class_teachers_notice' => $responseListOfClassTeachersNotice);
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

    public function listOfAllSubjectTeachersNotice($schoolId, $isDeleted)
    {
        try {
            $user = new user();
            $subject = new subject();
            $notifyType = "all_subject_teachers";

            $queryListOfStudentsNotice = "select * from notify where is_deleted = $isDeleted and school_id = $schoolId and notify_type = $notifyType
            order by notify_sent_date desc;";

            $resultListOfStudentsNotice = mysqli_query($this->con, $queryListOfStudentsNotice);

            $responseListOfSubjectTeachersNotice = array();

            while ($row = mysqli_fetch_array($resultListOfStudentsNotice)) {

                $notifyId = $row['notify_id'];
                $notifyCreatedByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $notifyCreatedByUserAccountId = $row['notify_created_by_user_account_id'];
                $notifyCreatedByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];
                $subjectId = $this->getSubjectIdFromNotifyId($notifyId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                array_push($responseListOfSubjectTeachersNotice, array(
                    'notify_id' => $notifyId,
                    'notify_title' => $row['title'],
                    'notify_description' => $row['description'],
                    'notify_has_image' => $row['notify_has_image'],
                    'notify_image_link' => $row['notify_image_link'],
                    'notify_sent_date' => $row['notify_sent_date'],
                    'notify_expiry_date' => $row['notify_expiry_date'],
                    'notify_sent' => $row['notify_sent'],
                    'notify_is_expired' => $row['notify_is_expired'],
                    'notify_subject_title' => $subjectTitle,
                    'notify_subject_has_image' => $subjectHasImage,
                    'notify_subject_image_link' => $subjectImageLink,
                    'notify_subject_abb' => $subjectAbb,
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified'],
                    'notify_created_by_user_prime_id' => $notifyCreatedByUserPrimeId,
                    'notify_created_by_user_account_id' => $notifyCreatedByUserAccountId,
                    'notify_created_by_user_sub_account_type' => $notifyCreatedByUserSubAccountType,
                    'notify_created_by_user_name' => $user->getOfficialUserName($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_has_image' => $user->getOfficialUserHasPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_image_link' => $user->getOfficialUserPic($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType),
                    'notify_created_by_user_abb' => $user->getOfficialUserAbb($notifyCreatedByUserPrimeId, $notifyCreatedByUserAccountId, $notifyCreatedByUserSubAccountType)
                ));
            }

            if (isset($responseListOfSubjectTeachersNotice)) {
                $json = array('list_of_all_subject_teachers_notice' => $responseListOfSubjectTeachersNotice);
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

    public function getSchoolClassIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM notify_class WHERE notify_id = ?");
            $stmt->bind_param("i", $notifyId);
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

    public function getSchoolDivIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM notify_div WHERE notify_id = ?");
            $stmt->bind_param("i", $notifyId);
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

    public function getIndividualUserPrimeIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT individual_user_prime_id FROM notify_individual WHERE notify_id = ?");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($individualUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $individualUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualUserAccountIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT individual_user_account_id FROM notify_individual WHERE notify_id = ?");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($individualUserAccountId);
                $stmt->fetch();
                $stmt->close();
                return $individualUserAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualUserSubAccountTypeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT individual_user_sub_account_type FROM notify_individual WHERE notify_id = ?");
            $stmt->bind_param("s", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($individualUserSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $individualUserSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassTeacherIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM notify_class_teacher WHERE notify_id = ?");
            $stmt->bind_param("i", $notifyId);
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

    public function getSchoolDivTeacherIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_teacher_id FROM notify_subject_teacher WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivTeacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSubjectIdFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM notify_all_subject_teachers WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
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

    private function getIsDeletedFromNotifyId($noticeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM notify WHERE notify_id = ?;");
            $stmt->bind_param("i", $noticeId);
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

    private function getNotifySentFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notify_sent FROM notify WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($notifySent);
                $stmt->fetch();
                $stmt->close();
                return $notifySent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyNotificationManager()
    {
        $isDeleted = 0;
        $timeRightNow = getServerTimeComplete();
        $subscription = new subscription();
        $school = new school();
        $classTeacher = new classTeacher();
        $division = new division();
        $teacher = new teacher();

        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $isExpired = 0;
                $notifySent = 0;
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow = $timeRightNow->format("Y-m-d H:i:s.u");

                $queryListOfPendingSchoolNotices = "select notify_id, notify_type, title, description, notify_has_image,
                notify_image_link, notify_expiry_date from notify where is_deleted = $isDeleted 
                and school_id = $schoolId and is_expired = $isExpired and notify_sent = $notifySent and notify_sent_date <= '$timeRightNow'";
                $resultListOfPendingSchoolNotices = mysqli_query($this->con, $queryListOfPendingSchoolNotices);
                while ($row = mysqli_fetch_array($resultListOfPendingSchoolNotices)) {
                    $notifyId = $row['notify_id'];
                    $notifyType = $row['notify_type'];
                    $notifyTitle = $row['title'];
                    $notifyDescription = $row['description'];
                    $notifyHasImage = $row['notify_has_image'];
                    $notifyImageLink = $row['notify_image_link'];
                    $notifyExpiryDate = $row['notify_expiry_date'];
                    $notifyExpiryDate = new DateTime($notifyExpiryDate);
                    $notifyExpiryDate = strtotime($notifyExpiryDate);

                    $timeRightNow = new DateTime($timeRightNow);
                    $timeRightNow = strtotime($timeRightNow);

                    switch ($notifyType) {
                        case "school": {
                            if ($this->setNotifySentFromNotifyId(1, $notifyId)) {
                                if ($timeRightNow >= $notifyExpiryDate) {
                                    $this->setIsExpiredFromNotifyId(1, $notifyId);
                                }
                                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                $from = "From - " . $schoolTitle;
                                $typeId = "notice_school";

                                /* Students */
                                $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
                                where school_id = $schoolId and is_deleted = $isDeleted;";
                                $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                                while ($row = mysqli_fetch_array($resultListOfStudents)) {
                                    $userAccountId = $row['student_id'];
                                    $userPrimeId = $row['prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];
                                    $notifyGuardians = true;
                                    $notifyStudents = true;
                                    $this->sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }

                                /* Teachers */
                                $queryListOfTeachers = "select teacher_id, prime_id, user_sub_account_type from prime_teachers 
                                where school_id = $schoolId and is_deleted = $isDeleted;";
                                $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                                while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                                    $userAccountId = $row['teacher_id'];
                                    $userPrimeId = $row['prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }

                                /* Staff */
                                $queryListOfStaff = "select staff_id, prime_id, user_sub_account_type from prime_staff 
                                where school_id = $schoolId and is_deleted = $isDeleted;";
                                $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
                                while ($row = mysqli_fetch_array($resultListOfStaff)) {
                                    $userAccountId = $row['staff_id'];
                                    $userPrimeId = $row['prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }

                                /* ExStudents */
                                $queryListOfExStudents = "select ex_student_id, user_prime_id, user_sub_account_type from prime_ex_students 
                                where school_id = $schoolId and is_deleted = $isDeleted;";
                                $resultListOfExStudents = mysqli_query($this->con, $queryListOfExStudents);
                                while ($row = mysqli_fetch_array($resultListOfExStudents)) {
                                    $userAccountId = $row['ex_student_id'];
                                    $userPrimeId = $row['user_prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }

                                /* Trustees */
                                $queryListOfTrustees = "select trustee_id, user_prime_id, user_sub_account_type from prime_trustee 
                                where school_id = $schoolId and is_deleted = $isDeleted;";
                                $resultListOfTrustees = mysqli_query($this->con, $queryListOfTrustees);
                                while ($row = mysqli_fetch_array($resultListOfTrustees)) {
                                    $userAccountId = $row['trustee_id'];
                                    $userPrimeId = $row['user_prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }

                                /* Principals */
                                $queryListOfPrincipals = "select principal_id, prime_id, user_sub_account_type from prime_principals 
                                where school_id = $schoolId and is_deleted = $isDeleted;";
                                $resultListOfPrincipals = mysqli_query($this->con, $queryListOfPrincipals);
                                while ($row = mysqli_fetch_array($resultListOfPrincipals)) {
                                    $userAccountId = $row['principal_id'];
                                    $userPrimeId = $row['prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }
                            }
                        }
                            break;

                        case "class": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolClassId = $this->getSchoolClassIdFromNotifyId($notifyId);
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_class";

                            $sendToGuardians = $this->getSendToGuardiansClassNoticeFromNotifyId($notifyId);
                            $sendToTeachers = $this->getSendToTeachersClassNoticeFromNotifyId($notifyId);
                            $sendToStudents = $this->getSendToStudentsClassNoticeFromNotifyId($notifyId);

                            /* Students */
                            $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
                            where school_id = $schoolId and is_deleted = $isDeleted and school_class_id = $schoolClassId;";
                            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                                $userAccountId = $row['student_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];

                                if ($sendToGuardians > 0) {
                                    $notifyGuardians = true;
                                } else {
                                    $notifyGuardians = false;
                                }

                                if ($sendToStudents > 0) {
                                    $notifyStudents = true;
                                } else {
                                    $notifyStudents = false;
                                }

                                $this->sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }

                            if ($sendToTeachers > 0) {
                                /* Teachers */
                                $queryListOfTeachers = "select teacher_id from school_class_teachers where school_id = $schoolId and
                                school_class_id = $schoolClassId and is_deleted = $isDeleted;";
                                $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                                while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                                    $userAccountId = $row['teacher_id'];
                                    $userPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                    $userSubAccountType =$teacher->getUserSubAccountTypeFromTeacherId($userAccountId);
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }
                            }
                        }
                            break;

                        case "division": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $schoolDivId = $this->getSchoolDivIdFromNotifyId($notifyId);
                            $typeId = "notice_division";

                            $sendToGuardians = $this->getSendToGuardiansDivisionNoticeFromNotifyId($notifyId);
                            $sendToTeachers = $this->getSendToTeachersDivisionNoticeFromNotifyId($notifyId);
                            $sendToStudents = $this->getSendToStudentsDivisionNoticeFromNotifyId($notifyId);

                            /* Students */
                            $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
                            where school_id = $schoolId and is_deleted = $isDeleted and school_div_id = $schoolDivId;";
                            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                                $userAccountId = $row['student_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];

                                if ($sendToGuardians > 0) {
                                    $notifyGuardians = true;
                                } else {
                                    $notifyGuardians = false;
                                }

                                if ($sendToStudents > 0) {
                                    $notifyStudents = true;
                                } else {
                                    $notifyStudents = false;
                                }

                                $this->sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }

                            if ($sendToTeachers > 0) {
                                /* Teachers */
                                $queryListOfTeachers = "select teacher_id from school_div_teachers where school_id = $schoolId and
                                school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                                $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                                while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                                    $userAccountId = $row['teacher_id'];
                                    $userPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                    $userSubAccountType =$teacher->getUserSubAccountTypeFromTeacherId($userAccountId);
                                    $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                        $notifyDescription, $notifyHasImage, $notifyImageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }
                            }
                        }
                            break;

                        case "students": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_students";

                            /* Students */
                            $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                                $userAccountId = $row['student_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];
                                $notifyGuardians = $this->getSendToGuardiansNotifyStudentsNoticeFromNotifyId($notifyId);
                                if ($notifyGuardians > 0) {
                                    $notifyGuardians = true;
                                } else {
                                    $notifyGuardians = false;
                                }
                                $notifyStudents = true;

                                $this->sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "teachers": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_teachers";

                            /* Teachers */
                            $queryListOfTeachers = "select teacher_id, prime_id, user_sub_account_type from prime_teachers 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                                $userAccountId = $row['teacher_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "staff": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_staff";

                            /* Staff */
                            $queryListOfStaff = "select staff_id, prime_id, user_sub_account_type from prime_staff 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfStaff = mysqli_query($this->con, $queryListOfStaff);
                            while ($row = mysqli_fetch_array($resultListOfStaff)) {
                                $userAccountId = $row['staff_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "employees": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_employees";

                            /* Employees */
                            $queryListOfEmployees = "select user_account_id, user_prime_id, user_sub_account_type from employees 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfEmployees = mysqli_query($this->con, $queryListOfEmployees);
                            while ($row = mysqli_fetch_array($resultListOfEmployees)) {
                                $userAccountId = $row['user_account_id'];
                                $userPrimeId = $row['user_prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "guardians": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_guardians";

                            /* Guardians */
                            $queryListOfGuardians = "select guardian_id, prime_id, user_sub_account_type from prime_guardians 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
                            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                                $userAccountId = $row['guardian_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "ex_students": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_ex_students";

                            /* ExStudents */
                            $queryListOfExStudents = "select ex_student_id, user_prime_id, user_sub_account_type from prime_ex_students 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfExStudents = mysqli_query($this->con, $queryListOfExStudents);
                            while ($row = mysqli_fetch_array($resultListOfExStudents)) {
                                $userAccountId = $row['ex_student_id'];
                                $userPrimeId = $row['user_prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "individual": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_individual";

                            $userAccountId = $this->getIndividualUserAccountIdFromNotifyId($notifyId);
                            $userPrimeId = $this->getIndividualUserPrimeIdFromNotifyId($notifyId);
                            $userSubAccountType = $this->getIndividualUserSubAccountTypeFromNotifyId($notifyId);
                            $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                $notifyDescription, $notifyHasImage, $notifyImageLink,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                        }
                            break;

                        case "class_teacher": {
                            $classTeacherId = $this->getClassTeacherIdFromNotifyId($notifyId);
                            $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);
                            $sendToGuardians = $this->getSendToGuardiansClassTeacherNoticeFromNotifyId($notifyId);
                            $sendToStudents = $this->getSendToStudentsClassTeacherNoticeFromNotifyId($notifyId);

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_class_teacher";

                            /* Students */
                            $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
                            where school_id = $schoolId and is_deleted = $isDeleted and school_div_id = $schoolDivId;";
                            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                                $userAccountId = $row['student_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];

                                if ($sendToGuardians > 0) {
                                    $notifyGuardians = true;
                                } else {
                                    $notifyGuardians = false;
                                }

                                if ($sendToStudents > 0) {
                                    $notifyStudents = true;
                                } else {
                                    $notifyStudents = false;
                                }

                                $this->sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;
                        case "subject_teacher": {
                            $sendToGuardians = $this->getSendToGuardiansSubjectTeacherNoticeFromNotifyId($notifyId);
                            $sendToStudents = $this->getSendToStudentsSubjectTeacherNoticeFromNotifyId($notifyId);

                            $schoolDivTeacherId = $this->getSchoolDivTeacherIdFromNotifyId($notifyId);
                            $schoolDivId = $division->getDivisionIdFromSchoolDivTeacherId($schoolDivTeacherId);

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_subject_teacher";

                            /* Students */
                            $queryListOfStudents = "select student_id, prime_id, user_sub_account_type from prime_students 
                            where school_id = $schoolId and is_deleted = $isDeleted and school_div_id = $schoolDivId;";
                            $resultListOfStudents = mysqli_query($this->con, $queryListOfStudents);
                            while ($row = mysqli_fetch_array($resultListOfStudents)) {
                                $userAccountId = $row['student_id'];
                                $userPrimeId = $row['prime_id'];
                                $userSubAccountType = $row['user_sub_account_type'];

                                if ($sendToGuardians > 0) {
                                    $notifyGuardians = true;
                                } else {
                                    $notifyGuardians = false;
                                }

                                if ($sendToStudents > 0) {
                                    $notifyStudents = true;
                                } else {
                                    $notifyStudents = false;
                                }

                                $this->sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;
                        case "all_class_teachers": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_all_class_teachers";

                            /* Teachers */
                            $queryListOfTeachers = "select teacher_id from class_teacher 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                                $userAccountId = $row['teacher_id'];
                                $userPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                $userSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;

                        case "all_subject_teachers": {
                            if ($timeRightNow >= $notifyExpiryDate) {
                                $this->setIsExpiredFromNotifyId(1, $notifyId);
                            }

                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $from = "From - " . $schoolTitle;
                            $typeId = "notice_all_subject_teachers";

                            /* Teachers */
                            $queryListOfTeachers = "select teacher_id from subject_teachers 
                            where school_id = $schoolId and is_deleted = $isDeleted;";
                            $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                            while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                                $userAccountId = $row['teacher_id'];
                                $userPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                $userSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);
                                $this->sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                    $notifyDescription, $notifyHasImage, $notifyImageLink,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }
                        }
                            break;
                    }
                }

                $isExpired = 0;
                $notifySent = 1;

                $queryListOfExpiringSchoolNotices = "select notify_id from notify where is_deleted = $isDeleted 
                and school_id = $schoolId and is_expired = $isExpired and notify_sent = $notifySent and notify_expiry_date <= '$timeRightNow';";
                $resultListOfExpiringSchoolNotices = mysqli_query($this->con, $queryListOfExpiringSchoolNotices);
                while ($row = mysqli_fetch_array($resultListOfExpiringSchoolNotices)) {
                    $notifyId = $row['notify_id'];
                    $this->setIsExpiredFromNotifyId(1, $notifyId);
                }
            }
        }
    }

    private function setNotifySentFromNotifyId($notifySent, $notifyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notify SET notify_sent = ?, date_modified = ? WHERE notify.notify_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $notifySent, $dateModified, $notifyId);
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

    private function setIsExpiredFromNotifyId($isExpired, $notifyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notify SET is_expired = ?, date_modified = ? WHERE notify.notify_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isExpired, $dateModified, $notifyId);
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

    private function sendNotificationStudentOfNotice($typeId, $notifyStudents, $notifyGuardians, $from, $schoolId, $notifyTitle,
                                                     $notifyDescription, $notifyHasImage, $notifyImageLink,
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
        $largeIconAbb = "NC";
        $sendSms = true;

        $contentTitle = "Notice - " . $notifyTitle;
        $contentText = "Title - " . $notifyTitle . "\nDescription - " . $notifyDescription . "\nFrom - " . $from;

        $smsText = $contentText;

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "critical";
        $lines = array();
        $groupTag = "notice";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        if ($notifyHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notifyImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";

        if ($notifyStudents) {
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
        }

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($userAccountId);

        if ($notifyGuardians) {
            $studentName = $student->getStudentNameFromStudentId($userAccountId);
            $contentText = "Title - " . $notifyTitle . "\nDescription - " . $notifyDescription . "\nFrom - " . $from . "\n For - " . $studentName;
            $smsText = $contentText;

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
    }

    private function sendNotificationUserOfNotice($typeId, $from, $schoolId, $notifyTitle,
                                                  $notifyDescription, $notifyHasImage, $notifyImageLink,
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
        $largeIconAbb = "NC";
        $sendSms = true;

        $contentTitle = "Notice - " . $notifyTitle;
        $contentText = "Title - " . $notifyTitle . "\nDescription - " . $notifyDescription . "\nFrom - " . $from;

        $smsText = $contentText;

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "critical";
        $lines = array();
        $groupTag = "notice";

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        if ($notifyHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $notifyImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function getSendToGuardiansNotifyStudentsNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_guardians FROM notify_students WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToGuardians);
                $stmt->fetch();
                $stmt->close();
                return $sendToGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToGuardiansSubjectTeacherNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_guardians FROM notify_subject_teacher WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToGuardians);
                $stmt->fetch();
                $stmt->close();
                return $sendToGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToStudentsSubjectTeacherNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_students FROM notify_subject_teacher WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToStudents);
                $stmt->fetch();
                $stmt->close();
                return $sendToStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToGuardiansClassTeacherNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_guardians FROM notify_class_teacher WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToGuardians);
                $stmt->fetch();
                $stmt->close();
                return $sendToGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToStudentsClassTeacherNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_students FROM notify_class_teacher WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToStudents);
                $stmt->fetch();
                $stmt->close();
                return $sendToStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToGuardiansDivisionNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_guardians FROM notify_div WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToGuardians);
                $stmt->fetch();
                $stmt->close();
                return $sendToGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToTeachersDivisionNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_teachers FROM notify_div WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToTeachers);
                $stmt->fetch();
                $stmt->close();
                return $sendToTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToStudentsDivisionNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_students FROM notify_div WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToStudents);
                $stmt->fetch();
                $stmt->close();
                return $sendToStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToGuardiansClassNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_guardians FROM notify_class WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToGuardians);
                $stmt->fetch();
                $stmt->close();
                return $sendToGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToTeachersClassNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_teachers FROM notify_class WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToTeachers);
                $stmt->fetch();
                $stmt->close();
                return $sendToTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSendToStudentsClassNoticeFromNotifyId($notifyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_to_students FROM notify_class WHERE notify_id = ?;");
            $stmt->bind_param("i", $notifyId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendToGuardians);
                $stmt->fetch();
                $stmt->close();
                return $sendToGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualNotice($notifyId)
    {
        try {
            $queryIndividualNotice = "SELECT notify_id, school_id, title, description, notify_has_image, notify_image_link,
            notify_sent_date, notify_expiry_date, notify_sent, notify_type, is_expired, is_deleted, notify_created_by_user_prime_id,
            notify_created_by_user_account_id, notify_created_by_user_sub_account_type, date_created, date_modified
            FROM notify where notify_id = $notifyId ORDER BY date_created DESC;";
            $responseIndividualNotice = array();
            $user = new user();
            $notify = new notice();
            $school = new school();
            $subject = new subject();
            $classes = new classes();
            $division = new division();
            $teacher = new teacher();
            $classTeacher = new classTeacher();

            $resultIndividualNotice = mysqli_query($this->con, $queryIndividualNotice);
            while ($row = mysqli_fetch_array($resultIndividualNotice)) {
                $notifyId = $row['notify_id'];
                $schoolId = $row['school_id'];
                $title = $row['title'];
                $description = $row['description'];
                $notifyHasImage = $row['notify_has_image'];
                $notifyImageLink = $row['notify_image_link'];
                $notifySentDate = $row['notify_sent_date'];
                $notifyExpiryDate = $row['notify_expiry_date'];
                $notifySent = $row['notify_sent'];
                $notifyType = $row['notify_type'];

                $isExpired = $row['is_expired'];
                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['notify_created_by_user_prime_id'];
                $createdByUserAccountId = $row['notify_created_by_user_account_id'];
                $createdByUserSubAccountType = $row['notify_created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $notifySentDate = new DateTime($notifySentDate);
                $sentDate = $notifySentDate->format('Y-m-d');
                $sentTime = $notifySentDate->format('H:i:s');

                $notifyExpiryDate = new DateTime($notifyExpiryDate);
                $expiryDate = $notifyExpiryDate->format('Y-m-d');
                $expiryTime = $notifyExpiryDate->format('H:i:s');

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                } else {
                    $createdByUserImageLink = "";
                }

                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                switch ($notifyType) {
                    case "school":
                    case "teachers":
                    case "staff":
                    case "employees":
                    case "guardians":
                    case "ex_students": {
                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified
                        );
                    }
                        break;

                    case "class": {
                        $schoolClassId = $notify->getSchoolClassIdFromNotifyId($notifyId);
                        $schoolClassTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                        $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                        $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                        if ($schoolClassHasImage > 0) {
                            $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                        } else {
                            $schoolClassImageLink = "";
                        }

                        $sendToGuardians = $notify->getSendToGuardiansClassNoticeFromNotifyId($notifyId);
                        $sendToStudents = $notify->getSendToStudentsClassNoticeFromNotifyId($notifyId);
                        $sendToTeachers = $notify->getSendToTeachersClassNoticeFromNotifyId($notifyId);

                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            'r' => $sendToStudents,
                            's' => $sendToGuardians,
                            't' => $sendToTeachers,

                            'a5' => $schoolClassId,
                            'a6' => $schoolClassTitle,
                            'a7' => $schoolClassAbb,
                            'a8' => $schoolClassHasImage,
                            'a9' => $schoolClassImageLink
                        );
                    }
                        break;

                    case "division": {
                        $schoolDivisionId = $notify->getSchoolDivIdFromNotifyId($notifyId);
                        $schoolDivisionTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                        $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                        $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                        if ($schoolDivisionHasImage > 0) {
                            $schoolDivisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);
                        } else {
                            $schoolDivisionImageLink = "";
                        }

                        $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
                        $schoolClassTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                        $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                        $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                        if ($schoolClassHasImage > 0) {
                            $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                        } else {
                            $schoolClassImageLink = "";
                        }

                        $sendToGuardians = $notify->getSendToGuardiansDivisionNoticeFromNotifyId($notifyId);
                        $sendToStudents = $notify->getSendToStudentsDivisionNoticeFromNotifyId($notifyId);
                        $sendToTeachers = $notify->getSendToTeachersDivisionNoticeFromNotifyId($notifyId);

                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            'r' => $sendToStudents,
                            's' => $sendToGuardians,
                            't' => $sendToTeachers,

                            'a5' => $schoolClassId,
                            'a6' => $schoolClassTitle,
                            'a7' => $schoolClassAbb,
                            'a8' => $schoolClassHasImage,
                            'a9' => $schoolClassImageLink,

                            'b1' => $schoolDivisionId,
                            'b2' => $schoolDivisionTitle,
                            'b3' => $schoolDivisionAbb,
                            'b4' => $schoolDivisionHasImage,
                            'b5' => $schoolDivisionImageLink
                        );
                    }
                        break;

                    case "class_teacher": {
                        $classTeacherId = $notify->getClassTeacherIdFromNotifyId($notifyId);
                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                        $schoolDivisionId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);

                        $schoolDivisionTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                        $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                        $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                        if ($schoolDivisionHasImage > 0) {
                            $schoolDivisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);
                        } else {
                            $schoolDivisionImageLink = "";
                        }

                        $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
                        $schoolClassTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                        $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                        $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                        if ($schoolClassHasImage > 0) {
                            $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                        } else {
                            $schoolClassImageLink = "";
                        }

                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                        } else {
                            $teacherImageLink = "";
                        }

                        $sendToGuardians = $notify->getSendToGuardiansClassTeacherNoticeFromNotifyId($notifyId);
                        $sendToStudents = $notify->getSendToStudentsClassTeacherNoticeFromNotifyId($notifyId);
                        $sendToTeachers = 0;

                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            'r' => $sendToStudents,
                            's' => $sendToGuardians,
                            't' => $sendToTeachers,

                            'a5' => $schoolClassId,
                            'a6' => $schoolClassTitle,
                            'a7' => $schoolClassAbb,
                            'a8' => $schoolClassHasImage,
                            'a9' => $schoolClassImageLink,

                            'b1' => $classTeacherId,/*Class teacher id is needed at android end*/
                            'b2' => $schoolDivisionTitle,
                            'b3' => $schoolDivisionAbb,
                            'b4' => $schoolDivisionHasImage,
                            'b5' => $schoolDivisionImageLink,

                            'b6' => $teacherId,
                            'b7' => $teacherName,
                            'b8' => $teacherAbb,
                            'b9' => $teacherHasImage,
                            'c1' => $teacherImageLink,
                            'c2' => $teacherUserSubAccountType
                        );
                    }
                        break;

                    case "subject_teacher": {
                        $schoolDivTeacherId = $notify->getSchoolDivTeacherIdFromNotifyId($notifyId);

                        $schoolDivisionId = $division->getDivisionIdFromSchoolDivTeacherId($schoolDivTeacherId);
                        $teacherId = $division->getTeacherIdFromSchoolDivTeacherId($schoolDivTeacherId);
                        $subjectId = $division->getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId);

                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        if ($subjectHasImage > 0) {
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        } else {
                            $subjectImageLink = "";
                        }

                        $schoolDivisionTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                        $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                        $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                        if ($schoolDivisionHasImage > 0) {
                            $schoolDivisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);
                        } else {
                            $schoolDivisionImageLink = "";
                        }

                        $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
                        $schoolClassTitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                        $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                        $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                        if ($schoolClassHasImage > 0) {
                            $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                        } else {
                            $schoolClassImageLink = "";
                        }

                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                        } else {
                            $teacherImageLink = "";
                        }

                        $sendToGuardians = $notify->getSendToGuardiansSubjectTeacherNoticeFromNotifyId($notifyId);
                        $sendToStudents = $notify->getSendToStudentsSubjectTeacherNoticeFromNotifyId($notifyId);
                        $sendToTeachers = 0;

                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            'r' => $sendToStudents,
                            's' => $sendToGuardians,
                            't' => $sendToTeachers,

                            'a5' => $schoolClassId,
                            'a6' => $schoolClassTitle,
                            'a7' => $schoolClassAbb,
                            'a8' => $schoolClassHasImage,
                            'a9' => $schoolClassImageLink,

                            'b1' => $schoolDivTeacherId, /*school_div_teacher_id is needed at android end*/
                            'b2' => $schoolDivisionTitle,
                            'b3' => $schoolDivisionAbb,
                            'b4' => $schoolDivisionHasImage,
                            'b5' => $schoolDivisionImageLink,

                            'b6' => $teacherId,
                            'b7' => $teacherName,
                            'b8' => $teacherAbb,
                            'b9' => $teacherHasImage,
                            'c1' => $teacherImageLink,
                            'c2' => $teacherUserSubAccountType,

                            'c3' => $subjectId,
                            'c4' => $subjectTitle,
                            'c5' => $subjectAbb,
                            'c6' => $subjectHasImage,
                            'c7' => $subjectImageLink
                        );
                    }
                        break;

                    case "students": {
                        $sendToGuardians = $notify->getSendToGuardiansNotifyStudentsNoticeFromNotifyId($notifyId);

                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            's' => $sendToGuardians
                        );
                    }
                        break;

                    case "individual": {
                        $receiverUserPrimeId = $notify->getIndividualUserPrimeIdFromNotifyId($notifyId);
                        $receiverUserAccountId = $notify->getIndividualUserAccountIdFromNotifyId($notifyId);
                        $receiverUserSubAccountType = $notify->getIndividualUserSubAccountTypeFromNotifyId($notifyId);

                        $receiverUserName = $user->getOfficialUserName($receiverUserPrimeId, $receiverUserAccountId, $receiverUserSubAccountType);
                        $receiverUserHasImage = $user->getOfficialUserHasPic($receiverUserPrimeId, $receiverUserAccountId, $receiverUserSubAccountType);
                        if ($receiverUserHasImage > 0) {
                            $receiverUserImageLink = $user->getOfficialUserPic($receiverUserPrimeId, $receiverUserAccountId, $receiverUserSubAccountType);
                        } else {
                            $receiverUserImageLink = "";
                        }

                        $receiverUserAbb = $user->getOfficialUserAbb($receiverUserPrimeId, $receiverUserAccountId, $receiverUserSubAccountType);


                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            'c8' => $receiverUserName,
                            'c9' => $receiverUserHasImage,
                            'd1' => $receiverUserImageLink,
                            'd2' => $receiverUserAbb,
                            'd3' => $receiverUserSubAccountType,
                            'd4' => $receiverUserPrimeId,
                            'd5' => $receiverUserAccountId
                        );
                    }
                        break;

                    case "all_subject_teachers": {
                        $subjectId = $notify->getSubjectIdFromNotifyId($notifyId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        if ($subjectHasImage > 0) {
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        } else {
                            $subjectImageLink = "";
                        }

                        $responseIndividualNotice = array(
                            '1' => $notifyId,
                            '2' => $title,
                            '3' => $description,
                            '4' => $notifyHasImage,
                            '5' => $notifyImageLink,
                            '6' => $notifyType,
                            '7' => $notifySent,
                            '8' => $isExpired,

                            '9' => $sentDate,
                            'a' => $sentTime,
                            'b' => $expiryDate,
                            'c' => $expiryTime,

                            'd' => $schoolId,
                            'e' => $schoolTitle,
                            'f' => $schoolHasImage,
                            'g' => $schoolImageLink,
                            'h' => $schoolAbb,

                            'i' => $isDeleted,
                            'j' => $createdByUserName,
                            'k' => $createdByUserHasImage,
                            'l' => $createdByUserImageLink,
                            'm' => $createdByUserAbb,
                            'n' => $createdByUserSubAccountType,
                            'o' => $dateCreated,
                            'p' => $dateModified,

                            'c3' => $subjectId,
                            'c4' => $subjectTitle,
                            'c5' => $subjectAbb,
                            'c6' => $subjectHasImage,
                            'c7' => $subjectImageLink
                        );
                    }
                        break;
                }
            }

            if (isset($responseIndividualNotice)) {
                return $responseIndividualNotice;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyNotices($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $notice = new notice();
        $responseListOfNotices = array();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        switch ($userAccountType) {
            case "student": {
                $student = new student();
                $classTeacher = new classTeacher();
                $teacher = new teacher();
                $division = new division();

                $studentSchoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
                $studentSchoolClassId = $student->getSchoolClassIdFromStudentId($userAccountId);

                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'class' or notify_type = 'division' 
                    or notify_type = 'students' or notify_type = 'individual' or notify_type = 'class_teacher'
                    or notify_type = 'subject_teacher') order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "class": {
                            $noticeSchoolClassId = $notice->getSchoolClassIdFromNotifyId($noticeId);
                            if ($studentSchoolClassId == $noticeSchoolClassId) {
                                $sendToStudents = $notice->getSendToStudentsClassNoticeFromNotifyId($noticeId);
                                if ($sendToStudents > 0) {
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                    if ($schoolHasImage > 0) {
                                        $schoolImageLink = "";
                                    } else {
                                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                    }

                                    $noticeSentBy = $schoolTitle;
                                    $noticeSentByUserAbb = $schoolAbb;
                                    $noticeSentByUserHasImage = $schoolHasImage;
                                    $noticeSentByUserImageLink = $schoolImageLink;
                                    $noticeSentByUserAccountType = "SchoolAdmin";
                                    $noticeSentDate = new DateTime($noticeSentDate);
                                    $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                    array_push($responseListOfNotices, array(
                                        '1' => $noticeId,
                                        '2' => $noticeTitle,
                                        '3' => $noticeDescription,
                                        '4' => $noticeHasImage,
                                        '5' => $noticeImageLink,
                                        '6' => $noticeSentDate,

                                        '7' => $noticeSentBy,
                                        '8' => $noticeSentByUserAccountType,
                                        '9' => $noticeSentByUserAbb,
                                        'a' => $noticeSentByUserHasImage,
                                        'b' => $noticeSentByUserImageLink,
                                        'c' => $noticeType
                                    ));
                                }
                            }
                        }
                            break;

                        case "division": {
                            $noticeSchoolDivId = $notice->getSchoolDivIdFromNotifyId($noticeId);
                            if ($studentSchoolDivId == $noticeSchoolDivId) {
                                $sendToStudents = $notice->getSendToStudentsDivisionNoticeFromNotifyId($noticeId);
                                if ($sendToStudents > 0) {
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                    if ($schoolHasImage > 0) {
                                        $schoolImageLink = "";
                                    } else {
                                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                    }

                                    $noticeSentBy = $schoolTitle;
                                    $noticeSentByUserAbb = $schoolAbb;
                                    $noticeSentByUserHasImage = $schoolHasImage;
                                    $noticeSentByUserImageLink = $schoolImageLink;
                                    $noticeSentByUserAccountType = "SchoolAdmin";
                                    $noticeSentDate = new DateTime($noticeSentDate);
                                    $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                    array_push($responseListOfNotices, array(
                                        '1' => $noticeId,
                                        '2' => $noticeTitle,
                                        '3' => $noticeDescription,
                                        '4' => $noticeHasImage,
                                        '5' => $noticeImageLink,
                                        '6' => $noticeSentDate,

                                        '7' => $noticeSentBy,
                                        '8' => $noticeSentByUserAccountType,
                                        '9' => $noticeSentByUserAbb,
                                        'a' => $noticeSentByUserHasImage,
                                        'b' => $noticeSentByUserImageLink,
                                        'c' => $noticeType
                                    ));
                                }
                            }
                        }
                            break;

                        case "students": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;

                        case "class_teacher": {
                            if ($classTeacher->schoolDivExitsInClassTeacher($studentSchoolDivId)) {
                                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($studentSchoolDivId);
                                $noticeClassTeacherId = $notice->getClassTeacherIdFromNotifyId($noticeId);
                                if ($noticeClassTeacherId == $classTeacherId) {
                                    $sendToStudents = $notice->getSendToStudentsClassTeacherNoticeFromNotifyId($noticeId);
                                    if ($sendToStudents > 0) {
                                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                                        if ($teacherHasImage > 0) {
                                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                                        } else {
                                            $teacherImageLink = "";
                                        }

                                        $noticeSentBy = $teacherName;
                                        $noticeSentByUserAbb = $teacherAbb;
                                        $noticeSentByUserHasImage = $teacherHasImage;
                                        $noticeSentByUserImageLink = $teacherImageLink;
                                        $noticeSentByUserAccountType = "Teacher";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;

                        case "subject_teacher": {
                            $sendToStudents = $notice->getSendToStudentsSubjectTeacherNoticeFromNotifyId($noticeId);
                            if ($sendToStudents > 0) {
                                $schoolDivTeacherId = $notice->getSchoolDivTeacherIdFromNotifyId($noticeId);
                                $schoolDivId = $division->getDivisionIdFromSchoolDivTeacherId($schoolDivTeacherId);
                                if ($studentSchoolDivId == $schoolDivId) {
                                    $subjectId = $division->getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId);
                                    $subject = new subject();
                                    if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                                        $teacherId = $division->getTeacherIdFromSchoolDivTeacherId($schoolDivTeacherId);
                                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                                        if ($teacherHasImage > 0) {
                                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                                        } else {
                                            $teacherImageLink = "";
                                        }

                                        $noticeSentBy = $teacherName;
                                        $noticeSentByUserAbb = $teacherAbb;
                                        $noticeSentByUserHasImage = $teacherHasImage;
                                        $noticeSentByUserImageLink = $teacherImageLink;
                                        $noticeSentByUserAccountType = "Teacher";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
                break;

            case "guardian": {
                $student = new student();
                $guardian = new guardian();
                $classTeacher = new classTeacher();
                $teacher = new teacher();
                $division = new division();

                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $studentSchoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                $studentSchoolClassId = $student->getSchoolClassIdFromStudentId($studentId);

                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'class' or notify_type = 'division' 
                    or notify_type = 'students' or notify_type = 'individual' or notify_type = 'class_teacher'
                    or notify_type = 'subject_teacher' or notify_type = 'guardians') order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "class": {
                            $noticeSchoolClassId = $notice->getSchoolClassIdFromNotifyId($noticeId);
                            if ($studentSchoolClassId == $noticeSchoolClassId) {
                                $sendToGuardians = $notice->getSendToGuardiansClassNoticeFromNotifyId($noticeId);
                                if ($sendToGuardians > 0) {
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                    if ($schoolHasImage > 0) {
                                        $schoolImageLink = "";
                                    } else {
                                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                    }

                                    $noticeSentBy = $schoolTitle;
                                    $noticeSentByUserAbb = $schoolAbb;
                                    $noticeSentByUserHasImage = $schoolHasImage;
                                    $noticeSentByUserImageLink = $schoolImageLink;
                                    $noticeSentByUserAccountType = "SchoolAdmin";
                                    $noticeSentDate = new DateTime($noticeSentDate);
                                    $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                    array_push($responseListOfNotices, array(
                                        '1' => $noticeId,
                                        '2' => $noticeTitle,
                                        '3' => $noticeDescription,
                                        '4' => $noticeHasImage,
                                        '5' => $noticeImageLink,
                                        '6' => $noticeSentDate,

                                        '7' => $noticeSentBy,
                                        '8' => $noticeSentByUserAccountType,
                                        '9' => $noticeSentByUserAbb,
                                        'a' => $noticeSentByUserHasImage,
                                        'b' => $noticeSentByUserImageLink,
                                        'c' => $noticeType
                                    ));
                                }
                            }
                        }
                            break;

                        case "division": {
                            $noticeSchoolDivId = $notice->getSchoolDivIdFromNotifyId($noticeId);
                            if ($studentSchoolDivId == $noticeSchoolDivId) {
                                $sendToGuardians = $notice->getSendToGuardiansDivisionNoticeFromNotifyId($noticeId);
                                if ($sendToGuardians > 0) {
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                    if ($schoolHasImage > 0) {
                                        $schoolImageLink = "";
                                    } else {
                                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                    }

                                    $noticeSentBy = $schoolTitle;
                                    $noticeSentByUserAbb = $schoolAbb;
                                    $noticeSentByUserHasImage = $schoolHasImage;
                                    $noticeSentByUserImageLink = $schoolImageLink;
                                    $noticeSentByUserAccountType = "SchoolAdmin";
                                    $noticeSentDate = new DateTime($noticeSentDate);
                                    $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                    array_push($responseListOfNotices, array(
                                        '1' => $noticeId,
                                        '2' => $noticeTitle,
                                        '3' => $noticeDescription,
                                        '4' => $noticeHasImage,
                                        '5' => $noticeImageLink,
                                        '6' => $noticeSentDate,

                                        '7' => $noticeSentBy,
                                        '8' => $noticeSentByUserAccountType,
                                        '9' => $noticeSentByUserAbb,
                                        'a' => $noticeSentByUserHasImage,
                                        'b' => $noticeSentByUserImageLink,
                                        'c' => $noticeType
                                    ));
                                }
                            }
                        }
                            break;

                        case "students": {
                            $sendToGuardians = $notice->getSendToGuardiansNotifyStudentsNoticeFromNotifyId($noticeId);
                            if ($sendToGuardians > 0) {
                                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                if ($schoolHasImage > 0) {
                                    $schoolImageLink = "";
                                } else {
                                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                }

                                $noticeSentBy = $schoolTitle;
                                $noticeSentByUserAbb = $schoolAbb;
                                $noticeSentByUserHasImage = $schoolHasImage;
                                $noticeSentByUserImageLink = $schoolImageLink;
                                $noticeSentByUserAccountType = "SchoolAdmin";
                                $noticeSentDate = new DateTime($noticeSentDate);
                                $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                array_push($responseListOfNotices, array(
                                    '1' => $noticeId,
                                    '2' => $noticeTitle,
                                    '3' => $noticeDescription,
                                    '4' => $noticeHasImage,
                                    '5' => $noticeImageLink,
                                    '6' => $noticeSentDate,

                                    '7' => $noticeSentBy,
                                    '8' => $noticeSentByUserAccountType,
                                    '9' => $noticeSentByUserAbb,
                                    'a' => $noticeSentByUserHasImage,
                                    'b' => $noticeSentByUserImageLink,
                                    'c' => $noticeType
                                ));
                            }
                        }
                            break;

                        case "guardians": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;

                        case "class_teacher": {
                            if ($classTeacher->schoolDivExitsInClassTeacher($studentSchoolDivId)) {
                                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($studentSchoolDivId);
                                $noticeClassTeacherId = $notice->getClassTeacherIdFromNotifyId($noticeId);
                                if ($noticeClassTeacherId == $classTeacherId) {
                                    $sendToGuardians = $notice->getSendToGuardiansClassTeacherNoticeFromNotifyId($noticeId);
                                    if ($sendToGuardians > 0) {
                                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                                        if ($teacherHasImage > 0) {
                                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                                        } else {
                                            $teacherImageLink = "";
                                        }

                                        $noticeSentBy = $teacherName;
                                        $noticeSentByUserAbb = $teacherAbb;
                                        $noticeSentByUserHasImage = $teacherHasImage;
                                        $noticeSentByUserImageLink = $teacherImageLink;
                                        $noticeSentByUserAccountType = "Teacher";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;

                        case "subject_teacher": {
                            $sendToGuardians = $notice->getSendToGuardiansSubjectTeacherNoticeFromNotifyId($noticeId);
                            if ($sendToGuardians > 0) {
                                $schoolDivTeacherId = $notice->getSchoolDivTeacherIdFromNotifyId($noticeId);
                                $schoolDivId = $division->getDivisionIdFromSchoolDivTeacherId($schoolDivTeacherId);
                                if ($studentSchoolDivId == $schoolDivId) {
                                    $subjectId = $division->getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId);
                                    $subject = new subject();
                                    if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                                        $teacherId = $division->getTeacherIdFromSchoolDivTeacherId($schoolDivTeacherId);
                                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                                        if ($teacherHasImage > 0) {
                                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                                        } else {
                                            $teacherImageLink = "";
                                        }

                                        $noticeSentBy = $teacherName;
                                        $noticeSentByUserAbb = $teacherAbb;
                                        $noticeSentByUserHasImage = $teacherHasImage;
                                        $noticeSentByUserImageLink = $teacherImageLink;
                                        $noticeSentByUserAccountType = "Teacher";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
                break;

            case "teacher": {
                $classes = new classes();
                $division = new division();

                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'class' or notify_type = 'division' 
                    or notify_type = 'teachers' or notify_type = 'individual' or notify_type = 'employees') 
                    order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "class": {
                            $sendToTeachers = $notice->getSendToTeachersClassNoticeFromNotifyId($noticeId);
                            if ($sendToTeachers > 0) {
                                $noticeSchoolClassId = $notice->getSchoolClassIdFromNotifyId($noticeId);
                                if ($classes->checkIfTeacherHasSchoolClassId($noticeSchoolClassId, $userAccountId)) {
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                    if ($schoolHasImage > 0) {
                                        $schoolImageLink = "";
                                    } else {
                                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                    }

                                    $noticeSentBy = $schoolTitle;
                                    $noticeSentByUserAbb = $schoolAbb;
                                    $noticeSentByUserHasImage = $schoolHasImage;
                                    $noticeSentByUserImageLink = $schoolImageLink;
                                    $noticeSentByUserAccountType = "SchoolAdmin";
                                    $noticeSentDate = new DateTime($noticeSentDate);
                                    $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                    array_push($responseListOfNotices, array(
                                        '1' => $noticeId,
                                        '2' => $noticeTitle,
                                        '3' => $noticeDescription,
                                        '4' => $noticeHasImage,
                                        '5' => $noticeImageLink,
                                        '6' => $noticeSentDate,

                                        '7' => $noticeSentBy,
                                        '8' => $noticeSentByUserAccountType,
                                        '9' => $noticeSentByUserAbb,
                                        'a' => $noticeSentByUserHasImage,
                                        'b' => $noticeSentByUserImageLink,
                                        'c' => $noticeType
                                    ));
                                }
                            }
                        }
                            break;

                        case "division": {
                            $sendToTeachers = $notice->getSendToTeachersDivisionNoticeFromNotifyId($noticeId);
                            if ($sendToTeachers > 0) {
                                $noticeSchoolDivId = $notice->getSchoolDivIdFromNotifyId($noticeId);
                                if ($division->checkIfTeacherHasSchoolDivId($noticeSchoolDivId, $userAccountId)) {
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                    $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                    if ($schoolHasImage > 0) {
                                        $schoolImageLink = "";
                                    } else {
                                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                    }

                                    $noticeSentBy = $schoolTitle;
                                    $noticeSentByUserAbb = $schoolAbb;
                                    $noticeSentByUserHasImage = $schoolHasImage;
                                    $noticeSentByUserImageLink = $schoolImageLink;
                                    $noticeSentByUserAccountType = "SchoolAdmin";
                                    $noticeSentDate = new DateTime($noticeSentDate);
                                    $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                    array_push($responseListOfNotices, array(
                                        '1' => $noticeId,
                                        '2' => $noticeTitle,
                                        '3' => $noticeDescription,
                                        '4' => $noticeHasImage,
                                        '5' => $noticeImageLink,
                                        '6' => $noticeSentDate,

                                        '7' => $noticeSentBy,
                                        '8' => $noticeSentByUserAccountType,
                                        '9' => $noticeSentByUserAbb,
                                        'a' => $noticeSentByUserHasImage,
                                        'b' => $noticeSentByUserImageLink,
                                        'c' => $noticeType
                                    ));
                                }
                            }
                        }
                            break;

                        case "teachers": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "employees": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
            break;

            case "exstudent": {
                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'individual' or notify_type = 'ex_students') 
                    order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "ex_students": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
                break;

            case "staff": {
                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'staff' or notify_type = 'individual' or notify_type = 'employees') 
                    order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "staff": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "employees": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
                break;

            case "principal": {
                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'individual' or notify_type = 'employees') 
                    order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "employees": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
                break;

            case "trustee": {
                $isDeleted = 0;
                $isExpired = 0;
                $noticeSent = 1;

                $queryListOfNotices = "select notify_id,title,description,notify_has_image,notify_image_link,
                    notify_sent_date,notify_type from notify where is_deleted = $isDeleted 
                    and school_id = $schoolId and is_expired = $isExpired and notify_sent = $noticeSent 
                    and (notify_type = 'school' or notify_type = 'individual') 
                    order by notify_sent_date desc;";
                $resultListOfNotices = mysqli_query($this->con, $queryListOfNotices);
                while ($row = mysqli_fetch_array($resultListOfNotices)) {
                    $noticeId = $row['notify_id'];
                    $noticeType = $row['notify_type'];
                    $noticeTitle = $row['title'];
                    $noticeDescription = $row['description'];
                    $noticeHasImage = $row['notify_has_image'];
                    $noticeImageLink = $row['notify_image_link'];
                    $noticeSentDate = $row['notify_sent_date'];

                    switch ($noticeType) {
                        case "school": {
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                            if ($schoolHasImage > 0) {
                                $schoolImageLink = "";
                            } else {
                                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            }

                            $noticeSentBy = $schoolTitle;
                            $noticeSentByUserAbb = $schoolAbb;
                            $noticeSentByUserHasImage = $schoolHasImage;
                            $noticeSentByUserImageLink = $schoolImageLink;
                            $noticeSentByUserAccountType = "SchoolAdmin";
                            $noticeSentDate = new DateTime($noticeSentDate);
                            $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                            array_push($responseListOfNotices, array(
                                '1' => $noticeId,
                                '2' => $noticeTitle,
                                '3' => $noticeDescription,
                                '4' => $noticeHasImage,
                                '5' => $noticeImageLink,
                                '6' => $noticeSentDate,

                                '7' => $noticeSentBy,
                                '8' => $noticeSentByUserAccountType,
                                '9' => $noticeSentByUserAbb,
                                'a' => $noticeSentByUserHasImage,
                                'b' => $noticeSentByUserImageLink,
                                'c' => $noticeType
                            ));
                        }
                            break;

                        case "individual": {
                            $individualUserPrimeId = $notice->getIndividualUserPrimeIdFromNotifyId($noticeId);
                            $individualUserAccountId = $notice->getIndividualUserAccountIdFromNotifyId($noticeId);
                            $individualUserSubAccountType = $notice->getIndividualUserSubAccountTypeFromNotifyId($noticeId);
                            $individualUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($individualUserSubAccountType);

                            if ($individualUserPrimeId == $userPrimeId) {
                                if ($individualUserAccountId == $userAccountId) {
                                    if ($individualUserAccountType == $userAccountType) {
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                                        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                                        if ($schoolHasImage > 0) {
                                            $schoolImageLink = "";
                                        } else {
                                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                                        }

                                        $noticeSentBy = $schoolTitle;
                                        $noticeSentByUserAbb = $schoolAbb;
                                        $noticeSentByUserHasImage = $schoolHasImage;
                                        $noticeSentByUserImageLink = $schoolImageLink;
                                        $noticeSentByUserAccountType = "SchoolAdmin";
                                        $noticeSentDate = new DateTime($noticeSentDate);
                                        $noticeSentDate = $noticeSentDate->format("jS, D M Y");

                                        array_push($responseListOfNotices, array(
                                            '1' => $noticeId,
                                            '2' => $noticeTitle,
                                            '3' => $noticeDescription,
                                            '4' => $noticeHasImage,
                                            '5' => $noticeImageLink,
                                            '6' => $noticeSentDate,

                                            '7' => $noticeSentBy,
                                            '8' => $noticeSentByUserAccountType,
                                            '9' => $noticeSentByUserAbb,
                                            'a' => $noticeSentByUserHasImage,
                                            'b' => $noticeSentByUserImageLink,
                                            'c' => $noticeType
                                        ));
                                    }
                                }
                            }
                        }
                            break;
                    }
                }
            }
                break;
        }

        return $responseListOfNotices;
    }

    public function getNumberOfNoticesSentTodayFromSchoolId($schoolId)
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
            $queryListOfNoticesSent = "select notify_id from notify where school_id = $schoolId and 
            is_deleted = 0 and notify_sent_date >= '$todayDate' and notify_sent_date < '$tomorrowDate' and notify_sent = 1;";
            $resultListOfNoticesSent = mysqli_query($this->con, $queryListOfNoticesSent);
            while ($row = mysqli_fetch_array($resultListOfNoticesSent)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfNoticesSentTotalFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfNoticesSentTotal = "select notify_id from notify where school_id = $schoolId and 
            is_deleted = 0 and notify_sent = 1;";
            $resultListOfNoticesSentTotal = mysqli_query($this->con, $queryListOfNoticesSentTotal);
            while ($row = mysqli_fetch_array($resultListOfNoticesSentTotal)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}

