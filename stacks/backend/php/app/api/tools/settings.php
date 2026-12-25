<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class settings
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    public function listOfStudentSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type  
            from settings_students where student_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_students 
              where student_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type 
            from settings_teachers where teacher_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_teachers 
            where teacher_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_guardians
            where guardian_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_guardians 
            where guardian_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStaffSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_staff 
            where staff_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_staff 
            where staff_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_ex_students 
            where ex_student_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_ex_students 
            where ex_student_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestSettings($userId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_guests 
            where user_id = $userId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_guests 
            where user_id = $userId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPrincipalSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_principals 
            where principal_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_principals 
            where principal_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolAdminSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_school_admins 
            where school_admin_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_school_admins 
            where school_admin_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_main 
            where main_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_main 
            where main_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTrusteeSettings($userAccountId){
        try {
            $queryListOfSettings = "select setting_id, is_on, title, type from settings_trustees 
            where trustee_id = $userAccountId;";
            $resultListOfSettings = mysqli_query($this->con, $queryListOfSettings);
            $responseListOfSettings = array();
            while ($row = mysqli_fetch_array($resultListOfSettings)) {
                array_push($responseListOfSettings, array(
                    '1' => $row['setting_id'],
                    '2' => $row['is_on'],
                    '3' => $row['title'],
                    '4' => $row['type']));
            }

            $queryListOfSettingHeaders = "select distinct type from settings_trustees 
            where trustee_id = $userAccountId order by type;";
            $resultListOfSettingHeaders = mysqli_query($this->con, $queryListOfSettingHeaders);
            $responseListOfSettingHeaders = array();
            while ($row = mysqli_fetch_array($resultListOfSettingHeaders)) {
                array_push($responseListOfSettingHeaders,
                    $row['type']
                );
            }

            if (isset($responseListOfSettings) &&
                isset($responseListOfSettingHeaders)) {
                $json = array('settings' => $responseListOfSettings,
                    'headers' => $responseListOfSettingHeaders);
                return $json;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeStudentSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_students SET  is_on = ?, date_modified = ? 
            WHERE settings_students.setting_id = ?");
            $dateModified = getServerTimeComplete();
            if($this->getStudentSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }
            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_students 
            where setting_id= ?");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeTeacherSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_teachers SET  is_on = ?, date_modified = ? 
            WHERE settings_teachers.setting_id = ?");
            $dateModified = getServerTimeComplete();
            if($this->getTeacherSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }
            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_teachers where setting_id= ?");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeGuardianSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_guardians SET  is_on = ?, date_modified = ? 
            WHERE settings_guardians.setting_id = ?");
            $dateModified = getServerTimeComplete();
            if($this->getGuardianSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }
            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_guardians where setting_id= ?");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeStaffSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_staff SET  is_on = ?, date_modified = ? 
            WHERE settings_staff.setting_id = ?");
            $dateModified = getServerTimeComplete();
            if($this->getStaffSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }

            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStaffSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_staff where setting_id= ?;");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeExStudentSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_ex_students SET  is_on = ?, date_modified = ? 
            WHERE settings_ex_students.setting_id = ?;");
            $dateModified = getServerTimeComplete();
            if($this->getExStudentSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }

            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_ex_students where setting_id= ?;");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeGuestSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_guests SET  is_on = ?, date_modified = ? 
            WHERE settings_guests.setting_id = ?;");
            $dateModified = getServerTimeComplete();
            if($this->getGuestsSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }

            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestsSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_guests where setting_id = ?;");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changePrincipalSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_principals SET  is_on = ?, date_modified = ? 
            WHERE settings_principals.setting_id = ?;");
            $dateModified = getServerTimeComplete();
            if($this->getPrincipalSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }
            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrincipalSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_principals where setting_id = ?;");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeSchoolAdminSetting($settingId){
        try {
            $stmt = $this->con->prepare("UPDATE settings_school_admins SET  is_on = ?, date_modified = ? 
            WHERE settings_school_admins.setting_id = ?;");
            $dateModified = getServerTimeComplete();
            if($this->getSchoolAdminSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }
            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_school_admins where setting_id = ?;");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeMainSetting($settingId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE settings_main SET  is_on = ?, date_modified = ? 
            WHERE settings_main.setting_id = ?;");
            $dateModified = getServerTimeComplete();
            if($this->getMainSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }
            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function changeTrusteeSetting($settingId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE settings_trustees SET  is_on = ?, date_modified = ? 
            WHERE settings_trustees.setting_id = ?;");
            $dateModified = getServerTimeComplete();
            if($this->getMainSetting($settingId) > 0){
                $isOn = 0;
            }else{
                $isOn = 1;
            }

            $stmt->bind_param("isi", $isOn, $dateModified, $settingId);
            //Executing the statement
            if($stmt->execute()){
                //Closing the statement
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainSetting($settingId){
        try {
            $stmt = $this->con->prepare("select is_on from settings_main where setting_id = ?;");
            $stmt->bind_param("i", $settingId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOn);
                $stmt->fetch();
                $stmt->close();
                return $isOn;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createSettingStudent($studentId, $title,
                              $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingStudentExits($studentId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_students (student_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("isssiss", $studentId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingStudentExits($studentId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_students 
            WHERE student_id = ? and type_id = ?;");
            $stmt->bind_param("is", $studentId,$typeId);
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

    public function createSettingGuardian($guardianId, $title,
                                         $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingGuardianExits($guardianId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_guardians (guardian_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $guardianId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingGuardianExits($guardianId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_guardians 
            WHERE guardian_id = ? and type_id = ?;");
            $stmt->bind_param("is", $guardianId,$typeId);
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

    public function createSettingTeacher($teacherId, $title,
                                          $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingTeacherExits($teacherId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_teachers (teacher_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $teacherId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingTeacherExits($teacherId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_teachers 
            WHERE teacher_id = ? and type_id = ?;");
            $stmt->bind_param("is", $teacherId,$typeId);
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

    public function createSettingStaff($staffId, $title,
                                         $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingStaffExits($staffId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_staff (staff_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $staffId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingStaffExits($staffId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_staff 
            WHERE staff_id = ? and type_id = ?;");
            $stmt->bind_param("is", $staffId,$typeId);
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

    public function createSettingPrincipal($principalId, $title,
                                       $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingPrincipalExits($principalId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_principals (principal_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $principalId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingPrincipalExits($principalId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_principals 
            WHERE principal_id = ? and type_id = ?;");
            $stmt->bind_param("is", $principalId,$typeId);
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

    public function createSettingExStudent($exStudentId, $title,
                                       $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingExStudentExits($exStudentId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_ex_students (ex_student_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $exStudentId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingExStudentExits($exStudentId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_ex_students 
            WHERE ex_student_id = ? and type_id = ?;");
            $stmt->bind_param("is", $exStudentId,$typeId);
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

    public function createSettingGuest($userId, $title,
                                       $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingGuestExits($userId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_guests (user_id, title, type, type_id, is_on, 
                date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $userId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingGuestExits($userId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_guests 
            WHERE user_id = ? and type_id = ?;");
            $stmt->bind_param("is", $userId,$typeId);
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

    public function createSettingMain($mainId, $title,
                                       $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingMainExits($mainId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_main (main_id, title, type, type_id, is_on, 
                date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $mainId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingMainExits($mainId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_main 
            WHERE main_id = ? and type_id = ?;");
            $stmt->bind_param("is", $mainId,$typeId);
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

    public function createSettingSchoolAdmin($schoolAdminId, $title,
                                       $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingSchoolAdminExits($schoolAdminId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_school_admins (school_admin_id, title, type,
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $schoolAdminId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingSchoolAdminExits($schoolAdminId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_school_admins 
            WHERE school_admin_id = ? and type_id = ?;");
            $stmt->bind_param("is", $schoolAdminId,$typeId);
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

    public function createSettingTrustee($trusteeId, $title,
                                         $type, $typeId,$isOn)
    {
        try {
            $settings = new settings();
            if($settings->checkSettingTrusteeExits($trusteeId,$typeId)){
                return false;
            }else{
                $stmt = $this->con->prepare("insert into settings_trustees (trustee_id, title, type, 
                type_id, is_on, date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("isssiss", $trusteeId, $title, $type, $typeId, $isOn,
                    $dateCreated,$dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSettingTrusteeExits($trusteeId,$typeId){
        try {
            $stmt = $this->con->prepare("SELECT setting_id FROM settings_trustees 
            WHERE trustee_id = ? and type_id = ?;");
            $stmt->bind_param("is", $trusteeId,$typeId);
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

    public function initializeStudentSettings($studentId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Achievements*/
        // New achievement awarded notification tag new_achievement_awarded
        $this->createSettingStudent($studentId,"New achievement awarded", "Achievements", "new_achievement_awarded",$isOn);

        /*Timetable*/
        /* Receive daily timetable  */
        $this->createSettingStudent($studentId,"Daily Timetable", "Timetable", "daily_timetable",$isOn);
        /* Next Lecture */
        $this->createSettingStudent($studentId,"Next Lecture", "Timetable", "next_lecture",$isOn);
        /* School is over */
        $this->createSettingStudent($studentId,"School is over", "Timetable", "school_is_over",$isOn);

        /*School*/
        /*Division Monitor*/
        $this->createSettingStudent($studentId,"Division monitor appointment", "School", "division_monitor_appointment",$isOn);
        /*Subject changes opt in/out*/
        $this->createSettingStudent($studentId,"Student subject changes", "School", "student_subject_changes",$isOn);
        /*School bus changes*/
        $this->createSettingStudent($studentId,"School bus changes", "School", "school_bus_changes",$isOn);

        /*Holiday*/
        /*Holiday Today*/
        $this->createSettingStudent($studentId,"Holiday today", "Holiday", "holiday_today",$isOn);
        /*Holiday appointed*/
        $this->createSettingStudent($studentId,"Holiday appointed", "Holiday", "holiday_appointed",$isOn);

        /*Notice*/
        /*School Notice*/
        $this->createSettingStudent($studentId,"School notice", "Notice", "notice_school",$isOn);
        /*Class Notice*/
        $this->createSettingStudent($studentId,"Class notice", "Notice", "notice_class",$isOn);
        /*Division Notice*/
        $this->createSettingStudent($studentId,"Division notice", "Notice", "notice_division",$isOn);
        /*Students Notice*/
        $this->createSettingStudent($studentId,"Students notice", "Notice", "notice_students",$isOn);
        /*Individual Notice*/
        $this->createSettingStudent($studentId,"Individual notice", "Notice", "notice_individual",$isOn);
        /*Class Teacher Notice*/
        $this->createSettingStudent($studentId,"Class teacher notice", "Notice", "notice_class_teacher",$isOn);
        /*Subject Teacher Notice*/
        $this->createSettingStudent($studentId,"Subject teacher notice", "Notice", "notice_subject_teacher",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingStudent($studentId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingStudent($studentId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Exam Coach*/
        /*Exam Coach Notification*/
        $this->createSettingStudent($studentId,"Exam coach notifications", "Exam Coach", "exam_coach_notification",$isOn);

        /*Result*/
        /*Exam result notification*/
        $this->createSettingStudent($studentId,"Exam result notifications", "Result", "exam_result_notification",$isOn);
        /*Main Exam result notification*/
        $this->createSettingStudent($studentId,"Main exam result notifications", "Result", "main_exam_result_notification",$isOn);

        /*Exam Practice*/
        /*Guardian has signed student for a practice exam*/
        $this->createSettingStudent($studentId,"Guardian has signed student up for a practice exam", "Practice Exam", "guardian_has_signed_student_up_for_practice_exam",$isOn);
        /*Question paper has been set*/
        $this->createSettingStudent($studentId,"Question paper has been set for practice exam", "Practice Exam", "question_paper_set_for_practice_exam",$isOn);
        /*Student has left practice exam*/
        $this->createSettingStudent($studentId,"Student has left practice exam", "Practice Exam", "student_has_left_practice_exam",$isOn);
        /*Practice exam answer paper checked*/
        $this->createSettingStudent($studentId,"Practice exam answer paper checked", "Practice Exam", "practice_exam_paper_checked",$isOn);
        /*Practice exam answer paper checked*/
        $this->createSettingStudent($studentId,"Practice exam answer paper result and rank", "Practice Exam", "practice_exam_paper_result",$isOn);

        /*Exam*/
        /*Exam changes*/
        $this->createSettingStudent($studentId,"Changes have been made to exam", "Exam", "exam_changes",$isOn);
        /*Exam one week*/
        $this->createSettingStudent($studentId,"One week left for exam to start", "Exam", "exam_one_week",$isOn);
        /*Exam one day*/
        $this->createSettingStudent($studentId,"One day left for exam to start", "Exam", "exam_one_day",$isOn);
        /*Exam cancelled*/
        $this->createSettingStudent($studentId,"Exam cancelled", "Exam", "exam_cancelled", $isOn);
        /*Exam notification*/
        $this->createSettingStudent($studentId,"Exam notification", "Exam", "exam_notification", $isOn);
        /*Main Exam notification*/
        $this->createSettingStudent($studentId,"Main exam notification", "Exam", "main_exam_notification", $isOn);
        /*Main Exam changes*/
        $this->createSettingStudent($studentId,"Changes have been made to main exam", "Exam", "main_exam_changes",$isOn);
        /*Main exam completed*/
        $this->createSettingStudent($studentId,"Main exam completed", "Exam", "main_exam_completed",$isOn);
        /*Main exam one week*/
        $this->createSettingStudent($studentId,"One week left for main exam to start", "Exam", "main_exam_one_week",$isOn);
        /*Main exam one day*/
        $this->createSettingStudent($studentId,"One day left for main exam to start", "Exam", "main_exam_one_day",$isOn);
        /*Main exam 15 minutes*/
        $this->createSettingStudent($studentId,"15 minutes left for main exam to start", "Exam", "main_exam_15_minutes",$isOn);
        /*Exam completed*/
        $this->createSettingStudent($studentId,"Exam completed", "Exam", "exam_completed",$isOn);
        /*Exam 15 minutes*/
        $this->createSettingStudent($studentId,"15 minutes left for exam to start", "Exam", "exam_15_minutes",$isOn);

        /*Assignment*/
        /*New Assignment assigned*/
        $this->createSettingStudent($studentId,"New assignment assigned", "Assignment", "new_assignment_assigned",$isOn);
        /*Assignment expiring in 15 minutes*/
        $this->createSettingStudent($studentId,"Assignment expiring in 15 minutes", "Assignment", "assignment_expiring_in_15_minutes",$isOn);
        /*Assignment expired*/
        $this->createSettingStudent($studentId,"Assignment submission date is over", "Assignment", "assignment_expired",$isOn);
        /*Assignment expired*/
        $this->createSettingStudent($studentId,"Assignment cancelled", "Assignment", "assignment_cancelled",$isOn);
        /*Assignment changes*/
        $this->createSettingStudent($studentId,"Assignment changes", "Assignment", "assignment_changed",$isOn);
        /*Assignment ranked*/
        $this->createSettingStudent($studentId,"Assignment ranked", "Assignment", "assignment_rank",$isOn);
        /*Assignment checked*/
        $this->createSettingStudent($studentId,"Assignment checked", "Assignment", "assignment_checked",$isOn);
        /*Assignment resubmission*/
        $this->createSettingStudent($studentId,"Assignment resubmission", "Assignment", "assignment_resubmission",$isOn);
        /*Assignment received*/
        $this->createSettingStudent($studentId,"Assignment received by teacher", "Assignment", "assignment_received_by_teacher",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingStudent($studentId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingStudent($studentId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingStudent($studentId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingStudent($studentId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingStudent($studentId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingStudent($studentId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingStudent($studentId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingStudent($studentId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingStudent($studentId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingStudent($studentId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Conversation*/
        /*Game closed*/
        $this->createSettingStudent($studentId,"Game closed", "Conversation", "game_closed",$isOn);
        /*Word caught result*/
        $this->createSettingStudent($studentId,"Word caught result", "Conversation", "word_caught_result",$isOn);
        /*Word caught*/
        $this->createSettingStudent($studentId,"Word caught", "Conversation", "word_caught",$isOn);
        /*New player addition*/
        $this->createSettingStudent($studentId,"New player addition", "Conversation", "new_player",$isOn);


        /*Club*/
        /*Club join request result*/
        $this->createSettingStudent($studentId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingStudent($studentId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingStudent($studentId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingStudent($studentId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingStudent($studentId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingStudent($studentId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingStudent($studentId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingStudent($studentId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingStudent($studentId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingStudent($studentId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingStudent($studentId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingStudent($studentId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingStudent($studentId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingStudent($studentId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingStudent($studentId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingStudent($studentId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingStudent($studentId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingStudent($studentId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingStudent($studentId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingStudent($studentId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingStudent($studentId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingStudent($studentId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingStudent($studentId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingStudent($studentId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingStudent($studentId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingStudent($studentId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingStudent($studentId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingStudent($studentId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingStudent($studentId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingStudent($studentId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingStudent($studentId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingStudent($studentId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*News article needs to be reviewed*/
        $this->createSettingStudent($studentId,"Student's news article needs to be reviewed", "News", "news_article_for_review",$isOn);
        /*News article needs to be reviewed*/
        $this->createSettingStudent($studentId,"Your news article needs revision", "News", "news_article_needs_revision",$isOn);
        /*New comment on news article*/
        $this->createSettingStudent($studentId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*Your news article has been published*/
        $this->createSettingStudent($studentId,"Your news article has been published", "News", "your_news_article_published",$isOn);
        /*New school news article*/
        $this->createSettingStudent($studentId,"New school news article", "News", "new_news_article",$isOn);

        /* Attendance */
        /*Lecture attendance*/
        $this->createSettingStudent($studentId,"Lecture attendance", "Attendance", "student_lecture_attendance",$isOn);
        /*Daily attendance*/
        $this->createSettingStudent($studentId,"Daily attendance", "Attendance", "student_daily_attendance",$isOn);
        /*Check in required for daily attendance*/
        $this->createSettingStudent($studentId,"Check in required for daily attendance", "Attendance", "check_in_required_student_daily_attendance",$isOn);
        /*Check in required for lecture attendance*/
        $this->createSettingStudent($studentId,"Check in required for lecture attendance", "Attendance", "check_in_required_student_lecture_attendance",$isOn);
        /*Attendance defaulters list*/
        $this->createSettingStudent($studentId,"Attendance defaulters list", "Attendance", "student_attendance_defaulters_list",$isOn);


        /*Session*/
        /*Lecture chat is active*/
        $this->createSettingStudent($studentId,"Lecture chat is active", "Session", "lecture_chat_is_active",$isOn);
        /*New lecture chat message*/
        $this->createSettingStudent($studentId,"New lecture chat message", "Session", "new_lecture_chat_message",$isOn);

        /*Feedback*/
        /*Feedback expiring in 10 minutes*/
        $this->createSettingStudent($studentId,"Feedback is expiring in 10 minutes", "Feedback", "feedback_expiring",$isOn);
        /*Today's feedback*/
        $this->createSettingStudent($studentId,"Today's feedback", "Feedback", "today_feedback",$isOn);
        /*New feedback doubt message*/
        $this->createSettingStudent($studentId,"New feedback doubt message", "Feedback", "new_feedback_doubt_chat_message",$isOn);
        /*Feedback doubt session was closed*/
        $this->createSettingStudent($studentId,"Feedback doubt session was closed", "Feedback", "feedback_closed",$isOn);

        /*Quiz*/
        /*Updates on ranking in quiz*/
        $this->createSettingStudent($studentId,"Updates on ranking in quiz", "Quiz", "quiz_rank_update",$isOn);
        /*Pop quiz completed*/
        $this->createSettingStudent($studentId,"Pop quiz completed", "Quiz", "quiz_pop_completed",$isOn);

        /*Principal Request*/
        /*Principal request reply*/
        $this->createSettingStudent($studentId,"Principal request reply", "Principal Request", "principal_request_reply",$isOn);

        /*Class Teacher Request*/
        /*Class teacher reply*/
        $this->createSettingStudent($studentId,"Class teacher request reply", "Class Teacher Request", "class_teacher_request_reply",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingStudent($studentId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingStudent($studentId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingStudent($studentId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Vacancy*/
        /*Vacancy candidate application*/
        $this->createSettingStudent($studentId,"Vacancy candidate application", "Vacancy", "vacancy_candidate_application",$isOn);
        /*New message in vacancy chat*/
        $this->createSettingStudent($studentId,"New message in vacancy chat", "Vacancy", "new_vacancy_message",$isOn);
        /*Pre interview notification*/
        $this->createSettingStudent($studentId,"Pre interview notification", "Vacancy", "pre_interview_notification",$isOn);
        /*Post interview notification*/
        $this->createSettingStudent($studentId,"Post interview notification", "Vacancy", "post_interview_notification",$isOn);
        /*Guest teacher review*/
        $this->createSettingStudent($studentId,"Guest teacher review", "Vacancy", "guest_teacher_review",$isOn);

        /*Class teacher*/
        /*Class teacher changes*/
        $this->createSettingStudent($studentId,"Class teacher changes", "Class Teacher", "class_teacher_changes",$isOn);

        /*School*/
        /*Roll number changed*/
        $this->createSettingStudent($studentId,"Roll number changed", "School", "roll_number_changes",$isOn);

        /*Fee*/
        /*Fee payment received*/
        $this->createSettingStudent($studentId,"Fee payment received", "Fee", "fee_payment_received",$isOn);
        /*Fee payment notice*/
        $this->createSettingStudent($studentId,"Fee payment notice", "Fee", "fee_payment_notice",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingStudent($studentId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);

    }

    public function initializeGuardianSettings($guardianId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Achievements*/
        // New achievement awarded notification tag new_achievement_awarded
        $this->createSettingGuardian($guardianId,"New achievement awarded", "Achievements", "new_achievement_awarded",$isOn);

        /* Receive student assignment complete notification */
        /* Receive daily timetable attendance */
        /* Daily attendance number of hours before */
        /* Track student device location */
        /* Send location alerts if student device is found outside school premises */

        /*Timetable*/
        /* Receive daily timetable  */
        $this->createSettingGuardian($guardianId,"Daily Timetable", "Timetable", "daily_timetable",$isOn);
        /* School is over */
        $this->createSettingGuardian($guardianId,"School is over", "Timetable", "school_is_over",$isOn);

        /*School*/
        /*Division Monitor*/
        $this->createSettingGuardian($guardianId,"Division monitor appointment", "School", "division_monitor_appointment",$isOn);
        /*Subject changes opt in/out*/
        $this->createSettingGuardian($guardianId,"Student subject changes", "School", "student_subject_changes",$isOn);
        /*School bus changes*/
        $this->createSettingGuardian($guardianId,"School bus changes", "School", "school_bus_changes",$isOn);

        /*Holiday*/
        /*Holiday Today*/
        $this->createSettingGuardian($guardianId,"Holiday today", "Holiday", "holiday_today",$isOn);
        /*Holiday appointed*/
        $this->createSettingGuardian($guardianId,"Holiday appointed", "Holiday", "holiday_appointed",$isOn);

        /*Notice*/
        /*School Notice*/
        $this->createSettingGuardian($guardianId,"School notice", "Notice", "notice_school",$isOn);
        /*Class Notice*/
        $this->createSettingGuardian($guardianId,"Class notice", "Notice", "notice_class",$isOn);
        /*Division Notice*/
        $this->createSettingGuardian($guardianId,"Division notice", "Notice", "notice_division",$isOn);
        /*Guardians Notice*/
        $this->createSettingGuardian($guardianId,"Guardians notice", "Notice", "notice_guardians",$isOn);
        /*Individual Notice*/
        $this->createSettingGuardian($guardianId,"Individual notice", "Notice", "notice_individual",$isOn);
        /*Class Teacher Notice*/
        $this->createSettingGuardian($guardianId,"Class teacher notice", "Notice", "notice_class_teacher",$isOn);
        /*Subject Teacher Notice*/
        $this->createSettingGuardian($guardianId,"Subject teacher notice", "Notice", "notice_subject_teacher",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingGuardian($guardianId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingGuardian($guardianId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Exam Coach*/
        /*Exam Coach Notification*/
        $this->createSettingGuardian($guardianId,"Exam coach notifications", "Exam Coach", "exam_coach_notification",$isOn);

        /*Result*/
        /*Exam result notification*/
        $this->createSettingGuardian($guardianId,"Exam result notifications", "Result", "exam_result_notification",$isOn);
        /*Main Exam result notification*/
        $this->createSettingGuardian($guardianId,"Main exam result notifications", "Result", "main_exam_result_notification",$isOn);

        /*Exam Practice*/
        /*Guardian has signed student for a practice exam*/
        $this->createSettingGuardian($guardianId,"Guardian has signed student up for a practice exam", "Practice Exam", "guardian_has_signed_student_up_for_practice_exam",$isOn);
        /*Student has signed up for a practice exam*/
        $this->createSettingGuardian($guardianId,"Student has signed up for a practice exam", "Practice Exam", "student_has_signed_up_for_practice_exam",$isOn);
        /*Question paper has been set*/
        $this->createSettingGuardian($guardianId,"Question paper has been set for practice exam", "Practice Exam", "question_paper_set_for_practice_exam",$isOn);
        /*Student has left practice exam*/
        $this->createSettingGuardian($guardianId,"Student has left practice exam", "Practice Exam", "student_has_left_practice_exam",$isOn);
        /*Practice exam answer paper checked*/
        $this->createSettingGuardian($guardianId,"Practice exam answer paper checked", "Practice Exam", "practice_exam_paper_checked",$isOn);
        /*Practice exam answer paper checked*/
        $this->createSettingGuardian($guardianId,"Practice exam answer paper result and rank", "Practice Exam", "practice_exam_paper_result",$isOn);

        /*Exam*/
        /*Exam changes*/
        $this->createSettingGuardian($guardianId,"Changes have been made to exam", "Exam", "exam_changes",$isOn);
        /*Exam one week*/
        $this->createSettingGuardian($guardianId,"One week left for exam to start", "Exam", "exam_one_week",$isOn);
        /*Exam one day*/
        $this->createSettingGuardian($guardianId,"One day left for exam to start", "Exam", "exam_one_day",$isOn);
        /*Exam cancelled*/
        $this->createSettingGuardian($guardianId,"Exam cancelled", "Exam", "exam_cancelled", $isOn);
        /*Exam notification*/
        $this->createSettingGuardian($guardianId,"Exam notification", "Exam", "exam_notification", $isOn);
        /*Main Exam notification*/
        $this->createSettingGuardian($guardianId,"Main exam notification", "Exam", "main_exam_notification", $isOn);
        /*Main Exam changes*/
        $this->createSettingGuardian($guardianId,"Changes have been made to main exam", "Exam", "main_exam_changes",$isOn);
        /*Main exam completed*/
        $this->createSettingGuardian($guardianId,"Main exam completed", "Exam", "main_exam_completed",$isOn);
        /*Main exam one week*/
        $this->createSettingGuardian($guardianId,"One week left for main exam to start", "Exam", "main_exam_one_week",$isOn);
        /*Main exam one day*/
        $this->createSettingGuardian($guardianId,"One day left for main exam to start", "Exam", "main_exam_one_day",$isOn);
        /*Main exam 15 minutes*/
        $this->createSettingGuardian($guardianId,"15 minutes left for main exam to start", "Exam", "main_exam_15_minutes",$isOn);
        /*Exam completed*/
        $this->createSettingGuardian($guardianId,"Exam completed", "Exam", "exam_completed",$isOn);
        /*Exam 15 minutes*/
        $this->createSettingGuardian($guardianId,"15 minutes left for exam to start", "Exam", "exam_15_minutes",$isOn);

        /*Assignment*/
        /*New Assignment assigned*/
        $this->createSettingGuardian($guardianId,"New assignment assigned", "Assignment", "new_assignment_assigned",$isOn);
        /*Assignment expiring in 15 minutes*/
        $this->createSettingGuardian($guardianId,"Assignment expiring in 15 minutes", "Assignment", "assignment_expiring_in_15_minutes",$isOn);
        /*Assignment expired*/
        $this->createSettingGuardian($guardianId,"Assignment submission date is over", "Assignment", "assignment_expired",$isOn);
        /*Assignment expired*/
        $this->createSettingGuardian($guardianId,"Assignment cancelled", "Assignment", "assignment_cancelled",$isOn);
        /*Assignment changes*/
        $this->createSettingGuardian($guardianId,"Assignment changes", "Assignment", "assignment_changed",$isOn);
        /*Assignment ranked*/
        $this->createSettingGuardian($guardianId,"Assignment ranked", "Assignment", "assignment_rank",$isOn);
        /*Assignment checked*/
        $this->createSettingGuardian($guardianId,"Assignment checked", "Assignment", "assignment_checked",$isOn);
        /*Assignment resubmission*/
        $this->createSettingGuardian($guardianId,"Assignment resubmission", "Assignment", "assignment_resubmission",$isOn);
        /*Assignment received*/
        $this->createSettingGuardian($guardianId,"Assignment received by teacher", "Assignment", "assignment_received_by_teacher",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingGuardian($guardianId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingGuardian($guardianId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingGuardian($guardianId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingGuardian($guardianId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingGuardian($guardianId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingGuardian($guardianId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingGuardian($guardianId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingGuardian($guardianId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingGuardian($guardianId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingGuardian($guardianId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Conversation*/
        /*Game closed*/
        $this->createSettingGuardian($guardianId,"Game closed", "Conversation", "game_closed",$isOn);
        /*Word caught result*/
        $this->createSettingGuardian($guardianId,"Word caught result", "Conversation", "word_caught_result",$isOn);
        /*Word caught*/
        $this->createSettingGuardian($guardianId,"Word caught", "Conversation", "word_caught",$isOn);
        /*New player addition*/
        $this->createSettingGuardian($guardianId,"New player addition", "Conversation", "new_player",$isOn);

        /*Club*/
        /*Club join request result*/
        $this->createSettingGuardian($guardianId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingGuardian($guardianId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingGuardian($guardianId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingGuardian($guardianId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingGuardian($guardianId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingGuardian($guardianId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingGuardian($guardianId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingGuardian($guardianId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingGuardian($guardianId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingGuardian($guardianId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingGuardian($guardianId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingGuardian($guardianId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingGuardian($guardianId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingGuardian($guardianId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingGuardian($guardianId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingGuardian($guardianId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingGuardian($guardianId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingGuardian($guardianId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingGuardian($guardianId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingGuardian($guardianId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingGuardian($guardianId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingGuardian($guardianId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingGuardian($guardianId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingGuardian($guardianId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingGuardian($guardianId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingGuardian($guardianId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingGuardian($guardianId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingGuardian($guardianId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingGuardian($guardianId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingGuardian($guardianId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingGuardian($guardianId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingGuardian($guardianId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*New comment on news article*/
        $this->createSettingGuardian($guardianId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*New school news article*/
        $this->createSettingGuardian($guardianId,"New school news article", "News", "new_news_article",$isOn);
        /*Your child's news article has been published*/
        $this->createSettingGuardian($guardianId,"Your child's news article has been published", "News", "your_child_news_article_published",$isOn);

        /* Attendance */
        /*Lecture attendance*/
        $this->createSettingGuardian($guardianId,"Lecture attendance", "Attendance", "student_lecture_attendance",$isOn);
        /*Daily attendance*/
        $this->createSettingGuardian($guardianId,"Daily attendance", "Attendance", "student_daily_attendance",$isOn);
        /*Attendance defaulters list*/
        $this->createSettingGuardian($guardianId,"Attendance defaulters list", "Attendance", "student_attendance_defaulters_list",$isOn);

        /*Feedback*/
        /*Feedback expiring in 10 minutes*/
        $this->createSettingGuardian($guardianId,"Feedback is expiring in 10 minutes", "Feedback", "feedback_expiring",$isOn);
        /*Today's feedback*/
        $this->createSettingGuardian($guardianId,"Today's feedback", "Feedback", "today_feedback",$isOn);
        /*New feedback doubt message*/
        $this->createSettingGuardian($guardianId,"New feedback doubt message", "Feedback", "new_feedback_doubt_chat_message",$isOn);
        /*Feedback doubt session was closed*/
        $this->createSettingGuardian($guardianId,"Feedback doubt session was closed", "Feedback", "feedback_closed",$isOn);

        /*Quiz*/
        /*Updates on ranking in quiz*/
        $this->createSettingGuardian($guardianId,"Updates on ranking in quiz", "Quiz", "quiz_rank_update",$isOn);

        /*Principal Request*/
        /*Principal request reply*/
        $this->createSettingGuardian($guardianId,"Principal request reply", "Principal Request", "principal_request_reply",$isOn);

        /*Class Teacher Request*/
        /*Class teacher reply*/
        $this->createSettingGuardian($guardianId,"Class teacher request reply", "Class Teacher Request", "class_teacher_request_reply",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingGuardian($guardianId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingGuardian($guardianId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingGuardian($guardianId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Vacancy*/
        /*Vacancy candidate application*/
        $this->createSettingGuardian($guardianId,"Vacancy candidate application", "Vacancy", "vacancy_candidate_application",$isOn);
        /*New message in vacancy chat*/
        $this->createSettingGuardian($guardianId,"New message in vacancy chat", "Vacancy", "new_vacancy_message",$isOn);
        /*Pre interview notification*/
        $this->createSettingGuardian($guardianId,"Pre interview notification", "Vacancy", "pre_interview_notification",$isOn);
        /*Post interview notification*/
        $this->createSettingGuardian($guardianId,"Post interview notification", "Vacancy", "post_interview_notification",$isOn);
        /*Guest teacher review*/
        $this->createSettingGuardian($guardianId,"Guest teacher review", "Vacancy", "guest_teacher_review",$isOn);

        /*Class teacher*/
        /*Class teacher changes*/
        $this->createSettingGuardian($guardianId,"Class teacher changes", "Class Teacher", "class_teacher_changes",$isOn);

        /*School*/
        /*Roll number changed*/
        $this->createSettingGuardian($guardianId,"Roll number changed", "School", "roll_number_changes",$isOn);

        /*Fee*/
        /*Fee payment received*/
        $this->createSettingGuardian($guardianId,"Fee payment received", "Fee", "fee_payment_received",$isOn);
        /*Fee payment notice*/
        $this->createSettingGuardian($guardianId,"Fee payment notice", "Fee", "fee_payment_notice",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingGuardian($guardianId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeTeacherSettings($teacherId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Salary*/
        /*Salary changes*/
        $this->createSettingTeacher($teacherId,"Salary changes", "Salary", "salary_changes",$isOn);
        /*Salary package changes*/
        $this->createSettingTeacher($teacherId,"Salary package changes", "Salary", "salary_package_changes",$isOn);
        /*Salary released*/
        $this->createSettingTeacher($teacherId,"Salary released", "Salary", "salary_released",$isOn);


        /*Achievements*/
        // New achievement awarded notification tag new_achievement_awarded
        $this->createSettingTeacher($teacherId,"New achievement awarded", "Achievements", "new_achievement_awarded",$isOn);

        /*Quiz*/
        /*Pop quiz completed*/
        $this->createSettingTeacher($teacherId,"Pop quiz completed", "Quiz", "quiz_pop_completed",$isOn);

        /*Timetable*/
        /* Receive daily timetable  */
        $this->createSettingTeacher($teacherId,"Daily Timetable", "Timetable", "daily_timetable",$isOn);
        /* Next Lecture */
        $this->createSettingTeacher($teacherId,"Next Lecture", "Timetable", "next_lecture",$isOn);

        /*Holiday*/
        /*Holiday Today*/
        $this->createSettingTeacher($teacherId,"Holiday today", "Holiday", "holiday_today",$isOn);
        /*Holiday appointed*/
        $this->createSettingTeacher($teacherId,"Holiday appointed", "Holiday", "holiday_appointed",$isOn);

        /*Notice*/
        /*School Notice*/
        $this->createSettingTeacher($teacherId,"School notice", "Notice", "notice_school",$isOn);
        /*Class Notice*/
        $this->createSettingTeacher($teacherId,"Class notice", "Notice", "notice_class",$isOn);
        /*Division Notice*/
        $this->createSettingTeacher($teacherId,"Division notice", "Notice", "notice_division",$isOn);
        /*Teachers Notice*/
        $this->createSettingTeacher($teacherId,"Teachers notice", "Notice", "notice_teachers",$isOn);
        /*Employees Notice*/
        $this->createSettingTeacher($teacherId,"Employees notice", "Notice", "notice_employees",$isOn);
        /*Individual Notice*/
        $this->createSettingTeacher($teacherId,"Individual notice", "Notice", "notice_individual",$isOn);
        /*All Class Teacher Notice*/
        $this->createSettingTeacher($teacherId,"All class teachers notice", "Notice", "notice_all_class_teachers",$isOn);
        /*All Subject Teacher Notice*/
        $this->createSettingTeacher($teacherId,"All subject teacher notice", "Notice", "notice_all_subject_teachers",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingTeacher($teacherId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingTeacher($teacherId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Result*/
        /*Subject teacher comment*/
        $this->createSettingTeacher($teacherId,"Comment on students exam results", "Result", "subject_teacher_exam_comment",$isOn);
        /*Class teacher teacher comment*/
        $this->createSettingTeacher($teacherId,"Comment on students main exam results", "Result", "class_teacher_teacher_exam_comment",$isOn);

        /*Exam*/
        /*Exam changes*/
        $this->createSettingTeacher($teacherId,"Changes have been made to exam", "Exam", "exam_changes",$isOn);
        /*Exam one week*/
        $this->createSettingTeacher($teacherId,"One week left for exam to start", "Exam", "exam_one_week",$isOn);
        /*Exam one day*/
        $this->createSettingTeacher($teacherId,"One day left for exam to start", "Exam", "exam_one_day",$isOn);
        /*Exam cancelled*/
        $this->createSettingTeacher($teacherId,"Exam cancelled", "Exam", "exam_cancelled", $isOn);
        /*Exam notification*/
        $this->createSettingTeacher($teacherId,"Exam notification", "Exam", "exam_notification", $isOn);
        /*Main exam notification*/
        $this->createSettingTeacher($teacherId,"Main exam notification", "Exam", "main_exam_notification", $isOn);
        /*Main exam changes*/
        $this->createSettingTeacher($teacherId,"Changes have been made to main exam", "Exam", "main_exam_changes",$isOn);
        /*Main exam completed*/
        $this->createSettingTeacher($teacherId,"Main exam completed", "Exam", "main_exam_completed",$isOn);
        /*Main exam one week*/
        $this->createSettingTeacher($teacherId,"One week left for main exam to start", "Exam", "main_exam_one_week",$isOn);
        /*Main exam one day*/
        $this->createSettingTeacher($teacherId,"One day left for main exam to start", "Exam", "main_exam_one_day",$isOn);
        /*Main exam 15 minutes*/
        $this->createSettingTeacher($teacherId,"15 minutes left for main exam to start", "Exam", "main_exam_15_minutes",$isOn);
        /*Exam completed*/
        $this->createSettingTeacher($teacherId,"Exam completed", "Exam", "exam_completed",$isOn);
        /*Exam 15 minutes*/
        $this->createSettingTeacher($teacherId,"15 minutes left for exam to start", "Exam", "exam_15_minutes",$isOn);

        /*Assignment*/
        /*New Assignment assigned*/
        $this->createSettingTeacher($teacherId,"New assignment assigned", "Assignment", "new_assignment_assigned",$isOn);
        /*Assignment expired*/
        $this->createSettingTeacher($teacherId,"Assignment submission date is over", "Assignment", "assignment_expired",$isOn);
        /*Assignment submitted by student*/
        $this->createSettingTeacher($teacherId,"Assignment submitted by student", "Assignment", "assignment_submitted_by_student",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingTeacher($teacherId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingTeacher($teacherId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingTeacher($teacherId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingTeacher($teacherId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingTeacher($teacherId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingTeacher($teacherId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingTeacher($teacherId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingTeacher($teacherId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingTeacher($teacherId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingTeacher($teacherId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Conversation*/
        /*Game closed*/
        $this->createSettingTeacher($teacherId,"Game closed", "Conversation", "game_closed",$isOn);
        /*Word caught result*/
        $this->createSettingTeacher($teacherId,"Word caught result", "Conversation", "word_caught_result",$isOn);
        /*Word caught*/
        $this->createSettingTeacher($teacherId,"Word caught", "Conversation", "word_caught",$isOn);
        /*New player addition*/
        $this->createSettingTeacher($teacherId,"New player addition", "Conversation", "new_player",$isOn);

        /*Club*/
        /*Club join request result*/
        $this->createSettingTeacher($teacherId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingTeacher($teacherId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingTeacher($teacherId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingTeacher($teacherId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingTeacher($teacherId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingTeacher($teacherId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingTeacher($teacherId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingTeacher($teacherId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingTeacher($teacherId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingTeacher($teacherId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingTeacher($teacherId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingTeacher($teacherId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingTeacher($teacherId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingTeacher($teacherId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingTeacher($teacherId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingTeacher($teacherId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingTeacher($teacherId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingTeacher($teacherId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingTeacher($teacherId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingTeacher($teacherId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingTeacher($teacherId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingTeacher($teacherId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingTeacher($teacherId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingTeacher($teacherId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingTeacher($teacherId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingTeacher($teacherId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingTeacher($teacherId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingTeacher($teacherId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingTeacher($teacherId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingTeacher($teacherId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingTeacher($teacherId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingTeacher($teacherId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*News article needs to be reviewed*/
        $this->createSettingTeacher($teacherId,"News article needs to be reviewed", "News", "news_article_for_review",$isOn);
        /*New comment on news article*/
        $this->createSettingTeacher($teacherId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*New school news article*/
        $this->createSettingTeacher($teacherId,"New school news article", "News", "new_news_article",$isOn);

        /*Attendance*/
        /*Employee hourly attendance*/
        $this->createSettingTeacher($teacherId,"Employee hourly attendance", "Attendance", "employee_hourly_attendance",$isOn);
        /*Employee daily attendance*/
        $this->createSettingTeacher($teacherId,"Employee daily attendance", "Attendance", "employee_daily_attendance",$isOn);
        /*Check-in required for employee daily attendance*/
        $this->createSettingTeacher($teacherId,"Check-in required for employee daily attendance", "Attendance", "check_in_required_employee_daily_attendance",$isOn);
        /*Check-in required for employee hourly attendance*/
        $this->createSettingTeacher($teacherId,"Check-in required for employee hourly attendance", "Attendance", "check_in_required_employee_hourly_attendance",$isOn);
        /*Shift is over*/
        $this->createSettingTeacher($teacherId,"Shift is over", "Attendance", "shift_over",$isOn);
        /*Class teacher daily division attendance*/
        $this->createSettingTeacher($teacherId,"Class teacher take daily division attendance", "Attendance", "class_teacher_daily_attendance",$isOn);
        /*Teacher lecture attendance*/
        $this->createSettingTeacher($teacherId,"Teacher lecture attendance", "Attendance", "teacher_lecture_attendance",$isOn);
        /*Attendance defaulters list*/
        $this->createSettingTeacher($teacherId,"Attendance defaulters list", "Attendance", "class_defaulters_list",$isOn);


        /*Session*/
        /*Lecture chat is active*/
        $this->createSettingTeacher($teacherId,"Lecture chat is active", "Session", "lecture_chat_is_active",$isOn);
        /*New lecture chat message*/
        $this->createSettingTeacher($teacherId,"New lecture chat message", "Session", "new_lecture_chat_message",$isOn);
        /*Session cancelled*/
        $this->createSettingTeacher($teacherId,"Session has been cancelled", "Session", "session_cancelled",$isOn);

        /*Feedback*/
        /*Feedback result*/
        $this->createSettingTeacher($teacherId,"Feedback result", "Feedback", "feedback_result",$isOn);
        /*New feedback doubt message*/
        $this->createSettingTeacher($teacherId,"New feedback doubt message", "Feedback", "new_feedback_doubt_chat_message",$isOn);
        /*Feedback doubt session was closed*/
        $this->createSettingTeacher($teacherId,"Feedback doubt session was closed", "Feedback", "feedback_closed",$isOn);

        /*Assign*/
        /*Your assign task is live*/
        $this->createSettingTeacher($teacherId,"Assign task created by you is now live", "Assign", "your_assign_task_is_live",$isOn);
        /*A new task has been assigned to you*/
        $this->createSettingTeacher($teacherId,"A new task has been assigned to you", "Assign", "new_task_assigned",$isOn);
        /*An assign task has expired*/
        $this->createSettingTeacher($teacherId,"An assign task has expired", "Assign", "assign_task_has_expired",$isOn);
        /*An assign task is going to expire in the next 10 minutes*/
        $this->createSettingTeacher($teacherId,"An assign task is going to expire in the next 10 minutes", "Assign", "assign_task_is_expiring",$isOn);
        /*A new user has been added to an assign task*/
        $this->createSettingTeacher($teacherId,"A new user has been added to an assign task", "Assign", "new_user_added_assign_task",$isOn);
        /*User has been removed from an assign task*/
        $this->createSettingTeacher($teacherId,"User has been removed from an assign task", "Assign", "user_removed_from_assign_task",$isOn);
        /*A step was completed in an assign task*/
        $this->createSettingTeacher($teacherId,"A step was completed in an assign task", "Assign", "step_completed_in_assign_task",$isOn);
        /*A step was marked as incomplete in assign task*/
        $this->createSettingTeacher($teacherId,"A step was marked as incomplete in assign task", "Assign", "step_undo_in_assign_task",$isOn);
        /*New step was added to an assign task*/
        $this->createSettingTeacher($teacherId,"New step was added to an assign task", "Assign", "new_step_added_in_assign",$isOn);
        /*A step was deleted in an assign task*/
        $this->createSettingTeacher($teacherId,"A step was deleted in an assign task", "Assign", "step_deleted_in_assign",$isOn);
        /*Some changes were made to a step in an assign task*/
        $this->createSettingTeacher($teacherId,"Some changes were made to a step in an assign task", "Assign", "step_changed_in_assign",$isOn);
        /*An assign task was deleted*/
        $this->createSettingTeacher($teacherId,"An assign task was deleted", "Assign", "assign_deleted",$isOn);
        /*Some changes were made to an assign task*/
        $this->createSettingTeacher($teacherId,"Some changes were made to an assign task", "Assign", "assign_changes",$isOn);
        /*An assign task was closed by the team leader*/
        $this->createSettingTeacher($teacherId,"An assign task was closed by the team leader", "Assign", "assign_closed",$isOn);
        /*You have received a new message in an assign task*/
        $this->createSettingTeacher($teacherId,"You have received a new message in an assign task", "Assign", "new_assign_message",$isOn);
        /*A new teammate has been added to your list of teammates*/
        $this->createSettingTeacher($teacherId,"A new teammate has been added to your list of teammates", "Assign", "new_teammate_addition",$isOn);
        /*You have been assigned a new team leader and have been added to that team leader's team*/
        $this->createSettingTeacher($teacherId,"You have been assigned a new team leader and have been added to that team leader's team", "Assign", "new_team_leader_addition",$isOn);
        /*A team mate has been removed from your team*/
        $this->createSettingTeacher($teacherId,"A team mate has been removed from your team", "Assign", "team_mate_removal",$isOn);
        /*You have been removed from a team and one of your team leaders is no longer your team leader*/
        $this->createSettingTeacher($teacherId,"You have been removed from a team and one of your team leaders is no longer your team leader", "Assign", "team_leader_removal",$isOn);

        /*Plan*/
        /*Your plan is live*/
        $this->createSettingTeacher($teacherId,"Plan created by you is now live", "Plan", "your_plan_is_live",$isOn);
        /*A new plan has been created involving you*/
        $this->createSettingTeacher($teacherId,"A new plan has been created involving you", "Plan", "new_plan_created",$isOn);
        /*A plan has expired*/
        $this->createSettingTeacher($teacherId,"A plan has expired", "Plan", "plan_has_expired",$isOn);
        /*A plan is going to expire in the next 10 minutes*/
        $this->createSettingTeacher($teacherId,"A plan is going to expire in the next 10 minutes", "Plan", "plan_is_expiring",$isOn);
        /*A new user has been added to plan*/
        $this->createSettingTeacher($teacherId,"A new user has been added to a plan", "Plan", "new_user_added_to_plan",$isOn);
        /*A user has been removed from a plan*/
        $this->createSettingTeacher($teacherId,"A user has been removed from a plan", "Plan", "user_removed_from_plan",$isOn);
        /*A step was completed in a plan*/
        $this->createSettingTeacher($teacherId,"A step was completed in a plan", "Plan", "step_completed_in_plan",$isOn);
        /*A step was marked as incomplete in a plan*/
        $this->createSettingTeacher($teacherId,"A step was marked as incomplete in a plan", "Plan", "step_undo_in_plan",$isOn);
        /*New step was added to a plan*/
        $this->createSettingTeacher($teacherId,"New step was added to a plan", "Plan", "new_step_added_in_plan",$isOn);
        /*A step was deleted in a plan*/
        $this->createSettingTeacher($teacherId,"A step was deleted in a plan", "Plan", "step_deleted_in_plan",$isOn);
        /*Some changes were made to a step in a plan*/
        $this->createSettingTeacher($teacherId,"Some changes were made to a step in a plan", "Plan", "step_changed_in_plan",$isOn);
        /*A plan was deleted*/
        $this->createSettingTeacher($teacherId,"A plan was deleted", "Plan", "plan_deleted",$isOn);
        /*Some changes were made to a plan*/
        $this->createSettingTeacher($teacherId,"Some changes were made to a plan", "Plan", "plan_changes",$isOn);
        /*A plan was closed by the team leader*/
        $this->createSettingTeacher($teacherId,"A plan was closed by the team leader", "Plan", "plan_closed",$isOn);
        /*You have received a new message in a plan*/
        $this->createSettingTeacher($teacherId,"You have received a new message in a plan", "Plan", "new_plan_message",$isOn);

        /*HR Request*/
        /*HR request reply*/
        $this->createSettingTeacher($teacherId,"HR request reply", "HR", "hr_request_reply",$isOn);
        /*Leave application reply*/
        $this->createSettingTeacher($teacherId,"Leave application reply", "HR", "leave_application_reply",$isOn);

        /*Principal Request*/
        /*Principal request reply*/
        $this->createSettingTeacher($teacherId,"Principal request reply", "Principal Request", "principal_request_reply",$isOn);

        /*Supervisor Request*/
        /*New supervisor request*/
        $this->createSettingTeacher($teacherId,"New supervisor request", "Supervisor Request", "new_supervisor_request",$isOn);
        /*Supervisor request cancelled*/
        $this->createSettingTeacher($teacherId,"Supervisor request cancelled", "Supervisor Request", "supervisor_request_cancelled",$isOn);
        /*Supervisor request reply*/
        $this->createSettingTeacher($teacherId,"Supervisor request reply", "Supervisor Request", "supervisor_request_reply",$isOn);

        /*Class Teacher request*/
        /*New class teacher request*/
        $this->createSettingTeacher($teacherId,"New class teacher request", "Class Teacher Request", "new_class_teacher_request",$isOn);
        /*Class teacher request cancelled*/
        $this->createSettingTeacher($teacherId,"Class teacher request cancelled", "Class Teacher Request", "class_teacher_request_cancelled",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingTeacher($teacherId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingTeacher($teacherId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingTeacher($teacherId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Lesson Plan*/
        /*New lesson plan*/
        $this->createSettingTeacher($teacherId,"New lesson plan created", "Lesson Plan", "new_lesson_plan",$isOn);

        /*Employees*/
        /*Your periodic performance review has been submitted by your supervisor.*/
        $this->createSettingTeacher($teacherId,"Your periodic performance review has been submitted by your supervisor.", "Employees", "your_monthly_performance_review_submitted",$isOn);
        /*You need to review an employee's performance.*/
        $this->createSettingTeacher($teacherId,"You need to review an employee's performance.", "Employees", "review_employee_performance",$isOn);
        /*Supervisor related notifications*/
        $this->createSettingTeacher($teacherId,"Supervisor related notifications", "Employees", "supervisor_appointment",$isOn);

        /*Class teacher*/
        /*Class teacher changes*/
        $this->createSettingTeacher($teacherId,"Class teacher changes", "Class Teacher", "class_teacher_changes",$isOn);
        /*Division Monitor*/
        $this->createSettingTeacher($teacherId,"Division monitor appointment", "Class Teacher", "division_monitor_appointment",$isOn);

        /*School*/
        /*New teacher addition*/
        $this->createSettingTeacher($teacherId,"New teacher addition", "School", "new_teacher_addition",$isOn);
        /*New principal addition*/
        $this->createSettingTeacher($teacherId,"New principal addition", "School", "new_principal_addition",$isOn);
        /*New trustee addition*/
        $this->createSettingTeacher($teacherId,"New trustee addition", "School", "new_trustee_addition",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingTeacher($teacherId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeStaffSettings($staffId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Salary*/
        /*Salary changes*/
        $this->createSettingStaff($staffId,"Salary changes", "Salary", "salary_changes",$isOn);
        /*Salary package changes*/
        $this->createSettingStaff($staffId,"Salary package changes", "Salary", "salary_package_changes",$isOn);
        /*Salary released*/
        $this->createSettingStaff($staffId,"Salary released", "Salary", "salary_released",$isOn);

        /*Holiday*/
        /*Holiday Today*/
        $this->createSettingStaff($staffId,"Holiday today", "Holiday", "holiday_today",$isOn);
        /*Holiday appointed*/
        $this->createSettingStaff($staffId,"Holiday appointed", "Holiday", "holiday_appointed",$isOn);

        /*Notice*/
        /*School Notice*/
        $this->createSettingStaff($staffId,"School notice", "Notice", "notice_school",$isOn);
        /*Staff Notice*/
        $this->createSettingStaff($staffId,"Staff notice", "Notice", "notice_staff",$isOn);
        /*Employees Notice*/
        $this->createSettingStaff($staffId,"Employees notice", "Notice", "notice_employees",$isOn);
        /*Individual Notice*/
        $this->createSettingStaff($staffId,"Individual notice", "Notice", "notice_individual",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingStaff($staffId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingStaff($staffId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingStaff($staffId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingStaff($staffId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingStaff($staffId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingStaff($staffId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingStaff($staffId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingStaff($staffId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingStaff($staffId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingStaff($staffId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingStaff($staffId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingStaff($staffId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Conversation*/
        /*Game closed*/
        $this->createSettingStaff($staffId,"Game closed", "Conversation", "game_closed",$isOn);
        /*Word caught result*/
        $this->createSettingStaff($staffId,"Word caught result", "Conversation", "word_caught_result",$isOn);
        /*Word caught*/
        $this->createSettingStaff($staffId,"Word caught", "Conversation", "word_caught",$isOn);
        /*New player addition*/
        $this->createSettingStaff($staffId,"New player addition", "Conversation", "new_player",$isOn);

        /*Club*/
        /*Club join request result*/
        $this->createSettingStaff($staffId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingStaff($staffId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingStaff($staffId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingStaff($staffId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingStaff($staffId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingStaff($staffId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingStaff($staffId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingStaff($staffId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingStaff($staffId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingStaff($staffId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingStaff($staffId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingStaff($staffId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingStaff($staffId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingStaff($staffId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingStaff($staffId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingStaff($staffId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingStaff($staffId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingStaff($staffId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingStaff($staffId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingStaff($staffId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingStaff($staffId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingStaff($staffId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingStaff($staffId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingStaff($staffId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingStaff($staffId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingStaff($staffId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingStaff($staffId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingStaff($staffId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingStaff($staffId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingStaff($staffId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingStaff($staffId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingStaff($staffId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*New comment on news article*/
        $this->createSettingStaff($staffId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*New school news article*/
        $this->createSettingStaff($staffId,"New school news article", "News", "new_news_article",$isOn);

        /*Attendance*/
        /*Employee hourly attendance*/
        $this->createSettingStaff($staffId,"Employee hourly attendance", "Attendance", "employee_hourly_attendance",$isOn);
        /*Employee daily attendance*/
        $this->createSettingStaff($staffId,"Employee daily attendance", "Attendance", "employee_daily_attendance",$isOn);
        /*Check-in required for employee daily attendance*/
        $this->createSettingStaff($staffId,"Check-in required for employee daily attendance", "Attendance", "check_in_required_employee_daily_attendance",$isOn);
        /*Check-in required for employee hourly attendance*/
        $this->createSettingStaff($staffId,"Check-in required for employee hourly attendance", "Attendance", "check_in_required_employee_hourly_attendance",$isOn);
        /*Shift is over*/
        $this->createSettingStaff($staffId,"Shift is over", "Attendance", "shift_over",$isOn);

        /*Assign*/
        /*Your assign task is live*/
        $this->createSettingStaff($staffId,"Assign task created by you is now live", "Assign", "your_assign_task_is_live",$isOn);
        /*A new task has been assigned to you*/
        $this->createSettingStaff($staffId,"A new task has been assigned to you", "Assign", "new_task_assigned",$isOn);
        /*An assign task has expired*/
        $this->createSettingStaff($staffId,"An assign task has expired", "Assign", "assign_task_has_expired",$isOn);
        /*An assign task is going to expire in the next 10 minutes*/
        $this->createSettingStaff($staffId,"An assign task is going to expire in the next 10 minutes", "Assign", "assign_task_is_expiring",$isOn);
        /*A new user has been added to an assign task*/
        $this->createSettingStaff($staffId,"A new user has been added to an assign task", "Assign", "new_user_added_assign_task",$isOn);
        /*User has been removed from an assign task*/
        $this->createSettingStaff($staffId,"User has been removed from an assign task", "Assign", "user_removed_from_assign_task",$isOn);
        /*A step was completed in an assign task*/
        $this->createSettingStaff($staffId,"A step was completed in an assign task", "Assign", "step_completed_in_assign_task",$isOn);
        /*A step was marked as incomplete in assign task*/
        $this->createSettingStaff($staffId,"A step was marked as incomplete in assign task", "Assign", "step_undo_in_assign_task",$isOn);
        /*New step was added to an assign task*/
        $this->createSettingStaff($staffId,"New step was added to an assign task", "Assign", "new_step_added_in_assign",$isOn);
        /*A step was deleted in an assign task*/
        $this->createSettingStaff($staffId,"A step was deleted in an assign task", "Assign", "step_deleted_in_assign",$isOn);
        /*Some changes were made to a step in an assign task*/
        $this->createSettingStaff($staffId,"Some changes were made to a step in an assign task", "Assign", "step_changed_in_assign",$isOn);
        /*An assign task was deleted*/
        $this->createSettingStaff($staffId,"An assign task was deleted", "Assign", "assign_deleted",$isOn);
        /*Some changes were made to an assign task*/
        $this->createSettingStaff($staffId,"Some changes were made to an assign task", "Assign", "assign_changes",$isOn);
        /*An assign task was closed by the team leader*/
        $this->createSettingStaff($staffId,"An assign task was closed by the team leader", "Assign", "assign_closed",$isOn);
        /*You have received a new message in an assign task*/
        $this->createSettingStaff($staffId,"You have received a new message in an assign task", "Assign", "new_assign_message",$isOn);
        /*A new teammate has been added to your list of teammates*/
        $this->createSettingStaff($staffId,"A new teammate has been added to your list of teammates", "Assign", "new_teammate_addition",$isOn);
        /*You have been assigned a new team leader and have been added to that team leader's team*/
        $this->createSettingStaff($staffId,"You have been assigned a new team leader and have been added to that team leader's team", "Assign", "new_team_leader_addition",$isOn);
        /*A team mate has been removed from your team*/
        $this->createSettingStaff($staffId,"A team mate has been removed from your team", "Assign", "team_mate_removal",$isOn);
        /*You have been removed from a team and one of your team leaders is no longer your team leader*/
        $this->createSettingStaff($staffId,"You have been removed from a team and one of your team leaders is no longer your team leader", "Assign", "team_leader_removal",$isOn);

        /*Plan*/
        /*Your plan is live*/
        $this->createSettingStaff($staffId,"Plan created by you is now live", "Plan", "your_plan_is_live",$isOn);
        /*A new plan has been created involving you*/
        $this->createSettingStaff($staffId,"A new plan has been created involving you", "Plan", "new_plan_created",$isOn);
        /*A plan has expired*/
        $this->createSettingStaff($staffId,"A plan has expired", "Plan", "plan_has_expired",$isOn);
        /*A plan is going to expire in the next 10 minutes*/
        $this->createSettingStaff($staffId,"A plan is going to expire in the next 10 minutes", "Plan", "plan_is_expiring",$isOn);
        /*A new user has been added to plan*/
        $this->createSettingStaff($staffId,"A new user has been added to a plan", "Plan", "new_user_added_to_plan",$isOn);
        /*A user has been removed from a plan*/
        $this->createSettingStaff($staffId,"A user has been removed from a plan", "Plan", "user_removed_from_plan",$isOn);
        /*A step was completed in a plan*/
        $this->createSettingStaff($staffId,"A step was completed in a plan", "Plan", "step_completed_in_plan",$isOn);
        /*A step was marked as incomplete in a plan*/
        $this->createSettingStaff($staffId,"A step was marked as incomplete in a plan", "Plan", "step_undo_in_plan",$isOn);
        /*New step was added to a plan*/
        $this->createSettingStaff($staffId,"New step was added to a plan", "Plan", "new_step_added_in_plan",$isOn);
        /*A step was deleted in a plan*/
        $this->createSettingStaff($staffId,"A step was deleted in a plan", "Plan", "step_deleted_in_plan",$isOn);
        /*Some changes were made to a step in a plan*/
        $this->createSettingStaff($staffId,"Some changes were made to a step in a plan", "Plan", "step_changed_in_plan",$isOn);
        /*A plan was deleted*/
        $this->createSettingStaff($staffId,"A plan was deleted", "Plan", "plan_deleted",$isOn);
        /*Some changes were made to a plan*/
        $this->createSettingStaff($staffId,"Some changes were made to a plan", "Plan", "plan_changes",$isOn);
        /*A plan was closed by the team leader*/
        $this->createSettingStaff($staffId,"A plan was closed by the team leader", "Plan", "plan_closed",$isOn);
        /*You have received a new message in a plan*/
        $this->createSettingStaff($staffId,"You have received a new message in a plan", "Plan", "new_plan_message",$isOn);

        /*HR Request*/
        /*New HR request*/
        $this->createSettingStaff($staffId,"New HR request", "HR", "new_hr_request",$isOn);
        /*HR request cancelled*/
        $this->createSettingStaff($staffId,"HR request cancelled", "HR", "hr_request_cancelled",$isOn);
        /*HR request reply*/
        $this->createSettingStaff($staffId,"HR request reply", "HR", "hr_request_reply",$isOn);
        /*New leave application*/
        $this->createSettingStaff($staffId,"New leave application", "HR", "new_leave_application",$isOn);
        /*Leave application cancelled*/
        $this->createSettingStaff($staffId,"Leave application cancelled", "HR", "leave_application_cancelled",$isOn);
        /*Leave application reply*/
        $this->createSettingStaff($staffId,"Leave application reply", "HR", "leave_application_reply",$isOn);

        /*Principal Request*/
        /*Principal request reply*/
        $this->createSettingStaff($staffId,"Principal request reply", "Principal Request", "principal_request_reply",$isOn);

        /*Supervisor Request*/
        /*New supervisor request*/
        $this->createSettingStaff($staffId,"New supervisor request", "Supervisor Request", "new_supervisor_request",$isOn);
        /*Supervisor request cancelled*/
        $this->createSettingStaff($staffId,"Supervisor request cancelled", "Supervisor Request", "supervisor_request_cancelled",$isOn);
        /*Supervisor request reply*/
        $this->createSettingStaff($staffId,"Supervisor request reply", "Supervisor Request", "supervisor_request_reply",$isOn);

        /*Enquiry*/
        /*New enquiry*/
        $this->createSettingStaff($staffId,"New enquiry", "Enquiry", "new_enquiry",$isOn);
        /*Enquiry reopened*/
        $this->createSettingStaff($staffId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingStaff($staffId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingStaff($staffId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Vacancy*/
        /*Vacancy candidate application*/
        $this->createSettingStaff($staffId,"Vacancy candidate application", "Vacancy", "vacancy_candidate_application",$isOn);
        /*New message in vacancy chat*/
        $this->createSettingStaff($staffId,"New message in vacancy chat", "Vacancy", "new_vacancy_message",$isOn);
        /*Pre interview notification*/
        $this->createSettingStaff($staffId,"Pre interview notification", "Vacancy", "pre_interview_notification",$isOn);
        /*Post interview notification*/
        $this->createSettingStaff($staffId,"Post interview notification", "Vacancy", "post_interview_notification",$isOn);
        /*Guest teacher review*/
        $this->createSettingStaff($staffId,"Guest teacher review", "Vacancy", "guest_teacher_review",$isOn);

        /*Employees*/
        /*Your periodic performance review has been submitted by your supervisor.*/
        $this->createSettingStaff($staffId,"Your periodic performance review has been submitted by your supervisor.", "Employees", "your_monthly_performance_review_submitted",$isOn);
        /*You need to review an employee's performance.*/
        $this->createSettingStaff($staffId,"You need to review an employee's performance.", "Employees", "review_employee_performance",$isOn);
        /*Supervisor related notifications*/
        $this->createSettingStaff($staffId,"Supervisor related notifications", "Employees", "supervisor_appointment",$isOn);

        /*School*/
        /*New staff addition*/
        $this->createSettingStaff($staffId,"New staff addition", "School", "new_staff_addition",$isOn);
        /*New principal addition*/
        $this->createSettingStaff($staffId,"New principal addition", "School", "new_principal_addition",$isOn);
        /*School bus driver changes*/
        $this->createSettingStaff($staffId,"School bus driver changes", "School", "school_bus_driver_changes",$isOn);
        /*New trustee addition*/
        $this->createSettingStaff($staffId,"New trustee addition", "School", "new_trustee_addition",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingStaff($staffId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializePrincipalSettings($principalId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Salary*/
        /*Salary changes*/
        $this->createSettingPrincipal($principalId,"Salary changes", "Salary", "salary_changes",$isOn);
        /*Salary package changes*/
        $this->createSettingPrincipal($principalId,"Salary package changes", "Salary", "salary_package_changes",$isOn);
        /*Salary released*/
        $this->createSettingPrincipal($principalId,"Salary released", "Salary", "salary_released",$isOn);

        /*Holiday*/
        /*Holiday Today*/
        $this->createSettingPrincipal($principalId,"Holiday today", "Holiday", "holiday_today",$isOn);
        /*Holiday appointed*/
        $this->createSettingPrincipal($principalId,"Holiday appointed", "Holiday", "holiday_appointed",$isOn);

        /*Notice*/
        /*School Notice*/
        $this->createSettingPrincipal($principalId,"School notice", "Notice", "notice_school",$isOn);
        /*Employees Notice*/
        $this->createSettingPrincipal($principalId,"Employees notice", "Notice", "notice_employees",$isOn);
        /*Individual Notice*/
        $this->createSettingPrincipal($principalId,"Individual notice", "Notice", "notice_individual",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingPrincipal($principalId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingPrincipal($principalId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingPrincipal($principalId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingPrincipal($principalId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingPrincipal($principalId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingPrincipal($principalId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingPrincipal($principalId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingPrincipal($principalId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingPrincipal($principalId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingPrincipal($principalId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingPrincipal($principalId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingPrincipal($principalId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Conversation*/
        /*Game closed*/
        $this->createSettingPrincipal($principalId,"Game closed", "Conversation", "game_closed",$isOn);
        /*Word caught result*/
        $this->createSettingPrincipal($principalId,"Word caught result", "Conversation", "word_caught_result",$isOn);
        /*Word caught*/
        $this->createSettingPrincipal($principalId,"Word caught", "Conversation", "word_caught",$isOn);
        /*New player addition*/
        $this->createSettingPrincipal($principalId,"New player addition", "Conversation", "new_player",$isOn);

        /*Club*/
        /*Club join request result*/
        $this->createSettingPrincipal($principalId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingPrincipal($principalId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingPrincipal($principalId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingPrincipal($principalId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingPrincipal($principalId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingPrincipal($principalId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingPrincipal($principalId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingPrincipal($principalId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingPrincipal($principalId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingPrincipal($principalId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingPrincipal($principalId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingPrincipal($principalId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingPrincipal($principalId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingPrincipal($principalId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingPrincipal($principalId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingPrincipal($principalId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingPrincipal($principalId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingPrincipal($principalId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingPrincipal($principalId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingPrincipal($principalId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingPrincipal($principalId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingPrincipal($principalId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingPrincipal($principalId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingPrincipal($principalId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingPrincipal($principalId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingPrincipal($principalId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingPrincipal($principalId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingPrincipal($principalId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingPrincipal($principalId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingPrincipal($principalId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingPrincipal($principalId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingPrincipal($principalId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*New comment on news article*/
        $this->createSettingPrincipal($principalId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*New school news article*/
        $this->createSettingPrincipal($principalId,"New school news article", "News", "new_news_article",$isOn);

        /*Attendance*/
        /*Employee hourly attendance*/
        $this->createSettingPrincipal($principalId,"Employee hourly attendance", "Attendance", "employee_hourly_attendance",$isOn);
        /*Employee daily attendance*/
        $this->createSettingPrincipal($principalId,"Employee daily attendance", "Attendance", "employee_daily_attendance",$isOn);
        /*Check-in required for employee daily attendance*/
        $this->createSettingPrincipal($principalId,"Check-in required for employee daily attendance", "Attendance", "check_in_required_employee_daily_attendance",$isOn);
        /*Check-in required for employee hourly attendance*/
        $this->createSettingPrincipal($principalId,"Check-in required for employee hourly attendance", "Attendance", "check_in_required_employee_hourly_attendance",$isOn);
        /*Shift is over*/
        $this->createSettingPrincipal($principalId,"Shift is over", "Attendance", "shift_over",$isOn);

        /*Assign*/
        /*Your assign task is live*/
        $this->createSettingPrincipal($principalId,"Assign task created by you is now live", "Assign", "your_assign_task_is_live",$isOn);
        /*A new task has been assigned to you*/
        $this->createSettingPrincipal($principalId,"A new task has been assigned to you", "Assign", "new_task_assigned",$isOn);
        /*An assign task has expired*/
        $this->createSettingPrincipal($principalId,"An assign task has expired", "Assign", "assign_task_has_expired",$isOn);
        /*An assign task is going to expire in the next 10 minutes*/
        $this->createSettingPrincipal($principalId,"An assign task is going to expire in the next 10 minutes", "Assign", "assign_task_is_expiring",$isOn);
        /*A new user has been added to an assign task*/
        $this->createSettingPrincipal($principalId,"A new user has been added to an assign task", "Assign", "new_user_added_assign_task",$isOn);
        /*User has been removed from an assign task*/
        $this->createSettingPrincipal($principalId,"User has been removed from an assign task", "Assign", "user_removed_from_assign_task",$isOn);
        /*A step was completed in an assign task*/
        $this->createSettingPrincipal($principalId,"A step was completed in an assign task", "Assign", "step_completed_in_assign_task",$isOn);
        /*A step was marked as incomplete in assign task*/
        $this->createSettingPrincipal($principalId,"A step was marked as incomplete in assign task", "Assign", "step_undo_in_assign_task",$isOn);
        /*New step was added to an assign task*/
        $this->createSettingPrincipal($principalId,"New step was added to an assign task", "Assign", "new_step_added_in_assign",$isOn);
        /*A step was deleted in an assign task*/
        $this->createSettingPrincipal($principalId,"A step was deleted in an assign task", "Assign", "step_deleted_in_assign",$isOn);
        /*Some changes were made to a step in an assign task*/
        $this->createSettingPrincipal($principalId,"Some changes were made to a step in an assign task", "Assign", "step_changed_in_assign",$isOn);
        /*An assign task was deleted*/
        $this->createSettingPrincipal($principalId,"An assign task was deleted", "Assign", "assign_deleted",$isOn);
        /*Some changes were made to an assign task*/
        $this->createSettingPrincipal($principalId,"Some changes were made to an assign task", "Assign", "assign_changes",$isOn);
        /*An assign task was closed by the team leader*/
        $this->createSettingPrincipal($principalId,"An assign task was closed by the team leader", "Assign", "assign_closed",$isOn);
        /*You have received a new message in an assign task*/
        $this->createSettingPrincipal($principalId,"You have received a new message in an assign task", "Assign", "new_assign_message",$isOn);
        /*A new teammate has been added to your list of teammates*/
        $this->createSettingPrincipal($principalId,"A new teammate has been added to your list of teammates", "Assign", "new_teammate_addition",$isOn);
        /*You have been assigned a new team leader and have been added to that team leader's team*/
        $this->createSettingPrincipal($principalId,"You have been assigned a new team leader and have been added to that team leader's team", "Assign", "new_team_leader_addition",$isOn);
        /*A team mate has been removed from your team*/
        $this->createSettingPrincipal($principalId,"A team mate has been removed from your team", "Assign", "team_mate_removal",$isOn);
        /*You have been removed from a team and one of your team leaders is no longer your team leader*/
        $this->createSettingPrincipal($principalId,"You have been removed from a team and one of your team leaders is no longer your team leader", "Assign", "team_leader_removal",$isOn);

        /*Plan*/
        /*Your plan is live*/
        $this->createSettingPrincipal($principalId,"Plan created by you is now live", "Plan", "your_plan_is_live",$isOn);
        /*A new plan has been created involving you*/
        $this->createSettingPrincipal($principalId,"A new plan has been created involving you", "Plan", "new_plan_created",$isOn);
        /*A plan has expired*/
        $this->createSettingPrincipal($principalId,"A plan has expired", "Plan", "plan_has_expired",$isOn);
        /*A plan is going to expire in the next 10 minutes*/
        $this->createSettingPrincipal($principalId,"A plan is going to expire in the next 10 minutes", "Plan", "plan_is_expiring",$isOn);
        /*A new user has been added to plan*/
        $this->createSettingPrincipal($principalId,"A new user has been added to a plan", "Plan", "new_user_added_to_plan",$isOn);
        /*A user has been removed from a plan*/
        $this->createSettingPrincipal($principalId,"A user has been removed from a plan", "Plan", "user_removed_from_plan",$isOn);
        /*A step was completed in a plan*/
        $this->createSettingPrincipal($principalId,"A step was completed in a plan", "Plan", "step_completed_in_plan",$isOn);
        /*A step was marked as incomplete in a plan*/
        $this->createSettingPrincipal($principalId,"A step was marked as incomplete in a plan", "Plan", "step_undo_in_plan",$isOn);
        /*New step was added to a plan*/
        $this->createSettingPrincipal($principalId,"New step was added to a plan", "Plan", "new_step_added_in_plan",$isOn);
        /*A step was deleted in a plan*/
        $this->createSettingPrincipal($principalId,"A step was deleted in a plan", "Plan", "step_deleted_in_plan",$isOn);
        /*Some changes were made to a step in a plan*/
        $this->createSettingPrincipal($principalId,"Some changes were made to a step in a plan", "Plan", "step_changed_in_plan",$isOn);
        /*A plan was deleted*/
        $this->createSettingPrincipal($principalId,"A plan was deleted", "Plan", "plan_deleted",$isOn);
        /*Some changes were made to a plan*/
        $this->createSettingPrincipal($principalId,"Some changes were made to a plan", "Plan", "plan_changes",$isOn);
        /*A plan was closed by the team leader*/
        $this->createSettingPrincipal($principalId,"A plan was closed by the team leader", "Plan", "plan_closed",$isOn);
        /*You have received a new message in a plan*/
        $this->createSettingPrincipal($principalId,"You have received a new message in a plan", "Plan", "new_plan_message",$isOn);

        /*HR Request*/
        /*HR request reply*/
        $this->createSettingPrincipal($principalId,"HR request reply", "HR", "hr_request_reply",$isOn);
        /*Leave application reply*/
        $this->createSettingPrincipal($principalId,"Leave application reply", "HR", "leave_application_reply",$isOn);

        /*Principal Request*/
        /*New principal request*/
        $this->createSettingPrincipal($principalId,"New principal request", "Principal Request", "new_principal_request",$isOn);
        /*Principal request cancelled*/
        $this->createSettingPrincipal($principalId,"Principal request cancelled", "Principal Request", "principal_request_cancelled",$isOn);

        /*Supervisor Request*/
        /*New supervisor request*/
        $this->createSettingPrincipal($principalId,"New supervisor request", "Supervisor Request", "new_supervisor_request",$isOn);
        /*Supervisor request cancelled*/
        $this->createSettingPrincipal($principalId,"Supervisor request cancelled", "Supervisor Request", "supervisor_request_cancelled",$isOn);
        /*Supervisor request reply*/
        $this->createSettingPrincipal($principalId,"Supervisor request reply", "Supervisor Request", "supervisor_request_reply",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingPrincipal($principalId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingPrincipal($principalId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingPrincipal($principalId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Employees*/
        /*Your periodic performance review has been submitted by your supervisor.*/
        $this->createSettingPrincipal($principalId,"Your periodic performance review has been submitted by your supervisor.", "Employees", "your_monthly_performance_review_submitted",$isOn);
        /*You need to review an employee's performance.*/
        $this->createSettingPrincipal($principalId,"You need to review an employee's performance.", "Employees", "review_employee_performance",$isOn);
        /*Supervisor related notifications*/
        $this->createSettingPrincipal($principalId,"Supervisor related notifications", "Employees", "supervisor_appointment",$isOn);

        /*School*/
        /*New principal addition*/
        $this->createSettingPrincipal($principalId,"New principal addition", "School", "new_principal_addition",$isOn);
        /*New trustee addition*/
        $this->createSettingPrincipal($principalId,"New trustee addition", "School", "new_trustee_addition",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingPrincipal($principalId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeTrusteeSettings($trusteeId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Holiday*/
        /*Holiday Today*/
        $this->createSettingTrustee($trusteeId,"Holiday today", "Holiday", "holiday_today",$isOn);

        /*Notice*/
        /*School Notice*/
        $this->createSettingTrustee($trusteeId,"School notice", "Notice", "notice_school",$isOn);
        /*Individual Notice*/
        $this->createSettingTrustee($trusteeId,"Individual notice", "Notice", "notice_individual",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingTrustee($trusteeId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingTrustee($trusteeId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingTrustee($trusteeId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingTrustee($trusteeId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingTrustee($trusteeId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingTrustee($trusteeId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingTrustee($trusteeId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingTrustee($trusteeId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingTrustee($trusteeId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingTrustee($trusteeId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingTrustee($trusteeId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingTrustee($trusteeId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Club*/
        /*Club join request result*/
        $this->createSettingTrustee($trusteeId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingTrustee($trusteeId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingTrustee($trusteeId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingTrustee($trusteeId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingTrustee($trusteeId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingTrustee($trusteeId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingTrustee($trusteeId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingTrustee($trusteeId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingTrustee($trusteeId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingTrustee($trusteeId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingTrustee($trusteeId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingTrustee($trusteeId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingTrustee($trusteeId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingTrustee($trusteeId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingTrustee($trusteeId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingTrustee($trusteeId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingTrustee($trusteeId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingTrustee($trusteeId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingTrustee($trusteeId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingTrustee($trusteeId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingTrustee($trusteeId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingTrustee($trusteeId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingTrustee($trusteeId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingTrustee($trusteeId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingTrustee($trusteeId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingTrustee($trusteeId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingTrustee($trusteeId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingTrustee($trusteeId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingTrustee($trusteeId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingTrustee($trusteeId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingTrustee($trusteeId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingTrustee($trusteeId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*New comment on news article*/
        $this->createSettingTrustee($trusteeId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*New school news article*/
        $this->createSettingTrustee($trusteeId,"New school news article", "News", "new_news_article",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingTrustee($trusteeId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingTrustee($trusteeId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingTrustee($trusteeId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Employees*/
        /*Period employee reviews have been submitted. Please have a look.*/
        $this->createSettingTrustee($trusteeId,"Period employee reviews have been submitted. Please have a look.", "Employees", "monthly_employees_reviews_submitted",$isOn);

        /*Billing*/
        /*Aya app billing related notifications*/
        $this->createSettingTrustee($trusteeId,"Aya app billing related notifications", "Billing", "billing",$isOn);

        /*School*/
        /*New trustee addition*/
        $this->createSettingTrustee($trusteeId,"New trustee addition", "School", "new_trustee_addition",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingTrustee($trusteeId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeExStudentSettings($exStudentId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Notice*/
        /*School Notice*/
        $this->createSettingExStudent($exStudentId,"School notice", "Notice", "notice_school",$isOn);
        /*Ex Students Notice*/
        $this->createSettingExStudent($exStudentId,"Ex Students notice", "Notice", "notice_ex_students",$isOn);
        /*Individual Notice*/
        $this->createSettingExStudent($exStudentId,"Individual notice", "Notice", "notice_individual",$isOn);

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingExStudent($exStudentId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingExStudent($exStudentId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Chat*/
        /*New chat message*/
        $this->createSettingExStudent($exStudentId,"New chat message", "Chat", "new_chat_message",$isOn);
        /*New chat admin appointed*/
        $this->createSettingExStudent($exStudentId,"New chat admin appointed", "Chat", "new_chat_admin",$isOn);
        /*User removed from chat*/
        $this->createSettingExStudent($exStudentId,"User removed from chat", "Chat", "chat_user_removed",$isOn);
        /*New User addition to chat*/
        $this->createSettingExStudent($exStudentId,"New user addition to chat", "Chat", "chat_new_user_addition",$isOn);
        /*User removed as admin of the chat*/
        $this->createSettingExStudent($exStudentId,"User removed as admin of the chat", "Chat", "chat_admin_removed",$isOn);
        /*Changes made to chat*/
        $this->createSettingExStudent($exStudentId,"Changes made to chat", "Chat", "changes_made_to_chat",$isOn);
        /*Chat deleted*/
        $this->createSettingExStudent($exStudentId,"Chat deleted", "Chat", "chat_deleted",$isOn);
        /*New chat created*/
        $this->createSettingExStudent($exStudentId,"New chat created", "Chat", "new_chat_created",$isOn);

        /*Contacts*/
        /*New Connection request*/
        $this->createSettingExStudent($exStudentId,"New Connection request", "Contacts", "new_connection_request",$isOn);
        /*Connection request result*/
        $this->createSettingExStudent($exStudentId,"Connection request result", "Contacts", "connection_request_result",$isOn);

        /*Conversation*/
        /*Game closed*/
        $this->createSettingExStudent($exStudentId,"Game closed", "Conversation", "game_closed",$isOn);
        /*Word caught result*/
        $this->createSettingExStudent($exStudentId,"Word caught result", "Conversation", "word_caught_result",$isOn);
        /*Word caught*/
        $this->createSettingExStudent($exStudentId,"Word caught", "Conversation", "word_caught",$isOn);
        /*New player addition*/
        $this->createSettingExStudent($exStudentId,"New player addition", "Conversation", "new_player",$isOn);

        /*Club*/
        /*Club join request result*/
        $this->createSettingExStudent($exStudentId,"Club join request result", "Club", "club_join_request_result",$isOn);
        /*Club new member joined*/
        $this->createSettingExStudent($exStudentId,"Club new member joined", "Club", "club_new_member_joined",$isOn);
        /*Club new member application denied*/
        $this->createSettingExStudent($exStudentId,"Club new member application denied", "Club", "club_new_member_application_denied",$isOn);
        /*Club member removal from club*/
        $this->createSettingExStudent($exStudentId,"Club member removal from club", "Club", "club_member_removal_from_club",$isOn);
        /*Club new admin creation*/
        $this->createSettingExStudent($exStudentId,"Club new admin creation", "Club", "club_new_admin_creation",$isOn);
        /*Club new admin creation*/
        $this->createSettingExStudent($exStudentId,"Club admin removal", "Club", "club_admin_removal",$isOn);
        /*Club new membership request*/
        $this->createSettingExStudent($exStudentId,"Club new membership request", "Club", "club_new_membership_request",$isOn);
        /*Member has left the club*/
        $this->createSettingExStudent($exStudentId,"Member has left the club", "Club", "club_member_has_left",$isOn);
        /*Changes made to the club*/
        $this->createSettingExStudent($exStudentId,"Changes made to the club", "Club", "club_changes_made",$isOn);
        /*Club deleted*/
        $this->createSettingExStudent($exStudentId,"Club deleted", "Club", "club_deleted",$isOn);
        /*Club image removed*/
        $this->createSettingExStudent($exStudentId,"Club image removed", "Club", "club_image_removed",$isOn);
        /*Club new image removed*/
        $this->createSettingExStudent($exStudentId,"Club new image added", "Club", "club_new_image_added",$isOn);
        /*Club new message*/
        $this->createSettingExStudent($exStudentId,"Club new message", "Club", "club_new_message",$isOn);

        /*Event*/
        /*Event cancelled*/
        $this->createSettingExStudent($exStudentId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event coordinator addition*/
        $this->createSettingExStudent($exStudentId,"Event coordinator addition", "Event", "event_coordinator_addition",$isOn);
        /*Event coordinator removed*/
        $this->createSettingExStudent($exStudentId,"Event coordinator removed", "Event", "event_coordinator_removed",$isOn);
        /*Event notification*/
        $this->createSettingExStudent($exStudentId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingExStudent($exStudentId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingExStudent($exStudentId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingExStudent($exStudentId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingExStudent($exStudentId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingExStudent($exStudentId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingExStudent($exStudentId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event image deleted*/
        $this->createSettingExStudent($exStudentId,"Event image deleted", "Event", "event_image_deleted",$isOn);
        /*New club event*/
        $this->createSettingExStudent($exStudentId,"New club event", "Event", "new_club_event",$isOn);
        /*New school event*/
        $this->createSettingExStudent($exStudentId,"New school event", "Event", "new_school_event",$isOn);
        /*Event has expired*/
        $this->createSettingExStudent($exStudentId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingExStudent($exStudentId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingExStudent($exStudentId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingExStudent($exStudentId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingExStudent($exStudentId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingExStudent($exStudentId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*News*/
        /*New comment on news article*/
        $this->createSettingExStudent($exStudentId,"New comment on news article", "News", "new_comment_on_news_article",$isOn);
        /*New school news article*/
        $this->createSettingExStudent($exStudentId,"New school news article", "News", "new_news_article",$isOn);

        /*Principal Request*/
        /*Principal request reply*/
        $this->createSettingExStudent($exStudentId,"Principal request reply", "Principal Request", "principal_request_reply",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingExStudent($exStudentId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingExStudent($exStudentId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingExStudent($exStudentId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*School*/
        /*School has featured you in their alumina section*/
        $this->createSettingExStudent($exStudentId,"School has featured you in their alumina section", "School", "alumina_feature",$isOn);

        /*Ex Student*/
        /*new ex-student addition*/
        $this->createSettingExStudent($exStudentId,"New ex-student addition", "Ex Student", "new_ex_student_addition",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingExStudent($exStudentId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeSchoolAdminSettings($schoolAdminId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Exam*/
        /*Main exam completed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Main exam completed", "Exam", "main_exam_completed",$isOn);
        /*Exam completed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Exam completed", "Exam", "exam_completed",$isOn);
        /*Exam one day*/
        $this->createSettingSchoolAdmin($schoolAdminId,"One day left for exam to start", "Exam", "exam_one_day",$isOn);
        /*Exam 15 minutes*/
        $this->createSettingSchoolAdmin($schoolAdminId,"15 minutes left for exam to start", "Exam", "exam_15_minutes",$isOn);

        /*Enquiry*/
        /*New enquiry*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New enquiry", "Enquiry", "new_enquiry",$isOn);
        /*Enquiry reopened*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Vacancy*/
        /*Vacancy candidate application*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Vacancy candidate application", "Vacancy", "vacancy_candidate_application",$isOn);
        /*New message in vacancy chat*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New message in vacancy chat", "Vacancy", "new_vacancy_message",$isOn);
        /*Pre interview notification*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Pre interview notification", "Vacancy", "pre_interview_notification",$isOn);
        /*Post interview notification*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Post interview notification", "Vacancy", "post_interview_notification",$isOn);
        /*Guest teacher review*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Guest teacher review", "Vacancy", "guest_teacher_review",$isOn);

        /*Billing*/
        /*Aya app billing related notifications*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Aya app billing related notifications", "Billing", "billing",$isOn);

        /*Attendance*/
        /*Attendance defaulters list*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Attendance defaulters list", "Attendance", "class_defaulters_list",$isOn);

        /*School*/
        /*New school review*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New school review", "School", "new_school_review",$isOn);
        /*New school admin added*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New school admin added", "School", "new_school_admin_addition",$isOn);
        /*School admin deleted*/
        $this->createSettingSchoolAdmin($schoolAdminId,"School admin deleted", "School", "school_admin_deleted",$isOn);
        /*School admin updated*/
        $this->createSettingSchoolAdmin($schoolAdminId,"School admin updated", "School", "school_admin_updated",$isOn);
        /*New trustee addition*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New trustee addition", "School", "new_trustee_addition",$isOn);

        /*Ex Student*/
        /*Alumina application request*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Alumina application request", "Ex Student", "alumina_application_request",$isOn);

        /*Fee*/
        /*Fee payment received*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee payment received", "Fee", "fee_payment_received",$isOn);
        /*Fee plan deleted*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee plan deleted", "Fee", "fee_plan_deleted",$isOn);
        /*Fee plan changed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee plan changed", "Fee", "fee_plan_changed",$isOn);
        /*New fee plan created*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New fee plan created", "Fee", "fee_plan_created",$isOn);
        /*New fee created*/
        $this->createSettingSchoolAdmin($schoolAdminId,"New fee created", "Fee", "fee_created",$isOn);
        /*Fee deleted*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee deleted", "Fee", "fee_deleted",$isOn);
        /*Fee changed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee changed", "Fee", "fee_changed",$isOn);
        /*Fee closed*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee closed", "Fee", "fee_closed",$isOn);
        /*Fee live*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee live", "Fee", "fee_live",$isOn);
        /*Fee notifications*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee notifications", "Fee", "fee_notifications",$isOn);
        /*Fee over due*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Fee over due", "Fee", "fee_over_due",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingSchoolAdmin($schoolAdminId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeGuestSettings($userId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingGuest($userId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request new message*/
        $this->createSettingGuest($userId,"Support request new message", "Support Request", "support_request_new_message",$isOn);
        
        /*Event*/
        /*Event cancelled*/
        $this->createSettingGuest($userId,"Event cancelled", "Event", "event_cancelled",$isOn);
        /*Event notification*/
        $this->createSettingGuest($userId,"Event notification", "Event", "event_notification",$isOn);
        /*Event changes*/
        $this->createSettingGuest($userId,"Event changes", "Event", "event_changes",$isOn);
        /*Event itinerary changes*/
        $this->createSettingGuest($userId,"Event itinerary changes", "Event", "event_itinerary_changes",$isOn);
        /*Event itinerary notification*/
        $this->createSettingGuest($userId,"Event itinerary notification", "Event", "event_itinerary_notification",$isOn);
        /*Event itinerary addition*/
        $this->createSettingGuest($userId,"Event itinerary addition", "Event", "event_itinerary_addition",$isOn);
        /*Event itinerary cancelled*/
        $this->createSettingGuest($userId,"Event itinerary cancelled", "Event", "event_itinerary_cancelled",$isOn);
        /*Event new image*/
        $this->createSettingGuest($userId,"Event new image addition", "Event", "event_new_image",$isOn);
        /*Event has expired*/
        $this->createSettingGuest($userId,"Event has expired", "Event", "event_has_expired",$isOn);
        /*Event one day notification*/
        $this->createSettingGuest($userId,"Event one day notification", "Event", "event_one_day_notification",$isOn);
        /*Event one hour notification*/
        $this->createSettingGuest($userId,"Event one hour notification", "Event", "event_one_hour_notification",$isOn);
        /*Event live notification*/
        $this->createSettingGuest($userId,"Event live notification", "Event", "event_live_notification",$isOn);
        /*Event itinerary start in five minutes*/
        $this->createSettingGuest($userId,"Event itinerary start in five minutes", "Event", "event_itinerary_five_minutes",$isOn);
        /*Event itinerary is live*/
        $this->createSettingGuest($userId,"Event itinerary is live", "Event", "event_itinerary_live",$isOn);

        /*Enquiry*/
        /*Enquiry reopened*/
        $this->createSettingGuest($userId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingGuest($userId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingGuest($userId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Vacancy*/
        /*New vacancy related to you*/
        $this->createSettingGuest($userId,"New vacancy related to you", "Vacancy", "new_vacancy",$isOn);
        /*Vacancy deleted*/
        $this->createSettingGuest($userId,"Vacancy cancelled", "Vacancy", "vacancy_deleted",$isOn);
        /*Vacancy changes*/
        $this->createSettingGuest($userId,"Vacancy changes", "Vacancy", "vacancy_changes",$isOn);
        /*Vacancy closed*/
        $this->createSettingGuest($userId,"Vacancy closed", "Vacancy", "vacancy_closed",$isOn);
        /*Vacancy application rejected*/
        $this->createSettingGuest($userId,"Vacancy application rejected", "Vacancy", "vacancy_application_rejected",$isOn);
        /*Vacancy application reconsidered*/
        $this->createSettingGuest($userId,"Your previously rejected vacancy application is being reconsidered", "Vacancy", "vacancy_application_reconsidered",$isOn);
        /*Vacancy application shortlisted*/
        $this->createSettingGuest($userId,"Your vacancy application was shortlisted", "Vacancy", "vacancy_application_shortlisted",$isOn);
        /*Vacancy application unlisted*/
        $this->createSettingGuest($userId,"Your vacancy application was unlisted", "Vacancy", "vacancy_application_unlisted",$isOn);
        /*Vacancy application approved*/
        $this->createSettingGuest($userId,"Your vacancy application was approved", "Vacancy", "vacancy_application_approved",$isOn);
        /*Vacancy application declined*/
        $this->createSettingGuest($userId,"Your vacancy application was declined", "Vacancy", "vacancy_application_declined",$isOn);
        /*Vacancy interview request*/
        $this->createSettingGuest($userId,"Vacancy interview request", "Vacancy", "vacancy_interview_request",$isOn);
        /*Vacancy candidate application*/
        $this->createSettingGuest($userId,"Vacancy candidate application", "Vacancy", "vacancy_candidate_application",$isOn);
        /*New message in vacancy chat*/
        $this->createSettingGuest($userId,"New message in vacancy chat", "Vacancy", "new_vacancy_message",$isOn);
        /*Pre interview notification*/
        $this->createSettingGuest($userId,"Pre interview notification", "Vacancy", "pre_interview_notification",$isOn);
        /*Post interview notification*/
        $this->createSettingGuest($userId,"Post interview notification", "Vacancy", "post_interview_notification",$isOn);
        /*Guest teacher review*/
        $this->createSettingGuest($userId,"Guest teacher review", "Vacancy", "guest_teacher_review",$isOn);

        /*Ex Student*/
        /*Alumina application request*/
        $this->createSettingGuest($userId,"Alumina application request", "Ex Student", "alumina_application_request",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingGuest($userId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
    }

    public function initializeMainSettings($mainId){
        /* Call during user creation */
        $isOn = 1;
        /* Use Dark theme */
        /* Use Light theme */ /* Default on */
        /* Use Base theme */

        /*Support Request*/
        /*Support request closed*/
        $this->createSettingMain($mainId,"New support request closed", "Support Request", "support_request_closed",$isOn);
        /*Support request opened*/
        $this->createSettingMain($mainId,"New support request opened", "Support Request", "support_request_opened",$isOn);
        /*Support request new message*/
        $this->createSettingMain($mainId,"Support request new message", "Support Request", "support_request_new_message",$isOn);

        /*Assignment*/
        /*Assignment created with plagiarism checked*/
        $this->createSettingMain($mainId,"Assignment created with plagiarism checked", "Assignment", "assignment_created_with_plagiarism_checked",$isOn);
        /*Assignment submitted for plagiarism check*/
        $this->createSettingMain($mainId,"Assignment submitted for plagiarism check", "Assignment", "assignment_submitted_for_plagiarism_check",$isOn);

        /*Enquiry*/
        /*New enquiry*/
        $this->createSettingMain($mainId,"New enquiry", "Enquiry", "new_enquiry",$isOn);
        /*Enquiry reopened*/
        $this->createSettingMain($mainId,"Enquiry re-opened", "Enquiry", "enquiry_re_opened",$isOn);
        /*Enquiry closed*/
        $this->createSettingMain($mainId,"Enquiry closed", "Enquiry", "enquiry_closed",$isOn);
        /*Enquiry new message*/
        $this->createSettingMain($mainId,"Enquiry new message", "Enquiry", "enquiry_new_message",$isOn);

        /*Billing*/
        /*Aya app billing related notifications*/
        $this->createSettingMain($mainId,"Aya app billing related notifications", "Billing", "billing",$isOn);

        /*School*/
        /*New school admin added*/
        $this->createSettingMain($mainId,"New school admin added", "School", "new_school_admin_addition",$isOn);

        /*Aya*/
        /*Aya welcome notification*/
        $this->createSettingMain($mainId,"Aya welcome notification", "Aya", "welcome_notification",$isOn);
        /*New user created*/
        $this->createSettingMain($mainId,"New user created", "Aya", "new_user_creation",$isOn);
        /*User was blocked*/
        $this->createSettingMain($mainId,"User was blocked", "Aya", "user_was_blocked",$isOn);
        /*User was unblocked*/
        $this->createSettingMain($mainId,"User was unblocked", "Aya", "user_was_un_blocked",$isOn);
        /*User was otp verified*/
        $this->createSettingMain($mainId,"User was otp verified", "Aya", "user_was_otp_verified",$isOn);
        /*Client note reminder*/
        $this->createSettingMain($mainId,"Client note reminder", "Aya", "client_note_reminder",$isOn);
        /*Potential clients found*/
        $this->createSettingMain($mainId,"Potential clients found", "Aya", "potential_clients_found",$isOn);
        /*Failed task*/
        $this->createSettingMain($mainId,"Task failed", "Aya", "failed_task",$isOn);
    }

    public function getIsOnSettingFromTypeIdUserAccountIdAndUserSubAccountType($typeId,$userAccountId,$userSubAccountType){
        try {
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch($userAccountType) {
                case "student": {
                    $stmt = $this->con->prepare("select is_on from settings_students where type_id = ? and student_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "guardian": {
                    $stmt = $this->con->prepare("select is_on from settings_guardians where type_id = ? and guardian_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "teacher": {
                    $stmt = $this->con->prepare("select is_on from settings_teachers where type_id = ? and teacher_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "staff": {
                    $stmt = $this->con->prepare("select is_on from settings_staff where type_id = ? and staff_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "principal": {
                    $stmt = $this->con->prepare("select is_on from settings_principals where type_id = ? and principal_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "exstudent": {
                    $stmt = $this->con->prepare("select is_on from settings_ex_students where type_id = ? and ex_student_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "guest": {
                    $stmt = $this->con->prepare("select is_on from settings_guests where type_id = ? and user_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "schooladmin": {
                    $stmt = $this->con->prepare("select is_on from settings_school_admins where type_id = ? and school_admin_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "trustee": {
                    $stmt = $this->con->prepare("select is_on from settings_trustees where type_id = ? and trustee_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                case "main": {
                    $stmt = $this->con->prepare("select is_on from settings_main where type_id = ? and main_id = ?;");
                    $stmt->bind_param("si", $typeId,$userAccountId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($isOn);
                        $stmt->fetch();
                        $stmt->close();
                        return $isOn;
                    } else {
                        $stmt->close();
                        return 1;
                    }
                }break;

                default:{
                    return 1;
                }break;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 1;
        }
    }


}

