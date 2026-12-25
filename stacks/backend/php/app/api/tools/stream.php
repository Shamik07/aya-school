<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class stream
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
    
    public function getStreamTitleFromStreamId($streamId){
        try {
            $stmt = $this->con->prepare("select stream_title from stream where stream_id = ?;");
            $stmt->bind_param("i", $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamTitle);
                $stmt->fetch();
                $stmt->close();
                return $streamTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStreamDescriptionFromStreamId($streamId){
        try {
            $stmt = $this->con->prepare("select stream_description from stream where stream_id = ?;");
            $stmt->bind_param("i", $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamDescription);
                $stmt->fetch();
                $stmt->close();
                return $streamDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStreamAbbFromStreamId($streamId){
        try {
            $stmt = $this->con->prepare("select stream_abbreviation from stream where stream_id = ?;");
            $stmt->bind_param("i", $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamAbb);
                $stmt->fetch();
                $stmt->close();
                return $streamAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromStreamId($streamId){
        try {
            $stmt = $this->con->prepare("select is_deleted from stream where stream_id = ?;");
            $stmt->bind_param("i", $streamId);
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

    public function getStreamHasImageFromStreamId($streamId){
        try {
            $stmt = $this->con->prepare("select stream_has_image from stream where stream_id = ?;");
            $stmt->bind_param("i", $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamHasImage);
                $stmt->fetch();
                $stmt->close();
                return $streamHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStreamImageLinkFromStreamId($streamId){
        try {
            $stmt = $this->con->prepare("select stream_image_link from stream where stream_id = ?;");
            $stmt->bind_param("i", $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamImageLink);
                $stmt->fetch();
                $stmt->close();
                return $streamImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStreamIdFromGuestSchoolId($guestSchoolId){
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("select stream_id from stream_schools where guest_school_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $guestSchoolId,$isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($streamId);
                $stmt->fetch();
                $stmt->close();
                return $streamId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestSchoolIdFromStreamSchoolIdAndStreamId($streamSchoolsId, $streamId)
    {
        try {
            $stmt = $this->con->prepare("select guest_school_id from stream_schools where stream_schools_id = ? and stream_id = ?;");
            $stmt->bind_param("ii", $streamSchoolsId, $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId);
                $stmt->fetch();
                $stmt->close();
                return $guestSchoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createStream($streamTitle,$streamDescription,$streamHasImage,$streamImageLink,$streamAbb,
                                 $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO stream (stream_title, stream_abbreviation, stream_has_image,stream_image_link,stream_description,         
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("ssissiiisss", $streamTitle, $streamAbb, $streamHasImage,$streamImageLink,$streamDescription,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateStream($streamId,$streamTitle,$streamDescription,$streamHasImage,$streamImageLink,$streamAbb,
                                 $isDeleted,$userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE stream SET stream_title = ?, stream_abbreviation = ?, stream_has_image = ?,
            stream_image_link = ?,stream_description = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE stream.stream_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssissiiissi", $streamTitle, $streamAbb, $streamHasImage, $streamImageLink, $streamDescription,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $streamId);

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

    public function appStructureListOfStreams($isDeleted)
    {
        try {
            $queryListOfStreams = "SELECT stream_id, stream_title, stream_has_image, stream_image_link,
            stream_abbreviation, stream_description, is_deleted, created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type FROM stream where is_deleted = $isDeleted
            ORDER BY stream_title ASC;";
            $responseListOfStreams = array();
            $user = new user();
            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $streamId = $row['stream_id'];
                $streamTitle = $row['stream_title'];
                $streamHasImage = $row['stream_has_image'];
                $streamImageLink = $row['stream_image_link'];
                $streamAbb = $row['stream_abbreviation'];
                $streamDescription = $row['stream_description'];
                $isDeleted = $row['is_deleted'];
                
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $numberOfUnDeletedSchoolStreams = $this->getNumberOfUnDeletedStreamSchoolsFromStreamId($streamId);

                array_push($responseListOfStreams, array(
                    '1' => $streamId,
                    '2' => $streamTitle,
                    '3' => $streamDescription,
                    '4' => $streamAbb,
                    '5' => $streamHasImage,
                    '6' => $streamImageLink,
                    '7' => $isDeleted,
                    '8' => $createdByUserName,
                    '9' => $numberOfUnDeletedSchoolStreams
                ));
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfUnDeletedStreamSchoolsFromStreamId($streamId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT stream_schools_id FROM stream_schools WHERE stream_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $streamId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                $numRows = $stmt->num_rows;
                $stmt->close();
                return $numRows;
            }else{
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getIndividualStream($streamId)
    {
        try {
            $queryListOfStreams = "SELECT * FROM stream where stream_id = $streamId
            ORDER BY date_created DESC;";
            $responseListOfStreams = array();
            $user = new user();
            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $streamId = $row['stream_id'];
                $streamTitle = $row['stream_title'];
                $streamHasImage = $row['stream_has_image'];
                $streamImageLink = $row['stream_image_link'];
                $streamAbb = $row['stream_abbreviation'];
                $streamDescription = $row['stream_description'];
                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if($createdByUserHasImage > 0){
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                }else{
                    $createdByUserImageLink = "";
                }

                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($row['date_modified']);

                $responseListOfStreams = array(
                    '1' => $streamId,
                    '2' => $streamTitle,
                    '3' => $streamDescription,
                    '4' => $streamAbb,
                    '5' => $streamHasImage,
                    '6' => $streamImageLink,
                    '7' => $isDeleted,
                    '8' => $createdByUserName,
                    '9' => $createdByUserHasImage,
                    'a' => $createdByUserImageLink,
                    'b' => $createdByUserAbb,
                    'c' => $createdByUserSubAccountType,
                    'd' => $dateCreated,
                    'e' => $dateModified
                );
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllStreams()
    {
        try {
            $isDeleted = 0;
            $queryListOfStreams = "SELECT * FROM stream where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfStreams = array();

            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $streamId = $row['stream_id'];
                $streamTitle = $row['stream_title'];
                $streamHasImage = $row['stream_has_image'];
                $streamImageLink = $row['stream_image_link'];
                $streamAbb = $row['stream_abbreviation'];
                $streamDescription = $row['stream_description'];

                array_push($responseListOfStreams, array(
                    '1' => $streamId,
                    '2' => $streamTitle,
                    '3' => $streamDescription,
                    '4' => $streamHasImage,
                    '5' => $streamImageLink,
                    '6' => $streamAbb
                ));
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolStream($selectId,$userAccountType)
    {
        try {
            $school = new school();
            $stream = new stream();

            if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($selectId);
            }else{
                $guestSchoolId = $selectId;
            }

            $isDeleted = 0;
            $queryListOfStreams = "SELECT stream_id FROM stream_schools where is_deleted = $isDeleted
            and guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
            $responseListOfStreams = array();

            $resultListOfStreams = mysqli_query($this->con, $queryListOfStreams);
            while ($row = mysqli_fetch_array($resultListOfStreams)) {
                $streamId = $row['stream_id'];
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamDescription = $stream->getStreamDescriptionFromStreamId($streamId);

                array_push($responseListOfStreams, array(
                    '1' => $streamId,
                    '2' => $streamTitle,
                    '3' => $streamDescription,
                    '4' => $streamHasImage,
                    '5' => $streamImageLink,
                    '6' => $streamAbb
                ));
            }

            if (isset($responseListOfStreams)) {
                return $responseListOfStreams;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

