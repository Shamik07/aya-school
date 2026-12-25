<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class general
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    // Check if the point sits exactly on one of the vertices?

    public function pointInPolygon($point, $polygon)
    {

        // Transform string coordinates into arrays with x and y values
        $vertices = array();
        foreach ($polygon as $vertex) {
            $vertices[] = $this->pointStringToCoordinates($vertex);
        }

        // Check if the point sits exactly on a vertex
        if ($this->pointOnVertex($point, $vertices) == true) {
            return true;
        }

        // Check if the point is inside the polygon or on the boundary
        $intersections = 0;
        $vertices_count = count($vertices);

        for ($i = 1; $i < $vertices_count; $i++) {
            $vertex1 = $vertices[$i - 1];
            $vertex2 = $vertices[$i];
            if ($vertex1['y'] == $vertex2['y'] and $vertex1['y'] == $point['y'] and $point['x'] > min($vertex1['x'], $vertex2['x']) and $point['x'] < max($vertex1['x'], $vertex2['x'])) { // Check if point is on an horizontal polygon boundary
                return true;
            }
            if ($point['y'] > min($vertex1['y'], $vertex2['y']) and $point['y'] <= max($vertex1['y'], $vertex2['y']) and $point['x'] <= max($vertex1['x'], $vertex2['x']) and $vertex1['y'] != $vertex2['y']) {
                $xinters = ($point['y'] - $vertex1['y']) * ($vertex2['x'] - $vertex1['x']) / ($vertex2['y'] - $vertex1['y']) + $vertex1['x'];
                if ($xinters == $point['x']) { // Check if point is on the polygon boundary (other than horizontal)
                    return true; // "boundary"
                }
                if ($vertex1['x'] == $vertex2['x'] || $point['x'] <= $xinters) {
                    $intersections++;
                }
            }
        }
        // If the number of edges we passed through is odd, then it's in the polygon.
        if ($intersections % 2 != 0) {
            return true; // "inside"
        } else {
            return false;/// "outside"
        }
    }

    function pointOnVertex($point, $vertices)
    {
        foreach ($vertices as $vertex) {
            if ($point == $vertex) {
                return true;
            }
        }
        return false;
    }

    function pointStringToCoordinates($pointString)
    {
        $coordinates = explode(" ", $pointString);
        return array("x" => $coordinates[0], "y" => $coordinates[1]);
    }

    function distanceBetweenTwoPoints($latitudeFrom, $longitudeFrom, $latitudeTo, $longitudeTo)
    {
        $rad = M_PI / 180;
        //Calculate distance from latitude and longitude
        $theta = $longitudeFrom - $longitudeTo;
        $dist = sin($latitudeFrom * $rad) * sin($latitudeTo * $rad) + cos($latitudeFrom * $rad) * cos($latitudeTo * $rad) * cos($theta * $rad);
        $distance = acos($dist) / $rad * 60 * 1.853;
        $distanceInCm = 100000 * $distance;

        $km = floor($distanceInCm / 100000); // amount of "full" kilometers
        $rkm = $distanceInCm % 100000; // rest

        // amount of "full" meters"
        $cm = $rkm % 100; // rest

        if ($km == 0) {
            $m = floor($rkm / 100);
            $distanceTag = $m . " m";
        } else {
            $m = floor($rkm / 1000);
            $distanceTag = $km . "." . $m . " km";
        }

        return $distanceTag;
    }

    public function valSortAsc($array, $key)
    {
        $c = array();
        //Loop through and get the values of our specified key
        foreach ($array as $k => $v) {
            $b[] = strtolower($v[$key]);
        }
        asort($b);
        foreach ($b as $k => $v) {
            $c[] = $array[$k];
        }
        return $c;
    }

    public function valSortDes($array, $key)
    {
        $c = array();
        //Loop through and get the values of our specified key
        foreach ($array as $k => $v) {
            $b[] = strtolower($v[$key]);
        }
        arsort($b);
        foreach ($b as $k => $v) {
            $c[] = $array[$k];
        }
        return $c;
    }


    public function formatSizeUnits($bytes)
    {
        if ($bytes >= 1073741824) {
            $bytes = number_format($bytes / 1073741824, 2) . ' gb';
        } elseif ($bytes >= 1048576) {
            $bytes = number_format($bytes / 1048576, 2) . ' mb';
        } elseif ($bytes >= 1024) {
            $bytes = number_format($bytes / 1024, 2) . ' kb';
        } elseif ($bytes > 1) {
            $bytes = $bytes . ' bytes';
        } elseif ($bytes == 1) {
            $bytes = $bytes . ' byte';
        } else {
            $bytes = '0 bytes';
        }

        return $bytes;
    }

    public function secondsToHumanReadable($seconds, $requiredParts = null)
    {
        $from     = new \DateTime('@0');
        $to       = new \DateTime("@$seconds");
        $interval = $from->diff($to);
        $str      = '';

        $parts = [
            'y' => 'year',
            'm' => 'month',
            'd' => 'day',
            'h' => 'hour',
            'i' => 'minute',
            's' => 'second',
        ];

        $includedParts = 0;

        foreach ($parts as $key => $text) {
            if ($requiredParts && $includedParts >= $requiredParts) {
                break;
            }

            $currentPart = $interval->{$key};

            if (empty($currentPart)) {
                continue;
            }

            if (!empty($str)) {
                $str .= ', ';
            }

            $str .= sprintf('%d %s', $currentPart, $text);

            if ($currentPart > 1) {
                // handle plural
                $str .= 's';
            }

            $includedParts++;
        }

        return $str;
    }

    public function safeJsonEncode($value, $options = 0, $depth = 512, $utfErrorFlag = false) {
        $encoded = json_encode($value, $options, $depth);
        switch (json_last_error()) {
            case JSON_ERROR_NONE:{
                return $encoded;
            }
            case JSON_ERROR_DEPTH:{
                //return 'Maximum stack depth exceeded'; // or trigger_error() or throw new Exception()
                return false;
            }
            case JSON_ERROR_STATE_MISMATCH:{
                //return 'Underflow or the modes mismatch'; // or trigger_error() or throw new Exception()
                return false;
            }
            case JSON_ERROR_CTRL_CHAR:{
                //return 'Unexpected control character found';
                return false;
            }
            case JSON_ERROR_SYNTAX:{
                //return 'Syntax error, malformed JSON'; // or trigger_error() or throw new Exception()
                return false;
            }
            case JSON_ERROR_UTF8:{
                $clean = $this->utf8ize($value);
                if ($utfErrorFlag) {
                    // 'UTF8 encoding error'
                    return false; // or trigger_error() or throw new Exception()
                }
                return $this->safeJsonEncode($clean, $options, $depth, true);
            }
            default:{
                //'Unknown error'
                return false; // or trigger_error() or throw new Exception()
            }
        }
    }

    public function utf8ize($mixed) {
        if (is_array($mixed)) {
            foreach ($mixed as $key => $value) {
                $mixed[$key] = utf8ize($value);
            }
        } else if (is_string ($mixed)) {
            return utf8_encode($mixed);
        }
        return $mixed;
    }

    public function getRedirected($url)
    {
        try {
            $ch = curl_init();
            curl_setopt($ch, CURLOPT_URL, $url);
            curl_setopt($ch, CURLOPT_HEADER, true);
            curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true); // Must be set to true so that PHP follows any "Location:" header
            curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);

            $a = curl_exec($ch); // $a will contain all headers

            $url = curl_getinfo($ch, CURLINFO_EFFECTIVE_URL); // This is what you need, it will return you the last effective URL

            // Uncomment to see all headers
            /*echo "<pre>";
            print_r($a);
            echo"<br>";
            echo "</pre>";*/

            return $url;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getResponseFromLink($path){
        try {
        $ch = curl_init();
        curl_setopt($ch, CURLOPT_URL,$path);
        curl_setopt($ch, CURLOPT_FAILONERROR,1);
        curl_setopt($ch, CURLOPT_FOLLOWLOCATION,1);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER,1);
        curl_setopt($ch, CURLOPT_TIMEOUT, 15);
        $retValue = curl_exec($ch);
        curl_close($ch);
        header('Content-Type: text/xml');
        return $retValue;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}
