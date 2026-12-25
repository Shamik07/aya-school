<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class event
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'school.php';
        require_once 'user.php';
        require_once 'club.php';
        require_once 'subscription.php';
        require_once 'school.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createClubEvent($schoolId, $clubId, $eventType, $eventStartDate, $eventEndDate, $eventLocation, $eventTitle,
                                    $eventDescription, $eventShortDescription, $eventHasImage, $eventImageLink, $eventAbb,
                                    $eventHasItinerary, $eventIsPublic, $eventHasEntryFee, $eventEntryFee, $userId,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* Create event */
            $school = new school();
            $locationLat = $school->getPrimeSchoolLatFromSchoolId($schoolId);
            $locationLan = $school->getPrimeSchoolLanFromSchoolId($schoolId);
            $isDeleted = 0;
            $isExpired = 0;
            $dateCreated = getServerTimeComplete();
            $startTime = strtotime($eventStartDate);
            $now = strtotime($dateCreated);
            $eventAttendeesCount = 1;

            $todayDate = getTodayDate();

            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = strtotime($tomorrowDate);

            $nextHour = new DateTime($dateCreated);
            $nextHour->modify('+1 hour');
            $nextHour = strtotime($nextHour);

            $eventEndNotificationSent = 0;

            if ($startTime < $now) {
                $isLive = 1;
                $oneHourNotificationSent = 1;
                $oneDayNotificationSent = 1;
                $eventStartNotificationSent = 1;
            } else {
                $isLive = 0;
                $eventStartNotificationSent = 0;
                if ($startTime < $nextHour) {
                    $oneHourNotificationSent = 1;
                    $oneDayNotificationSent = 1;
                } else {
                    $oneHourNotificationSent = 0;
                    if ($startTime < $tomorrowDate) {
                        $oneDayNotificationSent = 1;
                    } else {
                        $oneDayNotificationSent = 0;
                    }
                }
            }

            $stmt = $this->con->prepare("INSERT INTO aya_events (school_id, event_type, event_start_date, event_end_date, event_title,
            event_location,event_short_description,event_description,event_has_image,event_image_link,event_abb,is_public,location_lat,
            location_lan,has_entry_fee,entry_fee,is_expired,is_deleted,is_live,has_itinerary,event_attendees_count,one_hour_notification_sent,
            one_day_notification_sent,event_start_notification_sent,event_end_notification_sent,
            created_by_user_prime_id, created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("isssssssissiddidiiiiiiiiiiisss", $schoolId, $eventType, $eventStartDate, $eventEndDate, $eventTitle,
                $eventLocation, $eventShortDescription, $eventDescription, $eventHasImage, $eventImageLink, $eventAbb, $eventIsPublic, $locationLat,
                $locationLan, $eventHasEntryFee, $eventEntryFee, $isExpired, $isDeleted, $isLive, $eventHasItinerary, $eventAttendeesCount,
                $oneHourNotificationSent, $oneDayNotificationSent, $eventStartNotificationSent, $eventEndNotificationSent,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $eventId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Add to club */
                $stmt = $this->con->prepare("INSERT INTO club_events (club_id, event_id,date_created,date_modified) VALUES (?,?,?,?);");
                $stmt->bind_param("iiss", $clubId, $eventId, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $stmt->close();

                /* Add to attendees */
                $isPrime = 1;
                $isCoordinator = 1;
                $stmt = $this->con->prepare("INSERT INTO event_attendees (event_id,user_id,is_prime,is_deleted,is_coordinator,
                date_created,date_modified) VALUES (?,?,?,?,?,?,?);");

                $stmt->bind_param("iiiiiss", $eventId, $userId, $isPrime, $isDeleted, $isCoordinator, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $eventAttendeeId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Add as coordinator */
                $stmt = $this->con->prepare("INSERT INTO event_coordinators (event_id,event_attendee_id,is_deleted,
                date_created,date_modified) VALUES (?,?,?,?,?);");
                $stmt->bind_param("iiiss", $eventId, $eventAttendeeId, $isDeleted, $dateCreated, $dateCreated);
                $stmt->execute();
                $stmt->close();

                $this->notifyClubMembersOfNewEvent($clubId, $eventStartDate, $eventEndDate, $eventTitle,
                    $eventLocation, $eventShortDescription,
                    $eventIsPublic, $eventHasEntryFee,
                    $eventEntryFee, $userPrimeId, $userAccountId, $userSubAccountType);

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

    public function createSchoolEvent($schoolId, $eventType, $eventStartDate, $eventEndDate, $eventLocation, $eventTitle,
                                      $eventDescription, $eventShortDescription, $eventHasImage, $eventImageLink, $eventAbb,
                                      $eventHasItinerary, $eventIsPublic, $eventHasEntryFee, $eventEntryFee, $userId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* Create event */
            $school = new school();
            $locationLat = $school->getPrimeSchoolLatFromSchoolId($schoolId);
            $locationLan = $school->getPrimeSchoolLanFromSchoolId($schoolId);
            $isDeleted = 0;
            $isExpired = 0;
            $dateCreated = getServerTimeComplete();
            $startTime = strtotime($eventStartDate);
            $now = strtotime($dateCreated);
            $eventAttendeesCount = 1;

            $todayDate = getTodayDate();

            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = strtotime($tomorrowDate);

            $nextHour = new DateTime($dateCreated);
            $nextHour->modify('+1 hour');
            $nextHour = strtotime($nextHour);

            $eventEndNotificationSent = 0;

            if ($startTime < $now) {
                $isLive = 1;
                $oneHourNotificationSent = 1;
                $oneDayNotificationSent = 1;
                $eventStartNotificationSent = 1;
            } else {
                $isLive = 0;
                $eventStartNotificationSent = 0;
                if ($startTime < $nextHour) {
                    $oneHourNotificationSent = 1;
                    $oneDayNotificationSent = 1;
                } else {
                    $oneHourNotificationSent = 0;
                    if ($startTime < $tomorrowDate) {
                        $oneDayNotificationSent = 1;
                    } else {
                        $oneDayNotificationSent = 0;
                    }
                }
            }

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = $eventStartDate->format('Y-m-d H:i:s.u');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = $eventEndDate->format('Y-m-d H:i:s.u');

            $stmt = $this->con->prepare("INSERT INTO aya_events (school_id, event_type, event_start_date, event_end_date, event_title,
            event_location,event_short_description,event_description,event_has_image,event_image_link,event_abb,is_public,location_lat,
            location_lan,has_entry_fee,entry_fee,is_expired,is_deleted,is_live,has_itinerary,event_attendees_count,one_hour_notification_sent,
            one_day_notification_sent,event_start_notification_sent,event_end_notification_sent,
            created_by_user_prime_id, created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("isssssssissiddidiiiiiiiiiiisss", $schoolId, $eventType, $eventStartDate, $eventEndDate, $eventTitle,
                $eventLocation, $eventShortDescription, $eventDescription, $eventHasImage, $eventImageLink, $eventAbb, $eventIsPublic, $locationLat,
                $locationLan, $eventHasEntryFee, $eventEntryFee, $isExpired, $isDeleted, $isLive, $eventHasItinerary, $eventAttendeesCount,
                $oneHourNotificationSent, $oneDayNotificationSent, $eventStartNotificationSent, $eventEndNotificationSent,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $eventId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Add to attendees */
                $isPrime = 1;
                $isCoordinator = 1;
                $stmt = $this->con->prepare("INSERT INTO event_attendees (event_id,user_id,is_prime,is_deleted,is_coordinator,
                date_created,date_modified) VALUES (?,?,?,?,?,?,?);");

                $stmt->bind_param("iiiiiss", $eventId, $userId, $isPrime, $isDeleted, $isCoordinator, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                $stmt->execute();
                $eventAttendeeId = mysqli_insert_id($this->con);
                $stmt->close();

                /* Add as coordinator */
                $stmt = $this->con->prepare("INSERT INTO event_coordinators (event_id,event_attendee_id,is_deleted,
                date_created,date_modified) VALUES (?,?,?,?,?);");
                $stmt->bind_param("iiiss", $eventId, $eventAttendeeId, $isDeleted, $dateCreated, $dateCreated);
                $stmt->execute();
                $stmt->close();

                $this->notifySchoolOfNewEvent($schoolId, $eventStartDate, $eventEndDate, $eventTitle,
                    $eventLocation, $eventShortDescription,
                    $eventIsPublic, $eventHasEntryFee,
                    $eventEntryFee, $userPrimeId, $userAccountId, $userSubAccountType);

                return true;
            } else {
                $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateEvent($eventId, $eventStartDate, $eventEndDate, $eventLocation, $eventTitle,
                                $eventDescription, $eventShortDescription, $eventHasImage, $eventImageLink, $eventAbb,
                                $eventHasItinerary, $eventIsPublic, $eventHasEntryFee, $eventEntryFee,
                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getIsDeletedFromEventId($eventId) > 0) {
            return false;
        } else {
            if ($this->getIsExpiredFromEventId($eventId) > 0) {
                return false;
            } else {
                if ($this->getIsLiveFromEventId($eventId) > 0) {
                    return false;
                } else {
                    try {
                        $stmt = $this->con->prepare("UPDATE aya_events SET event_start_date = ?, event_end_date = ?, event_location = ?, 
                    event_title = ?,event_description = ?,event_short_description = ?,event_has_image = ?,event_image_link = ?,
                    event_abb = ?,has_itinerary = ?,is_public = ?, has_entry_fee = ?, entry_fee = ?,
                    date_modified = ? WHERE aya_events.event_id = ?;");

                        $dateModified = getServerTimeComplete();

                        $stmt->bind_param("ssssssissiiidsi", $eventStartDate, $eventEndDate, $eventLocation, $eventTitle,
                            $eventDescription, $eventShortDescription, $eventHasImage, $eventImageLink, $eventAbb, $eventHasItinerary,
                            $eventIsPublic, $eventHasEntryFee, $eventEntryFee, $dateModified, $eventId);

                        //Executing the statement
                        if ($stmt->execute()) {
                            //Closing the statement
                            $stmt->close();

                            if ($this->getNumberOfAttendeesFromEventId($eventId) > 1) {
                                $this->notifyAttendeesOfEventChanges($eventId, $eventStartDate, $eventEndDate, $eventLocation,
                                    $eventTitle, $eventShortDescription,
                                    $eventIsPublic, $eventHasEntryFee, $eventEntryFee,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                            }

                            return true;
                        } else {
                            //Closing the statement
                            $stmt->close();
                            return false;
                        }
                    } catch (Exception $e) {
                        echo 'Caught exception: ', $e->getMessage(), "\n";
                        return false;
                    }
                }
            }
        }
    }

    public function deleteEvent($eventId, $userId, $userPrimeId,
                                $userAccountId, $userSubAccountType)
    {
        if ($this->getIsDeletedFromEventId($eventId) > 0) {
            return true;
        } else {
            if ($this->getIsExpiredFromEventId($eventId) > 0) {
                return false;
            } else {
                if ($this->getIsLiveFromEventId($eventId) > 0) {
                    return false;
                } else {
                    $isPrime = 1;
                    if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                        if ($isDeleted > 0) {
                            return false;
                        } else {
                            if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                if ($isDeleted > 0) {
                                    return false;
                                } else {
                                    $isDeleted = 1;
                                    if ($this->setIsDeletedFromEventId($isDeleted, $eventId)) {
                                        if ($this->getNumberOfAttendeesFromEventId($eventId) > 1) {
                                            $this->notifyAttendeesOfEventCanceled($eventId, $eventAttendeeId, $userPrimeId,
                                                $userAccountId, $userSubAccountType);
                                        }
                                        return true;
                                    } else {
                                        return false;
                                    }
                                }
                            } else {
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public function listOfFutureEvents($schoolId, $isPrime, $userId,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* Club and school events */
        try {
            $club = new club();
            $school = new school();
            $event = new event();

            $timeRightNow = getServerTimeComplete();

            $isExpired = 0;
            $isDeleted = 0;

            $queryListOfSchoolAndClubEvents = "select event_id, event_type, event_start_date, event_end_date, event_title, event_location, 
            event_short_description, event_description, event_has_image, event_image_link, event_abb, is_public, has_entry_fee, entry_fee,
            is_live, is_expired, has_itinerary, event_attendees_count from aya_events where school_id = $schoolId and is_deleted = $isDeleted
            and is_expired = $isExpired order by event_start_date asc;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                $startTime = strtotime($eventStartDate);
                $rightNow = strtotime($timeRightNow);

                if($startTime < $rightNow){
                    $startTimeMilli = 0;
                }else{
                    $startTimeMilli = $startTime - $rightNow;
                    $startTimeMilli = $startTimeMilli*1000;
                }

                $eventStartDate = new DateTime($eventStartDate);
                $eventStartDate = $eventStartDate->format('g i a, jS F l');

                $eventEndDate = new DateTime($eventEndDate);
                $eventEndDate = $eventEndDate->format('g i a, jS F l');

                if($eventHasEntryFee > 0){
                    $eventEntryFee = $eventEntryFee." ₹";
                }else{
                    $eventEntryFee = "Free";
                }

                if($eventHasItinerary > 0){
                    $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                }else{
                    $eventNumberOfItineraries = 0;
                }

                if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType)){
                    $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                        $isAdmin = 1;
                    }else{
                        $isAdmin = 0;
                    }
                }else{
                    $isAdmin = 0;
                }

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    if($eventIsPublic > 0){
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => "",
                            's' => $isAdmin
                        ));
                    }else if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $isPrime = true;
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => "",
                            's' => $isAdmin
                        ));
                    }
                } else {
                    $isPrime = true;
                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                    if($schoolHasImage > 0){
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    }else{
                        $schoolImageLink = "";
                    }

                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => $eventId, // event_id
                        '2' => 0, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => $schoolHasImage, // event_has_image
                        'a' => $schoolImageLink, // event_image_link
                        'b' => $schoolAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => $eventIsLive, // event_is_live
                        'j' => $eventIsExpired, // event_is_expired

                        'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => $startTimeMilli, // event_start_time_milliseconds

                        'p' => $schoolId, // event_creator_id
                        'q' => $schoolTitle, // event_creator_name
                        'r' => "",
                        's' => $isAdmin
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPastEvents($schoolId, $isPrime, $userId,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $club = new club();
            $school = new school();
            $event = new event();

            $isExpired = 1;
            $isDeleted = 0;

            $queryListOfSchoolAndClubEvents = "select event_id, event_type, event_start_date, event_end_date, event_title, event_location, 
            event_short_description, event_description, event_has_image, event_image_link, event_abb, is_public, has_entry_fee, entry_fee,
            is_live, is_expired, has_itinerary, event_attendees_count from aya_events where school_id = $schoolId and is_deleted = $isDeleted
                and is_expired= $isExpired order by event_start_date asc;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getTimeAgo($eventStartDate);

                $startTimeMilli = 0;

                $eventStartDate = new DateTime($eventStartDate);
                $eventStartDate = $eventStartDate->format('g i a, jS F l');

                $eventEndDate = new DateTime($eventEndDate);
                $eventEndDate = $eventEndDate->format('g i a, jS F l');

                if($eventHasEntryFee > 0){
                    $eventEntryFee = $eventEntryFee." ₹";
                }else{
                    $eventEntryFee = "Free";
                }

                if($eventHasItinerary > 0){
                   $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                }else{
                    $eventNumberOfItineraries = 0;
                }

                if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType)){
                    $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                        $isAdmin = 1;
                    }else{
                        $isAdmin = 0;
                    }
                }else{
                    $isAdmin = 0;
                }

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    if($eventIsPublic > 0){
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => "",
                            's' => $isAdmin
                        ));
                    }else if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $isPrime = true;
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => "",
                            's' => $isAdmin
                        ));
                    }
                } else {
                    $isPrime = true;
                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                    if($schoolHasImage > 0){
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    }else{
                        $schoolImageLink = "";
                    }

                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => $eventId, // event_id
                        '2' => 0, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => $schoolHasImage, // event_has_image
                        'a' => $schoolImageLink, // event_image_link
                        'b' => $schoolAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => $eventIsLive, // event_is_live
                        'j' => $eventIsExpired, // event_is_expired

                        'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => $startTimeMilli, // event_start_time_milliseconds

                        'p' => $schoolId, // event_creator_id
                        'q' => $schoolTitle, // event_creator_name
                        'r' => "",
                        's' => $isAdmin
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestFutureEvents($isPrime, $userId, $userLat, $userLong)
    {
        try {
            $club = new club();
            $school = new school();
            $general = new general();

            $userPrimeId = 0;
            $userAccountId = 0;
            $userSubAccountType = "Guest";

            $isExpired = 0;
            $isDeleted = 0;
            $isAdmin = 0;

            $timeRightNow = getServerTimeComplete();

            $queryListOfSchoolAndClubEvents = "SELECT
            event_id, school_id, location_lat, location_lan, event_type, event_start_date, event_end_date, 
            event_title, event_location, event_short_description, event_description, event_has_image, 
            event_image_link, event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired,
            has_itinerary, event_attendees_count
            , (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( location_lat ) )
            * cos( radians( location_lan ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( location_lat ) )
            )
            ) AS distance
            FROM aya_events
            HAVING distance < 30 AND is_deleted = $isDeleted
            AND is_expired = $isExpired
            ORDER BY date_created desc
            LIMIT 0 , 50;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $schoolId = $row['school_id'];
                $locationLat = $row['location_lat'];
                $locationLan = $row['location_lan'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                $startTime = strtotime($eventStartDate);
                $rightNow = strtotime($timeRightNow);

                if($startTime < $rightNow){
                    $startTimeMilli = 0;
                }else{
                    $startTimeMilli = $startTime - $rightNow;
                    $startTimeMilli = $startTimeMilli*1000;
                }

                $eventStartDate = new DateTime($eventStartDate);
                $eventStartDate = $eventStartDate->format('g i a, jS F l');

                $eventEndDate = new DateTime($eventEndDate);
                $eventEndDate = $eventEndDate->format('g i a, jS F l');

                $distance = $general->distanceBetweenTwoPoints($locationLat,$locationLan,
                    $userLat, $userLong);

                if($eventHasEntryFee > 0){
                    $eventEntryFee = $eventEntryFee." ₹";
                }else{
                    $eventEntryFee = "Free";
                }

                if($eventHasItinerary > 0){
                    $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                }else{
                    $eventNumberOfItineraries = 0;
                }

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    if($eventIsPublic > 0){
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => $distance,
                            's' => $isAdmin
                        ));
                    }else if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => $distance,
                            's' => $isAdmin
                        ));
                    }
                } else {
                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                    if($schoolHasImage > 0){
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    }else{
                        $schoolImageLink = "";
                    }

                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => $eventId, // event_id
                        '2' => 0, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => $schoolHasImage, // event_has_image
                        'a' => $schoolImageLink, // event_image_link
                        'b' => $schoolAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => $eventIsLive, // event_is_live
                        'j' => $eventIsExpired, // event_is_expired

                        'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => $startTimeMilli, // event_start_time_milliseconds

                        'p' => $schoolId, // event_creator_id
                        'q' => $schoolTitle, // event_creator_name
                        'r' => $distance,
                        's' => $isAdmin
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuestPastEvents($isPrime, $userId, $userLat, $userLong)
    {
        try {
            $club = new club();
            $school = new school();
            $general = new general();

            $userPrimeId = 0;
            $userAccountId = 0;
            $userSubAccountType = "Guest";

            $isExpired = 1;
            $isDeleted = 0;
            $isAdmin = 0;

            $queryListOfSchoolAndClubEvents = "SELECT
            event_id, school_id, location_lat, location_lan, event_type, event_start_date, event_end_date, 
            event_title, event_location, event_short_description, event_description, event_has_image, 
            event_image_link, event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired,
            has_itinerary, event_attendees_count
            , (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( location_lat ) )
            * cos( radians( location_lan ) - radians($userLong) )
            + sin ( radians($userLat) )
            * sin( radians( location_lat ) )
            )
            ) AS distance
            FROM aya_events
            HAVING distance < 30 AND is_deleted = $isDeleted
            AND is_expired = $isExpired
            ORDER BY date_created desc
            LIMIT 0 , 50;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $schoolId = $row['school_id'];
                $locationLat = $row['location_lat'];
                $locationLan = $row['location_lan'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getTimeAgo($eventStartDate);

                $startTimeMilli = 0;

                $eventStartDate = new DateTime($eventStartDate);
                $eventStartDate = $eventStartDate->format('g i a, jS F l');

                $eventEndDate = new DateTime($eventEndDate);
                $eventEndDate = $eventEndDate->format('g i a, jS F l');

                $distance = $general->distanceBetweenTwoPoints($locationLat,$locationLan,
                    $userLat, $userLong);

                if($eventHasEntryFee > 0){
                    $eventEntryFee = $eventEntryFee." ₹";
                }else{
                    $eventEntryFee = "Free";
                }

                if($eventHasItinerary > 0){
                    $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                }else{
                    $eventNumberOfItineraries = 0;
                }

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    if($eventIsPublic > 0){
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => $distance,
                            's' => $isAdmin
                        ));
                    }else if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $isPrime = true;
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => $distance,
                            's' => $isAdmin
                        ));
                    }
                } else {
                    $isPrime = true;
                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                    if($schoolHasImage > 0){
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    }else{
                        $schoolImageLink = "";
                    }

                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => $eventId, // event_id
                        '2' => 0, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => $schoolHasImage, // event_has_image
                        'a' => $schoolImageLink, // event_image_link
                        'b' => $schoolAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => $eventIsLive, // event_is_live
                        'j' => $eventIsExpired, // event_is_expired

                        'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => $startTimeMilli, // event_start_time_milliseconds

                        'p' => $schoolId, // event_creator_id
                        'q' => $schoolTitle, // event_creator_name
                        'r' => $distance,
                        's' => $isAdmin
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFutureClubEvents($clubId, $userId, $userPrimeId,
                                           $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $club = new club();
            $event = new event();

            $eventType = "club";
            $clubName = $club->getClubNameFromClubId($clubId);
            $isExpired = 0;
            $isDeleted = 0;
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);

            $timeRightNow = getServerTimeComplete();

            $queryListOfClubEvents = "select event_id, event_start_date, event_end_date,
            event_title, event_location, event_short_description, event_description, event_has_image, event_image_link, 
            event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired, has_itinerary, event_attendees_count
            from aya_events where school_id = $schoolId and is_deleted = $isDeleted
            and is_expired= $isExpired and event_type = '$eventType' order by event_start_date asc;";
            $resultListOfClubEvents = mysqli_query($this->con, $queryListOfClubEvents);
            $responseListOfClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfClubEvents)) {
                $eventId = $row['event_id'];;
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                if ($clubId == $this->getClubIdFromEventId($eventId)) {
                    if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $startTime = strtotime($eventStartDate);
                        $rightNow = strtotime($timeRightNow);

                        $startTimeMilli = $startTime - $rightNow;
                        $startTimeMilli = $startTimeMilli*1000;

                        $eventStartDate = new DateTime($eventStartDate);
                        $eventStartDate = $eventStartDate->format('g i a, jS F l');

                        $eventEndDate = new DateTime($eventEndDate);
                        $eventEndDate = $eventEndDate->format('g i a, jS F l');

                        if($eventHasEntryFee > 0){
                            $eventEntryFee = $eventEntryFee." ₹";
                        }else{
                            $eventEntryFee = "Free";
                        }


                        $isPrime = true;
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType)){
                            $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                            if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                                $isAdmin = 1;
                            }else{
                                $isAdmin = 0;
                            }
                        }else{
                            $isAdmin = 0;
                        }

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        if($eventHasItinerary > 0){
                            $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                        }else{
                            $eventNumberOfItineraries = 0;
                        }

                        array_push($responseListOfClubEvents, array(
                            '1' => (int) $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => (int) $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => (int) $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => (int) $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => (int) $eventIsLive, // event_is_live
                            'j' => (int) $eventIsExpired, // event_is_expired

                            'k' => (int) $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => (int) $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => (int) $startTimeMilli, // event_start_time_milliseconds

                            'p' => (int) $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => "",
                            's' => (int) $isAdmin
                        ));
                    }
                }
            }

            if (isset($responseListOfClubEvents)) {
                return $responseListOfClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPastClubEvents($clubId, $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $club = new club();
            $event = new event();

            $eventType = "club";
            $clubName = $club->getClubNameFromClubId($clubId);
            $isExpired = 1;
            $isDeleted = 0;
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);

            $queryListOfClubEvents = "select event_id, event_start_date, event_end_date,
            event_title, event_location, event_short_description, event_description, event_has_image, event_image_link, 
            event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired, has_itinerary, event_attendees_count
            from aya_events where school_id = $schoolId and is_deleted = $isDeleted
            and is_expired= $isExpired and event_type = '$eventType' order by event_start_date asc;";
            $resultListOfClubEvents = mysqli_query($this->con, $queryListOfClubEvents);
            $responseListOfClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfClubEvents)) {
                $eventId = $row['event_id'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                if ($clubId == $this->getClubIdFromEventId($eventId)) {
                    if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $startTimeMilli = 0;

                        $eventStartDate = new DateTime($eventStartDate);
                        $eventStartDate = $eventStartDate->format('g i a, jS F l');

                        $eventEndDate = new DateTime($eventEndDate);
                        $eventEndDate = $eventEndDate->format('g i a, jS F l');

                        if($eventHasEntryFee > 0){
                            $eventEntryFee = $eventEntryFee." ₹";
                        }else{
                            $eventEntryFee = "Free";
                        }

                        if($eventHasItinerary > 0){
                            $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                        }else{
                            $eventNumberOfItineraries = 0;
                        }

                        $isPrime = true;
                        if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType)){
                            $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                            if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                                $isAdmin = 1;
                            }else{
                                $isAdmin = 0;
                            }
                        }else{
                            $isAdmin = 0;
                        }

                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $clubHasImage = $club->getHasImageFromClubId($clubId);
                        if($clubHasImage > 0){
                            $clubImageLink = $club->getImageLinkFromClubId($clubId);
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }else{
                            $clubImageLink = "";
                            $clubAbb = $club->getClubAbbFromClubId($clubId);
                        }

                        array_push($responseListOfClubEvents, array(
                            '1' => (int) $eventId, // event_id
                            '2' => 1, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => (int) $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => (int) $clubHasImage, // event_has_image
                            'a' => $clubImageLink, // event_image_link
                            'b' => $clubAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => (int) $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => (int) $eventIsLive, // event_is_live
                            'j' => (int) $eventIsExpired, // event_is_expired

                            'k' => (int) $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => (int) $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => (int) $startTimeMilli, // event_start_time_milliseconds

                            'p' => (int) $clubId, // event_creator_id
                            'q' => $clubName, // event_creator_name
                            'r' => "",
                            's' => (int) $isAdmin
                        ));
                    }
                }
            }

            if (isset($responseListOfClubEvents)) {
                return $responseListOfClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFuturePrimeSchoolEvents($schoolId, $isPrime, $userId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isExpired = 0;
            $isDeleted = 0;
            $eventType = "school";

            $queryListOfSchoolEvents = "select * from aya_events where school_id = $schoolId and is_deleted = $isDeleted
                and is_expired= $isExpired and event_type = $eventType order by event_start_date asc;";
            $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
            $responseListOfSchoolEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);

                if($userHasRsvpForEvent){
                    $userHasRsvpForEvent = 1;
                }else{
                    $userHasRsvpForEvent = 0;
                }

                if($userHasRsvpForEvent){
                    $userHasRsvpForEvent = 1;
                }else{
                    $userHasRsvpForEvent = 0;
                }

                if ($userHasRsvpForEvent > 0) {
                    $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $userIsEventCoordinator = 0;
                }

                array_push($responseListOfSchoolEvents, array(
                    'event_id' => $eventId,
                    'event_type' => $eventType,
                    'event_start_date' => $eventStartDate,
                    'event_end_date' => $eventEndDate,
                    'event_title' => $eventTitle,
                    'event_location' => $eventLocation,
                    'event_short_description' => $eventShortDescription,
                    'event_description' => $eventDescription,
                    'event_has_image' => $eventHasImage,
                    'event_image_link' => $eventImageLink,
                    'event_abb' => $eventAbb,
                    'event_is_public' => $eventIsPublic,
                    'event_has_entry_fee' => $eventHasEntryFee,
                    'event_entry_fee' => $eventEntryFee,
                    'event_is_live' => $eventIsLive,
                    'event_is_expired' => $eventIsExpired,
                    'event_has_itinerary' => $eventHasItinerary,
                    'event_attendees_count' => $eventAttendeesCount,
                    'event_starts_in_time' => $eventStartsInTime,
                    'event_user_has_rsvp' => $userHasRsvpForEvent,
                    'event_user_is_event_coordinator' => $userIsEventCoordinator
                ));
            }

            if (isset($responseListOfSchoolEvents)) {

                $json = array('list_of_events' => $responseListOfSchoolEvents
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

    public function listOfPastPrimeSchoolEvents($schoolId, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isExpired = 1;
            $isDeleted = 0;
            $eventType = "school";

            $queryListOfSchoolEvents = "select * from aya_events where school_id = $schoolId and is_deleted = $isDeleted
                and is_expired= $isExpired and event_type = $eventType order by event_start_date asc;";
            $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
            $responseListOfSchoolEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);

                if($userHasRsvpForEvent){
                    $userHasRsvpForEvent = 1;
                }else{
                    $userHasRsvpForEvent = 0;
                }

                if ($userHasRsvpForEvent > 0) {
                    $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                } else {
                    $userIsEventCoordinator = 0;
                }

                array_push($responseListOfSchoolEvents, array(
                    'event_id' => $eventId,
                    'event_type' => $eventType,
                    'event_start_date' => $eventStartDate,
                    'event_end_date' => $eventEndDate,
                    'event_title' => $eventTitle,
                    'event_location' => $eventLocation,
                    'event_short_description' => $eventShortDescription,
                    'event_description' => $eventDescription,
                    'event_has_image' => $eventHasImage,
                    'event_image_link' => $eventImageLink,
                    'event_abb' => $eventAbb,
                    'event_is_public' => $eventIsPublic,
                    'event_has_entry_fee' => $eventHasEntryFee,
                    'event_entry_fee' => $eventEntryFee,
                    'event_is_live' => $eventIsLive,
                    'event_is_expired' => $eventIsExpired,
                    'event_has_itinerary' => $eventHasItinerary,
                    'event_attendees_count' => $eventAttendeesCount,
                    'event_starts_in_time' => $eventStartsInTime,
                    'event_user_has_rsvp' => $userHasRsvpForEvent,
                    'event_user_is_event_coordinator' => $userIsEventCoordinator
                ));
            }

            if (isset($responseListOfSchoolEvents)) {
                return $responseListOfSchoolEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfFutureGuestSchoolEvents($guestSchoolId, $isPrime, $userId,
                                                  $userPrimeId, $userAccountId,
                                                  $userSubAccountType)
    {
        try {
            $club = new club();
            $school = new school();
            $event = new event();

            $timeRightNow = getServerTimeComplete();

            $isPublic = 1;
            $isExpired = 0;
            $isDeleted = 0;
            $responseListOfSchoolAndClubEvents = array();

            if($school->getIsPrimeFromGuestSchoolId($guestSchoolId) > 0){
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $queryListOfSchoolEvents = "select event_id, event_type, event_start_date, event_end_date, 
                event_title, event_location, event_short_description, event_description, event_has_image, event_image_link, 
                event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired, has_itinerary, event_attendees_count 
                from aya_events where school_id = $schoolId and is_deleted = $isDeleted
                and is_expired = $isExpired and is_public = $isPublic order by event_start_date asc;";

                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventType = $row['event_type'];
                    $eventStartDate = $row['event_start_date'];
                    $eventEndDate = $row['event_end_date'];
                    $eventTitle = $row['event_title'];
                    $eventLocation = $row['event_location'];
                    $eventShortDescription = $row['event_short_description'];
                    $eventDescription = $row['event_description'];
                    $eventHasImage = $row['event_has_image'];
                    $eventImageLink = $row['event_image_link'];
                    $eventAbb = $row['event_abb'];
                    $eventIsPublic = $row['is_public'];
                    $eventHasEntryFee = $row['has_entry_fee'];
                    $eventEntryFee = $row['entry_fee'];
                    $eventIsLive = $row['is_live'];
                    $eventIsExpired = $row['is_expired'];
                    $eventHasItinerary = $row['has_itinerary'];
                    $eventAttendeesCount = $row['event_attendees_count'];
                    $eventStartsInTime = getInTime($eventStartDate);

                    $startTime = strtotime($eventStartDate);
                    $rightNow = strtotime($timeRightNow);

                    $startTimeMilli = $startTime - $rightNow;
                    $startTimeMilli = $startTimeMilli*1000;

                    $eventStartDate = new DateTime($eventStartDate);
                    $eventStartDate = $eventStartDate->format('g i a, jS F l');

                    $eventEndDate = new DateTime($eventEndDate);
                    $eventEndDate = $eventEndDate->format('g i a, jS F l');

                    if($eventHasEntryFee > 0){
                        $eventEntryFee = $eventEntryFee." ₹";
                    }else{
                        $eventEntryFee = "Free";
                    }

                    if($eventHasItinerary > 0){
                        $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                    }else{
                        $eventNumberOfItineraries = 0;
                    }

                    if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType)){
                        $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                            $isAdmin = 1;
                        }else{
                            $isAdmin = 0;
                        }
                    }else{
                        $isAdmin = 0;
                    }

                    if (strcasecmp($eventType, 'club') == 0) {
                        $clubId = $this->getClubIdFromEventId($eventId);
                        $clubName = $club->getClubNameFromClubId($clubId);

                        if($eventIsPublic > 0){
                            $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);

                            if($userHasRsvpForEvent){
                                $userHasRsvpForEvent = 1;
                            }else{
                                $userHasRsvpForEvent = 0;
                            }

                            if ($userHasRsvpForEvent > 0) {
                                $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                            } else {
                                $userIsEventCoordinator = 0;
                            }

                            $clubHasImage = $club->getHasImageFromClubId($clubId);
                            if($clubHasImage > 0){
                                $clubImageLink = $club->getImageLinkFromClubId($clubId);
                                $clubAbb = $club->getClubAbbFromClubId($clubId);
                            }else{
                                $clubImageLink = "";
                                $clubAbb = $club->getClubAbbFromClubId($clubId);
                            }

                            array_push($responseListOfSchoolAndClubEvents, array(
                                '1' => $eventId, // event_id
                                '2' => 1, // is_club_event
                                '3' => $eventStartDate, // event_start_date
                                '4' => $eventEndDate, // event_end_date

                                '5' => $eventTitle, // event_title
                                '6' => $eventHasImage, // event_has_title_image
                                '7' => $eventImageLink, // event_title_image_link
                                '8' => $eventAbb, // event_title_abb

                                '9' => $clubHasImage, // event_has_image
                                'a' => $clubImageLink, // event_image_link
                                'b' => $clubAbb, // event_abb

                                'c' => $eventLocation, // event_location
                                'd' => $eventShortDescription, // event_short_description
                                'e' => $eventDescription, // event_description

                                'f' => $eventIsPublic, // event_is_public
                                'g' => $eventEntryFee, // event_entry_fee
                                'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                                'i' => $eventIsLive, // event_is_live
                                'j' => $eventIsExpired, // event_is_expired

                                'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                                'l' => $eventAttendeesCount, // event_attendees_count

                                'm' => $eventStartsInTime, // event_time_stamp

                                'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                                'o' => $startTimeMilli, // event_start_time_milliseconds

                                'p' => $clubId, // event_creator_id
                                'q' => $clubName, // event_creator_name
                                'r' => "",
                                's' => $isAdmin
                            ));
                        }else if($isPrime){
                            if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                                $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                                    $userPrimeId, $userAccountId, $userSubAccountType);

                                if($userHasRsvpForEvent){
                                    $userHasRsvpForEvent = 1;
                                }else{
                                    $userHasRsvpForEvent = 0;
                                }

                                if ($userHasRsvpForEvent > 0) {
                                    $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                                } else {
                                    $userIsEventCoordinator = 0;
                                }

                                $clubHasImage = $club->getHasImageFromClubId($clubId);
                                if($clubHasImage > 0){
                                    $clubImageLink = $club->getImageLinkFromClubId($clubId);
                                    $clubAbb = $club->getClubAbbFromClubId($clubId);
                                }else{
                                    $clubImageLink = "";
                                    $clubAbb = $club->getClubAbbFromClubId($clubId);
                                }

                                array_push($responseListOfSchoolAndClubEvents, array(
                                    '1' => $eventId, // event_id
                                    '2' => 1, // is_club_event
                                    '3' => $eventStartDate, // event_start_date
                                    '4' => $eventEndDate, // event_end_date

                                    '5' => $eventTitle, // event_title
                                    '6' => $eventHasImage, // event_has_title_image
                                    '7' => $eventImageLink, // event_title_image_link
                                    '8' => $eventAbb, // event_title_abb

                                    '9' => $clubHasImage, // event_has_image
                                    'a' => $clubImageLink, // event_image_link
                                    'b' => $clubAbb, // event_abb

                                    'c' => $eventLocation, // event_location
                                    'd' => $eventShortDescription, // event_short_description
                                    'e' => $eventDescription, // event_description

                                    'f' => $eventIsPublic, // event_is_public
                                    'g' => $eventEntryFee, // event_entry_fee
                                    'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                                    'i' => $eventIsLive, // event_is_live
                                    'j' => $eventIsExpired, // event_is_expired

                                    'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                                    'l' => $eventAttendeesCount, // event_attendees_count

                                    'm' => $eventStartsInTime, // event_time_stamp

                                    'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                                    'o' => $startTimeMilli, // event_start_time_milliseconds

                                    'p' => $clubId, // event_creator_id
                                    'q' => $clubName, // event_creator_name
                                    'r' => "",
                                    's' => $isAdmin
                                ));
                            }
                        }
                    } else {
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                        if($schoolHasImage > 0){
                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            $schoolAbb = "";
                        }else{
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolImageLink = "";
                        }

                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 0, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $schoolHasImage, // event_has_image
                            'a' => $schoolImageLink, // event_image_link
                            'b' => $schoolAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $schoolId, // event_creator_id
                            'q' => $schoolTitle, // event_creator_name
                            'r' => "",
                            's' => $isAdmin
                        ));
                    }
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfPastGuestSchoolEvents($guestSchoolId, $isPrime, $userId,
                                                $userPrimeId, $userAccountId,
                                                $userSubAccountType)
    {
        try {
            $club = new club();
            $school = new school();
            $event = new event();

            $isPublic = 1;
            $isExpired = 1;
            $isDeleted = 0;
            $responseListOfSchoolAndClubEvents = array();

            if($school->getIsPrimeFromGuestSchoolId($guestSchoolId) > 0){
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $queryListOfSchoolEvents = "select event_id, event_type, event_start_date, event_end_date, 
                event_title, event_location, event_short_description, event_description, event_has_image, event_image_link, 
                event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired, has_itinerary, event_attendees_count 
                from aya_events where school_id = $schoolId and is_deleted = $isDeleted
                and is_expired = $isExpired and is_public = $isPublic order by event_start_date asc;";

                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventType = $row['event_type'];
                    $eventStartDate = $row['event_start_date'];
                    $eventEndDate = $row['event_end_date'];
                    $eventTitle = $row['event_title'];
                    $eventLocation = $row['event_location'];
                    $eventShortDescription = $row['event_short_description'];
                    $eventDescription = $row['event_description'];
                    $eventHasImage = $row['event_has_image'];
                    $eventImageLink = $row['event_image_link'];
                    $eventAbb = $row['event_abb'];
                    $eventIsPublic = $row['is_public'];
                    $eventHasEntryFee = $row['has_entry_fee'];
                    $eventEntryFee = $row['entry_fee'];
                    $eventIsLive = $row['is_live'];
                    $eventIsExpired = $row['is_expired'];
                    $eventHasItinerary = $row['has_itinerary'];
                    $eventAttendeesCount = $row['event_attendees_count'];
                    $eventStartsInTime = getTimeAgo($eventStartDate);

                    $startTimeMilli = 0;

                    $eventStartDate = new DateTime($eventStartDate);
                    $eventStartDate = $eventStartDate->format('g i a, jS F l');

                    $eventEndDate = new DateTime($eventEndDate);
                    $eventEndDate = $eventEndDate->format('g i a, jS F l');

                    if($eventHasEntryFee > 0){
                        $eventEntryFee = $eventEntryFee." ₹";
                    }else{
                        $eventEntryFee = "Free";
                    }

                    if($eventHasItinerary > 0){
                        $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                    }else{
                        $eventNumberOfItineraries = 0;
                    }

                    if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType)){
                        $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                            $isAdmin = 1;
                        }else{
                            $isAdmin = 0;
                        }
                    }else{
                        $isAdmin = 0;
                    }

                    if (strcasecmp($eventType, 'club') == 0) {
                        $clubId = $this->getClubIdFromEventId($eventId);
                        $clubName = $club->getClubNameFromClubId($clubId);

                        if($eventIsPublic > 0){
                            $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);

                            if($userHasRsvpForEvent){
                                $userHasRsvpForEvent = 1;
                            }else{
                                $userHasRsvpForEvent = 0;
                            }

                            if ($userHasRsvpForEvent > 0) {
                                $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                            } else {
                                $userIsEventCoordinator = 0;
                            }

                            $clubHasImage = $club->getHasImageFromClubId($clubId);
                            if($clubHasImage > 0){
                                $clubImageLink = $club->getImageLinkFromClubId($clubId);
                                $clubAbb = $club->getClubAbbFromClubId($clubId);
                            }else{
                                $clubImageLink = "";
                                $clubAbb = $club->getClubAbbFromClubId($clubId);
                            }

                            array_push($responseListOfSchoolAndClubEvents, array(
                                '1' => $eventId, // event_id
                                '2' => 1, // is_club_event
                                '3' => $eventStartDate, // event_start_date
                                '4' => $eventEndDate, // event_end_date

                                '5' => $eventTitle, // event_title
                                '6' => $eventHasImage, // event_has_title_image
                                '7' => $eventImageLink, // event_title_image_link
                                '8' => $eventAbb, // event_title_abb

                                '9' => $clubHasImage, // event_has_image
                                'a' => $clubImageLink, // event_image_link
                                'b' => $clubAbb, // event_abb

                                'c' => $eventLocation, // event_location
                                'd' => $eventShortDescription, // event_short_description
                                'e' => $eventDescription, // event_description

                                'f' => $eventIsPublic, // event_is_public
                                'g' => $eventEntryFee, // event_entry_fee
                                'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                                'i' => $eventIsLive, // event_is_live
                                'j' => $eventIsExpired, // event_is_expired

                                'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                                'l' => $eventAttendeesCount, // event_attendees_count

                                'm' => $eventStartsInTime, // event_time_stamp

                                'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                                'o' => $startTimeMilli, // event_start_time_milliseconds

                                'p' => $clubId, // event_creator_id
                                'q' => $clubName, // event_creator_name
                                'r' => "",
                                's' => $isAdmin
                            ));
                        }else if($isPrime){
                            if ($club->userIsAClubMember($clubId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                                $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                                    $userPrimeId, $userAccountId, $userSubAccountType);

                                if($userHasRsvpForEvent){
                                    $userHasRsvpForEvent = 1;
                                }else{
                                    $userHasRsvpForEvent = 0;
                                }

                                if ($userHasRsvpForEvent > 0) {
                                    $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId,
                                        $userAccountId, $userSubAccountType);
                                } else {
                                    $userIsEventCoordinator = 0;
                                }

                                $clubHasImage = $club->getHasImageFromClubId($clubId);
                                if($clubHasImage > 0){
                                    $clubImageLink = $club->getImageLinkFromClubId($clubId);
                                    $clubAbb = $club->getClubAbbFromClubId($clubId);
                                }else{
                                    $clubImageLink = "";
                                    $clubAbb = $club->getClubAbbFromClubId($clubId);
                                }

                                array_push($responseListOfSchoolAndClubEvents, array(
                                    '1' => $eventId, // event_id
                                    '2' => 1, // is_club_event
                                    '3' => $eventStartDate, // event_start_date
                                    '4' => $eventEndDate, // event_end_date

                                    '5' => $eventTitle, // event_title
                                    '6' => $eventHasImage, // event_has_title_image
                                    '7' => $eventImageLink, // event_title_image_link
                                    '8' => $eventAbb, // event_title_abb

                                    '9' => $clubHasImage, // event_has_image
                                    'a' => $clubImageLink, // event_image_link
                                    'b' => $clubAbb, // event_abb

                                    'c' => $eventLocation, // event_location
                                    'd' => $eventShortDescription, // event_short_description
                                    'e' => $eventDescription, // event_description

                                    'f' => $eventIsPublic, // event_is_public
                                    'g' => $eventEntryFee, // event_entry_fee
                                    'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                                    'i' => $eventIsLive, // event_is_live
                                    'j' => $eventIsExpired, // event_is_expired

                                    'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                                    'l' => $eventAttendeesCount, // event_attendees_count

                                    'm' => $eventStartsInTime, // event_time_stamp

                                    'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                                    'o' => $startTimeMilli, // event_start_time_milliseconds

                                    'p' => $clubId, // event_creator_id
                                    'q' => $clubName, // event_creator_name
                                    'r' => "",
                                    's' => $isAdmin
                                ));
                            }
                        }
                    } else {
                        $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);

                        if($userHasRsvpForEvent){
                            $userHasRsvpForEvent = 1;
                        }else{
                            $userHasRsvpForEvent = 0;
                        }

                        if ($userHasRsvpForEvent > 0) {
                            $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                        } else {
                            $userIsEventCoordinator = 0;
                        }

                        $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                        if($schoolHasImage > 0){
                            $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                            $schoolAbb = "";
                        }else{
                            $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                            $schoolImageLink = "";
                        }

                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                        array_push($responseListOfSchoolAndClubEvents, array(
                            '1' => $eventId, // event_id
                            '2' => 0, // is_club_event
                            '3' => $eventStartDate, // event_start_date
                            '4' => $eventEndDate, // event_end_date

                            '5' => $eventTitle, // event_title
                            '6' => $eventHasImage, // event_has_title_image
                            '7' => $eventImageLink, // event_title_image_link
                            '8' => $eventAbb, // event_title_abb

                            '9' => $schoolHasImage, // event_has_image
                            'a' => $schoolImageLink, // event_image_link
                            'b' => $schoolAbb, // event_abb

                            'c' => $eventLocation, // event_location
                            'd' => $eventShortDescription, // event_short_description
                            'e' => $eventDescription, // event_description

                            'f' => $eventIsPublic, // event_is_public
                            'g' => $eventEntryFee, // event_entry_fee
                            'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                            'i' => $eventIsLive, // event_is_live
                            'j' => $eventIsExpired, // event_is_expired

                            'k' => $userHasRsvpForEvent, // event_user_has_rsvp
                            'l' => $eventAttendeesCount, // event_attendees_count

                            'm' => $eventStartsInTime, // event_time_stamp

                            'n' => $userIsEventCoordinator, // event_user_is_event_coordinator
                            'o' => $startTimeMilli, // event_start_time_milliseconds

                            'p' => $schoolId, // event_creator_id
                            'q' => $schoolTitle, // event_creator_name
                            'r' => "",
                            's' => $isAdmin
                        ));
                    }
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllEvents($isDeleted, $schoolId)
    {
        try {
            $club = new club();
            $queryListOfSchoolAndClubEvents = "select * from aya_events where school_id = $schoolId and is_deleted = $isDeleted
            order by event_start_date asc;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        'event_id' => $eventId,
                        'event_type' => $eventType,
                        'event_start_date' => $eventStartDate,
                        'event_end_date' => $eventEndDate,
                        'event_title' => $eventTitle,
                        'event_location' => $eventLocation,
                        'event_short_description' => $eventShortDescription,
                        'event_description' => $eventDescription,
                        'event_has_image' => $eventHasImage,
                        'event_image_link' => $eventImageLink,
                        'event_abb' => $eventAbb,
                        'event_is_public' => $eventIsPublic,
                        'event_has_entry_fee' => $eventHasEntryFee,
                        'event_entry_fee' => $eventEntryFee,
                        'event_is_live' => $eventIsLive,
                        'event_is_expired' => $eventIsExpired,
                        'event_has_itinerary' => $eventHasItinerary,
                        'event_attendees_count' => $eventAttendeesCount,
                        'event_starts_in_time' => $eventStartsInTime,
                        'event_club_id' => $clubId,
                        'event_club_name' => $clubName
                    ));

                } else {

                    array_push($responseListOfSchoolAndClubEvents, array(
                        'event_id' => $eventId,
                        'event_type' => $eventType,
                        'event_start_date' => $eventStartDate,
                        'event_end_date' => $eventEndDate,
                        'event_title' => $eventTitle,
                        'event_location' => $eventLocation,
                        'event_short_description' => $eventShortDescription,
                        'event_description' => $eventDescription,
                        'event_has_image' => $eventHasImage,
                        'event_image_link' => $eventImageLink,
                        'event_abb' => $eventAbb,
                        'event_is_public' => $eventIsPublic,
                        'event_has_entry_fee' => $eventHasEntryFee,
                        'event_entry_fee' => $eventEntryFee,
                        'event_is_live' => $eventIsLive,
                        'event_is_expired' => $eventIsExpired,
                        'event_has_itinerary' => $eventHasItinerary,
                        'event_attendees_count' => $eventAttendeesCount,
                        'event_starts_in_time' => $eventStartsInTime
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {

                $json = array('list_of_events' => $responseListOfSchoolAndClubEvents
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

    public function listOfImagesEvent($eventId, $isPrime, $userPrimeId,
                                      $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $users = new user();
            $event = new event();

            if ($isPrime > 0) {
                $eventImageCanEdit = 0;
            } else {
                if ($event->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
                    $eventImageCanEdit = 1;
                } else {
                    $eventImageCanEdit = 0;
                }
            }

            $queryListOfImagesEvents = "select event_image_id, image_title, image_link,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_created from event_images where event_id = $eventId and is_deleted = $isDeleted
            order by date_created asc;";
            $resultListOfImagesEvents = mysqli_query($this->con, $queryListOfImagesEvents);
            $responseListOfImagesEvents = array();
            while ($row = mysqli_fetch_array($resultListOfImagesEvents)) {
                $eventImageId = $row['event_image_id'];
                $eventImageTitle = $row['image_title'];
                $eventImageLink = $row['image_link'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];

                $userName = $users->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $userHasImage = $users->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if($userHasImage > 0){
                    $userImageLink = $users->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $userAbb = "";
                }else{
                    $userImageLink = "";
                    $userAbb = $users->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfImagesEvents, array(
                    '1' => $eventImageId,
                    '2' => $eventImageTitle,
                    '3' => $eventImageCanEdit,
                    '4' => $eventImageLink,
                    '5' => $dateCreated,
                    '6' => $userName,
                    '7' => $userHasImage,
                    '8' => $userImageLink,
                    '9' => $userAbb,
                    'a' => $createdByUserPrimeId,
                    'b' => $createdByUserAccountId,
                    'c' => $createdByUserSubAccountType
                ));
            }
            if (isset($responseListOfImagesEvents)) {
                return $responseListOfImagesEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function uploadEventImage($eventId, $imageTitle, $imageLink,
                                     $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isPrime = 1;
            if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                if ($isDeleted > 0) {
                    return false;
                } else {
                    if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                        $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                        $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                        if ($isDeleted > 0) {
                            return false;
                        } else {
                            $stmt = $this->con->prepare("INSERT INTO event_images (event_id,image_title,
                            image_link,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
                            $dateCreated = getServerTimeComplete();
                            $isDeleted = 0;
                            $stmt->bind_param("issiiisss", $eventId, $imageTitle, $imageLink, $isDeleted, $userPrimeId,
                                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
                            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                            if ($stmt->execute()) {
                                if ($this->getNumberOfAttendeesFromEventId($eventId) > 1) {
                                    $this->notifyAttendeesOfEventImageAddition($eventId, $eventAttendeeId, $imageTitle, $imageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                }
                                $stmt->close();
                                return true;
                            } else {
                                $stmt->close();
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }


        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deletedEventImage($eventImageId, $userId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $eventId = $this->getEventIdFromEventImageId($eventImageId);
        if ($this->getIsDeletedFromEventImageId($eventImageId) > 0) {
            return true;
        } else {
            $isPrime = 1;
            if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                if ($isDeleted > 0) {
                    return false;
                } else {
                    if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                        $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                        $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                        if ($isDeleted > 0) {
                            return false;
                        } else {
                            $isDeleted = 1;
                            if ($this->setIsDeletedFromEventImageId($isDeleted, $eventImageId)) {
                                $this->notifyEventCoordinatorsOfImageDeleted($eventId, $eventImageId, $eventAttendeeId,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }
    }

    public function rsvpEvent($eventId, $isPrime, $userId,
                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if($this->getIsDeletedFromEventId($eventId) > 0){
            return false;
        }else if($this->getIsExpiredFromEventId($eventId) > 0){
            return false;
        }else{
            if($isPrime){
                if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = 0;
                    if ($this->setIsDeletedFromEventAttendeeId($isDeleted, $eventAttendeeId)) {
                        $this->addToEventAttendeeCountFromEventId($eventId);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $isCoordinator = 0;
                    if ($this->createUserInEventAttendee($eventId, $isCoordinator, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $this->addToEventAttendeeCountFromEventId($eventId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }else{
                if($this->getIsPublicFromEventId($eventId) > 0){
                    if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $isDeleted = 0;
                        if ($this->setIsDeletedFromEventAttendeeId($isDeleted, $eventAttendeeId)) {
                            $this->addToEventAttendeeCountFromEventId($eventId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        $isCoordinator = 0;
                        if ($this->createUserInEventAttendee($eventId, $isCoordinator, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                            $this->addToEventAttendeeCountFromEventId($eventId);
                            return true;
                        } else {
                            return false;
                        }
                    }
                }else{
                    return false;
                }
            }
        }
    }

    public function cancelRsvpEvent($eventId, $isPrime, $userId,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId, $userPrimeId, $userAccountId, $userSubAccountType);
            $isDeleted = 1;
            if ($this->setIsDeletedFromEventAttendeeId($isDeleted, $eventAttendeeId)) {
                $this->removeEventAttendeeCountFromEventId($eventId);

                if ($this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
                    $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                    $isCoordinator = 0;
                    $isDeleted = 1;
                    $this->setIsCoordinatorFromEventAttendeeId($isCoordinator, $eventAttendeeId);
                    $this->setIsDeletedFromEventCoordinatorId($isDeleted, $eventCoordinatorId);
                }
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public function addEventCoordinator($eventAttendeeId, $userId,
                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $eventId = $this->getEventIdFromEventAttendeeId($eventAttendeeId);
            if ($this->getIsDeletedFromEventId($eventId) > 0) {
                return true;
            } else {
                $isPrime = 1;
                if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $oldEventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    $isDeleted = $this->getIsDeletedFromEventAttendeeId($oldEventAttendeeId);
                    if ($isDeleted > 0) {
                        return false;
                    } else {
                        if ($this->userExistsInEventCoordinator($oldEventAttendeeId)) {
                            $oldEventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($oldEventAttendeeId);
                            $isDeleted = $this->getIsDeletedFromEventCoordinatorId($oldEventCoordinatorId);
                            if ($isDeleted > 0) {
                                return false;
                            } else {
                                $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                                if ($isDeleted > 0) {
                                    return false;
                                } else {
                                    if ($this->getIsPrimeFromEventAttendeeId($eventAttendeeId) > 0) {
                                        if ($this->getIsCoordinatorFromEventAttendeeId($eventAttendeeId) > 0) {
                                            if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                                $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                                $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                                if ($isDeleted > 0) {
                                                    $isDeleted = 0;
                                                    if ($this->setIsDeletedFromEventCoordinatorId($isDeleted, $eventCoordinatorId)) {
                                                        $this->notifyEventCoordinatorCreation($eventId, $eventAttendeeId, $oldEventAttendeeId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType);
                                                        return true;
                                                    } else {
                                                        return false;
                                                    }
                                                } else {
                                                    return true;
                                                }
                                            } else {
                                                $isDeleted = 0;
                                                if ($this->createUserInEventCoordinator($isDeleted, $eventId, $eventAttendeeId)) {
                                                    $this->notifyEventCoordinatorCreation($eventId, $eventAttendeeId, $oldEventAttendeeId,
                                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                                    return true;
                                                } else {
                                                    return false;
                                                }
                                            }
                                        } else {
                                            $isCoordinator = 1;
                                            if ($this->setIsCoordinatorFromEventAttendeeId($isCoordinator, $eventAttendeeId)) {
                                                if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                                    $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                                    $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                                    if ($isDeleted > 0) {
                                                        $isDeleted = 0;
                                                        if ($this->setIsDeletedFromEventCoordinatorId($isDeleted, $eventCoordinatorId)) {
                                                            $this->notifyEventCoordinatorCreation($eventId, $eventAttendeeId, $oldEventAttendeeId,
                                                                $userPrimeId, $userAccountId, $userSubAccountType);
                                                            return true;
                                                        } else {
                                                            return false;
                                                        }
                                                    } else {
                                                        return true;
                                                    }
                                                } else {
                                                    $isDeleted = 0;
                                                    if ($this->createUserInEventCoordinator($isDeleted, $eventId, $eventAttendeeId)) {
                                                        $this->notifyEventCoordinatorCreation($eventId, $eventAttendeeId, $oldEventAttendeeId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType);
                                                        return true;
                                                    } else {
                                                        return false;
                                                    }
                                                }
                                            } else {
                                                return false;
                                            }
                                        }
                                    } else {
                                        return false;
                                    }
                                }
                            }
                        } else {
                            return false;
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

    public function removeEventCoordinator($eventAttendeeId, $userId, $userPrimeId,
                                           $userAccountId, $userSubAccountType)
    {
        try {
            $eventId = $this->getEventIdFromEventAttendeeId($eventAttendeeId);

            $isPrime = 1;
            if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                $userPrimeId, $userAccountId, $userSubAccountType)
            ) {
                $oldEventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $isDeleted = $this->getIsDeletedFromEventAttendeeId($oldEventAttendeeId);
                if ($isDeleted > 0) {
                    return false;
                } else {
                    if ($this->userExistsInEventCoordinator($oldEventAttendeeId)) {
                        $oldEventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($oldEventAttendeeId);
                        $isDeleted = $this->getIsDeletedFromEventCoordinatorId($oldEventCoordinatorId);
                        if ($isDeleted > 0) {
                            return false;
                        } else {
                            if ($this->getIsCoordinatorFromEventAttendeeId($eventAttendeeId) > 0) {
                                $isCoordinator = 0;
                                if ($this->setIsCoordinatorFromEventAttendeeId($isCoordinator, $eventAttendeeId)) {
                                    $isDeleted = 1;
                                    $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                    $this->setIsDeletedFromEventCoordinatorId($isDeleted, $eventCoordinatorId);
                                    $this->notifyEventCoordinatorOfRemoval($eventAttendeeId, $eventId,
                                        $oldEventAttendeeId, $userPrimeId, $userAccountId, $userSubAccountType);
                                    return true;
                                } else {
                                    return false;
                                }
                            } else {
                                return true;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfEventCoordinatorsAndAttendees($eventId, $isPrime, $userPrimeId,
                                                        $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();

            if ($isPrime > 0) {
                $eventListCanEdit = 0;
            } else {
                if ($this->userIsEventCoordinator($eventId, $userPrimeId,
                        $userAccountId, $userSubAccountType) > 0) {
                    $eventListCanEdit = 1;
                } else {
                    $eventListCanEdit = 0;
                }
            }

            $isDeleted = 0;
            $queryListOfEventCoordinatorsAndAttendees = "select event_attendee_id, user_id,
            is_prime, is_coordinator
            from event_attendees where event_id = $eventId
            and is_deleted = $isDeleted order by date_created asc;";
            $resultListOfEventCoordinatorsAndAttendees = mysqli_query($this->con,
                $queryListOfEventCoordinatorsAndAttendees);
            $responseListOfEventAttendees = array();
            while ($row = mysqli_fetch_array($resultListOfEventCoordinatorsAndAttendees)) {
                $eventAttendeeId = $row['event_attendee_id'];
                $eventUserId = $row['user_id'];
                $eventUserIsPrime = $row['is_prime'];
                $eventUserIsCoordinator = $row['is_coordinator'];

                $userIsOnline = $user->getUserOnlineFromUserId($eventUserId);
                if($userIsOnline > 0){
                    $userLastSeen = "Online";
                }else{
                    $userLastSeen = $user->getUserLastSeen($eventUserId);
                }


                if ($eventUserIsPrime > 0) {
                    $eventUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($eventAttendeeId);
                    $eventUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($eventAttendeeId);
                    $eventUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($eventAttendeeId);
                    $eventUserName = $user->getOfficialUserName($eventUserPrimeId, $eventUserAccountId,
                        $eventUserSubAccountType);

                    $eventUserHasImage = $user->getOfficialUserHasPic($eventUserPrimeId, $eventUserAccountId,
                        $eventUserSubAccountType);
                    if($eventUserHasImage > 0){
                        $eventUserImageLink = $user->getOfficialUserPic($eventUserPrimeId, $eventUserAccountId,
                            $eventUserSubAccountType);
                        $eventUserAbb = "";
                    }else{
                        $eventUserImageLink = "";
                        $eventUserAbb = $user->getOfficialUserAbb($eventUserPrimeId, $eventUserAccountId,
                            $eventUserSubAccountType);
                    }
                } else {
                    $eventUserPrimeId = 0;
                    $eventUserAccountId = 0;
                    $eventUserSubAccountType = "Guest";
                    $eventUserName = $user->getUserNameFromUserId($eventUserId);
                    $eventUserAbb = "";
                    $eventUserHasImage = 1;
                    $eventUserImageLink = $user->getGoogleProfilePicFromUserId($eventUserId);
                }

                array_push($responseListOfEventAttendees, array(
                    '1' => $eventAttendeeId,
                    '2' => $eventUserIsCoordinator,
                    '3' => $eventUserId,
                    '4' => $eventUserIsPrime,
                    '5' => $eventUserPrimeId,
                    '6' => $eventUserAccountId,
                    '7' => $eventUserSubAccountType,
                    '8' => $eventUserName,
                    '9' => $eventUserAbb,
                    'a' => $eventUserHasImage,
                    'b' => $eventUserImageLink,
                    'c' => $userIsOnline,
                    'd' => $eventListCanEdit,
                    'e' => $userLastSeen
                ));
            }
            if (isset($responseListOfEventAttendees)) {
                return $responseListOfEventAttendees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function individualEventDetails($eventId)
    {
        try {
            $club = new club();
            $queryListOfSchoolAndClubEvents = "select * from aya_events where event_id = $eventId;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        'event_id' => $eventId,
                        'event_type' => $eventType,
                        'event_start_date' => $eventStartDate,
                        'event_end_date' => $eventEndDate,
                        'event_title' => $eventTitle,
                        'event_location' => $eventLocation,
                        'event_short_description' => $eventShortDescription,
                        'event_description' => $eventDescription,
                        'event_has_image' => $eventHasImage,
                        'event_image_link' => $eventImageLink,
                        'event_abb' => $eventAbb,
                        'event_is_public' => $eventIsPublic,
                        'event_has_entry_fee' => $eventHasEntryFee,
                        'event_entry_fee' => $eventEntryFee,
                        'event_is_live' => $eventIsLive,
                        'event_is_expired' => $eventIsExpired,
                        'event_has_itinerary' => $eventHasItinerary,
                        'event_attendees_count' => $eventAttendeesCount,
                        'event_starts_in_time' => $eventStartsInTime,
                        'event_club_id' => $clubId,
                        'event_club_name' => $clubName
                    ));

                } else {

                    array_push($responseListOfSchoolAndClubEvents, array(
                        'event_id' => $eventId,
                        'event_type' => $eventType,
                        'event_start_date' => $eventStartDate,
                        'event_end_date' => $eventEndDate,
                        'event_title' => $eventTitle,
                        'event_location' => $eventLocation,
                        'event_short_description' => $eventShortDescription,
                        'event_description' => $eventDescription,
                        'event_has_image' => $eventHasImage,
                        'event_image_link' => $eventImageLink,
                        'event_abb' => $eventAbb,
                        'event_is_public' => $eventIsPublic,
                        'event_has_entry_fee' => $eventHasEntryFee,
                        'event_entry_fee' => $eventEntryFee,
                        'event_is_live' => $eventIsLive,
                        'event_is_expired' => $eventIsExpired,
                        'event_has_itinerary' => $eventHasItinerary,
                        'event_attendees_count' => $eventAttendeesCount,
                        'event_starts_in_time' => $eventStartsInTime
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {

                $json = array('list_of_events' => $responseListOfSchoolAndClubEvents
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

    public function listOfItineraryEvent($eventId, $isPrime, $userPrimeId,
                                         $userAccountId, $userSubAccountType)
    {
        /* check if can edit */
        try {
            $users = new user();

            $isDeleted = 0;
            if ($isPrime > 0) {
                $eventItineraryCanEdit = 0;
            } else {
                if ($this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType) > 0) {
                    $eventItineraryCanEdit = 1;
                } else {
                    $eventItineraryCanEdit = 0;
                }
            }

            $timeRightNow = getServerTimeComplete();
            $timeRightNow = strtotime($timeRightNow);
            $iterator = 1;

            $queryListOfEventItineraries = "select event_itinerary_id, title, description, start_time,
            end_time, has_entry_fee, entry_fee, has_image, image_link, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type, date_created
            from event_itineraries where event_id = $eventId 
            and is_deleted = $isDeleted order by start_time asc;";
            $resultListOfEventItineraries = mysqli_query($this->con, $queryListOfEventItineraries);
            $responseListOfEventItineraries = array();
            while ($row = mysqli_fetch_array($resultListOfEventItineraries)) {
                $eventItineraryId = $row['event_itinerary_id'];
                $eventItineraryTitle = $row['title'];
                $eventItineraryDescription = $row['description'];
                $eventItineraryHasEntryFee = $row['has_entry_fee'];
                $eventItineraryEntryFee = $row['entry_fee'];
                $eventItineraryHasImage = $row['has_image'];
                $eventItineraryImageLink = $row['image_link'];

                $eventItineraryStartTime = $row['start_time'];
                $eventItineraryEndTime = $row['end_time'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];

                $userName = $users->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $userHasImage = $users->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if($userHasImage > 0){
                    $userImageLink = $users->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $userAbb = "";
                }else{
                    $userImageLink = "";
                    $userAbb = $users->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                $dateCreated = getTimeAgo($dateCreated);

                $examStartTimeMicroSec = strtotime($eventItineraryStartTime);
                $examEndTimeMicroSec = strtotime($eventItineraryEndTime);

                if ($timeRightNow >= $examEndTimeMicroSec) {
                    $eventItineraryState = 2;
                } else {
                    if ($timeRightNow >= $examStartTimeMicroSec) {
                        $eventItineraryState = 1;
                    } else {
                        $eventItineraryState = 0;
                    }
                }

                if ($eventItineraryState == 0) {
                    /*Upcoming*/
                    $differenceInSeconds = $examStartTimeMicroSec - $timeRightNow;
                    $differenceInMilliSeconds = $differenceInSeconds * 1000;
                }else{
                    $differenceInMilliSeconds = 0;
                }

                $eventItineraryStartDate = new DateTime($eventItineraryStartTime);
                $eventItineraryStartDate = $eventItineraryStartDate->format('jS F l');

                $eventItineraryEndDate = new DateTime($eventItineraryEndTime);
                $eventItineraryEndDate = $eventItineraryEndDate->format('jS F l');

                $eventItineraryFrom = new DateTime($eventItineraryStartTime);
                $eventItineraryFrom = $eventItineraryFrom->format('g i a');

                $eventItineraryTo = new DateTime($eventItineraryEndTime);
                $eventItineraryTo = $eventItineraryTo->format('g i a');

                array_push($responseListOfEventItineraries, array(
                    '1' => $eventItineraryId,
                    '2' => $eventItineraryTitle,
                    '3' => $eventItineraryDescription,
                    '4' => $eventItineraryStartDate,
                    '5' => $eventItineraryEndDate,
                    '6' => $eventItineraryFrom,
                    '7' => $eventItineraryTo,
                    '8' => $eventItineraryHasEntryFee,
                    '9' => $eventItineraryEntryFee,
                    'a' => $eventItineraryHasImage,
                    'b' => $eventItineraryImageLink,
                    'c' => $differenceInMilliSeconds,
                    'd' => $eventItineraryState,
                    'e' => $dateCreated,
                    'f' => $iterator,
                    'g' => $userName,
                    'h' => $userHasImage,
                    'i' => $userImageLink,
                    'j' => $userAbb,
                    'k' => $createdByUserPrimeId,
                    'l' => $createdByUserAccountId,
                    'm' => $createdByUserSubAccountType,
                    'n' => $eventItineraryCanEdit
                ));
            }

            if (isset($responseListOfEventItineraries)) {
                return $responseListOfEventItineraries;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createItineraryEvent($eventId, $title, $description, $startTime, $endTime,
                                         $hasEntryFee, $entryFee, $hasImageLink, $imageLink,
                                         $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromEventId($eventId) > 0) {
                return true;
            } else {
                if ($this->getIsExpiredFromEventId($eventId) > 0) {
                    return false;
                } else {
                    if ($this->getIsLiveFromEventId($eventId) > 0) {
                        return false;
                    } else {
                        $isPrime = 1;
                        if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                            $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                            if ($isDeleted > 0) {
                                return false;
                            } else {
                                if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                    $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                    $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                    if ($isDeleted > 0) {
                                        return false;
                                    } else {
                                        $stmt = $this->con->prepare("INSERT INTO event_itineraries (event_id, title,description,start_time,end_time,has_entry_fee,
                                        entry_fee,has_image,image_link,five_minute_notification_sent,notification_sent,
                                        is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                                        created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                                        $dateCreated = getServerTimeComplete();
                                        $isDeleted = 0;
                                        $fiveMinuteNotification = 0;
                                        $notificationSent = 0;
                                        $stmt->bind_param("issssidisiiiiisss", $eventId, $title, $description, $startTime, $endTime, $hasEntryFee, $entryFee, $hasImageLink,
                                            $imageLink, $fiveMinuteNotification, $notificationSent, $isDeleted, $userPrimeId,
                                            $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
                                        // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                                        if ($stmt->execute()) {
                                            if ($this->getNumberOfAttendeesFromEventId($eventId) > 1) {
                                                $eventItineraryId = mysqli_insert_id($this->con);
                                                $this->notifyAttendeesOfEventItineraryAddition($eventId, $eventItineraryId, $eventAttendeeId, $userPrimeId);
                                            }
                                            $stmt->close();
                                            return true;
                                        } else {
                                            $stmt->close();
                                            return false;
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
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

    public function updateItineraryEvent($eventItineraryId, $title, $description, $startTime, $endTime,
                                         $hasEntryFee, $entryFee, $hasImageLink, $imageLink,
                                         $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);

            if ($this->getIsDeletedFromEventId($eventId) > 0) {
                return true;
            } else {
                if ($this->getIsExpiredFromEventId($eventId) > 0) {
                    return false;
                } else {
                    if ($this->getIsLiveFromEventId($eventId) > 0) {
                        return false;
                    } else {
                        $isPrime = 1;
                        if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                            $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                            if ($isDeleted > 0) {
                                return false;
                            } else {
                                if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                    $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                    $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                    if ($isDeleted > 0) {
                                        return false;
                                    } else {
                                        if ($this->getIsDeletedFromEventItineraryId($eventItineraryId) > 0) {
                                            return false;
                                        } else {
                                            $stmt = $this->con->prepare("UPDATE event_itineraries SET title = ?, description = ?, start_time = ?, end_time = ?, has_entry_fee = ?, entry_fee = ?, 
                                            has_image = ?,image_link = ?,date_modified = ? WHERE event_itineraries.event_itinerary_id = ?;");
                                            $dateModified = getServerTimeComplete();
                                            $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);
                                            $stmt->bind_param("ssssidissi", $title, $description, $startTime, $endTime, $hasEntryFee,
                                                $entryFee, $hasImageLink, $imageLink, $dateModified, $eventItineraryId);
                                            if ($stmt->execute()) {
                                                if ($this->getNumberOfAttendeesFromEventId($eventId) > 1) {
                                                    $this->notifyAttendeesOfEventItineraryUpdate($eventItineraryId, $eventAttendeeId,
                                                        $title, $description, $startTime, $endTime,
                                                        $hasEntryFee, $entryFee,
                                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                                }
                                                $stmt->close();
                                                return true;
                                            } else {
                                                $stmt->close();
                                                return false;
                                            }
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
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

    private function getNumberOfAttendeesFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_attendees_count FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventAttendeesCount);
                $stmt->fetch();
                $stmt->close();
                return $eventAttendeesCount;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsExpiredFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_expired FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($isExpired);
                $stmt->fetch();
                $stmt->close();
                return $isExpired;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromEventId($isDeleted, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET is_deleted = ?, date_modified = ? WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $eventId);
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

    private function getClubIdFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT club_id FROM club_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($clubId);
                $stmt->fetch();
                $stmt->close();
                return $clubId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userHasRsvpForEvent($eventId, $isPrime, $userId,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if($isPrime){
                $isPrime = 1;
                $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_prime_attendees WHERE event_id = ? AND user_prime_id = ? 
                AND user_account_id = ? AND user_sub_account_type = ?;");
                $stmt->bind_param("iiis", $eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                if($stmt->execute()){
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
                        $stmt->close();
                        $stmt->free_result();
                        $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        if ($this->getIsDeletedFromEventAttendeeId($eventAttendeeId) > 0) {
                            return false;
                        } else {
                            return true;
                        }
                    } else {
                        // user not existed
                        $stmt->close();
                        return false;
                    }
                }else{
                    $stmt->close();
                    return false;
                }
            }else{
                $isPrime = 0;
                $isDeleted = 0;
                $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_attendees WHERE event_id = ? AND user_id = ? 
                AND is_prime = ? AND is_deleted = ?;");
                $stmt->bind_param("iiii", $eventId, $userId, $isPrime, $isDeleted);
                if($stmt->execute()){
                    $stmt->store_result();
                    if ($stmt->num_rows > 0) {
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
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $isPrime = 1;

            $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                $userPrimeId, $userAccountId, $userSubAccountType);

            $stmt = $this->con->prepare("SELECT is_coordinator FROM event_attendees WHERE event_id = ? AND event_attendee_id = ?;");

            $stmt->bind_param("ii", $eventId, $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isCoordinator);
                $stmt->fetch();
                $stmt->close();
                return $isCoordinator;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getSchoolIdFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolId);
                $stmt->fetch();
                $stmt->close();
                return $schoolId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfEventsActiveFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfEvents = "select event_id from aya_events where school_id = $schoolId and 
            is_deleted = 0 and is_expired = 0;";
            $resultListOfEvents = mysqli_query($this->con, $queryListOfEvents);
            while ($row = mysqli_fetch_array($resultListOfEvents)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfEventsTotalFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $queryListOfEvents = "select event_id from aya_events where school_id = $schoolId and 
            is_deleted = 0;";
            $resultListOfEvents = mysqli_query($this->con, $queryListOfEvents);
            while ($row = mysqli_fetch_array($resultListOfEvents)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function guestUserHasRsvpForEvent($eventId, $userId)
    {
        try {
            $isDeleted = 0;
            $isPrime = 0;
            $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_attendees 
            WHERE event_id = ? AND user_id = ? AND is_deleted = ? AND is_prime = ?;");
            $stmt->bind_param("iiii", $eventId, $userId, $isDeleted, $isPrime);
            if($stmt->execute()){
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

    private function getEventAttendeeUserPrimeIdFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM event_prime_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($userPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $userPrimeId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventAttendeeUserAccountIdFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM event_prime_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($userAccountId);
                $stmt->fetch();
                $stmt->close();
                return $userAccountId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventAttendeeUserSubAccountTypeFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM event_prime_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($userSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userSubAccountType;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventIdFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_id FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventId);
                $stmt->fetch();
                $stmt->close();
                return $eventId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function deleteItineraryEvent($eventItineraryId, $userId,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);
            if ($this->getIsDeletedFromEventId($eventId) > 0) {
                return true;
            } else {
                if ($this->getIsExpiredFromEventId($eventId) > 0) {
                    return false;
                } else {
                    if ($this->getIsLiveFromEventId($eventId) > 0) {
                        return false;
                    } else {
                        $isPrime = 1;
                        if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                                $userPrimeId, $userAccountId, $userSubAccountType);
                            $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                            if ($isDeleted > 0) {
                                return false;
                            } else {
                                if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                    $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                    $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                    if ($isDeleted > 0) {
                                        return false;
                                    } else {
                                        if ($this->getIsDeletedFromEventItineraryId($eventItineraryId) > 0) {
                                            return false;
                                        } else {
                                            $isDeleted = 1;
                                            if ($this->setIsDeletedFromEventItineraryId($isDeleted, $eventItineraryId)) {
                                                $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);
                                                if ($this->getNumberOfAttendeesFromEventId($eventId) > 1) {
                                                    $this->notifyAttendeesOfEventItineraryDeleted($eventItineraryId, $eventId, $eventAttendeeId,
                                                        $userPrimeId, $userAccountId, $userSubAccountType);
                                                }
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        }
                                    }
                                } else {
                                    return false;
                                }
                            }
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

    private function setIsDeletedFromEventItineraryId($isDeleted, $eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_itineraries SET is_deleted = ?, date_modified = ? WHERE event_itineraries.event_itinerary_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $eventItineraryId);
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

    private function setIsDeletedFromEventImageId($isDeleted, $eventImageId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_images SET is_deleted = ?, date_modified = ? WHERE event_images.event_image_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $eventImageId);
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

    private function userExistsInEventAttendees($eventId, $isPrime, $userId,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_attendees WHERE event_id = ? AND user_id = ? 
            AND is_prime = ?;");
            $stmt->bind_param("iiis", $eventId, $userId, $isPrime);
            $stmt->execute();
            $stmt->store_result();

            if ($stmt->num_rows > 0) {
                $stmt->close();
                if ($isPrime > 0) {
                    $stmt->free_result();
                    $stmt = $this->con->prepare("SELECT event_prime_attendee_id FROM event_prime_attendees WHERE event_id = ? AND user_prime_id = ? 
                    AND user_account_id = ? AND user_sub_account_type = ?;");
                    $stmt->bind_param("iiis", $eventId, $userPrimeId, $userAccountId, $userSubAccountType);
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
                } else {
                    return true;
                }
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

    private function getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_attendees WHERE event_id = ? AND user_id = ? 
            AND is_prime = ?;");
            $stmt->bind_param("iiis", $eventId, $userId, $isPrime);
            if ($stmt->execute()) {
                $stmt->bind_result($eventAttendeeId);
                $stmt->fetch();
                $stmt->close();
                if ($isPrime > 0) {
                    $stmt->free_result();
                    $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_prime_attendees WHERE event_id = ? AND user_prime_id = ? 
                    AND user_account_id = ? AND user_sub_account_type = ?;");
                    $stmt->bind_param("iiis", $eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    if ($stmt->execute()) {
                        $stmt->bind_result($eventAttendeeId);
                        $stmt->fetch();
                        $stmt->close();
                        return $eventAttendeeId;
                    } else {
                        return NULL;
                    }
                } else {
                    return $eventAttendeeId;
                }
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromEventAttendeeId($isDeleted, $eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_attendees SET is_deleted = ?, date_modified = ? WHERE event_attendees.event_attendee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $eventAttendeeId);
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

    private function addToEventAttendeeCountFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET event_attendees_count = (event_attendees_count + 1),date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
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

    private function createUserInEventAttendee($eventId, $isCoordinator, $isPrime, $userId,
                                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("INSERT INTO event_attendees (event_id, user_id,is_prime,is_deleted,is_coordinator,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?)");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("iiiiiss", $eventId, $userId, $isPrime, $isDeleted, $isCoordinator, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $eventAttendeeId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($isPrime > 0) {
                    $stmt = $this->con->prepare("INSERT INTO event_prime_attendees (event_id,event_attendee_id,user_prime_id,
                    user_account_id,user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?)");
                    $dateCreated = getServerTimeComplete();
                    $stmt->bind_param("iiiisss", $eventId, $userId, $eventAttendeeId, $userPrimeId, $userAccountId, $userSubAccountType
                        , $dateCreated, $dateCreated);
                    $stmt->execute();
                    $stmt->close();
                    return true;
                } else {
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

    private function removeEventAttendeeCountFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET event_attendees_count = (event_attendees_count - 1),date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_coordinator_id FROM event_coordinators WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventCoordinatorId);
                $stmt->fetch();
                $stmt->close();
                return $eventCoordinatorId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsCoordinatorFromEventAttendeeId($isCoordinator, $eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_attendees SET is_coordinator = ?, date_modified = ? 
            WHERE event_attendees.event_attendee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isCoordinator, $dateModified, $eventAttendeeId);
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

    private function setIsDeletedFromEventCoordinatorId($isDeleted, $eventCoordinatorId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_coordinators SET is_deleted = ?, date_modified = ? 
            WHERE event_coordinators.event_coordinator_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $eventCoordinatorId);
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

    private function getIsPrimeFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_prime FROM event_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPrime);
                $stmt->fetch();
                $stmt->close();
                return $isPrime;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userExistsInEventCoordinator($eventAttendeeId)
    {
        $stmt = $this->con->prepare("SELECT event_coordinator_id FROM event_coordinators WHERE event_attendee_id = ?;");
        $stmt->bind_param("i", $eventAttendeeId);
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

    private function getEventIdFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_id FROM event_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventId);
                $stmt->fetch();
                $stmt->close();
                return $eventId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createUserInEventCoordinator($isDeleted, $eventId, $eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO event_coordinators (event_id, event_attendee_id, is_deleted,
            date_created,date_modified) VALUES (?,?,?,?,?)");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiss", $eventId, $eventAttendeeId, $isDeleted, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            $stmt->execute();
            $stmt->close();
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolClubFutureEvents($schoolId, $isPrime, $userId,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* Club and school events */
        try {
            $club = new club();
            $school = new school();
            $event = new event();

            $timeRightNow = getServerTimeComplete();

            $isExpired = 0;
            $isDeleted = 0;

            $queryListOfSchoolAndClubEvents = "select event_id, event_type, event_start_date, event_end_date,
            event_title, event_location, event_short_description, event_description, event_has_image, event_image_link, 
            event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired, has_itinerary, event_attendees_count 
            from aya_events where school_id = $schoolId and is_deleted = $isDeleted
            and is_expired = $isExpired order by event_start_date asc;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getInTime($eventStartDate);

                $startTime = strtotime($eventStartDate);
                $rightNow = strtotime($timeRightNow);

                $startTimeMilli = $startTime - $rightNow;
                $startTimeMilli = $startTimeMilli*1000;

                $eventStartDate = new DateTime($eventStartDate);
                $eventStartDate = $eventStartDate->format('g i a, jS F l');

                $eventEndDate = new DateTime($eventEndDate);
                $eventEndDate = $eventEndDate->format('g i a, jS F l');

                if($eventHasEntryFee > 0){
                    $eventEntryFee = $eventEntryFee." ₹";
                }else{
                    $eventEntryFee = "Free";
                }

                if($eventHasItinerary > 0){
                    $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                }else{
                    $eventNumberOfItineraries = 0;
                }

                if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType)){
                    $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                        $isAdmin = 1;
                    }else{
                        $isAdmin = 0;
                    }
                }else{
                    $isAdmin = 0;
                }

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $clubHasImage = $club->getHasImageFromClubId($clubId);
                    if($clubHasImage > 0){
                        $clubImageLink = $club->getImageLinkFromClubId($clubId);
                        $clubAbb = $club->getClubAbbFromClubId($clubId);
                    }else{
                        $clubImageLink = "";
                        $clubAbb = $club->getClubAbbFromClubId($clubId);
                    }

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => (int) $eventId, // event_id
                        '2' => 1, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => (int) $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => (int) $clubHasImage, // event_has_image
                        'a' => $clubImageLink, // event_image_link
                        'b' => $clubAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => (int) $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => (int) $eventIsLive, // event_is_live
                        'j' => (int) $eventIsExpired, // event_is_expired

                        'k' => (int) $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => (int) $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => (int) $startTimeMilli, // event_start_time_milliseconds

                        'p' => (int) $clubId, // event_creator_id
                        'q' => $clubName, // event_creator_name
                        'r' => "",
                        's' => (int) $isAdmin
                    ));
                } else {
                    $isPrime = true;

                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                    if($schoolHasImage > 0){
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    }else{
                        $schoolImageLink = "";
                    }

                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => (int) $eventId, // event_id
                        '2' => 0, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => (int) $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => (int) $schoolHasImage, // event_has_image
                        'a' => $schoolImageLink, // event_image_link
                        'b' => $schoolAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => (int) $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => (int) $eventIsLive, // event_is_live
                        'j' => (int) $eventIsExpired, // event_is_expired

                        'k' => (int) $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => (int) $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => (int) $startTimeMilli, // event_start_time_milliseconds

                        'p' => (int) $schoolId, // event_creator_id
                        'q' => $schoolTitle, // event_creator_name
                        'r' => "",
                        's' => (int) $isAdmin
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolClubPastEvents($schoolId, $isPrime, $userId,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $club = new club();
            $school = new school();
            $event = new event();

            $isExpired = 1;
            $isDeleted = 0;

            $queryListOfSchoolAndClubEvents = "select event_id, event_type, event_start_date, event_end_date,
            event_title, event_location, event_short_description, event_description, event_has_image, event_image_link, 
            event_abb, is_public, has_entry_fee, entry_fee, is_live, is_expired, has_itinerary, event_attendees_count 
            from aya_events where school_id = $schoolId and is_deleted = $isDeleted
            and is_expired = $isExpired order by event_start_date asc;";
            $resultListOfSchoolAndClubEvents = mysqli_query($this->con, $queryListOfSchoolAndClubEvents);
            $responseListOfSchoolAndClubEvents = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolAndClubEvents)) {
                $eventId = $row['event_id'];
                $eventType = $row['event_type'];
                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];
                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventShortDescription = $row['event_short_description'];
                $eventDescription = $row['event_description'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventAbb = $row['event_abb'];
                $eventIsPublic = $row['is_public'];
                $eventHasEntryFee = $row['has_entry_fee'];
                $eventEntryFee = $row['entry_fee'];
                $eventIsLive = $row['is_live'];
                $eventIsExpired = $row['is_expired'];
                $eventHasItinerary = $row['has_itinerary'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $eventStartsInTime = getTimeAgo($eventStartDate);

                $startTimeMilli = 0;

                $eventStartDate = new DateTime($eventStartDate);
                $eventStartDate = $eventStartDate->format('g i a, jS F l');

                $eventEndDate = new DateTime($eventEndDate);
                $eventEndDate = $eventEndDate->format('g i a, jS F l');

                if($eventHasEntryFee > 0){
                    $eventEntryFee = $eventEntryFee." ₹";
                }else{
                    $eventEntryFee = "Free";
                }

                if($eventHasItinerary > 0){
                    $eventNumberOfItineraries = $this->getNumberOfItinerariesFromEventId($eventId);
                }else{
                    $eventNumberOfItineraries = 0;
                }

                if($event->userExistsInEventAttendees($eventId,$isPrime, $userId,
                    $userPrimeId, $userAccountId, $userSubAccountType)){
                    $eventAttendeeId = $event->getEventAttendeeIdFromUserDetails($eventId,$isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    if($event->getIsCoordinatorFromEventAttendeeId($eventAttendeeId)){
                        $isAdmin = 1;
                    }else{
                        $isAdmin = 0;
                    }
                }else{
                    $isAdmin = 0;
                }

                if (strcasecmp($eventType, 'club') == 0) {
                    $clubId = $this->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);

                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $clubHasImage = $club->getHasImageFromClubId($clubId);
                    if($clubHasImage > 0){
                        $clubImageLink = $club->getImageLinkFromClubId($clubId);
                        $clubAbb = $club->getClubAbbFromClubId($clubId);
                    }else{
                        $clubImageLink = "";
                        $clubAbb = $club->getClubAbbFromClubId($clubId);
                    }

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => (int) $eventId, // event_id
                        '2' => 1, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => (int) $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => (int) $clubHasImage, // event_has_image
                        'a' => $clubImageLink, // event_image_link
                        'b' => $clubAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => (int) $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => (int) $eventIsLive, // event_is_live
                        'j' => (int) $eventIsExpired, // event_is_expired

                        'k' => (int) $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => (int) $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => (int) $startTimeMilli, // event_start_time_milliseconds

                        'p' => (int) $clubId, // event_creator_id
                        'q' => $clubName, // event_creator_name
                        'r' => "",
                        's' => (int) $isAdmin
                    ));
                } else {
                    $isPrime = true;

                    $userHasRsvpForEvent = $this->userHasRsvpForEvent($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType);

                    if($userHasRsvpForEvent){
                        $userHasRsvpForEvent = 1;
                    }else{
                        $userHasRsvpForEvent = 0;
                    }

                    if ($userHasRsvpForEvent > 0) {
                        $userIsEventCoordinator = $this->userIsEventCoordinator($eventId, $userPrimeId, $userAccountId, $userSubAccountType);
                    } else {
                        $userIsEventCoordinator = 0;
                    }

                    $schoolHasImage =  $school->getPrimeSchoolHasImage($schoolId);
                    if($schoolHasImage > 0){
                        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    }else{
                        $schoolImageLink = "";
                    }

                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                    array_push($responseListOfSchoolAndClubEvents, array(
                        '1' => (int) $eventId, // event_id
                        '2' => 0, // is_club_event
                        '3' => $eventStartDate, // event_start_date
                        '4' => $eventEndDate, // event_end_date

                        '5' => $eventTitle, // event_title
                        '6' => (int) $eventHasImage, // event_has_title_image
                        '7' => $eventImageLink, // event_title_image_link
                        '8' => $eventAbb, // event_title_abb

                        '9' => (int) $schoolHasImage, // event_has_image
                        'a' => $schoolImageLink, // event_image_link
                        'b' => $schoolAbb, // event_abb

                        'c' => $eventLocation, // event_location
                        'd' => $eventShortDescription, // event_short_description
                        'e' => $eventDescription, // event_description

                        'f' => (int) $eventIsPublic, // event_is_public
                        'g' => $eventEntryFee, // event_entry_fee
                        'h' => $eventNumberOfItineraries, // event_number_of_itineraries

                        'i' => (int) $eventIsLive, // event_is_live
                        'j' => (int) $eventIsExpired, // event_is_expired

                        'k' => (int) $userHasRsvpForEvent, // event_user_has_rsvp
                        'l' => $eventAttendeesCount, // event_attendees_count

                        'm' => $eventStartsInTime, // event_time_stamp

                        'n' => (int) $userIsEventCoordinator, // event_user_is_event_coordinator
                        'o' => (int) $startTimeMilli, // event_start_time_milliseconds

                        'p' => (int) $schoolId, // event_creator_id
                        'q' => $schoolTitle, // event_creator_name
                        'r' => "",
                        's' => (int) $isAdmin
                    ));
                }
            }

            if (isset($responseListOfSchoolAndClubEvents)) {
                return $responseListOfSchoolAndClubEvents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getEventAttendeeIdFromEventCoordinatorId($eventCoordinatorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_attendee_id FROM event_coordinators WHERE event_coordinator_id = ?;");
            $stmt->bind_param("i", $eventCoordinatorId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventAttendeeId);
                $stmt->fetch();
                $stmt->close();
                return $eventAttendeeId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsLiveFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_live FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($isLive);
                $stmt->fetch();
                $stmt->close();
                return $isLive;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEventTitleFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_title FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventTitle);
                $stmt->fetch();
                $stmt->close();
                return $eventTitle;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getShortDescriptionFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_short_description FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventShortDescription);
                $stmt->fetch();
                $stmt->close();
                return $eventShortDescription;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventStartDateFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_start_date FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventStartDate);
                $stmt->fetch();
                $stmt->close();
                return $eventStartDate;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventEndDateFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_end_date FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventEndDate);
                $stmt->fetch();
                $stmt->close();
                return $eventEndDate;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventLocationFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_location FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventLocation);
                $stmt->fetch();
                $stmt->close();
                return $eventLocation;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsPublicFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_public FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPublic);
                $stmt->fetch();
                $stmt->close();
                return $isPublic;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasEntryFeeFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_entry_fee FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasEntryFee);
                $stmt->fetch();
                $stmt->close();
                return $hasEntryFee;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEntryFeeFromEventId($eventId)
    {
        try {
            $stmt = $this->con->prepare("SELECT entry_fee FROM aya_events WHERE event_id = ?;");
            $stmt->bind_param("i", $eventId);
            if ($stmt->execute()) {
                $stmt->bind_result($entryFee);
                $stmt->fetch();
                $stmt->close();
                return $entryFee;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM event_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEventCoordinatorId($eventCoordinatorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM event_coordinators WHERE event_coordinator_id = ?;");
            $stmt->bind_param("i", $eventCoordinatorId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEventIdFromEventImageId($eventImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT event_id FROM event_images WHERE event_image_id = ?;");
            $stmt->bind_param("i", $eventImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($eventId);
                $stmt->fetch();
                $stmt->close();
                return $eventId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromEventImageId($eventImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM event_images WHERE event_image_id = ?;");
            $stmt->bind_param("i", $eventImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsCoordinatorFromEventAttendeeId($eventAttendeeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_coordinator FROM event_attendees WHERE event_attendee_id = ?;");
            $stmt->bind_param("i", $eventAttendeeId);
            if ($stmt->execute()) {
                $stmt->bind_result($isCoordinator);
                $stmt->fetch();
                $stmt->close();
                return $isCoordinator;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsExpiredFromEventId($isExpired, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET is_expired = ?, date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isExpired, $dateModified, $eventId);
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

    private function setEventEndNotificationSentFromEventId($eventEndNotificationSent, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET event_end_notification_sent = ?, date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $eventEndNotificationSent, $dateModified, $eventId);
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

    private function setOneDayNotificationSentFromEventId($oneDayNotificationSent, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET one_day_notification_sent = ?, date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $oneDayNotificationSent, $dateModified, $eventId);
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

    private function setOneHourNotificationSentFromEventId($oneHourNotificationSent, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET one_hour_notification_sent = ?, date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $oneHourNotificationSent, $dateModified, $eventId);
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

    private function setIsLiveFromEventId($isLive, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET is_live = ?, date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isLive, $dateModified, $eventId);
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

    private function setEventStartNotificationSentFromEventId($eventStartNotificationSent, $eventId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE aya_events SET event_start_notification_sent = ?, date_modified = ? 
            WHERE aya_events.event_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $eventStartNotificationSent, $dateModified, $eventId);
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

    private function setFiveMinuteNotificationSentFromEventItineraryId($fiveMinuteNotificationSent, $eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_itineraries SET five_minute_notification_sent = ?, date_modified = ? 
            WHERE event_itineraries.event_itinerary_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $fiveMinuteNotificationSent, $dateModified, $eventItineraryId);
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

    private function setNotificationSentFromEventItineraryId($notificationSent, $eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE event_itineraries SET notification_sent = ?, date_modified = ? 
            WHERE event_itineraries.event_itinerary_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $notificationSent, $dateModified, $eventItineraryId);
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

    public function notificationManagerEvents()
    {
        $subscription = new subscription();
        $school = new school();

        $isDeleted = 0;
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {

                /*Check event is expired*/
                $isExpired = 0;
                $isLive = 1;
                $isDeleted = 0;
                $oneHourNotificationSent = 1;
                $oneDayNotificationSent = 1;
                $eventStartNotificationSent = 1;
                $eventEndNotificationSent = 0;

                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');

                $queryListOfSchoolEvents = "select event_id, event_start_date, event_end_date, event_title, 
                event_location, event_short_description, has_entry_fee, entry_fee from aya_events where is_deleted = $isDeleted and 
                is_expired = $isExpired and school_id = $schoolId and event_end_date <= '$timeRightNow' and 
                is_live = $isLive and one_hour_notification_sent = $oneHourNotificationSent and 
                one_day_notification_sent = $oneDayNotificationSent and event_start_notification_sent = $eventStartNotificationSent
                and event_end_notification_sent = $eventEndNotificationSent;";
                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventStartDate = $row['event_start_date'];
                    $eventEndDate = $row['event_end_date'];
                    $eventTitle = $row['event_title'];
                    $eventLocation = $row['event_location'];
                    $eventShortDescription = $row['event_short_description'];
                    $eventHasEntryFee = $row['has_entry_fee'];
                    $eventEntryFee = $row['entry_fee'];

                    $isExpired = 1;
                    if ($this->setIsExpiredFromEventId($isExpired, $eventId)) {
                        $eventEndNotificationSent = 1;
                        $this->setEventEndNotificationSentFromEventId($eventEndNotificationSent, $eventId);
                        $this->notifyAttendeesOfEventExpired($schoolId, $schoolTitle, $eventId, $eventStartDate,
                            $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                            $eventHasEntryFee, $eventEntryFee);
                    }
                }

                /*Event less than a day*/
                $isExpired = 0;
                $isLive = 0;
                $isDeleted = 0;
                $oneHourNotificationSent = 0;
                $oneDayNotificationSent = 0;
                $eventStartNotificationSent = 0;
                $eventEndNotificationSent = 0;

                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow->modify('+1 day');
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');

                $queryListOfSchoolEvents = "select event_id, event_start_date, event_end_date, event_title, event_location,
                event_short_description, has_entry_fee, entry_fee from aya_events where is_deleted = $isDeleted and 
                is_expired = $isExpired and school_id = $schoolId and event_start_date <= '$timeRightNow' and 
                is_live = $isLive and one_hour_notification_sent = $oneHourNotificationSent and 
                one_day_notification_sent = $oneDayNotificationSent and event_start_notification_sent = $eventStartNotificationSent
                and event_end_notification_sent = $eventEndNotificationSent;";
                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventStartDate = $row['event_start_date'];
                    $eventEndDate = $row['event_end_date'];
                    $eventTitle = $row['event_title'];
                    $eventLocation = $row['event_location'];
                    $eventShortDescription = $row['event_short_description'];
                    $eventHasEntryFee = $row['has_entry_fee'];
                    $eventEntryFee = $row['entry_fee'];

                    $oneDayNotificationSent = 1;
                    if ($this->setOneDayNotificationSentFromEventId($oneDayNotificationSent, $eventId)) {
                        $this->notifyAttendeesOfEventOneDayNotificationSent($schoolId, $schoolTitle, $eventId, $eventStartDate,
                            $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                            $eventHasEntryFee, $eventEntryFee);
                    }
                }


                /*Event less than an hour*/
                $isExpired = 0;
                $isLive = 0;
                $isDeleted = 0;
                $oneHourNotificationSent = 0;
                $oneDayNotificationSent = 1;
                $eventStartNotificationSent = 0;
                $eventEndNotificationSent = 0;

                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow->modify('+1 hour');
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');
                //$timeRightNow = date_format($timeRightNow, "Y-m-d H:i:s.u");

                $queryListOfSchoolEvents = "select event_id, event_start_date, event_end_date, event_title, 
                event_location, event_short_description, has_entry_fee, entry_fee from aya_events where is_deleted = $isDeleted and 
                is_expired = $isExpired and school_id = $schoolId and event_start_date <= '$timeRightNow' and 
                is_live = $isLive and one_hour_notification_sent = $oneHourNotificationSent and 
                one_day_notification_sent = $oneDayNotificationSent and event_start_notification_sent = $eventStartNotificationSent
                and event_end_notification_sent = $eventEndNotificationSent;";
                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventStartDate = $row['event_start_date'];
                    $eventEndDate = $row['event_end_date'];
                    $eventTitle = $row['event_title'];
                    $eventLocation = $row['event_location'];
                    $eventShortDescription = $row['event_short_description'];
                    $eventHasEntryFee = $row['has_entry_fee'];
                    $eventEntryFee = $row['entry_fee'];

                    $oneHourNotificationSent = 1;
                    if ($this->setOneHourNotificationSentFromEventId($oneHourNotificationSent, $eventId)) {
                        $this->notifyAttendeesOfEventOneHourNotificationSent($schoolId, $schoolTitle, $eventId, $eventStartDate,
                            $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                            $eventHasEntryFee, $eventEntryFee);
                    }
                }


                /*Event is live*/
                $isExpired = 0;
                $isLive = 0;
                $isDeleted = 0;
                $oneHourNotificationSent = 1;
                $oneDayNotificationSent = 1;
                $eventStartNotificationSent = 0;
                $eventEndNotificationSent = 0;

                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');

                $queryListOfSchoolEvents = "select event_id, event_start_date, event_end_date, event_title, event_location,
                event_short_description, has_entry_fee, entry_fee from aya_events where is_deleted = $isDeleted and 
                is_expired = $isExpired and school_id = $schoolId and event_start_date <= '$timeRightNow' and 
                is_live = $isLive and one_hour_notification_sent = $oneHourNotificationSent and 
                one_day_notification_sent = $oneDayNotificationSent and event_start_notification_sent = $eventStartNotificationSent
                and event_end_notification_sent = $eventEndNotificationSent;";
                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventStartDate = $row['event_start_date'];
                    $eventEndDate = $row['event_end_date'];
                    $eventTitle = $row['event_title'];
                    $eventLocation = $row['event_location'];
                    $eventShortDescription = $row['event_short_description'];
                    $eventHasEntryFee = $row['has_entry_fee'];
                    $eventEntryFee = $row['entry_fee'];

                    $eventStartNotificationSent = 1;
                    $isLive = 1;
                    if ($this->setIsLiveFromEventId($isLive, $eventId)) {
                        if ($this->setEventStartNotificationSentFromEventId($eventStartNotificationSent, $eventId)) {
                            $this->notifyAttendeesOfEventLiveNotificationSent($schoolId, $schoolTitle, $eventId, $eventStartDate,
                                $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                                $eventHasEntryFee, $eventEntryFee);
                        }
                    }
                }


                /*Event itinerary */

                $isLive = 1;
                $isDeleted = 0;
                $oneHourNotificationSent = 1;
                $oneDayNotificationSent = 1;
                $eventStartNotificationSent = 1;

                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');

                $fiveMinutes = getServerTimeComplete();
                $fiveMinutes = new DateTime($fiveMinutes);
                $fiveMinutes->modify('+5 mins');
                $fiveMinutes = $fiveMinutes->format('Y-m-d H:i:s.u');

                //$fiveMinutes = date_format($fiveMinutes, "Y-m-d H:i:s.u");

                $queryListOfSchoolEvents = "select event_id, event_title, has_itinerary from aya_events where is_deleted = $isDeleted and 
                school_id = $schoolId and event_start_date <= '$timeRightNow' and 
                is_live = $isLive and one_hour_notification_sent = $oneHourNotificationSent and 
                one_day_notification_sent = $oneDayNotificationSent and event_start_notification_sent = $eventStartNotificationSent;";
                $resultListOfSchoolEvents = mysqli_query($this->con, $queryListOfSchoolEvents);
                while ($row = mysqli_fetch_array($resultListOfSchoolEvents)) {
                    $eventId = $row['event_id'];
                    $eventTitle = $row['event_title'];
                    $eventHasItinerary = $row['has_itinerary'];

                    if ($eventHasItinerary > 0) {
                        /*Event itinerary 5 min*/
                        $isDeleted = 0;
                        $fiveMinuteNotificationSent = 0;
                        $notificationSent = 0;
                        $queryListOfEventItineraries = "select event_itinerary_id, title, description, start_time, end_time,
                        has_entry_fee, entry_fee from event_itineraries where event_id = $eventId and is_deleted = $isDeleted 
                        and start_time >= '$fiveMinutes' and five_minute_notification_sent = $fiveMinuteNotificationSent 
                        and notification_sent = $notificationSent order by date_created desc;";
                        $resultListOfEventItineraries = mysqli_query($this->con, $queryListOfEventItineraries);
                        while ($row = mysqli_fetch_array($resultListOfEventItineraries)) {
                            $eventItineraryId = $row['event_itinerary_id'];
                            $eventItineraryTitle = $row['title'];
                            $eventItineraryDescription = $row['description'];
                            $eventItineraryStartTime = $row['start_time'];
                            $eventItineraryEndTime = $row['end_time'];
                            $eventItineraryHasEntryFee = $row['has_entry_fee'];
                            $eventItineraryEntryFee = $row['entry_fee'];

                            $fiveMinuteNotificationSent = 1;
                            if ($this->setFiveMinuteNotificationSentFromEventItineraryId($fiveMinuteNotificationSent, $eventItineraryId)) {
                                $this->notifyAttendeesOfEventItineraryFiveMinutesLeft($schoolId, $schoolTitle, $eventId, $eventTitle, $eventItineraryTitle,
                                    $eventItineraryDescription, $eventItineraryStartTime, $eventItineraryEndTime,
                                    $eventItineraryHasEntryFee, $eventItineraryEntryFee);
                            }
                        }

                        /*Event itinerary start min*/
                        $isDeleted = 0;
                        $fiveMinuteNotificationSent = 1;
                        $notificationSent = 0;
                        $queryListOfEventItineraries = "select event_itinerary_id, title, description, start_time, end_time,
                        has_entry_fee, entry_fee from event_itineraries where event_id = $eventId and is_deleted = $isDeleted 
                        and start_time <= '$timeRightNow' and five_minute_notification_sent = $fiveMinuteNotificationSent 
                        and notification_sent = $notificationSent order by date_created desc;";
                        $resultListOfEventItineraries = mysqli_query($this->con, $queryListOfEventItineraries);
                        while ($row = mysqli_fetch_array($resultListOfEventItineraries)) {
                            $eventItineraryId = $row['event_itinerary_id'];
                            $eventItineraryTitle = $row['title'];
                            $eventItineraryDescription = $row['description'];
                            $eventItineraryStartTime = $row['start_time'];
                            $eventItineraryEndTime = $row['end_time'];
                            $eventItineraryHasEntryFee = $row['has_entry_fee'];
                            $eventItineraryEntryFee = $row['entry_fee'];

                            $notificationSent = 1;
                            if ($this->setNotificationSentFromEventItineraryId($notificationSent, $eventItineraryId)) {
                                $this->notifyAttendeesOfEventItineraryStart($schoolId, $schoolTitle, $eventId, $eventTitle, $eventItineraryTitle,
                                    $eventItineraryDescription, $eventItineraryStartTime, $eventItineraryEndTime,
                                    $eventItineraryHasEntryFee, $eventItineraryEntryFee);
                            }
                        }
                    }
                }
            }
        }
    }

    private function notifyAttendeesOfEventCanceled($eventId, $eventAttendeeId, $userPrimeId,
                                                    $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();

            $isDeleted = 0;
            $eventTitle = $this->getEventTitleFromEventId($eventId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_cancelled";

            $eventAttendeeUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $eventAttendeeUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($eventAttendeeUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $eventAttendeeUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = $eventTitle . " - Event has been cancelled !";
            $contentText = $eventAttendeeUserName . " has cancelled the event '" . $eventTitle . "'.";

            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else {
                    $userId = $row['user_id'];
                    $userIsPrime = $row['is_prime'];

                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEventCoordinatorOfRemoval($eventAttendeeId, $eventId,
                                                     $oldEventAttendeeId, $userPrimeId, $userAccountId,
                                                     $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();

            $isDeleted = 0;
            $eventTitle = $this->getEventTitleFromEventId($eventId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_coordinator_removed";

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $removedEventAttendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($eventAttendeeId);
            $removedEventAttendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($eventAttendeeId);
            $removedEventAttendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($eventAttendeeId);

            $removedEventAttendeeUserHasImage = $user->getOfficialUserHasPic($removedEventAttendeeUserPrimeId, $removedEventAttendeeUserAccountId,
                $removedEventAttendeeUserSubAccountType);
            $removedEventAttendeeUserImageLink = $user->getOfficialUserPic($removedEventAttendeeUserPrimeId, $removedEventAttendeeUserAccountId,
                $removedEventAttendeeUserSubAccountType);
            $removedEventAttendeeUserName = $user->getOfficialUserName($removedEventAttendeeUserPrimeId, $removedEventAttendeeUserAccountId,
                $removedEventAttendeeUserSubAccountType);

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($removedEventAttendeeUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $removedEventAttendeeUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = $eventTitle . " - Event coordinator removed !";
            $contentText = $eventAttendeeUserName . " has removed " . $removedEventAttendeeUserName . "as a coordinator in the event '" . $eventTitle . "'.";

            $contentTitleTypeA = $eventTitle . " - Event coordinator removed !";
            $contentTextTypeA = $eventAttendeeUserName . " has removed you from being as a coordinator in the event '" . $eventTitle . "'.";

            $isCoordinator = 1;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId and is_coordinator = $isCoordinator;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($oldEventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                } else {
                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyEvent($eventId, $userId, $userPrimeId,
                                $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getIsDeletedFromEventId($eventId) > 0) {
                return true;
            } else {
                if ($this->getIsExpiredFromEventId($eventId) > 0) {
                    return false;
                } else {
                    $isPrime = 1;
                    if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                        if ($isDeleted > 0) {
                            return false;
                        } else {
                            if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                if ($isDeleted > 0) {
                                    return false;
                                } else {
                                    $user = new user();
                                    $school = new school();
                                    $lines = array();

                                    $eventTitle = $this->getEventTitleFromEventId($eventId);
                                    $eventDescription = $this->getShortDescriptionFromEventId($eventId);

                                    $eventStartDate = $this->getEventStartDateFromEventId($eventId);
                                    $eventStartDate = new DateTime($eventStartDate);
                                    $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

                                    $eventEndDate = $this->getEventEndDateFromEventId($eventId);
                                    $eventEndDate = new DateTime($eventEndDate);
                                    $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

                                    $eventLocation = $this->getEventLocationFromEventId($eventId);

                                    $isPublic = $this->getIsPublicFromEventId($eventId);
                                    if ($isPublic > 0) {
                                        $isPublic = "Yes";
                                    } else {
                                        $isPublic = "No";
                                    }

                                    $hasEntryFee = $this->getHasEntryFeeFromEventId($eventId);
                                    if ($hasEntryFee) {
                                        $entryFee = $this->getEntryFeeFromEventId($eventId);
                                    } else {
                                        $entryFee = "Free";
                                    }

                                    $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
                                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                                    $typeId = "event_notification";

                                    $hasLargeIcon = false;
                                    $largeIconLink = "";

                                    $contentTitle = $eventTitle . " - Event notification !";
                                    $contentText = "Event starts at " . $eventStartDate . " and is till " . $eventEndDate . ". Event will be held at " . $eventLocation . ". Entry fee is " . $entryFee;

                                    $lines[0] = "Event - " . $eventTitle;
                                    $lines[1] = "Start time - " . $eventStartDate;
                                    $lines[2] = "End time - " . $eventEndDate;
                                    $lines[3] = "Location - " . $eventLocation;
                                    $lines[4] = "Description - " . $eventDescription;
                                    $lines[4] = "Open for general public - " . $isPublic;
                                    $lines[4] = "Entry fee - " . $entryFee;

                                    $isDeleted = 0;
                                    $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
                                    where is_deleted = $isDeleted and event_id = $eventId;";
                                    $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
                                    while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                                        $attendeeEventAttendeeId = $row['event_attendee_id'];
                                        $userId = $row['user_id'];
                                        $userIsPrime = $row['is_prime'];

                                        if ($userIsPrime > 0) {
                                            $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                                            $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                                            $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                                            $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                                $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                                $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                                        } else {
                                            $attendeeUserPrimeId = 0;
                                            $attendeeUserAccountId = 0;
                                            $attendeeUserSubAccountType = "";

                                            $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                                $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                                $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                                        }
                                    }
                                    return true;
                                }
                            } else {
                                return false;
                            }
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

    private function notifyAttendeesOfEventItineraryUpdate($eventItineraryId, $eventAttendeeId,
                                                           $title, $description, $startTime, $endTime,
                                                           $hasEntryFee, $entryFee,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $lines = array();

            $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);
            $eventTitle = $this->getEventTitleFromEventId($eventId);

            $eventItineraryTitle = $title;
            $eventItineraryDescription = $description;

            $eventStartDate = $startTime;
            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = $endTime;
            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            if ($hasEntryFee) {
                $entryItineraryFee = $entryFee;
            } else {
                $entryItineraryFee = "Free";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $typeId = "event_itinerary_changes";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event itinerary changes !";
            $contentText = $eventAttendeeUserName . " has made some changes to event itinerary ' " . $eventItineraryTitle . " ', It starts from " . $eventStartDate . " and ends at " .
                $eventEndDate;

            $lines[0] = "Itinerary title - " . $eventItineraryTitle;
            $lines[1] = "Event - " . $eventTitle;
            $lines[2] = "Start time - " . $eventStartDate;
            $lines[3] = "End time - " . $eventEndDate;
            $lines[4] = "Description - " . $eventItineraryDescription;
            $lines[5] = "Entry fee - " . $entryItineraryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else {
                    $userId = $row['user_id'];
                    $userIsPrime = $row['is_prime'];

                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyItineraryEvent($eventItineraryId, $userId,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);
            if ($this->getIsDeletedFromEventId($eventId) > 0) {
                return true;
            } else {
                if ($this->getIsExpiredFromEventId($eventId) > 0) {
                    return false;
                } else {
                    $isPrime = 1;
                    if ($this->userExistsInEventAttendees($eventId, $isPrime, $userId,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $eventAttendeeId = $this->getEventAttendeeIdFromUserDetails($eventId, $isPrime, $userId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        $isDeleted = $this->getIsDeletedFromEventAttendeeId($eventAttendeeId);
                        if ($isDeleted > 0) {
                            return false;
                        } else {
                            if ($this->userExistsInEventCoordinator($eventAttendeeId)) {
                                $eventCoordinatorId = $this->getEventCoordinatorIdFromEventAttendeeId($eventAttendeeId);
                                $isDeleted = $this->getIsDeletedFromEventCoordinatorId($eventCoordinatorId);
                                if ($isDeleted > 0) {
                                    return false;
                                } else {
                                    if ($this->getIsDeletedFromEventItineraryId($eventItineraryId) > 0) {
                                        return false;
                                    } else {
                                        $user = new user();
                                        $school = new school();
                                        $lines = array();

                                        $eventId = $this->getEventIdFromEventItineraryId($eventItineraryId);
                                        $eventTitle = $this->getEventTitleFromEventId($eventId);

                                        $eventItineraryTitle = $this->getTitleFromEventItineraryId($eventItineraryId);
                                        $eventItineraryDescription = $this->getDescriptionFromEventItineraryId($eventItineraryId);

                                        $eventStartDate = $this->getStartTimeFromEventItineraryId($eventItineraryId);
                                        $eventStartDate = new DateTime($eventStartDate);
                                        $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

                                        $eventEndDate = $this->getEndTimeFromEventItineraryId($eventItineraryId);
                                        $eventEndDate = new DateTime($eventEndDate);
                                        $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

                                        $hasEntryFee = $this->getHasEntryFeeFromEventItineraryId($eventItineraryId);

                                        if ($hasEntryFee) {
                                            $entryItineraryFee = $this->getEntryFeeFromEventItineraryId($eventItineraryId);
                                        } else {
                                            $entryItineraryFee = "Free";
                                        }

                                        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
                                        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                                        $typeId = "event_itinerary_notification";

                                        $hasLargeIcon = false;
                                        $largeIconLink = "";

                                        $contentTitle = $eventTitle . " - Event itinerary notification !";
                                        $contentText = "Event itinerary starts at " . $eventStartDate . " and is till " . $eventEndDate . " Entry fee is " . $entryItineraryFee;

                                        $lines[0] = "Itinerary title - " . $eventItineraryTitle;
                                        $lines[1] = "Event - " . $eventTitle;
                                        $lines[2] = "Start time - " . $eventStartDate;
                                        $lines[3] = "End time - " . $eventEndDate;
                                        $lines[4] = "Description - " . $eventItineraryDescription;
                                        $lines[5] = "Entry fee - " . $entryItineraryFee;

                                        $isDeleted = 0;
                                        $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
                                        where is_deleted = $isDeleted and event_id = $eventId;";
                                        $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
                                        while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                                            $attendeeEventAttendeeId = $row['event_attendee_id'];
                                            if ($eventAttendeeId == $attendeeEventAttendeeId) {
                                                /*Do nothing*/
                                            } else {
                                                $userId = $row['user_id'];
                                                $userIsPrime = $row['is_prime'];

                                                if ($userIsPrime > 0) {
                                                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                                                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                                                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                                                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                                                } else {
                                                    $attendeeUserPrimeId = 0;
                                                    $attendeeUserAccountId = 0;
                                                    $attendeeUserSubAccountType = "";

                                                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                                                }
                                            }
                                        }
                                        return true;
                                    }
                                }
                            } else {
                                return false;
                            }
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

    private function notifyAttendeesOfEventChanges($eventId, $eventStartDate, $eventEndDate, $eventLocation,
                                                   $eventTitle, $eventShortDescription,
                                                   $eventIsPublic, $eventHasEntryFee, $eventEntryFee,
                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $eventIsPublic;
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_changes";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $contentTitle = $eventTitle . " - Event changes !";
            $contentText = $eventAttendeeUserName . " has made some changes to event ' " . $eventTitle . " ', It starts from " . $eventStartDate . " and ends at " .
                $eventEndDate;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventItineraryAddition($eventId, $eventItineraryId, $eventAttendeeId, $userPrimeId)
    {
        try {
            $user = new user();
            $school = new school();
            $lines = array();

            $eventTitle = $this->getEventTitleFromEventId($eventId);

            $eventItineraryTitle = $this->getTitleFromEventItineraryId($eventItineraryId);
            $eventItineraryDescription = $this->getDescriptionFromEventItineraryId($eventItineraryId);

            $eventStartDate = $this->getStartTimeFromEventItineraryId($eventItineraryId);
            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = $this->getEndTimeFromEventItineraryId($eventItineraryId);
            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $hasEntryFee = $this->getHasEntryFeeFromEventItineraryId($eventItineraryId);

            if ($hasEntryFee) {
                $entryItineraryFee = $this->getEntryFeeFromEventItineraryId($eventItineraryId);
            } else {
                $entryItineraryFee = "Free";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_itinerary_addition";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - New Event itinerary !";
            $contentText = "A new itinerary was added to the event '" . $eventTitle . "'. Event itinerary starts at " . $eventStartDate . " and is till " . $eventEndDate . " Entry fee is " . $entryItineraryFee;

            $lines[0] = "Itinerary title - " . $eventItineraryTitle;
            $lines[1] = "Event - " . $eventTitle;
            $lines[2] = "Start time - " . $eventStartDate;
            $lines[3] = "End time - " . $eventEndDate;
            $lines[4] = "Description - " . $eventItineraryDescription;
            $lines[5] = "Entry fee - " . $entryItineraryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else {
                    $userId = $row['user_id'];
                    $userIsPrime = $row['is_prime'];

                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventItineraryDeleted($eventItineraryId, $eventId, $eventAttendeeId,
                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $lines = array();

            $eventTitle = $this->getEventTitleFromEventId($eventId);

            $eventItineraryTitle = $this->getTitleFromEventItineraryId($eventItineraryId);
            $eventItineraryDescription = $this->getDescriptionFromEventItineraryId($eventItineraryId);

            $eventStartDate = $this->getStartTimeFromEventItineraryId($eventItineraryId);
            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = $this->getEndTimeFromEventItineraryId($eventItineraryId);
            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $hasEntryFee = $this->getHasEntryFeeFromEventItineraryId($eventItineraryId);

            if ($hasEntryFee) {
                $entryItineraryFee = $this->getEntryFeeFromEventItineraryId($eventItineraryId);
            } else {
                $entryItineraryFee = "Free";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_itinerary_cancelled";

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event itinerary cancelled !";
            $contentText = $eventAttendeeUserName . " has cancelled an itinerary in the event '" . $eventTitle . "'. Event itinerary titled '" . $eventItineraryTitle . "'' will no longer take place.";

            $lines[0] = "Itinerary title - " . $eventItineraryTitle;
            $lines[1] = "Event - " . $eventTitle;
            $lines[2] = "Start time - " . $eventStartDate;
            $lines[3] = "End time - " . $eventEndDate;
            $lines[4] = "Description - " . $eventItineraryDescription;
            $lines[5] = "Entry fee - " . $entryItineraryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else {
                    $userId = $row['user_id'];
                    $userIsPrime = $row['is_prime'];

                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventImageAddition($eventId, $eventAttendeeId, $imageTitle, $imageLink,
                                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();

            $isDeleted = 0;
            $eventTitle = $this->getEventTitleFromEventId($eventId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_new_image";

            $eventAttendeeUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $eventAttendeeUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $notificationHasImage = 1;
            $notificationImageLink = $imageLink;

            if ($eventAttendeeUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $eventAttendeeUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = $eventTitle . " - A new image has been added to the event !";
            $contentText = $eventAttendeeUserName . " has added a new image titled '" . $imageTitle . "'.";

            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else {
                    $userId = $row['user_id'];
                    $userIsPrime = $row['is_prime'];

                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEventCoordinatorsOfImageDeleted($eventId, $eventImageId, $eventAttendeeId,
                                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();

            $isDeleted = 0;
            $eventTitle = $this->getEventTitleFromEventId($eventId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $imageTitle = $this->getImageTitleFromEventImageId($eventImageId);
            $imageLink = $this->getImageLinkFromEventImageId($eventImageId);

            $typeId = "event_image_deleted";

            $eventAttendeeUserHasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $eventAttendeeUserImageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $notificationHasImage = 1;
            $notificationImageLink = $imageLink;

            if ($eventAttendeeUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $eventAttendeeUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = $eventTitle . " - A image has been deleted from the event !";
            $contentText = $eventAttendeeUserName . " has deleted the image titled '" . $imageTitle . "'.";

            $isCoordinator = 1;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and is_coordinator = $isCoordinator and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                if ($eventAttendeeId == $attendeeEventAttendeeId) {
                    /*Do nothing*/
                } else {
                    $userId = $row['user_id'];
                    $userIsPrime = $row['is_prime'];

                    if ($userIsPrime > 0) {
                        $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                        $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    } else {
                        $attendeeUserPrimeId = 0;
                        $attendeeUserAccountId = 0;
                        $attendeeUserSubAccountType = "";

                        $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                            $notificationImageLink, $userId, $userIsPrime,
                            $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyEventCoordinatorCreation($eventId, $eventAttendeeId, $oldEventAttendeeId,
                                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();

            $isDeleted = 0;
            $eventTitle = $this->getEventTitleFromEventId($eventId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "event_coordinator_addition";

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $removedEventAttendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($eventAttendeeId);
            $removedEventAttendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($eventAttendeeId);
            $removedEventAttendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($eventAttendeeId);

            $removedEventAttendeeUserHasImage = $user->getOfficialUserHasPic($removedEventAttendeeUserPrimeId, $removedEventAttendeeUserAccountId,
                $removedEventAttendeeUserSubAccountType);
            $removedEventAttendeeUserImageLink = $user->getOfficialUserPic($removedEventAttendeeUserPrimeId, $removedEventAttendeeUserAccountId,
                $removedEventAttendeeUserSubAccountType);
            $removedEventAttendeeUserName = $user->getOfficialUserName($removedEventAttendeeUserPrimeId, $removedEventAttendeeUserAccountId,
                $removedEventAttendeeUserSubAccountType);

            $notificationHasImage = 0;
            $notificationImageLink = "";

            if ($removedEventAttendeeUserHasImage > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $removedEventAttendeeUserImageLink;
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $contentTitle = $eventTitle . " - Event new coordinator added !";
            $contentText = $eventAttendeeUserName . " has added " . $removedEventAttendeeUserName . " as a coordinator in the event '" . $eventTitle . "'.";

            $contentTitleTypeA = $eventTitle . " - Event coordinator added !";
            $contentTextTypeA = $eventAttendeeUserName . " has added you as a coordinator in the event '" . $eventTitle . "'.";

            $isCoordinator = 1;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees
            where is_deleted = $isDeleted and event_id = $eventId and is_coordinator = $isCoordinator;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];
                if($userIsPrime > 0){
                    if ($oldEventAttendeeId == $attendeeEventAttendeeId) {
                        /*Do nothing*/
                    } else if ($eventAttendeeId == $attendeeEventAttendeeId) {
                        if ($userIsPrime > 0) {
                            $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                            $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                            $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA,
                                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                $notificationImageLink, $userId, $userIsPrime,
                                $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                        } else {
                            $attendeeUserPrimeId = 0;
                            $attendeeUserAccountId = 0;
                            $attendeeUserSubAccountType = "";

                            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitleTypeA, $contentTextTypeA,
                                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                $notificationImageLink, $userId, $userIsPrime,
                                $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                        }
                    } else {
                        if ($userIsPrime > 0) {
                            $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                            $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                            $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                $notificationImageLink, $userId, $userIsPrime,
                                $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                        } else {
                            $attendeeUserPrimeId = 0;
                            $attendeeUserAccountId = 0;
                            $attendeeUserSubAccountType = "";

                            $this->sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                $notificationImageLink, $userId, $userIsPrime,
                                $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                        }
                    }
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyClubMembersOfNewEvent($clubId, $eventStartDate, $eventEndDate, $eventTitle,
                                                 $eventLocation, $eventShortDescription,
                                                 $eventIsPublic, $eventHasEntryFee,
                                                 $eventEntryFee, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $eventIsPublic;
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "new_club_event";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $contentTitle = $eventTitle . " - New club event !";
            $contentText = $eventAttendeeUserName . " has made some changes to event ' " . $eventTitle . " ', It starts from " . $eventStartDate . " and ends at " .
                $eventEndDate;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            $isDeleted = 0;
            $queryListOfClubMembers = "select user_prime_id, user_account_id, user_sub_account_type from club_members 
            where is_deleted = $isDeleted and club_id = $clubId;";
            $resultListOfClubMembers = mysqli_query($this->con, $queryListOfClubMembers);
            while ($row = mysqli_fetch_array($resultListOfClubMembers)) {
                $userPrimeId = $row['user_prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['user_account_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifySchoolOfNewEvent($schoolId, $eventStartDate, $eventEndDate, $eventTitle,
                                            $eventLocation, $eventShortDescription,
                                            $eventIsPublic, $eventHasEntryFee,
                                            $eventEntryFee, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $school = new school();
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $eventIsPublic;
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $typeId = "new_school_event";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $eventAttendeeUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

            $contentTitle = $eventTitle . " - New club event !";
            $contentText = $eventAttendeeUserName . " has made some changes to event ' " . $eventTitle . " ', It starts from " . $eventStartDate . " and ends at " .
                $eventEndDate;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            /*Students*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolStudents = "select prime_id, student_id, user_sub_account_type from prime_students
            where is_deleted = $isDeleted and school_id = $schoolId and student_activate_app = $appActivated;";
            $resultListOfSchoolStudents = mysqli_query($this->con, $queryListOfSchoolStudents);
            while ($row = mysqli_fetch_array($resultListOfSchoolStudents)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['student_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            /*Guardians*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolGuardians = "select prime_id, guardian_id, user_sub_account_type from prime_guardians 
            where is_deleted = $isDeleted and school_id = $schoolId and guardian_app_activate = $appActivated;";
            $resultListOfSchoolGuardians = mysqli_query($this->con, $queryListOfSchoolGuardians);
            while ($row = mysqli_fetch_array($resultListOfSchoolGuardians)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['guardian_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            /*Teachers*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolTeachers = "select prime_id, teacher_id, user_sub_account_type from prime_teachers 
            where is_deleted = $isDeleted and school_id = $schoolId and teacher_activate_app = $appActivated;";
            $resultListOfSchoolTeachers = mysqli_query($this->con, $queryListOfSchoolTeachers);
            while ($row = mysqli_fetch_array($resultListOfSchoolTeachers)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['teacher_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            /*Staff*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolStaff = "select prime_id, staff_id, user_sub_account_type from prime_staff 
            where is_deleted = $isDeleted and school_id = $schoolId and staff_activate_app = $appActivated;";
            $resultListOfSchoolStaff = mysqli_query($this->con, $queryListOfSchoolStaff);
            while ($row = mysqli_fetch_array($resultListOfSchoolStaff)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['staff_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            /*ExStudents*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolExStudents = "select user_prime_id, ex_student_id, user_sub_account_type from prime_ex_students 
            where is_deleted = $isDeleted and school_id = $schoolId and ex_student_activate_app = $appActivated;";
            $resultListOfSchoolExStudents = mysqli_query($this->con, $queryListOfSchoolExStudents);
            while ($row = mysqli_fetch_array($resultListOfSchoolExStudents)) {
                $userPrimeId = $row['user_prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['ex_student_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            /*Trustees*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolTrustees = "select user_prime_id, trustee_id, user_sub_account_type from prime_trustee 
            where is_deleted = $isDeleted and school_id = $schoolId and trustee_app_activate = $appActivated;";
            $resultListOfSchoolTrustees = mysqli_query($this->con, $queryListOfSchoolTrustees);
            while ($row = mysqli_fetch_array($resultListOfSchoolTrustees)) {
                $userPrimeId = $row['user_prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['trustee_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            /*Principals*/
            $isDeleted = 0;
            $appActivated = 1;
            $queryListOfSchoolPrincipals = "select prime_id, principal_id, user_sub_account_type from prime_principals 
            where is_deleted = $isDeleted and school_id = $schoolId and principal_activate_app = $appActivated;";
            $resultListOfSchoolPrincipals = mysqli_query($this->con, $queryListOfSchoolPrincipals);
            while ($row = mysqli_fetch_array($resultListOfSchoolPrincipals)) {
                $userPrimeId = $row['prime_id'];
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                $userIsPrime = 1;
                $userAccountId = $row['principal_id'];
                $userSubAccountType = $row['user_sub_account_type'];

                $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                    $userPrimeId, $userAccountId, $userSubAccountType);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventExpired($schoolId, $schoolTitle, $eventId, $eventStartDate,
                                                   $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                                                   $eventHasEntryFee, $eventEntryFee)
    {
        try {
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $this->getIsPublicFromEventId($eventId);
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $typeId = "event_has_expired";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event is over !";
            $contentText = "Event started from " . $eventStartDate . " and ended at " .
                $eventEndDate . " it took place at " . $eventLocation;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventOneDayNotificationSent($schoolId, $schoolTitle, $eventId, $eventStartDate,
                                                                  $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                                                                  $eventHasEntryFee, $eventEntryFee)
    {
        try {
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $this->getIsPublicFromEventId($eventId);
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $typeId = "event_one_day_notification";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event will start tomorrow !";
            $contentText = "Event will start at " . $eventStartDate . " and end at " .
                $eventEndDate . " and it will take place at " . $eventLocation;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventOneHourNotificationSent($schoolId, $schoolTitle, $eventId, $eventStartDate,
                                                                   $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                                                                   $eventHasEntryFee, $eventEntryFee)
    {
        try {
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $this->getIsPublicFromEventId($eventId);
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $typeId = "event_one_hour_notification";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event will start in an hour !";
            $contentText = "Event will start at " . $eventStartDate . " and end at " .
                $eventEndDate . " and it will take place at " . $eventLocation;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventLiveNotificationSent($schoolId, $schoolTitle, $eventId, $eventStartDate,
                                                                $eventEndDate, $eventTitle, $eventLocation, $eventShortDescription,
                                                                $eventHasEntryFee, $eventEntryFee)
    {
        try {
            $lines = array();

            $eventDescription = $eventShortDescription;

            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            $isPublic = $this->getIsPublicFromEventId($eventId);
            if ($isPublic > 0) {
                $isPublic = "Yes";
            } else {
                $isPublic = "No";
            }

            if ($eventHasEntryFee) {
                $entryFee = $eventEntryFee;
            } else {
                $entryFee = "Free";
            }

            $typeId = "event_live_notification";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event is live !";
            $contentText = "Event is live ! It will end at " .
                $eventEndDate . " and is taking place at " . $eventLocation;

            $lines[0] = "Event - " . $eventTitle;
            $lines[1] = "Start time - " . $eventStartDate;
            $lines[2] = "End time - " . $eventEndDate;
            $lines[3] = "Location - " . $eventLocation;
            $lines[4] = "Description - " . $eventDescription;
            $lines[5] = "Open for general public - " . $isPublic;
            $lines[6] = "Entry fee - " . $entryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventItineraryFiveMinutesLeft($schoolId, $schoolTitle, $eventId, $eventTitle, $eventItineraryTitle,
                                                                    $eventItineraryDescription, $eventItineraryStartTime, $eventItineraryEndTime,
                                                                    $eventItineraryHasEntryFee, $eventItineraryEntryFee)
    {
        try {
            $lines = array();

            $eventStartDate = $eventItineraryStartTime;
            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = $eventItineraryEndTime;
            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            if ($eventItineraryHasEntryFee) {
                $entryItineraryFee = $eventItineraryEntryFee;
            } else {
                $entryItineraryFee = "Free";
            }

            $typeId = "event_itinerary_five_minutes";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event itinerary start in five minutes !";
            $contentText = $eventItineraryTitle . ", It starts from " . $eventStartDate . " and ends at " .
                $eventEndDate;

            $lines[0] = "Itinerary title - " . $eventItineraryTitle;
            $lines[1] = "Event - " . $eventTitle;
            $lines[2] = "Start time - " . $eventStartDate;
            $lines[3] = "End time - " . $eventEndDate;
            $lines[4] = "Description - " . $eventItineraryDescription;
            $lines[5] = "Entry fee - " . $entryItineraryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }

            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyAttendeesOfEventItineraryStart($schoolId, $schoolTitle, $eventId, $eventTitle, $eventItineraryTitle,
                                                          $eventItineraryDescription, $eventItineraryStartTime, $eventItineraryEndTime,
                                                          $eventItineraryHasEntryFee, $eventItineraryEntryFee)
    {
        try {
            $lines = array();

            $eventStartDate = $eventItineraryStartTime;
            $eventStartDate = new DateTime($eventStartDate);
            $eventStartDate = date_format($eventStartDate, 'M jS, Y l h i A');

            $eventEndDate = $eventItineraryEndTime;
            $eventEndDate = new DateTime($eventEndDate);
            $eventEndDate = date_format($eventEndDate, 'M jS, Y l h i A');

            if ($eventItineraryHasEntryFee) {
                $entryItineraryFee = $eventItineraryEntryFee;
            } else {
                $entryItineraryFee = "Free";
            }

            $typeId = "event_itinerary_live";

            $hasLargeIcon = false;
            $largeIconLink = "";

            $contentTitle = $eventTitle . " - Event itinerary is live !";
            $contentText = $eventItineraryTitle . ", has started and it ends at ".$eventEndDate;

            $lines[0] = "Itinerary title - " . $eventItineraryTitle;
            $lines[1] = "Event - " . $eventTitle;
            $lines[2] = "Start time - " . $eventStartDate;
            $lines[3] = "End time - " . $eventEndDate;
            $lines[4] = "Description - " . $eventItineraryDescription;
            $lines[5] = "Entry fee - " . $entryItineraryFee;

            $isDeleted = 0;
            $queryListOfEventAttendees = "select event_attendee_id, user_id, is_prime from event_attendees 
            where is_deleted = $isDeleted and event_id = $eventId;";
            $resultListOfEventAttendees = mysqli_query($this->con, $queryListOfEventAttendees);
            while ($row = mysqli_fetch_array($resultListOfEventAttendees)) {
                $attendeeEventAttendeeId = $row['event_attendee_id'];
                $userId = $row['user_id'];
                $userIsPrime = $row['is_prime'];

                if ($userIsPrime > 0) {
                    $attendeeUserPrimeId = $this->getEventAttendeeUserPrimeIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserAccountId = $this->getEventAttendeeUserAccountIdFromEventAttendeeId($attendeeEventAttendeeId);
                    $attendeeUserSubAccountType = $this->getEventAttendeeUserSubAccountTypeFromEventAttendeeId($attendeeEventAttendeeId);

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                } else {
                    $attendeeUserPrimeId = 0;
                    $attendeeUserAccountId = 0;
                    $attendeeUserSubAccountType = "";

                    $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                        $attendeeUserPrimeId, $attendeeUserAccountId, $attendeeUserSubAccountType);
                }

            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function sendSimpleNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                            $hasLargeIcon, $largeIconLink, $notificationHasImage,
                                            $notificationImageLink, $userId, $userIsPrime,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Ev";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $lines = array();
            $groupTag = "event";

            if ($notificationHasImage > 0) {
                $notificationType = 1; // image
                $imageLink = $notificationImageLink;
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function sendInBoxNotification($typeId, $schoolId, $schoolTitle, $contentTitle, $contentText,
                                          $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            /* SMS NOT SENT */
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Ev";
            $sendSms = false;

            $smsText = $contentText;

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "social";
            $groupTag = "event";
            $notificationType = 3; // inbox-style
            $imageLink = "";
            $bigText = "";
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDescriptionFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($description);
                $stmt->fetch();
                $stmt->close();
                return $description;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStartTimeFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_time FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($startTime);
                $stmt->fetch();
                $stmt->close();
                return $startTime;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEndTimeFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT end_time FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($endTime);
                $stmt->fetch();
                $stmt->close();
                return $endTime;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHasEntryFeeFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_entry_fee FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasEntryFee);
                $stmt->fetch();
                $stmt->close();
                return $hasEntryFee;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEntryFeeFromEventItineraryId($eventItineraryId)
    {
        try {
            $stmt = $this->con->prepare("SELECT entry_fee FROM event_itineraries WHERE event_itinerary_id = ?;");
            $stmt->bind_param("i", $eventItineraryId);
            if ($stmt->execute()) {
                $stmt->bind_result($entryFee);
                $stmt->fetch();
                $stmt->close();
                return $entryFee;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getImageTitleFromEventImageId($eventImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_title FROM event_images WHERE event_image_id = ?;");
            $stmt->bind_param("i", $eventImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($imageTitle);
                $stmt->fetch();
                $stmt->close();
                return $imageTitle;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getImageLinkFromEventImageId($eventImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image_link FROM event_images WHERE event_image_id = ?;");
            $stmt->bind_param("i", $eventImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($imageLink);
                $stmt->fetch();
                $stmt->close();
                return $imageLink;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfItinerariesFromEventId($eventId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT event_id FROM event_itineraries WHERE event_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $eventId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                return $stmt->num_rows;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualEvent($eventId)
    {
        try {
            $queryEvent = "select school_id, event_type, event_start_date, event_end_date,
            event_title, event_location, event_abb, event_has_image, event_image_link, event_description,
            event_short_description, is_public, has_entry_fee, entry_fee, is_expired, is_live,
            event_attendees_count, has_itinerary, is_deleted, one_hour_notification_sent,
            one_day_notification_sent, event_start_notification_sent, event_end_notification_sent,
            created_by_user_account_id, created_by_user_prime_id, created_by_user_sub_account_type,
            date_created, date_modified
            from aya_events where event_id = $eventId;";
            $responseEvent = array();
            $user = new user();
            $school = new school();
            $event = new event();
            $club = new club();

            $resultEvent = mysqli_query($this->con, $queryEvent);
            while ($row = mysqli_fetch_array($resultEvent)) {
                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $eventType = $row['event_type'];
                if (!strcasecmp($eventType, 'club') == 0) {
                    $clubId = $event->getClubIdFromEventId($eventId);
                    $clubName = $club->getClubNameFromClubId($clubId);
                    $clubAbb = $club->getClubAbbFromClubId($clubId);
                    $clubHasImage = $club->getHasImageFromClubId($clubId);
                    if($clubHasImage > 0){
                        $clubImageLink = $club->getImageLinkFromClubId($clubId);
                    }else{
                        $clubImageLink = "";
                    }
                    $isClubEvent = 1;
                }else{
                    $clubName = "";
                    $clubAbb = "";
                    $clubHasImage = 0;
                    $clubImageLink = "";
                    $isClubEvent = 0;
                }

                $eventStartDate = $row['event_start_date'];
                $eventEndDate = $row['event_end_date'];

                $eventTitle = $row['event_title'];
                $eventLocation = $row['event_location'];
                $eventAbb = $row['event_abb'];
                $eventHasImage = $row['event_has_image'];
                $eventImageLink = $row['event_image_link'];
                $eventDescription = $row['event_description'];
                $eventShortDescription = $row['event_short_description'];

                $isPublic = $row['is_public'];
                $hasEntryFee = $row['has_entry_fee'];
                $entryFee = $row['entry_fee'];
                $isExpired = $row['is_expired'];
                $isLive = $row['is_live'];
                $eventAttendeesCount = $row['event_attendees_count'];
                $hasItinerary = $row['has_itinerary'];

                $isDeleted = $row['is_deleted'];

                $oneHourNotificationSent = $row['one_hour_notification_sent'];
                $oneDayNotificationSent = $row['one_day_notification_sent'];
                $eventStartNotificationSent = $row['event_start_notification_sent'];
                $eventEndNotificationSent = $row['event_end_notification_sent'];

                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByAdminName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByAdminAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseEvent = array(
                    '1' => $eventTitle,
                    '2' => $eventAbb,
                    '3' => $eventHasImage,
                    '4' => $eventImageLink,
                    '5' => $eventDescription,
                    '6' => $eventShortDescription,
                    '7' => $eventLocation,
                    '8' => $eventStartDate,
                    '9' => $eventEndDate,

                    'a' => $isPublic,
                    'b' => $hasEntryFee,
                    'c' => $entryFee,
                    'd' => $isExpired,
                    'e' => $isLive,
                    'f' => $eventAttendeesCount,
                    'g' => $hasItinerary,

                    'h' => $oneHourNotificationSent,
                    'i' => $oneDayNotificationSent,
                    'j' => $eventStartNotificationSent,
                    'k' => $eventEndNotificationSent,

                    'l' => $schoolTitle,
                    'm' => $schoolAbb,
                    'n' => $schoolHasImage,
                    'o' => $schoolImageLink,

                    'p' => $clubName,
                    'q' => $clubAbb,
                    'r' => $clubHasImage,
                    's' => $clubImageLink,

                    't' => $isDeleted,

                    'u' => $createdByAdminName,
                    'v' => $createdByAdminHasImage,
                    'w' => $createdByAdminImageLink,
                    'x' => $createdByAdminAbb,
                    'y' => $createdByUserSubAccountType,

                    'z' => $dateCreated,
                    'a1' => $dateModified,
                    'a2' => $isClubEvent
                );
            }

            if (isset($responseEvent)) {
                return $responseEvent;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}

