<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class notifications
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'settings.php';
        require_once 'user.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'teacher.php';
        require_once 'staff.php';
        require_once 'principal.php';
        require_once 'exStudent.php';
        require_once 'schoolAdmin.php';
        require_once 'trustee.php';
        require_once 'main.php';
        require_once 'subscription.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function sendFirebaseNotificationTest($tokens, $message)
    {
        $url = 'https://fcm.googleapis.com/fcm/send';
        $fields = array(
            'to' => $tokens,
            'data' => $message
        );

        $payLoad = json_encode($fields);

        $fcmEnabled = getenv('AYA_FCM_ENABLED');
        $serverKey = getenv('AYA_FCM_SERVER_KEY') ?: '';
        if ($fcmEnabled !== 'true' || $serverKey === '') {
            return false;
        }
        $headers = array(
            'Authorization:key=' . $serverKey,
            'Content-Type: application/json'
        );
        $ch = curl_init();
        curl_setopt($ch, CURLOPT_URL, $url);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, 2);
        curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, true);
        curl_setopt($ch, CURLOPT_IPRESOLVE, CURL_IPRESOLVE_V4);
        curl_setopt($ch, CURLOPT_POSTFIELDS, $payLoad);
        $result = curl_exec($ch);
        if ($result === FALSE) {
            error_log('FCM curl failed: ' . curl_error($ch));
            curl_close($ch);
            return false;
        }
        curl_close($ch);
        return $result;
    }

    public function sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                                     $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                                     $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                                     $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                                     $notificationChannelId, $groupTag, $isDismissible, $dateExpiry)
    {
        /* Legend example
            $groupTag = achievement
            $typeId = "new_achievement_awarded";
        */

        $user = new user();
        $notifications = new notifications();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        
        if (is_bool($isPrime)) {
            /*Do nothing*/
        } else {
            if ($isPrime > 0) {
                $isPrime = true;
                $badgeNumber = $notifications->getUnreadNotificationsNumberFromUserAccountIdAndUserAccountType($userAccountId,$userAccountType);
            } else {
                $isPrime = false;
            }
        }

        $byPassHandBrake = false;

        try {
            $stmt = $this->con->prepare("INSERT INTO notifications_primary (date_created) VALUES (?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("s", $dateCreated);
            if ($stmt->execute()) {
                $notificationPrimaryId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($sendSms) {
                    $this->sendSmsNotification($notificationPrimaryId, $schoolId, $isPrime,
                        $userId, $userPrimeId, $userAccountId, $userSubAccountType, $smsText,
                        $byPassHandBrake);
                }

                
                $settings = new settings();
                $tokens = $user->getNotificationTokenFromUserId($userId);
                $isUserOnline = $user->getUserOnlineFromUserId($userId);
               
                if ($isPrime) {
                    switch ($userAccountType) {
                        case "student": {
                            $student = new student();
                            $studentAppActivate = $student->getStudentAppActivateFromStudentId($userAccountId);
                            if ($studentAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_students (notifications_primary_id,student_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) 
                                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "guardian": {
                            $guardian = new guardian();
                            $guardianAppActivate = $guardian->getGuardianAppActivateFromGuardianId($userAccountId);
                            if ($guardianAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_guardians (notifications_primary_id,guardian_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "teacher": {
                            $teacher = new teacher();
                            $teacherAppActivate = $teacher->getTeacherActivateAppFromTeacherId($userAccountId);
                            if ($teacherAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_teachers (notifications_primary_id,teacher_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "staff": {
                            $staff = new staff();
                            $staffAppActivate = $staff->getStaffActivateAppFromStaffId($userAccountId);
                            if ($staffAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_staff (notifications_primary_id,staff_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "principal": {
                            $principal = new principal();
                            $principalAppActivate = $principal->getPrincipalActivateAppFromPrincipalId($userAccountId);
                            if ($principalAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_principals (notifications_primary_id,principal_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "exstudent": {
                            $exStudent = new exStudent();
                            $exStudentAppActivate = $exStudent->getExStudentActivateAppFromExStudentId($userAccountId);
                            if ($exStudentAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_ex_students (notifications_primary_id,ex_student_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "schooladmin": {
                            $schoolAdmin = new schoolAdmin();
                            $schoolAdminAppActivate = $schoolAdmin->getSchoolAdminActivateAppFromSchoolAdminId($userAccountId);
                            if ($schoolAdminAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_school_admin (notifications_primary_id,school_admin_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "trustee": {
                            $trustee = new trustee();
                            $trusteeAppActivate = $trustee->getTrusteeActivateAppFromTrusteeId($userAccountId);
                            if ($trusteeAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_trustees (notifications_primary_id,trustee_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "main": {
                            $stmt = $this->con->prepare("INSERT INTO notifications_main (notifications_primary_id,main_id,title,
                            description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                            has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                            $intent1 = "";
                            $intent2 = "";
                            $intent3 = "";
                            $intent4 = "";
                            $isDismissed = 0;
                            $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                            if ($stmt->execute()) {
                                $stmt->close();
                            } else {
                                $stmt->close();
                            }

                            if ($isUserOnline > 0) {
                                $userActivityTag = $user->getActivityTagFromUserId($userId);
                                if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                    /* Don't send FCM notification */
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            } else {
                                if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                    $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                        $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                        $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                        $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                }
                            }
                        }
                            break;
                    }
                } else {
                    $stmt = $this->con->prepare("INSERT INTO notifications_guests (notifications_primary_id,user_id,title,
                            description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                            has_image,icon_text,icon_image,date_created,date_modified,date_expiry) 
                            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                    $intent1 = "";
                    $intent2 = "";
                    $intent3 = "";
                    $intent4 = "";
                    $isDismissed = 0;
                    $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userId, $contentTitle,
                        $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                        $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                    if ($stmt->execute()) {
                        $stmt->close();
                    } else {
                        $stmt->close();
                    }

                    if ($isUserOnline > 0) {
                        $userActivityTag = $user->getActivityTagFromUserId($userId);
                        if (strcasecmp($userActivityTag, $activityTag) == 0) {
                            /* Don't send FCM notification */
                        } else {
                            if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userId, "guest") > 0) {
                                $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                    $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                    $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                            }
                        }
                    } else {
                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userId, "guest") > 0) {
                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                        }
                    }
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

    public function sendNotificationByPassHandBreak($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                                     $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                                     $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                                     $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                                     $notificationChannelId, $groupTag, $isDismissible, $dateExpiry)
    {
        /* Legend example
            $groupTag = achievement
            $typeId = "new_achievement_awarded";
        */
        if (is_bool($isPrime)) {
            /*Do nothing*/
        } else {
            if ($isPrime > 0) {
                $isPrime = true;
            } else {
                $isPrime = false;
            }
        }

        $byPassHandBrake = true;

        try {
            $stmt = $this->con->prepare("INSERT INTO notifications_primary (date_created) VALUES (?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("s", $dateCreated);
            if ($stmt->execute()) {
                $notificationPrimaryId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($sendSms) {
                    $this->sendSmsNotification($notificationPrimaryId, $schoolId, $isPrime,
                        $userId, $userPrimeId, $userAccountId, $userSubAccountType, $smsText,$byPassHandBrake);
                }

                $user = new user();
                $settings = new settings();
                $tokens = $user->getNotificationTokenFromUserId($userId);
                $isUserOnline = $user->getUserOnlineFromUserId($userId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                if ($isPrime) {
                    switch ($userAccountType) {
                        case "student": {
                            $student = new student();
                            $studentAppActivate = $student->getStudentAppActivateFromStudentId($userAccountId);
                            if ($studentAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_students (notifications_primary_id,student_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) 
                                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "guardian": {
                            $guardian = new guardian();
                            $guardianAppActivate = $guardian->getGuardianAppActivateFromGuardianId($userAccountId);
                            if ($guardianAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_guardians (notifications_primary_id,guardian_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "teacher": {
                            $teacher = new teacher();
                            $teacherAppActivate = $teacher->getTeacherActivateAppFromTeacherId($userAccountId);
                            if ($teacherAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_teachers (notifications_primary_id,teacher_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "staff": {
                            $staff = new staff();
                            $staffAppActivate = $staff->getStaffActivateAppFromStaffId($userAccountId);
                            if ($staffAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_staff (notifications_primary_id,staff_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "principal": {
                            $principal = new principal();
                            $principalAppActivate = $principal->getPrincipalActivateAppFromPrincipalId($userAccountId);
                            if ($principalAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_principals (notifications_primary_id,principal_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "exstudent": {
                            $exStudent = new exStudent();
                            $exStudentAppActivate = $exStudent->getExStudentActivateAppFromExStudentId($userAccountId);
                            if ($exStudentAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_ex_students (notifications_primary_id,ex_student_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "schooladmin": {
                            $schoolAdmin = new schoolAdmin();
                            $schoolAdminAppActivate = $schoolAdmin->getSchoolAdminActivateAppFromSchoolAdminId($userAccountId);
                            if ($schoolAdminAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_school_admin (notifications_primary_id,school_admin_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "trustee": {
                            $trustee = new trustee();
                            $trusteeAppActivate = $trustee->getTrusteeActivateAppFromTrusteeId($userAccountId);
                            if ($trusteeAppActivate > 0) {

                                $stmt = $this->con->prepare("INSERT INTO notifications_trustees (notifications_primary_id,trustee_id,title,
                                description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                                has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                $intent1 = "";
                                $intent2 = "";
                                $intent3 = "";
                                $intent4 = "";
                                $isDismissed = 0;
                                $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                    $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                    $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                                if ($stmt->execute()) {
                                    $stmt->close();
                                } else {
                                    $stmt->close();
                                }

                                if ($isUserOnline > 0) {
                                    $userActivityTag = $user->getActivityTagFromUserId($userId);
                                    if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                        /* Don't send FCM notification */
                                    } else {
                                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                        }
                                    }
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            }
                        }
                            break;

                        case "main": {
                            $stmt = $this->con->prepare("INSERT INTO notifications_main (notifications_primary_id,main_id,title,
                            description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                            has_image,icon_text,icon_image,date_created,date_modified,date_expiry) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                            $intent1 = "";
                            $intent2 = "";
                            $intent3 = "";
                            $intent4 = "";
                            $isDismissed = 0;
                            $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userAccountId, $contentTitle,
                                $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                                $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                            if ($stmt->execute()) {
                                $stmt->close();
                            } else {
                                $stmt->close();
                            }

                            if ($isUserOnline > 0) {
                                $userActivityTag = $user->getActivityTagFromUserId($userId);
                                if (strcasecmp($userActivityTag, $activityTag) == 0) {
                                    /* Don't send FCM notification */
                                } else {
                                    if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                        $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                            $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                            $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                            $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                    }
                                }
                            } else {
                                if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userAccountId, $userSubAccountType) > 0) {
                                    $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                        $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                        $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                        $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                                }
                            }
                        }
                            break;
                    }
                } else {
                    $stmt = $this->con->prepare("INSERT INTO notifications_guests (notifications_primary_id,user_id,title,
                            description,type_id,type,intent_1,intent_2,intent_3,intent_4,is_dismissible,is_dismissed,
                            has_image,icon_text,icon_image,date_created,date_modified,date_expiry) 
                            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                    $intent1 = "";
                    $intent2 = "";
                    $intent3 = "";
                    $intent4 = "";
                    $isDismissed = 0;
                    $stmt->bind_param("iissssssssiiisssss", $notificationPrimaryId, $userId, $contentTitle,
                        $contentText, $typeId, $groupTag, $intent1, $intent2, $intent3, $intent4, $isDismissible, $isDismissed,
                        $hasLargeIcon, $largeIconAbb, $largeIconImageLink, $dateCreated, $dateCreated, $dateExpiry);
                    if ($stmt->execute()) {
                        $stmt->close();
                    } else {
                        $stmt->close();
                    }

                    if ($isUserOnline > 0) {
                        $userActivityTag = $user->getActivityTagFromUserId($userId);
                        if (strcasecmp($userActivityTag, $activityTag) == 0) {
                            /* Don't send FCM notification */
                        } else {
                            if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userId, "guest") > 0) {
                                $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                    $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                    $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                            }
                        }
                    } else {
                        if ($settings->getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId, $userId, "guest") > 0) {
                            $this->sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                $schoolTitle, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                $notificationChannelId, $notificationPrimaryId, $lines, $groupTag,$byPassHandBrake);
                        }
                    }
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

    public function sendSmsNotification($notificationPrimaryId, $schoolId, $isPrime,
                                        $userId, $userPrimeId, $userAccountId, $userSubAccountType, $smsText,
                                        $byPassHandBrake)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if (is_bool($isPrime)) {
            /*Do nothing*/
        } else {
            if ($isPrime > 0) {
                $isPrime = true;
            } else {
                $isPrime = false;
            }
        }

        if ($isPrime) {
            switch ($userAccountType) {
                case "student": {
                    $student = new student();
                    $studentReceiveSmsNotification = $student->getStudentReceiveSmsNotificationFromStudentId($userAccountId);
                    if ($studentReceiveSmsNotification > 0) {
                        $phoneNumber = $student->getStudentPhoneNumberFromStudentId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "guardian": {
                    $guardian = new guardian();
                    $guardianReceiveSmsNotification = $guardian->getGuardianReceiveSmsNotificationFromGuardianId($userAccountId);
                    if ($guardianReceiveSmsNotification > 0) {
                        $phoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "teacher": {
                    $teacher = new teacher();
                    $teacherReceiveSmsNotification = $teacher->getTeacherReceiveSmsNotificationFromTeacherId($userAccountId);
                    if ($teacherReceiveSmsNotification > 0) {
                        $phoneNumber = $teacher->getTeacherPhoneNumberFromTeacherId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "staff": {
                    $staff = new staff();
                    $staffReceiveSmsNotification = $staff->getStaffReceiveSmsNotificationFromStaffId($userAccountId);
                    if ($staffReceiveSmsNotification > 0) {
                        $phoneNumber = $staff->getStaffPhoneNumberFromStaffId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "principal": {
                    $principal = new principal();
                    $principalReceiveSmsNotification = $principal->getPrincipalReceiveSmsNotificationFromPrincipalId($userAccountId);
                    if ($principalReceiveSmsNotification > 0) {
                        $phoneNumber = $principal->getPrincipalPhoneNumberFromPrincipalId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "exstudent": {
                    $exStudent = new exStudent();
                    $exStudentReceiveSmsNotification = $exStudent->getExStudentReceiveSmsNotificationFromExStudentId($userAccountId);
                    if ($exStudentReceiveSmsNotification > 0) {
                        $phoneNumber = $exStudent->getExStudentPhoneNumberFromExStudentId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "schooladmin": {
                    $schoolAdmin = new schoolAdmin();
                    $schoolAdminReceiveSmsNotification = $schoolAdmin->getSchoolAdminReceiveSmsNotificationFromSchoolAdminId($userAccountId);
                    if ($schoolAdminReceiveSmsNotification > 0) {
                        $phoneNumber = $schoolAdmin->getSchoolAdminPhoneNumberFromSchoolAdminId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "trustee": {
                    $trustee = new trustee();
                    $trusteeReceiveSmsNotification = $trustee->getTrusteeReceiveSmsNotificationFromTrusteeId($userAccountId);
                    if ($trusteeReceiveSmsNotification > 0) {
                        $phoneNumber = $trustee->getTrusteePhoneNumberFromTrusteeId($userAccountId);
                        $this->smsSend($smsText, $phoneNumber, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake);
                    }
                }
                    break;

                case "main": {
                    $main = new main();
                    $phoneNumber = $main->getMainPhoneNumberFromMainId($userAccountId);
                    $this->smsSend($smsText, $phoneNumber, $isPrime,
                        $userId, $schoolId, $userPrimeId,
                        $userAccountId, $userSubAccountType,
                        $notificationPrimaryId,$byPassHandBrake);
                }
                    break;
            }
        } else {
            $phoneNumber = $user->getPhoneFromUserId($userId);
            $this->smsSend($smsText, $phoneNumber, $isPrime,
                $userId, $schoolId, $userPrimeId,
                $userAccountId, $userSubAccountType,
                $notificationPrimaryId,$byPassHandBrake);
        }
    }

    public function sendFirebaseNotification($notificationPrimaryId, $tokens, $contentTitle, $contentText, $launchActivity,
                                             $schoolName, $schoolId, $userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType,
                                             $notificationType, $badgeNumber, $bigText, $imageLink, $hasLargeIcon, $largeIconImageLink,
                                             $notificationChannelId, $notificationId, $lines, $groupTag,$byPassHandBrake)
    {
        if($tokens == null){
            return false;
        } else if (strcasecmp($tokens, '') == 0) {
            return false;
        }else{
            $message = array();
            if (is_bool($isPrime)) {
                /*Do nothing*/
            } else {
                if ($isPrime > 0) {
                    $isPrime = true;
                } else {
                    $isPrime = false;
                }
            }

            if($byPassHandBrake){
                $notificationHandBreak = 0;
            }else{
                if($isPrime){
                    $subscription = new subscription();
                    $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                    $notificationHandBreak = $subscription->getNotificationHandBreakFromSubscriptionClientId($subscriptionClientId);
                }else{
                    $notificationHandBreak = 0;
                }
            }


            if($notificationHandBreak > 0){
                return false;
            }else{
                $message['message'] = $contentText; // summary_text , content_text
                $message['title'] = $contentTitle;
                $message['launch_activity'] = $launchActivity;
                $message['user_sub_account_type'] = $userSubAccountType;
                $message['school_name'] = $schoolName;
                $message['user_id'] = $userId;
                $message['school_id'] = $schoolId;
                $message['user_prime_id'] = $userPrimeId;
                $message['user_account_id'] = $userAccountId;
                $message['is_prime'] = $isPrime;
                $message['notification_type'] = $notificationType; // 0 normal .. 1 image .. 2 big text .. 3 InboxStyle
                $message['badge_number'] = $badgeNumber;
                $message['big_text'] = $bigText;
                $message['image_link'] = $imageLink;
                $message['has_large_icon'] = $hasLargeIcon;
                $message['large_icon_image_link'] = $largeIconImageLink;
                $message['notification_channel_id'] = $notificationChannelId; // critical major important moderate low casual social
                $message['notification_id'] = $notificationId; // update individual notifications also creates new notifications
                $message['lines'] = $lines;
                $message['group_tag'] = $groupTag;

                $url = 'https://fcm.googleapis.com/fcm/send';
                $fields = array(
                    'to' => $tokens,
                    'data' => $message
                );

                $payLoad = json_encode($fields);

                $fcmEnabled = getenv('AYA_FCM_ENABLED');
                $serverKey = getenv('AYA_FCM_SERVER_KEY') ?: '';
                if ($fcmEnabled !== 'true' || $serverKey === '') {
                    return false;
                }
                $headers = array(
                    'Authorization:key=' . $serverKey,
                    'Content-Type: application/json'
                );
                $ch = curl_init();
                curl_setopt($ch, CURLOPT_URL, $url);
                curl_setopt($ch, CURLOPT_POST, true);
                curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
                curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
                curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, 2);
                curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, true);
                curl_setopt($ch, CURLOPT_IPRESOLVE, CURL_IPRESOLVE_V4);
                curl_setopt($ch, CURLOPT_POSTFIELDS, $payLoad);
                $result = curl_exec($ch);
                if ($result === FALSE) {
                    error_log('FCM curl failed: ' . curl_error($ch));
                    curl_close($ch);
                    return false;
                }
                curl_close($ch);

                if (is_bool($result)) {
                    return $result;
                } else {
                    $jsonResult = json_decode($result, true);
                    $success = $jsonResult['success'];
                    $subscription = new subscription();
                    if ($success > 0) {
                        if ($isPrime) {
                            $subscription->addToNotificationCounter($userId, $contentTitle . " - " . $contentText, 1,
                                1, $notificationPrimaryId);
                            $subscription->addToSubscriptionFirebaseNotificationCounter($notificationPrimaryId, $schoolId, $userPrimeId,
                                $userAccountId, $userSubAccountType, $contentTitle);
                        } else {
                            $subscription->addToNotificationCounter($userId, $contentTitle . " - " . $contentText, 0,
                                1, $notificationPrimaryId);
                        }
                        return true;
                    } else {
                        if ($isPrime) {
                            $subscription->addToNotificationCounter($userId, $contentTitle . " - " . $contentText, 1,
                                0, $notificationPrimaryId);
                        } else {
                            $subscription->addToNotificationCounter($userId, $contentTitle . " - " . $contentText, 0,
                                0, $notificationPrimaryId);
                        }
                        return false;
                    }
                }
            }
        }
    }

    public function smsSend($message, $numbers, $isPrime,
                            $userId, $schoolId, $userPrimeId,
                            $userAccountId, $userSubAccountType,
                            $notificationPrimaryId,$byPassHandBrake)
    {
        if($numbers == null){
            return false;
        } else if (strcasecmp($numbers, '') == 0) {
            return false;
        }else if (strcasecmp($numbers, '0000000000') == 0) {
            return false;
        }else{
            if (is_bool($isPrime)) {
                /*Do nothing*/
            } else {
                if ($isPrime > 0) {
                    $isPrime = true;
                } else {
                    $isPrime = false;
                }
            }

            $subscription = new subscription();

            if($byPassHandBrake){
                $notificationHandBreak = 0;
            }else{
                if($isPrime){
                    $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                    $notificationHandBreak = $subscription->getNotificationHandBreakFromSubscriptionClientId($subscriptionClientId);
                }else{
                    $notificationHandBreak = 0;
                }
            }

            if($notificationHandBreak > 0){
                return false;
            }else {
                $notification = new notifications();
                $lastSmsText = $notification->getLastSentSmsTextFromUserIdAndIsPrime($userId,$isPrime);

                if (strcasecmp($lastSmsText, $message) == 0) {
                    $sendMessage = false;
                }else{
                    $subscription->addToSmsCounter($userId, $message, 1,
                        1, $notificationPrimaryId);
                    $subscription->addToSubscriptionSmsCounter($notificationPrimaryId, $schoolId,
                        $userPrimeId, $userAccountId, $userSubAccountType, $message);

                    $sendMessage = true;
                }

                if($sendMessage){
                    $smsEnabled = getenv('AYA_SMS_ENABLED');
                    $username = getenv('AYA_TEXTLOCAL_USERNAME') ?: '';
                    $hash = getenv('AYA_TEXTLOCAL_HASH') ?: '';
                    if ($smsEnabled !== 'true' || $username === '' || $hash === '') {
                        return false;
                    }

                    // Data for text message.
                    $sender = "TXTLCL";
                    $message = urlencode($message);
                    $data = "username=" . urlencode($username) . "&hash=" . urlencode($hash) . "&message=" . $message . "&sender=" . $sender . "&numbers=" . urlencode((string) $numbers);
                    $ch = curl_init('https://api.textlocal.in/send/?');
                    curl_setopt($ch, CURLOPT_POST, true);
                    curl_setopt($ch, CURLOPT_POSTFIELDS, $data);
                    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
                    curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, 2);
                    curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, true);
                    $result = curl_exec($ch); // This is the result from the API
                    curl_close($ch);
                    if (is_bool($result)) {
                        return $result;
                    } else {
                        $jsonResult = json_decode($result, true);
                        $status = $jsonResult['status'];
                        $subscription = new subscription();
                        if (!strcasecmp($status, 'success') == 0) {
                            if ($isPrime) {
                                $subscription->addToSmsCounter($userId, $message, 1,
                                    1, $notificationPrimaryId);
                                $subscription->addToSubscriptionSmsCounter($notificationPrimaryId, $schoolId,
                                    $userPrimeId, $userAccountId, $userSubAccountType, $message);
                            } else {
                                $subscription->addToSmsCounter($userId, $message, 0,
                                    1, $notificationPrimaryId);
                            }
                            return true;
                        } else {
                            if ($isPrime) {
                                $subscription->addToNotificationCounter($userId, $message, 1,
                                    0, $notificationPrimaryId);
                            } else {
                                $subscription->addToNotificationCounter($userId, $message, 0,
                                    0, $notificationPrimaryId);
                            }
                            return false;
                        }
                    }
                }else{
                    return false;
                }
            }
        }
    }

    public function sendNotificationToPrimeId($primeId, $message)
    {
        require_once(dirname(__FILE__) . "/../tools/user.php");
        $user = new user();

        $tokens[] = $user->getNotificationTokenFromUserId($user->getUserIdFromPrimeId($primeId));

        $url = 'https://fcm.googleapis.com/fcm/send';
        $fields = array(
            'registration_ids' => $tokens,
            'data' => $message,
            "time_to_live" => 30,
            "delay_while_idle" => true,
            "icon" => "myicon",
            "sound" => "mySound"
        );
        $fcmEnabled = getenv('AYA_FCM_ENABLED');
        $fcmKey = getenv('AYA_FCM_SERVER_KEY') ?: '';
        if ($fcmEnabled !== 'true' || $fcmKey === '') {
            return false;
        }
        $headers = array(
            'Authorization:key=' . $fcmKey,
            'Content-Type: application/json'
        );
        $ch = curl_init();
        curl_setopt($ch, CURLOPT_URL, $url);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, 2);
        curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($fields));
        $result = curl_exec($ch);
        if ($result === FALSE) {
            error_log('FCM curl failed: ' . curl_error($ch));
            curl_close($ch);
            return false;
        }
        curl_close($ch);
        return $result;
    }

    public function listOfStudentNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_students 
            where is_dismissed = $isDismissed and student_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']// notification_date_created
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_students where is_dismissed = $isDismissed 
            and student_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_teachers where is_dismissed = $isDismissed and teacher_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']// notification_date_created
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_teachers where is_dismissed = $isDismissed 
            and teacher_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_guardians where is_dismissed = $isDismissed 
            and guardian_id = $userAccountId order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']// notification_date_created
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_guardians where is_dismissed = $isDismissed 
            and guardian_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStaffNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_staff where is_dismissed = $isDismissed and staff_id = $userAccountId 
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']// notification_date_created
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_staff where is_dismissed = $isDismissed 
            and staff_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_ex_students where is_dismissed = $isDismissed and ex_student_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']//
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_ex_students where is_dismissed = $isDismissed 
            and ex_student_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestNotifications($userId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_guests where is_dismissed = $isDismissed 
            and user_id = $userId order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']//
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_guests where is_dismissed = $isDismissed 
            and user_id = $userId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPrincipalNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_principals where is_dismissed = $isDismissed and principal_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']//
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_principals where is_dismissed = $isDismissed 
            and principal_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolAdminNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_school_admin where is_dismissed = $isDismissed and school_admin_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']//
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_school_admin where is_dismissed = $isDismissed 
            and school_admin_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_main where is_dismissed = $isDismissed and main_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']//notification_date_created
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_main where is_dismissed = $isDismissed 
            and main_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTrusteeNotifications($userAccountId, $isDeleted)
    {
        try {
            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_trustees where is_dismissed = $isDeleted and trustee_id = $userAccountId
            order by date_created desc;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                array_push($responseListOfNotifications, array(
                    '1' => (int) $row['notification_id'],// notification_id
                    '2' => (string) $row['type'],// notification_type
                    '3' => (string) $row['title'],// notification_title
                    '4' => (string) $row['description'],// notification_description
                    '5' => (string) $row['intent_1'],// notification_intent_1
                    '6' => (string) $row['intent_2'],// notification_intent_2
                    '7' => (string) $row['intent_3'],// notification_intent_3
                    '8' => (string) $row['intent_4'],// notification_intent_4
                    '9' => (int) $row['is_dismissible'],// notification_is_dismissible
                    '10' => (int) $row['has_image'],// notification_has_image
                    '11' => (string) $row['icon_image'],// notification_icon_image
                    '12' => (string) $row['icon_text'],// notification_icon_text
                    '13' => (string) $row['date_created']//notification_date_created
                ));
            }

            $queryListOfNotificationHeaders = "select distinct type from notifications_trustees where is_dismissed = $isDeleted 
            and trustee_id = $userAccountId order by type;";
            $resultListOfNotificationHeaders = mysqli_query($this->con, $queryListOfNotificationHeaders);
            $responseListOfNotificationHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfNotificationHeaders)) {
                array_push($responseListOfNotificationHeaders, array(
                    '1' => (string) $row['type']
                ));
            }

            if (isset($responseListOfNotifications) &&
                isset($responseListOfNotificationHeaders)
            ) {
                $json = array('notifications' => $responseListOfNotifications,
                    'headers' => $responseListOfNotificationHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteStudentNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_students SET  is_dismissed = ?, date_modified = ?
            WHERE notifications_students.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteTeacherNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_teachers SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_teachers.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteGuardianNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_guardians SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_guardians.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteStaffNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_staff SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_staff.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteExStudentNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_ex_students SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_ex_students.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteGuestNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_guests SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_guests.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deletePrincipalNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_principals SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_principals.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteSchoolAdminNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_school_admin SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_school_admin.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteMainNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_main SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_main.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function deleteTrusteeNotification($notificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE notifications_trustees SET  is_dismissed = ?, date_modified = ? 
            WHERE notifications_trustees.notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $isDismissed = 1;
            $stmt->bind_param("isi", $isDismissed, $dateModified, $notificationId);
            //Executing the statement
            if ($stmt->execute()) {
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

    public function listOfDeletedStudentNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select  notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_students where is_dismissed = $isDismissed and student_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedTeacherNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_teachers where is_dismissed = $isDismissed 
            and teacher_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedGuardianNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_guardians where is_dismissed = $isDismissed and guardian_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedStaffNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_staff where is_dismissed = $isDismissed and staff_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedExStudentNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_ex_students where is_dismissed = $isDismissed and ex_student_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedGuestNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_guests where is_dismissed = $isDismissed and user_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedPrincipalNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_principals where is_dismissed = $isDismissed and principal_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedSchoolAdminNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_school_admin where is_dismissed = $isDismissed and school_admin_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDeletedMainNotifications($userAccountId)
    {
        try {
            $isDismissed = 1;

            $queryListOfNotifications = "select notification_id, type, title, description, intent_1,
            intent_2, intent_3, intent_4, is_dismissible, has_image, icon_image, 
            icon_text, date_created from notifications_main where is_dismissed = $isDismissed and main_id = $userAccountId;";

            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);

            $responseListOfNotifications = array();

            while ($row = mysqli_fetch_array($resultListOfNotifications)) {

                array_push($responseListOfNotifications, array(
                    '1' => $row['notification_id'],// notification_id
                    '2' => $row['type'],// notification_type
                    '3' => $row['title'],// notification_title
                    '4' => $row['description'],// notification_description
                    '5' => $row['intent_1'],// notification_intent_1
                    '6' => $row['intent_2'],// notification_intent_2
                    '7' => $row['intent_3'],// notification_intent_3
                    '8' => $row['intent_4'],// notification_intent_4
                    '9' => $row['is_dismissible'],// notification_is_dismissible
                    '10' => $row['has_image'],// notification_has_image
                    '11' => $row['icon_image'],// notification_icon_image
                    '12' => $row['icon_text'],// notification_icon_text
                    '13' => $row['date_created']// notification_date_created
                ));
            }

            if (isset($responseListOfNotifications)) {
                return $responseListOfNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleStudentNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_students 
            where is_dismissed = $isDismissed and student_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteStudentNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleTeacherNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_teachers 
            where is_dismissed = $isDismissed and teacher_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteTeacherNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleGuardianNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_guardians 
            where is_dismissed = $isDismissed and guardian_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteGuardianNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleStaffNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_staff 
            where is_dismissed = $isDismissed and staff_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteStaffNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleExStudentNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_ex_students 
            where is_dismissed = $isDismissed and ex_student_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteExStudentNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleGuestNotifications($userId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_guests 
            where is_dismissed = $isDismissed and user_id = $userId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteGuestNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissiblePrincipalNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_principals 
            where is_dismissed = $isDismissed and principal_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deletePrincipalNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleSchoolAdminNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_school_admin 
            where is_dismissed = $isDismissed and school_admin_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteSchoolAdminNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleMainNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_main 
            where is_dismissed = $isDismissed and main_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteMainNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteAllDismissibleTrusteeNotifications($userAccountId)
    {
        try {
            $isDismissed = 0;
            $isDismissible = 1;
            $queryListOfNotifications = "select notification_id from notifications_trustees 
            where is_dismissed = $isDismissed and trustee_id = $userAccountId
            and is_dismissible = $isDismissible;";
            $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
            while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                $notificationId = $row['notification_id'];
                $this->deleteTrusteeNotification($notificationId);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastSentSmsTextFromUserIdAndIsPrime($userId, $isPrime)
    {
        try {
            if(is_bool($isPrime)){
                if($isPrime){
                    $isPrime = 1;
                }else{
                    $isPrime = 0;
                }
            }

            $smsText = "";
            $queryListOfSmsNotifications = "select sms_text from sms_counter 
            where is_prime = $isPrime and user_id = $userId and sent = 1
            order by date_created desc limit 1;";
            $resultListOfSmsNotifications = mysqli_query($this->con, $queryListOfSmsNotifications);
            while ($row = mysqli_fetch_array($resultListOfSmsNotifications)) {
                $smsText = $row['sms_text'];
            }

            return $smsText;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUnreadNotificationsNumberFromUserAccountIdAndUserAccountType($userAccountId, $userAccountType)
    {
        $numberOfUnReadNotifications = 0;
        switch (strtolower($userAccountType)) {
            case "student": {
                $queryListOfNotifications = "select notification_id from notifications_students 
                where student_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }return $numberOfUnReadNotifications;

            case "teacher": {
                $queryListOfNotifications = "select notification_id from notifications_teachers
                where teacher_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "staff": {
                $queryListOfNotifications = "select notification_id from notifications_staff
                where staff_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "guardian": {
                $queryListOfNotifications = "select notification_id from notifications_guardians
                where guardian_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "principal": {
                $queryListOfNotifications = "select notification_id from notifications_principals
                where principal_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "exstudent": {
                $queryListOfNotifications = "select notification_id from notifications_ex_students
                where ex_student_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "guest": {
            }
                return $numberOfUnReadNotifications;

            case "schooladmin": {
                $queryListOfNotifications = "select notification_id from notifications_school_admin
                where school_admin_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "trustee": {
                $queryListOfNotifications = "select notification_id from notifications_trustees
                where trustee_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            case "main": {
                $queryListOfNotifications = "select notification_id from notifications_main
                where main_id = $userAccountId and is_dismissed = 0 and is_dismissible = 1
                order by date_created desc;";
                $resultListOfNotifications = mysqli_query($this->con, $queryListOfNotifications);
                while ($row = mysqli_fetch_array($resultListOfNotifications)) {
                    $numberOfUnReadNotifications++;
                }
            }
                return $numberOfUnReadNotifications;

            default: {
            }
                return $numberOfUnReadNotifications;
        }
    }
}

