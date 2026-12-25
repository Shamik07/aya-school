<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class principal
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'school.php';
        require_once 'user.php';
        require_once 'chat.php';
        require_once 'contacts.php';
        require_once 'school.php';
        require_once 'employees.php';
        require_once 'medicalEmergency.php';
        require_once 'subscription.php';
        require_once 'holiday.php';
        require_once 'notifications.php';
        require_once 'settings.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createPrincipalEmployeeMedicalInformation($schoolId, $principalUserSubAccountType, $principalHasImage, $principalImageLink, $principalAbb,
                                                              $principalFirstName, $principalMiddleName, $principalLastName,
                                                              $principalEmailAddress, $principalPhoneNumber, $principalLocalAddress,
                                                              $principalReceiveSmsNotification, $principalActivateApp, $isPublic,
                                                              $principalJobTitle, $principalQualification, $principalBio, $principalSince,
                                                              $principalTitle, $principalMessage, $principalDescription,
                                                              $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                                              $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                                              $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                                              $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                                              $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                                              $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        $user = new user();
        /* Check user exists from email */
        if ($user->userExistFromEmailId($principalEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($principalEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $principalUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($principalUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $principalUserPrimeId);
                    $isPrincipal = 0;
                } else {
                    $isPrincipal = $user->getNonDeletedIsPrincipalFromUserPrimeId($principalUserPrimeId);
                }

                if ($isPrincipal > 0) {
                    /*Two principal cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $principalUserSubAccountType, $principalUserSubAccountType, $principalAbb,
                    $principalFirstName, $principalMiddleName, $principalLastName, $employeeSex, $schoolId,
                    $dateOfBirth, $principalHasImage, $principalImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $principalUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $principalFirstName . " " . $principalMiddleName . " " . $principalLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($principalHasImage > 0) {
                $userGoogleProfilePic = $principalImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($principalEmailAddress, $name, $principalPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)
            ) {
                $userId = $user->getUserIdFromEmailId($principalEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $principalUserSubAccountType, $principalUserSubAccountType, $principalAbb,
                    $principalFirstName, $principalMiddleName, $principalLastName, $employeeSex, $schoolId,
                    $dateOfBirth, $principalHasImage, $principalImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $principalUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        $user->setSexFromUserPrimeId($employeeSex, $principalUserPrimeId);

        /* Create School Admin */
        $contactsSet = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_principals (prime_id, user_sub_account_type, 
            school_id, principal_has_image, principal_image_link, principal_abb, principal_first_name, principal_middle_name, 
            principal_last_name, principal_email_address, principal_phone_number,principal_local_address, 
            principal_receive_sms_notification, principal_activate_app, principal_job_title,
            contacts_set, is_public, principal_qualification, principal_bio, principal_since, medical_information_is_uploaded,
            principal_title, principal_message, principal_description, is_deleted, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified, employee_id, skype_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $employeeTempId = null;

            $principalSince = new DateTime($principalSince);
            $principalSince = $principalSince->format('Y-m-d');

            $stmt->bind_param("isiissssssssiisiisssisssiiisssis",
                $principalUserPrimeId, $principalUserSubAccountType,
                $schoolId, $principalHasImage, $principalImageLink,
                $principalAbb, $principalFirstName, $principalMiddleName, $principalLastName, $principalEmailAddress, $principalPhoneNumber,
                $principalLocalAddress, $principalReceiveSmsNotification, $principalActivateApp, $principalJobTitle,
                $contactsSet, $isPublic, $principalQualification, $principalBio, $principalSince, $medicalInformationIsUploaded,
                $principalTitle, $principalMessage, $principalDescription, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $employeeTempId, $skypeId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $principalId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializePrincipalSettings($principalId);

                if ($principalActivateApp > 0) {
                    $chat = new chat();
                    $chat->addFixedChatsPrincipal($principalId, $schoolId);

                    $contacts = new contacts();
                    $contacts->makePrincipalContacts($principalId, $principalUserPrimeId, $principalUserSubAccountType);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInPrincipalWelcomeSmsAndEmail($principalId, $schoolId, $principalUserPrimeId, $principalUserSubAccountType,
                        $principalFirstName, $principalLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($principalReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInPrincipalSmsWelcomeSms($principalId, $schoolId, $principalUserPrimeId, $principalUserSubAccountType,
                            $principalFirstName, $principalLastName, $schoolTitle);
                    }
                }

                $employees = new employees();
                if ($employees->createEmployee($principalUserPrimeId, $principalId, $principalUserSubAccountType, $schoolId,
                    $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                    $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex, $dateOfBirth)
                ) {
                    $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($principalUserPrimeId, $principalId, $principalUserSubAccountType);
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

                $this->notifyAllEmployeesOfNewPrincipalAddition($principalId, $schoolId, $principalFirstName, $principalLastName);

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

    public function updatePrincipalEmployeeMedicalInformation($principalId, $principalUserSubAccountType, $principalHasImage, $principalImageLink, $principalAbb,
                                                              $principalFirstName, $principalMiddleName, $principalLastName,
                                                              $principalEmailAddress, $principalPhoneNumber, $principalLocalAddress,
                                                              $principalReceiveSmsNotification, $principalActivateApp, $isPublic,
                                                              $principalJobTitle, $principalQualification, $principalBio, $principalSince,
                                                              $principalTitle, $principalMessage, $principalDescription,
                                                              $medicalInformationIsUploaded, $familyDoctorName, $familyDoctorPhoneNumber,
                                                              $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber,
                                                              $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
                                                              $hasHourlyAttendance, $hasPerformanceReviews, $employeeSex,
                                                              $hasSupervisor, $supervisorEmployeeId, $dateOfBirth,
                                                              $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        try {
            $user = new user;
            $employees = new employees();
            $principal = new principal();

            $currentPrincipalEmail = $this->getPrincipalEmailAddressFromPrincipalId($principalId);
            $schoolId = $this->getSchoolIdFromPrincipalId($principalId);
            $currentPrincipalIsDeleted = $this->getIsDeletedFromPrincipalId($principalId);
            $currentPrincipalActivateApp = $this->getPrincipalActivateAppFromPrincipalId($principalId);
            $currentPrincipalReceiveSmsNotification = $this->getPrincipalReceiveSmsNotificationFromPrincipalId($principalId);
            $currentPrincipalUserSubAccountType = $this->getUserSubAccountTypeFromPrincipalId($principalId);
            $currentPrincipalUserPrimeId = $this->getUserPrimeIdFromPrincipalId($principalId);
            $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($currentPrincipalUserPrimeId, $principalId, $currentPrincipalUserSubAccountType);

            if ($currentPrincipalIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($principal->setIsDeletedFromPrincipalId($isDeleted, $principalId)) {
                        $principalUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($principalId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($principalUserPrimeId);

                        $employees->setIsDeletedFromEmployeeId($isDeleted, $employeeId);
                        $contactsSet = $this->getContactsSetFromPrincipalId($principalId);
                        if ($contactsSet > 0) {
                            $newContactsSet = 0;
                            $this->setContactsSetFromPrincipalId($newContactsSet, $principalId);
                        }
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            if (strcasecmp($currentPrincipalEmail, $principalEmailAddress) == 0) {
                $principalUserPrimeId = $this->getUserPrimeIdFromPrincipalId($principalId);

                $currentPrincipalSex = $user->getPrimeUserSex($principalUserPrimeId);
                if (strcasecmp($currentPrincipalSex, $employeeSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($employeeSex, $principalUserPrimeId);
                    $employees->setEmployeeSexFromEmployeeId($employeeSex, $employeeId);
                }

                $stmt = $this->con->prepare("UPDATE prime_principals SET 
                principal_has_image = ?,principal_image_link = ?,principal_abb = ?,principal_first_name = ?,principal_middle_name = ?,
                principal_last_name = ?,principal_email_address = ?,principal_phone_number = ?,principal_local_address = ?,principal_receive_sms_notification = ?,
                principal_activate_app = ?,principal_job_title = ?,is_public = ?,principal_qualification = ?,principal_bio = ?,principal_since = ?,
                medical_information_is_uploaded = ?,principal_title = ?,principal_message = ?,principal_description = ?,is_deleted = ?, 
                created_by_user_prime_id = ?, created_by_user_account_id = ?, created_by_user_sub_account_type = ?,date_modified = ?, skype_id = ? 
                WHERE prime_principals.principal_id = ?;");

                $dateModified = getServerTimeComplete();

                $principalSince = new DateTime($principalSince);
                $principalSince = $principalSince->format('Y-m-d');

                $stmt->bind_param("issssssssiisisssisssiiisssi", $principalHasImage, $principalImageLink,
                    $principalAbb, $principalFirstName, $principalMiddleName, $principalLastName, $principalEmailAddress, $principalPhoneNumber, $principalLocalAddress,
                    $principalReceiveSmsNotification, $principalActivateApp, $principalJobTitle, $isPublic, $principalQualification, $principalBio, $principalSince, $medicalInformationIsUploaded,
                    $principalTitle, $principalMessage, $principalDescription, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $skypeId, $principalId);
                if ($stmt->execute()) {
                    $stmt->close();

                    if ($currentPrincipalActivateApp > 0) {
                        /* Do nothing */
                        /* Do nothing */
                        if ($principalActivateApp == 0) {
                            $contacts = new contacts();
                            $contacts->removeOldContacts($principalId, $principalUserPrimeId, $principalUserSubAccountType);
                        }
                    } else {
                        if ($principalActivateApp > 0) {
                            $chat = new chat();
                            $chat->addFixedChatsPrincipal($principalId, $schoolId);

                            $contacts = new contacts();
                            $contacts->makePrincipalContacts($principalId, $principalUserPrimeId, $principalUserSubAccountType);


                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInPrincipalWelcomeSmsAndEmail($principalId, $schoolId, $principalUserPrimeId, $principalUserSubAccountType,
                                $principalFirstName, $principalLastName, $schoolTitle);
                        }
                    }

                    if ($currentPrincipalReceiveSmsNotification > 0) {
                        /* Do nothing */
                    } else {
                        if ($principalReceiveSmsNotification > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInPrincipalSmsWelcomeSms($principalId, $schoolId, $principalUserPrimeId, $principalUserSubAccountType,
                                $principalFirstName, $principalLastName, $schoolTitle);
                        }
                    }

                    /* Update employee */
                    $employees->updateEmployee($employeeId, $principalId, $principalUserPrimeId, $principalUserSubAccountType, $employeeRegId, $shiftStartTime, $shiftEndTime, $numberOfWorkingHours, $enableAutoAttendance,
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
                if ($user->userExistFromEmailId($principalEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($principalEmailAddress);
                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        $principalUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($principalUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $principalUserPrimeId);
                            $isPrincipal = 0;
                        } else {
                            $isPrincipal = $user->getNonDeletedIsPrincipalFromUserPrimeId($principalUserPrimeId);
                        }

                        if ($isPrincipal > 0) {
                            /*Two principals cannot have the same email id*/
                            return false;
                        } else {
                            $this->setUserPrimeIdFromPrincipalId($principalUserPrimeId, $principalId);
                            $this->setPrincipalEmailAddressFromPrincipalId($principalEmailAddress, $principalId);
                            
                            if ($this->updatePrincipalEmployeeMedicalInformation($principalId, $principalUserSubAccountType, $principalHasImage, $principalImageLink, $principalAbb,
                                $principalFirstName, $principalMiddleName, $principalLastName,
                                $principalEmailAddress, $principalPhoneNumber, $principalLocalAddress,
                                $principalReceiveSmsNotification, $principalActivateApp, $isPublic,
                                $principalJobTitle, $principalQualification, $principalBio, $principalSince,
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
                        }
                    } else {
                        /* User is not prime just using guest id so make prime*/
                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $principalUserSubAccountType, $principalUserSubAccountType, $principalAbb,
                            $principalFirstName, $principalMiddleName, $principalLastName, $employeeSex, $schoolId,
                            $dateOfBirth, $principalHasImage, $principalImageLink,
                            $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $principalUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromPrincipalId($principalUserPrimeId, $principalId);
                            $this->setPrincipalEmailAddressFromPrincipalId($principalEmailAddress, $principalId);

                            if ($this->updatePrincipalEmployeeMedicalInformation($principalId, $principalUserSubAccountType, $principalHasImage, $principalImageLink, $principalAbb,
                                $principalFirstName, $principalMiddleName, $principalLastName,
                                $principalEmailAddress, $principalPhoneNumber, $principalLocalAddress,
                                $principalReceiveSmsNotification, $principalActivateApp, $isPublic,
                                $principalJobTitle, $principalQualification, $principalBio, $principalSince,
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
                    $name = $principalFirstName . " " . $principalMiddleName . " " . $principalLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($principalHasImage > 0) {
                        $userGoogleProfilePic = $principalImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($principalEmailAddress, $name, $principalPhoneNumber, $countryCode,
                        $deviceType, $userGoogleProfilePic, $appUserVersion)) {
                        $userId = $user->getUserIdFromEmailId($principalEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $principalUserSubAccountType, $principalUserSubAccountType, $principalAbb,
                            $principalFirstName, $principalMiddleName, $principalLastName, $employeeSex, $schoolId,
                            $dateOfBirth, $principalHasImage, $principalImageLink,
                            $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $principalUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromPrincipalId($principalUserPrimeId, $principalId);
                            $this->setPrincipalEmailAddressFromPrincipalId($principalEmailAddress, $principalId);

                            if ($this->updatePrincipalEmployeeMedicalInformation($principalId, $principalUserSubAccountType, $principalHasImage, $principalImageLink, $principalAbb,
                                $principalFirstName, $principalMiddleName, $principalLastName,
                                $principalEmailAddress, $principalPhoneNumber, $principalLocalAddress,
                                $principalReceiveSmsNotification, $principalActivateApp, $isPublic,
                                $principalJobTitle, $principalQualification, $principalBio, $principalSince,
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

    public function getIndividualPrincipal($principalId)
    {
        try {
            $queryListOfPrimePrincipal = "SELECT principal_id, employee_id, school_id, user_sub_account_type,
            principal_receive_sms_notification, principal_activate_app, principal_first_name,
            principal_middle_name, principal_last_name, principal_abb, principal_has_image,
            principal_image_link, principal_phone_number, principal_email_address, 
            principal_local_address, medical_information_is_uploaded, principal_job_title,
            principal_qualification, principal_bio, principal_since, 
            principal_title, principal_message, principal_description,
            is_public, created_by_user_prime_id, created_by_user_account_id,
            created_by_user_sub_account_type, date_created, date_modified, is_deleted, skype_id
            FROM prime_principals where principal_id = $principalId
            limit 1;";
            $responseListOfPrimePrincipal = array();
            $user = new user();
            $school = new school();
            $employee = new employees();
            $medicalInformation = new medicalEmergency();

            $resultListOfPrimePrincipal = mysqli_query($this->con, $queryListOfPrimePrincipal);
            while ($row = mysqli_fetch_array($resultListOfPrimePrincipal)) {
                $principalId = $row['principal_id'];
                $employeeId = $row['employee_id'];
                $schoolId = $row['school_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $principalReceiveSmsNotification = $row['principal_receive_sms_notification'];
                $principalActivateApp = $row['principal_activate_app'];

                $principalFirstName = $row['principal_first_name'];
                $principalMiddleName = $row['principal_middle_name'];
                $principalLastName = $row['principal_last_name'];
                $principalAbb = $row['principal_abb'];
                $principalHasImage = $row['principal_has_image'];
                $principalImageLink = $row['principal_image_link'];
                $principalPhoneNumber = $row['principal_phone_number'];
                $principalEmailAddress = $row['principal_email_address'];
                $principalLocalAddress = $row['principal_local_address'];

                $medicalInformationIsUploaded = $row['medical_information_is_uploaded'];

                $principalJobTitle = $row['principal_job_title'];
                $principalQualification = $row['principal_qualification'];
                $principalBio = $row['principal_bio'];
                $principalSince = $row['principal_since'];

                $principalTitle = $row['principal_title'];
                $principalMessage = $row['principal_message'];
                $principalDescription = $row['principal_description'];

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
                    //$supervisorEmployeeUserSubAccountType = "";
                    $supervisorEmployeeUserName = "";
                    $supervisorEmployeeUserHasImage = 0;
                    $supervisorEmployeeUserImageLink = "";
                    $supervisorEmployeeUserAbb = "";
                    $supervisorEmployeeUserSubAccountType = "";
                }

                $employeeDateOfBirth = new DateTime($employeeDateOfBirth);
                $employeeDateOfBirth = $employeeDateOfBirth->format('d-m-Y');

                $principalSince = new DateTime($principalSince);
                $principalSince = $principalSince->format('d-m-Y');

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

                $responseListOfPrimePrincipal = array(
                    '1' => $principalId,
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

                    'm' => $principalTitle,
                    'n' => $principalMessage,
                    'o' => $principalDescription,

                    'r' => $principalFirstName,
                    's' => $principalMiddleName,
                    't' => $principalLastName,
                    'u' => $principalAbb,
                    'v' => $principalJobTitle,
                    'w' => $principalHasImage,
                    'x' => $principalImageLink,
                    'y' => $principalPhoneNumber,
                    'z' => $principalEmailAddress,
                    'a1' => $principalLocalAddress,
                    'a2' => $employeeSex,

                    'a3' => $isPublic,
                    'a4' => $principalQualification,
                    'a5' => $principalBio,
                    'a6' => $principalSince,

                    'a7' => $medicalInformationIsUploaded,
                    'a8' => $familyDoctorName,
                    'a9' => $familyDoctorPhoneNumber,
                    'b1' => $bloodGroup,
                    'b2' => $allergies,
                    'b3' => $specialNeeds,
                    'b4' => $emergencyContactName,
                    'b5' => $emergencyContactNumber,

                    'b6' => $principalReceiveSmsNotification,
                    'b7' => $principalActivateApp,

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

            if (isset($responseListOfPrimePrincipal)) {
                return $responseListOfPrimePrincipal;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectPrincipal($schoolId)
    {
        try {
            $isDeleted = 0;
            $queryListOfPrimePrincipal = "SELECT * FROM prime_principals where school_id = $schoolId and
            is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimePrincipal = array();
            $user = new user();

            $resultListOfPrimePrincipal = mysqli_query($this->con, $queryListOfPrimePrincipal);
            while ($row = mysqli_fetch_array($resultListOfPrimePrincipal)) {

                $principalId = $row['principal_id'];

                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $principalReceiveSmsNotification = $row['principal_receive_sms_notification'];
                $principalActivateApp = $row['principal_activate_app'];

                $principalFirstName = $row['principal_first_name'];
                $principalMiddleName = $row['principal_middle_name'];
                $principalLastName = $row['principal_last_name'];
                $principalAbb = $row['principal_abb'];
                $principalHasImage = $row['principal_has_image'];
                $principalImageLink = $row['principal_image_link'];
                $principalPhoneNumber = $row['principal_phone_number'];
                $principalEmailAddress = $row['principal_email_address'];

                $medicalInformationIsUploaded = $row['medical_information_is_uploaded'];
                $principalJobTitle = $row['principal_job_title'];
                $principalSince = $row['principal_since'];
                $isPublic = $row['is_public'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                $userLastSeen = $user->getUserLastSeen($userId);
                $dateCreated = $row['date_created'];

                array_push($responseListOfPrimePrincipal, array(
                    'principal_id' => $principalId,
                    'user_prime_id' => $userPrimeId,
                    'user_sub_account_type' => $userSubAccountType,

                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,

                    'principal_first_name' => $principalFirstName,
                    'principal_middle_name' => $principalMiddleName,
                    'principal_last_name' => $principalLastName,
                    'principal_abb' => $principalAbb,
                    'principal_job_title' => $principalJobTitle,
                    'principal_has_image' => $principalHasImage,
                    'principal_image_link' => $principalImageLink,
                    'principal_phone_number' => $principalPhoneNumber,
                    'principal_email_address' => $principalEmailAddress,

                    'is_public' => $isPublic,
                    'principal_since' => $principalSince,
                    'medical_information_is_uploaded' => $medicalInformationIsUploaded,

                    'principal_receive_sms_notification' => $principalReceiveSmsNotification,
                    'principal_activate_app' => $principalActivateApp,

                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimePrincipal)) {
                return $responseListOfPrimePrincipal;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_principals WHERE principal_id = ?;");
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

    public function getUserSubAccountTypeFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_principals WHERE principal_id = ?;");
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

    public function getPrincipalHasImageFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_has_image FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalHasImage);
                $stmt->fetch();
                $stmt->close();
                return $principalHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalImageLinkFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_image_link FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalImageLink);
                $stmt->fetch();
                $stmt->close();
                return $principalImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalFirstNameFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_first_name FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalFirstName);
                $stmt->fetch();
                $stmt->close();
                return $principalFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalMiddleNameFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_middle_name FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $principalMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalLastNameFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_last_name FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalLastName);
                $stmt->fetch();
                $stmt->close();
                return $principalLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalNameFromPrincipalId($userAccountId)
    {
        try {
            $principalFirstName = $this->getPrincipalFirstNameFromPrincipalId($userAccountId);
            $principalLastName = $this->getPrincipalLastNameFromPrincipalId($userAccountId);
            $principalMiddleName = substr($this->getPrincipalFirstNameFromPrincipalId($userAccountId), 0, 1);

            return $principalFirstName . " " . $principalMiddleName . " " . $principalLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalFullNameFromPrincipalId($userAccountId)
    {
        try {
            $principalFirstName = $this->getPrincipalFirstNameFromPrincipalId($userAccountId);
            $principalLastName = $this->getPrincipalLastNameFromPrincipalId($userAccountId);
            $principalMiddleName = $this->getPrincipalFirstNameFromPrincipalId($userAccountId);

            return $principalFirstName . " " . $principalMiddleName . " " . $principalLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalAbbFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_abb FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalAbb);
                $stmt->fetch();
                $stmt->close();
                return $principalAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalEmailAddressFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_email_address FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $principalEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalPhoneNumberFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_phone_number FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $principalPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalLocalAddressFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_local_address FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $principalLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_id, user_sub_account_type, employee_id, school_id, 
            principal_job_title,principal_receive_sms_notification,principal_first_name,principal_middle_name,
            principal_last_name,principal_abb,principal_phone_number,principal_email_address,principal_has_image,
            principal_image_link,contacts_set FROM prime_principals WHERE prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalId, $userSubAccountType, $employeeId, $schoolId, $principalJobTitle, $principalReceiveSmsNotification,
                    $principalFirstName, $principalMiddleName, $principalLastName, $principalAbb, $principalPhoneNumber, $principalEmailAddress, $principalHasImage, $principalImageLink,
                    $contactsSet);
                $stmt->fetch();
                $user = array();

                $subscription = new subscription();
                $holiday = new holiday();
                $employees = new employees();

                $todayDate = getTodayDate();

                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                $trackEmployeeLocationDuringWorkingHours = $subscription->getTrackEmployeeLocationDuringWorkingHoursFromSubscriptionClientId($subscriptionClientId);
                $userHasHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $principalId, $userSubAccountType);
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

                $user["user_prime_id"] = (int) $userPrimeId;
                $user["principal_id"] = (int) $principalId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["employee_id"] = (int) $employeeId;
                $user["school_id"] = (int) $schoolId;
                $user["principal_job_title"] = (string) $principalJobTitle;
                $user["principal_receive_sms_notification"] = (int) $principalReceiveSmsNotification;
                $user["principal_first_name"] = (string) $principalFirstName;
                $user["principal_middle_name"] = (string) $principalMiddleName;
                $user["principal_last_name"] = (string) $principalLastName;
                $user["principal_abb"] = (string) $principalAbb;
                $user["principal_phone_number"] = (string) $principalPhoneNumber;
                $user["principal_email_address"] = (string) $principalEmailAddress;
                $user["principal_has_image"] = (int) $principalHasImage;
                $user["principal_image_link"] = (string) $principalImageLink;
                $user["contacts_set"] = (int) $contactsSet;
                $user["has_supervisor"] = (int) $hasSupervisor;

                $initial = new contacts();
                $initial->makePrincipalContacts($principalId, $userPrimeId, $userSubAccountType);

                $settings = new settings();
                $settings->initializePrincipalSettings($principalId);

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

    public function getPrincipalIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalId);
                $stmt->fetch();
                $stmt->close();
                return $principalId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllPrincipals($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();

            $responseListOfPrimePrincipals = array();
            $queryListOfPrimePrincipals = "SELECT principal_id, school_id, prime_id, user_sub_account_type,
            principal_receive_sms_notification, principal_activate_app, principal_first_name,
            principal_middle_name, principal_last_name, principal_abb, principal_has_image,
            principal_image_link, principal_job_title, date_created
            FROM prime_principals where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfPrimePrincipals = mysqli_query($this->con, $queryListOfPrimePrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrimePrincipals)) {
                $principalId = $row['principal_id'];
                $schoolId = $row['school_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $principalReceiveSmsNotification = $row['principal_receive_sms_notification'];
                $principalActivateApp = $row['principal_activate_app'];

                $principalFirstName = $row['principal_first_name'];
                $principalMiddleName = $row['principal_middle_name'];
                $principalLastName = $row['principal_last_name'];
                $principalAbb = $row['principal_abb'];
                $principalHasImage = $row['principal_has_image'];
                $principalImageLink = $row['principal_image_link'];
                $principalJobTitle = $row['principal_job_title'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimePrincipals, array(
                    '1' => $principalId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $principalJobTitle,
                    '6' => $principalFirstName . " " . $principalMiddleName . " " . $principalLastName,
                    '7' => $principalAbb,
                    '8' => $principalHasImage,
                    '9' => $principalImageLink,
                    'a' => $principalReceiveSmsNotification,
                    'b' => $principalActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimePrincipals)) {
                return $responseListOfPrimePrincipals;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolPrincipals($isDeleted, $schoolId)
    {
        try {
            $queryListOfPrimePrincipals = "SELECT principal_id, prime_id, principal_abb,
            principal_has_image, principal_image_link, principal_phone_number,
            principal_email_address, principal_job_title, user_sub_account_type
            FROM prime_principals where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfPrimePrincipals = array();
            $user = new user();
            $principal = new principal();

            $resultListOfPrimePrincipals = mysqli_query($this->con, $queryListOfPrimePrincipals);
            while ($row = mysqli_fetch_array($resultListOfPrimePrincipals)) {
                $principalId = $row['principal_id'];
                $principalName = $principal->getPrincipalNameFromPrincipalId($principalId);
                $userPrimeId = $row['prime_id'];
                $principalAbb = $row['principal_abb'];
                $principalHasImage = $row['principal_has_image'];
                $principalImageLink = $row['principal_image_link'];
                $principalPhoneNumber = $row['principal_phone_number'];
                $principalEmailAddress = $row['principal_email_address'];
                $principalJobTitle = $row['principal_job_title'];

                $principalUserSubAccountType = $row['user_sub_account_type'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                array_push($responseListOfPrimePrincipals, array(
                    '1' => $principalId,
                    '2' => $principalName,
                    '3' => $principalPhoneNumber,
                    '4' => $principalEmailAddress,
                    '5' => $principalAbb,
                    '6' => $principalJobTitle,
                    '7' => $principalHasImage,
                    '8' => $principalImageLink,
                    '9' => $userIsOnline,
                    'a' => $principalUserSubAccountType
                ));
            }

            if (isset($responseListOfPrimePrincipals)) {
                return $responseListOfPrimePrincipals;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPrimeIdFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_principals WHERE principal_id = ?;");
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

    public function getIsDeletedFromPrincipalId($principalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $principalId);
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

    private function setIsDeletedFromPrincipalId($isDeleted, $principalId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_principals SET is_deleted = ?, 
            date_modified = ? WHERE principal_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $principalId);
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

    public function getPrincipalReceiveSmsNotificationFromPrincipalId($principalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_receive_sms_notification 
            FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $principalId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $principalReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalActivateAppFromPrincipalId($principalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_activate_app FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $principalId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $principalActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUserPrimeIdFromPrincipalId($principalUserPrimeId, $principalId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_principals SET prime_id = ?, 
            date_modified = ? WHERE principal_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $principalUserPrimeId, $dateModified, $principalId);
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

    private function getContactsSetFromPrincipalId($principalId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contacts_set FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $principalId);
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

    public function setContactsSetFromPrincipalId($contactsSet, $principalId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_principals SET contacts_set = ?, 
            date_modified = ? WHERE principal_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $principalId);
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

    public function getPrincipalJobTitleFromPrincipalId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal_job_title FROM prime_principals WHERE principal_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($principalJobTitle);
                $stmt->fetch();
                $stmt->close();
                return $principalJobTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfUserPrimeIdExistsNonDeletedInPrimePrincipals($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE prime_id = ? 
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

    private function notifyAllEmployeesOfNewPrincipalAddition($principalId, $schoolId, $principalFirstName, $principalLastName)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_principal_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $this->getPrincipalHasImageFromPrincipalId($principalId);
        $jobTitle = $this->getPrincipalJobTitleFromPrincipalId($principalId);

        if ($hasImage > 0) {
            $imageLink = $this->getPrincipalImageLinkFromPrincipalId($principalId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $principalFirstName . " " . $principalLastName . " has just joined "
            . $schoolTitle . " as a principal - New principal addition";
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

        $isDeleted = 0;
        $queryListOfSchoolTeachers = "select prime_id, teacher_id, user_sub_account_type 
        from prime_teachers where is_deleted = $isDeleted order by date_created;";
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

        $isDeleted = 0;
        $queryListOfSchoolPrincipals = "select prime_id, principal_id, user_sub_account_type 
        from prime_principals where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolPrincipals = mysqli_query($this->con, $queryListOfSchoolPrincipals);
        while ($row = mysqli_fetch_array($resultListOfSchoolPrincipals)) {
            $principalUserPrimeId = $row['prime_id'];
            $principalUserAccountId = $row['principal_id'];
            $principalUserSubAccountType = $row['user_sub_account_type'];

            if ($principalUserAccountId == $principalId) {
                /*Do nothing*/
            } else {
                $principalUserUserId = $user->getUserIdFromPrimeId($principalUserPrimeId);
                $userIsPrime = true;

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $principalUserUserId,
                    $userIsPrime, $principalUserPrimeId, $principalUserAccountId,
                    $principalUserSubAccountType);
            }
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

    public function setEmployeeIdFromPrincipalId($principalId, $employeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_principals SET employee_id = ?,date_modified = ? 
            WHERE prime_principals.principal_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $employeeId, $dateModified, $principalId);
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

    private function setPrincipalEmailAddressFromPrincipalId($principalEmailAddress, $principalId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_principals SET principal_email_address = ?, 
            date_modified = ? WHERE principal_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $principalEmailAddress, $dateModified, $principalId);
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