/*
    function setUserLastSeen($userId){
        require_once('../dbconnect.php');
        $query = "update users set user_last_seen = ? where users.user_id = $userId";

        $stmt = $mysqli->prepare($query);

        $userLastSeen = getServerTimeComplete();

        $stmt->bind_param("s", $userLastSeen); // Doing this way is faster compared to direct post, Prevents SQL injection attacks}else{

        $stmt->execute();
    }

    function isUserOnline($userId){
        require_once('../dbconnect.php');
        $query = "select user_last_seen from users where user_id= ? limit 1";
        $stmt = $mysqli->prepare($query);
        $stmt->bind_param("s", $userId);
        $stmt->execute();

        $userLastSeen = $stmt->get_result()->fetch_object()->user_last_seen;

        $currentTime = getComplexTime();

        $st_time    =   strtotime($userLastSeen);
        $cur_time   =   strtotime($currentTime);
        $cur_time->modify("-5 second");
        $stmt->close();
        if($cur_time > $st_time){
            setUserOnline($userId,false);
            return false;
        }else{
            setUserOnline($userId,true);
            return true;
        }
    }

    function userExist($profileId){
        require_once('../dbconnect.php');
        $query = "select profile_id from users where profile_id= ?";
        $stmt = $mysqli->prepare($query);
        $stmt->bind_param("s", $profileId);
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
    }

    function userMultiple($profileId){
        require_once('../dbconnect.php');
        $query = "select profile_id from users where profile_id= ?";
        $stmt = $mysqli->prepare($query);
        $stmt->bind_param("s", $profileId);
        $stmt->execute();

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
    }

    function getUserIdFromProfileId($profileId){
        require_once('../dbconnect.php');
        $query = "select user_id from users where profile_id= ? limit 1";
        $stmt = $mysqli->prepare($query);
        $stmt->bind_param("s", $profileId);
        $stmt->execute();
        $userId = $stmt->get_result()->fetch_object()->user_id;
        $stmt->close();
        return $userId;
    }

    function updateUserInitials($userId,$email,$name,$phone,$countryCode,$deviceType,$userGoogleProfilePic){
        require_once('../dbconnect.php');
        $query = "update users set email = IFNULL(?, email), name = IFNULL(?, name), phone = IFNULL(?, phone), country_code = IFNULL(?, country_code), device_type = IFNULL(?, device_type),user_google_profile_pic = IFNULL(?, user_google_profile_pic), date_modified = ? where users.user_id = $userId";

        $dateModified = getServerTimeComplete();
        $stmt = $mysqli->prepare($query);

        $stmt->bind_param("sssssss", $email, $name, $phone, $countryCode, $deviceType, $userGoogleProfilePic, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

        $stmt->execute();
    }

    function createUser($profileId,$email,$name,$phone,$countryCode,$deviceType,$userGoogleProfilePic){
        require_once('../dbconnect.php');
        $query = "insert into users (profile_id, email, name, phone, country_code, device_type, user_google_profile_pic, is_prime, user_blocked, user_blocked_message, user_last_seen, date_created, date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        $dateModified = getServerTimeComplete();
        $dateCreated = getServerTimeComplete();
        $userLastSeen = getServerTimeComplete();
        $isPrime = 0;
        $userBlocked = 0;
        $userBlockedMessage = "Please contact Thinktek customer care at support@shamik.app if you see this message";

        $stmt = $mysqli->prepare($query);

        $stmt->bind_param("sssssssiissss", $profileId, $email, $name, $phone, $countryCode, $deviceType, $userGoogleProfilePic, $isPrime, $userBlocked, $userBlockedMessage, $userLastSeen, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

        $stmt->execute();
    }

    function isUserPrime($userId){
        require_once('../dbconnect.php');
        $query = "select is_prime from users where user_id=$userId limit 1";
        $result = $mysqli->query($query);
        $data = $result->fetch_object()->is_prime;
        header('Content-Type: application/json');
        if($data == 1){
            return true;
        }else{
            return false;
        }
    }
    */
