<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class conversations
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'contacts.php';
        require_once 'notifications.php';
        require_once 'school.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createConversation($title, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO conversation_games (title, is_closed, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isClosed = 0;
            $stmt->bind_param("siiisss", $title, $isClosed, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $conversationGamesId = mysqli_insert_id($this->con);
                $stmt->close();

                $conversations = new conversations();
                $conversations->addInitialUserToConversation($conversationGamesId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                return $conversationGamesId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function closeConversation($conversationGameId,$userPrimeId,
                                      $userAccountId, $userSubAccountType)
    {
        try {
            $conversations = new conversations();
            $isClosed = $conversations->getIsClosedFromConversationGameId($conversationGameId);
            if ($isClosed > 0) {
                return true;
            } else {
                $stmt = $this->con->prepare("UPDATE conversation_games SET is_closed = ?, date_modified = ? 
                WHERE conversation_games.conversation_game_id = ?;");
                $dateModified = getServerTimeComplete();
                $isClosed = 1;
                $stmt->bind_param("isi", $isClosed, $dateModified, $conversationGameId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $conversations->notifyGameIsClosed($conversationGameId,$userPrimeId,
                        $userAccountId, $userSubAccountType);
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

    private function getIsClosedFromConversationGameId($conversationGameId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM conversation_games WHERE conversation_game_id = ?;");
            $stmt->bind_param("i", $conversationGameId);
            if ($stmt->execute()) {
                $stmt->bind_result($isClosed);
                $stmt->fetch();
                $stmt->close();
                return $isClosed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createConversationQuestion($wordType, $word, $hasImage, $imageLink)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO conversation_questions (type, word, has_image,
            image_link, is_deleted, used_count,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $usedCount = 0;
            $stmt->bind_param("ssisiiss", $wordType, $word, $hasImage, $imageLink, $isDeleted,
                $usedCount, $dateCreated, $dateCreated);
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

    public function updateConversationQuestion($conversationQuestionId, $wordType, $word,
                                               $hasImage, $imageLink, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE conversation_questions SET type = ?, word = ?, has_image = ?, 
            image_link = ?, is_deleted = ?,date_modified = ? WHERE conversation_questions.conversation_question_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssisisi", $wordType, $word, $hasImage, $imageLink, $isDeleted,
                $dateModified, $conversationQuestionId);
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

    public function listOfAllQuestions()
    {
        try {

            $responseListOfWordTypesHeaders = array();
            $queryListOfWordTypes = "SELECT DISTINCT type FROM conversation_questions ORDER BY type ASC;";
            $resultListOfWordTypes = mysqli_query($this->con, $queryListOfWordTypes);
            while ($row = mysqli_fetch_array($resultListOfWordTypes)) {
                $wordType = $row['type'];
                array_push($responseListOfWordTypesHeaders, array(
                    '1' => $wordType
                ));
            }

            $isDeleted = 0;
            $responseListOfConversationQuestions = array();

            $queryListOfConversationQuestions = "SELECT conversation_question_id, has_image, image_link,
            word, type, used_count, date_created FROM conversation_questions 
            where is_deleted = $isDeleted ORDER BY used_count DESC;";
            $resultListOfConversationQuestions = mysqli_query($this->con, $queryListOfConversationQuestions);
            while ($row = mysqli_fetch_array($resultListOfConversationQuestions)) {
                $conversationQuestionId = $row['conversation_question_id'];
                $hasImage = $row['has_image'];
                $imageLink = $row['image_link'];
                $word = $row['word'];
                $type = $row['type'];
                $usedCount = $row['used_count'];
                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfConversationQuestions, array(
                    '1' => $conversationQuestionId,
                    '2' => $hasImage,
                    '3' => $imageLink,
                    '4' => $word,
                    '5' => $type,
                    '6' => $usedCount,
                    '7' => $dateCreated,
                    '8' => 0
                ));
            }

            if (isset($responseListOfConversationQuestions) ||
                isset($responseListOfWordTypesHeaders)
            ) {
                $json = array('1' => $responseListOfConversationQuestions,
                    '2' => $responseListOfWordTypesHeaders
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

    public function listOfLeaderboard($conversationGameId)
    {
        try {
            $users = new user();
            $responseConversationLeaderboard = array();

            $queryConversationLeaderboard = "SELECT conversation_player_id, points, user_prime_id, 
            user_account_id, user_sub_account_type, is_creator FROM conversation_players 
            where conversation_game_id = $conversationGameId order by points desc;";
            $resultConversationLeaderboard = mysqli_query($this->con, $queryConversationLeaderboard);
            while ($row = mysqli_fetch_array($resultConversationLeaderboard)) {
                $conversationPlayerId = $row['conversation_player_id'];
                $points = $row['points'];
                $userPrimeId = $row['user_prime_id'];
                $userAccountId = $row['user_account_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $isCreator = $row['is_creator'];

                $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $userHasProfilePic = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userProfilePic = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);

                array_push($responseConversationLeaderboard, array(
                    '1' => $conversationPlayerId,
                    '2' => $points,
                    '3' => $userName,
                    '4' => $userHasProfilePic,
                    '5' => $userProfilePic,
                    '6' => $userAbb,
                    '7' => $userPrimeId,
                    '8' => $userAccountId,
                    '9' => $userSubAccountType,
                    'a' => $isCreator
                ));
            }

            if (isset($responseConversationLeaderboard)) {
                return $responseConversationLeaderboard;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addPointsFromConversationPlayerId($conversationPlayerId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE conversation_players SET points = (points + 1) 
            WHERE conversation_players.conversation_player_id = ?;");
            $stmt->bind_param("i",  $conversationPlayerId);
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

    public function addUsedCountFromConversationQuestionId($conversationQuestionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE conversation_questions SET used_count = (used_count + 1), 
            date_modified = ? WHERE conversation_questions.conversation_question_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $conversationQuestionId);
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

    private function addInitialUserToConversation($conversationGameId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO conversation_players (conversation_game_id, user_prime_id, 
            user_account_id, user_sub_account_type, points, is_creator, date_created, is_deleted) VALUES (?,?,?,?,?,?,?,?);");
            $points = 0;
            $isCreator = 1;
            $isDeleted = 0;
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiisiisi", $conversationGameId, $userPrimeId,
                $userAccountId, $userSubAccountType, $points,
                $isCreator, $dateCreated, $isDeleted);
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

    public function addConversationUser($conversationGameId, $contactId, $userPrimeId,
                                        $userAccountId, $userSubAccountType)
    {
        try {
            $contacts = new contacts();
            $user = new user();
            $conversations = new conversations();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $contactUserPrimeId = $contacts->getMirrorUserPrimeIdFromUserPrimeId($contactId, $userPrimeId);
            $contactUserAccountId = $contacts->getMirrorUserAccountIdFromUserAccountId($contactId, $userAccountId, $userAccountType);
            $contactUserAccountType = $contacts->getMirrorUserAccountTypeFromUserAccountType($contactId, $userAccountId, $userAccountType);
            $contactUserSubAccountType = $user->getUserSubAccountTypeFromUserAccountTypeAndUserAccountId($contactUserAccountType, $contactUserAccountId);

            $conversationGameTitle = $conversations->getTitleFromConversationGameId($conversationGameId);

            if($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId,$contactUserPrimeId,$contactUserAccountId,
                $contactUserSubAccountType)){
                /*Do nothing*/
                return false;
            }else{
                $stmt = $this->con->prepare("INSERT INTO conversation_players (conversation_game_id, user_prime_id, user_account_id, 
                user_sub_account_type, points, is_creator, date_created,is_deleted) VALUES (?,?,?,?,?,?,?,?);");
                $points = 0;
                $isCreator = 0;
                $isDeleted = 0;
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("iiisiisi", $conversationGameId, $contactUserPrimeId, $contactUserAccountId,
                    $contactUserSubAccountType, $points, $isCreator, $dateCreated, $isDeleted);
                // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $conversationPlayerId = mysqli_insert_id($this->con);
                    $stmt->close();

                    $queryListOfConversationPlayers = "select conversation_player_id from conversation_players 
                    where conversation_game_id = $conversationGameId;";
                    $resultListOfConversationPlayers = mysqli_query($this->con, $queryListOfConversationPlayers);
                    while ($row = mysqli_fetch_array($resultListOfConversationPlayers)) {
                        $opponentConversationPlayerId = $row['conversation_player_id'];
                        if($conversationPlayerId == $opponentConversationPlayerId){
                            /*Do nothing*/
                        }else{
                            $conversations->generateWordList($conversationPlayerId,$opponentConversationPlayerId);
                        }
                    }

                    $conversations->notifyUserAdditionToNewConversationGame($conversationGameTitle,$userPrimeId,
                        $userAccountId, $userSubAccountType,$contactUserPrimeId,
                        $contactUserAccountId,$contactUserSubAccountType);

                    $conversations->notifyAllUsersOfAdditionToNewConversationGame($conversationGameId,$conversationGameTitle,$conversationPlayerId,
                        $contactUserPrimeId, $contactUserAccountId,$contactUserSubAccountType,
                        $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function removeConversationUser($conversationPeopleId)
    {
        try {
            $conversations = new conversations();

            $isDeleted = 1;
            if($conversations->setIsDeletedFromConversationPeopleId($isDeleted,$conversationPeopleId)){
                return true;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function generateWordList($conversationPlayerId, $opponentConversationPlayerId)
    {
        try {
            $conversations = new conversations();

            $queryListOfWordTypes = "SELECT DISTINCT type FROM conversation_questions ORDER BY RAND() LIMIT 10;";
            $resultListOfWordTypes = mysqli_query($this->con, $queryListOfWordTypes);
            while ($row = mysqli_fetch_array($resultListOfWordTypes)) {
                $wordType = $row['type'];
                $iterator = 0;
                $queryListOfConversationWords = "select conversation_question_id from conversation_questions 
                where type = '$wordType' order by used_count asc limit 2;";
                $resultListOfConversationWords = mysqli_query($this->con, $queryListOfConversationWords);
                while ($row = mysqli_fetch_array($resultListOfConversationWords)) {
                    $conversationQuestionId = $row['conversation_question_id'];
                    if($iterator == 0){
                        $conversations->addQuestionToGame($conversationQuestionId,$conversationPlayerId,
                            $opponentConversationPlayerId);
                    }else{
                        $conversations->addQuestionToGame($conversationQuestionId,$opponentConversationPlayerId,
                            $conversationPlayerId);
                    }
                    $iterator++;
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function addQuestionToGame($conversationQuestionId, $conversationPlayerId,
                                       $opponentConversationPlayerId)
    {
        try {
            $conversations = new conversations();

            $stmt = $this->con->prepare("insert into conversation_words (conversation_question_id, conversation_player_id, 
            conversation_opponent_player_id,is_answered,is_pending) VALUES (?,?,?,?,?);");
            $isAnswered = 0;
            $isPending = 0;
            $stmt->bind_param("iiiii", $conversationQuestionId, $conversationPlayerId, $opponentConversationPlayerId, $isAnswered,
                $isPending); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if($stmt->execute()){
                $stmt->close();
                $conversations->addUsedCountFromConversationQuestionId($conversationQuestionId);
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

    public function checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $contactUserPrimeId,
                                                                                 $contactUserAccountId, $contactUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT conversation_player_id FROM conversation_players 
            WHERE conversation_game_id = ? AND user_prime_id = ? AND user_account_id = ? AND user_sub_account_type = ?
            AND is_deleted = ?;");
            $stmt->bind_param("iiisi", $conversationGameId, $contactUserPrimeId,
                $contactUserAccountId, $contactUserSubAccountType,$isDeleted);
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

    public function wordCaught($conversationWordId,$userPrimeId,
                               $userAccountId, $userSubAccountType)
    {
        try {
            $conversations = new conversations();

            $isPending = $conversations->getIsPendingFromConversationWordId($conversationWordId);
            $isAnswered = $conversations->getIsAnsweredFromConversationWordId($conversationWordId);
            $conversationPlayerId = $conversations->getConversationPlayerIdFromConversationWordId($conversationWordId);
            $conversationGameId = $conversations->getConversationGameIdFromConversationPlayerId($conversationPlayerId);
            $isClosed = $conversations->getIsClosedFromConversationGameId($conversationGameId);

            if($isClosed > 0){
                return false;
            }else if ($isPending > 0){
                return false;
            }else if ($isAnswered > 0){
                return false;
            }else{
                $isPending = 1;
                if($conversations->setIsPendingFromConversationWordId($isPending,$conversationWordId)){
                    $conversations->notifyPlayerOfWordCaught($conversationWordId,$conversationPlayerId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    return true;
                }else{
                    return false;
                }
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsPendingFromConversationWordId($conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_pending FROM conversation_words WHERE conversation_word_id = ?;");
            $stmt->bind_param("i", $conversationWordId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPending);
                $stmt->fetch();
                $stmt->close();
                return $isPending;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getConversationPlayerIdFromConversationWordId($conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("SELECT conversation_player_id FROM conversation_words WHERE conversation_word_id = ?;");
            $stmt->bind_param("i", $conversationWordId);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationPlayerId);
                $stmt->fetch();
                $stmt->close();
                return $conversationPlayerId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getConversationGameIdFromConversationPlayerId($conversationPlayerId)
    {
        try {
            $stmt = $this->con->prepare("SELECT conversation_game_id FROM conversation_players WHERE conversation_player_id = ?;");
            $stmt->bind_param("i", $conversationPlayerId);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationGameId);
                $stmt->fetch();
                $stmt->close();
                return $conversationGameId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsAnsweredFromConversationWordId($isAnswered, $conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE conversation_words SET is_answered = ? 
            WHERE conversation_word_id = ?;");
            $stmt->bind_param("ii", $isAnswered, $conversationWordId);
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

    private function setIsPendingFromConversationWordId($isPending, $conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE conversation_words SET is_pending = ? 
            WHERE conversation_word_id = ?;");
            $stmt->bind_param("ii", $isPending, $conversationWordId);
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

    private function getIsAnsweredFromConversationWordId($conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_answered FROM conversation_words WHERE conversation_word_id = ?;");
            $stmt->bind_param("i", $conversationWordId);
            if ($stmt->execute()) {
                $stmt->bind_result($isAnswered);
                $stmt->fetch();
                $stmt->close();
                return $isAnswered;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function wordCaughtApproved($conversationWordId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $conversations = new conversations();

            $isPending = $conversations->getIsPendingFromConversationWordId($conversationWordId);
            $isAnswered = $conversations->getIsAnsweredFromConversationWordId($conversationWordId);
            $conversationOpponentId = $conversations->getConversationOpponentIdFromConversationWordId($conversationWordId);

            if($isPending > 0){
                if($isAnswered > 0){
                    return false;
                }else{
                    $isPending = 0;
                    $isAnswered = 1;
                    if($conversations->setIsAnsweredFromConversationWordId($isAnswered,$conversationWordId)){
                        $conversations->setIsPendingFromConversationWordId($isPending,$conversationWordId);
                        $conversations->addPointsFromConversationPlayerId($conversationOpponentId);
                        $conversations->notifyOpponentOfWordApproved($conversationWordId,$conversationOpponentId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    }else{
                        return false;
                    }
                }
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function wordCaughtRejected($conversationWordId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $conversations = new conversations();

            $isPending = $conversations->getIsPendingFromConversationWordId($conversationWordId);
            $isAnswered = $conversations->getIsAnsweredFromConversationWordId($conversationWordId);
            $conversationOpponentId = $conversations->getConversationOpponentIdFromConversationWordId($conversationWordId);

            if($isPending > 0){
                if($isAnswered > 0){
                    return false;
                }else{
                    $isPending = 0;
                    $isAnswered = 0;
                    if($conversations->setIsAnsweredFromConversationWordId($isAnswered,$conversationWordId)){
                        $conversations->setIsPendingFromConversationWordId($isPending,$conversationWordId);
                        $conversations->notifyOpponentOfWordRejected($conversationWordId,$conversationOpponentId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    }else{
                        return false;
                    }
                }
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getConversationOpponentIdFromConversationWordId($conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("SELECT conversation_opponent_player_id FROM conversation_words WHERE conversation_word_id = ?;");
            $stmt->bind_param("i", $conversationWordId);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationOpponentPlayerId);
                $stmt->fetch();
                $stmt->close();
                return $conversationOpponentPlayerId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedConversationPlayerIdFromConversationGameFromUserDetails($conversationGameId, $contactUserPrimeId,
                                                                                         $contactUserAccountId, $contactUserSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT conversation_player_id FROM conversation_players 
            WHERE conversation_game_id = ? AND user_prime_id = ? AND user_account_id = ? AND user_sub_account_type = ?
            AND is_deleted = ?;");
            $stmt->bind_param("iiisi", $conversationGameId, $contactUserPrimeId,
                $contactUserAccountId, $contactUserSubAccountType, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationPlayerId);
                $stmt->fetch();
                $stmt->close();
                return $conversationPlayerId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfOtherPlayers($conversationGameId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $users = new user();
            $conversations = new conversations();
            $responseConversationPlayers = array();
            if($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                $userAccountId, $userSubAccountType)){
                $conversationPlayerId = $conversations->getNonDeletedConversationPlayerIdFromConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $isDeleted = 0;
                $queryConversationPlayers = "SELECT conversation_player_id, user_prime_id, 
                user_account_id, user_sub_account_type FROM conversation_players 
                where conversation_game_id = $conversationGameId and is_deleted = $isDeleted order by conversation_player_id asc;";
                $resultConversationPlayers = mysqli_query($this->con, $queryConversationPlayers);
                while ($row = mysqli_fetch_array($resultConversationPlayers)) {
                    $currentConversationPlayerId = $row['conversation_player_id'];
                    if($conversationPlayerId == $currentConversationPlayerId){
                        /*Do nothing*/
                    }else{
                        $currentUserPrimeId = $row['user_prime_id'];
                        $currentUserAccountId = $row['user_account_id'];
                        $currentUserSubAccountType = $row['user_sub_account_type'];

                        $currentUserName = $users->getOfficialUserName($currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);

                        array_push($responseConversationPlayers, array(
                            '1' => $currentConversationPlayerId,
                            '2' => $currentUserName
                        ));
                    }
                }

                if (isset($responseConversationPlayers)) {
                    return $responseConversationPlayers;
                } else {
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

    public function listOfMyGameQuestions($conversationGameId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /*Current player is opponent*/

            $users = new user();
            $conversations = new conversations();

            $responseListOfConversationQuestions = array();
            if($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                $userAccountId, $userSubAccountType)) {
                $conversationOpponentPlayerId = $conversations->getNonDeletedConversationPlayerIdFromConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
                $isClosed = $conversations->getIsClosedFromConversationGameId($conversationGameId);
                $queryConversationPlayers = "SELECT conversation_word_id,conversation_player_id, is_answered, is_pending, 
                    conversation_question_id FROM conversation_words where conversation_opponent_player_id = $conversationOpponentPlayerId 
                    order by conversation_player_id asc;";
                $resultConversationPlayers = mysqli_query($this->con, $queryConversationPlayers);
                while ($row = mysqli_fetch_array($resultConversationPlayers)) {
                    $isAnswered = $row['is_answered'];
                    $isPending = $row['is_pending'];
                    if($isAnswered == 0 && $isPending == 0){
                        /*Do nothing*/
                    }else{
                        $conversationWordId = $row['conversation_word_id'];
                        $currentConversationPlayerId = $row['conversation_player_id'];
                        $conversationQuestionId = $row['conversation_question_id'];

                        $hasImage = $conversations->getHasImageFromConversationQuestionId($conversationQuestionId);
                        if($hasImage > 0){
                            $imageLink = $conversations->getImageLinkFromConversationQuestionId($conversationQuestionId);
                        }else{
                            $imageLink = "";
                        }

                        $word = $conversations->getWordFromConversationQuestionId($conversationQuestionId);

                        $currentPlayerUserPrimeId = $conversations->getUserPrimeIdFromConversationPlayerId($currentConversationPlayerId);
                        $currentPlayerUserAccountId = $conversations->getUserAccountIdFromConversationPlayerId($currentConversationPlayerId);
                        $currentPlayerUserSubAccountType = $conversations->getUserSubAccountTypeFromConversationPlayerId($currentConversationPlayerId);

                        $userName = $users->getOfficialUserName($currentPlayerUserPrimeId, $currentPlayerUserAccountId, $currentPlayerUserSubAccountType);
                        $userAbb = $users->getOfficialUserAbb($currentPlayerUserPrimeId, $currentPlayerUserAccountId, $currentPlayerUserSubAccountType);
                        $userHasProfilePic = $users->getOfficialUserHasPic($currentPlayerUserPrimeId, $currentPlayerUserAccountId, $currentPlayerUserSubAccountType);
                        if($hasImage > 0){
                            $userProfilePic = $users->getOfficialUserPic($currentPlayerUserPrimeId, $currentPlayerUserAccountId, $currentPlayerUserSubAccountType);
                        }else{
                            $userProfilePic = "";
                        }

                        array_push($responseListOfConversationQuestions, array(
                            '1' => $conversationWordId,
                            '2' => $isClosed,
                            '3' => $isAnswered,
                            '4' => $isPending,
                            '5' => $hasImage,
                            '6' => $imageLink,
                            '7' => $word,
                            '8' => $userName,
                            '9' => $userHasProfilePic,
                            'a' => $userProfilePic,
                            'b' => $userAbb,
                            'c' => $currentPlayerUserPrimeId,
                            'd' => $currentPlayerUserAccountId,
                            'e' => $currentPlayerUserSubAccountType
                        ));
                    }
                }

                if(isset($responseListOfConversationQuestions)){
                    return $responseListOfConversationQuestions;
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

    private function getHasImageFromConversationQuestionId($conversationQuestionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_image FROM conversation_questions WHERE conversation_question_id = ?;");
            $stmt->bind_param("i", $conversationQuestionId);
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

    private function getImageLinkFromConversationQuestionId($conversationQuestionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM conversation_questions WHERE conversation_question_id = ?;");
            $stmt->bind_param("i", $conversationQuestionId);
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

    private function getWordFromConversationQuestionId($conversationQuestionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT word FROM conversation_questions WHERE conversation_question_id = ?;");
            $stmt->bind_param("i", $conversationQuestionId);
            if ($stmt->execute()) {
                $stmt->bind_result($word);
                $stmt->fetch();
                $stmt->close();
                return $word;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromConversationPlayerId($currentConversationPlayerId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM conversation_players WHERE conversation_player_id = ?;");
            $stmt->bind_param("i", $currentConversationPlayerId);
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

    private function getUserAccountIdFromConversationPlayerId($currentConversationPlayerId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM conversation_players WHERE conversation_player_id = ?;");
            $stmt->bind_param("i", $currentConversationPlayerId);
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

    private function getUserSubAccountTypeFromConversationPlayerId($currentConversationPlayerId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM conversation_players WHERE conversation_player_id = ?;");
            $stmt->bind_param("i", $currentConversationPlayerId);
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

    private function getTitleFromConversationGameId($conversationGameId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM conversation_games WHERE conversation_game_id = ?;");
            $stmt->bind_param("i", $conversationGameId);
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

    public function listOfPlayerGameQuestions($conversationOpponentPlayerId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $conversations = new conversations();
            $responseListOfConversationQuestions = array();

            $conversationGameId = $conversations->getConversationGameIdFromConversationPlayerId($conversationOpponentPlayerId);

            if($conversations->checkIfUserExistsNonDeletedInConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                $userAccountId, $userSubAccountType)) {

                $conversationPlayerId = $conversations->getNonDeletedConversationPlayerIdFromConversationGameFromUserDetails($conversationGameId, $userPrimeId,
                    $userAccountId, $userSubAccountType);

                $queryConversationPlayers = "SELECT conversation_word_id, is_answered, is_pending, 
                    conversation_question_id FROM conversation_words where conversation_opponent_player_id = $conversationOpponentPlayerId 
                    and conversation_player_id = $conversationPlayerId order by conversation_word_id asc;";
                $resultConversationPlayers = mysqli_query($this->con, $queryConversationPlayers);
                while ($row = mysqli_fetch_array($resultConversationPlayers)) {
                    $isAnswered = $row['is_answered'];
                    $isPending = $row['is_pending'];
                    $conversationWordId = $row['conversation_word_id'];
                    $conversationQuestionId = $row['conversation_question_id'];

                    $hasImage = $conversations->getHasImageFromConversationQuestionId($conversationQuestionId);
                    if($hasImage > 0){
                        $imageLink = $conversations->getImageLinkFromConversationQuestionId($conversationQuestionId);
                    }else{
                        $imageLink = "";
                    }

                    $word = $conversations->getWordFromConversationQuestionId($conversationQuestionId);

                    array_push($responseListOfConversationQuestions, array(
                        '1' => $conversationWordId,
                       // '2' => $isClosed,
                        '3' => $isAnswered,
                        '4' => $isPending,
                        '5' => $hasImage,
                        '6' => $imageLink,
                        '7' => $word
                    ));
                }

                if(isset($responseListOfConversationQuestions)){
                    function compareByName($a, $b){
                        return strcmp($a["7"], $b["7"]);
                    }

                    usort($responseListOfConversationQuestions, 'compareByName');
                    return $responseListOfConversationQuestions;
                }else{
                    return false;
                }
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMyGames($userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $users = new user();
            $conversations = new conversations();

            $isDeleted = 0;
            $responseConversationMyGames = array();
            $queryConversationMyGames = "SELECT conversation_player_id, points, is_creator, conversation_game_id, date_created 
            FROM conversation_players where user_prime_id = $userPrimeId and user_account_id = $userAccountId 
            and user_sub_account_type = '$userSubAccountType' and is_deleted = $isDeleted order by date_created desc;";
            $resultConversationMyGames = mysqli_query($this->con, $queryConversationMyGames);
            while ($row = mysqli_fetch_array($resultConversationMyGames)) {
                $isCreator = $row['is_creator'];
                $conversationGameId = $row['conversation_game_id'];
                $dateCreated = $row['date_created'];
                $conversationPlayerId = $row['conversation_player_id'];
                $points = $row['points'];

                $dateCreated = getTimeAgo($dateCreated);

                if($isCreator > 0){
                    $userName = $users->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $userHasProfilePic = $users->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userProfilePic = $users->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($userPrimeId, $userAccountId, $userSubAccountType);
                }else{
                    $creatorConversationPlayerId = $conversations->getCreatorConversationPlayerIdFromConversationGameId($conversationGameId);

                    $creatorUserPrimeId = $conversations->getUserPrimeIdFromConversationPlayerId($creatorConversationPlayerId);
                    $creatorUserAccountId = $conversations->getUserAccountIdFromConversationPlayerId($creatorConversationPlayerId);
                    $creatorUserSubAccountType = $conversations->getUserSubAccountTypeFromConversationPlayerId($creatorConversationPlayerId);

                    $userName = $users->getOfficialUserName($creatorUserPrimeId, $creatorUserAccountId, $creatorUserSubAccountType);
                    $userHasProfilePic = $users->getOfficialUserHasPic($creatorUserPrimeId, $creatorUserAccountId, $creatorUserSubAccountType);
                    $userProfilePic = $users->getOfficialUserPic($creatorUserPrimeId, $creatorUserAccountId, $creatorUserSubAccountType);
                    $userAbb = $users->getOfficialUserAbb($creatorUserPrimeId, $creatorUserAccountId, $creatorUserSubAccountType);
                }

                $isClosed = $conversations->getIsClosedFromConversationGameId($conversationGameId);
                $title = $conversations->getTitleFromConversationGameId($conversationGameId);

                $leaderConversationPlayerId = $conversations->getLeaderConversationPlayerIdFromConversationGameId($conversationGameId);
                if($leaderConversationPlayerId == $conversationPlayerId){
                   $isLeader = 1;
                    $leaderPoints = 0;
                    $leaderUserName = "";
                }else{
                    $isLeader = 0;
                    $leaderPoints = $conversations->getPointsFromConversationPlayerId($leaderConversationPlayerId);

                    $leaderUserPrimeId = $conversations->getUserPrimeIdFromConversationPlayerId($leaderConversationPlayerId);
                    $leaderUserAccountId = $conversations->getUserAccountIdFromConversationPlayerId($leaderConversationPlayerId);
                    $leaderUserSubAccountType = $conversations->getUserSubAccountTypeFromConversationPlayerId($leaderConversationPlayerId);

                    $leaderUserName = $users->getOfficialUserName($leaderUserPrimeId, $leaderUserAccountId, $leaderUserSubAccountType);
                }

                array_push($responseConversationMyGames, array(
                    '1' => $conversationGameId,
                    '2' => $isCreator,
                    '3' => $userName,
                    '4' => $userHasProfilePic,
                    '5' => $userProfilePic,
                    '6' => $userAbb,
                    '7' => $userPrimeId,
                    '8' => $userAccountId,
                    '9' => $userSubAccountType,
                    'a' => $dateCreated,
                    'b' => $isClosed,
                    'c' => $points,
                    'd' => $title,
                    'e' => $isLeader,
                    'f' => $leaderPoints,
                    'g' => $leaderUserName
                ));
            }

            if (isset($responseConversationMyGames)) {
                return $responseConversationMyGames;
            } else {
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPointsFromConversationPlayerId($leaderConversationPlayerId)
    {
        try {
            $stmt = $this->con->prepare("SELECT points FROM conversation_players WHERE conversation_player_id = ?;");
            $stmt->bind_param("i", $leaderConversationPlayerId);
            if ($stmt->execute()) {
                $stmt->bind_result($points);
                $stmt->fetch();
                $stmt->close();
                return $points;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLeaderConversationPlayerIdFromConversationGameId($conversationGameId)
    {
        try {
            $conversationPlayerId = 0;
            $queryListOfConversationWords = "select conversation_player_id from conversation_players 
                where conversation_game_id = $conversationGameId and is_deleted = 0 order by points desc limit 1;";
            $resultListOfConversationWords = mysqli_query($this->con, $queryListOfConversationWords);
            while ($row = mysqli_fetch_array($resultListOfConversationWords)) {
                $conversationPlayerId = $row['conversation_player_id'];
            }

            return $conversationPlayerId;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyOpponentOfWordApproved($conversationWordId, $conversationOpponentId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {

        try {
            $user = new user();
            $conversations = new conversations();

            $conversationGameId = $conversations->getConversationGameIdFromConversationPlayerId($conversationOpponentId);
            $conversationQuestionId = $conversations->getConversationQuestionIdFromConversationWordId($conversationWordId);
            $word = $conversations->getWordFromConversationQuestionId($conversationQuestionId);

            $gameTitle = $conversations->getTitleFromConversationGameId($conversationGameId);
            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $messageHasImage = $conversations->getHasImageFromConversationQuestionId($conversationQuestionId);
            if($messageHasImage > 0){
                $messageImageLink = $conversations->getImageLinkFromConversationQuestionId($conversationQuestionId);
            }else{
                $messageImageLink = "";
            }

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $rank = $conversations->getRankFromConversationPlayerIdAndConversationGameId($conversationOpponentId,$conversationGameId);
            $points = $conversations->getPointsFromConversationPlayerId($conversationOpponentId);
            $rank = getOrdinalSuffix($rank);

            $contentTitle = "Point received ! - ".$word;
            $contentText = $userName." has acknowledged the use of word ".$word.".\nYou are now ranked ".$rank." with ".$points." in the ConVersation game ".$gameTitle;


            $conversationUserPrimeId = $conversations->getUserPrimeIdFromConversationPlayerId($conversationOpponentId);
            $conversationUserAccountId = $conversations->getUserAccountIdFromConversationPlayerId($conversationOpponentId);
            $conversationUserSubAccountType = $conversations->getUserSubAccountTypeFromConversationPlayerId($conversationOpponentId);

            $conversationUserId = $user->getUserIdFromPrimeId($conversationUserPrimeId);
            $conversationUserIsPrime = true;

            if($conversations->sendNotificationWordResult($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $conversationUserId, $conversationUserIsPrime,
                $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType)){
                return true;
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyOpponentOfWordRejected($conversationWordId, $conversationOpponentId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $conversations = new conversations();

            $conversationGameId = $conversations->getConversationGameIdFromConversationPlayerId($conversationOpponentId);
            $conversationQuestionId = $conversations->getConversationQuestionIdFromConversationWordId($conversationWordId);
            $word = $conversations->getWordFromConversationQuestionId($conversationQuestionId);

            $gameTitle = $conversations->getTitleFromConversationGameId($conversationGameId);
            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $messageHasImage = $conversations->getHasImageFromConversationQuestionId($conversationQuestionId);
            if($messageHasImage > 0){
                $messageImageLink = $conversations->getImageLinkFromConversationQuestionId($conversationQuestionId);
            }else{
                $messageImageLink = "";
            }

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $rank = $conversations->getRankFromConversationPlayerIdAndConversationGameId($conversationOpponentId,$conversationGameId);
            $points = $conversations->getPointsFromConversationPlayerId($conversationOpponentId);
            $rank = getOrdinalSuffix($rank);

            $contentTitle = "Claim rejected ! - ".$word;
            $contentText = $userName." has refuted the use of word ".$word.".\nYou are ranked ".$rank." with ".$points." in the ConVersation game ".$gameTitle;

            $conversationUserPrimeId = $conversations->getUserPrimeIdFromConversationPlayerId($conversationOpponentId);
            $conversationUserAccountId = $conversations->getUserAccountIdFromConversationPlayerId($conversationOpponentId);
            $conversationUserSubAccountType = $conversations->getUserSubAccountTypeFromConversationPlayerId($conversationOpponentId);

            $conversationUserId = $user->getUserIdFromPrimeId($conversationUserPrimeId);
            $conversationUserIsPrime = true;

            if($conversations->sendNotificationWordResult($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $conversationUserId, $conversationUserIsPrime,
                $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType)){
                return true;
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyPlayerOfWordCaught($conversationWordId, $conversationPlayerId,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $conversations = new conversations();

            $conversationGameId = $conversations->getConversationGameIdFromConversationPlayerId($conversationPlayerId);
            $conversationQuestionId = $conversations->getConversationQuestionIdFromConversationWordId($conversationWordId);
            $word = $conversations->getWordFromConversationQuestionId($conversationQuestionId);

            $gameTitle = $conversations->getTitleFromConversationGameId($conversationGameId);
            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $messageHasImage = $conversations->getHasImageFromConversationQuestionId($conversationQuestionId);
            if($messageHasImage > 0){
                $messageImageLink = $conversations->getImageLinkFromConversationQuestionId($conversationQuestionId);
            }else{
                $messageImageLink = "";
            }

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = "Accused ! Of using the word - ".$word;
            $contentText = $userName." has accused you  of using the ".$word." in the ConVersation game ".$gameTitle;

            $conversationUserPrimeId = $conversations->getUserPrimeIdFromConversationPlayerId($conversationPlayerId);
            $conversationUserAccountId = $conversations->getUserAccountIdFromConversationPlayerId($conversationPlayerId);
            $conversationUserSubAccountType = $conversations->getUserSubAccountTypeFromConversationPlayerId($conversationPlayerId);

            $conversationUserId = $user->getUserIdFromPrimeId($conversationUserPrimeId);
            $conversationUserIsPrime = true;

            if($conversations->sendNotificationWordAccused($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $conversationUserId, $conversationUserIsPrime,
                $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType)){
                return true;
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyGameIsClosed($conversationGameId,$userPrimeId,
                                        $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $conversation = new conversations();

            $gameTitle = $conversation->getTitleFromConversationGameId($conversationGameId);
            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $contentTitleInitial = $gameTitle . " - Game closed !";

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $winnerUserName = "";
            $winningPoints = 0;
            
            $iterator = 0;
            $isDeleted = 0;
            $queryListOfChatUsers = "select is_creator, points, user_prime_id, user_account_id, user_sub_account_type 
            from conversation_players where conversation_game_id = $conversationGameId and is_deleted = $isDeleted
            order by points desc;";
            $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
            while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
                $isCreator = $row['is_creator'];
                $points = $row['points'];
                $conversationUserPrimeId = $row['user_prime_id'];
                $conversationUserAccountId = $row['user_account_id'];
                $conversationUserSubAccountType = $row['user_sub_account_type'];

                if($isCreator > 0){
                    $contentTextInitial = "You have closed this game.";
                }else{
                    $contentTextInitial = $userName." has closed the game.";
                }

                if($iterator == 0){
                    $winningPoints = $points;

                    $winnerUserName = $user->getOfficialUserName($conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType);
                    if ($user->getOfficialUserHasPic($conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType)) {
                        $messageHasImage = 1;
                        $messageImageLink = $user->getOfficialUserPic($conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType);
                    } else {
                        $messageHasImage = 0;
                        $messageImageLink = "";
                    }

                    $contentTitle = "You have won this game with ".$winningPoints." points".$contentTitleInitial;
                    $contentText = $contentTextInitial;
                }else{
                    $contentTitle = $winnerUserName." has won the game with ".$winningPoints." points".$contentTitleInitial;
                    $contentText = "You have received ".$points." points in this game. ".$contentTitleInitial;
                }

                $conversationUserId = $user->getUserIdFromPrimeId($conversationUserPrimeId);
                $conversationUserIsPrime = true;

                $conversation->sendNotificationGameClosed($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $conversationUserId, $conversationUserIsPrime,
                    $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType);

            }
            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyUserAdditionToNewConversationGame($conversationGameTitle, $userPrimeId, $userAccountId,
                                                             $userSubAccountType, $contactUserPrimeId, $contactUserAccountId,
                                                             $contactUserSubAccountType)
    {
        try {
            $user = new user();
            $conversations = new conversations();

            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = "You have been added to the ConVersation game - ".$conversationGameTitle;
            $contentText = $userName." has added you in the ConVersation game.";


            $contactUserId = $user->getUserIdFromPrimeId($contactUserPrimeId);
            $contactUserIsPrime = true;

            if($conversations->sendNotificationNewPlayer($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $contactUserId, $contactUserIsPrime,
                $contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType)){
                return true;
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAllUsersOfAdditionToNewConversationGame($conversationGameId, $conversationGameTitle,
                                                                   $conversationPlayerId, $contactUserPrimeId,
                                                                   $contactUserAccountId, $contactUserSubAccountType,
                                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $conversations = new conversations();

            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $contactUserName = $user->getOfficialUserName($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getOfficialUserHasPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType)) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getOfficialUserPic($contactUserPrimeId, $contactUserAccountId, $contactUserSubAccountType);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = "New player added to the ConVersation game - ".$conversationGameTitle;
            $contentText = $contactUserName." has been added to the ConVersation game by ".$userName;


            $queryListOfConversationPlayers = "select conversation_player_id, user_prime_id, user_account_id, user_sub_account_type
            from conversation_players where conversation_game_id = $conversationGameId;";
            $resultListOfConversationPlayers = mysqli_query($this->con, $queryListOfConversationPlayers);
            while ($row = mysqli_fetch_array($resultListOfConversationPlayers)) {
                $opponentConversationPlayerId = $row['conversation_player_id'];
                if($conversationPlayerId == $opponentConversationPlayerId){
                    /*Do nothing*/
                }else{
                    $currentUserPrimeId = $row['user_prime_id'];
                    $currentUserAccountId = $row['user_account_id'];
                    $currentUserSubAccountType = $row['user_sub_account_type'];

                    if($currentUserPrimeId == $userPrimeId){
                        /*Do nothing*/
                    }else{
                        $currentUserId = $user->getUserIdFromPrimeId($currentUserPrimeId);
                        $currentUserIsPrime = true;

                        $conversations->sendNotificationNewPlayer($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $messageHasImage, $messageImageLink, $currentUserId, $currentUserIsPrime,
                            $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType);
                    }
                }
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCreatorConversationPlayerIdFromConversationGameId($conversationGameId)
    {
        try {
            $isCreator = 1;
            $stmt = $this->con->prepare("SELECT conversation_player_id FROM conversation_players
            WHERE conversation_game_id = ? AND is_creator = ?;");
            $stmt->bind_param("ii", $conversationGameId,$isCreator);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationPlayerId);
                $stmt->fetch();
                $stmt->close();
                return $conversationPlayerId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationGameClosed($contentTitle, $contentText, $hasLargeIcon,
                                                $largeIconLink, $messageHasImage, $messageImageLink,
                                                $conversationUserId, $conversationUserIsPrime, $conversationUserPrimeId,
                                                $conversationUserAccountId, $conversationUserSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $typeId = "game_closed";
            $user = new user();
            $school = new school();

            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Co";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "conversation";

            if ($messageHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $messageImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            if ($conversationUserIsPrime) {
                $schoolId = $user->getSchoolIdFromUserPrimeId($conversationUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            } else {
                $schoolId = 0;
                $schoolTitle = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $conversationUserIsPrime,
                $conversationUserId, $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromConversationPeopleId($isDeleted,$conversationPeopleId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE conversation_players SET is_deleted = ? 
            WHERE conversation_players.conversation_player_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $conversationPeopleId);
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

    private function getConversationQuestionIdFromConversationWordId($conversationWordId)
    {
        try {
            $stmt = $this->con->prepare("SELECT conversation_question_id FROM conversation_words
            WHERE conversation_word_id = ?;");
            $stmt->bind_param("i", $conversationWordId);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationQuestionId);
                $stmt->fetch();
                $stmt->close();
                return $conversationQuestionId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRankFromConversationPlayerIdAndConversationGameId($conversationOpponentId,$conversationGameId)
    {
        try {
            $rank = 0;
            $iterator = 1;
            
            $queryListOfConversationPlayers = "select conversation_player_id from conversation_players 
                where conversation_game_id = $conversationGameId and is_deleted = 0 order by points desc;";
            $resultListOfConversationPlayers = mysqli_query($this->con, $queryListOfConversationPlayers);
            while ($row = mysqli_fetch_array($resultListOfConversationPlayers)) {
                $conversationPlayerId = $row['conversation_player_id'];
                if($conversationOpponentId == $conversationPlayerId){
                    $rank = $iterator;
                }
                $iterator++;
            }

            return $rank;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationWordResult($contentTitle, $contentText, $hasLargeIcon,
                                                $largeIconLink, $messageHasImage, $messageImageLink,
                                                $conversationUserId, $conversationUserIsPrime,
                                                $conversationUserPrimeId, $conversationUserAccountId,
                                                $conversationUserSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $typeId = "word_caught_result";
            $user = new user();
            $school = new school();

            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Co";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "conversation";

            if ($messageHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $messageImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            if ($conversationUserIsPrime) {
                $schoolId = $user->getSchoolIdFromUserPrimeId($conversationUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            } else {
                $schoolId = 0;
                $schoolTitle = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $conversationUserIsPrime,
                $conversationUserId, $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationWordAccused($contentTitle, $contentText, $hasLargeIcon,
                                                 $largeIconLink, $messageHasImage, $messageImageLink,
                                                 $conversationUserId, $conversationUserIsPrime, $conversationUserPrimeId,
                                                 $conversationUserAccountId, $conversationUserSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $typeId = "word_caught";
            $user = new user();
            $school = new school();

            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Co";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "conversation";

            if ($messageHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $messageImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            if ($conversationUserIsPrime) {
                $schoolId = $user->getSchoolIdFromUserPrimeId($conversationUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            } else {
                $schoolId = 0;
                $schoolTitle = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $conversationUserIsPrime,
                $conversationUserId, $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendNotificationNewPlayer($contentTitle, $contentText, $hasLargeIcon,
                                               $largeIconLink, $messageHasImage, $messageImageLink,
                                               $conversationUserId, $conversationUserIsPrime, $conversationUserPrimeId,
                                               $conversationUserAccountId, $conversationUserSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $typeId = "new_player";
            $user = new user();
            $school = new school();

            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Co";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "conversation";

            if ($messageHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $messageImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            if ($conversationUserIsPrime) {
                $schoolId = $user->getSchoolIdFromUserPrimeId($conversationUserPrimeId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            } else {
                $schoolId = 0;
                $schoolTitle = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $conversationUserIsPrime,
                $conversationUserId, $conversationUserPrimeId, $conversationUserAccountId, $conversationUserSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfWordExitsInConversationQuestions($word)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT conversation_question_id FROM conversation_questions 
            WHERE word = ? AND is_deleted = ?;");
            $stmt->bind_param("si", $word, $isDeleted);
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

    public function getConversationQuestionIdFromWord($word)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT conversation_question_id FROM conversation_questions 
            WHERE word = ? AND is_deleted = ?;");
            $stmt->bind_param("si", $word, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($conversationQuestionId);
                $stmt->fetch();
                $stmt->close();
                return $conversationQuestionId;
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

