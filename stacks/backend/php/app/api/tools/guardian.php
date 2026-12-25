<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class guardian
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'course.php';
        require_once 'contacts.php';
        require_once 'student.php';
        require_once 'user.php';
        require_once 'classes.php';
        require_once 'division.php';
        require_once 'general.php';
        require_once 'school.php';
        require_once 'chat.php';
        require_once 'settings.php';
        require_once 'classTeacher.php';
        require_once 'teacher.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getGuardianProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_id, user_sub_account_type, student_id, school_id,
            guardian_first_name,guardian_middle_name,guardian_last_name,guardian_abb,guardian_has_image,guardian_image_link,
            guardian_phone_number,guardian_email_address,guardian_receive_sms_notification,track_student_location
            ,contacts_set,student_id FROM prime_guardians WHERE prime_id = ? AND is_deleted = ?;");
            $isDeleted = 0;
            $stmt->bind_param("ii", $userPrimeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianId, $userSubAccountType, $studentId, $schoolId,
                    $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianAbb, $guardianHasImage,
                    $guardianImageLink, $guardianPhoneNumber, $guardianEmailAddress, $guardianReceiveSmsNotification,
                    $trackStudentLocation, $contactsSet, $studentId);
                $stmt->fetch();
                $user = array();

                $student = new student();
                $division = new division();
                $classes = new classes();
                $classTeacher = new classTeacher();
                $teacher = new teacher();

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserAccountType = $student->getStudentUserSubAccountTypeFromStudentId($studentId);
                $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $studentPhoneNumber = $student->getStudentPhoneNumberFromStudentId($studentId);
                $studentEmailId = $student->getStudentEmailAddressFromStudentId($studentId);
                $studentSkypeId = $student->getSkypeIdFromStudentId($studentId);

                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                    $hasClassTeacher = 1;
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                } else {
                    $teacherName = "";
                    $hasClassTeacher = 0;
                }

                $user["user_prime_id"] = (int) $userPrimeId;
                $user["guardian_id"] = (int) $guardianId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["school_id"] = (int) $schoolId;
                $user["guardian_first_name"] = (string) $guardianFirstName;
                $user["guardian_middle_name"] = (string) $guardianMiddleName;
                $user["guardian_last_name"] = (string) $guardianLastName;
                $user["guardian_abb"] = (string) $guardianAbb;
                $user["guardian_has_image"] = (int) $guardianHasImage;
                $user["guardian_image_link"] = (string) $guardianImageLink;
                $user["guardian_phone_number"] = (string) $guardianPhoneNumber;
                $user["guardian_email_address"] = (string) $guardianEmailAddress;
                $user["guardian_receive_sms_notification"] = (int) $guardianReceiveSmsNotification;
                $user["track_student_location"] = $trackStudentLocation;

                $user["student_name"] = (string) $studentName;
                $user["roll_number"] = (string) $studentRollNumber;
                $user["school_div_name"] = (string) $schoolDivName;
                $user["school_class_name"] = (string) $schoolClassName;
                $user["has_class_teacher"] = (int) $hasClassTeacher;
                $user["class_teacher_name"] = (string) $teacherName;
                $user["student_has_image"] = (int) $studentHasImage;
                $user["student_image_link"] = (string) $studentImageLink;
                $user["student_abb"] = (string) $studentAbb;
                $user["student_user_sub_account_type"] = (string) $studentUserAccountType;

                $user["student_phone_number"] = (string) $studentPhoneNumber;
                $user["student_email_id"] = (string) $studentEmailId;
                $user["student_skype_id"] = (string) $studentSkypeId;

                $user["student_one_guardian_id"] = 0;
                $user["student_one_has_image"] = 0;
                $user["student_one_image_link"] = "";
                $user["student_one_abb"] = "";
                $user["student_one_user_sub_account_type"] = "";

                $user["student_two_guardian_id"] = 0;
                $user["student_two_has_image"] = 0;
                $user["student_two_image_link"] = "";
                $user["student_two_abb"] = "";
                $user["student_two_user_sub_account_type"] = "";

                $user["student_three_guardian_id"] = 0;
                $user["student_three_has_image"] = 0;
                $user["student_three_image_link"] = "";
                $user["student_three_abb"] = "";
                $user["student_three_user_sub_account_type"] = "";

                $user["student_four_guardian_id"] = 0;
                $user["student_four_has_image"] = 0;
                $user["student_four_image_link"] = "";
                $user["student_four_abb"] = "";
                $user["student_four_user_sub_account_type"] = "";

                $user["student_five_guardian_id"] = 0;
                $user["student_five_has_image"] = 0;
                $user["student_five_image_link"] = "";
                $user["student_five_abb"] = "";
                $user["student_five_user_sub_account_type"] = "";

                $guardian = new guardian();
                $numberOfGuardianAccounts = $guardian->getNumberOfAppActivatedGuardianAccountsFromUserPrimeId($userPrimeId);
                $user["number_of_guardian_accounts"] = (int) $numberOfGuardianAccounts;
                if ($numberOfGuardianAccounts > 1) {
                    switch ($numberOfGuardianAccounts) {
                        case 2: {
                            $studentGuardianOneId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 2);
                            $studentGuardianOneStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianOneId);
                            $studentOneHasImage = $student->getStudentHasImageFromStudentId($studentGuardianOneStudentId);
                            $studentOneUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianOneStudentId);
                            if ($studentOneHasImage > 0) {
                                $studentOneImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianOneStudentId);
                                $studentOneAbb = "";
                            } else {
                                $studentOneImageLink = "";
                                $studentOneAbb = $student->getStudentAbbFromStudentId($studentGuardianOneStudentId);
                            }

                            $user["student_one_guardian_id"] = (int) $studentGuardianOneId;
                            $user["student_one_has_image"] = (int) $studentOneHasImage;
                            $user["student_one_image_link"] = (string) $studentOneImageLink;
                            $user["student_one_abb"] = (string) $studentOneAbb;
                            $user["student_one_user_sub_account_type"] = (string) $studentOneUserSubAccountType;
                        }
                            break;

                        case 3: {
                            $studentGuardianOneId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 2);
                            $studentGuardianOneStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianOneId);
                            $studentOneHasImage = $student->getStudentHasImageFromStudentId($studentGuardianOneStudentId);
                            $studentOneUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianOneStudentId);
                            if ($studentOneHasImage > 0) {
                                $studentOneImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianOneStudentId);
                                $studentOneAbb = "";
                            } else {
                                $studentOneImageLink = "";
                                $studentOneAbb = $student->getStudentAbbFromStudentId($studentGuardianOneStudentId);
                            }

                            $user["student_one_guardian_id"] = (int) $studentGuardianOneId;
                            $user["student_one_has_image"] = (int) $studentOneHasImage;
                            $user["student_one_image_link"] = (string) $studentOneImageLink;
                            $user["student_one_abb"] = (string) $studentOneAbb;
                            $user["student_one_user_sub_account_type"] = (string) $studentOneUserSubAccountType;

                            $studentGuardianTwoId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 3);
                            $studentGuardianTwoStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianTwoId);
                            $studentTwoHasImage = $student->getStudentHasImageFromStudentId($studentGuardianTwoStudentId);
                            $studentTwoUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianTwoStudentId);
                            if ($studentTwoHasImage > 0) {
                                $studentTwoImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianTwoStudentId);
                                $studentTwoAbb = "";
                            } else {
                                $studentTwoImageLink = "";
                                $studentTwoAbb = $student->getStudentAbbFromStudentId($studentGuardianTwoStudentId);
                            }

                            $user["student_two_guardian_id"] = (int) $studentGuardianTwoId;
                            $user["student_two_has_image"] = (int) $studentTwoHasImage;
                            $user["student_two_image_link"] = (string) $studentTwoImageLink;
                            $user["student_two_abb"] = (string) $studentTwoAbb;
                            $user["student_two_user_sub_account_type"] = (string) $studentTwoUserSubAccountType;
                        }
                            break;

                        case 4: {
                            $studentGuardianOneId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 2);
                            $studentGuardianOneStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianOneId);
                            $studentOneHasImage = $student->getStudentHasImageFromStudentId($studentGuardianOneStudentId);
                            $studentOneUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianOneStudentId);
                            if ($studentOneHasImage > 0) {
                                $studentOneImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianOneStudentId);
                                $studentOneAbb = "";
                            } else {
                                $studentOneImageLink = "";
                                $studentOneAbb = $student->getStudentAbbFromStudentId($studentGuardianOneStudentId);
                            }

                            $user["student_one_guardian_id"] = (int) $studentGuardianOneId;
                            $user["student_one_has_image"] = (int) $studentOneHasImage;
                            $user["student_one_image_link"] = (string) $studentOneImageLink;
                            $user["student_one_abb"] = (string) $studentOneAbb;
                            $user["student_one_user_sub_account_type"] = (string) $studentOneUserSubAccountType;

                            $studentGuardianTwoId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 3);
                            $studentGuardianTwoStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianTwoId);
                            $studentTwoHasImage = $student->getStudentHasImageFromStudentId($studentGuardianTwoStudentId);
                            $studentTwoUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianTwoStudentId);
                            if ($studentTwoHasImage > 0) {
                                $studentTwoImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianTwoStudentId);
                                $studentTwoAbb = "";
                            } else {
                                $studentTwoImageLink = "";
                                $studentTwoAbb = $student->getStudentAbbFromStudentId($studentGuardianTwoStudentId);
                            }

                            $user["student_two_guardian_id"] = (int) $studentGuardianTwoId;
                            $user["student_two_has_image"] = (int) $studentTwoHasImage;
                            $user["student_two_image_link"] = (string) $studentTwoImageLink;
                            $user["student_two_abb"] = (string) $studentTwoAbb;
                            $user["student_two_user_sub_account_type"] = (string) $studentTwoUserSubAccountType;

                            $studentGuardianThreeId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 4);
                            $studentGuardianThreeStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianThreeId);
                            $studentThreeHasImage = $student->getStudentHasImageFromStudentId($studentGuardianThreeStudentId);
                            $studentThreeUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianThreeStudentId);
                            if ($studentThreeHasImage > 0) {
                                $studentThreeImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianThreeStudentId);
                                $studentThreeAbb = "";
                            } else {
                                $studentThreeImageLink = "";
                                $studentThreeAbb = $student->getStudentAbbFromStudentId($studentGuardianThreeStudentId);
                            }

                            $user["student_three_guardian_id"] = (int) $studentGuardianThreeId;
                            $user["student_three_has_image"] = (int) $studentThreeHasImage;
                            $user["student_three_image_link"] = (string) $studentThreeImageLink;
                            $user["student_three_abb"] = (string) $studentThreeAbb;
                            $user["student_three_user_sub_account_type"] = (string) $studentThreeUserSubAccountType;
                        }
                            break;

                        case 5: {
                            $studentGuardianOneId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 2);
                            $studentGuardianOneStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianOneId);
                            $studentOneHasImage = $student->getStudentHasImageFromStudentId($studentGuardianOneStudentId);
                            $studentOneUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianOneStudentId);
                            if ($studentOneHasImage > 0) {
                                $studentOneImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianOneStudentId);
                                $studentOneAbb = "";
                            } else {
                                $studentOneImageLink = "";
                                $studentOneAbb = $student->getStudentAbbFromStudentId($studentGuardianOneStudentId);
                            }

                            $user["student_one_guardian_id"] = (int) $studentGuardianOneId;
                            $user["student_one_has_image"] = (int) $studentOneHasImage;
                            $user["student_one_image_link"] = (string) $studentOneImageLink;
                            $user["student_one_abb"] = (string) $studentOneAbb;
                            $user["student_one_user_sub_account_type"] = (string) $studentOneUserSubAccountType;

                            $studentGuardianTwoId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 3);
                            $studentGuardianTwoStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianTwoId);
                            $studentTwoHasImage = $student->getStudentHasImageFromStudentId($studentGuardianTwoStudentId);
                            $studentTwoUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianTwoStudentId);
                            if ($studentTwoHasImage > 0) {
                                $studentTwoImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianTwoStudentId);
                                $studentTwoAbb = "";
                            } else {
                                $studentTwoImageLink = "";
                                $studentTwoAbb = $student->getStudentAbbFromStudentId($studentGuardianTwoStudentId);
                            }

                            $user["student_two_guardian_id"] = (int) $studentGuardianTwoId;
                            $user["student_two_has_image"] = (int) $studentTwoHasImage;
                            $user["student_two_image_link"] = (string) $studentTwoImageLink;
                            $user["student_two_abb"] = (string) $studentTwoAbb;
                            $user["student_two_user_sub_account_type"] = (string) $studentTwoUserSubAccountType;

                            $studentGuardianThreeId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 4);
                            $studentGuardianThreeStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianThreeId);
                            $studentThreeHasImage = $student->getStudentHasImageFromStudentId($studentGuardianThreeStudentId);
                            $studentThreeUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianThreeStudentId);
                            if ($studentThreeHasImage > 0) {
                                $studentThreeImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianThreeStudentId);
                                $studentThreeAbb = "";
                            } else {
                                $studentThreeImageLink = "";
                                $studentThreeAbb = $student->getStudentAbbFromStudentId($studentGuardianThreeStudentId);
                            }

                            $user["student_three_guardian_id"] = (int) $studentGuardianThreeId;
                            $user["student_three_has_image"] = (int) $studentThreeHasImage;
                            $user["student_three_image_link"] = (string) $studentThreeImageLink;
                            $user["student_three_abb"] = (string) $studentThreeAbb;
                            $user["student_three_user_sub_account_type"] = (string) $studentThreeUserSubAccountType;

                            $studentGuardianFourId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 5);
                            $studentGuardianFourStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianFourId);
                            $studentFourHasImage = $student->getStudentHasImageFromStudentId($studentGuardianFourStudentId);
                            $studentFourUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianFourStudentId);
                            if ($studentFourHasImage > 0) {
                                $studentFourImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianFourStudentId);
                                $studentFourAbb = "";
                            } else {
                                $studentFourImageLink = "";
                                $studentFourAbb = $student->getStudentAbbFromStudentId($studentGuardianFourStudentId);
                            }

                            $user["student_four_guardian_id"] = (int) $studentGuardianFourId;
                            $user["student_four_has_image"] = (int) $studentFourHasImage;
                            $user["student_four_image_link"] = (string) $studentFourImageLink;
                            $user["student_four_abb"] = (string) $studentFourAbb;
                            $user["student_four_user_sub_account_type"] = (string) $studentFourUserSubAccountType;
                        }
                            break;

                        case 6: {
                            $studentGuardianOneId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 2);
                            $studentGuardianOneStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianOneId);
                            $studentOneHasImage = $student->getStudentHasImageFromStudentId($studentGuardianOneStudentId);
                            $studentOneUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianOneStudentId);
                            if ($studentOneHasImage > 0) {
                                $studentOneImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianOneStudentId);
                                $studentOneAbb = "";
                            } else {
                                $studentOneImageLink = "";
                                $studentOneAbb = $student->getStudentAbbFromStudentId($studentGuardianOneStudentId);
                            }

                            $user["student_one_guardian_id"] = (int) $studentGuardianOneId;
                            $user["student_one_has_image"] = (int) $studentOneHasImage;
                            $user["student_one_image_link"] = (string) $studentOneImageLink;
                            $user["student_one_abb"] = (string) $studentOneAbb;
                            $user["student_one_user_sub_account_type"] = (string) $studentOneUserSubAccountType;

                            $studentGuardianTwoId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 3);
                            $studentGuardianTwoStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianTwoId);
                            $studentTwoHasImage = $student->getStudentHasImageFromStudentId($studentGuardianTwoStudentId);
                            $studentTwoUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianTwoStudentId);
                            if ($studentTwoHasImage > 0) {
                                $studentTwoImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianTwoStudentId);
                                $studentTwoAbb = "";
                            } else {
                                $studentTwoImageLink = "";
                                $studentTwoAbb = $student->getStudentAbbFromStudentId($studentGuardianTwoStudentId);
                            }

                            $user["student_two_guardian_id"] = (int) $studentGuardianTwoId;
                            $user["student_two_has_image"] = (int) $studentTwoHasImage;
                            $user["student_two_image_link"] = (string) $studentTwoImageLink;
                            $user["student_two_abb"] = (string) $studentTwoAbb;
                            $user["student_two_user_sub_account_type"] = (string) $studentTwoUserSubAccountType;

                            $studentGuardianThreeId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 4);
                            $studentGuardianThreeStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianThreeId);
                            $studentThreeHasImage = $student->getStudentHasImageFromStudentId($studentGuardianThreeStudentId);
                            $studentThreeUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianThreeStudentId);
                            if ($studentThreeHasImage > 0) {
                                $studentThreeImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianThreeStudentId);
                                $studentThreeAbb = "";
                            } else {
                                $studentThreeImageLink = "";
                                $studentThreeAbb = $student->getStudentAbbFromStudentId($studentGuardianThreeStudentId);
                            }

                            $user["student_three_guardian_id"] = (int) $studentGuardianThreeId;
                            $user["student_three_has_image"] = (int) $studentThreeHasImage;
                            $user["student_three_image_link"] = (string) $studentThreeImageLink;
                            $user["student_three_abb"] = (string) $studentThreeAbb;
                            $user["student_three_user_sub_account_type"] = (string) $studentThreeUserSubAccountType;

                            $studentGuardianFourId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 5);
                            $studentGuardianFourStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianFourId);
                            $studentFourHasImage = $student->getStudentHasImageFromStudentId($studentGuardianFourStudentId);
                            $studentFourUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianFourStudentId);
                            if ($studentFourHasImage > 0) {
                                $studentFourImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianFourStudentId);
                                $studentFourAbb = "";
                            } else {
                                $studentFourImageLink = "";
                                $studentFourAbb = $student->getStudentAbbFromStudentId($studentGuardianFourStudentId);
                            }

                            $user["student_four_guardian_id"] = (int) $studentGuardianFourId;
                            $user["student_four_has_image"] = (int) $studentFourHasImage;
                            $user["student_four_image_link"] = (string) $studentFourImageLink;
                            $user["student_four_abb"] = (string) $studentFourAbb;
                            $user["student_four_user_sub_account_type"] = (string) $studentFourUserSubAccountType;

                            $studentGuardianFiveId = $guardian->getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, 6);
                            $studentGuardianFiveStudentId = $guardian->getStudentIdFromGuardianId($studentGuardianFiveId);
                            $studentFiveHasImage = $student->getStudentHasImageFromStudentId($studentGuardianFiveStudentId);
                            $studentFiveUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentGuardianFiveStudentId);
                            if ($studentFiveHasImage > 0) {
                                $studentFiveImageLink = $student->getStudentImageLinkFromStudentId($studentGuardianFiveStudentId);
                                $studentFiveAbb = "";
                            } else {
                                $studentFiveImageLink = "";
                                $studentFiveAbb = $student->getStudentAbbFromStudentId($studentGuardianFiveStudentId);
                            }

                            $user["student_five_guardian_id"] = (int) $studentGuardianFiveId;
                            $user["student_five_has_image"] = (int) $studentFiveHasImage;
                            $user["student_five_image_link"] = (string) $studentFiveImageLink;
                            $user["student_five_abb"] = (string) $studentFiveAbb;
                            $user["student_five_user_sub_account_type"] = (string) $studentFiveUserSubAccountType;
                        }
                            break;
                    }
                }

                $initial = new contacts();
                $initial->makeGuardianContacts($userPrimeId, $guardianId, $userSubAccountType);

                $settings = new settings();
                $settings->initializeGuardianSettings($guardianId);

                $stmt->close();
                return $user;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPrimeIdFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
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

    public function guardianMultiple($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE prime_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $primeId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 1) {
                    // user single
                    $stmt->close();
                    return true;
                } else {
                    // user multiple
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

    public function getPrimeGuardianStudents($primeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_guardians WHERE prime_id = ? AND is_deleted = ?;");
            // select distinct school_id from prime_users where user_id= ?
            $stmt->bind_param("ii", $primeId, $isDeleted);
            if ($stmt->execute()) {
                $result = $stmt->get_result();
                $data = $result->fetch_all(MYSQLI_ASSOC);
                $response = array();
                $guardianStudents = new student();

                foreach ($data as $x => $x_value) {
                    $test = $guardianStudents->getStudentProfileFromStudentId($x_value);
                    $response[] = $test;
                }

                /* free results */
                $stmt->free_result();

                $stmt->close();
                return $response;
            } else {
                $stmt->close();
                return false;
                //die($this->con->error);
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getRelationshipFromGuardianId($accountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT relationship FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $accountId);
            if ($stmt->execute()) {
                $stmt->bind_result($relationship);
                $stmt->fetch();
                $stmt->close();
                return $relationship;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSkypeIdFromGuardianId($accountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT skype_id FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $accountId);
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

    public function getStudentIdFromGuardianId($accountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $accountId);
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

    public function getNumberOfGuardiansForStudentId($studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians 
            WHERE student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $studentId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfGuardiansThatCanLeaveFeedbackForStudentId($studentId)
    {
        try {
            $canLeaveFeedback = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians 
            WHERE student_id = ? AND can_leave_feedback = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $studentId, $canLeaveFeedback, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfAppActivatedGuardianAccountsFromUserPrimeId($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $guardianAppActivate = 1;

            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians 
            WHERE prime_id = ? AND is_deleted = ? AND guardian_app_activate = ?;");
            $stmt->bind_param("iii", $userPrimeId, $isDeleted, $guardianAppActivate);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardiansNumberForStudentId($studentId, $guardianId)
    {
        try {
            $isDeleted = 0;
            $queryListOfGuardians = "SELECT guardian_id FROM prime_guardians WHERE student_id = $studentId 
            and is_deleted = $isDeleted ORDER BY guardian_id asc;";
            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
            $guardianNumber = 0;
            $temp = 0;
            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                $temp++;
                if ($guardianId == $row['guardian_id']) {
                    $guardianNumber = $temp;
                }
            }
            return $guardianNumber;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianOneIdFromStudentId($studentId)
    {
        try {
            $isDeleted = 0;
            $queryListOfGuardians = "SELECT guardian_id FROM prime_guardians WHERE student_id = $studentId 
            and is_deleted = $isDeleted ORDER BY guardian_id asc;";
            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
            $guardianNumber = 1;
            $temp = 0;
            $guardianId = 0;
            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                $temp++;
                if ($guardianNumber == $temp) {
                    $guardianId = $row['guardian_id'];
                }
            }
            return $guardianId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianTwoIdFromStudentId($studentId)
    {
        try {
            $isDeleted = 0;
            $queryListOfGuardians = "SELECT guardian_id FROM prime_guardians WHERE student_id = $studentId 
            and is_deleted = $isDeleted ORDER BY guardian_id asc;";
            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
            $guardianNumber = 2;
            $temp = 0;
            $guardianId = 0;
            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                $temp++;
                if ($guardianNumber == $temp) {
                    $guardianId = $row['guardian_id'];
                }
            }
            return $guardianId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianFourIdFromStudentId($studentId)
    {
        try {
            $isDeleted = 0;
            $queryListOfGuardians = "SELECT guardian_id FROM prime_guardians WHERE student_id = $studentId 
            and is_deleted = $isDeleted ORDER BY guardian_id asc;";
            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
            $guardianNumber = 4;
            $temp = 0;
            $guardianId = 0;
            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                $temp++;
                if ($guardianNumber == $temp) {
                    $guardianId = $row['guardian_id'];
                }
            }
            return $guardianId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianThreeIdFromStudentId($studentId)
    {
        try {
            $isDeleted = 0;
            $queryListOfGuardians = "SELECT guardian_id FROM prime_guardians WHERE student_id = $studentId 
            and is_deleted = $isDeleted ORDER BY guardian_id asc;";
            $resultListOfGuardians = mysqli_query($this->con, $queryListOfGuardians);
            $guardianNumber = 3;
            $temp = 0;
            $guardianId = 0;
            while ($row = mysqli_fetch_array($resultListOfGuardians)) {
                $temp++;
                if ($guardianNumber == $temp) {
                    $guardianId = $row['guardian_id'];
                }
            }
            return $guardianId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianFirstNameFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_first_name FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianFirstName);
                $stmt->fetch();
                $stmt->close();
                return $guardianFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianMiddleNameFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_middle_name FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $guardianMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianLastNameFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_last_name FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianLastName);
                $stmt->fetch();
                $stmt->close();
                return $guardianLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianHasImageFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_has_image FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianHasImage);
                $stmt->fetch();
                $stmt->close();
                return $guardianHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianImageLinkFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_image_link FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianImageLink);
                $stmt->fetch();
                $stmt->close();
                return $guardianImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianAbbFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_abb FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianAbb);
                $stmt->fetch();
                $stmt->close();
                return $guardianAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianSkypeIdFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT skype_id FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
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

    public function getGuardianRelationshipFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT relationship FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($relationship);
                $stmt->fetch();
                $stmt->close();
                return $relationship;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianPhoneNumberFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_phone_number FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $guardianPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE prime_id = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianId);
                $stmt->fetch();
                $stmt->close();
                return $guardianId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserSubAccountTypeFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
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

    public function listOfAllGuardians($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();
            $student = new student();
            $course = new course();
            $classes = new classes();

            $responseListOfPrimeGuardians = array();
            $queryListOfPrimeGuardians = "select guardian_id, school_id, student_id, prime_id, user_sub_account_type,
            guardian_receive_sms_notification, guardian_app_activate, guardian_first_name, guardian_middle_name,
            guardian_last_name, guardian_abb, guardian_has_image, guardian_image_link, date_created
            from prime_guardians where is_deleted = $isDeleted order by date_created desc;";

            $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                $guardianId = $row['guardian_id'];
                $schoolId = $row['school_id'];
                $studentId = $row['student_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $guardianReceiveSmsNotification = $row['guardian_receive_sms_notification'];
                $guardianActivateApp = $row['guardian_app_activate'];

                $guardianFirstName = $row['guardian_first_name'];
                $guardianMiddleName = $row['guardian_middle_name'];
                $guardianLastName = $row['guardian_last_name'];
                $guardianAbb = $row['guardian_abb'];
                $guardianHasImage = $row['guardian_has_image'];
                $guardianImageLink = $row['guardian_image_link'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                $classId = $student->getClassIdFromStudentId($studentId);
                $courseYearId = $classes->getCourseYearIdFromClassId($classId);
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                $courseName = $course->getCourseTitleFromCourseId($courseId);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeGuardians, array(
                    '1' => $guardianId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $courseName . " " . $courseYearName,
                    '6' => $guardianFirstName . " " . $guardianMiddleName . " " . $guardianLastName,
                    '7' => $guardianAbb,
                    '8' => $guardianHasImage,
                    '9' => $guardianImageLink,
                    'a' => $guardianReceiveSmsNotification,
                    'b' => $guardianActivateApp,
                    'c' => $dateCreatedTag,

                    'd' => $studentName,
                    'e' => $studentUserSubAccountType,
                    'f' => $studentId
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

    public function listOfSchoolGuardians($isDeleted, $selectId)
    {
        try {
            $queryListOfPrimeStudents = "SELECT student_id, roll_number, school_class_id, 
            school_div_id, user_sub_account_type FROM prime_students where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY student_last_name ASC ;";

            $responseListOfPrimeGuardians = array();
            $responseListOfPrimeStudentsHeaders = array();

            $school = new school();
            $division = new division();
            $classes = new classes();
            $course = new course();
            $general = new general();
            $student = new student();
            $guardian = new guardian();

            if ($school->checkIfSchoolOffersMultipleCoursesFromSchoolId($selectId)) {
                /*Header is course name*/
                $queryListOfPrimeStudentsHeaders = "SELECT DISTINCT school_class_id FROM prime_students where is_deleted = $isDeleted 
                and school_id = $selectId ORDER BY date_created ASC ;";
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
                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $rollNumber = $row['roll_number'];
                    $schoolClassId = $row['school_class_id'];
                    $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolDivisionId = $row['school_div_id'];
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                    $schoolCourseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
                    $schoolCourseId = $course->getCourseIdFromCourseYearId($schoolCourseYearId);
                    $schoolCourseTitle = $course->getCourseTitleFromCourseId($schoolCourseId);
                    $studentHeaderType = $schoolCourseTitle;
                    $studentUserSubAccountType = $row['user_sub_account_type'];

                    $queryListOfPrimeGuardians = "SELECT guardian_id, user_sub_account_type, guardian_phone_number,
                    guardian_abb, guardian_has_image, guardian_image_link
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

                        $guardianName = $guardian->getGuardianNameFromGuardianId($guardianId);
                        array_push($responseListOfPrimeGuardians, array(
                            '1' => $guardianId,
                            '2' => $studentHeaderType,

                            '3' => $guardianName,
                            '4' => $guardianHasImage,
                            '5' => $guardianImageLink,
                            '6' => $guardianAbb,

                            '7' => $rollNumber,
                            '8' => $guardianUserSubAccountType,
                            '9' => $guardianPhoneNumber,

                            'a' => $schoolClassName,
                            'b' => $schoolDivisionName,
                            'c' => $schoolDivisionAbb,
                            'd' => $studentName,
                            'e' => $studentUserSubAccountType,
                            'f' => $studentId
                        ));
                    }
                }
            } else {
                /*Header is class name*/
                $queryListOfPrimeStudentsHeaders = "SELECT DISTINCT school_class_id FROM prime_students where is_deleted = $isDeleted 
                and school_id = $selectId ORDER BY date_created ASC ;";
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
                    $studentUserSubAccountType = $row['user_sub_account_type'];
                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $rollNumber = $row['roll_number'];
                    $schoolClassId = $row['school_class_id'];
                    $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolDivisionId = $row['school_div_id'];
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                    $studentHeaderType = $schoolClassName;

                    $queryListOfPrimeGuardians = "SELECT guardian_id, user_sub_account_type, guardian_phone_number,
                    guardian_abb, guardian_has_image, guardian_image_link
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

                        $guardianName = $guardian->getGuardianNameFromGuardianId($guardianId);
                        array_push($responseListOfPrimeGuardians, array(
                            '1' => $guardianId,
                            '2' => $studentHeaderType,

                            '3' => $guardianName,
                            '4' => $guardianHasImage,
                            '5' => $guardianImageLink,
                            '6' => $guardianAbb,

                            '7' => $rollNumber,
                            '8' => $guardianUserSubAccountType,
                            '9' => $guardianPhoneNumber,

                            'a' => $schoolClassName,
                            'b' => $schoolDivisionName,
                            'c' => $schoolDivisionAbb,
                            'd' => $studentName,
                            'e' => $studentUserSubAccountType,
                            'f' => $studentId
                        ));
                    }
                }
            }

            $key = '1';
            $responseListOfPrimeStudentsHeaders = $general->valSortAsc($responseListOfPrimeStudentsHeaders, $key);

            if (isset($responseListOfPrimeGuardians) && (isset($responseListOfPrimeStudentsHeaders))
            ) {
                $json = array('guardians' => $responseListOfPrimeGuardians,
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

    public function getGuardianAppActivateFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_app_activate FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianAppActivate);
                $stmt->fetch();
                $stmt->close();
                return $guardianAppActivate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianReceiveSmsNotificationFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_receive_sms_notification FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $guardianReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianEmailAddressFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_email_address FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $guardianEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianLocalAddressFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_local_address FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $guardianLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuardian($schoolId, $studentId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                                   $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber,
                                   $guardianUserSubAccountType, $guardianAbb, $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex,
                                   $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                   $guardianSkypeId, $guardianRelationship)
    {
        $user = new user();
        /* Check user exists from email */
        if ($user->userExistFromEmailId($guardianEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($guardianEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $guardianUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($guardianUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $guardianUserPrimeId);
                    $isGuardianOfStudent = 0;
                } else {
                    $isGuardianOfStudent = $user->getIsGuardianFromUserPrimeIdAndStudentId($guardianUserPrimeId, $studentId);
                }

                if ($isGuardianOfStudent > 0) {
                    /*Two guardians cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $guardianUserSubAccountType, $guardianUserSubAccountType, $guardianAbb,
                    $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianSex, $schoolId,
                    $guardianDateOfBirth, $guardianHasImage, $guardianImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $guardianUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $guardianFirstName . " " . $guardianMiddleName . " " . $guardianLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($guardianHasImage > 0) {
                $userGoogleProfilePic = $guardianImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($guardianEmailAddress, $name, $guardianPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)
            ) {
                $userId = $user->getUserIdFromEmailId($guardianEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $guardianUserSubAccountType, $guardianUserSubAccountType, $guardianAbb,
                    $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianSex, $schoolId,
                    $guardianDateOfBirth, $guardianHasImage, $guardianImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $guardianUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        $user->setSexFromUserPrimeId($guardianSex, $guardianUserPrimeId);

        /* Create Guardian */
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_guardians (prime_id, user_sub_account_type, school_id, 
            guardian_has_image, guardian_image_link, guardian_abb, guardian_first_name, guardian_middle_name, 
            guardian_last_name, guardian_email_address, guardian_phone_number, guardian_local_address,
            guardian_receive_sms_notification, guardian_app_activate,contacts_set,track_student_location,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, 
            date_created, date_modified,can_leave_feedback, student_id, skype_id, relationship) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $contactsSet = 0;
            $trackStudentLocation = 0;

            $stmt->bind_param("isiissssssssiiiiiiisssiiss",
                $guardianUserPrimeId, $guardianUserSubAccountType, $schoolId, $guardianHasImage, $guardianImageLink,
                $guardianAbb, $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianPhoneNumber,
                $guardianLocalAddress, $guardianReceiveSmsNotification, $guardianAppActivate, $contactsSet, $trackStudentLocation, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $canLeaveFeedback, $studentId,
                $guardianSkypeId, $guardianRelationship); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $guardianId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeGuardianSettings($guardianId);

                if ($guardianAppActivate > 0) {
                    $student = new student();
                    $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
                    $schoolClassId = $student->getSchoolClassIdFromStudentId($studentId);

                    $chat = new chat();
                    $chat->addFixedChatsGuardian($guardianId, $schoolClassId, $schoolDivId);

                    $contacts = new contacts();
                    $contacts->makeGuardianContacts($guardianUserPrimeId, $guardianId, $guardianUserSubAccountType);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInGuardianWelcomeSmsAndEmail($guardianId, $schoolId, $guardianUserPrimeId, $guardianUserSubAccountType,
                        $guardianFirstName, $guardianLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($guardianReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInGuardianSmsWelcomeSms($guardianId, $schoolId, $guardianUserPrimeId, $guardianUserSubAccountType,
                            $guardianFirstName, $guardianLastName, $schoolTitle);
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

    public function getGuardianNameFromGuardianId($guardianId)
    {
        try {
            $guardianFirstName = $this->getGuardianFirstNameFromGuardianId($guardianId);
            $guardianLastName = $this->getGuardianLastNameFromGuardianId($guardianId);
            $guardianMiddleName = substr($this->getGuardianMiddleNameFromGuardianId($guardianId), 0, 1);

            return $guardianFirstName . " " . $guardianMiddleName . " " . $guardianLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateGuardianWithGuardianId($guardianId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                                                 $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                                                 $guardianAbb, $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex, $isDeleted,
                                                 $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                                 $guardianSkypeId, $guardianRelationship)
    {
        try {
            $user = new user;
            $guardian = new guardian();

            $currentGuardianEmail = $this->getGuardianEmailAddressFromGuardianId($guardianId);
            $schoolId = $this->getSchoolIdFromGuardianId($guardianId);
            $studentId = $this->getStudentIdFromGuardianId($guardianId);

            $currentGuardianActivateApp = $this->getGuardianActivateAppFromGuardianId($guardianId);
            $currentGuardianReceiveSmsNotification = $this->getGuardianReceiveSmsNotificationFromGuardianId($guardianId);

            $currentGuardianIsDeleted = $this->getIsDeletedFromGuardianId($guardianId);
            if ($currentGuardianIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($guardian->setIsDeletedFromGuardianId($isDeleted, $guardianId)) {
                        $guardianUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($guardianUserPrimeId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            if (strcasecmp($currentGuardianEmail, $guardianEmailAddress) == 0) {
                $guardianUserPrimeId = $this->getGuardianUserPrimeIdFromGuardianId($guardianId);

                $currentGuardianSex = $user->getPrimeUserSex($guardianUserPrimeId);
                if (strcasecmp($currentGuardianSex, $guardianSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($guardianSex, $guardianUserPrimeId);
                }

                $stmt = $this->con->prepare("UPDATE prime_guardians SET user_sub_account_type = ?,
                guardian_has_image = ?,guardian_image_link = ?,guardian_abb = ?,guardian_first_name = ?,guardian_middle_name = ?,
                guardian_last_name = ?,guardian_email_address = ?,guardian_phone_number = ?,guardian_local_address = ?,guardian_receive_sms_notification = ?,
                guardian_app_activate = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, can_leave_feedback = ?, skype_id = ?, relationship = ? 
                WHERE prime_guardians.guardian_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("sissssssssiiiiississi", $guardianUserSubAccountType, $guardianHasImage, $guardianImageLink,
                    $guardianAbb, $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianPhoneNumber, $guardianLocalAddress,
                    $guardianReceiveSmsNotification, $guardianAppActivate, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                    $dateModified, $canLeaveFeedback, $guardianSkypeId, $guardianRelationship, $guardianId);
                if ($stmt->execute()) {
                    $stmt->close();

                    if ($currentGuardianActivateApp > 0) {
                        /* Do nothing */
                        if ($guardianAppActivate == 0) {
                            $contacts = new contacts();
                            $contacts->removeOldContacts($guardianId, $guardianUserPrimeId, $guardianUserSubAccountType);
                        }
                    } else {
                        if ($guardianAppActivate > 0) {
                            $contacts = new contacts();
                            $contacts->makeGuardianContacts($guardianUserPrimeId, $guardianId, $guardianUserSubAccountType);

                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInGuardianWelcomeSmsAndEmail($guardianId, $schoolId, $guardianUserPrimeId, $guardianUserSubAccountType,
                                $guardianFirstName, $guardianLastName, $schoolTitle);
                        }
                    }

                    if ($currentGuardianReceiveSmsNotification > 0) {
                        /* Do nothing */
                    } else {
                        if ($guardianReceiveSmsNotification > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInGuardianSmsWelcomeSms($guardianId, $schoolId, $guardianUserPrimeId, $guardianUserSubAccountType,
                                $guardianFirstName, $guardianLastName, $schoolTitle);
                        }
                    }

                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                if ($user->userExistFromEmailId($guardianEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($guardianEmailAddress);
                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        /* User is prime with this school*/
                        $guardianUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($guardianUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $guardianUserPrimeId);
                            $isGuardianOfStudent = 0;
                        } else {
                            $isGuardianOfStudent = $user->getIsGuardianFromUserPrimeIdAndStudentId($guardianUserPrimeId, $studentId);
                        }

                        if ($isGuardianOfStudent > 0) {
                            /*Two guardians cannot have the same email id*/
                            return false;
                        }else{
                            $this->setUserPrimeIdFromGuardianId($guardianUserPrimeId, $guardianId);
                            $this->setGuardianEmailAddressFromGuardianId($guardianEmailAddress, $guardianId);

                            if ($this->updateGuardianWithGuardianId($guardianId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                                $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                                $guardianAbb, $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex, $isDeleted,
                                $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianSkypeId, $guardianRelationship)) {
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
                        if ($user->createNonInitializedUserPrime($userId, $guardianUserSubAccountType, $guardianUserSubAccountType, $guardianAbb,
                            $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianSex, $schoolId, $guardianDateOfBirth,
                            $guardianHasImage, $guardianImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $guardianUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromGuardianId($guardianUserPrimeId, $guardianId);
                            $this->setGuardianEmailAddressFromGuardianId($guardianEmailAddress, $guardianId);

                            if ($this->updateGuardianWithGuardianId($guardianId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                                $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                                $guardianAbb, $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex, $isDeleted,
                                $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianSkypeId, $guardianRelationship)) {
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                } else {
                    $name = $guardianFirstName . " " . $guardianMiddleName . " " . $guardianLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($guardianHasImage > 0) {
                        $userGoogleProfilePic = $guardianImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($guardianEmailAddress, $name, $guardianPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)
                    ) {
                        $userId = $user->getUserIdFromEmailId($guardianEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $guardianUserSubAccountType, $guardianUserSubAccountType, $guardianAbb,
                            $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianSex, $schoolId, $guardianDateOfBirth,
                            $guardianHasImage, $guardianImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $guardianUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromGuardianId($guardianUserPrimeId, $guardianId);
                            $this->setGuardianEmailAddressFromGuardianId($guardianEmailAddress, $guardianId);

                            if ($this->updateGuardianWithGuardianId($guardianId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                                $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                                $guardianAbb, $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex, $isDeleted,
                                $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                $guardianSkypeId, $guardianRelationship)) {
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

    public function updateGuardianFromGuardianNumber($guardianNumber, $studentId, $guardianAppActivate, $guardianReceiveSmsNotification,
                                                     $guardianFirstName, $guardianMiddleName, $guardianLastName, $guardianEmailAddress,
                                                     $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType, $guardianAbb,
                                                     $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex, $isDeleted,
                                                     $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                                                     $guardianSkypeId, $guardianRelationship)
    {
        $guardianId = 0;
        $guardian = new guardian();

        switch ($guardianNumber) {
            case 0: {
                /* Do nothing */
            }
                break;

            case 1: {
                $guardianId = $guardian->getGuardianOneIdFromStudentId($studentId);
            }
                break;

            case 2: {
                $guardianId = $guardian->getGuardianTwoIdFromStudentId($studentId);
            }
                break;

            case 3: {
                $guardianId = $guardian->getGuardianThreeIdFromStudentId($studentId);
            }
                break;

            case 4: {
                $guardianId = $guardian->getGuardianFourIdFromStudentId($studentId);
            }
                break;
        }

        try {
            if($guardianId > 0){
                if($guardian->updateGuardianWithGuardianId($guardianId, $guardianAppActivate, $guardianReceiveSmsNotification, $guardianFirstName,
                    $guardianMiddleName, $guardianLastName, $guardianEmailAddress, $guardianLocalAddress, $guardianPhoneNumber, $guardianUserSubAccountType,
                    $guardianAbb, $guardianHasImage, $guardianImageLink, $guardianDateOfBirth, $guardianSex, $isDeleted,
                    $canLeaveFeedback, $userPrimeId, $userAccountId, $userSubAccountType,
                    $guardianSkypeId, $guardianRelationship)){
                    return true;
                }else{
                    return false;
                }
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGuardianIdFromUserPrimeIdAndStudentId($guardianUserPrimeId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE prime_id = ? AND student_id = ?;");
            $stmt->bind_param("ii", $guardianUserPrimeId, $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianId);
                $stmt->fetch();
                $stmt->close();
                return $guardianId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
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

    private function getGuardianActivateAppFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_app_activate FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianAppActivate);
                $stmt->fetch();
                $stmt->close();
                return $guardianAppActivate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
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

    private function setIsDeletedFromGuardianId($isDeleted, $guardianId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_guardians SET is_deleted = ?, 
            date_modified = ? WHERE guardian_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $guardianId);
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

    private function getGuardianUserPrimeIdFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeId);
                $stmt->fetch();
                $stmt->close();
                return $primeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUserPrimeIdFromGuardianId($guardianUserPrimeId, $guardianId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_guardians SET prime_id = ?, date_modified = ? WHERE guardian_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $guardianUserPrimeId, $dateModified, $guardianId);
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

    public function getIndividualGuardian($guardianId)
    {
        try {
            $queryListOfPrimeGuardians = "SELECT guardian_id, school_id,  student_id, prime_id, user_sub_account_type,
            is_deleted, guardian_receive_sms_notification, guardian_app_activate, can_leave_feedback, 
            guardian_first_name, guardian_middle_name, guardian_last_name, guardian_abb, guardian_has_image,
            guardian_image_link, guardian_phone_number, guardian_email_address, guardian_local_address,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, 
            date_created, date_modified, skype_id, relationship
            FROM prime_guardians where guardian_id = $guardianId LIMIT 1;";
            $responseListOfPrimeGuardians = array();
            $user = new user();
            $school = new school();
            $student = new student();
            $classes = new classes();
            $division = new division();

            $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                $guardianId = $row['guardian_id'];
                $schoolId = $row['school_id'];

                $studentId = $row['student_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $isDeleted = $row['is_deleted'];

                $guardianReceiveSmsNotification = $row['guardian_receive_sms_notification'];
                $guardianActivateApp = $row['guardian_app_activate'];
                $canLeaveFeedback = $row['can_leave_feedback'];

                $guardianFirstName = $row['guardian_first_name'];
                $guardianMiddleName = $row['guardian_middle_name'];
                $guardianLastName = $row['guardian_last_name'];
                $guardianAbb = $row['guardian_abb'];
                $guardianHasImage = $row['guardian_has_image'];
                $guardianImageLink = $row['guardian_image_link'];
                $guardianPhoneNumber = $row['guardian_phone_number'];
                $guardianEmailAddress = $row['guardian_email_address'];
                $guardianLocalAddress = $row['guardian_local_address'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $skypeId = $row['skype_id'];
                $relationship = $row['relationship'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    $schoolAbb = "";
                } else {
                    $schoolImageLink = "";
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                }


                $studentName = $this->getStudentIdFromGuardianId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                $schoolClassId = $student->getClassIdFromStudentId($studentId);
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolId);
                if ($classHasImage > 0) {
                    $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolId);
                    $classAbb = "";
                } else {
                    $classImageLink = "";
                    $classAbb = $classes->getClassAbbFromSchoolClassId($schoolId);
                }

                $schoolDivisionId = $student->getDivIdFromStudentId($studentId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolId);
                    $divisionAbb = "";
                } else {
                    $divisionImageLink = "";
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolId);
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);
                $guardianSex = $user->getPrimeUserSex($userPrimeId);

                $responseListOfPrimeGuardians = array(
                    '1' => $guardianId,

                    '2' => $schoolId,
                    '3' => $schoolName,
                    '4' => $schoolAbb,
                    '5' => $schoolHasImage,
                    '6' => $schoolImageLink,

                    '7' => $studentId,
                    '8' => $studentName,
                    '9' => $studentHasImage,
                    'a' => $studentUserSubAccountType,
                    'b' => $studentImageLink,
                    'c' => $studentAbb,

                    'd' => $schoolClassId,
                    'e' => $className,
                    'f' => $classAbb,
                    'g' => $classHasImage,
                    'h' => $classImageLink,

                    'i' => $schoolDivisionId,
                    'j' => $divisionName,
                    'k' => $divisionAbb,
                    'l' => $divisionHasImage,
                    'm' => $divisionImageLink,

                    'n' => $guardianFirstName,
                    'o' => $guardianMiddleName,
                    'p' => $guardianLastName,
                    'q' => $guardianAbb,
                    'r' => $guardianHasImage,
                    's' => $guardianImageLink,
                    't' => $guardianPhoneNumber,
                    'u' => $guardianEmailAddress,
                    'v' => $guardianLocalAddress,
                    'w' => $guardianSex,
                    'x' => $userSubAccountType,
                    'y' => $canLeaveFeedback,

                    'z' => $guardianReceiveSmsNotification,
                    'a1' => $guardianActivateApp,
                    'a2' => $isDeleted,

                    'a3' => $createdByUserName,
                    'a4' => $createdByUserHasImage,
                    'a5' => $createdByUserImageLink,
                    'a6' => $createdByUserAbb,
                    'a7' => $createdByUserAbb,
                    'a8' => $dateCreated,
                    'a9' => $dateModified,

                    'b1' => $skypeId,
                    'b2' => $relationship
                );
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

    public function getCanLeaveFeedbackFromGuardianId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT can_leave_feedback FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeGuardians($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE prime_id = ? 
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

    public function setContactsSetFromGuardianId($contactsSet, $guardianId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_guardians SET contacts_set = ?, date_modified = ? WHERE guardian_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $guardianId);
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

    private function getAppActivatedGuardianIdFromUserPrimeIdGuardianIdAndPosition($userPrimeId, $guardianId, $position)
    {
        try {
            $isDeleted = 0;
            $guardianAppActivate = 1;
            $iterator = 1;
            $returnGuardianId = 0;
            $queryListOfPrimeGuardians = "select guardian_id from prime_guardians where is_deleted = $isDeleted 
            and guardian_app_activate = $guardianAppActivate and prime_id = $userPrimeId order by date_created asc;";
            $resultListOfPrimeGuardians = mysqli_query($this->con, $queryListOfPrimeGuardians);
            while ($row = mysqli_fetch_array($resultListOfPrimeGuardians)) {
                $tempGuardianId = $row['guardian_id'];
                if ($tempGuardianId == $guardianId) {
                    /*Do nothing*/
                } else {
                    $iterator++;
                    if ($position == $iterator) {
                        $returnGuardianId = $tempGuardianId;
                    }
                }
            }
            return $returnGuardianId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setTrackStudentLocationFromGuardianId($trackStudentLocation, $guardianId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_guardians SET track_student_location = ?, 
            date_modified = ? WHERE guardian_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $trackStudentLocation, $dateModified, $guardianId);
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

    public function getTrackStudentLocationFromGuardianId($guardianId)
    {
        try {
            $stmt = $this->con->prepare("SELECT track_student_location FROM prime_guardians WHERE guardian_id = ?;");
            $stmt->bind_param("i", $guardianId);
            if ($stmt->execute()) {
                $stmt->bind_result($trackStudentLocation);
                $stmt->fetch();
                $stmt->close();
                return $trackStudentLocation;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setGuardianEmailAddressFromGuardianId($guardianEmailAddress, $guardianId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_guardians SET guardian_email_address = ?, 
            date_modified = ? WHERE guardian_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $guardianEmailAddress, $dateModified, $guardianId);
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

