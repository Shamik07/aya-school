<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class classroom
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'school.php';
        require_once 'division.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();

        /*TODO Enable PDO*/
        //$this->pdo_con = $db->pdoConnect();
    }

    public function createClassroom($schoolId, $classRoomTitle, $classRoomDescription,
                                    $x1Lat, $x2Lat, $x3Lat, $x4Lat,
                                    $x1Lan, $x2Lan, $x3Lan, $x4Lan,
                                    $floor, $classroomLan, $classroomLat,
                                    $classroomHasImage, $classroomImageLink, $classRoomAbb
        , $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isOccupied = 0;
            $isDeleted = 0;
            $stmt = $this->con->prepare("insert into classroom_location (school_id, class_room_title, class_room_description,x1_lan, x2_lan, 
            x3_lan,x4_lan,x1_lat, x2_lat, x3_lat,x4_lat,floor,class_room_lat,class_room_lan,class_room_has_image,class_room_image_link,
            class_room_abb,is_occupied,is_deleted,created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("issddddddddsddissiiiisss", $schoolId, $classRoomTitle, $classRoomDescription, $x1Lat, $x2Lat, $x3Lat, $x4Lat,
                $x1Lan, $x2Lan, $x3Lan, $x4Lan,$floor,$classroomLat,$classroomLan,$classroomHasImage,$classroomImageLink,$classRoomAbb,
                $isOccupied,$isDeleted, $userPrimeId,$userAccountId,$userSubAccountType,$dateCreated,$dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if($stmt->execute()){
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

    public function updateClassroom($classroomId, $classRoomTitle, $classRoomDescription,
                                    $x1Lat, $x2Lat, $x3Lat, $x4Lat,
                                    $x1Lan, $x2Lan, $x3Lan, $x4Lan,
                                    $floor, $classroomLan, $classroomLat,
                                    $classroomHasImage, $classroomImageLink,$classRoomAbb,$isDeleted
        , $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if($isDeleted > 0){
                if($this->setIsDeletedFromClassroomId($classroomId)){
                    return true;
                }else{
                    return false;
                }
            }else{
                $stmt = $this->con->prepare("update classroom_location set class_room_title = ?, class_room_description = ?,
                x1_lan = ?,x2_lan = ?,x3_lan = ?,x4_lan = ?,
                 x1_lat = ?,x2_lat = ?,x3_lat = ?,x4_lat = ?,
                 floor = ?,class_room_lat = ?,class_room_lan = ?,class_room_has_image = ?,
                 class_room_image_link = ?,class_room_abb = ?,created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ? where classroom_location.class_room_location_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("ssddddddddsddissiissi", $classRoomTitle, $classRoomDescription, $x1Lat, $x2Lat, $x3Lat, $x4Lat,
                    $x1Lan, $x2Lan, $x3Lan, $x4Lan, $floor, $classroomLat, $classroomLan, $classroomHasImage, $classroomImageLink,
                    $classRoomAbb, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $classroomId);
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

    public function listOfSchoolClassrooms($schoolId, $isDeleted)
    {
        try {
            $queryListOfClassroom = "SELECT class_room_location_id, class_room_title, class_room_has_image, class_room_image_link,
            class_room_abb, floor, is_deleted, is_occupied FROM classroom_location where is_deleted = $isDeleted 
            and school_id = $schoolId ORDER BY date_created DESC;";
            $responseListOfClassroom = array();
            $division = new division();

            $resultListOfClassroom = mysqli_query($this->con, $queryListOfClassroom);
            while ($row = mysqli_fetch_array($resultListOfClassroom)) {
                $classRoomLocationId = $row['class_room_location_id'];
                $classRoomTitle = $row['class_room_title'];
                $classRoomHasImage = $row['class_room_has_image'];
                $classRoomImageLink = $row['class_room_image_link'];
                $classRoomAbb = $row['class_room_abb'];
                $floor = $row['floor'];
                $isDeleted = $row['is_deleted'];
                $isOccupied = $row['is_occupied'];

                if($isOccupied > 0 and $isDeleted < 1){
                    $schoolDivId = $this->getSchoolDivIdFromClassRoomLocationId($classRoomLocationId);
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                }else{
                    $schoolDivisionName = "";
                }

                array_push($responseListOfClassroom, array(
                    '1' => $classRoomLocationId,
                    '2' => $classRoomTitle,
                    '3' => $floor,
                    '4' => $classRoomAbb,
                    '5' => $isOccupied,
                    '6' => $schoolDivisionName,
                    '7' => $classRoomHasImage,
                    '8' => $classRoomImageLink
                ));
            }

            if (isset($responseListOfClassroom)) {
                return $responseListOfClassroom;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassroomHasImageFromClassroomId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_room_has_image FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($classRoomHasImage);
                $stmt->fetch();
                $stmt->close();
                return $classRoomHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassroomImageLinkFromClassroomId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_room_image_link FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($classRoomImageLink);
                $stmt->fetch();
                $stmt->close();
                return $classRoomImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassroomAbbFromClassroomId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_room_abb FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($classRoomAbb);
                $stmt->fetch();
                $stmt->close();
                return $classRoomAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassroomTitleFromClassroomId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_room_title FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($classRoomTitle);
                $stmt->fetch();
                $stmt->close();
                return $classRoomTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFloorFromClassroomId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT floor FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($floor);
                $stmt->fetch();
                $stmt->close();
                return $floor;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromClassroomId($classroomId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE classroom_location SET is_deleted = ?,date_modified = ? 
            WHERE classroom_location.class_room_location_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $classroomId);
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

    private function getSchoolDivIdFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM classroom_occupied WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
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

    public function getX1LatFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x1_lat FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x1Lat);
                $stmt->fetch();
                $stmt->close();
                return $x1Lat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX1LanFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x1_lan FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x1Lan);
                $stmt->fetch();
                $stmt->close();
                return $x1Lan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX2LatFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x2_lat FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x2Lat);
                $stmt->fetch();
                $stmt->close();
                return $x2Lat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX2LanFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x2_lan FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x2Lan);
                $stmt->fetch();
                $stmt->close();
                return $x2Lan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX3LatFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x3_lat FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x3Lat);
                $stmt->fetch();
                $stmt->close();
                return $x3Lat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX3LanFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x3_lan FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x3Lan);
                $stmt->fetch();
                $stmt->close();
                return $x3Lan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX4LatFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x4_lat FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x4Lat);
                $stmt->fetch();
                $stmt->close();
                return $x4Lat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getX4LanFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT x4_lan FROM classroom_location WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
            if ($stmt->execute()) {
                $stmt->bind_result($x4Lan);
                $stmt->fetch();
                $stmt->close();
                return $x4Lan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setClassRoomIsOccupiedFromSchoolDivIdAndClassRoomLocationId($schoolDivId, $classRoomLocationId)
    {
        try {
            if($this->checkClassRoomLocationIdExistsInClassRoomOccupied($classRoomLocationId)){
                $classRoomOccupiedId = $this->getClassRoomOccupiedIdFromClassRoomLocationId($classRoomLocationId);
                if($this->setSchoolDivIdFromClassRoomOccupiedId($schoolDivId,$classRoomOccupiedId)){
                    $isOccupied = 1;
                    $stmt = $this->con->prepare("UPDATE classroom_location SET is_occupied = ?,date_modified = ? 
                    WHERE classroom_location.class_room_location_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isOccupied, $dateModified, $classRoomLocationId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($result);
                        $stmt->fetch();
                        $stmt->close();
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                }else{
                    return false;
                }
            }else{
                $stmt = $this->con->prepare("insert into classroom_occupied (class_room_location_id, school_div_id) VALUES (?,?);");
                $stmt->bind_param("ii", $classRoomLocationId, $schoolDivId);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if($stmt->execute()){
                    $stmt->close();
                    $isOccupied = 1;
                    $stmt = $this->con->prepare("UPDATE classroom_location SET is_occupied = ?,date_modified = ? 
                    WHERE classroom_location.class_room_location_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isOccupied, $dateModified, $classRoomLocationId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($result);
                        $stmt->fetch();
                        $stmt->close();
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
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

    public function setClassRoomIsNotOccupiedFromSchoolDivIdAndClassRoomLocationId($classRoomLocationId)
    {
        try {
            $isOccupied = 0;
            $stmt = $this->con->prepare("UPDATE classroom_location SET is_occupied = ?,date_modified = ? 
            WHERE classroom_location.class_room_location_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isOccupied, $dateModified, $classRoomLocationId);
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

    private function checkClassRoomLocationIdExistsInClassRoomOccupied($classRoomLocationId)
    {
        try {
           $stmt = $this->con->prepare("SELECT classroom_occupied_id FROM classroom_occupied WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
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
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getClassRoomOccupiedIdFromClassRoomLocationId($classRoomLocationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT classroom_occupied_id FROM classroom_occupied WHERE class_room_location_id = ?;");
            $stmt->bind_param("i", $classRoomLocationId);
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

    public function setSchoolDivIdFromClassRoomOccupiedId($schoolDivId, $classRoomOccupiedId)
    {

        /*TODO Enable PDO*/
        /*try {
            // PDO connection managed via dbconnect::pdoConnect()

            // calling stored procedure command
            $sql = 'CALL UpdateClassroomOccupied(:schoolDivId,:classRoomOccupiedId)';

            // prepare for execution of the stored procedure
            $stmt = $this->pdo_con->prepare($sql);

            // pass value to the command
            $stmt->bindParam(':schoolDivId', $schoolDivId, PDO::PARAM_INT);
            $stmt->bindParam(':classRoomOccupiedId', $classRoomOccupiedId, PDO::PARAM_INT);

            // execute the stored procedure
            $stmt->execute();

            $stmt->closeCursor();

            return 'Done';
        } catch (PDOException $e) {
            die("Error occurred:" . $e->getMessage());
        }*/


        try {
            $stmt = $this->con->prepare("UPDATE classroom_occupied SET school_div_id = ? 
            WHERE classroom_occupied.classroom_occupied_id = ?;");
            $stmt->bind_param("ii", $schoolDivId, $classRoomOccupiedId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualClassroom($classroomId)
    {
        try {
            $queryListOfClassroom = "select class_room_location_id, school_id, is_deleted, is_occupied, class_room_title, class_room_description,
            class_room_has_image, class_room_image_link, class_room_abb, floor, x1_lat, x2_lat, x3_lat, x4_lat, x1_lan, x2_lan, x3_lan, x4_lan 
            class_room_lat, class_room_lan, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_modified from classroom_location where class_room_location_id = $classroomId limit 1;";
            $responseListOfClassroom = array();
            $user = new user();
            $school = new school();
            $division = new division();
            $classroom = new classroom();

            $resultListOfClassroom = mysqli_query($this->con, $queryListOfClassroom);
            while ($row = mysqli_fetch_array($resultListOfClassroom)) {
                $classroomId = $row['class_room_location_id'];
                $schoolId =  $row['school_id'];

                $isDeleted = $row['is_deleted'];
                $isOccupied =  $row['is_occupied'];

                $classroomTitle = $row['class_room_title'];
                $classroomDescription = $row['class_room_description'];
                $classroomHasImage = $row['class_room_has_image'];
                $classroomImageLink = $row['class_room_image_link'];
                $classroomAbb = $row['class_room_abb'];
                $classroomFloor = $row['floor'];

                $classroomP1Lat =  $row['x1_lat'];
                $classroomP2Lat =  $row['x2_lat'];
                $classroomP3Lat =  $row['x3_lat'];
                $classroomP4Lat =  $row['x4_lat'];

                $classroomP1Lan =  $row['x1_lan'];
                $classroomP2Lan =  $row['x2_lan'];
                $classroomP3Lan =  $row['x3_lan'];
                $classroomP4Lan =  $row['x4_lan'];

                $classroomLat =  $row['class_room_lat'];
                $classroomLan =  $row['class_room_lan'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                if($isOccupied > 0){
                    $schoolDivId = $classroom->getSchoolDivIdFromClassRoomLocationId($classroomId);
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                }else{
                    $schoolDivId = 0;
                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);
                
                $responseListOfClassroom = array(
                    '1' => $classroomId,
                    '2' => $isOccupied,

                    '3' => $schoolId,
                    '4' => $schoolName,
                    '5' => $schoolAbb,
                    '6' => $schoolHasImage,
                    '7' => $schoolImageLink,

                    '8' => $classroomTitle,
                    '9' => $classroomDescription,
                    'a' => $classroomHasImage,
                    'b' => $classroomImageLink,
                    'c' => $classroomAbb,

                    'd' => $isDeleted,
                    'e' => $classroomFloor,

                    'f' => $classroomP1Lat,
                    'g' => $classroomP2Lat,
                    'h' => $classroomP3Lat,
                    'i' => $classroomP4Lat,

                    'j' => $classroomP1Lan,
                    'k' => $classroomP2Lan,
                    'l' => $classroomP3Lan,
                    'm' => $classroomP4Lan,

                    'n' => $classroomLat,
                    'o' => $classroomLan,

                    'p' => $schoolDivId,
                    'q' => $divisionName,
                    'r' => $divisionHasImage,
                    's' => $divisionImageLink,
                    't' => $divisionAbb,

                    'u' => $createdByUserName,
                    'v' => $createdByUserHasImage,
                    'w' => $createdByUserImageLink,
                    'x' => $createdByUserAbb,
                    'y' => $createdByUserSubAccountType,
                    'z' => $dateCreated,
                    'a1' => $dateModified
                );
            }

            if (isset($responseListOfClassroom)) {
                return $responseListOfClassroom;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllClassrooms($isDeleted)
    {
        try {
            $queryListOfClassroom = "SELECT * FROM classroom_location where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfClassroom = array();
            $user = new user();
            $school = new school();
            $division = new division();

            $resultListOfClassroom = mysqli_query($this->con, $queryListOfClassroom);
            while ($row = mysqli_fetch_array($resultListOfClassroom)) {

                $classRoomLocationId = $row['class_room_location_id'];
                $classRoomTitle = $row['class_room_title'];
                $classRoomHasImage = $row['class_room_has_image'];
                $classRoomImageLink = $row['class_room_image_link'];
                $classRoomAbb = $row['class_room_abb'];
                $floor = $row['floor'];

                $x1Lat = $row['x1_lat'];
                $x2Lat = $row['x2_lat'];
                $x3Lat = $row['x3_lat'];
                $x4Lat = $row['x4_lat'];

                $x1Lan = $row['x1_lan'];
                $x2Lan = $row['x2_lan'];
                $x3Lan = $row['x3_lan'];
                $x4Lan = $row['x4_lan'];

                $classRoomLat = $row['class_room_lat'];
                $classRoomLan = $row['class_room_lan'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $isOccupied = $row['is_occupied'];

                if($isOccupied > 0 and $isDeleted < 1){
                    $schoolDivId = $this->getSchoolDivIdFromClassRoomLocationId($classRoomLocationId);
                    $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $schoolDivisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivisionImageLink = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                }else{
                    $schoolDivId = 0;
                    $schoolDivisionName = "";
                    $schoolDivisionAbb = "";
                    $schoolDivisionHasImage = 0;
                    $schoolDivisionImageLink = "";
                }

                $dateCreated = $row['date_created'];

                array_push($responseListOfClassroom, array(
                    'class_room_location_id' => $classRoomLocationId,
                    'class_room_title' => $classRoomTitle,
                    'class_room_has_image' => $classRoomHasImage,
                    'class_room_image_link' => $classRoomImageLink,
                    'class_room_abb' => $classRoomAbb,
                    'floor' => $floor,

                    'class_room_x1_lat' => $x1Lat,
                    'class_room_x2_lat' => $x2Lat,
                    'class_room_x3_lat' => $x3Lat,
                    'class_room_x4_lat' => $x4Lat,

                    'class_room_x1_lan' => $x1Lan,
                    'class_room_x2_lan' => $x2Lan,
                    'class_room_x3_lan' => $x3Lan,
                    'class_room_x4_lan' => $x4Lan,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'is_occupied' => $isOccupied,

                    'school_division_id' => $schoolDivId,
                    'school_division_title' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'class_room_lat' => $classRoomLat,
                    'class_room_lan' => $classRoomLan,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfClassroom)) {
                return $responseListOfClassroom;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllClassrooms()
    {
        try {
            $isDeleted = 0;
            $queryListOfClassrooms = "SELECT class_room_location_id, class_room_title, class_room_has_image, class_room_image_link,
            class_room_abb, floor FROM classroom_location where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfClassrooms = array();

            $resultListOfClassrooms = mysqli_query($this->con, $queryListOfClassrooms);
            while ($row = mysqli_fetch_array($resultListOfClassrooms)) {
                $classroomId = $row['class_room_location_id'];
                $classroomTitle = $row['class_room_title'];
                $classroomHasImage = $row['class_room_has_image'];
                $classroomImageLink = $row['class_room_image_link'];
                $classroomAbb = $row['class_room_abb'];
                $classroomFloor = $row['floor'];
                $classroomFloor = "Floor - ".$classroomFloor;

                array_push($responseListOfClassrooms, array(
                    '1' => $classroomId,
                    '2' => $classroomTitle,
                    '3' => $classroomFloor,
                    '4' => $classroomHasImage,
                    '5' => $classroomImageLink,
                    '6' => $classroomAbb
                ));
            }

            if (isset($responseListOfClassrooms)) {
                return $responseListOfClassrooms;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolClassrooms($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfClassrooms = "SELECT class_room_location_id, class_room_title, class_room_has_image, class_room_image_link,
            class_room_abb, floor FROM classroom_location where is_deleted = $isDeleted and school_id = $selectId
            ORDER BY date_created DESC;";
            $responseListOfClassrooms = array();

            $resultListOfClassrooms = mysqli_query($this->con, $queryListOfClassrooms);
            while ($row = mysqli_fetch_array($resultListOfClassrooms)) {
                $classroomId = $row['class_room_location_id'];
                $classroomTitle = $row['class_room_title'];
                $classroomHasImage = $row['class_room_has_image'];
                $classroomImageLink = $row['class_room_image_link'];
                $classroomAbb = $row['class_room_abb'];
                $classroomFloor = $row['floor'];
                $classroomFloor = "Floor - ".$classroomFloor;

                array_push($responseListOfClassrooms, array(
                    '1' => $classroomId,
                    '2' => $classroomTitle,
                    '3' => $classroomFloor,
                    '4' => $classroomHasImage,
                    '5' => $classroomImageLink,
                    '6' => $classroomAbb
                ));
            }

            if (isset($responseListOfClassrooms)) {
                return $responseListOfClassrooms;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

