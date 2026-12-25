<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class contribute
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

    public function createContribute($hasImage, $imageLink, $room, $title,
                                     $description, $lat, $lan, $userPrimeId,
                                     $userAccountId, $userSubAccountType)
    {

    }

    public function updateContribute($contributeId, $isDeleted, $hasImage,
                                     $imageLink, $title, $description,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {

    }

    public function listOfContributes($lat, $lan, $userPrimeId,
                                      $userAccountId, $userSubAccountType)
    {

    }

    public function listOfDeletedContributes($userId, $isPrime, $userPrimeId,
                                             $userAccountId, $userSubAccountType)
    {

    }

    public function listOfPledgesContribute($userId, $isPrime, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {

    }

    public function listOfCompletedContribute($userId, $isPrime, $userPrimeId,
                                              $userAccountId, $userSubAccountType)
    {

    }

    public function addCompletedPledgeContribute($userPrimeId, $userAccountId,
                                                 $userSubAccountType)
    {

    }

    public function removeCompletedPledgeContribute($userPrimeId, $userAccountId,
                                                    $userSubAccountType)
    {

    }

    public function pledgeContribute($userPrimeId, $userAccountId,
                                     $userSubAccountType)
    {

    }

    public function messageChatContribute($userPrimeId, $userAccountId, $userSubAccountType)
    {

    }

    public function muteChatContribute($userPrimeId, $userAccountId,
                                       $userSubAccountType)
    {

    }


}

