<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class discuss
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'student.php';
        require_once 'classes.php';
        require_once 'subject.php';
        require_once 'school.php';
        require_once 'employees.php';
        require_once 'guardian.php';
        require_once 'user.php';
        require_once 'division.php';
        require_once 'general.php';
        require_once 'exStudent.php';
        require_once 'club.php';
        require_once 'event.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function initializeDiscussPoll($discussId, $title)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss_polls (discuss_id,title,vote_count,date_created,date_modified) 
            VALUES (?,?,?,?,?)");
            $voteCount = 0;
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("isiss", $discussId, $title, $voteCount, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createPrimeSchoolDiscuss($schoolId, $hasMessage, $message, $hasImage, $imageLink, $hasPoll,
                                             $numberOfOptions, $pollOneTitle, $pollTwoTitle, $pollThreeTitle,
                                             $pollFourTitle, $pollFiveTitle, $pollExpiryDate, $answerRoom,
                                             $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified, has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $school = new school();
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "guestschool";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?);");
                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $discussUserId = mysqli_insert_id($this->con);
                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) 
                VALUES (?,?,?,?,?,?,?,?,?);");
                $isFav = 0;
                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_guest_schools (discuss_id,guest_school_id, date_created, 
                date_modified) VALUES (?,?,?,?);");

                $stmt->bind_param("iiss", $discussId, $guestSchoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createSchoolDiscuss($guestSchoolId, $hasMessage, $message, $hasImage, $imageLink, $hasPoll, $numberOfOptions,
                                        $pollOneTitle, $pollTwoTitle, $pollThreeTitle, $pollFourTitle,
                                        $pollFiveTitle, $pollExpiryDate, $answerRoom, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "guestschool";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 0;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_guest_schools (discuss_id,guest_school_id, date_created, 
                date_modified) VALUES (?,?,?,?);");

                $stmt->bind_param("iiss", $discussId, $guestSchoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createClubDiscuss($clubId, $schoolId, $hasMessage, $message, $hasImage,
                                      $imageLink, $hasPoll, $numberOfOptions, $pollOneTitle,
                                      $pollTwoTitle, $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                      $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "club";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_club (discuss_id,club_id, school_id, date_created, 
                date_modified) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiss", $discussId, $clubId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createPrimeEventDiscuss($eventId, $schoolId, $hasMessage, $message, $hasImage,
                                            $imageLink, $hasPoll, $numberOfOptions, $pollOneTitle,
                                            $pollTwoTitle, $pollThreeTitle, $pollFourTitle, $pollFiveTitle,
                                            $pollExpiryDate, $answerRoom, $userPrimeId, $userAccountId,
                                            $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "event";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {

                $discussId = mysqli_insert_id($this->con);

                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_events (discuss_id,event_id, school_id, date_created, 
                date_modified) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiss", $discussId, $eventId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createEventDiscuss($eventId, $hasMessage, $message, $hasImage, $imageLink, $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                       $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate, $answerRoom, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "event";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 0;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_events (discuss_id,event_id, school_id, date_created, date_modified) VALUES (?,?,?,?,?);");
                $event = new event();
                $schoolId = $event->getSchoolIdFromEventId($eventId);
                $stmt->bind_param("iiiss", $discussId, $eventId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createSubjectDiscuss($subjectId, $schoolId,$hasMessage, $message, $hasImage, $imageLink, $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                         $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate, $studentAnswerRoom, $teacherAnswerRoom,
                                         $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "subject";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $studentAnswerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {

                $discussId = mysqli_insert_id($this->con);

                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_subjects (discuss_id,subject_id,school_class_id,school_id,teacher_answer_room,
                teacher_messages_count,date_created, date_modified) VALUES (?,?,?,?,?,?,?,?);");
                $subject = new subject();
                $classes = new classes();
                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $schoolClassId = $classes->getSchoolClassIdFromCourseYearId($courseYearId);
                $teacherMessageCount = 0;
                $stmt->bind_param("iiiisiss", $discussId, $subjectId, $schoolClassId, $schoolId, $teacherAnswerRoom, $teacherMessageCount, $dateCreated, $dateModified);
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

    public function createStudentClassDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                              $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                              $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                              $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");


            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "studentclass";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated,$hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {

                $discussId = mysqli_insert_id($this->con);

                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_students (discuss_id,student_id,school_id,school_class_id,
                date_created, date_modified) VALUES (?,?,?,?,?,?);");

                $student = new student();
                $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
                $stmt->bind_param("iiiiss", $discussId, $userAccountId, $schoolId, $schoolClassId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createTeachersDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                          $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                          $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                          $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "teachers";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated,$hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_teachers (discuss_id,teacher_id,school_id,date_created, date_modified) VALUES (?,?,?,?,?);");
                $stmt->bind_param("iiiss", $discussId, $userAccountId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createEmployeesDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink, $hasPoll,
                                           $numberOfOptions, $pollOneTitle, $pollTwoTitle, $pollThreeTitle,
                                           $pollFourTitle, $pollFiveTitle, $pollExpiryDate, $answerRoom,
                                           $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "employees";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_employees (discuss_id,employee_id,school_id,
                date_created, date_modified) VALUES (?,?,?,?,?);");
                $employees = new employees();
                $employeeId = $employees->getEmployeeIdFromUserAccountIdAndUserSubAccountType($userPrimeId, $userAccountId, $userSubAccountType);
                $stmt->bind_param("iiiss", $discussId, $employeeId, $schoolId, $dateCreated, $dateModified);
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

    public function createStaffDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                       $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                       $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                       $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "staff";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_staff (discuss_id,staff_id,school_id,
                date_created, date_modified) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiss", $discussId, $userAccountId, $schoolId, $dateCreated, $dateModified);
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

    public function createGuardianSchoolDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                                $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                                $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                                $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "guardianschool";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_school_guardians (discuss_id,guardian_id,school_id,
                date_created, date_modified) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiss", $discussId, $userAccountId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createGuardianClassDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                               $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                               $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                               $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "guardianclass";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator, $dateCreated, $dateCreated);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $discussUserId = mysqli_insert_id($this->con);
                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_school_class_guardians (discuss_id,school_class_id,guardian_id,school_id,date_created, date_modified) VALUES (?,?,?,?,?,?);");
                $guardian = new guardian();
                $student = new student();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                $schoolClassId = $student->getClassIdFromStudentId($studentId);
                $stmt->bind_param("iiiiss", $discussId, $schoolClassId, $userAccountId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function createExStudentSchoolDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                                 $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle,
                                                 $pollThreeTitle, $pollFourTitle, $pollFiveTitle, $pollExpiryDate,
                                                 $answerRoom, $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "exstudentschool";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated,$hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) 
                VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_school_ex_students (discuss_id,ex_student_id,school_id,
                date_created, date_modified) VALUES (?,?,?,?,?);");

                $stmt->bind_param("iiiss", $discussId, $userAccountId, $schoolId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function createExStudentClassDiscuss($schoolId,$hasMessage, $message, $hasImage, $imageLink,
                                                $hasPoll, $numberOfOptions, $pollOneTitle, $pollTwoTitle, $pollThreeTitle,
                                                $pollFourTitle, $pollFiveTitle, $pollExpiryDate, $answerRoom,
                                                $userPrimeId, $userAccountId, $userSubAccountType, $userId)
    {
        /* create entry in main discuss */
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss (discuss_type, message, has_poll, number_of_options, 
            poll_expiry_date, has_poll_expired,has_image,image_link,answer_room,is_deleted,is_flagged,flag_reviewed,
            flag_count,like_count,fav_count,messages_count,total_vote_count,date_created,date_modified,has_message) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isFlagged = 0;
            $flagReviewed = 0;
            $flagCount = 0;
            $likeCount = 0;
            $favCount = 0;
            $messageCount = 0;
            $totalVoteCount = 0;
            $hasPollExpired = 0;
            $discussType = "exstudentclass";

            $dateCreated = getServerTimeComplete();
            if($hasPoll == 0){
                $pollExpiryDate = $dateCreated;
            }

            $stmt->bind_param("ssiisiissiiiiiiiissi",
                $discussType, $message, $hasPoll, $numberOfOptions,
                $pollExpiryDate, $hasPollExpired, $hasImage, $imageLink, $answerRoom, $isDeleted, $isFlagged, $flagReviewed,
                $flagCount, $likeCount, $favCount, $messageCount, $totalVoteCount, $dateCreated, $dateCreated, $hasMessage);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Create entry in discuss user */
                $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked, is_prime, 
                has_flagged,has_answered_poll,is_mute,is_creator,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");

                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 1;

                $stmt->bind_param("iiiiiiiiss",
                    $discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator,
                    $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();

                $discussUserId = mysqli_insert_id($this->con);

                $stmt->close();

                /* If user is prime add to discuss prime users */
                $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");

                $isFav = 0;

                $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                    $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                $stmt->execute();
                $stmt->close();

                /* Update entry of discuss user id in discuss table*/
                $stmt = $this->con->prepare("UPDATE discuss SET created_by_discuss_user_id = ?,date_modified = ? WHERE discuss.discuss_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $discussUserId, $dateModified, $discussId);
                $stmt->execute();
                $stmt->close();

                /* If has polls create entry in polls table */
                if ($hasPoll) {
                    switch ($numberOfOptions) {
                        case 0: {
                            /* Do nothing */
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                        }
                            break;

                        case 2: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;

                        case 3: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                        }
                            break;

                        case 4: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                        }
                            break;

                        case 5: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                            $this->initializeDiscussPoll($discussId, $pollThreeTitle);
                            $this->initializeDiscussPoll($discussId, $pollFourTitle);
                            $this->initializeDiscussPoll($discussId, $pollFiveTitle);
                        }
                            break;

                        default: {
                            $this->initializeDiscussPoll($discussId, $pollOneTitle);
                            $this->initializeDiscussPoll($discussId, $pollTwoTitle);
                        }
                            break;
                    }
                }

                /* Create entry in sub discuss table */
                $stmt = $this->con->prepare("INSERT INTO discuss_school_class_ex_students (discuss_id,ex_student_id,school_id,ex_student_class_id,
                date_created, date_modified) VALUES (?,?,?,?,?,?);");

                $exStudent = new exStudent();
                $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentId($userAccountId);

                $stmt->bind_param("iiiiss", $discussId, $userAccountId, $schoolId, $exStudentClassId, $dateCreated, $dateModified); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function listOfSchoolPrimeUserDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $school = new school();
            $discuss = new discuss();

            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            $discussType = "guestschool";
            $discussSubtitle = "";
            $responseListOfGuestSchoolDiscuss = array();

            $queryListOfGuestSchoolDiscuss = "select date_created, discuss_id from discuss_guest_schools 
            where guest_school_id = $guestSchoolId order by date_created desc limit 50;";
            $resultListOfGuestSchoolDiscuss = mysqli_query($this->con, $queryListOfGuestSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuestSchoolDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuestSchoolDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuestSchoolDiscuss)) {
                return $responseListOfGuestSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDiscuss($guestSchoolId, $userId)
    {
        try {
            $discuss = new discuss();

            $discussType = "guestschool";
            $discussSubtitle = "";
            $responseListOfGuestSchoolDiscuss = array();

            $queryListOfGuestSchoolDiscuss = "select date_created, discuss_id from discuss_guest_schools 
            where guest_school_id = $guestSchoolId order by date_created desc limit 50;";
            $resultListOfGuestSchoolDiscuss = mysqli_query($this->con, $queryListOfGuestSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuestSchoolDiscuss = $discuss->getNonPrimeDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuestSchoolDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userId, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuestSchoolDiscuss)) {
                return $responseListOfGuestSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClubDiscuss($clubId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "club";
            $responseListOfClubDiscuss = array();

            $queryListOfClubDiscuss = "select discuss_id, date_created from discuss_club where club_id = $clubId 
            order by date_created desc;";
            $resultListOfClubDiscuss = mysqli_query($this->con, $queryListOfClubDiscuss);
            while ($row = mysqli_fetch_array($resultListOfClubDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussDateCreated = $row['date_created'];
                $discussIsDeleted = $this->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;
                    $discussSubTitle = $this->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId, $discussType);

                    $responseListOfClubDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfClubDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubTitle);
                }
            }

            if (isset($responseListOfClubDiscuss)) {
                return $responseListOfClubDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSubjectDiscuss($subjectId, $schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "subject";
            $discussSubtitle = "";
            $responseListOfSubjectDiscuss = array();

            $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
            date_created, discuss_id from discuss_subjects where subject_id = $subjectId 
            and school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
            while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                    $discussTeacherMessagesCount = $row['teacher_messages_count'];
                    $discussDateCreated = $row['date_created'];

                    $responseListOfSubjectDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSubjectDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfSubjectDiscuss)) {
                return $responseListOfSubjectDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentClassDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $student = new student();
            $discuss = new discuss();

            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
            $discussType = "studentclass";
            $discussSubtitle = "";
            $responseListOfStudentClassDiscuss = array();

            $queryListOfStudentClassDiscuss = "select date_created, discuss_id from discuss_students 
            where school_class_id = $schoolClassId and school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfStudentClassDiscuss = mysqli_query($this->con, $queryListOfStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStudentClassDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStudentClassDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStudentClassDiscuss)) {
                return $responseListOfStudentClassDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $student = new student();
            $subject = new subject();
            $classes = new classes();
            $discuss = new discuss();
            $general = new general();

            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);

            $responseListOfStudentNew = array();

            $discussSubjectType = "subject";
            $isDeleted = 0;

            $queryListOfStudentSubjects = "select subject_id from subject_students where student_id = $userAccountId 
            and school_id = $schoolId and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfStudentSubjects = mysqli_query($this->con, $queryListOfStudentSubjects);
            while ($row = mysqli_fetch_array($resultListOfStudentSubjects)) {
                $subjectId = $row['subject_id'];
                $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
                date_created, discuss_id from discuss_subjects where subject_id = $subjectId 
                and school_id = $schoolId order by date_created desc limit 5;";
                $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
                while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                    $discussId = $row['discuss_id'];
                    $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                    if ($discussIsDeleted > 0) {
                        /* Do nothing */
                    } else {
                        $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                        $discussTeacherMessagesCount = $row['teacher_messages_count'];
                        $discussDateCreated = $row['date_created'];
                        $responseListOfStudentNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                            $responseListOfStudentNew, $discussSubjectType,
                            $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                            $discussDateCreated, $userPrimeId, $userAccountId,
                            $userSubAccountType, $discussSubtitle);
                    }
                }
            }

            $discussStudentClassType = "studentclass";
            $discussSubtitle = $classes->getClassNameFromSchoolClassId($schoolClassId);

            $queryListOfStudentClassDiscuss = "select date_created, discuss_id from discuss_students 
            where school_class_id = $schoolClassId 
            and school_id = $schoolId order by date_created desc limit 5;";
            $resultListOfStudentClassDiscuss = mysqli_query($this->con, $queryListOfStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStudentNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStudentNew, $discussStudentClassType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfStudentNew = $general->valSortDes($responseListOfStudentNew, $key);

            if (isset($responseListOfStudentNew)) {
                return $responseListOfStudentNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $student = new student();
            $subject = new subject();
            $classes = new classes();
            $discuss = new discuss();
            $general = new general();

            $isDeleted = 0;

            $todayDate = getTodayDate();
            $thirtyDayDate = new DateTime($todayDate);
            $thirtyDayDate->modify('-10 day');
            $thirtyDayDate = $thirtyDayDate->format('Y-m-d H:i:s.u');

            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);

            $responseListOfStudentTrendingDiscuss = array();

            $discussSubjectType = "subject";

            $queryListOfStudentSubjects = "select subject_id from subject_students where student_id = $userAccountId 
            and school_id = $schoolId and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfStudentSubjects = mysqli_query($this->con, $queryListOfStudentSubjects);
            while ($row = mysqli_fetch_array($resultListOfStudentSubjects)) {
                $subjectId = $row['subject_id'];
                $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
                date_created, discuss_id from discuss_subjects where subject_id = $subjectId 
                and school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
                $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
                while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                    $discussId = $row['discuss_id'];
                    $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                    if ($discussIsDeleted > 0) {
                        /* Do nothing */
                    } else {
                        $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                        $discussTeacherMessagesCount = $row['teacher_messages_count'];
                        $discussDateCreated = $row['date_created'];
                        $responseListOfStudentTrendingDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                            $responseListOfStudentTrendingDiscuss, $discussSubjectType,
                            $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                            $discussDateCreated, $userPrimeId, $userAccountId,
                            $userSubAccountType, $discussSubtitle);
                    }
                }
            }

            $discussStudentClassType = "studentclass";
            $discussSubtitle = $classes->getClassNameFromSchoolClassId($schoolClassId);

            $queryListOfStudentClassDiscuss = "select date_created, discuss_id from discuss_students 
            where school_class_id = $schoolClassId and school_id = $schoolId and date_created > '$thirtyDayDate' 
            order by date_modified desc limit 5;";
            $resultListOfStudentClassDiscuss = mysqli_query($this->con, $queryListOfStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStudentTrendingDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStudentTrendingDiscuss, $discussStudentClassType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'd';
            $responseListOfStudentTrendingDiscuss = $general->valSortDes($responseListOfStudentTrendingDiscuss, $key);

            if (isset($responseListOfStudentTrendingDiscuss)) {
                return $responseListOfStudentTrendingDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeachersDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "teachers";
            $responseListOfTeachersDiscuss = array();

            $discussSubtitle = "";

            $queryListOfTeachersDiscuss = "select date_created, discuss_id from discuss_teachers 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfTeachersDiscuss = mysqli_query($this->con, $queryListOfTeachersDiscuss);

            while ($row = mysqli_fetch_array($resultListOfTeachersDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeachersDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeachersDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfTeachersDiscuss)) {
                return $responseListOfTeachersDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEmployeesDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "employees";
            $responseListOfEmployeesDiscuss = array();

            $discussSubtitle = "";

            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEmployeesDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEmployeesDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEmployeesDiscuss)) {
                return $responseListOfEmployeesDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $subject = new subject();
            $discuss = new discuss();
            $general = new general();

            $responseListOfTeacherNew = array();
            $isDeleted = 0;
            $discussSubjectType = "subject";
            $queryListOfTeacherSubjects = "select subject_id from subject_teachers where teacher_id = $userAccountId 
            and is_deleted = $isDeleted and school_id = $schoolId order by date_created desc;";
            $resultListOfTeacherSubjects = mysqli_query($this->con, $queryListOfTeacherSubjects);
            while ($row = mysqli_fetch_array($resultListOfTeacherSubjects)) {
                $subjectId = $row['subject_id'];
                $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
                date_created, discuss_id from discuss_subjects where subject_id = $subjectId 
                and school_id = $schoolId order by date_created desc limit 5;";
                $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
                while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                    $discussId = $row['discuss_id'];
                    $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                    if ($discussIsDeleted > 0) {
                        /* Do nothing */
                    } else {
                        $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                        $discussTeacherMessagesCount = $row['teacher_messages_count'];
                        $discussDateCreated = $row['date_created'];
                        $responseListOfTeacherNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                            $responseListOfTeacherNew, $discussSubjectType,
                            $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                            $discussDateCreated, $userPrimeId, $userAccountId,
                            $userSubAccountType, $discussSubtitle);
                    }
                }
            }

            $discussTeachersType = "teachers";
            $discussSubtitle = "Teachers";
            $queryListOfTeachersDiscuss = "select date_created, discuss_id from discuss_teachers 
            where school_id = $schoolId order by date_created desc limit 5;";
            $resultListOfTeachersDiscuss = mysqli_query($this->con, $queryListOfTeachersDiscuss);;
            while ($row = mysqli_fetch_array($resultListOfTeachersDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeacherNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeacherNew, $discussTeachersType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussEmployeesType = "employees";
            $discussSubtitle = "Employees";
            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId order by date_created desc limit 5;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeacherNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeacherNew, $discussEmployeesType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfTeacherNew = $general->valSortDes($responseListOfTeacherNew, $key);

            if (isset($responseListOfTeacherNew)) {
                return $responseListOfTeacherNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $subject = new subject();
            $discuss = new discuss();
            $general = new general();

            $isDeleted = 0;

            $todayDate = getTodayDate();
            $thirtyDayDate = new DateTime($todayDate);
            $thirtyDayDate->modify('-10 day');
            $thirtyDayDate = $thirtyDayDate->format('Y-m-d H:i:s.u');

            $responseListOfTeacherTrending = array();

            $discussSubjectType = "subject";
            $queryListOfTeacherSubjects = "select subject_id from subject_teachers where teacher_id = $userAccountId 
            and school_id = $schoolId and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfTeacherSubjects = mysqli_query($this->con, $queryListOfTeacherSubjects);
            while ($row = mysqli_fetch_array($resultListOfTeacherSubjects)) {
                $subjectId = $row['subject_id'];
                $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
                date_created, discuss_id from discuss_subjects where subject_id = $subjectId 
                and school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
                $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
                while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                    $discussId = $row['discuss_id'];
                    $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                    if ($discussIsDeleted > 0) {
                        /* Do nothing */
                    } else {
                        $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                        $discussTeacherMessagesCount = $row['teacher_messages_count'];
                        $discussDateCreated = $row['date_created'];
                        $responseListOfTeacherTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                            $responseListOfTeacherTrending, $discussSubjectType,
                            $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                            $discussDateCreated, $userPrimeId, $userAccountId,
                            $userSubAccountType, $discussSubtitle);
                    }
                }
            }

            $discussTeachersType = "teachers";
            $discussSubtitle = "";
            $queryListOfTeachersDiscuss = "select date_created, discuss_id from discuss_teachers 
            where school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
            $resultListOfTeachersDiscuss = mysqli_query($this->con, $queryListOfTeachersDiscuss);;
            while ($row = mysqli_fetch_array($resultListOfTeachersDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeacherTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeacherTrending, $discussTeachersType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussEmployeesType = "employees";
            $discussSubtitle = "";
            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeacherTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeacherTrending, $discussEmployeesType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'd';
            $responseListOfTeacherTrending = $general->valSortDes($responseListOfTeacherTrending, $key);

            if (isset($responseListOfTeacherTrending)) {
                return $responseListOfTeacherTrending;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianSchoolDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "guardianschool";
            $discussSubtitle = "";
            $responseListOfGuardianSchoolDiscuss = array();

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_school_guardians 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianSchoolDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianSchoolDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuardianSchoolDiscuss)) {
                return $responseListOfGuardianSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianClassDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $guardian = new guardian();
            $student = new student();

            $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
            $schoolClassId = $student->getClassIdFromStudentId($studentId);

            $discussType = "guardianclass";
            $discussSubtitle = "";
            $responseListOfGuardianClassDiscuss = array();

            $queryListOfGuardianClassDiscuss = "select date_created, discuss_id from discuss_school_class_guardians 
            where school_class_id = $schoolClassId and school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfGuardianClassDiscuss = mysqli_query($this->con, $queryListOfGuardianClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianClassDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianClassDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuardianClassDiscuss)) {
                return $responseListOfGuardianClassDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $guardian = new guardian();
            $student = new student();
            $general = new general();

            $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
            $schoolClassId = $student->getClassIdFromStudentId($studentId);

            $responseListOfGuardianNew = array();

            $discussType = "guardianschool";
            $discussSubtitle = "School";

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_school_guardians 
            where school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "guardianclass";
            $discussSubtitle = "Class";

            $queryListOfGuardianClassDiscuss = "select date_created, discuss_id from discuss_school_class_guardians 
            where school_class_id = $schoolClassId and school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfGuardianClassDiscuss = mysqli_query($this->con, $queryListOfGuardianClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfGuardianNew = $general->valSortDes($responseListOfGuardianNew, $key);

            if (isset($responseListOfGuardianNew)) {
                return $responseListOfGuardianNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $guardian = new guardian();
            $student = new student();
            $general = new general();

            $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
            $schoolClassId = $student->getClassIdFromStudentId($studentId);

            $responseListOfGuardianTrending = array();

            $todayDate = getTodayDate();
            $thirtyDayDate = new DateTime($todayDate);
            $thirtyDayDate->modify('-10 day');
            $thirtyDayDate = $thirtyDayDate->format('Y-m-d H:i:s.u');

            $discussType = "guardianschool";
            $discussSubtitle = "School";

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_school_guardians 
            where school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianTrending, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "guardianclass";
            $discussSubtitle = "Class";

            $queryListOfGuardianClassDiscuss = "select date_created, discuss_id from discuss_school_class_guardians 
            where school_class_id = $schoolClassId and school_id = $schoolId and date_created > '$thirtyDayDate' 
            order by date_modified desc limit 5;";
            $resultListOfGuardianClassDiscuss = mysqli_query($this->con, $queryListOfGuardianClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianTrending, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'd';
            $responseListOfGuardianTrending = $general->valSortDes($responseListOfGuardianTrending, $key);

            if (isset($responseListOfGuardianTrending)) {
                return $responseListOfGuardianTrending;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStaffDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "staff";
            $responseListOfStaffDiscuss = array();

            $discussSubtitle = "";

            $queryListOfStaffDiscuss = "select date_created, discuss_id from discuss_staff 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfStaffDiscuss = mysqli_query($this->con, $queryListOfStaffDiscuss);

            while ($row = mysqli_fetch_array($resultListOfStaffDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStaffDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStaffDiscuss)) {
                return $responseListOfStaffDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStaffNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();

            $responseListOfStaffNew = array();

            $discussStaffType = "staff";
            $discussSubtitle = "Staff";
            $queryListOfStaffDiscuss = "select date_created, discuss_id from discuss_staff 
            where school_id = $schoolId order by date_created desc limit 5;";
            $resultListOfStaffDiscuss = mysqli_query($this->con, $queryListOfStaffDiscuss);;
            while ($row = mysqli_fetch_array($resultListOfStaffDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussStaffAnswerRoom = "";
                    $discussStaffMessagesCount = 0;

                    $responseListOfStaffNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffNew, $discussStaffType,
                        $discussStaffAnswerRoom, $discussStaffMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussEmployeesType = "employees";
            $discussSubtitle = "Employees";
            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId order by date_created desc limit 5;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussStaffAnswerRoom = "";
                    $discussStaffMessagesCount = 0;

                    $responseListOfStaffNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffNew, $discussEmployeesType,
                        $discussStaffAnswerRoom, $discussStaffMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfStaffNew = $general->valSortDes($responseListOfStaffNew, $key);

            if (isset($responseListOfStaffNew)) {
                return $responseListOfStaffNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStaffTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();

            $todayDate = getTodayDate();
            $thirtyDayDate = new DateTime($todayDate);
            $thirtyDayDate->modify('-10 day');
            $thirtyDayDate = $thirtyDayDate->format('Y-m-d H:i:s.u');

            $responseListOfStaffTrending = array();

            $discussStaffType = "staff";
            $discussSubtitle = "";
            $queryListOfStaffDiscuss = "select date_created, discuss_id from discuss_staff 
            where school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
            $resultListOfStaffDiscuss = mysqli_query($this->con, $queryListOfStaffDiscuss);;
            while ($row = mysqli_fetch_array($resultListOfStaffDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussStaffAnswerRoom = "";
                    $discussStaffMessagesCount = 0;

                    $responseListOfStaffTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffTrending, $discussStaffType,
                        $discussStaffAnswerRoom, $discussStaffMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussEmployeesType = "employees";
            $discussSubtitle = "";
            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussStaffAnswerRoom = "";
                    $discussStaffMessagesCount = 0;

                    $responseListOfStaffTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffTrending, $discussEmployeesType,
                        $discussStaffAnswerRoom, $discussStaffMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'd';
            $responseListOfStaffTrending = $general->valSortDes($responseListOfStaffTrending, $key);

            if (isset($responseListOfStaffTrending)) {
                return $responseListOfStaffTrending;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentSchoolDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "exstudentschool";
            $discussSubtitle = "";
            $responseListOfExStudentSchoolDiscuss = array();

            $queryListOfExStudentSchoolDiscuss = "select date_created, discuss_id from discuss_school_ex_students 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfExStudentSchoolDiscuss = mysqli_query($this->con, $queryListOfExStudentSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentSchoolDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentSchoolDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfExStudentSchoolDiscuss)) {
                return $responseListOfExStudentSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentClassDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $exStudent = new exStudent();

            $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentId($userAccountId);

            $discussType = "exstudentclass";
            $discussSubtitle = "";
            $responseListOfExStudentClassDiscuss = array();

            $queryListOfExStudentClassDiscuss = "select date_created, discuss_id from discuss_school_class_ex_students 
            where ex_student_class_id = $exStudentClassId and school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfExStudentClassDiscuss = mysqli_query($this->con, $queryListOfExStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentClassDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentClassDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfExStudentClassDiscuss)) {
                return $responseListOfExStudentClassDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();
            $exStudent = new exStudent();

            $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentId($userAccountId);

            $discussType = "exstudentschool";
            $discussSubtitle = "School";

            $responseListOfExStudentNew = array();

            $queryListOfExStudentSchoolDiscuss = "select date_created, discuss_id from discuss_school_ex_students 
            where school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfExStudentSchoolDiscuss = mysqli_query($this->con, $queryListOfExStudentSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "exstudentclass";
            $discussSubtitle = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);

            $queryListOfExStudentClassDiscuss = "select date_created, discuss_id from discuss_school_class_ex_students 
            where ex_student_class_id = $exStudentClassId and school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfExStudentClassDiscuss = mysqli_query($this->con, $queryListOfExStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfExStudentNew = $general->valSortDes($responseListOfExStudentNew, $key);

            if (isset($responseListOfExStudentNew)) {
                return $responseListOfExStudentNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();
            $exStudent = new exStudent();

            $todayDate = getTodayDate();
            $thirtyDayDate = new DateTime($todayDate);
            $thirtyDayDate->modify('-10 day');
            $thirtyDayDate = $thirtyDayDate->format('Y-m-d H:i:s.u');

            $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentId($userAccountId);

            $discussType = "exstudentschool";
            $discussSubtitle = "School";

            $responseListOfExStudentTrending = array();

            $queryListOfExStudentSchoolDiscuss = "select date_created, discuss_id from discuss_school_ex_students 
            where school_id = $schoolId and date_created > '$thirtyDayDate' order by date_modified desc limit 5;";
            $resultListOfExStudentSchoolDiscuss = mysqli_query($this->con, $queryListOfExStudentSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentTrending, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "exstudentclass";
            $discussSubtitle = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);

            $queryListOfExStudentClassDiscuss = "select date_created, discuss_id from discuss_school_class_ex_students 
            where ex_student_class_id = $exStudentClassId and school_id = $schoolId and date_created > '$thirtyDayDate' 
            order by date_modified desc limit 5;";
            $resultListOfExStudentClassDiscuss = mysqli_query($this->con, $queryListOfExStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentTrending = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentTrending, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'd';
            $responseListOfExStudentTrending = $general->valSortDes($responseListOfExStudentTrending, $key);

            if (isset($responseListOfExStudentTrending)) {
                return $responseListOfExStudentTrending;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainStudentMisDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "studentclass";

            $responseListOfStudentClassDiscuss = array();

            $queryListOfStudentClassDiscuss = "select date_created, discuss_id from discuss_students 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfStudentClassDiscuss = mysqli_query($this->con, $queryListOfStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;
                    $discussSubtitle = $discuss->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId,$discussType);

                    $responseListOfStudentClassDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStudentClassDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStudentClassDiscuss)) {
                return $responseListOfStudentClassDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainSubjectDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $subject = new subject();

            $discussType = "subject";

            $responseListOfSubjectDiscuss = array();

            $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
            date_created, discuss_id, subject_id from discuss_subjects where school_id = $schoolId 
            order by date_created desc limit 25;";
            $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
            while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                    $discussTeacherMessagesCount = $row['teacher_messages_count'];
                    $discussDateCreated = $row['date_created'];
                    $subjectId = $row['subject_id'];
                    $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $responseListOfSubjectDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSubjectDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfSubjectDiscuss)) {
                return $responseListOfSubjectDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainTeacherDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "teachers";
            $responseListOfTeachersDiscuss = array();

            $discussSubtitle = "School";

            $queryListOfTeachersDiscuss = "select date_created, discuss_id from discuss_teachers 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfTeachersDiscuss = mysqli_query($this->con, $queryListOfTeachersDiscuss);

            while ($row = mysqli_fetch_array($resultListOfTeachersDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeachersDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeachersDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfTeachersDiscuss)) {
                return $responseListOfTeachersDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainStaffDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "staff";
            $responseListOfStaffDiscuss = array();

            $discussSubtitle = "";

            $queryListOfStaffDiscuss = "select date_created, discuss_id from discuss_staff 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfStaffDiscuss = mysqli_query($this->con, $queryListOfStaffDiscuss);

            while ($row = mysqli_fetch_array($resultListOfStaffDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStaffDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStaffDiscuss)) {
                return $responseListOfStaffDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainEmployeesDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "employees";
            $responseListOfEmployeesDiscuss = array();

            $discussSubtitle = "";

            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEmployeesDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEmployeesDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEmployeesDiscuss)) {
                return $responseListOfEmployeesDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainExStudentDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();
            $exStudent = new exStudent();

            $discussType = "exstudentschool";
            $discussSubtitle = "School";

            $responseListOfExStudentNew = array();

            $queryListOfExStudentSchoolDiscuss = "select date_created, discuss_id from discuss_school_ex_students 
            where school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfExStudentSchoolDiscuss = mysqli_query($this->con, $queryListOfExStudentSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "exstudentclass";

            $queryListOfExStudentClassDiscuss = "select date_created, discuss_id, ex_student_class_id from discuss_school_class_ex_students 
            where school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfExStudentClassDiscuss = mysqli_query($this->con, $queryListOfExStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $exStudentClassId = $row['ex_student_class_id'];
                    $discussSubtitle = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfExStudentNew = $general->valSortDes($responseListOfExStudentNew, $key);

            if (isset($responseListOfExStudentNew)) {
                return $responseListOfExStudentNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainGuardianDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $classes = new classes();
            $general = new general();

            $responseListOfGuardianNew = array();

            $discussType = "guardianschool";
            $discussSubtitle = "School";

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_school_guardians 
            where school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "guardianclass";

            $queryListOfGuardianClassDiscuss = "select date_created, discuss_id,school_class_id from discuss_school_class_guardians 
            where school_id = $schoolId order by date_created desc limit 10;";
            $resultListOfGuardianClassDiscuss = mysqli_query($this->con, $queryListOfGuardianClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $schoolClassId = $row['school_class_id'];
                    $discussSubtitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfGuardianNew = $general->valSortDes($responseListOfGuardianNew, $key);

            if (isset($responseListOfGuardianNew)) {
                return $responseListOfGuardianNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainGuestSchoolDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $school = new school();
            $discuss = new discuss();
            $discussType = "guestschool";
            $discussSubtitle = "";
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

            $responseListOfSchoolPrimeUserDiscuss = array();

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_guest_schools 
            where guest_school_id = $guestSchoolId order by date_created desc limit 25;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfSchoolPrimeUserDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSchoolPrimeUserDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuardianSchoolDiscuss)) {
                return $responseListOfGuardianSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainClubDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $club = new club();

            $discussType = "club";
            $responseListOfClubDiscuss = array();

            $queryListOfClubDiscuss = "select date_created, discuss_id, club_id from discuss_club 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfClubDiscuss = mysqli_query($this->con, $queryListOfClubDiscuss);
            while ($row = mysqli_fetch_array($resultListOfClubDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $clubId = $row['club_id'];
                    $discussSubtitle = $club->getClubNameFromClubId($clubId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfClubDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfClubDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfClubDiscuss)) {
                return $responseListOfClubDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainEventDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $event = new event();

            $discussType = "event";
            $responseListOfEventDiscuss = array();

            $queryListOfEventDiscuss = "select date_created, discuss_id, event_id from discuss_events 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfEventDiscuss = mysqli_query($this->con, $queryListOfEventDiscuss);
            while ($row = mysqli_fetch_array($resultListOfEventDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $eventId = $row['event_id'];
                    $discussSubtitle = $event->getEventTitleFromEventId($eventId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEventDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEventDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEventDiscuss)) {
                return $responseListOfEventDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();

            $responseListOfSchoolNewDiscuss = array();

            $listOfStudentNewDiscuss = $discuss->listOfStudentNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfGuardianNewDiscuss = $discuss->listOfGuardianNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfTeacherNewDiscuss = $discuss->listOfTeacherNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfStaffNewDiscuss = $discuss->listOfStaffNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfExStudentNewDiscuss = $discuss->listOfExStudentNewDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);

            if (!is_bool($listOfStudentNewDiscuss)) {
                $responseListOfSchoolNewDiscuss = array_merge($listOfStudentNewDiscuss, $responseListOfSchoolNewDiscuss);
            }

            if (!is_bool($listOfGuardianNewDiscuss)) {
                $responseListOfSchoolNewDiscuss = array_merge($listOfGuardianNewDiscuss, $responseListOfSchoolNewDiscuss);
            }

            if (!is_bool($listOfTeacherNewDiscuss)) {
                $responseListOfSchoolNewDiscuss = array_merge($listOfTeacherNewDiscuss, $responseListOfSchoolNewDiscuss);
            }

            if (!is_bool($listOfStaffNewDiscuss)) {
                $responseListOfSchoolNewDiscuss = array_merge($listOfStaffNewDiscuss, $responseListOfSchoolNewDiscuss);
            }

            if (!is_bool($listOfExStudentNewDiscuss)) {
                $responseListOfSchoolNewDiscuss = array_merge($listOfExStudentNewDiscuss, $responseListOfSchoolNewDiscuss);
            }

            $key = 'R';
            $responseListOfSchoolNewDiscuss = $general->valSortDes($responseListOfSchoolNewDiscuss, $key);


            if (isset($responseListOfSchoolNewDiscuss)) {
                return $responseListOfSchoolNewDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMainTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();

            $responseListOfSchoolTrendingDiscuss = array();

            $listOfStudentTrendingDiscuss = $discuss->listOfStudentTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfGuardianTrendingDiscuss = $discuss->listOfGuardianTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfTeacherTrendingDiscuss = $discuss->listOfTeacherTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfStaffTrendingDiscuss = $discuss->listOfStaffTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
            $listOfExStudentTrendingDiscuss = $discuss->listOfExStudentTrendingDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType);

            if (!is_bool($listOfStudentTrendingDiscuss)) {
                $responseListOfSchoolTrendingDiscuss = array_merge($listOfStudentTrendingDiscuss, $responseListOfSchoolTrendingDiscuss);
            }

            if (!is_bool($listOfGuardianTrendingDiscuss)) {
                $responseListOfSchoolTrendingDiscuss = array_merge($listOfGuardianTrendingDiscuss, $responseListOfSchoolTrendingDiscuss);
            }

            if (!is_bool($listOfTeacherTrendingDiscuss)) {
                $responseListOfSchoolTrendingDiscuss = array_merge($listOfTeacherTrendingDiscuss, $responseListOfSchoolTrendingDiscuss);
            }

            if (!is_bool($listOfStaffTrendingDiscuss)) {
                $responseListOfSchoolTrendingDiscuss = array_merge($listOfStaffTrendingDiscuss, $responseListOfSchoolTrendingDiscuss);
            }

            if (!is_bool($listOfExStudentTrendingDiscuss)) {
                $responseListOfSchoolTrendingDiscuss = array_merge($listOfExStudentTrendingDiscuss, $responseListOfSchoolTrendingDiscuss);
            }

            $key = 'd';
            $responseListOfSchoolTrendingDiscuss = $general->valSortDes($responseListOfSchoolTrendingDiscuss, $key);


            if (isset($responseListOfSchoolTrendingDiscuss)) {
                return $responseListOfSchoolTrendingDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $isCreator = 1;
            $responseListOfMyDiscuss = array();

            $queryListOfMyDiscuss = "select discuss_id from discuss_user_prime where is_creator = $isCreator 
            and user_prime_id = $userPrimeId and user_account_id = $userAccountId
            and user_sub_account_type = '$userSubAccountType' order by date_created desc limit 50;";
            $resultListOfMyDiscuss = mysqli_query($this->con, $queryListOfMyDiscuss);
            while ($row = mysqli_fetch_array($resultListOfMyDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $this->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussType = $this->getDiscussTypeFromDiscussId($discussId);
                    $discussSubTitle = $this->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId, $discussType);
                    $discussDateCreated = $this->getDateCreatedFromDiscussId($discussId);
                    if (strcasecmp($discussType, 'subject') == 0) {
                        $discussTeacherAnswerRoom = $this->getTeacherAnswerRoomFromDiscussId($discussId);
                        $discussTeacherMessagesCount = $this->getTeacherMessagesCountFromDiscussId($discussId);
                    } else {
                        $discussTeacherAnswerRoom = "";
                        $discussTeacherMessagesCount = 0;
                    }

                    $responseListOfMyDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfMyDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubTitle);
                }
            }

            if (isset($responseListOfMyDiscuss)) {
                return $responseListOfMyDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFavDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $isFav = 1;
            $responseListOfFavDiscuss = array();

            /* Can this in the long run */
            $queryListOfFavDiscuss = "select discuss_id from discuss_user_prime where is_fav = $isFav 
            and user_prime_id = $userPrimeId and user_account_id = $userAccountId
            and user_sub_account_type = '$userSubAccountType' order by date_created desc limit 50;";
            $resultListOfFavDiscuss = mysqli_query($this->con, $queryListOfFavDiscuss);
            while ($row = mysqli_fetch_array($resultListOfFavDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $this->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussType = $this->getDiscussTypeFromDiscussId($discussId);
                    $discussSubTitle = $this->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId, $discussType);
                    $discussDateCreated = $this->getDateCreatedFromDiscussId($discussId);
                    if (strcasecmp($discussType, 'subject') == 0) {
                        $discussTeacherAnswerRoom = $this->getTeacherAnswerRoomFromDiscussId($discussId);
                        $discussTeacherMessagesCount = $this->getTeacherMessagesCountFromDiscussId($discussId);
                    } else {
                        $discussTeacherAnswerRoom = "";
                        $discussTeacherMessagesCount = 0;
                    }

                    $responseListOfFavDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfFavDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubTitle);
                }
            }

            if (isset($responseListOfFavDiscuss)) {
                return $responseListOfFavDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolStudentMisDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "studentclass";

            $responseListOfStudentClassDiscuss = array();

            $queryListOfStudentClassDiscuss = "select date_created, discuss_id from discuss_students 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfStudentClassDiscuss = mysqli_query($this->con, $queryListOfStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;
                    $discussSubtitle = $discuss->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId,$discussType);

                    $responseListOfStudentClassDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStudentClassDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStudentClassDiscuss)) {
                return $responseListOfStudentClassDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolSubjectDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $subject = new subject();

            $discussType = "subject";

            $responseListOfSubjectDiscuss = array();

            $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
            date_created, discuss_id, subject_id from discuss_subjects where school_id = $schoolId 
            order by date_created desc limit 50;";
            $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
            while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                    $discussTeacherMessagesCount = $row['teacher_messages_count'];
                    $discussDateCreated = $row['date_created'];
                    $subjectId = $row['subject_id'];
                    $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $responseListOfSubjectDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSubjectDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfSubjectDiscuss)) {
                return $responseListOfSubjectDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolTeacherDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "teachers";
            $responseListOfTeachersDiscuss = array();

            $discussSubtitle = "School";

            $queryListOfTeachersDiscuss = "select date_created, discuss_id from discuss_teachers 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfTeachersDiscuss = mysqli_query($this->con, $queryListOfTeachersDiscuss);

            while ($row = mysqli_fetch_array($resultListOfTeachersDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeachersDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeachersDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfTeachersDiscuss)) {
                return $responseListOfTeachersDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolStaffDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "staff";
            $responseListOfStaffDiscuss = array();

            $discussSubtitle = "";

            $queryListOfStaffDiscuss = "select date_created, discuss_id from discuss_staff 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfStaffDiscuss = mysqli_query($this->con, $queryListOfStaffDiscuss);

            while ($row = mysqli_fetch_array($resultListOfStaffDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStaffDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStaffDiscuss)) {
                return $responseListOfStaffDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolEmployeesDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "employees";
            $responseListOfEmployeesDiscuss = array();

            $discussSubtitle = "";

            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEmployeesDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEmployeesDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEmployeesDiscuss)) {
                return $responseListOfEmployeesDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolExStudentDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();
            $exStudent = new exStudent();

            $discussType = "exstudentschool";
            $discussSubtitle = "School";

            $responseListOfExStudentNew = array();

            $queryListOfExStudentSchoolDiscuss = "select date_created, discuss_id from discuss_school_ex_students 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfExStudentSchoolDiscuss = mysqli_query($this->con, $queryListOfExStudentSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "exstudentclass";

            $queryListOfExStudentClassDiscuss = "select date_created, discuss_id, ex_student_class_id from discuss_school_class_ex_students 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfExStudentClassDiscuss = mysqli_query($this->con, $queryListOfExStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $exStudentClassId = $row['ex_student_class_id'];
                    $discussSubtitle = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfExStudentNew = $general->valSortDes($responseListOfExStudentNew, $key);

            if (isset($responseListOfExStudentNew)) {
                return $responseListOfExStudentNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolGuardianDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $classes = new classes();
            $general = new general();

            $responseListOfGuardianNew = array();

            $discussType = "guardianschool";
            $discussSubtitle = "School";

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_school_guardians 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "guardianclass";

            $queryListOfGuardianClassDiscuss = "select date_created, discuss_id,school_class_id from discuss_school_class_guardians 
            where school_id = $schoolId order by date_created desc limit 25;";
            $resultListOfGuardianClassDiscuss = mysqli_query($this->con, $queryListOfGuardianClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $schoolClassId = $row['school_class_id'];
                    $discussSubtitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfGuardianNew = $general->valSortDes($responseListOfGuardianNew, $key);

            if (isset($responseListOfGuardianNew)) {
                return $responseListOfGuardianNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolGuestSchoolDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $school = new school();
            $discuss = new discuss();
            $discussType = "guestschool";
            $discussSubtitle = "";
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

            $responseListOfSchoolPrimeUserDiscuss = array();

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_guest_schools 
            where guest_school_id = $guestSchoolId order by date_created desc limit 50;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfSchoolPrimeUserDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSchoolPrimeUserDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuardianSchoolDiscuss)) {
                return $responseListOfGuardianSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolEventDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $event = new event();

            $discussType = "event";
            $responseListOfEventDiscuss = array();

            $queryListOfEventDiscuss = "select date_created, discuss_id, event_id from discuss_events 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfEventDiscuss = mysqli_query($this->con, $queryListOfEventDiscuss);
            while ($row = mysqli_fetch_array($resultListOfEventDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $eventId = $row['event_id'];
                    $discussSubtitle = $event->getEventTitleFromEventId($eventId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEventDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEventDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEventDiscuss)) {
                return $responseListOfEventDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFlaggedSchoolClubDiscuss($schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $club = new club();

            $discussType = "club";
            $responseListOfClubDiscuss = array();

            $queryListOfClubDiscuss = "select date_created, discuss_id, club_id from discuss_club 
            where school_id = $schoolId order by date_created desc limit 50;";
            $resultListOfClubDiscuss = mysqli_query($this->con, $queryListOfClubDiscuss);
            while ($row = mysqli_fetch_array($resultListOfClubDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $clubId = $row['club_id'];
                    $discussSubtitle = $club->getClubNameFromClubId($clubId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfClubDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfClubDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfClubDiscuss)) {
                return $responseListOfClubDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedStudentMisDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "studentclass";

            $responseListOfStudentClassDiscuss = array();

            $queryListOfStudentClassDiscuss = "select date_created, discuss_id from discuss_students 
            order by date_created desc limit 25;";
            $resultListOfStudentClassDiscuss = mysqli_query($this->con, $queryListOfStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;
                    $discussSubtitle = $discuss->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId,$discussType);

                    $responseListOfStudentClassDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStudentClassDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStudentClassDiscuss)) {
                return $responseListOfStudentClassDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedSubjectDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $subject = new subject();

            $discussType = "subject";

            $responseListOfSubjectDiscuss = array();

            $queryListOfSubjectDiscuss = "select teacher_answer_room, teacher_messages_count, 
            date_created, discuss_id, subject_id from discuss_subjects 
            order by date_created desc limit 25;";
            $resultListOfSubjectDiscuss = mysqli_query($this->con, $queryListOfSubjectDiscuss);
            while ($row = mysqli_fetch_array($resultListOfSubjectDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = $row['teacher_answer_room'];
                    $discussTeacherMessagesCount = $row['teacher_messages_count'];
                    $discussDateCreated = $row['date_created'];
                    $subjectId = $row['subject_id'];
                    $discussSubtitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $responseListOfSubjectDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSubjectDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfSubjectDiscuss)) {
                return $responseListOfSubjectDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedTeacherDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "teachers";
            $responseListOfTeachersDiscuss = array();

            $discussSubtitle = "School";

            $queryListOfTeachersDiscuss = "select date_created, discuss_id from discuss_teachers 
            order by date_created desc limit 25;";
            $resultListOfTeachersDiscuss = mysqli_query($this->con, $queryListOfTeachersDiscuss);

            while ($row = mysqli_fetch_array($resultListOfTeachersDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfTeachersDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfTeachersDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfTeachersDiscuss)) {
                return $responseListOfTeachersDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedStaffDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "staff";
            $responseListOfStaffDiscuss = array();

            $discussSubtitle = "";

            $queryListOfStaffDiscuss = "select date_created, discuss_id from discuss_staff 
            order by date_created desc limit 25;";
            $resultListOfStaffDiscuss = mysqli_query($this->con, $queryListOfStaffDiscuss);

            while ($row = mysqli_fetch_array($resultListOfStaffDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfStaffDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfStaffDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfStaffDiscuss)) {
                return $responseListOfStaffDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedSchoolEmployeesDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();

            $discussType = "employees";
            $responseListOfEmployeesDiscuss = array();

            $discussSubtitle = "";

            $queryListOfEmployeesDiscuss = "select date_created, discuss_id from discuss_employees 
            order by date_created desc limit 25;";
            $resultListOfEmployeesDiscuss = mysqli_query($this->con, $queryListOfEmployeesDiscuss);

            while ($row = mysqli_fetch_array($resultListOfEmployeesDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEmployeesDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEmployeesDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEmployeesDiscuss)) {
                return $responseListOfEmployeesDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedExStudentDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $general = new general();
            $exStudent = new exStudent();

            $discussType = "exstudentschool";
            $discussSubtitle = "School";

            $responseListOfExStudentNew = array();

            $queryListOfExStudentSchoolDiscuss = "select date_created, discuss_id from discuss_school_ex_students 
            order by date_created desc limit 10;";
            $resultListOfExStudentSchoolDiscuss = mysqli_query($this->con, $queryListOfExStudentSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "exstudentclass";

            $queryListOfExStudentClassDiscuss = "select date_created, discuss_id, ex_student_class_id from discuss_school_class_ex_students 
            order by date_created desc limit 10;";
            $resultListOfExStudentClassDiscuss = mysqli_query($this->con, $queryListOfExStudentClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfExStudentClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $exStudentClassId = $row['ex_student_class_id'];
                    $discussSubtitle = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfExStudentNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfExStudentNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfExStudentNew = $general->valSortDes($responseListOfExStudentNew, $key);

            if (isset($responseListOfExStudentNew)) {
                return $responseListOfExStudentNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedGuardianDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $classes = new classes();
            $general = new general();

            $responseListOfGuardianNew = array();

            $discussType = "guardianschool";
            $discussSubtitle = "School";

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_school_guardians 
            order by date_created desc limit 10;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $discussType = "guardianclass";

            $queryListOfGuardianClassDiscuss = "select date_created, discuss_id,school_class_id from discuss_school_class_guardians 
            order by date_created desc limit 10;";
            $resultListOfGuardianClassDiscuss = mysqli_query($this->con, $queryListOfGuardianClassDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianClassDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $schoolClassId = $row['school_class_id'];
                    $discussSubtitle = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfGuardianNew = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfGuardianNew, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            $key = 'R';
            $responseListOfGuardianNew = $general->valSortDes($responseListOfGuardianNew, $key);

            if (isset($responseListOfGuardianNew)) {
                return $responseListOfGuardianNew;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedGuestSchoolDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "guestschool";
            $discussSubtitle = "";

            $responseListOfSchoolPrimeUserDiscuss = array();

            $queryListOfGuardianSchoolDiscuss = "select date_created, discuss_id from discuss_guest_schools 
            order by date_created desc limit 25;";
            $resultListOfGuardianSchoolDiscuss = mysqli_query($this->con, $queryListOfGuardianSchoolDiscuss);
            while ($row = mysqli_fetch_array($resultListOfGuardianSchoolDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfSchoolPrimeUserDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfSchoolPrimeUserDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfGuardianSchoolDiscuss)) {
                return $responseListOfGuardianSchoolDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedEventDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $event = new event();

            $discussType = "event";
            $responseListOfEventDiscuss = array();

            $queryListOfEventDiscuss = "select date_created, discuss_id, event_id from discuss_events 
            order by date_created desc limit 50;";
            $resultListOfEventDiscuss = mysqli_query($this->con, $queryListOfEventDiscuss);
            while ($row = mysqli_fetch_array($resultListOfEventDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $eventId = $row['event_id'];
                    $discussSubtitle = $event->getEventTitleFromEventId($eventId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfEventDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEventDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfEventDiscuss)) {
                return $responseListOfEventDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllFlaggedClubDiscuss($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $club = new club();

            $discussType = "club";
            $responseListOfClubDiscuss = array();

            $queryListOfClubDiscuss = "select date_created, discuss_id, club_id from discuss_club 
            order by date_created desc limit 50;";
            $resultListOfClubDiscuss = mysqli_query($this->con, $queryListOfClubDiscuss);
            while ($row = mysqli_fetch_array($resultListOfClubDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $discuss->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussDateCreated = $row['date_created'];
                    $clubId = $row['club_id'];
                    $discussSubtitle = $club->getClubNameFromClubId($clubId);
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;

                    $responseListOfClubDiscuss = $discuss->getFlaggedDiscussDetailsFromDiscussId($discussId,
                        $responseListOfClubDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubtitle);
                }
            }

            if (isset($responseListOfClubDiscuss)) {
                return $responseListOfClubDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCategoriesStudentDiscuss($userAccountId)
    {
        try {
            /*General*/
            /*Newly Posted*/
            $discussCategoryNewlyPostedId = 0;
            $discussCategoryNewlyPostedType = "new";
            $discussCategoryNewlyPostedTitle = "Newly Posted";
            $discussCategoryNewlyPostedHasImage = 0;
            $discussCategoryNewlyPostedImageLink = "";
            $discussCategoryNewlyPostedAbb = "New";

            $responseListOfGeneralCategoryDiscuss = array();
            $responseListOfSpecificCategoryDiscuss = array();

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryNewlyPostedId,
                '2' => $discussCategoryNewlyPostedType,
                '3' => $discussCategoryNewlyPostedTitle,
                '4' => $discussCategoryNewlyPostedHasImage,
                '5' => $discussCategoryNewlyPostedImageLink,
                '6' => $discussCategoryNewlyPostedAbb
            ));

            /*Trending*/
            $discussCategoryTrendingId = 1;
            $discussCategoryTrendingType = "trending";
            $discussCategoryTrendingTitle = "Trending";
            $discussCategoryTrendingHasImage = 0;
            $discussCategoryTrendingImageLink = "";
            $discussCategoryTrendingAbb = "TR";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryTrendingId,
                '2' => $discussCategoryTrendingType,
                '3' => $discussCategoryTrendingTitle,
                '4' => $discussCategoryTrendingHasImage,
                '5' => $discussCategoryTrendingImageLink,
                '6' => $discussCategoryTrendingAbb
            ));

            /*Favorites*/
            $discussCategoryFavoritesId = 2;
            $discussCategoryFavoritesType = "favorites";
            $discussCategoryFavoritesTitle = "Favorites";
            $discussCategoryFavoritesHasImage = 0;
            $discussCategoryFavoritesImageLink = "";
            $discussCategoryFavoritesAbb = "Fav";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryFavoritesId,
                '2' => $discussCategoryFavoritesType,
                '3' => $discussCategoryFavoritesTitle,
                '4' => $discussCategoryFavoritesHasImage,
                '5' => $discussCategoryFavoritesImageLink,
                '6' => $discussCategoryFavoritesAbb
            ));

            /*Category*/
            $student = new student();
            $classes = new classes();
            $subject = new subject();
            $studentSchoolClassId = $student->getClassIdFromStudentId($userAccountId);
            $studentSchoolClassName = $classes->getClassNameFromSchoolClassId($studentSchoolClassId);
            $studentSchoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($studentSchoolClassId);
            if ($studentSchoolClassHasImage > 0) {
                $studentSchoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($studentSchoolClassId);
            } else {
                $studentSchoolClassImageLink = "";
            }
            $studentSchoolClassAbb = $classes->getClassAbbFromSchoolClassId($studentSchoolClassId);

            /*Student Class*/
            $discussCategorySchoolClassId = 0;
            $discussCategorySchoolClassType = "studentclass";
            $discussCategorySchoolClassTitle = $studentSchoolClassName;
            $discussCategorySchoolClassHasImage = $studentSchoolClassHasImage;
            $discussCategorySchoolClassAbb = $studentSchoolClassAbb;

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategorySchoolClassId,
                '2' => $discussCategorySchoolClassType,
                '3' => $discussCategorySchoolClassTitle,
                '4' => $discussCategorySchoolClassHasImage,
                '5' => $studentSchoolClassImageLink,
                '6' => $discussCategorySchoolClassAbb
            ));

            $isDeleted = 0;
            $queryListOfSubjectsStudents = "select subject_id from subject_students where student_id = $userAccountId 
            and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfSubjectsStudents = mysqli_query($this->con, $queryListOfSubjectsStudents);
            while ($row = mysqli_fetch_array($resultListOfSubjectsStudents)) {
                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                $discussCategorySubjectId = $subjectId;
                $discussCategorySubjectType = "subject";
                $discussCategorySubjectTitle = $subjectName;
                $discussCategorySubjectHasImage = $subjectHasImage;
                $discussCategorySubjectAbb = $subjectAbb;

                array_push($responseListOfSpecificCategoryDiscuss, array(
                    '1' => $discussCategorySubjectId,
                    '2' => $discussCategorySubjectType,
                    '3' => $discussCategorySubjectTitle,
                    '4' => $discussCategorySubjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $discussCategorySubjectAbb
                ));
            }

            if (isset($responseListOfGeneralCategoryDiscuss) &&
                isset($responseListOfSpecificCategoryDiscuss)
            ) {

                $json = array('1' => $responseListOfGeneralCategoryDiscuss,
                    '2' => $responseListOfSpecificCategoryDiscuss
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

    public function listOfCategoriesTeacherDiscuss($userAccountId)
    {
        try {
            $responseListOfGeneralCategoryDiscuss = array();
            $responseListOfSpecificCategoryDiscuss = array();

            /*General*/
            /*Newly Posted*/
            $discussCategoryNewlyPostedId = 0;
            $discussCategoryNewlyPostedType = "new";
            $discussCategoryNewlyPostedTitle = "Newly Posted";
            $discussCategoryNewlyPostedHasImage = 0;
            $discussCategoryNewlyPostedImageLink = "";
            $discussCategoryNewlyPostedAbb = "New";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryNewlyPostedId,
                '2' => $discussCategoryNewlyPostedType,
                '3' => $discussCategoryNewlyPostedTitle,
                '4' => $discussCategoryNewlyPostedHasImage,
                '5' => $discussCategoryNewlyPostedImageLink,
                '6' => $discussCategoryNewlyPostedAbb
            ));

            /*Trending*/
            $discussCategoryTrendingId = 1;
            $discussCategoryTrendingType = "trending";
            $discussCategoryTrendingTitle = "Trending";
            $discussCategoryTrendingHasImage = 0;
            $discussCategoryTrendingImageLink = "";
            $discussCategoryTrendingAbb = "TR";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryTrendingId,
                '2' => $discussCategoryTrendingType,
                '3' => $discussCategoryTrendingTitle,
                '4' => $discussCategoryTrendingHasImage,
                '5' => $discussCategoryTrendingImageLink,
                '6' => $discussCategoryTrendingAbb
            ));

            /*Favorites*/
            $discussCategoryFavoritesId = 2;
            $discussCategoryFavoritesType = "favorites";
            $discussCategoryFavoritesTitle = "Favorites";
            $discussCategoryFavoritesHasImage = 0;
            $discussCategoryFavoritesImageLink = "";
            $discussCategoryFavoritesAbb = "Fav";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryFavoritesId,
                '2' => $discussCategoryFavoritesType,
                '3' => $discussCategoryFavoritesTitle,
                '4' => $discussCategoryFavoritesHasImage,
                '5' => $discussCategoryFavoritesImageLink,
                '6' => $discussCategoryFavoritesAbb
            ));

            /*Category*/
            $subject = new subject();

            /*Teachers*/
            $discussCategoryTeacherId = 0;
            $discussCategoryTeacherType = "teachers";
            $discussCategoryTeacherTitle = "Teachers";
            $discussCategoryTeacherHasImage = 0;
            $discussCategoryTeacherImageLink = "";
            $discussCategoryTeacherAbb = "Tea";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryTeacherId,
                '2' => $discussCategoryTeacherType,
                '3' => $discussCategoryTeacherTitle,
                '4' => $discussCategoryTeacherHasImage,
                '5' => $discussCategoryTeacherImageLink,
                '6' => $discussCategoryTeacherAbb
            ));

            /*Employees*/
            $discussCategoryEmployeesId = 0;
            $discussCategoryEmployeesType = "employees";
            $discussCategoryEmployeesTitle = "Employees";
            $discussCategoryEmployeesHasImage = 0;
            $discussCategoryEmployeesImageLink = "";
            $discussCategoryEmployeesAbb = "Emp";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryEmployeesId,
                '2' => $discussCategoryEmployeesType,
                '3' => $discussCategoryEmployeesTitle,
                '4' => $discussCategoryEmployeesHasImage,
                '5' => $discussCategoryEmployeesImageLink,
                '6' => $discussCategoryEmployeesAbb
            ));



            $isDeleted = 0;
            $queryListOfSubjectsStudents = "select subject_id from subject_teachers where teacher_id = $userAccountId 
            and is_deleted = $isDeleted order by date_created desc;";
            $resultListOfSubjectsStudents = mysqli_query($this->con, $queryListOfSubjectsStudents);
            while ($row = mysqli_fetch_array($resultListOfSubjectsStudents)) {
                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                $discussCategorySubjectId = $subjectId;
                $discussCategorySubjectType = "subject";
                $discussCategorySubjectTitle = $subjectName;
                $discussCategorySubjectHasImage = $subjectHasImage;
                $discussCategorySubjectAbb = $subjectAbb;

                array_push($responseListOfSpecificCategoryDiscuss, array(
                    '1' => $discussCategorySubjectId,
                    '2' => $discussCategorySubjectType,
                    '3' => $discussCategorySubjectTitle,
                    '4' => $discussCategorySubjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $discussCategorySubjectAbb
                ));
            }



            if (isset($responseListOfGeneralCategoryDiscuss) &&
                isset($responseListOfSpecificCategoryDiscuss)
            ) {

                $json = array('1' => $responseListOfGeneralCategoryDiscuss,
                    '2' => $responseListOfSpecificCategoryDiscuss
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

    public function listOfCategoriesStaffDiscuss()
    {
        try {
            $responseListOfGeneralCategoryDiscuss = array();
            $responseListOfSpecificCategoryDiscuss = array();

            /*General*/
            /*Newly Posted*/
            $discussCategoryNewlyPostedId = 0;
            $discussCategoryNewlyPostedType = "new";
            $discussCategoryNewlyPostedTitle = "Newly Posted";
            $discussCategoryNewlyPostedHasImage = 0;
            $discussCategoryNewlyPostedImageLink = "";
            $discussCategoryNewlyPostedAbb = "New";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryNewlyPostedId,
                '2' => $discussCategoryNewlyPostedType,
                '3' => $discussCategoryNewlyPostedTitle,
                '4' => $discussCategoryNewlyPostedHasImage,
                '5' => $discussCategoryNewlyPostedImageLink,
                '6' => $discussCategoryNewlyPostedAbb
            ));

            /*Trending*/
            $discussCategoryTrendingId = 1;
            $discussCategoryTrendingType = "trending";
            $discussCategoryTrendingTitle = "Trending";
            $discussCategoryTrendingHasImage = 0;
            $discussCategoryTrendingImageLink = "";
            $discussCategoryTrendingAbb = "TR";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryTrendingId,
                '2' => $discussCategoryTrendingType,
                '3' => $discussCategoryTrendingTitle,
                '4' => $discussCategoryTrendingHasImage,
                '5' => $discussCategoryTrendingImageLink,
                '6' => $discussCategoryTrendingAbb
            ));

            /*Favorites*/
            $discussCategoryFavoritesId = 2;
            $discussCategoryFavoritesType = "favorites";
            $discussCategoryFavoritesTitle = "Favorites";
            $discussCategoryFavoritesHasImage = 0;
            $discussCategoryFavoritesImageLink = "";
            $discussCategoryFavoritesAbb = "Fav";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryFavoritesId,
                '2' => $discussCategoryFavoritesType,
                '3' => $discussCategoryFavoritesTitle,
                '4' => $discussCategoryFavoritesHasImage,
                '5' => $discussCategoryFavoritesImageLink,
                '6' => $discussCategoryFavoritesAbb
            ));

            /*Category*/
            /*Staff*/
            $discussCategoryStaffId = 0;
            $discussCategoryStaffType = "staff";
            $discussCategoryStaffTitle = "Staff";
            $discussCategoryStaffHasImage = 0;
            $discussCategoryStaffImageLink = "";
            $discussCategoryStaffAbb = "Sta";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryStaffId,
                '2' => $discussCategoryStaffType,
                '3' => $discussCategoryStaffTitle,
                '4' => $discussCategoryStaffHasImage,
                '5' => $discussCategoryStaffImageLink,
                '6' => $discussCategoryStaffAbb
            ));

            /*Employees*/
            $discussCategoryEmployeesId = 0;
            $discussCategoryEmployeesType = "employees";
            $discussCategoryEmployeesTitle = "Employees";
            $discussCategoryEmployeesHasImage = 0;
            $discussCategoryEmployeesImageLink = "";
            $discussCategoryEmployeesAbb = "Emp";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryEmployeesId,
                '2' => $discussCategoryEmployeesType,
                '3' => $discussCategoryEmployeesTitle,
                '4' => $discussCategoryEmployeesHasImage,
                '5' => $discussCategoryEmployeesImageLink,
                '6' => $discussCategoryEmployeesAbb
            ));

            if (isset($responseListOfGeneralCategoryDiscuss) &&
                isset($responseListOfSpecificCategoryDiscuss)
            ) {

                $json = array('1' => $responseListOfGeneralCategoryDiscuss,
                    '2' => $responseListOfSpecificCategoryDiscuss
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

    public function listOfCategoriesExStudentDiscuss()
    {
        try {
            $responseListOfGeneralCategoryDiscuss = array();
            $responseListOfSpecificCategoryDiscuss = array();

            /*General*/
            /*Newly Posted*/
            $discussCategoryNewlyPostedId = 0;
            $discussCategoryNewlyPostedType = "new";
            $discussCategoryNewlyPostedTitle = "Newly Posted";
            $discussCategoryNewlyPostedHasImage = 0;
            $discussCategoryNewlyPostedImageLink = "";
            $discussCategoryNewlyPostedAbb = "New";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryNewlyPostedId,
                '2' => $discussCategoryNewlyPostedType,
                '3' => $discussCategoryNewlyPostedTitle,
                '4' => $discussCategoryNewlyPostedHasImage,
                '5' => $discussCategoryNewlyPostedImageLink,
                '6' => $discussCategoryNewlyPostedAbb
            ));

            /*Trending*/
            $discussCategoryTrendingId = 1;
            $discussCategoryTrendingType = "trending";
            $discussCategoryTrendingTitle = "Trending";
            $discussCategoryTrendingHasImage = 0;
            $discussCategoryTrendingImageLink = "";
            $discussCategoryTrendingAbb = "TR";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryTrendingId,
                '2' => $discussCategoryTrendingType,
                '3' => $discussCategoryTrendingTitle,
                '4' => $discussCategoryTrendingHasImage,
                '5' => $discussCategoryTrendingImageLink,
                '6' => $discussCategoryTrendingAbb
            ));

            /*Favorites*/
            $discussCategoryFavoritesId = 2;
            $discussCategoryFavoritesType = "favorites";
            $discussCategoryFavoritesTitle = "Favorites";
            $discussCategoryFavoritesHasImage = 0;
            $discussCategoryFavoritesImageLink = "";
            $discussCategoryFavoritesAbb = "Fav";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryFavoritesId,
                '2' => $discussCategoryFavoritesType,
                '3' => $discussCategoryFavoritesTitle,
                '4' => $discussCategoryFavoritesHasImage,
                '5' => $discussCategoryFavoritesImageLink,
                '6' => $discussCategoryFavoritesAbb
            ));

            /*Category*/
            /*Ex Student School*/
            $discussCategoryExStudentSchoolId = 0;
            $discussCategoryExStudentSchoolType = "exstudentschool";
            $discussCategoryExStudentSchoolTitle = "ExStudent School";
            $discussCategoryExStudentSchoolHasImage = 0;
            $discussCategoryExStudentSchoolImageLink = "";
            $discussCategoryExStudentSchoolAbb = "ExS";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryExStudentSchoolId,
                '2' => $discussCategoryExStudentSchoolType,
                '3' => $discussCategoryExStudentSchoolTitle,
                '4' => $discussCategoryExStudentSchoolHasImage,
                '5' => $discussCategoryExStudentSchoolImageLink,
                '6' => $discussCategoryExStudentSchoolAbb
            ));

            /*Ex Student Class*/
            $discussCategoryExStudentSchoolClassId = 0;
            $discussCategoryExStudentSchoolClassType = "exstudentclass";
            $discussCategoryExStudentSchoolClassTitle = "ExStudent Class";
            $discussCategoryExStudentSchoolClassHasImage = 0;
            $discussCategoryExStudentSchoolClassImageLink = "";
            $discussCategoryExStudentSchoolClassAbb = "ExC";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryExStudentSchoolClassId,
                '2' => $discussCategoryExStudentSchoolClassType,
                '3' => $discussCategoryExStudentSchoolClassTitle,
                '4' => $discussCategoryExStudentSchoolClassHasImage,
                '5' => $discussCategoryExStudentSchoolClassImageLink,
                '6' => $discussCategoryExStudentSchoolClassAbb
            ));

            if (isset($responseListOfGeneralCategoryDiscuss) &&
                isset($responseListOfSpecificCategoryDiscuss)
            ) {

                $json = array('1' => $responseListOfGeneralCategoryDiscuss,
                    '2' => $responseListOfSpecificCategoryDiscuss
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

    public function listOfCategoriesGuardianDiscuss()
    {
        try {
            $responseListOfGeneralCategoryDiscuss = array();
            $responseListOfSpecificCategoryDiscuss = array();

            /*General*/
            /*Newly Posted*/
            $discussCategoryNewlyPostedId = 0;
            $discussCategoryNewlyPostedType = "new";
            $discussCategoryNewlyPostedTitle = "Newly Posted";
            $discussCategoryNewlyPostedHasImage = 0;
            $discussCategoryNewlyPostedImageLink = "";
            $discussCategoryNewlyPostedAbb = "New";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryNewlyPostedId,
                '2' => $discussCategoryNewlyPostedType,
                '3' => $discussCategoryNewlyPostedTitle,
                '4' => $discussCategoryNewlyPostedHasImage,
                '5' => $discussCategoryNewlyPostedImageLink,
                '6' => $discussCategoryNewlyPostedAbb
            ));

            /*Trending*/
            $discussCategoryTrendingId = 1;
            $discussCategoryTrendingType = "trending";
            $discussCategoryTrendingTitle = "Trending";
            $discussCategoryTrendingHasImage = 0;
            $discussCategoryTrendingImageLink = "";
            $discussCategoryTrendingAbb = "TR";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryTrendingId,
                '2' => $discussCategoryTrendingType,
                '3' => $discussCategoryTrendingTitle,
                '4' => $discussCategoryTrendingHasImage,
                '5' => $discussCategoryTrendingImageLink,
                '6' => $discussCategoryTrendingAbb
            ));

            /*Favorites*/
            $discussCategoryFavoritesId = 2;
            $discussCategoryFavoritesType = "favorites";
            $discussCategoryFavoritesTitle = "Favorites";
            $discussCategoryFavoritesHasImage = 0;
            $discussCategoryFavoritesImageLink = "";
            $discussCategoryFavoritesAbb = "Fav";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryFavoritesId,
                '2' => $discussCategoryFavoritesType,
                '3' => $discussCategoryFavoritesTitle,
                '4' => $discussCategoryFavoritesHasImage,
                '5' => $discussCategoryFavoritesImageLink,
                '6' => $discussCategoryFavoritesAbb
            ));

            /*Category*/
            /*Guardian School*/
            $discussCategoryExStudentSchoolId = 0;
            $discussCategoryExStudentSchoolType = "guardianschool";
            $discussCategoryExStudentSchoolTitle = "Guardian School";
            $discussCategoryExStudentSchoolHasImage = 0;
            $discussCategoryExStudentSchoolImageLink = "";
            $discussCategoryExStudentSchoolAbb = "GuS";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryExStudentSchoolId,
                '2' => $discussCategoryExStudentSchoolType,
                '3' => $discussCategoryExStudentSchoolTitle,
                '4' => $discussCategoryExStudentSchoolHasImage,
                '5' => $discussCategoryExStudentSchoolImageLink,
                '6' => $discussCategoryExStudentSchoolAbb
            ));

            /*Guardian Class*/
            $discussCategoryExStudentSchoolClassId = 0;
            $discussCategoryExStudentSchoolClassType = "guardianclass";
            $discussCategoryExStudentSchoolClassTitle = "Guardian Class";
            $discussCategoryExStudentSchoolClassHasImage = 0;
            $discussCategoryExStudentSchoolClassImageLink = "";
            $discussCategoryExStudentSchoolClassAbb = "GuC";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryExStudentSchoolClassId,
                '2' => $discussCategoryExStudentSchoolClassType,
                '3' => $discussCategoryExStudentSchoolClassTitle,
                '4' => $discussCategoryExStudentSchoolClassHasImage,
                '5' => $discussCategoryExStudentSchoolClassImageLink,
                '6' => $discussCategoryExStudentSchoolClassAbb
            ));

            if (isset($responseListOfGeneralCategoryDiscuss) &&
                isset($responseListOfSpecificCategoryDiscuss)
            ) {

                $json = array('1' => $responseListOfGeneralCategoryDiscuss,
                    '2' => $responseListOfSpecificCategoryDiscuss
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

    public function listOfCategoriesPrincipalDiscuss()
    {
        try {
            $responseListOfGeneralCategoryDiscuss = array();
            $responseListOfSpecificCategoryDiscuss = array();

            /*General*/
            /*Newly Posted*/
            $discussCategoryNewlyPostedId = 0;
            $discussCategoryNewlyPostedType = "new";
            $discussCategoryNewlyPostedTitle = "Newly Posted";
            $discussCategoryNewlyPostedHasImage = 0;
            $discussCategoryNewlyPostedImageLink = "";
            $discussCategoryNewlyPostedAbb = "New";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryNewlyPostedId,
                '2' => $discussCategoryNewlyPostedType,
                '3' => $discussCategoryNewlyPostedTitle,
                '4' => $discussCategoryNewlyPostedHasImage,
                '5' => $discussCategoryNewlyPostedImageLink,
                '6' => $discussCategoryNewlyPostedAbb
            ));

            /*Trending*/
            $discussCategoryTrendingId = 1;
            $discussCategoryTrendingType = "trending";
            $discussCategoryTrendingTitle = "Trending";
            $discussCategoryTrendingHasImage = 0;
            $discussCategoryTrendingImageLink = "";
            $discussCategoryTrendingAbb = "TR";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryTrendingId,
                '2' => $discussCategoryTrendingType,
                '3' => $discussCategoryTrendingTitle,
                '4' => $discussCategoryTrendingHasImage,
                '5' => $discussCategoryTrendingImageLink,
                '6' => $discussCategoryTrendingAbb
            ));

            /*Favorites*/
            $discussCategoryFavoritesId = 2;
            $discussCategoryFavoritesType = "favorites";
            $discussCategoryFavoritesTitle = "Favorites";
            $discussCategoryFavoritesHasImage = 0;
            $discussCategoryFavoritesImageLink = "";
            $discussCategoryFavoritesAbb = "Fav";

            array_push($responseListOfGeneralCategoryDiscuss, array(
                '1' => $discussCategoryFavoritesId,
                '2' => $discussCategoryFavoritesType,
                '3' => $discussCategoryFavoritesTitle,
                '4' => $discussCategoryFavoritesHasImage,
                '5' => $discussCategoryFavoritesImageLink,
                '6' => $discussCategoryFavoritesAbb
            ));

            /*Category*/

            /*Students*/
            $discussCategoryId = 0;
            $discussCategoryType = "student";
            $discussCategoryTitle = "Students";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Stu";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Subjects*/
            $discussCategoryId = 0;
            $discussCategoryType = "subject";
            $discussCategoryTitle = "Subjects";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Sub";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Teachers*/
            $discussCategoryId = 0;
            $discussCategoryType = "teacher";
            $discussCategoryTitle = "Teachers";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Tea";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Staff*/
            $discussCategoryId = 0;
            $discussCategoryType = "staff";
            $discussCategoryTitle = "Staff";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Sta";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Employees*/
            $discussCategoryId = 0;
            $discussCategoryType = "employees";
            $discussCategoryTitle = "Employees";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Emp";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Ex-Students*/
            $discussCategoryId = 0;
            $discussCategoryType = "exstudent";
            $discussCategoryTitle = "Ex-Students";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Exs";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Guardians*/
            $discussCategoryId = 0;
            $discussCategoryType = "guardian";
            $discussCategoryTitle = "Guardians";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Sta";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Guest Schools*/
            $discussCategoryId = 0;
            $discussCategoryType = "guestschool";
            $discussCategoryTitle = "Guest Schools";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Gus";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Clubs*/
            $discussCategoryId = 0;
            $discussCategoryType = "club";
            $discussCategoryTitle = "Clubs";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Clu";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            /*Events*/
            $discussCategoryId = 0;
            $discussCategoryType = "event";
            $discussCategoryTitle = "Events";
            $discussCategoryHasImage = 0;
            $discussCategoryImageLink = "";
            $discussCategoryAbb = "Eve";

            array_push($responseListOfSpecificCategoryDiscuss, array(
                '1' => $discussCategoryId,
                '2' => $discussCategoryType,
                '3' => $discussCategoryTitle,
                '4' => $discussCategoryHasImage,
                '5' => $discussCategoryImageLink,
                '6' => $discussCategoryAbb
            ));

            if (isset($responseListOfGeneralCategoryDiscuss) &&
                isset($responseListOfSpecificCategoryDiscuss)
            ) {

                $json = array('1' => $responseListOfGeneralCategoryDiscuss,
                    '2' => $responseListOfSpecificCategoryDiscuss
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

    public function submitUserPrimePollAnswerDiscuss($discussPollId, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $user = new user();
            $discuss = new discuss();
            $discussId = $discuss->getDiscussIdFromDiscussPollId($discussPollId);
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                if ($discuss->getHasPollFromDiscussId($discussId) > 0) {
                    if ($discuss->getHasPollExpiredFromDiscussId($discussId) > 0) {
                        return false;
                    } else {
                        $userId = $user->getUserIdFromPrimeId($userPrimeId);
                        $hasLiked = 0;
                        $isPrime = 1;
                        $hasFlagged = 0;
                        $hasAnsweredPoll = 0;
                        $isMute = 0;
                        $isCreator = 0;
                        if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                            $discussUserPrimeId = $discuss->getDiscussUserPrimeIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $discussUserId = $discuss->getDiscussUserIdFromDiscussUserPrimeId($discussUserPrimeId);
                            if ($discuss->getHasAnsweredPollFromDiscussUserId($discussUserId) > 0) {
                                return false;
                            } else {
                                $hasAnsweredPoll = 1;
                                if ($discuss->addUserToDiscussUserVotes($discussUserId, $discussPollId)) {
                                    $discuss->setHasAnsweredPollFromDiscussUserId($hasAnsweredPoll, $discussUserId);
                                    $discuss->addTotalVoteCountFromDiscussId($discussId);
                                    $discuss->addDiscussPollVoteCountFromDiscussPollId($discussPollId);
                                    $discuss->notifyDiscussCreatorOfPollSubmissionByPrimeUser($discussPollId, $discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        } else{
                            $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                            if(is_bool($discussUserId)){
                                return false;
                            }else{
                                $isCreator = 0;
                                $isFav = 0;
                                $discussUserPrimeId = $discuss->createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId, $userAccountId, 
                                    $userSubAccountType, $isCreator, $isFav, $schoolId);
                                if(is_bool($discussUserPrimeId)){
                                    return false;
                                }else{
                                    $hasAnsweredPoll = 1;
                                    if ($discuss->addUserToDiscussUserVotes($discussUserId, $discussPollId)) {
                                        $discuss->setHasAnsweredPollFromDiscussUserId($hasAnsweredPoll, $discussUserId);
                                        $discuss->addTotalVoteCountFromDiscussId($discussId);
                                        $discuss->addDiscussPollVoteCountFromDiscussPollId($discussPollId);
                                        $discuss->notifyDiscussCreatorOfPollSubmissionByPrimeUser($discussPollId, $discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                                        return true;
                                    } else {
                                        return false;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function submitPollAnswerDiscuss($discussPollId, $userId)
    {
        try {
            $discuss = new discuss();
            $discussId = $discuss->getDiscussIdFromDiscussPollId($discussPollId);
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                if ($discuss->getHasPollFromDiscussId($discussId) > 0) {
                    if ($discuss->getHasPollExpiredFromDiscussId($discussId) > 0) {
                        return false;
                    } else {
                        $hasLiked = 0;
                        $isPrime = 0;
                        $hasFlagged = 0;
                        $hasAnsweredPoll = 0;
                        $isMute = 0;
                        $isCreator = 0;
                        if ($discuss->userExistsInDiscussUserNonPrime($discussId, $isPrime, $userId)) {
                            $discussUserId = $discuss->getDiscussUserIdFromUserIdDiscussId($discussId, $isPrime, $userId);
                            if ($discuss->getHasAnsweredPollFromDiscussUserId($discussUserId) > 0) {
                                return false;
                            } else {
                                $hasAnsweredPoll = 1;
                                if ($discuss->addUserToDiscussUserVotes($discussUserId, $discussPollId)) {
                                    $discuss->setHasAnsweredPollFromDiscussUserId($hasAnsweredPoll, $discussUserId);
                                    $discuss->addTotalVoteCountFromDiscussId($discussId);
                                    $discuss->addDiscussPollVoteCountFromDiscussPollId($discussPollId);
                                    $discuss->notifyDiscussCreatorOfPollSubmissionByUser($discussPollId, $discussId, $userId);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        } else{
                            $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime,
                                $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                            if(is_bool($discussUserId)){
                                return false;
                            }else{
                                $hasAnsweredPoll = 1;
                                if ($discuss->addUserToDiscussUserVotes($discussUserId, $discussPollId)) {
                                    $discuss->setHasAnsweredPollFromDiscussUserId($hasAnsweredPoll, $discussUserId);
                                    $discuss->addTotalVoteCountFromDiscussId($discussId);
                                    $discuss->addDiscussPollVoteCountFromDiscussPollId($discussPollId);
                                    $discuss->notifyDiscussCreatorOfPollSubmissionByUser($discussPollId, $discussId, $userId);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function pollResultDiscuss($discussId)
    {
        try {
            $queryListOfDiscuss = "select * from discuss where discuss_id = $discussId;";
            $resultListOfDiscuss = mysqli_query($this->con, $queryListOfDiscuss);
            $responseListOfDiscuss = array();
            while ($row = mysqli_fetch_array($resultListOfDiscuss)) {
                $discussNumberOfOptions = $row['number_of_options'];
                switch ($discussNumberOfOptions) {
                    case 0: {
                        /* Do nothing */
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 1: {
                        /* Do nothing .. Duh ! Cant have a poll with just one option */
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 2: {
                        $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                        $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                        $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 3: {
                        $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $this->getTitlePollThreeFromDiscussId($discussId);
                        $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
                        $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $this->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 4: {
                        $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $this->getTitlePollThreeFromDiscussId($discussId);
                        $pollFourTitle = $this->getTitlePollFourFromDiscussId($discussId);
                        $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
                        $pollFourId = $this->getPollFourIdFromDiscussId($discussId);
                        $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $this->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourVoteCount = $this->getPollFourVoteCountFromDiscussId($discussId);
                        $pollFiveTitle = "";
                        $pollFiveId = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 5: {
                        $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $this->getTitlePollThreeFromDiscussId($discussId);
                        $pollFourTitle = $this->getTitlePollFourFromDiscussId($discussId);
                        $pollFiveTitle = $this->getTitlePollFiveFromDiscussId($discussId);
                        $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
                        $pollFourId = $this->getPollFourIdFromDiscussId($discussId);
                        $pollFiveId = $this->getPollFiveIdFromDiscussId($discussId);
                        $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $this->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourVoteCount = $this->getPollFourVoteCountFromDiscussId($discussId);
                        $pollFiveVoteCount = $this->getPollFiveVoteCountFromDiscussId($discussId);
                    }
                        break;

                    default: {
                        $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                        $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                        $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;
                }

                array_push($responseListOfDiscuss, array(
                    'discuss_id' => $discussId,
                    'discuss_poll_one_title' => $pollOneTitle,
                    'discuss_poll_two_title' => $pollTwoTitle,
                    'discuss_poll_three_title' => $pollThreeTitle,
                    'discuss_poll_four_title' => $pollFourTitle,
                    'discuss_poll_five_title' => $pollFiveTitle,
                    'discuss_poll_one_id' => $pollOneId,
                    'discuss_poll_two_id' => $pollTwoId,
                    'discuss_poll_three_id' => $pollThreeId,
                    'discuss_poll_four_id' => $pollFourId,
                    'discuss_poll_five_id' => $pollFiveId,
                    'discuss_one_vote_count' => $pollOneVoteCount,
                    'discuss_two_vote_count' => $pollTwoVoteCount,
                    'discuss_three_vote_count' => $pollThreeVoteCount,
                    'discuss_four_vote_count' => $pollFourVoteCount,
                    'discuss_five_vote_count' => $pollFiveVoteCount
                ));

            }

            if (isset($responseListOfDiscuss)
            ) {
                return $responseListOfDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function favoriteDiscuss($discussId, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $discuss = new discuss();
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $user = new user();
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 0;
                if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $discussUserPrimeId = $discuss->getDiscussUserPrimeIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                    if ($discuss->getIsFavFromDiscussUserPrimeId($discussUserPrimeId) > 0) {
                        $isFav = 0;
                        if ($discuss->setIsFavFromDiscussUserPrimeId($isFav, $discussUserPrimeId)) {
                            $discuss->removeFavCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        $isFav = 1;
                        if ($discuss->setIsFavFromDiscussUserPrimeId($isFav, $discussUserPrimeId)) {
                            $discuss->addFavCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, 
                        $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        $isCreator = 0;
                        $isFav = 1;
                        $discussUserPrimeId = $discuss->createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId,
                            $userAccountId, $userSubAccountType, $isCreator, $isFav, $schoolId);
                        if(is_bool($discussUserPrimeId)){
                            return false;
                        }else{
                            $discuss->addFavCountFromDiscussId($discussId);
                            return true;
                        }
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function flagUserPrimeDiscuss($discussId, $userId, $userPrimeId,
                                  $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $discuss = new discuss();
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 0;
                if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $discussUserPrimeId = $discuss->getDiscussUserPrimeIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $discussUserId = $discuss->getDiscussUserIdFromDiscussUserPrimeId($discussUserPrimeId);
                    if ($discuss->getHasFlaggedFromDiscussUserId($discussUserId) > 0) {
                        $hasFlagged = 0;
                        if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                            $discuss->removeFlagCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        $hasFlagged = 1;
                        if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                            $discuss->addFlagCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime,
                        $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        $isCreator = 0;
                        $isFav = 0;
                        $discussUserPrimeId = $discuss->createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId,
                            $userAccountId, $userSubAccountType, $isCreator, $isFav, $schoolId);
                        if(is_bool($discussUserPrimeId)){
                            return false;
                        }else{
                            if ($discuss->getHasFlaggedFromDiscussUserId($discussUserId) > 0) {
                                $hasFlagged = 0;
                                if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                                    $discuss->removeFlagCountFromDiscussId($discussId);
                                    return true;
                                } else {
                                    return false;
                                }
                            } else {
                                $hasFlagged = 1;
                                if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                                    $discuss->addFlagCountFromDiscussId($discussId);
                                    return true;
                                } else {
                                    return false;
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

    public
    function flagUserDiscuss($discussId, $userId)
    {
        try {
            $discuss = new discuss();
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 0;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 0;
                if ($discuss->userExistsInDiscussUserNonPrime($discussId, $isPrime, $userId)) {
                    $discussUserId = $discuss->getDiscussUserIdFromUserIdDiscussId($discussId, $isPrime, $userId);
                    if ($discuss->getHasFlaggedFromDiscussUserId($discussUserId) > 0) {
                        $hasFlagged = 0;
                        if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                            $discuss->removeFlagCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        $hasFlagged = 1;
                        if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                            $discuss->addFlagCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        if ($discuss->getHasFlaggedFromDiscussUserId($discussUserId) > 0) {
                            $hasFlagged = 0;
                            if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                                $discuss->removeFlagCountFromDiscussId($discussId);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            $hasFlagged = 1;
                            if ($discuss->setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)) {
                                $discuss->addFlagCountFromDiscussId($discussId);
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

    public
    function flagReviewedDiscuss($discussId, $isDeleted)
    {
        try {
            $discuss = new discuss();
            $flagReviewed = 1;
            if ($discuss->setFlagReviewedFromDiscussId($flagReviewed, $discussId)) {
                if ($isDeleted > 0) {
                    $discuss->setIsDeletedFromDiscussId($isDeleted, $discussId);
                    $discuss->notifyDiscussCreatorOfDiscussDeleted($discussId);
                    return true;
                } else {
                    $discuss->setIsDeletedFromDiscussId($isDeleted, $discussId);
                    $discuss->notifyDiscussCreatorOfDiscussFlagsReviewed($discussId);
                    return true;
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function likePrimeDiscuss($discussId, $userId, $userPrimeId,
                              $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $discuss = new discuss();
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 0;
                if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $discussUserId = $discuss->getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                    if ($discuss->getHasLikedFromDiscussUserId($discussUserId) > 0) {
                        $hasLiked = 0;
                        if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                            $discuss->removeLikeCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        $hasLiked = 1;
                        if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                            $discuss->addLikeCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    $discussUserId = $this->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        $isCreator = 0;
                        $isFav = 0;
                        $discussUserPrimeId = $this->createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId,
                            $userAccountId, $userSubAccountType, $isCreator, $isFav, $schoolId);
                        if(is_bool($discussUserPrimeId)){
                            return false;
                        }else{
                            if ($discuss->getHasLikedFromDiscussUserId($discussUserId) > 0) {
                                $hasLiked = 0;
                                if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                                    $discuss->removeLikeCountFromDiscussId($discussId);
                                    return true;
                                } else {
                                    return false;
                                }
                            } else {
                                $hasLiked = 1;
                                if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                                    $discuss->addLikeCountFromDiscussId($discussId);
                                    return true;
                                } else {
                                    return false;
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

    public
    function likeDiscuss($discussId, $userId)
    {
        try {
            $discuss = new discuss();
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 0;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 0;
                if ($discuss->userExistsInDiscussUserNonPrime($discussId, $isPrime, $userId)) {
                    $discussUserId = $discuss->getDiscussUserIdFromUserIdDiscussId($discussId, $isPrime, $userId);
                    if ($discuss->getHasLikedFromDiscussUserId($discussUserId) > 0) {
                        $hasLiked = 0;
                        if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                            $discuss->removeLikeCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        $hasLiked = 1;
                        if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                            $discuss->addLikeCountFromDiscussId($discussId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                } else {
                    $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime,
                        $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        if ($discuss->getHasLikedFromDiscussUserId($discussUserId) > 0) {
                            $hasLiked = 0;
                            if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                                $discuss->removeLikeCountFromDiscussId($discussId);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            $hasLiked = 1;
                            if ($discuss->setHasLikedFromDiscussUserId($hasLiked, $discussUserId)) {
                                $discuss->addLikeCountFromDiscussId($discussId);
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

    public
    function chatMessagePrimeDiscuss($discussId, $message, $messageType, $isTeacherAnswer, $userId, $userPrimeId,
                                     $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            $discuss = new discuss();
            if ($discuss->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isCreator = 0;
                if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $discussUserId = $discuss->getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                    if ($discuss->createChatMessageFromDiscussIdAndDetails($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer)) {
                        $discuss->notifyDiscussUsersOfNewChatMessage($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer);
                        $discuss->addMessageCountFromDiscussId($discussId);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else {
                        $isCreator = 0;
                        $isFav = 0;
                        $discussUserPrimeId = $discuss->createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId, $userAccountId,
                            $userSubAccountType, $isCreator, $isFav, $schoolId);
                        if (is_bool($discussUserPrimeId)) {
                            return false;
                        } else {
                            if ($discuss->createChatMessageFromDiscussIdAndDetails($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer)) {
                                $discuss->notifyDiscussUsersOfNewChatMessage($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer);
                                $discuss->addMessageCountFromDiscussId($discussId);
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

    public
    function chatMessageDiscuss($discussId, $message, $messageType, $userId)
    {
        try {
            if ($this->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 0;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isMute = 0;
                $isTeacherAnswer = 0;
                $isCreator = 0;
                if ($this->userExistsInDiscussUserNonPrime($discussId, $isPrime, $userId)) {
                    $discussUserId = $this->getDiscussUserIdFromUserIdDiscussId($discussId, $isPrime, $userId);
                    if ($this->createChatMessageFromDiscussIdAndDetails($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer)) {
                        $this->notifyDiscussUsersOfNewChatMessage($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $discussUserId = $this->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        if ($this->createChatMessageFromDiscussIdAndDetails($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer)) {
                            $this->notifyDiscussUsersOfNewChatMessage($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer);
                            return true;
                        } else {
                            return false;
                        }
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function muteChatPrimeDiscuss($isMute, $discussId, $userId, $userPrimeId,
                                  $userAccountId, $userSubAccountType, $schoolId)
    {
        try {
            if ($this->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $discuss = new discuss();
                $hasLiked = 0;
                $isPrime = 1;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isCreator = 0;
                if ($this->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $discussUserId = $discuss->getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                    if ($this->setIsMuteFromDiscussUserId($isMute, $discussUserId)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $discussUserId = $this->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else {
                        $isCreator = 0;
                        $isFav = 0;
                        $discussUserPrimeId = $this->createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId,
                            $userAccountId, $userSubAccountType, $isCreator, $isFav, $schoolId);
                        if (is_bool($discussUserPrimeId)) {
                            return false;
                        } else {
                            if ($this->setIsMuteFromDiscussUserId($isMute, $discussUserId)) {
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

    public
    function muteChatDiscuss($isMute, $discussId, $userId)
    {
        try {
            if ($this->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                $hasLiked = 0;
                $isPrime = 0;
                $hasFlagged = 0;
                $hasAnsweredPoll = 0;
                $isCreator = 0;
                if ($this->userExistsInDiscussUserNonPrime($discussId, $isPrime, $userId)) {
                    $discussUserId = $this->getDiscussUserIdFromUserIdDiscussId($discussId, $isPrime, $userId);
                    if ($this->setIsMuteFromDiscussUserId($isMute, $discussUserId)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $discussUserId = $this->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                    if(is_bool($discussUserId)){
                        return false;
                    }else{
                        if ($this->setIsMuteFromDiscussUserId($isMute, $discussUserId)) {
                            return true;
                        } else {
                            return false;
                        }
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function deletePrimeDiscuss($discussId)
    {
        $isDeleted = 1;
        try {
            if ($this->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                if ($this->setIsDeletedFromDiscussId($isDeleted, $discussId)) {
                    $this->notifyDiscussCreatorOfDiscussDeleted($discussId);
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function deleteDiscuss($discussId)
    {
        /*check if user account is main or school admin (inform creator) else... if not check if creator .. then set delete .. inform favs*/
        $isDeleted = 1;
        try {
            if ($this->getIsDeletedFromDiscussId($discussId) > 0) {
                return false;
            } else {
                if ($this->setIsDeletedFromDiscussId($isDeleted, $discussId)) {
                    $this->notifyDiscussCreatorOfDiscussDeleted($discussId);
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function getIndividualPrimeDiscuss($discussId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function getIndividualDiscuss($discussId, $userId)
    {
        try {
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function listOfPrimeEventDiscuss($eventId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $discuss = new discuss();
            $discussType = "event";
            $responseListOfEventDiscuss = array();
            
            $queryListOfEventDiscuss = "select discuss_id, date_created from discuss_events where event_id = $eventId 
            order by date_created desc;";
            $resultListOfEventDiscuss = mysqli_query($this->con, $queryListOfEventDiscuss);
            while ($row = mysqli_fetch_array($resultListOfEventDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussDateCreated = $row['date_created'];
                $discussIsDeleted = $this->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;
                    $discussSubTitle = $this->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId, $discussType);

                    $responseListOfEventDiscuss = $discuss->getDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEventDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userPrimeId, $userAccountId,
                        $userSubAccountType, $discussSubTitle);
                }
            }

            if (isset($responseListOfEventDiscuss)) {
                return $responseListOfEventDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private
    function getIsDeletedFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM discuss WHERE discuss_id = ?");
            $stmt->bind_param("i", $discussId);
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

    private
    function getGuestSchoolIdFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id FROM discuss_guest_schools WHERE discuss_id = ?");
            $stmt->bind_param("i", $discussId);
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

    private
    function getUserIdFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM discuss_users WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($userId);
                $stmt->fetch();
                $stmt->close();
                return $userId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT discuss_user_id FROM discuss_user_prime WHERE discuss_id = ? AND user_prime_id = ? AND 
            user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $discussId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    private
    function getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_user_id FROM discuss_user_prime WHERE discuss_id = ? AND user_prime_id = ? AND 
            user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $discussId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($discussUserId);
                $stmt->fetch();
                $stmt->close();
                return $discussUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getDiscussUserPrimeIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_user_prime_id FROM discuss_user_prime WHERE discuss_id = ? AND user_prime_id = ? AND 
            user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $discussId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($discussUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $discussUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getHasFlaggedFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_flagged FROM discuss_users WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasFlagged);
                $stmt->fetch();
                $stmt->close();
                return $hasFlagged;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getHasLikedFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_liked FROM discuss_users WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasLiked);
                $stmt->fetch();
                $stmt->close();
                return $hasLiked;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getHasFavFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_fav FROM discuss_user_prime WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasFav);
                $stmt->fetch();
                $stmt->close();
                return $hasFav;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getIsMuteFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_mute FROM discuss_users WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isMute);
                $stmt->fetch();
                $stmt->close();
                return $isMute;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getIsPrimeFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_prime FROM discuss_users WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPrime);
                $stmt->fetch();
                $stmt->close();
                return $isPrime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getUserPrimeIdFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM discuss_user_prime WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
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

    private
    function getUserAccountIdFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM discuss_user_prime WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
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

    private
    function getUserSubAccountTypeFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM discuss_user_prime WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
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

    private
    function getHasAnsweredPollFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_answered_poll FROM discuss_users WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasAnsweredPoll);
                $stmt->fetch();
                $stmt->close();
                return $hasAnsweredPoll;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function iAmInThisDiscussion($discussId, $userId, $userPrimeId,
                                        $userAccountId, $userSubAccountType,$isPrime)
    {
        try {
            $user = new user();
            $discuss = new discuss();

            $userOnline = true;
            $activityTag = "discuss_activity";
            $activitySubTag = "discuss_id_" . $discussId;
            if($isPrime){
                if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId,
                    $userAccountId, $userSubAccountType)
                ) {
                    /*Do nothing*/
                }else{
                    $hasLiked = 0;
                    $isPrime = 0;
                    $hasFlagged = 0;
                    $hasAnsweredPoll = 0;
                    $isMute = 0;
                    $isCreator = 0;
                    $discussUserId = $this->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked,
                        $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                }
            }else{
                if ($this->userExistsInDiscussUserNonPrime($discussId, 0, $userId)
                ) {
                    /*Do nothing*/
                }else{
                    $hasLiked = 0;
                    $isPrime = 0;
                    $hasFlagged = 0;
                    $hasAnsweredPoll = 0;
                    $isMute = 0;
                    $isCreator = 0;
                    $discussUserId = $discuss->createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime,
                        $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator);
                }
            }

            $user->setActivitySubTagFromUserId($activitySubTag, $userId);
            $user->setActivityTagFromUserId($activityTag, $userId);
            $user->setUserOnline($userId, $userOnline);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfDiscussionStartedTodayFromSchoolId($schoolId)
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
            $queryListOfDiscussToday = "select discuss_user_id from discuss_user_prime where is_creator = 1 and 
            school_id = $schoolId and date_created >= '$todayDate' and date_created < '$tomorrowDate';";
            $resultListOfDiscussToday = mysqli_query($this->con, $queryListOfDiscussToday);
            while ($row = mysqli_fetch_array($resultListOfDiscussToday)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getUserAnsweredPollIdFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_user_vote_id FROM discuss_user_votes WHERE discuss_user_id = ?");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($discussUserVoteId);
                $stmt->fetch();
                $stmt->close();
                return $discussUserVoteId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTitlePollOneFromDiscussId($discussId)
    {
        try {
            $discuss = new discuss();
            $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);

            $stmt = $this->con->prepare("SELECT title FROM discuss_polls WHERE discuss_poll_id = ?");
            $stmt->bind_param("i", $pollOneId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTitlePollTwoFromDiscussId($discussId)
    {
        try {
            $discuss = new discuss();
            $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);

            $stmt = $this->con->prepare("SELECT title FROM discuss_polls WHERE discuss_poll_id = ?");
            $stmt->bind_param("i", $pollTwoId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTitlePollThreeFromDiscussId($discussId)
    {
        try {
            $discuss = new discuss();
            $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);

            $stmt = $this->con->prepare("SELECT title FROM discuss_polls WHERE discuss_poll_id = ?");
            $stmt->bind_param("i", $pollThreeId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTitlePollFourFromDiscussId($discussId)
    {
        try {
            $discuss = new discuss();
            $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);

            $stmt = $this->con->prepare("SELECT title FROM discuss_polls WHERE discuss_poll_id = ?");
            $stmt->bind_param("i", $pollFourId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTitlePollFiveFromDiscussId($discussId)
    {
        try {
            $discuss = new discuss();
            $pollFiveId = $discuss->getPollFiveIdFromDiscussId($discussId);

            $stmt = $this->con->prepare("SELECT title FROM discuss_polls WHERE discuss_poll_id = ?");
            $stmt->bind_param("i", $pollFiveId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollOneIdFromDiscussId($discussId)
    {
        try {
            $queryListOfDiscussPolls = "select discuss_poll_id from discuss_polls where discuss_id = $discussId
            order by date_created asc;";
            $resultListOfDiscussPolls = mysqli_query($this->con, $queryListOfDiscussPolls);
            $iterate = 0;
            $pollId = 0;
            while ($row = mysqli_fetch_array($resultListOfDiscussPolls)) {
                $discussPollId = $row['discuss_poll_id'];
                if ($iterate == 0) {
                    $pollId = $discussPollId;
                }
                $iterate++;
            }
            return $pollId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollTwoIdFromDiscussId($discussId)
    {
        try {
            $queryListOfDiscussPolls = "select discuss_poll_id from discuss_polls where discuss_id = $discussId
            order by date_created asc;";
            $resultListOfDiscussPolls = mysqli_query($this->con, $queryListOfDiscussPolls);
            $iterate = 0;
            $pollId = 0;
            while ($row = mysqli_fetch_array($resultListOfDiscussPolls)) {
                $discussPollId = $row['discuss_poll_id'];
                if ($iterate == 1) {
                    $pollId = $discussPollId;
                }
                $iterate++;
            }
            return $pollId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollThreeIdFromDiscussId($discussId)
    {
        try {
            $queryListOfDiscussPolls = "select discuss_poll_id from discuss_polls where discuss_id = $discussId
            order by date_created asc;";
            $resultListOfDiscussPolls = mysqli_query($this->con, $queryListOfDiscussPolls);
            $iterate = 0;
            $pollId = 0;
            while ($row = mysqli_fetch_array($resultListOfDiscussPolls)) {
                $discussPollId = $row['discuss_poll_id'];
                if ($iterate == 2) {
                    $pollId = $discussPollId;
                }
                $iterate++;
            }
            return $pollId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollFourIdFromDiscussId($discussId)
    {
        try {
            $queryListOfDiscussPolls = "select discuss_poll_id from discuss_polls where discuss_id = $discussId
            order by date_created asc;";
            $resultListOfDiscussPolls = mysqli_query($this->con, $queryListOfDiscussPolls);
            $iterate = 0;
            $pollId = 0;
            while ($row = mysqli_fetch_array($resultListOfDiscussPolls)) {
                $discussPollId = $row['discuss_poll_id'];
                if ($iterate == 3) {
                    $pollId = $discussPollId;
                }
                $iterate++;
            }
            return $pollId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollFiveIdFromDiscussId($discussId)
    {
        try {
            $queryListOfDiscussPolls = "select discuss_poll_id from discuss_polls where discuss_id = $discussId
            order by date_created asc;";
            $resultListOfDiscussPolls = mysqli_query($this->con, $queryListOfDiscussPolls);
            $iterate = 0;
            $pollId = 0;
            while ($row = mysqli_fetch_array($resultListOfDiscussPolls)) {
                $discussPollId = $row['discuss_poll_id'];
                if ($iterate == 4) {
                    $pollId = $discussPollId;
                }
                $iterate++;
            }
            return $pollId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollOneVoteCountFromDiscussId($discussId)
    {
        $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
        try {
            $stmt = $this->con->prepare("SELECT vote_count FROM discuss_polls WHERE discuss_poll_id = ?;");
            $stmt->bind_param("i", $pollOneId);
            if ($stmt->execute()) {
                $stmt->bind_result($voteCount);
                $stmt->fetch();
                $stmt->close();
                return $voteCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollTwoVoteCountFromDiscussId($discussId)
    {
        $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
        try {
            $stmt = $this->con->prepare("SELECT vote_count FROM discuss_polls WHERE discuss_poll_id = ?;");
            $stmt->bind_param("i", $pollTwoId);
            if ($stmt->execute()) {
                $stmt->bind_result($voteCount);
                $stmt->fetch();
                $stmt->close();
                return $voteCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollThreeVoteCountFromDiscussId($discussId)
    {
        $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
        try {
            $stmt = $this->con->prepare("SELECT vote_count FROM discuss_polls WHERE discuss_poll_id = ?;");
            $stmt->bind_param("i", $pollThreeId);
            if ($stmt->execute()) {
                $stmt->bind_result($voteCount);
                $stmt->fetch();
                $stmt->close();
                return $voteCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollFourVoteCountFromDiscussId($discussId)
    {
        $pollFourId = $this->getPollFourIdFromDiscussId($discussId);
        try {
            $stmt = $this->con->prepare("SELECT vote_count FROM discuss_polls WHERE discuss_poll_id = ?;");
            $stmt->bind_param("i", $pollFourId);
            if ($stmt->execute()) {
                $stmt->bind_result($voteCount);
                $stmt->fetch();
                $stmt->close();
                return $voteCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollFiveVoteCountFromDiscussId($discussId)
    {
        $pollFiveId = $this->getPollFiveIdFromDiscussId($discussId);
        try {
            $stmt = $this->con->prepare("SELECT vote_count FROM discuss_polls WHERE discuss_poll_id = ?;");
            $stmt->bind_param("i", $pollFiveId);
            if ($stmt->execute()) {
                $stmt->bind_result($voteCount);
                $stmt->fetch();
                $stmt->close();
                return $voteCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function userExistsInDiscussUserNonPrime($discussId, $isPrime, $userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_user_id FROM discuss_users WHERE discuss_id = ? 
            AND is_prime = ? AND user_id = ?;");
            $stmt->bind_param("iii", $discussId, $isPrime, $userId);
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

    private
    function getDiscussUserIdFromUserIdDiscussId($discussId, $isPrime, $userId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_user_id FROM discuss_users WHERE discuss_id = ? 
            AND is_prime = ? AND user_id = ?;");
            $stmt->bind_param("iii", $discussId, $isPrime, $userId);
            if ($stmt->execute()) {
                $stmt->bind_result($discussUserId);
                $stmt->fetch();
                $stmt->close();
                return $discussUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getClubIdFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_id FROM discuss_club WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubId);
                $stmt->fetch();
                $stmt->close();
                return $clubId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getSubjectIdFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM discuss_subjects WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getTeacherAnswerRoomFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_answer_room FROM discuss_subjects WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherAnswerRoom);
                $stmt->fetch();
                $stmt->close();
                return $teacherAnswerRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTeacherMessagesCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_messages_count FROM discuss_subjects WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherMessagesCount);
                $stmt->fetch();
                $stmt->close();
                return $teacherMessagesCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEventDiscuss($selectId, $userId)
    {
        try {
            $discuss = new discuss();
            $discussType = "event";
            $responseListOfEventDiscuss = array();

            $queryListOfEventDiscuss = "select discuss_id, date_created from discuss_events where event_id = $selectId 
            order by date_created desc;";
            $resultListOfEventDiscuss = mysqli_query($this->con, $queryListOfEventDiscuss);
            while ($row = mysqli_fetch_array($resultListOfEventDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussDateCreated = $row['date_created'];
                $discussIsDeleted = $this->getIsDeletedFromDiscussId($discussId);
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussTeacherAnswerRoom = "";
                    $discussTeacherMessagesCount = 0;
                    $discussSubTitle = $this->getDiscussSubTitleFromDiscussIdAndDiscussType($discussId, $discussType);

                    $responseListOfEventDiscuss = $discuss->getNonPrimeDiscussDetailsFromDiscussId($discussId,
                        $responseListOfEventDiscuss, $discussType,
                        $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                        $discussDateCreated, $userId, $discussSubTitle);
                }
            }

            if (isset($responseListOfEventDiscuss)) {
                return $responseListOfEventDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getSchoolIdFromSubjectDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_subjects WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolClassIdFromStudentsDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM discuss_students WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromStudentsDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_students WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolClassIdFromSubjectDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM discuss_subjects WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromTeachersDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_teachers WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromEmployeesDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_employees WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromGuardianSchoolDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_school_guardians WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolClassIdFromGuardianClassDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_school_class_guardians WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromStaffDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_staff WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromExStudentSchoolDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_school_ex_students WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getExStudentSchoolClassIdFromExStudentSchoolClassDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_class_id FROM discuss_school_class_ex_students WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentClassId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getSchoolIdFromClubDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_club WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getEventIdFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_id FROM discuss_events WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventId);
                $stmt->fetch();
                $stmt->close();
                return $eventId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getSchoolIdFromEventDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_events WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromExStudentSchoolClassDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_school_class_ex_students WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getSchoolIdFromGuardianSchoolClassDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM discuss_school_class_guardians WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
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

    private
    function getDiscussTypeFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_type FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($discussType);
                $stmt->fetch();
                $stmt->close();
                return $discussType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getDiscussSubTitleFromDiscussIdAndDiscussType($discussId, $discussType)
    {
        $subTitle = "";
        $school = new school();
        $club = new club();
        $event = new event();
        $classes = new classes();
        $exStudent = new exStudent();
        $subject = new subject();

        switch ($discussType) {
            case "guestschool": {
                $guestSchoolId = $this->getGuestSchoolIdFromDiscussId($discussId);
                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $subTitle = $guestSchoolTitle;
            }
                break;

            case "club": {
                $clubId = $this->getClubIdFromDiscussId($discussId);
                $clubName = $club->getClubNameFromClubId($clubId);
                $subTitle = $clubName;
            }
                break;

            case "event": {
                $eventId = $this->getEventIdFromDiscussId($discussId);
                $eventName = $event->getEventTitleFromEventId($eventId);
                $subTitle = $eventName;
            }
                break;

            case "subject": {
                $subjectId = $this->getSubjectIdFromDiscussId($discussId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subTitle = $subjectTitle;
            }
                break;

            case "studentclass": {
                $schoolClassId = $this->getSchoolClassIdFromStudentsDiscussId($discussId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $subTitle = $schoolClassName;
            }
                break;

            case "teachers": {
                $schoolId = $this->getSchoolIdFromTeachersDiscussId($discussId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subTitle = "Teachers of " . $schoolTitle;
            }
                break;

            case "employees": {
                $schoolId = $this->getSchoolIdFromEmployeesDiscussId($discussId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subTitle = "Employees of " . $schoolTitle;
            }
                break;

            case "guardianschool": {
                $schoolId = $this->getSchoolIdFromGuardianSchoolDiscussId($discussId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subTitle = "Parents of " . $schoolTitle;
            }
                break;

            case "guardianclass": {
                $schoolClassId = $this->getSchoolClassIdFromGuardianClassDiscussId($discussId);
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $subTitle = "Parents of " . $schoolClassName;
            }
                break;

            case "staff": {
                $schoolId = $this->getSchoolIdFromStaffDiscussId($discussId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subTitle = "Staff of " . $schoolTitle;
            }
                break;

            case "exstudentschool": {
                $schoolId = $this->getSchoolIdFromExStudentSchoolDiscussId($discussId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subTitle = "ExStudents of " . $schoolTitle;
            }
                break;

            case "exstudentclass": {
                $schoolClassId = $this->getExStudentSchoolClassIdFromExStudentSchoolClassDiscussId($discussId);
                $schoolClassName = $exStudent->getExStudentClassNameFromExStudentClassId($schoolClassId);
                $subTitle = "ExStudents of " . $schoolClassName;
            }
                break;
        }
        return $subTitle;
    }

    private
    function getMessageFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT message FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($message);
                $stmt->fetch();
                $stmt->close();
                return $message;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getHasPollFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_poll FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasPoll);
                $stmt->fetch();
                $stmt->close();
                return $hasPoll;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getNumberOfOptionsFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_options FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfOptions);
                $stmt->fetch();
                $stmt->close();
                return $numberOfOptions;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getPollExpiryDateFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT poll_expiry_date FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($pollExpiryDate);
                $stmt->fetch();
                $stmt->close();
                return $pollExpiryDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getHasPollExpiredFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_poll_expired FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasPollExpired);
                $stmt->fetch();
                $stmt->close();
                return $hasPollExpired;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getHasImageFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_image FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasImage);
                $stmt->fetch();
                $stmt->close();
                return $hasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getIsFlaggedFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_flagged FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($isFlagged);
                $stmt->fetch();
                $stmt->close();
                return $isFlagged;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getImageLinkFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($imageLink);
                $stmt->fetch();
                $stmt->close();
                return $imageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getAnswerRoomFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT answer_room FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($answerRoom);
                $stmt->fetch();
                $stmt->close();
                return $answerRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getLikeCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT like_count FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($likeCount);
                $stmt->fetch();
                $stmt->close();
                return $likeCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getFavCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT fav_count FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($favCount);
                $stmt->fetch();
                $stmt->close();
                return $favCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getMessagesCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT messages_count FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($messagesCount);
                $stmt->fetch();
                $stmt->close();
                return $messagesCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTotalVoteCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_vote_count FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalVoteCount);
                $stmt->fetch();
                $stmt->close();
                return $totalVoteCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getDateCreatedFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateCreated);
                $stmt->fetch();
                $stmt->close();
                return $dateCreated;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getCreatedByDiscussUserIdFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_discuss_user_id FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($createdByDiscussUserId);
                $stmt->fetch();
                $stmt->close();
                return $createdByDiscussUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getDiscussIdFromDiscussPollId($discussPollId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_id FROM discuss_polls WHERE discuss_poll_id = ?;");
            $stmt->bind_param("i", $discussPollId);
            if ($stmt->execute()) {
                $stmt->bind_result($discussId);
                $stmt->fetch();
                $stmt->close();
                return $discussId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function createUserInDiscussUserPrimeFromUserDetails($discussId, $discussUserId, $userPrimeId, $userAccountId, 
                                                         $userSubAccountType, $isCreator, $isFav, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss_user_prime (discuss_user_id,discuss_id,user_prime_id, user_account_id, 
                user_sub_account_type,is_creator,is_fav,date_created, school_id) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiisiisi", $discussUserId, $discussId, $userPrimeId, $userAccountId,
                $userSubAccountType, $isCreator, $isFav, $dateCreated, $schoolId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $discussUserId = mysqli_insert_id($this->con);
                $stmt->close();
                return $discussUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getDiscussUserIdFromDiscussUserPrimeId($discussUserPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_user_id FROM discuss_user_prime WHERE discuss_user_prime_id = ?;");
            $stmt->bind_param("i", $discussUserPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($discussUserId);
                $stmt->fetch();
                $stmt->close();
                return $discussUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function addUserToDiscussUserVotes($discussUserId, $discussPollId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss_user_votes (discuss_user_id, discuss_poll_id, date_created) VALUES (?,?,?)");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iis", $discussUserId, $discussPollId, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    private
    function setHasAnsweredPollFromDiscussUserId($hasAnsweredPoll, $discussUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss_users SET has_answered_poll = ?, date_modified = ? WHERE discuss_users.discuss_user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $hasAnsweredPoll, $dateModified, $discussUserId);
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

    private
    function addDiscussPollVoteCountFromDiscussPollId($discussPollId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss_polls SET vote_count = (vote_count + 1),date_modified = ? WHERE discuss_polls.discuss_poll_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussPollId);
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

    private
    function createUserInDiscussUserFromUserDetails($discussId, $userId, $hasLiked, $isPrime, $hasFlagged, $hasAnsweredPoll, $isMute, $isCreator)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss_users (discuss_id, user_id, has_liked,
            is_prime,has_flagged,has_answered_poll,is_mute,is_creator,
            date_created) VALUES (?,?,?,?,?,?,?,?,?)");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiis", $discussId, $userId, $hasLiked, $isPrime, $hasFlagged,
                $hasAnsweredPoll, $isMute, $isCreator, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $discussUserId = mysqli_insert_id($this->con);
                $stmt->close();
                return $discussUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getIsFavFromDiscussUserPrimeId($discussUserPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_fav FROM discuss_user_prime WHERE discuss_user_prime_id = ?;");
            $stmt->bind_param("i", $discussUserPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isFav);
                $stmt->fetch();
                $stmt->close();
                return $isFav;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function setIsFavFromDiscussUserPrimeId($isFav, $discussUserPrimeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss_user_prime SET is_fav = ? WHERE discuss_user_prime_id = ?");
            $stmt->bind_param("ii", $isFav, $discussUserPrimeId);
            if ($stmt->execute()) {
                $stmt->fetch();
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

    private
    function removeFavCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET fav_count = (fav_count - 1),date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function addFavCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET fav_count = (fav_count + 1),date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function removeFlagCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET flag_count = (flag_count - 1),date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function addFlagCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET flag_count = (flag_count + 1),date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function setHasFlaggedFromDiscussUserId($hasFlagged, $discussUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss_users SET has_flagged = ?, date_modified = ? WHERE discuss_users.discuss_user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $hasFlagged, $dateModified, $discussUserId);
            if ($stmt->execute()) {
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

    private
    function setFlagReviewedFromDiscussId($flagReviewed, $discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET flag_reviewed = ?, date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $flagReviewed, $dateModified, $discussId);
            if ($stmt->execute()) {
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

    private
    function setIsDeletedFromDiscussId($isDeleted, $discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET is_deleted = ?, date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $discussId);
            if ($stmt->execute()) {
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

    private
    function notifyDiscussCreatorOfDiscussDeleted($discussId)
    {
        try {
            /* TODO Notification*/

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function notifyDiscussCreatorOfDiscussFlagsReviewed($discussId)
    {
        try {
            /* TODO Notification*/

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function setHasLikedFromDiscussUserId($hasLiked, $discussUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss_users SET has_liked = ?, date_modified = ? WHERE discuss_users.discuss_user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $hasLiked, $dateModified, $discussUserId);
            if ($stmt->execute()) {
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

    private
    function removeLikeCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET like_count = (like_count - 1),date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function addLikeCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET like_count = (like_count + 1),date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function addMessageCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET messages_count = (messages_count + 1),
            date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function addTotalVoteCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss SET total_vote_count = (total_vote_count + 1),
            date_modified = ? WHERE discuss.discuss_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $discussId);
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

    private
    function createChatMessageFromDiscussIdAndDetails($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO discuss_user_messages (discuss_id, discuss_user_id, message,message_type,is_teachers_answer,
            date_created) VALUES (?,?,?,?,?,?)");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iissis", $discussId, $discussUserId, $message, $messageType, $isTeacherAnswer, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    private
    function setIsMuteFromDiscussUserId($isMute, $discussUserId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE discuss_users SET is_mute = ?, date_modified = ? WHERE discuss_users.discuss_user_id = ?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isMute, $dateModified, $discussUserId);
            if ($stmt->execute()) {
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

    public function reviewDiscussListOfDiscusses($isDeleted, $discussType, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $isFlagged = 1;

            /* Can this in the long run */
            $queryListOfReviewDiscuss = "select * from discuss where discuss_type = $discussType and is_deleted = $isDeleted and is_flagged = $isFlagged
            order by flag_count desc;";
            $resultListOfReviewDiscuss = mysqli_query($this->con, $queryListOfReviewDiscuss);
            $responseListOfReviewDiscuss = array();
            while ($row = mysqli_fetch_array($resultListOfReviewDiscuss)) {
                $discussId = $row['discuss_id'];
                $discussIsDeleted = $row['is_deleted'];
                if ($discussIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $discussSchoolId = $this->getSchoolIdFromStudentsDiscussId($discussId);
                    $discussSchoolTitle = $school->getPrimeSchoolTitle($discussSchoolId);

                    $discussMessage = $row['message'];
                    $discussHasMessage = $row['has_message'];
                    $discussHasPoll = $row['has_poll'];
                    $discussFlagReviewed = $row['flag_reviewed'];
                    $discussFlagCount = $row['flag_count'];
                    $discussIsFlagged = $row['is_flagged'];
                    $discussNumberOfOptions = $row['number_of_options'];
                    $discussPollExpiryDate = $row['poll_expiry_date'];
                    $discussHasPollExpired = $row['has_poll_expired'];
                    $discussHasImage = $row['has_image'];
                    $discussImageLink = $row['image_link'];
                    $discussAnswerRoom = $row['answer_room'];
                    $discussLikeCount = $row['like_count'];
                    $discussFavCount = $row['fav_count'];
                    $discussMessagesCount = $row['messages_count'];
                    $discussTotalVoteCount = $row['total_vote_count'];
                    $discussDateCreated = $row['date_created'];
                    $discussCreatedByDiscussUserId = $row['created_by_discuss_user_id'];
                    $discussCreatedByUserId = $this->getUserIdFromDiscussUserId($discussCreatedByDiscussUserId);
                    if ($this->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $discussUserId = $this->getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $discussUserHasFlagged = $this->getHasFlaggedFromDiscussUserId($discussUserId);
                        $discussUserHasLiked = $this->getHasLikedFromDiscussUserId($discussUserId);
                        $discussUserHasFav = $this->getHasFavFromDiscussUserId($discussUserId);
                        $discussUserIsMute = $this->getIsMuteFromDiscussUserId($discussUserId);

                        if ($discussCreatedByDiscussUserId == $discussUserId) {
                            $discussUserIsDiscussCreator = 1;
                            $discussCreatedByDiscussUserIsPrime = 1;
                            $discussCreatedByDiscussUserPrimeId = $userPrimeId;
                            $discussCreatedByDiscussUserAccountId = $userAccountId;
                            $discussCreatedByDiscussUserSubAccountType = $userSubAccountType;
                        } else {
                            $discussUserIsDiscussCreator = 0;
                            $discussCreatedByDiscussUserIsPrime = $this->getIsPrimeFromDiscussUserId($discussUserId);
                            if ($discussCreatedByDiscussUserIsPrime > 0) {
                                $discussCreatedByDiscussUserPrimeId = $this->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                                $discussCreatedByDiscussUserAccountId = $this->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                                $discussCreatedByDiscussUserSubAccountType = $this->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                            } else {
                                $discussCreatedByDiscussUserPrimeId = 0;
                                $discussCreatedByDiscussUserAccountId = 0;
                                $discussCreatedByDiscussUserSubAccountType = "Guest";
                            }
                        }
                        if ($discussCreatedByDiscussUserIsPrime > 0) {
                            $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                            $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                            $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                            $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                        } else {
                            $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                            $discussCreatedByDiscussUserAbb = "";
                            $discussCreatedByDiscussUserHasImage = 1;
                            $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
                        }


                        if ($discussHasPoll > 0) {
                            $discussUserHasAnsweredPoll = $this->getHasAnsweredPollFromDiscussUserId($discussUserId);
                            switch ($discussNumberOfOptions) {
                                case 0: {
                                    /* Do nothing */
                                    $pollOneTitle = "";
                                    $pollTwoTitle = "";
                                    $pollThreeTitle = "";
                                    $pollFourTitle = "";
                                    $pollFiveTitle = "";
                                    $pollOneId = 0;
                                    $pollTwoId = 0;
                                    $pollThreeId = 0;
                                    $pollFourId = 0;
                                    $pollFiveId = 0;
                                    $pollOneVoteCount = 0;
                                    $pollTwoVoteCount = 0;
                                    $pollThreeVoteCount = 0;
                                    $pollFourVoteCount = 0;
                                    $pollFiveVoteCount = 0;
                                }
                                    break;

                                case 1: {
                                    /* Do nothing .. Duh ! Cant have a poll with just one option */
                                    $pollOneTitle = "";
                                    $pollTwoTitle = "";
                                    $pollThreeTitle = "";
                                    $pollFourTitle = "";
                                    $pollFiveTitle = "";
                                    $pollOneId = 0;
                                    $pollTwoId = 0;
                                    $pollThreeId = 0;
                                    $pollFourId = 0;
                                    $pollFiveId = 0;
                                    $pollOneVoteCount = 0;
                                    $pollTwoVoteCount = 0;
                                    $pollThreeVoteCount = 0;
                                    $pollFourVoteCount = 0;
                                    $pollFiveVoteCount = 0;
                                }
                                    break;

                                case 2: {
                                    $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                                    $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                                    $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                                    $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                                    $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                                    $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                                    $pollThreeTitle = "";
                                    $pollFourTitle = "";
                                    $pollFiveTitle = "";
                                    $pollThreeId = 0;
                                    $pollFourId = 0;
                                    $pollFiveId = 0;
                                    $pollThreeVoteCount = 0;
                                    $pollFourVoteCount = 0;
                                    $pollFiveVoteCount = 0;
                                }
                                    break;

                                case 3: {
                                    $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                                    $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                                    $pollThreeTitle = $this->getTitlePollThreeFromDiscussId($discussId);
                                    $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                                    $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                                    $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
                                    $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                                    $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                                    $pollThreeVoteCount = $this->getPollThreeVoteCountFromDiscussId($discussId);
                                    $pollFourTitle = "";
                                    $pollFiveTitle = "";
                                    $pollFourId = 0;
                                    $pollFiveId = 0;
                                    $pollFourVoteCount = 0;
                                    $pollFiveVoteCount = 0;
                                }
                                    break;

                                case 4: {
                                    $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                                    $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                                    $pollThreeTitle = $this->getTitlePollThreeFromDiscussId($discussId);
                                    $pollFourTitle = $this->getTitlePollFourFromDiscussId($discussId);
                                    $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                                    $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                                    $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
                                    $pollFourId = $this->getPollFourIdFromDiscussId($discussId);
                                    $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                                    $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                                    $pollThreeVoteCount = $this->getPollThreeVoteCountFromDiscussId($discussId);
                                    $pollFourVoteCount = $this->getPollFourVoteCountFromDiscussId($discussId);
                                    $pollFiveTitle = "";
                                    $pollFiveId = 0;
                                    $pollFiveVoteCount = 0;
                                }
                                    break;

                                case 5: {
                                    $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                                    $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                                    $pollThreeTitle = $this->getTitlePollThreeFromDiscussId($discussId);
                                    $pollFourTitle = $this->getTitlePollFourFromDiscussId($discussId);
                                    $pollFiveTitle = $this->getTitlePollFiveFromDiscussId($discussId);
                                    $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                                    $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                                    $pollThreeId = $this->getPollThreeIdFromDiscussId($discussId);
                                    $pollFourId = $this->getPollFourIdFromDiscussId($discussId);
                                    $pollFiveId = $this->getPollFiveIdFromDiscussId($discussId);
                                    $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                                    $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                                    $pollThreeVoteCount = $this->getPollThreeVoteCountFromDiscussId($discussId);
                                    $pollFourVoteCount = $this->getPollFourVoteCountFromDiscussId($discussId);
                                    $pollFiveVoteCount = $this->getPollFiveVoteCountFromDiscussId($discussId);
                                }
                                    break;

                                default: {
                                    $pollOneTitle = $this->getTitlePollOneFromDiscussId($discussId);
                                    $pollTwoTitle = $this->getTitlePollTwoFromDiscussId($discussId);
                                    $pollOneId = $this->getPollOneIdFromDiscussId($discussId);
                                    $pollTwoId = $this->getPollTwoIdFromDiscussId($discussId);
                                    $pollOneVoteCount = $this->getPollOneVoteCountFromDiscussId($discussId);
                                    $pollTwoVoteCount = $this->getPollTwoVoteCountFromDiscussId($discussId);
                                    $pollThreeTitle = "";
                                    $pollFourTitle = "";
                                    $pollFiveTitle = "";
                                    $pollThreeId = 0;
                                    $pollFourId = 0;
                                    $pollFiveId = 0;
                                    $pollThreeVoteCount = 0;
                                    $pollFourVoteCount = 0;
                                    $pollFiveVoteCount = 0;
                                }
                                    break;
                            }
                        } else {
                            $discussUserHasAnsweredPoll = 0;
                            $pollOneTitle = "";
                            $pollTwoTitle = "";
                            $pollThreeTitle = "";
                            $pollFourTitle = "";
                            $pollFiveTitle = "";
                            $pollOneId = 0;
                            $pollTwoId = 0;
                            $pollThreeId = 0;
                            $pollFourId = 0;
                            $pollFiveId = 0;
                            $pollOneVoteCount = 0;
                            $pollTwoVoteCount = 0;
                            $pollThreeVoteCount = 0;
                            $pollFourVoteCount = 0;
                            $pollFiveVoteCount = 0;
                        }
                    } else {
                        $discussUserIsDiscussCreator = 0;
                        $discussUserId = 0;
                        $discussUserHasFlagged = 0;
                        $discussUserHasLiked = 0;
                        $discussUserHasFav = 0;
                        $discussUserIsMute = 0;
                        $discussCreatedByDiscussUserIsPrime = $this->getIsPrimeFromDiscussUserId($discussUserId);
                        if ($discussCreatedByDiscussUserIsPrime > 0) {
                            $discussCreatedByDiscussUserPrimeId = $this->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                            $discussCreatedByDiscussUserAccountId = $this->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                            $discussCreatedByDiscussUserSubAccountType = $this->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                            $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                            $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                            $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                            $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                                $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                        } else {
                            $discussCreatedByDiscussUserSubAccountType = "Guest";
                            $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                            $discussCreatedByDiscussUserAbb = "";
                            $discussCreatedByDiscussUserHasImage = 1;
                            $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
                        }

                        $discussUserHasAnsweredPoll = 0;
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }

                    if ($discussHasPoll > 0) {
                        if ($discussHasPollExpired > 0) {
                            $discussPollDate = getTimeAgo($discussPollExpiryDate);
                        } else {
                            $discussPollDate = getInTime($discussPollExpiryDate);
                        }
                    } else {
                        $discussPollDate = "";
                    }
                    $discussSchoolAbb = $school->getPrimeSchoolAbb($discussSchoolId);
                    $discussSchoolHasImage = $school->getPrimeSchoolHasImage($discussSchoolId);
                    $discussSchoolImageLink = $school->getPrimeSchoolImage($discussSchoolId);
                    array_push($responseListOfReviewDiscuss, array(
                        'discuss_id' => $discussId,
                        'discuss_type' => $discussType,
                        'discuss_message' => $discussMessage,
                        'discuss_has_message' => $discussHasMessage,
                        'discuss_has_poll' => $discussHasPoll,
                        'discuss_number_of_options' => $discussNumberOfOptions,
                        'discuss_poll_expiry_date' => $discussPollDate,
                        'discuss_has_poll_expired' => $discussHasPollExpired,
                        'discuss_has_image' => $discussHasImage,
                        'discuss_image_link' => $discussImageLink,
                        'discuss_answer_room' => $discussAnswerRoom,
                        'discuss_is_flagged' => $discussIsFlagged,
                        'discuss_flag_reviewed' => $discussFlagReviewed,
                        'discuss_flag_count' => $discussFlagCount,
                        'discuss_like_count' => $discussLikeCount,
                        'discuss_fav_count' => $discussFavCount,
                        'discuss_messages_count' => $discussMessagesCount,
                        'discuss_total_vote_count' => $discussTotalVoteCount,
                        'discuss_poll_one_vote_count' => $pollOneVoteCount,
                        'discuss_poll_two_vote_count' => $pollTwoVoteCount,
                        'discuss_poll_three_vote_count' => $pollThreeVoteCount,
                        'discuss_poll_four_vote_count' => $pollFourVoteCount,
                        'discuss_poll_five_vote_count' => $pollFiveVoteCount,
                        'discuss_poll_one_title' => $pollOneTitle,
                        'discuss_poll_two_title' => $pollTwoTitle,
                        'discuss_poll_three_title' => $pollThreeTitle,
                        'discuss_poll_four_title' => $pollFourTitle,
                        'discuss_poll_five_title' => $pollFiveTitle,
                        'discuss_user_is_creator' => $discussUserIsDiscussCreator,
                        'discuss_user_has_answered_poll' => $discussUserHasAnsweredPoll,
                        'discuss_poll_one_id' => $pollOneId,
                        'discuss_poll_two_id' => $pollTwoId,
                        'discuss_poll_three_id' => $pollThreeId,
                        'discuss_poll_four_id' => $pollFourId,
                        'discuss_poll_five_id' => $pollFiveId,
                        'discuss_user_has_flagged' => $discussUserHasFlagged,
                        'discuss_user_has_liked' => $discussUserHasLiked,
                        'discuss_user_has_fav' => $discussUserHasFav,
                        'discuss_user_is_mute' => $discussUserIsMute,
                        'school_id' => $discussSchoolId,
                        'school_name' => $discussSchoolTitle,
                        'school_abb' => $discussSchoolAbb,
                        'school_has_image' => $discussSchoolHasImage,
                        'school_image_link' => $discussSchoolImageLink,
                        'created_by_user_name' => $discussCreatedByDiscussUserName,
                        'created_by_user_abb' => $discussCreatedByDiscussUserAbb,
                        'created_by_user_sub_account_type' => $discussCreatedByDiscussUserSubAccountType,
                        'created_by_user_has_image' => $discussCreatedByDiscussUserHasImage,
                        'created_by_user_image_link' => $discussCreatedByDiscussUserImageLink,
                        'date_created' => $discussDateCreated
                    ));
                }
            }

            if (isset($responseListOfReviewDiscuss)
            ) {
                return $responseListOfReviewDiscuss;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function notifyDiscussUsersOfNewChatMessage($discussId, $discussUserId, $message, $messageType, $isTeacherAnswer)
    {
        try {
            /* TODO Notification*/

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function notifyDiscussCreatorOfPollSubmissionByUser($discussPollId, $discussId, $userId)
    {
        try {
            /* TODO Notification*/

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function notifyDiscussCreatorOfPollSubmissionByPrimeUser($discussPollId, $discussId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* TODO Notification*/

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDiscussPollIdFromDiscussUserId($discussUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT discuss_poll_id FROM discuss_user_votes WHERE discuss_user_id = ?;");
            $stmt->bind_param("i", $discussUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($discussPollId);
                $stmt->fetch();
                $stmt->close();
                return $discussPollId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasMessageFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_message FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasMessage);
                $stmt->fetch();
                $stmt->close();
                return $hasMessage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFlagReviewedFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT flag_reviewed FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($flagReviewed);
                $stmt->fetch();
                $stmt->close();
                return $flagReviewed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFlagCountFromDiscussId($discussId)
    {
        try {
            $stmt = $this->con->prepare("SELECT flag_count FROM discuss WHERE discuss_id = ?;");
            $stmt->bind_param("i", $discussId);
            if ($stmt->execute()) {
                $stmt->bind_result($flagCount);
                $stmt->fetch();
                $stmt->close();
                return $flagCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDiscussDetailsFromDiscussId($discussId, $responseArray, $discussType,
                                                    $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                                                    $discussDateCreated, $userPrimeId, $userAccountId,
                                                    $userSubAccountType, $discussSubtitle)
    {
        $user = new user();
        $discuss = new discuss();

        $discussHasMessage = $discuss->getHasMessageFromDiscussId($discussId);
        $discussMessage = $discuss->getMessageFromDiscussId($discussId);
        $discussHasImage = $discuss->getHasImageFromDiscussId($discussId);
        $discussImageLink = $discuss->getImageLinkFromDiscussId($discussId);
        $discussAnswerRoom = $discuss->getAnswerRoomFromDiscussId($discussId);
        $discussLikeCount = $discuss->getLikeCountFromDiscussId($discussId);
        $discussFavCount = $discuss->getFavCountFromDiscussId($discussId);
        $discussMessagesCount = $discuss->getMessagesCountFromDiscussId($discussId);

        $isFlagged = $discuss->getIsFlaggedFromDiscussId($discussId);
        if ($isFlagged > 0) {
            $discussIsReviewed = $discuss->getFlagReviewedFromDiscussId($discussId);
            $flagCount = $discuss->getFlagCountFromDiscussId($discussId);
        } else {
            $discussIsReviewed = 0;
            $flagCount = 0;
        }

        $discussHasPoll = $discuss->getHasPollFromDiscussId($discussId);
        if ($discussHasPoll > 0) {
            $discussNumberOfOptions = $discuss->getNumberOfOptionsFromDiscussId($discussId);
            $discussPollExpiryDate = $discuss->getPollExpiryDateFromDiscussId($discussId);
            $discussHasPollExpired = $discuss->getHasPollExpiredFromDiscussId($discussId);
            $discussTotalVoteCount = $discuss->getTotalVoteCountFromDiscussId($discussId);
        } else {
            $discussNumberOfOptions = 0;
            $discussPollExpiryDate = "";
            $discussHasPollExpired = 0;
            $discussTotalVoteCount = 0;
        }

        $discussCreatedByDiscussUserId = $discuss->getCreatedByDiscussUserIdFromDiscussId($discussId);
        $discussCreatedByUserId = $discuss->getUserIdFromDiscussUserId($discussCreatedByDiscussUserId);
        if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $discussUserId = $discuss->getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
            $discussUserHasFlagged = $discuss->getHasFlaggedFromDiscussUserId($discussUserId);
            $discussUserHasLiked = $discuss->getHasLikedFromDiscussUserId($discussUserId);
            $discussUserHasFav = $discuss->getHasFavFromDiscussUserId($discussUserId);
            $discussUserIsMute = $discuss->getIsMuteFromDiscussUserId($discussUserId);
            if ($discussCreatedByDiscussUserId == $discussUserId) {
                $discussUserIsDiscussCreator = 1;
                $discussCreatedByDiscussUserIsPrime = 1;
                $discussCreatedByDiscussUserPrimeId = $userPrimeId;
                $discussCreatedByDiscussUserAccountId = $userAccountId;
                $discussCreatedByDiscussUserSubAccountType = $userSubAccountType;
            } else {
                $discussUserIsDiscussCreator = 0;
                $discussCreatedByDiscussUserIsPrime = $discuss->getIsPrimeFromDiscussUserId($discussUserId);
                if ($discussCreatedByDiscussUserIsPrime > 0) {
                    $discussCreatedByDiscussUserPrimeId = $discuss->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                    $discussCreatedByDiscussUserAccountId = $discuss->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                    $discussCreatedByDiscussUserSubAccountType = $discuss->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                } else {
                    $discussCreatedByDiscussUserPrimeId = 0;
                    $discussCreatedByDiscussUserAccountId = 0;
                    $discussCreatedByDiscussUserSubAccountType = "Guest";
                }
            }
            if ($discussCreatedByDiscussUserIsPrime > 0) {
                $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
            } else {
                $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                $discussCreatedByDiscussUserAbb = "";
                $discussCreatedByDiscussUserHasImage = 1;
                $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
            }

            if ($discussHasPoll > 0) {
                $discussUserHasAnsweredPoll = $discuss->getHasAnsweredPollFromDiscussUserId($discussUserId);
                if ($discussUserHasAnsweredPoll > 0) {
                    $discussUserAnsweredPollId = $discuss->getDiscussPollIdFromDiscussUserId($discussUserId);
                } else {
                    $discussUserAnsweredPollId = 0;
                }
                switch ($discussNumberOfOptions) {
                    case 0: {
                        /* Do nothing */
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 1: {
                        /* Do nothing .. Duh ! Cant have a poll with just one option */
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 2: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 3: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 4: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                        $pollFourTitle = $discuss->getTitlePollFourFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                        $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourVoteCount = $discuss->getPollFourVoteCountFromDiscussId($discussId);
                        $pollFiveTitle = "";
                        $pollFiveId = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 5: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                        $pollFourTitle = $discuss->getTitlePollFourFromDiscussId($discussId);
                        $pollFiveTitle = $discuss->getTitlePollFiveFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                        $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);
                        $pollFiveId = $discuss->getPollFiveIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourVoteCount = $discuss->getPollFourVoteCountFromDiscussId($discussId);
                        $pollFiveVoteCount = $discuss->getPollFiveVoteCountFromDiscussId($discussId);
                    }
                        break;

                    default: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;
                }
            } else {
                $discussUserHasAnsweredPoll = 0;
                $discussUserAnsweredPollId = 0;
                $pollOneTitle = "";
                $pollTwoTitle = "";
                $pollThreeTitle = "";
                $pollFourTitle = "";
                $pollFiveTitle = "";
                $pollOneId = 0;
                $pollTwoId = 0;
                $pollThreeId = 0;
                $pollFourId = 0;
                $pollFiveId = 0;
                $pollOneVoteCount = 0;
                $pollTwoVoteCount = 0;
                $pollThreeVoteCount = 0;
                $pollFourVoteCount = 0;
                $pollFiveVoteCount = 0;
            }
        } else {
            $discussUserIsDiscussCreator = 0;
            $discussUserId = 0;
            $discussUserHasFlagged = 0;
            $discussUserHasLiked = 0;
            $discussUserHasFav = 0;
            $discussUserIsMute = 0;
            $discussCreatedByDiscussUserIsPrime = $discuss->getIsPrimeFromDiscussUserId($discussUserId);
            if ($discussCreatedByDiscussUserIsPrime > 0) {
                $discussCreatedByDiscussUserPrimeId = $discuss->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserAccountId = $discuss->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserSubAccountType = $discuss->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
            } else {
                $discussCreatedByDiscussUserPrimeId = 0;
                $discussCreatedByDiscussUserAccountId = 0;
                $discussCreatedByDiscussUserSubAccountType = "Guest";
                $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                $discussCreatedByDiscussUserAbb = "";
                $discussCreatedByDiscussUserHasImage = 1;
                $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
            }

            $discussUserHasAnsweredPoll = 0;
            $discussUserAnsweredPollId = 0;
            $pollOneTitle = "";
            $pollTwoTitle = "";
            $pollThreeTitle = "";
            $pollFourTitle = "";
            $pollFiveTitle = "";
            $pollOneId = 0;
            $pollTwoId = 0;
            $pollThreeId = 0;
            $pollFourId = 0;
            $pollFiveId = 0;
            $pollOneVoteCount = 0;
            $pollTwoVoteCount = 0;
            $pollThreeVoteCount = 0;
            $pollFourVoteCount = 0;
            $pollFiveVoteCount = 0;
        }

        if ($discussHasPoll > 0) {
            if ($discussHasPollExpired > 0) {
                $discussPollDate = getTimeAgo($discussPollExpiryDate);
            } else {
                $discussPollDate = getInTime($discussPollExpiryDate);
            }
        } else {
            $discussPollDate = "";
        }

        $discussDateCreatedStrt = strtotime($discussDateCreated);

        array_push($responseArray, array(
            '0' => $discussId,
            '1' => $discussMessage,
            '2' => $discussHasPoll,
            '3' => $discussNumberOfOptions,
            '4' => $discussPollDate,
            '5' => $discussHasPollExpired,
            '6' => $discussHasImage,
            '7' => $discussImageLink,
            '8' => $discussAnswerRoom,
            '9' => $discussTeacherAnswerRoom,
            'a' => $discussTeacherMessagesCount,
            'b' => $discussLikeCount,
            'c' => $discussFavCount,
            'd' => $discussMessagesCount,
            'e' => $discussTotalVoteCount,
            'f' => getTimeAgo($discussDateCreated),
            'g' => $discussUserHasFlagged,
            'h' => $discussUserHasLiked,
            'i' => $discussUserHasFav,
            'j' => $discussUserIsMute,
            'k' => $discussUserIsDiscussCreator,
            'l' => $discussCreatedByUserId,
            'm' => $discussCreatedByDiscussUserIsPrime,
            'n' => $discussCreatedByDiscussUserPrimeId,
            'o' => $discussCreatedByDiscussUserAccountId,
            'p' => $discussCreatedByDiscussUserSubAccountType,
            'q' => $discussCreatedByDiscussUserName,
            'r' => $discussCreatedByDiscussUserAbb,
            's' => $discussCreatedByDiscussUserHasImage,
            't' => $discussCreatedByDiscussUserImageLink,
            'u' => $discussUserHasAnsweredPoll,
            'v' => $pollOneTitle,
            'w' => $pollTwoTitle,
            'x' => $pollThreeTitle,
            'y' => $pollFourTitle,
            'z' => $pollFiveTitle,
            'A' => $pollOneId,
            'B' => $pollTwoId,
            'C' => $pollThreeId,
            'D' => $pollFourId,
            'E' => $pollFiveId,
            'F' => $discussUserAnsweredPollId,
            'G' => $pollOneVoteCount,
            'H' => $pollTwoVoteCount,
            'I' => $pollThreeVoteCount,
            'J' => $pollFourVoteCount,
            'K' => $pollFiveVoteCount,
            'L' => $discussType,
            'M' => $isFlagged,
            'N' => $discussHasMessage,
            'O' => $discussIsReviewed,
            'P' => $flagCount,
            'Q' => $discussSubtitle,
            'R' => $discussDateCreatedStrt
        ));
        return $responseArray;
    }

    private function getFlaggedDiscussDetailsFromDiscussId($discussId, $responseArray, $discussType,
                                                    $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                                                    $discussDateCreated, $userPrimeId, $userAccountId,
                                                    $userSubAccountType, $discussSubtitle)
    {
        $user = new user();
        $discuss = new discuss();

        $isFlagged = $discuss->getIsFlaggedFromDiscussId($discussId);
        if ($isFlagged > 0) {
            $discussHasMessage = $discuss->getHasMessageFromDiscussId($discussId);
            $discussMessage = $discuss->getMessageFromDiscussId($discussId);
            $discussHasImage = $discuss->getHasImageFromDiscussId($discussId);
            $discussImageLink = $discuss->getImageLinkFromDiscussId($discussId);
            $discussAnswerRoom = $discuss->getAnswerRoomFromDiscussId($discussId);
            $discussLikeCount = $discuss->getLikeCountFromDiscussId($discussId);
            $discussFavCount = $discuss->getFavCountFromDiscussId($discussId);
            $discussMessagesCount = $discuss->getMessagesCountFromDiscussId($discussId);

            $discussIsReviewed = $discuss->getFlagReviewedFromDiscussId($discussId);
            $flagCount = $discuss->getFlagCountFromDiscussId($discussId);
            $discussHasPoll = $discuss->getHasPollFromDiscussId($discussId);
            if ($discussHasPoll > 0) {
                $discussNumberOfOptions = $discuss->getNumberOfOptionsFromDiscussId($discussId);
                $discussPollExpiryDate = $discuss->getPollExpiryDateFromDiscussId($discussId);
                $discussHasPollExpired = $discuss->getHasPollExpiredFromDiscussId($discussId);
                $discussTotalVoteCount = $discuss->getTotalVoteCountFromDiscussId($discussId);
            } else {
                $discussNumberOfOptions = 0;
                $discussPollExpiryDate = "";
                $discussHasPollExpired = 0;
                $discussTotalVoteCount = 0;
            }

            $discussCreatedByDiscussUserId = $discuss->getCreatedByDiscussUserIdFromDiscussId($discussId);
            $discussCreatedByUserId = $discuss->getUserIdFromDiscussUserId($discussCreatedByDiscussUserId);
            if ($discuss->userExistsInDiscussUserPrime($discussId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $discussUserId = $discuss->getDiscussUserIdFromPrimeUserDetailsAndDiscussId($discussId, $userPrimeId, $userAccountId, $userSubAccountType);
                $discussUserHasFlagged = $discuss->getHasFlaggedFromDiscussUserId($discussUserId);
                $discussUserHasLiked = $discuss->getHasLikedFromDiscussUserId($discussUserId);
                $discussUserHasFav = $discuss->getHasFavFromDiscussUserId($discussUserId);
                $discussUserIsMute = $discuss->getIsMuteFromDiscussUserId($discussUserId);

                if ($discussCreatedByDiscussUserId == $discussUserId) {
                    $discussUserIsDiscussCreator = 1;
                    $discussCreatedByDiscussUserIsPrime = 1;
                    $discussCreatedByDiscussUserPrimeId = $userPrimeId;
                    $discussCreatedByDiscussUserAccountId = $userAccountId;
                    $discussCreatedByDiscussUserSubAccountType = $userSubAccountType;
                } else {
                    $discussUserIsDiscussCreator = 0;
                    $discussCreatedByDiscussUserIsPrime = $discuss->getIsPrimeFromDiscussUserId($discussUserId);
                    if ($discussCreatedByDiscussUserIsPrime > 0) {
                        $discussCreatedByDiscussUserPrimeId = $discuss->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                        $discussCreatedByDiscussUserAccountId = $discuss->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                        $discussCreatedByDiscussUserSubAccountType = $discuss->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                    } else {
                        $discussCreatedByDiscussUserPrimeId = 0;
                        $discussCreatedByDiscussUserAccountId = 0;
                        $discussCreatedByDiscussUserSubAccountType = "Guest";
                    }
                }
                if ($discussCreatedByDiscussUserIsPrime > 0) {
                    $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                    $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                    $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                    $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                } else {
                    $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                    $discussCreatedByDiscussUserAbb = "";
                    $discussCreatedByDiscussUserHasImage = 1;
                    $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
                }

                if ($discussHasPoll > 0) {
                    $discussUserHasAnsweredPoll = $discuss->getHasAnsweredPollFromDiscussUserId($discussUserId);
                    if ($discussUserHasAnsweredPoll > 0) {
                        $discussUserAnsweredPollId = $discuss->getDiscussPollIdFromDiscussUserId($discussUserId);
                    } else {
                        $discussUserAnsweredPollId = 0;
                    }
                    switch ($discussNumberOfOptions) {
                        case 0: {
                            /* Do nothing */
                            $pollOneTitle = "";
                            $pollTwoTitle = "";
                            $pollThreeTitle = "";
                            $pollFourTitle = "";
                            $pollFiveTitle = "";
                            $pollOneId = 0;
                            $pollTwoId = 0;
                            $pollThreeId = 0;
                            $pollFourId = 0;
                            $pollFiveId = 0;
                            $pollOneVoteCount = 0;
                            $pollTwoVoteCount = 0;
                            $pollThreeVoteCount = 0;
                            $pollFourVoteCount = 0;
                            $pollFiveVoteCount = 0;
                        }
                            break;

                        case 1: {
                            /* Do nothing .. Duh ! Cant have a poll with just one option */
                            $pollOneTitle = "";
                            $pollTwoTitle = "";
                            $pollThreeTitle = "";
                            $pollFourTitle = "";
                            $pollFiveTitle = "";
                            $pollOneId = 0;
                            $pollTwoId = 0;
                            $pollThreeId = 0;
                            $pollFourId = 0;
                            $pollFiveId = 0;
                            $pollOneVoteCount = 0;
                            $pollTwoVoteCount = 0;
                            $pollThreeVoteCount = 0;
                            $pollFourVoteCount = 0;
                            $pollFiveVoteCount = 0;
                        }
                            break;

                        case 2: {
                            $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                            $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                            $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                            $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                            $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                            $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                            $pollThreeTitle = "";
                            $pollFourTitle = "";
                            $pollFiveTitle = "";
                            $pollThreeId = 0;
                            $pollFourId = 0;
                            $pollFiveId = 0;
                            $pollThreeVoteCount = 0;
                            $pollFourVoteCount = 0;
                            $pollFiveVoteCount = 0;
                        }
                            break;

                        case 3: {
                            $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                            $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                            $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                            $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                            $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                            $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                            $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                            $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                            $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                            $pollFourTitle = "";
                            $pollFiveTitle = "";
                            $pollFourId = 0;
                            $pollFiveId = 0;
                            $pollFourVoteCount = 0;
                            $pollFiveVoteCount = 0;
                        }
                            break;

                        case 4: {
                            $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                            $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                            $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                            $pollFourTitle = $discuss->getTitlePollFourFromDiscussId($discussId);
                            $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                            $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                            $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                            $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);
                            $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                            $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                            $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                            $pollFourVoteCount = $discuss->getPollFourVoteCountFromDiscussId($discussId);
                            $pollFiveTitle = "";
                            $pollFiveId = 0;
                            $pollFiveVoteCount = 0;
                        }
                            break;

                        case 5: {
                            $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                            $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                            $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                            $pollFourTitle = $discuss->getTitlePollFourFromDiscussId($discussId);
                            $pollFiveTitle = $discuss->getTitlePollFiveFromDiscussId($discussId);
                            $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                            $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                            $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                            $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);
                            $pollFiveId = $discuss->getPollFiveIdFromDiscussId($discussId);
                            $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                            $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                            $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                            $pollFourVoteCount = $discuss->getPollFourVoteCountFromDiscussId($discussId);
                            $pollFiveVoteCount = $discuss->getPollFiveVoteCountFromDiscussId($discussId);
                        }
                            break;

                        default: {
                            $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                            $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                            $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                            $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                            $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                            $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                            $pollThreeTitle = "";
                            $pollFourTitle = "";
                            $pollFiveTitle = "";
                            $pollThreeId = 0;
                            $pollFourId = 0;
                            $pollFiveId = 0;
                            $pollThreeVoteCount = 0;
                            $pollFourVoteCount = 0;
                            $pollFiveVoteCount = 0;
                        }
                            break;
                    }
                } else {
                    $discussUserHasAnsweredPoll = 0;
                    $discussUserAnsweredPollId = 0;
                    $pollOneTitle = "";
                    $pollTwoTitle = "";
                    $pollThreeTitle = "";
                    $pollFourTitle = "";
                    $pollFiveTitle = "";
                    $pollOneId = 0;
                    $pollTwoId = 0;
                    $pollThreeId = 0;
                    $pollFourId = 0;
                    $pollFiveId = 0;
                    $pollOneVoteCount = 0;
                    $pollTwoVoteCount = 0;
                    $pollThreeVoteCount = 0;
                    $pollFourVoteCount = 0;
                    $pollFiveVoteCount = 0;
                }
            } else {
                $discussUserIsDiscussCreator = 0;
                $discussUserId = 0;
                $discussUserHasFlagged = 0;
                $discussUserHasLiked = 0;
                $discussUserHasFav = 0;
                $discussUserIsMute = 0;
                $discussCreatedByDiscussUserIsPrime = $discuss->getIsPrimeFromDiscussUserId($discussUserId);
                if ($discussCreatedByDiscussUserIsPrime > 0) {
                    $discussCreatedByDiscussUserPrimeId = $discuss->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                    $discussCreatedByDiscussUserAccountId = $discuss->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                    $discussCreatedByDiscussUserSubAccountType = $discuss->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                    $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                    $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                    $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                    $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                        $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                } else {
                    $discussCreatedByDiscussUserPrimeId = 0;
                    $discussCreatedByDiscussUserAccountId = 0;
                    $discussCreatedByDiscussUserSubAccountType = "Guest";
                    $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                    $discussCreatedByDiscussUserAbb = "";
                    $discussCreatedByDiscussUserHasImage = 1;
                    $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
                }

                $discussUserHasAnsweredPoll = 0;
                $discussUserAnsweredPollId = 0;
                $pollOneTitle = "";
                $pollTwoTitle = "";
                $pollThreeTitle = "";
                $pollFourTitle = "";
                $pollFiveTitle = "";
                $pollOneId = 0;
                $pollTwoId = 0;
                $pollThreeId = 0;
                $pollFourId = 0;
                $pollFiveId = 0;
                $pollOneVoteCount = 0;
                $pollTwoVoteCount = 0;
                $pollThreeVoteCount = 0;
                $pollFourVoteCount = 0;
                $pollFiveVoteCount = 0;
            }

            if ($discussHasPoll > 0) {
                if ($discussHasPollExpired > 0) {
                    $discussPollDate = getTimeAgo($discussPollExpiryDate);
                } else {
                    $discussPollDate = getInTime($discussPollExpiryDate);
                }
            } else {
                $discussPollDate = "";
            }

            $discussDateCreatedStrt = strtotime($discussDateCreated);

            array_push($responseArray, array(
                '0' => $discussId,
                '1' => $discussMessage,
                '2' => $discussHasPoll,
                '3' => $discussNumberOfOptions,
                '4' => $discussPollDate,
                '5' => $discussHasPollExpired,
                '6' => $discussHasImage,
                '7' => $discussImageLink,
                '8' => $discussAnswerRoom,
                '9' => $discussTeacherAnswerRoom,
                'a' => $discussTeacherMessagesCount,
                'b' => $discussLikeCount,
                'c' => $discussFavCount,
                'd' => $discussMessagesCount,
                'e' => $discussTotalVoteCount,
                'f' => getTimeAgo($discussDateCreated),
                'g' => $discussUserHasFlagged,
                'h' => $discussUserHasLiked,
                'i' => $discussUserHasFav,
                'j' => $discussUserIsMute,
                'k' => $discussUserIsDiscussCreator,
                'l' => $discussCreatedByUserId,
                'm' => $discussCreatedByDiscussUserIsPrime,
                'n' => $discussCreatedByDiscussUserPrimeId,
                'o' => $discussCreatedByDiscussUserAccountId,
                'p' => $discussCreatedByDiscussUserSubAccountType,
                'q' => $discussCreatedByDiscussUserName,
                'r' => $discussCreatedByDiscussUserAbb,
                's' => $discussCreatedByDiscussUserHasImage,
                't' => $discussCreatedByDiscussUserImageLink,
                'u' => $discussUserHasAnsweredPoll,
                'v' => $pollOneTitle,
                'w' => $pollTwoTitle,
                'x' => $pollThreeTitle,
                'y' => $pollFourTitle,
                'z' => $pollFiveTitle,
                'A' => $pollOneId,
                'B' => $pollTwoId,
                'C' => $pollThreeId,
                'D' => $pollFourId,
                'E' => $pollFiveId,
                'F' => $discussUserAnsweredPollId,
                'G' => $pollOneVoteCount,
                'H' => $pollTwoVoteCount,
                'I' => $pollThreeVoteCount,
                'J' => $pollFourVoteCount,
                'K' => $pollFiveVoteCount,
                'L' => $discussType,
                'M' => $isFlagged,
                'N' => $discussHasMessage,
                'O' => $discussIsReviewed,
                'P' => $flagCount,
                'Q' => $discussSubtitle,
                'R' => $discussDateCreatedStrt
            ));
        }
        return $responseArray;
    }

    private function getNonPrimeDiscussDetailsFromDiscussId($discussId, $responseArray, $discussType,
                                                    $discussTeacherAnswerRoom, $discussTeacherMessagesCount,
                                                    $discussDateCreated, $userId, $discussSubtitle)
    {
        $user = new user();
        $discuss = new discuss();

        $discussHasMessage = $discuss->getHasMessageFromDiscussId($discussId);
        $discussMessage = $discuss->getMessageFromDiscussId($discussId);
        $discussHasImage = $discuss->getHasImageFromDiscussId($discussId);
        $discussImageLink = $discuss->getImageLinkFromDiscussId($discussId);
        $discussAnswerRoom = $discuss->getAnswerRoomFromDiscussId($discussId);
        $discussLikeCount = $discuss->getLikeCountFromDiscussId($discussId);
        $discussFavCount = $discuss->getFavCountFromDiscussId($discussId);
        $discussMessagesCount = $discuss->getMessagesCountFromDiscussId($discussId);

        $isFlagged = $discuss->getIsFlaggedFromDiscussId($discussId);
        if ($isFlagged > 0) {
            $discussIsReviewed = $discuss->getFlagReviewedFromDiscussId($discussId);
            $flagCount = $discuss->getFlagCountFromDiscussId($discussId);
        } else {
            $discussIsReviewed = 0;
            $flagCount = 0;
        }

        $discussHasPoll = $discuss->getHasPollFromDiscussId($discussId);
        if ($discussHasPoll > 0) {
            $discussNumberOfOptions = $discuss->getNumberOfOptionsFromDiscussId($discussId);
            $discussPollExpiryDate = $discuss->getPollExpiryDateFromDiscussId($discussId);
            $discussHasPollExpired = $discuss->getHasPollExpiredFromDiscussId($discussId);
            $discussTotalVoteCount = $discuss->getTotalVoteCountFromDiscussId($discussId);
        } else {
            $discussNumberOfOptions = 0;
            $discussPollExpiryDate = "";
            $discussHasPollExpired = 0;
            $discussTotalVoteCount = 0;
        }

        $discussCreatedByDiscussUserId = $discuss->getCreatedByDiscussUserIdFromDiscussId($discussId);
        $discussCreatedByUserId = $discuss->getUserIdFromDiscussUserId($discussCreatedByDiscussUserId);
        if ($discuss->userExistsInDiscussUserNonPrime($discussId, 0, $userId)) {
            $discussUserId = $discuss->getDiscussUserIdFromUserIdDiscussId($discussId, 0, $userId);
            $discussUserHasFlagged = $discuss->getHasFlaggedFromDiscussUserId($discussUserId);
            $discussUserHasLiked = $discuss->getHasLikedFromDiscussUserId($discussUserId);
            $discussUserHasFav = $discuss->getHasFavFromDiscussUserId($discussUserId);
            $discussUserIsMute = $discuss->getIsMuteFromDiscussUserId($discussUserId);
            if ($discussCreatedByDiscussUserId == $discussUserId) {
                $discussUserIsDiscussCreator = 1;
            } else {
                $discussUserIsDiscussCreator = 0;
            }

            $discussCreatedByDiscussUserIsPrime = $discuss->getIsPrimeFromDiscussUserId($discussUserId);
            if ($discussCreatedByDiscussUserIsPrime > 0) {
                $discussCreatedByDiscussUserPrimeId = $discuss->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserAccountId = $discuss->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserSubAccountType = $discuss->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
            } else {
                $discussCreatedByDiscussUserPrimeId = 0;
                $discussCreatedByDiscussUserAccountId = 0;
                $discussCreatedByDiscussUserSubAccountType = "Guest";
            }

            if ($discussCreatedByDiscussUserIsPrime > 0) {
                $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
            } else {
                $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                $discussCreatedByDiscussUserAbb = "";
                $discussCreatedByDiscussUserHasImage = 1;
                $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
            }

            if ($discussHasPoll > 0) {
                $discussUserHasAnsweredPoll = $discuss->getHasAnsweredPollFromDiscussUserId($discussUserId);
                if ($discussUserHasAnsweredPoll > 0) {
                    $discussUserAnsweredPollId = $discuss->getDiscussPollIdFromDiscussUserId($discussUserId);
                } else {
                    $discussUserAnsweredPollId = 0;
                }
                switch ($discussNumberOfOptions) {
                    case 0: {
                        /* Do nothing */
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 1: {
                        /* Do nothing .. Duh ! Cant have a poll with just one option */
                        $pollOneTitle = "";
                        $pollTwoTitle = "";
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollOneId = 0;
                        $pollTwoId = 0;
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollOneVoteCount = 0;
                        $pollTwoVoteCount = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 2: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 3: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 4: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                        $pollFourTitle = $discuss->getTitlePollFourFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                        $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourVoteCount = $discuss->getPollFourVoteCountFromDiscussId($discussId);
                        $pollFiveTitle = "";
                        $pollFiveId = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;

                    case 5: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollThreeTitle = $discuss->getTitlePollThreeFromDiscussId($discussId);
                        $pollFourTitle = $discuss->getTitlePollFourFromDiscussId($discussId);
                        $pollFiveTitle = $discuss->getTitlePollFiveFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollThreeId = $discuss->getPollThreeIdFromDiscussId($discussId);
                        $pollFourId = $discuss->getPollFourIdFromDiscussId($discussId);
                        $pollFiveId = $discuss->getPollFiveIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeVoteCount = $discuss->getPollThreeVoteCountFromDiscussId($discussId);
                        $pollFourVoteCount = $discuss->getPollFourVoteCountFromDiscussId($discussId);
                        $pollFiveVoteCount = $discuss->getPollFiveVoteCountFromDiscussId($discussId);
                    }
                        break;

                    default: {
                        $pollOneTitle = $discuss->getTitlePollOneFromDiscussId($discussId);
                        $pollTwoTitle = $discuss->getTitlePollTwoFromDiscussId($discussId);
                        $pollOneId = $discuss->getPollOneIdFromDiscussId($discussId);
                        $pollTwoId = $discuss->getPollTwoIdFromDiscussId($discussId);
                        $pollOneVoteCount = $discuss->getPollOneVoteCountFromDiscussId($discussId);
                        $pollTwoVoteCount = $discuss->getPollTwoVoteCountFromDiscussId($discussId);
                        $pollThreeTitle = "";
                        $pollFourTitle = "";
                        $pollFiveTitle = "";
                        $pollThreeId = 0;
                        $pollFourId = 0;
                        $pollFiveId = 0;
                        $pollThreeVoteCount = 0;
                        $pollFourVoteCount = 0;
                        $pollFiveVoteCount = 0;
                    }
                        break;
                }
            } else {
                $discussUserHasAnsweredPoll = 0;
                $discussUserAnsweredPollId = 0;
                $pollOneTitle = "";
                $pollTwoTitle = "";
                $pollThreeTitle = "";
                $pollFourTitle = "";
                $pollFiveTitle = "";
                $pollOneId = 0;
                $pollTwoId = 0;
                $pollThreeId = 0;
                $pollFourId = 0;
                $pollFiveId = 0;
                $pollOneVoteCount = 0;
                $pollTwoVoteCount = 0;
                $pollThreeVoteCount = 0;
                $pollFourVoteCount = 0;
                $pollFiveVoteCount = 0;
            }
        } else {
            $discussUserIsDiscussCreator = 0;
            $discussUserId = 0;
            $discussUserHasFlagged = 0;
            $discussUserHasLiked = 0;
            $discussUserHasFav = 0;
            $discussUserIsMute = 0;
            $discussCreatedByDiscussUserIsPrime = $discuss->getIsPrimeFromDiscussUserId($discussUserId);
            if ($discussCreatedByDiscussUserIsPrime > 0) {
                $discussCreatedByDiscussUserPrimeId = $discuss->getUserPrimeIdFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserAccountId = $discuss->getUserAccountIdFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserSubAccountType = $discuss->getUserSubAccountTypeFromDiscussUserId($discussCreatedByDiscussUserId);
                $discussCreatedByDiscussUserName = $user->getOfficialUserName($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserAbb = $user->getOfficialUserAbb($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserHasImage = $user->getOfficialUserHasPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
                $discussCreatedByDiscussUserImageLink = $user->getOfficialUserPic($discussCreatedByDiscussUserPrimeId,
                    $discussCreatedByDiscussUserAccountId, $discussCreatedByDiscussUserSubAccountType);
            } else {
                $discussCreatedByDiscussUserPrimeId = 0;
                $discussCreatedByDiscussUserAccountId = 0;
                $discussCreatedByDiscussUserSubAccountType = "Guest";
                $discussCreatedByDiscussUserName = $user->getUserNameFromUserId($discussCreatedByUserId);
                $discussCreatedByDiscussUserAbb = "";
                $discussCreatedByDiscussUserHasImage = 1;
                $discussCreatedByDiscussUserImageLink = $user->getGoogleProfilePicFromUserId($discussCreatedByUserId);
            }

            $discussUserHasAnsweredPoll = 0;
            $discussUserAnsweredPollId = 0;
            $pollOneTitle = "";
            $pollTwoTitle = "";
            $pollThreeTitle = "";
            $pollFourTitle = "";
            $pollFiveTitle = "";
            $pollOneId = 0;
            $pollTwoId = 0;
            $pollThreeId = 0;
            $pollFourId = 0;
            $pollFiveId = 0;
            $pollOneVoteCount = 0;
            $pollTwoVoteCount = 0;
            $pollThreeVoteCount = 0;
            $pollFourVoteCount = 0;
            $pollFiveVoteCount = 0;
        }

        if ($discussHasPoll > 0) {
            if ($discussHasPollExpired > 0) {
                $discussPollDate = getTimeAgo($discussPollExpiryDate);
            } else {
                $discussPollDate = getInTime($discussPollExpiryDate);
            }
        } else {
            $discussPollDate = "";
        }

        $discussDateCreatedStrt = strtotime($discussDateCreated);

        array_push($responseArray, array(
            '0' => $discussId,
            '1' => $discussMessage,
            '2' => $discussHasPoll,
            '3' => $discussNumberOfOptions,
            '4' => $discussPollDate,
            '5' => $discussHasPollExpired,
            '6' => $discussHasImage,
            '7' => $discussImageLink,
            '8' => $discussAnswerRoom,
            '9' => $discussTeacherAnswerRoom,
            'a' => $discussTeacherMessagesCount,
            'b' => $discussLikeCount,
            'c' => $discussFavCount,
            'd' => $discussMessagesCount,
            'e' => $discussTotalVoteCount,
            'f' => getTimeAgo($discussDateCreated),
            'g' => $discussUserHasFlagged,
            'h' => $discussUserHasLiked,
            'i' => $discussUserHasFav,
            'j' => $discussUserIsMute,
            'k' => $discussUserIsDiscussCreator,
            'l' => $discussCreatedByUserId,
            'm' => $discussCreatedByDiscussUserIsPrime,
            'n' => $discussCreatedByDiscussUserPrimeId,
            'o' => $discussCreatedByDiscussUserAccountId,
            'p' => $discussCreatedByDiscussUserSubAccountType,
            'q' => $discussCreatedByDiscussUserName,
            'r' => $discussCreatedByDiscussUserAbb,
            's' => $discussCreatedByDiscussUserHasImage,
            't' => $discussCreatedByDiscussUserImageLink,
            'u' => $discussUserHasAnsweredPoll,
            'v' => $pollOneTitle,
            'w' => $pollTwoTitle,
            'x' => $pollThreeTitle,
            'y' => $pollFourTitle,
            'z' => $pollFiveTitle,
            'A' => $pollOneId,
            'B' => $pollTwoId,
            'C' => $pollThreeId,
            'D' => $pollFourId,
            'E' => $pollFiveId,
            'F' => $discussUserAnsweredPollId,
            'G' => $pollOneVoteCount,
            'H' => $pollTwoVoteCount,
            'I' => $pollThreeVoteCount,
            'J' => $pollFourVoteCount,
            'K' => $pollFiveVoteCount,
            'L' => $discussType,
            'M' => $isFlagged,
            'N' => $discussHasMessage,
            'O' => $discussIsReviewed,
            'P' => $flagCount,
            'Q' => $discussSubtitle,
            'R' => $discussDateCreatedStrt
        ));
        return $responseArray;
    }
}

