<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class medicalEmergency
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'classes.php';
        require_once 'division.php';
        require_once 'school.php';
        require_once 'user.php';
        require_once 'employees.php';
        require_once 'teacher.php';
        require_once 'staff.php';
        require_once 'principal.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createUpdateStudentDetailsMedicalEmergency($studentId, $familyDoctorName, $familyDoctorPhoneNumber,
                                                               $bloodGroup, $allergies, $specialNeeds){
        try {
            if($this->studentExistsInMedicalEmergency($studentId)){
                $medicalEmergencyStudentId = $this->getMedicalEmergencyStudentIdFromStudentId($studentId);
                /* Update */
                try {
                    $stmt = $this->con->prepare("UPDATE medical_emergency_students SET family_doctor_name = ?, family_doctor_phone_number = ?, blood_group = ?,
                    allergies = ?,special_needs = ?,date_modified = ? WHERE medical_emergency_students.medical_emergency_student_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("ssssssi", $familyDoctorName, $familyDoctorPhoneNumber, $bloodGroup, $allergies,
                        $specialNeeds, $dateModified, $medicalEmergencyStudentId);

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
            }else{
                /* Create */
                try {
                    $stmt = $this->con->prepare("INSERT INTO medical_emergency_students (student_id, family_doctor_name, family_doctor_phone_number,blood_group,
                    allergies,special_needs,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    
                    $stmt->bind_param("isssssss",$studentId, $familyDoctorName, $familyDoctorPhoneNumber,
                        $bloodGroup, $allergies, $specialNeeds , $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createUpdateEmployeeDetailsMedicalEmergency($employeeId, $familyDoctorName, $familyDoctorPhoneNumber,
                                                                $bloodGroup, $allergies, $specialNeeds, $emergencyContactName, $emergencyContactNumber){
        try {
            if($this->employeeExistsInMedicalEmergency($employeeId)){
                $medicalEmergencyEmployeeId = $this->getMedicalEmergencyEmployeeIdFromEmployeeId($employeeId);
                /* Update */
                try {
                    $stmt = $this->con->prepare("UPDATE medical_emergency_employees SET family_doctor_name = ?, family_doctor_phone_number = ?, blood_group = ?,
                    allergies = ?,special_needs = ?,emergency_contact_name = ?,emergency_contact_phone_number = ?,date_modified = ? 
                    WHERE medical_emergency_employees.medical_emergency_employee_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("ssssssssi", $familyDoctorName, $familyDoctorPhoneNumber, $bloodGroup, $allergies,
                        $specialNeeds,$emergencyContactName, $emergencyContactNumber, $dateModified, $medicalEmergencyEmployeeId);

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
            }else{
                /* Create */
                try {
                    $stmt = $this->con->prepare("INSERT INTO medical_emergency_employees (employee_id, family_doctor_name, family_doctor_phone_number,blood_group,
                    allergies,special_needs,emergency_contact_name,emergency_contact_phone_number,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();

                    $stmt->bind_param("isssssssss",$employeeId, $familyDoctorName, $familyDoctorPhoneNumber,
                        $bloodGroup, $allergies, $specialNeeds ,$emergencyContactName, $emergencyContactNumber, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function listOfTeacherMedicalEmergency($userAccountId)
    {
        /* School div teachers */
        try {
            $student = new student();
            $guardian = new guardian();
            $classes = new classes();
            $division = new division();
            $school = new school();

            $isDeleted = 0;
            $queryListOfSchoolDiv = "SELECT school_div_id FROM school_div_teachers where teacher_id = $userAccountId 
            and is_deleted = $isDeleted;";
            $resultListOfSchoolDiv = mysqli_query($this->con, $queryListOfSchoolDiv);
            $responseListOfStudentsMedicalEmergency = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolDiv)) {
                $schoolDivId = $row['school_div_id'];

                $queryListOfStudentsSchoolDiv = "SELECT student_id FROM prime_students where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                $resultListOfStudentsSchoolDiv = mysqli_query($this->con, $queryListOfStudentsSchoolDiv);

                while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDiv)) {
                    $studentId = $row['student_id'];
                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                    $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    $studentClassId = $student->getClassIdFromStudentId($studentId);
                    $studentClassName = $classes->getClassNameFromSchoolClassId($studentClassId);
                    $studentDivId = $student->getDivIdFromStudentId($studentId);
                    $studentDivName = $division->getDivisionNameFromSchoolDivisionId($studentDivId);
                    $studentNumberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                    $studentBloodGroup = $this->getStudentBloodGroupFromStudentId($studentId);
                    $studentAllergies = $this->getStudentAllergiesFromStudentId($studentId);
                    $studentSpecialRequirement = $this->getStudentSpecialRequirementsFromStudentId($studentId);
                    $studentFamilyDoctorName = $this->getStudentFamilyDoctorNameFromStudentId($studentId);
                    $studentFamilyDoctorPhoneNumber = $this->getStudentFamilyDoctorPhoneNumberFromStudentId($studentId);
                    $schoolId = $student->getSchoolIdFromStudentId($studentId);
                    $studentSchoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                    $studentSchoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                    switch($studentNumberOfGuardians){
                        case 0:{
                            $guardianOneId = 0;
                            $guardianTwoId = 0;
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = "";
                            $guardianTwoName = "";
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = 0;
                            $guardianTwoHasImage = 0;
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = "";
                            $guardianTwoImageLink = "";
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = "";
                            $guardianTwoAbb = "";
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = "";
                            $guardianTwoPhoneNumber = "";
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";
                        }break;

                        case 1:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = 0;
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = "";
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = 0;
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = "";
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = "";
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = "";
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";
                        }break;

                        case 2:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";
                        }break;

                        case 3:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                            $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                            $guardianFourId = 0;

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                            $guardianThreeName = $guardian->getGuardianNameFromGuardianId($guardianThreeId);
                            $guardianFourName = "";

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                            $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                            $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                            $guardianFourImageLink = "";

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                            $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                            $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                            $guardianFourPhoneNumber = "";
                        }break;

                        case 4:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                            $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                            $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                            $guardianThreeName = $guardian->getGuardianNameFromGuardianId($guardianThreeId);
                            $guardianFourName = $guardian->getGuardianNameFromGuardianId($guardianFourId);

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                            $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                            $guardianFourHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianFourId);

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                            $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                            $guardianFourImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianFourId);

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                            $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                            $guardianFourAbb = $guardian->getGuardianAbbFromGuardianId($guardianFourId);

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                            $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                            $guardianFourPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianFourId);
                        }break;

                        default:{
                            $guardianOneId = 0;
                            $guardianTwoId = 0;
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = "";
                            $guardianTwoName = "";
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = 0;
                            $guardianTwoHasImage = 0;
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = "";
                            $guardianTwoImageLink = "";
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = "";
                            $guardianTwoAbb = "";
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = "";
                            $guardianTwoPhoneNumber = "";
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";
                        }break;
                    }

                    array_push($responseListOfStudentsMedicalEmergency, array(
                        'medical_emergency_student_id' => $studentId,
                        'medical_emergency_user_name' => $studentName,
                        'medical_emergency_user_sub_account_type' => $studentUserSubAccountType,
                        'medical_emergency_user_has_image' => $studentHasImage,
                        'medical_emergency_user_image_link' => $studentImageLink,
                        'medical_emergency_user_abb' => $studentAbb,
                        'medical_emergency_class_id' => $studentClassId,
                        'medical_emergency_class_name' => $studentClassName,
                        'medical_emergency_division_id' => $studentDivId,
                        'medical_emergency_division_name' => $studentDivName,
                        'medical_emergency_roll_number' => $studentRollNumber,
                        'medical_emergency_number_of_guardians' => $studentNumberOfGuardians,
                        'medical_emergency_guardian_id_1' => $guardianOneId,
                        'medical_emergency_guardian_id_2' => $guardianTwoId,
                        'medical_emergency_guardian_id_3' => $guardianThreeId,
                        'medical_emergency_guardian_id_4' => $guardianFourId,
                        'medical_emergency_guardian_one_name' => $guardianOneName,
                        'medical_emergency_guardian_one_has_image' => $guardianOneHasImage,
                        'medical_emergency_guardian_one_image_link' => $guardianOneImageLink,
                        'medical_emergency_guardian_one_phone_number' => $guardianOnePhoneNumber,
                        'medical_emergency_guardian_one_abb' => $guardianOneAbb,
                        'medical_emergency_guardian_two_name' => $guardianTwoName,
                        'medical_emergency_guardian_two_has_image' => $guardianTwoHasImage,
                        'medical_emergency_guardian_two_image_link' => $guardianTwoImageLink,
                        'medical_emergency_guardian_two_phone_number' => $guardianTwoPhoneNumber,
                        'medical_emergency_guardian_two_abb' => $guardianTwoAbb,
                        'medical_emergency_guardian_three_name' => $guardianThreeName,
                        'medical_emergency_guardian_three_has_image' => $guardianThreeHasImage,
                        'medical_emergency_guardian_three_image_link' => $guardianThreeImageLink,
                        'medical_emergency_guardian_three_phone_number' => $guardianThreePhoneNumber,
                        'medical_emergency_guardian_three_abb' => $guardianThreeAbb,
                        'medical_emergency_guardian_four_name' => $guardianFourName,
                        'medical_emergency_guardian_four_has_image' => $guardianFourHasImage,
                        'medical_emergency_guardian_four_image_link' => $guardianFourImageLink,
                        'medical_emergency_guardian_four_phone_number' => $guardianFourPhoneNumber,
                        'medical_emergency_guardian_four_abb' => $guardianFourAbb,
                        'medical_emergency_blood_group' => $studentBloodGroup,
                        'medical_emergency_allergies' => $studentAllergies,
                        'medical_emergency_special_requirements' => $studentSpecialRequirement,
                        'medical_emergency_family_doctor_name' => $studentFamilyDoctorName,
                        'medical_emergency_family_doctor_phone_number' => $studentFamilyDoctorPhoneNumber,
                        'medical_emergency_school_doctor_name' => $studentSchoolDoctorName,
                        'medical_emergency_school_doctor_phone_number' => $studentSchoolDoctorPhoneNumber
                    ));
                }
            }

            if (isset($responseListOfStudentsMedicalEmergency)) {
                $json = array('list_of_students_medical_emergency' => $responseListOfStudentsMedicalEmergency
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

    public function listOfHrStaffMedicalEmergency($userPrimeId)
    {
        /* School div teachers */
        try {
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);

            $isDeleted = 0;
            $queryListOfSchoolEmployees = "SELECT * FROM employees where school_id = $schoolId and is_deleted = $isDeleted;";
            $resultListOfSchoolEmployees = mysqli_query($this->con, $queryListOfSchoolEmployees);
            $responseListOfStaffMedicalEmergency = array();
            $responseListOfTeachersMedicalEmergency = array();
            $responseListOfPrincipalsMedicalEmergency = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolEmployees)) {
                $employeeId = $row['employee_id'];
                $employeeUserPrimeId = $row['user_prime_id'];
                $employeeUserAccountId = $row['user_account_id'];
                $employeeUserSubAccountType = $row['user_sub_account_type'];
                $employeeUserName = $user->getOfficialUserName($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeUserHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeUserImageLink = $user->getOfficialUserPic($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeUserAbb = $user->getOfficialUserAbb($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeFamilyDoctorName = $this->getFamilyDoctorNameFromEmployeeId($employeeId);
                $employeeFamilyDoctorPhoneNumber = $this->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                $employeeBloodGroup = $this->getBloodGroupFromEmployeeId($employeeId);
                $employeeAllergies = $this->getAllergiesFromEmployeeId($employeeId);
                $employeeSpecialNeeds = $this->getSpecialNeedsFromEmployeeId($employeeId);
                $employeeEmergencyContactName = $this->getEmergencyContactNameFromEmployeeId($employeeId);
                $employeeEmergencyContactPhoneNumber = $this->getEmergencyContactPhoneNumberFromEmployeeId($employeeId);
                $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                switch($userAccountType){
                    case "staff":{
                        array_push($responseListOfStaffMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;

                    case "teacher":{
                        array_push($responseListOfTeachersMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;

                    case "principal":{
                        array_push($responseListOfPrincipalsMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;

                    default:{
                        array_push($responseListOfStaffMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;
                }

            }
            if (isset($responseListOfStaffMedicalEmergency) &&
                isset($responseListOfPrincipalsMedicalEmergency) &&
                isset($responseListOfTeachersMedicalEmergency)
            ) {
                $json = array('list_of_staff_medical_emergency' => $responseListOfStaffMedicalEmergency,
                    'list_of_principals_medical_emergency' => $responseListOfPrincipalsMedicalEmergency,
                    'list_of_teachers_medical_emergency' => $responseListOfTeachersMedicalEmergency,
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

    public function listOfSchoolMedicalEmergency($userPrimeId)
    {
        try {
            $student = new student();
            $guardian = new guardian();
            $classes = new classes();
            $division = new division();
            $user = new user();
            $school = new school();
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);

            $isDeleted = 0;
            $queryListOfSchoolEmployees = "SELECT * FROM employees where school_id = $schoolId and is_deleted = $isDeleted;";
            $queryListOfSchoolDiv = "SELECT * FROM prime_students where school_id = $schoolId 
            and is_deleted = $isDeleted;";
            $resultListOfSchoolEmployees = mysqli_query($this->con, $queryListOfSchoolEmployees);
            $resultListOfSchoolDiv = mysqli_query($this->con, $queryListOfSchoolDiv);
            $responseListOfStudentsMedicalEmergency = array();
            $responseListOfStaffMedicalEmergency = array();
            $responseListOfTeachersMedicalEmergency = array();
            $responseListOfPrincipalsMedicalEmergency = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDiv)) {
                $studentId = $row['student_id'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentUserSubAccountType = $row['user_sub_account_type'];
                $studentHasImage = $row['student_has_image'];
                $studentImageLink = $row['student_image_link'];
                $studentAbb = $row['student_abb'];
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentClassId = $row['school_class_id'];
                $studentClassName = $classes->getClassNameFromSchoolClassId($studentClassId);
                $studentDivId = $row['school_div_id'];
                $studentDivName = $division->getDivisionNameFromSchoolDivisionId($studentDivId);
                $studentNumberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                $studentBloodGroup = $this->getStudentBloodGroupFromStudentId($studentId);
                $studentAllergies = $this->getStudentAllergiesFromStudentId($studentId);
                $studentSpecialRequirement = $this->getStudentSpecialRequirementsFromStudentId($studentId);
                $studentFamilyDoctorName = $this->getStudentFamilyDoctorNameFromStudentId($studentId);
                $studentFamilyDoctorPhoneNumber = $this->getStudentFamilyDoctorPhoneNumberFromStudentId($studentId);
                $schoolId = $student->getSchoolIdFromStudentId($studentId);
                $studentSchoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $studentSchoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                switch($studentNumberOfGuardians){
                    case 0:{
                        $guardianOneId = 0;
                        $guardianTwoId = 0;
                        $guardianThreeId = 0;
                        $guardianFourId = 0;

                        $guardianOneName = "";
                        $guardianTwoName = "";
                        $guardianThreeName = "";
                        $guardianFourName = "";

                        $guardianOneHasImage = 0;
                        $guardianTwoHasImage = 0;
                        $guardianThreeHasImage = 0;
                        $guardianFourHasImage = 0;

                        $guardianOneImageLink = "";
                        $guardianTwoImageLink = "";
                        $guardianThreeImageLink = "";
                        $guardianFourImageLink = "";

                        $guardianOneAbb = "";
                        $guardianTwoAbb = "";
                        $guardianThreeAbb = "";
                        $guardianFourAbb = "";

                        $guardianOnePhoneNumber = "";
                        $guardianTwoPhoneNumber = "";
                        $guardianThreePhoneNumber = "";
                        $guardianFourPhoneNumber = "";
                    }break;

                    case 1:{
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianTwoId = 0;
                        $guardianThreeId = 0;
                        $guardianFourId = 0;

                        $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                        $guardianTwoName = "";
                        $guardianThreeName = "";
                        $guardianFourName = "";

                        $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                        $guardianTwoHasImage = 0;
                        $guardianThreeHasImage = 0;
                        $guardianFourHasImage = 0;

                        $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                        $guardianTwoImageLink = "";
                        $guardianThreeImageLink = "";
                        $guardianFourImageLink = "";

                        $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                        $guardianTwoAbb = "";
                        $guardianThreeAbb = "";
                        $guardianFourAbb = "";

                        $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                        $guardianTwoPhoneNumber = "";
                        $guardianThreePhoneNumber = "";
                        $guardianFourPhoneNumber = "";
                    }break;

                    case 2:{
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianThreeId = 0;
                        $guardianFourId = 0;

                        $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                        $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                        $guardianThreeName = "";
                        $guardianFourName = "";

                        $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                        $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                        $guardianThreeHasImage = 0;
                        $guardianFourHasImage = 0;

                        $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                        $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                        $guardianThreeImageLink = "";
                        $guardianFourImageLink = "";

                        $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                        $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                        $guardianThreeAbb = "";
                        $guardianFourAbb = "";

                        $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                        $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                        $guardianThreePhoneNumber = "";
                        $guardianFourPhoneNumber = "";
                    }break;

                    case 3:{
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianFourId = 0;

                        $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                        $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                        $guardianThreeName = $guardian->getGuardianNameFromGuardianId($guardianThreeId);
                        $guardianFourName = "";

                        $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                        $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                        $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                        $guardianFourHasImage = 0;

                        $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                        $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                        $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                        $guardianFourImageLink = "";

                        $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                        $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                        $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                        $guardianFourAbb = "";

                        $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                        $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                        $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                        $guardianFourPhoneNumber = "";
                    }break;

                    case 4:{
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);

                        $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                        $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                        $guardianThreeName = $guardian->getGuardianNameFromGuardianId($guardianThreeId);
                        $guardianFourName = $guardian->getGuardianNameFromGuardianId($guardianFourId);

                        $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                        $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                        $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                        $guardianFourHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianFourId);

                        $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                        $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                        $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                        $guardianFourImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianFourId);

                        $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                        $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                        $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                        $guardianFourAbb = $guardian->getGuardianAbbFromGuardianId($guardianFourId);

                        $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                        $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                        $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                        $guardianFourPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianFourId);
                    }break;

                    default:{
                        $guardianOneId = 0;
                        $guardianTwoId = 0;
                        $guardianThreeId = 0;
                        $guardianFourId = 0;

                        $guardianOneName = "";
                        $guardianTwoName = "";
                        $guardianThreeName = "";
                        $guardianFourName = "";

                        $guardianOneHasImage = 0;
                        $guardianTwoHasImage = 0;
                        $guardianThreeHasImage = 0;
                        $guardianFourHasImage = 0;

                        $guardianOneImageLink = "";
                        $guardianTwoImageLink = "";
                        $guardianThreeImageLink = "";
                        $guardianFourImageLink = "";

                        $guardianOneAbb = "";
                        $guardianTwoAbb = "";
                        $guardianThreeAbb = "";
                        $guardianFourAbb = "";

                        $guardianOnePhoneNumber = "";
                        $guardianTwoPhoneNumber = "";
                        $guardianThreePhoneNumber = "";
                        $guardianFourPhoneNumber = "";
                    }break;
                }

                array_push($responseListOfStudentsMedicalEmergency, array(
                    'medical_emergency_student_id' => $studentId,
                    'medical_emergency_user_name' => $studentName,
                    'medical_emergency_user_sub_account_type' => $studentUserSubAccountType,
                    'medical_emergency_user_has_image' => $studentHasImage,
                    'medical_emergency_user_image_link' => $studentImageLink,
                    'medical_emergency_user_abb' => $studentAbb,
                    'medical_emergency_class_id' => $studentClassId,
                    'medical_emergency_class_name' => $studentClassName,
                    'medical_emergency_division_id' => $studentDivId,
                    'medical_emergency_division_name' => $studentDivName,
                    'medical_emergency_roll_number' => $studentRollNumber,
                    'medical_emergency_number_of_guardians' => $studentNumberOfGuardians,
                    'medical_emergency_guardian_id_1' => $guardianOneId,
                    'medical_emergency_guardian_id_2' => $guardianTwoId,
                    'medical_emergency_guardian_id_3' => $guardianThreeId,
                    'medical_emergency_guardian_id_4' => $guardianFourId,
                    'medical_emergency_guardian_one_name' => $guardianOneName,
                    'medical_emergency_guardian_one_has_image' => $guardianOneHasImage,
                    'medical_emergency_guardian_one_image_link' => $guardianOneImageLink,
                    'medical_emergency_guardian_one_phone_number' => $guardianOnePhoneNumber,
                    'medical_emergency_guardian_one_abb' => $guardianOneAbb,
                    'medical_emergency_guardian_two_name' => $guardianTwoName,
                    'medical_emergency_guardian_two_has_image' => $guardianTwoHasImage,
                    'medical_emergency_guardian_two_image_link' => $guardianTwoImageLink,
                    'medical_emergency_guardian_two_phone_number' => $guardianTwoPhoneNumber,
                    'medical_emergency_guardian_two_abb' => $guardianTwoAbb,
                    'medical_emergency_guardian_three_name' => $guardianThreeName,
                    'medical_emergency_guardian_three_has_image' => $guardianThreeHasImage,
                    'medical_emergency_guardian_three_image_link' => $guardianThreeImageLink,
                    'medical_emergency_guardian_three_phone_number' => $guardianThreePhoneNumber,
                    'medical_emergency_guardian_three_abb' => $guardianThreeAbb,
                    'medical_emergency_guardian_four_name' => $guardianFourName,
                    'medical_emergency_guardian_four_has_image' => $guardianFourHasImage,
                    'medical_emergency_guardian_four_image_link' => $guardianFourImageLink,
                    'medical_emergency_guardian_four_phone_number' => $guardianFourPhoneNumber,
                    'medical_emergency_guardian_four_abb' => $guardianFourAbb,
                    'medical_emergency_blood_group' => $studentBloodGroup,
                    'medical_emergency_allergies' => $studentAllergies,
                    'medical_emergency_special_requirements' => $studentSpecialRequirement,
                    'medical_emergency_family_doctor_name' => $studentFamilyDoctorName,
                    'medical_emergency_family_doctor_phone_number' => $studentFamilyDoctorPhoneNumber,
                    'medical_emergency_school_doctor_name' => $studentSchoolDoctorName,
                    'medical_emergency_school_doctor_phone_number' => $studentSchoolDoctorPhoneNumber
                ));
            }

            while ($row = mysqli_fetch_array($resultListOfSchoolEmployees)) {
                $employeeId = $row['employee_id'];
                $employeeUserPrimeId = $row['user_prime_id'];
                $employeeUserAccountId = $row['user_account_id'];
                $employeeUserSubAccountType = $row['user_sub_account_type'];
                $employeeUserName = $user->getOfficialUserName($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeUserHasImage = $user->getOfficialUserHasPic($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeUserImageLink = $user->getOfficialUserPic($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeUserAbb = $user->getOfficialUserAbb($employeeUserPrimeId,$employeeUserAccountId,$employeeUserSubAccountType);
                $employeeFamilyDoctorName = $this->getFamilyDoctorNameFromEmployeeId($employeeId);
                $employeeFamilyDoctorPhoneNumber = $this->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                $employeeBloodGroup = $this->getBloodGroupFromEmployeeId($employeeId);
                $employeeAllergies = $this->getAllergiesFromEmployeeId($employeeId);
                $employeeSpecialNeeds = $this->getSpecialNeedsFromEmployeeId($employeeId);
                $employeeEmergencyContactName = $this->getEmergencyContactNameFromEmployeeId($employeeId);
                $employeeEmergencyContactPhoneNumber = $this->getEmergencyContactPhoneNumberFromEmployeeId($employeeId);
                $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);
                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($employeeUserSubAccountType);

                switch($userAccountType){
                    case "staff":{
                        array_push($responseListOfStaffMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;

                    case "teacher":{
                        array_push($responseListOfTeachersMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;

                    case "principal":{
                        array_push($responseListOfPrincipalsMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;

                    default:{
                        array_push($responseListOfStaffMedicalEmergency, array(
                            'medical_emergency_employee_id' => $employeeId,
                            'medical_emergency_user_prime_id' => $employeeUserPrimeId,
                            'medical_emergency_user_account_id' => $employeeUserAccountId,
                            'medical_emergency_user_sub_account_type' => $employeeUserSubAccountType,
                            'medical_emergency_user_name' => $employeeUserName,
                            'medical_emergency_user_abb' => $employeeUserAbb,
                            'medical_emergency_user_has_image' => $employeeUserHasImage,
                            'medical_emergency_user_image_link' => $employeeUserImageLink,
                            'medical_emergency_family_doctor_name' => $employeeFamilyDoctorName,
                            'medical_emergency_family_doctor_phone_number' => $employeeFamilyDoctorPhoneNumber,
                            'medical_emergency_blood_group' => $employeeBloodGroup,
                            'medical_emergency_allergies' => $employeeAllergies,
                            'medical_emergency_special_requirements' => $employeeSpecialNeeds,
                            'medical_emergency_contact_name' => $employeeEmergencyContactName,
                            'medical_emergency_contact_phone_number' => $employeeEmergencyContactPhoneNumber,
                            'medical_emergency_school_doctor_name' => $schoolDoctorName,
                            'medical_emergency_school_doctor_phone_number' => $schoolDoctorPhoneNumber
                        ));
                    }break;
                }

            }

            if (isset($responseListOfStaffMedicalEmergency) &&
                isset($responseListOfPrincipalsMedicalEmergency) &&
                isset($responseListOfStudentsMedicalEmergency) &&
                isset($responseListOfTeachersMedicalEmergency)
            ) {
                $json = array('list_of_staff_medical_emergency' => $responseListOfStaffMedicalEmergency,
                    'list_of_principals_medical_emergency' => $responseListOfPrincipalsMedicalEmergency,
                    'list_of_teachers_medical_emergency' => $responseListOfTeachersMedicalEmergency,
                    'list_of_students_medical_emergency' => $responseListOfStudentsMedicalEmergency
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

    public function getStudentAllergiesFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT allergies FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($allergies);
                $stmt->fetch();
                $stmt->close();
                return $allergies;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentSpecialRequirementsFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT special_needs FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($specialNeeds);
                $stmt->fetch();
                $stmt->close();
                return $specialNeeds;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentFamilyDoctorNameFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT family_doctor_name FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($familyDoctorName);
                $stmt->fetch();
                $stmt->close();
                return $familyDoctorName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentFamilyDoctorPhoneNumberFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT family_doctor_phone_number FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($familyDoctorPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $familyDoctorPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function getFamilyDoctorNameFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT family_doctor_name FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($familyDoctorName);
                $stmt->fetch();
                $stmt->close();
                return $familyDoctorName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFamilyDoctorPhoneNumberFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT family_doctor_phone_number FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($familyDoctorPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $familyDoctorPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getBloodGroupFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT blood_group FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($bloodGroup);
                $stmt->fetch();
                $stmt->close();
                return $bloodGroup;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAllergiesFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT allergies FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($allergies);
                $stmt->fetch();
                $stmt->close();
                return $allergies;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSpecialNeedsFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT special_needs FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($specialNeeds);
                $stmt->fetch();
                $stmt->close();
                return $specialNeeds;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmergencyContactNameFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT emergency_contact_name FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($emergencyContactName);
                $stmt->fetch();
                $stmt->close();
                return $emergencyContactName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEmergencyContactPhoneNumberFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT emergency_contact_phone_number FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($emergencyContactPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $emergencyContactPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentBloodGroupFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT blood_group FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($bloodGroup);
                $stmt->fetch();
                $stmt->close();
                return $bloodGroup;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function detailsMedicalEmergency($schoolId, $emergencyUserAccountId, $emergencyUserSubAccountType)
    {
        $user = new user();
        $student = new student();
        $classes = new classes();
        $division = new division();
        $guardian = new guardian();
        $school = new school();
        $employees = new employees();
        $teacher = new teacher();
        $staff = new staff();
        $principal = new principal();

        $responseUserMedicalEmergency = array();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($emergencyUserSubAccountType);

        switch ($userAccountType){
            case "student":{
                $queryListOfStudentsSchoolDiv = "SELECT student_id, student_local_address, student_phone_number,
                date_of_birth, student_email_address FROM prime_students where student_id = $emergencyUserAccountId;";
                $resultListOfStudentsSchoolDiv = mysqli_query($this->con, $queryListOfStudentsSchoolDiv);
                while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDiv)) {
                    $studentId = $row['student_id'];
                    $studentLocalAddress = $row['student_local_address'];
                    $studentPhoneNumber = $row['student_phone_number'];
                    $studentDateOfBirth = $row['date_of_birth'];
                    $studentEmailId = $row['student_email_address'];

                    $studentClassId = $student->getClassIdFromStudentId($studentId);
                    $studentClassName = $classes->getClassNameFromSchoolClassId($studentClassId);
                    $studentDivId = $student->getDivIdFromStudentId($studentId);
                    $studentDivName = $division->getDivisionNameFromSchoolDivisionId($studentDivId);
                    $studentNumberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                    $studentBloodGroup = $this->getStudentBloodGroupFromStudentId($studentId);
                    $studentAllergies = $this->getStudentAllergiesFromStudentId($studentId);
                    $studentSpecialRequirement = $this->getStudentSpecialRequirementsFromStudentId($studentId);
                    $studentFamilyDoctorName = $this->getStudentFamilyDoctorNameFromStudentId($studentId);
                    $studentFamilyDoctorPhoneNumber = $this->getStudentFamilyDoctorPhoneNumberFromStudentId($studentId);
                    $schoolId = $student->getSchoolIdFromStudentId($studentId);
                    $studentSchoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                    $studentSchoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                    $studentDateOfBirth = new DateTime($studentDateOfBirth);
                    $studentDateOfBirth = $studentDateOfBirth->format('jS F Y');

                    switch($studentNumberOfGuardians){
                        case 0:{
                            $guardianOneId = 0;
                            $guardianTwoId = 0;
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = "";
                            $guardianTwoName = "";
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = 0;
                            $guardianTwoHasImage = 0;
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = "";
                            $guardianTwoImageLink = "";
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = "";
                            $guardianTwoAbb = "";
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = "";
                            $guardianTwoPhoneNumber = "";
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";

                            $guardianOneUserPrimeId = 0;
                            $guardianTwoUserPrimeId = 0;
                            $guardianThreeUserPrimeId = 0;
                            $guardianFourUserPrimeId = 0;

                            $guardianOneUserSubAccountType = "";
                            $guardianTwoUserSubAccountType = "";
                            $guardianThreeUserSubAccountType = "";
                            $guardianFourUserSubAccountType = "";

                            $guardianOneEmail = "";
                            $guardianTwoEmail = "";
                            $guardianThreeEmail = "";
                            $guardianFourEmail = "";

                            $guardianOneUserLastSeen = "";
                            $guardianTwoUserLastSeen = "";
                            $guardianThreeUserLastSeen = "";
                            $guardianFourUserLastSeen = "";

                            $guardianOneUserOnline = 0;
                            $guardianTwoUserOnline = 0;
                            $guardianThreeUserOnline = 0;
                            $guardianFourUserOnline = 0;
                        }break;

                        case 1:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = 0;
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = "";
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = 0;
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = "";
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = "";
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = "";
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";

                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianTwoUserPrimeId = 0;
                            $guardianThreeUserPrimeId = 0;
                            $guardianFourUserPrimeId = 0;

                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);
                            $guardianTwoUserSubAccountType = "";
                            $guardianThreeUserSubAccountType = "";
                            $guardianFourUserSubAccountType = "";

                            $guardianOneEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianOneId);
                            $guardianTwoEmail = "";
                            $guardianThreeEmail = "";
                            $guardianFourEmail = "";

                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            
                            
                            $guardianOneUserOnline = $user->getUserOnlineFromUserId($guardianOneUserId);
                            $guardianTwoUserOnline = 0;
                            $guardianThreeUserOnline = 0;
                            $guardianFourUserOnline = 0;

                            if($guardianOneUserOnline > 0){
                                $guardianOneUserLastSeen = "";
                            }else{
                                $guardianOneUserLastSeen = $user->getUserLastSeen($guardianOneUserId);
                            }

                            $guardianTwoUserLastSeen = "";
                            $guardianThreeUserLastSeen = "";
                            $guardianFourUserLastSeen = "";
                        }break;

                        case 2:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";

                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianThreeUserPrimeId = 0;
                            $guardianFourUserPrimeId = 0;

                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);
                            $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);
                            $guardianThreeUserSubAccountType = "";
                            $guardianFourUserSubAccountType = "";

                            $guardianOneEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianOneId);
                            $guardianTwoEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianTwoId);
                            $guardianThreeEmail = "";
                            $guardianFourEmail = "";

                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                            

                            $guardianOneUserOnline = $user->getUserOnlineFromUserId($guardianOneUserId);
                            $guardianTwoUserOnline = $user->getUserOnlineFromUserId($guardianTwoUserId);
                            $guardianThreeUserOnline = 0;
                            $guardianFourUserOnline = 0;

                            if($guardianOneUserOnline > 0){
                                $guardianOneUserLastSeen = "";
                            }else{
                                $guardianOneUserLastSeen = $user->getUserLastSeen($guardianOneUserId);
                            }

                            if($guardianTwoUserOnline > 0){
                                $guardianTwoUserLastSeen = "";
                            }else{
                                $guardianTwoUserLastSeen = $user->getUserLastSeen($guardianTwoUserId);
                            }

                            $guardianThreeUserLastSeen = "";
                            $guardianFourUserLastSeen = "";
                        }break;

                        case 3:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                            $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                            $guardianFourId = 0;

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                            $guardianThreeName = $guardian->getGuardianNameFromGuardianId($guardianThreeId);
                            $guardianFourName = "";

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                            $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                            $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                            $guardianFourImageLink = "";

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                            $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                            $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                            $guardianFourPhoneNumber = "";

                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                            $guardianFourUserPrimeId = 0;

                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);
                            $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);
                            $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);
                            $guardianFourUserSubAccountType = "";

                            $guardianOneEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianOneId);
                            $guardianTwoEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianTwoId);
                            $guardianThreeEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianThreeId);
                            $guardianFourEmail = "";

                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                            $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);

                            $guardianOneUserOnline = $user->getUserOnlineFromUserId($guardianOneUserId);
                            $guardianTwoUserOnline = $user->getUserOnlineFromUserId($guardianTwoUserId);
                            $guardianThreeUserOnline = $user->getUserOnlineFromUserId($guardianThreeUserId);
                            $guardianFourUserOnline = 0;

                            if($guardianOneUserOnline > 0){
                                $guardianOneUserLastSeen = "";
                            }else{
                                $guardianOneUserLastSeen = $user->getUserLastSeen($guardianOneUserId);
                            }

                            if($guardianTwoUserOnline > 0){
                                $guardianTwoUserLastSeen = "";
                            }else{
                                $guardianTwoUserLastSeen = $user->getUserLastSeen($guardianTwoUserId);
                            }

                            if($guardianThreeUserOnline > 0){
                                $guardianThreeUserLastSeen = "";
                            }else{
                                $guardianThreeUserLastSeen = $user->getUserLastSeen($guardianThreeUserId);
                            }

                            $guardianFourUserLastSeen = "";
                        }break;

                        case 4:{
                            $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                            $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                            $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                            $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);

                            $guardianOneName = $guardian->getGuardianNameFromGuardianId($guardianOneId);
                            $guardianTwoName = $guardian->getGuardianNameFromGuardianId($guardianTwoId);
                            $guardianThreeName = $guardian->getGuardianNameFromGuardianId($guardianThreeId);
                            $guardianFourName = $guardian->getGuardianNameFromGuardianId($guardianFourId);

                            $guardianOneHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianOneId);
                            $guardianTwoHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianTwoId);
                            $guardianThreeHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianThreeId);
                            $guardianFourHasImage = $guardian->getGuardianHasImageFromGuardianId($guardianFourId);

                            $guardianOneImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianOneId);
                            $guardianTwoImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianTwoId);
                            $guardianThreeImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianThreeId);
                            $guardianFourImageLink = $guardian->getGuardianImageLinkFromGuardianId($guardianFourId);

                            $guardianOneAbb = $guardian->getGuardianAbbFromGuardianId($guardianOneId);
                            $guardianTwoAbb = $guardian->getGuardianAbbFromGuardianId($guardianTwoId);
                            $guardianThreeAbb = $guardian->getGuardianAbbFromGuardianId($guardianThreeId);
                            $guardianFourAbb = $guardian->getGuardianAbbFromGuardianId($guardianFourId);

                            $guardianOnePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianOneId);
                            $guardianTwoPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianTwoId);
                            $guardianThreePhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianThreeId);
                            $guardianFourPhoneNumber = $guardian->getGuardianPhoneNumberFromGuardianId($guardianFourId);

                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                            $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);

                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);
                            $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);
                            $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);
                            $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                            $guardianOneEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianOneId);
                            $guardianTwoEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianTwoId);
                            $guardianThreeEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianThreeId);
                            $guardianFourEmail = $guardian->getGuardianEmailAddressFromGuardianId($guardianFourId);

                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                            $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                            $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);

                            $guardianOneUserOnline = $user->getUserOnlineFromUserId($guardianOneUserId);
                            $guardianTwoUserOnline = $user->getUserOnlineFromUserId($guardianTwoUserId);
                            $guardianThreeUserOnline = $user->getUserOnlineFromUserId($guardianThreeUserId);
                            $guardianFourUserOnline = $user->getUserOnlineFromUserId($guardianFourUserId);

                            if($guardianOneUserOnline > 0){
                                $guardianOneUserLastSeen = "";
                            }else{
                                $guardianOneUserLastSeen = $user->getUserLastSeen($guardianOneUserId);
                            }

                            if($guardianTwoUserOnline > 0){
                                $guardianTwoUserLastSeen = "";
                            }else{
                                $guardianTwoUserLastSeen = $user->getUserLastSeen($guardianTwoUserId);
                            }

                            if($guardianThreeUserOnline > 0){
                                $guardianThreeUserLastSeen = "";
                            }else{
                                $guardianThreeUserLastSeen = $user->getUserLastSeen($guardianThreeUserId);
                            }

                            if($guardianFourUserOnline > 0){
                                $guardianFourUserLastSeen = "";
                            }else{
                                $guardianFourUserLastSeen = $user->getUserLastSeen($guardianFourUserId);
                            }
                        }break;

                        default:{
                            $guardianOneId = 0;
                            $guardianTwoId = 0;
                            $guardianThreeId = 0;
                            $guardianFourId = 0;

                            $guardianOneName = "";
                            $guardianTwoName = "";
                            $guardianThreeName = "";
                            $guardianFourName = "";

                            $guardianOneHasImage = 0;
                            $guardianTwoHasImage = 0;
                            $guardianThreeHasImage = 0;
                            $guardianFourHasImage = 0;

                            $guardianOneImageLink = "";
                            $guardianTwoImageLink = "";
                            $guardianThreeImageLink = "";
                            $guardianFourImageLink = "";

                            $guardianOneAbb = "";
                            $guardianTwoAbb = "";
                            $guardianThreeAbb = "";
                            $guardianFourAbb = "";

                            $guardianOnePhoneNumber = "";
                            $guardianTwoPhoneNumber = "";
                            $guardianThreePhoneNumber = "";
                            $guardianFourPhoneNumber = "";

                            $guardianOneUserPrimeId = 0;
                            $guardianTwoUserPrimeId = 0;
                            $guardianThreeUserPrimeId = 0;
                            $guardianFourUserPrimeId = 0;

                            $guardianOneUserSubAccountType = "";
                            $guardianTwoUserSubAccountType = "";
                            $guardianThreeUserSubAccountType = "";
                            $guardianFourUserSubAccountType = "";

                            $guardianOneEmail = "";
                            $guardianTwoEmail = "";
                            $guardianThreeEmail = "";
                            $guardianFourEmail = "";

                            $guardianOneUserOnline = 0;
                            $guardianTwoUserOnline = 0;
                            $guardianThreeUserOnline = 0;
                            $guardianFourUserOnline = 0;

                            $guardianOneUserLastSeen = "";
                            $guardianTwoUserLastSeen = "";
                            $guardianThreeUserLastSeen = "";
                            $guardianFourUserLastSeen = "";
                        }break;
                    }

                    $responseUserMedicalEmergency = array(
                        '1' => $studentLocalAddress,
                        '2' => $studentPhoneNumber,
                        '3' => $studentEmailId,
                        '4' => $studentDateOfBirth,
                        '5' => $studentBloodGroup,
                        '6' => $studentAllergies,
                        '7' => $studentSpecialRequirement,
                        '8' => $studentFamilyDoctorName,
                        '9' => $studentFamilyDoctorPhoneNumber,
                        'a' => $studentSchoolDoctorName,
                        'b' => $studentSchoolDoctorPhoneNumber,

                        'c' => $studentClassName,
                        'd' => $studentDivName,
                        'e' => $studentNumberOfGuardians,
                        'f' => $guardianOneId,
                        'g' => $guardianTwoId,
                        'h' => $guardianThreeId,
                        'i' => $guardianFourId,

                        'j' => $guardianOneUserPrimeId,
                        'k' => $guardianTwoUserPrimeId,
                        'l' => $guardianThreeUserPrimeId,
                        'm' => $guardianFourUserPrimeId,

                        'n' => $guardianOneUserSubAccountType,
                        'o' => $guardianTwoUserSubAccountType,
                        'p' => $guardianThreeUserSubAccountType,
                        'q' => $guardianFourUserSubAccountType,

                        'r' => $guardianOneEmail,
                        's' => $guardianTwoEmail,
                        't' => $guardianThreeEmail,
                        'u' => $guardianFourEmail,

                        'v' => $guardianOneUserOnline,
                        'w' => $guardianTwoUserOnline,
                        'x' => $guardianThreeUserOnline,
                        'y' => $guardianFourUserOnline,

                        'z' => $guardianOneUserLastSeen,
                        'a1' => $guardianTwoUserLastSeen,
                        'a2' => $guardianThreeUserLastSeen,
                        'a3' => $guardianFourUserLastSeen,

                        'a4' => $guardianOneName,
                        'a5' => $guardianOneHasImage,
                        'a6' => $guardianOneImageLink,
                        'a7' => $guardianOnePhoneNumber,
                        'a8' => $guardianOneAbb,

                        'a9' => $guardianTwoName,
                        'b1' => $guardianTwoHasImage,
                        'b2' => $guardianTwoImageLink,
                        'b3' => $guardianTwoPhoneNumber,
                        'b4' => $guardianTwoAbb,

                        'b5' => $guardianThreeName,
                        'b6' => $guardianThreeHasImage,
                        'b7' => $guardianThreeImageLink,
                        'b8' => $guardianThreePhoneNumber,
                        'b9' => $guardianThreeAbb,

                        'c1' => $guardianFourName,
                        'c2' => $guardianFourHasImage,
                        'c3' => $guardianFourImageLink,
                        'c4' => $guardianFourPhoneNumber,
                        'c5' => $guardianFourAbb
                    );
                }
            }return $responseUserMedicalEmergency;

            case "teacher":{
                $employeeUserAccountId = $emergencyUserAccountId;
                $employeeUserSubAccountType = $emergencyUserSubAccountType;
                $employeeUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($emergencyUserAccountId);
                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                $employeeFamilyDoctorName = $this->getFamilyDoctorNameFromEmployeeId($employeeId);
                $employeeFamilyDoctorPhoneNumber = $this->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                $employeeBloodGroup = $this->getBloodGroupFromEmployeeId($employeeId);
                $employeeAllergies = $this->getAllergiesFromEmployeeId($employeeId);
                $employeeSpecialNeeds = $this->getSpecialNeedsFromEmployeeId($employeeId);
                $employeeEmergencyContactName = $this->getEmergencyContactNameFromEmployeeId($employeeId);
                $employeeEmergencyContactPhoneNumber = $this->getEmergencyContactPhoneNumberFromEmployeeId($employeeId);
                $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                $employeeDateOfBirth = $employees->getDateOfBirthFromEmployeeId($employeeId);
                $employeeLocalAddress = $teacher->getTeacherLocalAddressFromTeacherId($employeeUserAccountId);
                $employeePhoneNumber = $teacher->getTeacherPhoneNumberFromTeacherId($employeeUserAccountId);
                $employeeEmailAddress = $teacher->getTeacherEmailAddressFromTeacherId($employeeUserAccountId);

                $employeeDateOfBirth = new DateTime($employeeDateOfBirth);
                $employeeDateOfBirth = $employeeDateOfBirth->format('jS F Y');

                $responseUserMedicalEmergency = array(
                    '1' => $employeePhoneNumber,
                    '2' => $employeeDateOfBirth,
                    '3' => $employeeLocalAddress,
                    '4' => $employeeFamilyDoctorName,
                    '5' => $employeeFamilyDoctorPhoneNumber,
                    '6' => $employeeBloodGroup,
                    '7' => $employeeAllergies,
                    '8' => $employeeSpecialNeeds,
                    '9' => $employeeEmergencyContactName,
                    'a' => $employeeEmergencyContactPhoneNumber,
                    'b' => $schoolDoctorName,
                    'c' => $schoolDoctorPhoneNumber,
                    'd' => $employeeEmailAddress
                );
            }return $responseUserMedicalEmergency;

            case "staff":{
                $employeeUserAccountId = $emergencyUserAccountId;
                $employeeUserSubAccountType = $emergencyUserSubAccountType;
                $employeeUserPrimeId = $staff->getUserPrimeIdFromStaffId($emergencyUserAccountId);
                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($employeeUserPrimeId, $employeeUserAccountId, $employeeUserSubAccountType);

                $employeeFamilyDoctorName = $this->getFamilyDoctorNameFromEmployeeId($employeeId);
                $employeeFamilyDoctorPhoneNumber = $this->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                $employeeBloodGroup = $this->getBloodGroupFromEmployeeId($employeeId);
                $employeeAllergies = $this->getAllergiesFromEmployeeId($employeeId);
                $employeeSpecialNeeds = $this->getSpecialNeedsFromEmployeeId($employeeId);
                $employeeEmergencyContactName = $this->getEmergencyContactNameFromEmployeeId($employeeId);
                $employeeEmergencyContactPhoneNumber = $this->getEmergencyContactPhoneNumberFromEmployeeId($employeeId);
                $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                $employeeDateOfBirth = $employees->getDateOfBirthFromEmployeeId($employeeId);
                $employeeLocalAddress = $staff->getStaffLocalAddressFromStaffId($employeeUserAccountId);
                $employeePhoneNumber = $staff->getStaffPhoneNumberFromStaffId($employeeUserAccountId);
                $employeeEmailAddress = $staff->getStaffEmailAddressFromStaffId($employeeUserAccountId);

                $employeeDateOfBirth = new DateTime($employeeDateOfBirth);
                $employeeDateOfBirth = $employeeDateOfBirth->format('jS F Y');

                $responseUserMedicalEmergency = array(
                    '1' => $employeePhoneNumber,
                    '2' => $employeeDateOfBirth,
                    '3' => $employeeLocalAddress,
                    '4' => $employeeFamilyDoctorName,
                    '5' => $employeeFamilyDoctorPhoneNumber,
                    '6' => $employeeBloodGroup,
                    '7' => $employeeAllergies,
                    '8' => $employeeSpecialNeeds,
                    '9' => $employeeEmergencyContactName,
                    'a' => $employeeEmergencyContactPhoneNumber,
                    'b' => $schoolDoctorName,
                    'c' => $schoolDoctorPhoneNumber,
                    'd' => $employeeEmailAddress
                );
            }return $responseUserMedicalEmergency;

            case "principal":{
                $employeeUserAccountId = $emergencyUserAccountId;
                $employeeUserSubAccountType = $emergencyUserSubAccountType;
                $employeeUserPrimeId = $principal->getUserPrimeIdFromPrincipalId($emergencyUserAccountId);
                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($employeeUserPrimeId,
                    $employeeUserAccountId, $employeeUserSubAccountType);

                $employeeFamilyDoctorName = $this->getFamilyDoctorNameFromEmployeeId($employeeId);
                $employeeFamilyDoctorPhoneNumber = $this->getFamilyDoctorPhoneNumberFromEmployeeId($employeeId);
                $employeeBloodGroup = $this->getBloodGroupFromEmployeeId($employeeId);
                $employeeAllergies = $this->getAllergiesFromEmployeeId($employeeId);
                $employeeSpecialNeeds = $this->getSpecialNeedsFromEmployeeId($employeeId);
                $employeeEmergencyContactName = $this->getEmergencyContactNameFromEmployeeId($employeeId);
                $employeeEmergencyContactPhoneNumber = $this->getEmergencyContactPhoneNumberFromEmployeeId($employeeId);
                $schoolDoctorName = $school->getStudentSchoolDoctorNameFromSchoolId($schoolId);
                $schoolDoctorPhoneNumber = $school->getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId);

                $employeeDateOfBirth = $employees->getDateOfBirthFromEmployeeId($employeeId);
                $employeeLocalAddress = $principal->getPrincipalLocalAddressFromPrincipalId($employeeUserAccountId);
                $employeePhoneNumber = $principal->getPrincipalPhoneNumberFromPrincipalId($employeeUserAccountId);
                $employeeEmailAddress = $principal->getPrincipalEmailAddressFromPrincipalId($employeeUserAccountId);

                $employeeDateOfBirth = new DateTime($employeeDateOfBirth);
                $employeeDateOfBirth = $employeeDateOfBirth->format('jS F Y');

                $responseUserMedicalEmergency = array(
                    '1' => $employeePhoneNumber,
                    '2' => $employeeDateOfBirth,
                    '3' => $employeeLocalAddress,
                    '4' => $employeeFamilyDoctorName,
                    '5' => $employeeFamilyDoctorPhoneNumber,
                    '6' => $employeeBloodGroup,
                    '7' => $employeeAllergies,
                    '8' => $employeeSpecialNeeds,
                    '9' => $employeeEmergencyContactName,
                    'a' => $employeeEmergencyContactPhoneNumber,
                    'b' => $schoolDoctorName,
                    'c' => $schoolDoctorPhoneNumber,
                    'd' => $employeeEmailAddress
                );
            }return $responseUserMedicalEmergency;
        }
        return null;
    }

    private function studentExistsInMedicalEmergency($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT medical_emergency_student_id FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            $stmt->execute();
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function employeeExistsInMedicalEmergency($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT medical_emergency_employee_id FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            $stmt->execute();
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMedicalEmergencyStudentIdFromStudentId($studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT medical_emergency_student_id FROM medical_emergency_students WHERE student_id = ?;");
            $stmt->bind_param("i", $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($medicalEmergencyStudentId);
                $stmt->fetch();
                $stmt->close();
                return $medicalEmergencyStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMedicalEmergencyEmployeeIdFromEmployeeId($employeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT medical_emergency_employee_id FROM medical_emergency_employees WHERE employee_id = ?;");
            $stmt->bind_param("i", $employeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($medicalEmergencyEmployeeId);
                $stmt->fetch();
                $stmt->close();
                return $medicalEmergencyEmployeeId;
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

