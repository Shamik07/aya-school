<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class library
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'student.php';
        require_once 'user.php';
        require_once 'guardian.php';
        require_once 'staff.php';
        require_once 'exStudent.php';
        require_once 'schoolAdmin.php';
        require_once 'teacher.php';
        require_once 'principal.php';
        require_once 'course.php';
        require_once 'classes.php';
        require_once 'subject.php';
        require_once 'school.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
        mysqli_set_charset($this->con ,'utf8' );
    }

    public function getLibraryAllSubjectList($isDeleted)
    {
        $subject = new subject();
        $librarySubjectList = $subject->getLibraryAllSubjectList($isDeleted);
        return $librarySubjectList;
    }

    public function getLibrarySchoolSubjectList($schoolId)
    {
        $subject = new subject();
        $school = new school();
        $stream = new stream();
        $isDeleted = 0;

        $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
        $streamId = $stream->getStreamIdFromGuestSchoolId($guestSchoolId);

        $librarySubjectList = $subject->getLibrarySubjectListFromStreamId($streamId, $isDeleted);
        return $librarySubjectList;
    }

    public function getLibraryStudentSubjectList($userAccountId)
    {
        $student = new student();
        $classes = new classes();
        $course = new course();
        $subject = new subject();

        $classId = $student->getClassIdFromStudentId($userAccountId);
        $courseYearId = $classes->getCourseYearIdFromClassId($classId);
        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibraryStudentSubjectListFromCourseUnitId($courseUnitId, $userAccountId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibraryStudentSubjectListFromCourseSemId($courseSemId, $userAccountId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibraryStudentSubjectListFromCourseYearId($courseYearId, $userAccountId);
        }

        return $librarySubjectList;
    }

    public function getLibraryTeacherSubjectList($userAccountId)
    {
        $subject = new subject();
        $librarySubjectList = $subject->getLibraryTeacherSubjectList($userAccountId);
        return $librarySubjectList;
    }

    public function getLibraryParentSubjectList($userAccountId)
    {

        $student = new student();
        $classes = new classes();
        $course = new course();
        $subject = new subject();
        $guardian = new guardian();

        $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
        $classId = $student->getClassIdFromStudentId($studentId);
        $courseYearId = $classes->getCourseYearIdFromClassId($classId);
        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibraryStudentSubjectListFromCourseUnitId($courseUnitId, $studentId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibraryStudentSubjectListFromCourseSemId($courseSemId, $studentId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibraryStudentSubjectListFromCourseYearId($courseYearId, $studentId);
        }

        return $librarySubjectList;
    }

    public function getLibraryStaffSubjectList($courseYearId)
    {
        $course = new course();
        $subject = new subject();

        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseUnitId($courseUnitId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseSemId($courseSemId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibrarySubjectListFromCourseYearId($courseYearId);
        }

        return $librarySubjectList;
    }

    public function getLibraryPrincipalSubjectList($courseYearId)
    {
        $course = new course();
        $subject = new subject();

        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseUnitId($courseUnitId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseSemId($courseSemId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibrarySubjectListFromCourseYearId($courseYearId);
        }

        return $librarySubjectList;
    }

    public function getLibraryExStudentSubjectList($courseYearId)
    {
        $course = new course();
        $subject = new subject();

        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseUnitId($courseUnitId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseSemId($courseSemId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibrarySubjectListFromCourseYearId($courseYearId);
        }

        return $librarySubjectList;
    }

    public function getLibraryGuestSubjectList($courseYearId)
    {
        $course = new course();
        $subject = new subject();

        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseUnitId($courseUnitId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseSemId($courseSemId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibrarySubjectListFromCourseYearId($courseYearId);
        }

        return $librarySubjectList;
    }

    public function getLibraryMainSubjectList($courseYearId)
    {
        $course = new course();
        $subject = new subject();

        $courseHasSem = $course->courseYearHasSem($courseYearId);
        if ($courseHasSem) {
            $courseSemId = $course->getCurrentCourseSemId($courseYearId);
            $courseSemHasUnit = $course->courseSemHasUnit($courseSemId);
            if ($courseSemHasUnit) {
                $courseUnitId = $course->getCurrentCourseSemUnitId($courseSemId);
                /// List of subjects based on courseUnitId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseUnitId($courseUnitId);
            } else {
                /// List of subjects based on courseSemId
                $librarySubjectList = $subject->getLibrarySubjectListFromCourseSemId($courseSemId);
            }
        } else {
            /// List of subjects based on courseYearId
            $librarySubjectList = $subject->getLibrarySubjectListFromCourseYearId($courseYearId);
        }

        return $librarySubjectList;
    }

    public function getLibraryVideosList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $responseListOfVideos = array();
            $queryListOfVideos = "select library_video_id, video_link, title,
            description, youtube_id, image_link, author, duration
            from library_videos where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
            mysqli_set_charset($this->con ,'utf8' );
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            while ($row = mysqli_fetch_array($resultListOfVideos)) {
                array_push($responseListOfVideos, array(
                    '1' => $row['library_video_id'],
                    '2' => $row['video_link'],
                    '3' => $row['title'],
                    '4' => $row['description'],
                    '5' => $row['youtube_id'],
                    '6' => $row['image_link'],
                    '7' => $row['author'],
                    '8' => $row['duration']));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAppsList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $responseListOfApps = array();
            $queryListOfApps = "select library_app_id, app_link, title, app_package_name,
            description, image_link, author, rating
            from library_apps where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
            mysqli_set_charset($this->con ,'utf8' );
            $resultListOfApps = mysqli_query($this->con, $queryListOfApps);

            while ($row = mysqli_fetch_array($resultListOfApps)) {
                array_push($responseListOfApps, array(
                    '1' => $row['library_app_id'],
                    '2' => $row['app_link'],
                    '3' => $row['title'],
                    '4' => $row['app_package_name'],
                    '5' => $row['description'],
                    '6' => $row['image_link'],
                    '7' => $row['author'],
                    '8' => $row['rating']
                ));
            }

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryBooksList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $queryListOfBooks = "select library_book_id, book_link, title, description,
            book_store_id, image_link, author, number_of_pages
            from library_books where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
            $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);
            $responseListOfBooks = array();
            while ($row = mysqli_fetch_array($resultListOfBooks)) {
                array_push($responseListOfBooks, array(
                    '1' => $row['library_book_id'],
                    '2' => $row['book_link'],
                    '3' => $row['title'],
                    '4' => $row['description'],
                    '5' => $row['book_store_id'],
                    '6' => $row['image_link'],
                    '7' => $row['author'],
                    '8' => $row['number_of_pages']));
            }

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryGamesList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $queryListOfGames = "select library_game_id, game_link, title, description,
            game_package_name, image_link, author, rating
            from library_games where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
            $resultListOfGames = mysqli_query($this->con, $queryListOfGames);
            $responseListOfGames = array();

            while ($row = mysqli_fetch_array($resultListOfGames)) {
                array_push($responseListOfGames, array(
                    '1' => $row['library_game_id'],
                    '2' => $row['game_link'],
                    '3' => $row['title'],
                    '4' => $row['description'],
                    '5' => $row['game_package_name'],
                    '6' => $row['image_link'],
                    '7' => $row['author'],
                    '8' => $row['rating']));
            }

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createVideoLibrary($schoolId, $subjectId, $isPublic,
                                       $youtubeId, $videoLink, $imageLink, $author,
                                       $duration, $title, $description,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO library_videos (subject_id, is_deleted, is_public, school_id, video_link,
            image_link,author,duration,title,description, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,youtube_id,click_count) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiiissssssiissssi", $subjectId, $isDeleted, $isPublic, $schoolId, $videoLink,
                $imageLink, $author, $duration, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated, $youtubeId, $isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateVideoLibrary($schoolId, $subjectId, $isPublic,
                                       $youtubeId, $videoLink, $imageLink, $author,
                                       $duration, $title, $description,
                                       $libraryVideoId, $isDeleted,
                                       $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE library_videos SET subject_id = ?, is_deleted = ?, is_public = ?, school_id = ?, video_link = ?,
            image_link = ?,author = ?,duration = ?,title = ?,description = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,youtube_id = ? WHERE library_videos.library_video_id = ?;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("iiiissssssiisssi", $subjectId, $isDeleted, $isPublic, $schoolId, $videoLink,
                $imageLink, $author, $duration, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $youtubeId, $libraryVideoId);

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

    public function createAppLibrary($schoolId, $subjectId, $appLink,
                                     $appPackageName, $imageLink, $title, $description,
                                     $author, $isPublic, $rating,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO library_apps (subject_id, is_deleted, is_public, school_id, app_link,
            image_link,author,rating,title,description, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,app_package_name,click_count) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiiissssssiissssi", $subjectId, $isDeleted, $isPublic, $schoolId, $appLink,
                $imageLink, $author, $rating, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated, $appPackageName, $isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateAppLibrary($schoolId, $subjectId, $appLink,
                                     $appPackageName, $imageLink, $title, $description,
                                     $author, $isPublic, $rating,
                                     $isDeleted, $libraryAppId,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE library_apps SET subject_id = ?, is_deleted = ?, is_public = ?, school_id = ?, app_link = ?,
            image_link = ?,author = ?,rating = ?,title = ?,description = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,app_package_name = ? WHERE library_apps.library_app_id = ?;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("iiiissssssiisssi", $subjectId, $isDeleted, $isPublic, $schoolId, $appLink,
                $imageLink, $author, $rating, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $appPackageName, $libraryAppId);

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

    public function createBookLibrary($schoolId, $subjectId, $bookLink,
                                      $bookStoreId, $imageLink, $title, $description,
                                      $author, $isPublic, $numberOfPages,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO library_books (subject_id, is_deleted, is_public, school_id, book_link,
            image_link,author,number_of_pages,title,description, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,book_store_id,click_count) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiiissssssiissssi", $subjectId, $isDeleted, $isPublic, $schoolId, $bookLink,
                $imageLink, $author, $numberOfPages, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated, $bookStoreId,$isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateBookLibrary($schoolId, $subjectId, $bookLink,
                                      $bookStoreId, $imageLink, $title, $description,
                                      $author, $isPublic, $numberOfPages,
                                      $isDeleted, $libraryBookId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE library_books SET subject_id = ?, is_deleted = ?, is_public = ?, school_id = ?, book_link = ?,
            image_link = ?,author = ?,number_of_pages = ?,title = ?,description = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,book_store_id = ? WHERE library_books.library_book_id = ?;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("iiiissssssiisssi", $subjectId, $isDeleted, $isPublic, $schoolId, $bookLink,
                $imageLink, $author, $numberOfPages, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $bookStoreId, $libraryBookId);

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

    public function createGameLibrary($schoolId, $subjectId, $gameLink,
                                      $gamePackageName, $imageLink, $title, $description,
                                      $author, $isPublic, $rating,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO library_games (subject_id, is_deleted, is_public, school_id, game_link,
            image_link,author,rating,title,description, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,game_package_name,click_count) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iiiissssssiissssi", $subjectId, $isDeleted, $isPublic, $schoolId, $gameLink,
                $imageLink, $author, $rating, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated, $gamePackageName,$isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateGameLibrary($schoolId, $subjectId, $gameLink,
                                      $gamePackageName, $imageLink, $title, $description,
                                      $author, $isPublic, $rating,
                                      $isDeleted, $libraryGameId,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {

            $stmt = $this->con->prepare("UPDATE library_games SET subject_id = ?, is_deleted = ?, is_public = ?, school_id = ?, game_link = ?,
            image_link = ?,author = ?,rating = ?,title = ?,description = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,game_package_name = ? WHERE library_games.library_game_id = ?");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("iiiissssssiisssi", $subjectId, $isDeleted, $isPublic, $schoolId, $gameLink,
                $imageLink, $author, $rating, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $gamePackageName, $libraryGameId);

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

    public function getLibraryDeletedVideosList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 1;
            $isPublic = 1;

            $user = new user();

            $queryListOfVideos = "select * from library_videos where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";

            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);

            $responseListOfVideos = array();

            while ($row = mysqli_fetch_array($resultListOfVideos)) {

                array_push($responseListOfVideos, array(
                    'library_video_id' => $row['library_video_id'],
                    'library_video_link' => $row['video_link'],
                    'library_video_title' => $row['title'],
                    'library_video_youtube_id' => $row['video_youtube_id'],
                    'library_video_description' => $row['description'],
                    'library_video_image_link' => $row['image_link'],
                    'library_video_author' => $row['author'],
                    'library_video_duration' => $row['duration'],
                    'created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'created_by_user_account_id' => $row['created_by_user_account_id'],
                    'created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'created_by_user_name' => $user->getCompleteUserNameFromUserPrimeId($row['created_by_user_prime_id'])));
            }

            if (isset($responseListOfVideos)) {
                $json = array('list_of_library_videos' => $responseListOfVideos);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryDeletedAppsList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 1;
            $isPublic = 1;

            $user = new user();

            $queryListOfApps = "select * from library_apps where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";

            $resultListOfApps = mysqli_query($this->con, $queryListOfApps);

            $responseListOfApps = array();

            while ($row = mysqli_fetch_array($resultListOfApps)) {

                array_push($responseListOfApps, array(
                    'library_app_id' => $row['library_app_id'],
                    'library_app_link' => $row['app_link'],
                    'library_app_title' => $row['title'],
                    'library_app_package_name' => $row['app_package_name'],
                    'library_app_description' => $row['description'],
                    'library_app_image_link' => $row['image_link'],
                    'library_app_author' => $row['author'],
                    'library_app_rating' => $row['rating'],
                    'created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'created_by_user_account_id' => $row['created_by_user_account_id'],
                    'created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'created_by_user_name' => $user->getCompleteUserNameFromUserPrimeId($row['created_by_user_prime_id'])));
            }

            if (isset($responseListOfApps)) {
                $json = array('list_of_library_apps' => $responseListOfApps);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryDeletedBooksList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 1;
            $isPublic = 1;

            $user = new user();

            $queryListOfBooks = "select * from library_books where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";

            $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);

            $responseListOfBooks = array();

            while ($row = mysqli_fetch_array($resultListOfBooks)) {

                array_push($responseListOfBooks, array(
                    'library_book_id' => $row['library_book_id'],
                    'library_book_link' => $row['book_link'],
                    'library_book_title' => $row['title'],
                    'library_book_store_id' => $row['book_store_id'],
                    'library_book_description' => $row['description'],
                    'library_book_image_link' => $row['image_link'],
                    'library_book_author' => $row['author'],
                    'library_book_number_of_pages' => $row['number_of_pages'],
                    'created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'created_by_user_account_id' => $row['created_by_user_account_id'],
                    'created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'created_by_user_name' => $user->getCompleteUserNameFromUserPrimeId($row['created_by_user_prime_id'])));
            }

            if (isset($responseListOfBooks)) {
                $json = array('list_of_library_books' => $responseListOfBooks);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryDeletedGamesList($schoolId, $subjectId)
    {
        try {
            $isDeleted = 1;
            $isPublic = 1;

            $user = new user();

            $queryListOfGames = "select * from library_games where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
            or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";

            $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

            $responseListOfGames = array();

            while ($row = mysqli_fetch_array($resultListOfGames)) {

                array_push($responseListOfGames, array(
                    'library_game_id' => $row['library_game_id'],
                    'library_game_link' => $row['game_link'],
                    'library_game_title' => $row['title'],
                    'library_game_package_name' => $row['game_package_name'],
                    'library_game_description' => $row['description'],
                    'library_game_image_link' => $row['image_link'],
                    'library_game_author' => $row['author'],
                    'library_game_rating' => $row['rating'],
                    'created_by_user_prime_id' => $row['created_by_user_prime_id'],
                    'created_by_user_account_id' => $row['created_by_user_account_id'],
                    'created_by_user_sub_account_type' => $row['created_by_user_sub_account_type'],
                    'created_by_user_name' => $user->getCompleteUserNameFromUserPrimeId($row['created_by_user_prime_id'])));
            }

            if (isset($responseListOfGames)) {
                $json = array('list_of_library_games' => $responseListOfGames);
                //echo json_encode($response);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentVideosList($isDeleted)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfVideos = array();
            $queryListOfVideos = "select library_video_id, youtube_id, video_link, image_link,
            click_count, author, duration, title, description,
            is_public, school_id, subject_id, date_created
            from library_videos where is_deleted = $isDeleted order by date_modified desc limit 15;";
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            while ($row = mysqli_fetch_array($resultListOfVideos)) {
                $libraryVideoId = $row['library_video_id'];
                $libraryVideoYoutubeId = $row['youtube_id'];
                $libraryVideoLink = $row['video_link'];
                $libraryVideoImageLink = $row['image_link'];
                $libraryVideoClickCount = $row['click_count'];
                $libraryVideoAuthor = $row['author'];
                $libraryVideoDuration = $row['duration'];
                $libraryVideoTitle = $row['title'];
                $libraryVideoDescription = $row['description'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfVideos, array(
                    '1' => $libraryVideoId,
                    '2' => $libraryVideoTitle,
                    '3' => $libraryVideoDescription,
                    '4' => $libraryVideoAuthor,
                    '5' => $libraryVideoLink,
                    '6' => $libraryVideoImageLink,
                    '7' => $libraryVideoYoutubeId,
                    '8' => $libraryVideoDuration,
                    '9' => $isPublic,
                    'a' => $libraryVideoClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentAppsList($isDeleted)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfApps = array();
            $queryListOfApps = "select library_app_id, title, description, author,
            app_link, app_package_name, image_link, rating, click_count, is_public,
            school_id, subject_id, date_created
            from library_apps where is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfApps = mysqli_query($this->con, $queryListOfApps);

            while ($row = mysqli_fetch_array($resultListOfApps)) {
                $libraryAppId = $row['library_app_id'];
                $libraryAppTitle = $row['title'];
                $libraryAppDescription = $row['description'];
                $libraryAppAuthor = $row['author'];
                $libraryAppLink = $row['app_link'];
                $libraryAppPackageName = $row['app_package_name'];
                $libraryAppImageLink = $row['image_link'];
                $libraryAppRating = $row['rating'];
                $libraryAppClickCount = $row['click_count'];
                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfApps, array(
                    '1' => $libraryAppId,
                    '2' => $libraryAppTitle,
                    '3' => $libraryAppDescription,
                    '4' => $libraryAppAuthor,
                    '5' => $libraryAppLink,
                    '6' => $libraryAppPackageName,
                    '7' => $libraryAppImageLink,
                    '8' => $libraryAppRating,
                    '9' => $isPublic,
                    'a' => $libraryAppClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentBooksList($isDeleted)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfBooks = array();
            $queryListOfBooks = "select library_book_id, title, description, author, book_link,
            book_store_id, image_link, number_of_pages, click_count, is_public,
            school_id, subject_id, date_created
            from library_books where is_deleted = $isDeleted order by date_modified desc limit 5;";
            $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);
            while ($row = mysqli_fetch_array($resultListOfBooks)) {

                $libraryBookId = $row['library_book_id'];
                $libraryBookTitle = $row['title'];
                $libraryBookDescription = $row['description'];
                $libraryBookAuthor = $row['author'];
                $libraryBookLink = $row['book_link'];
                $libraryBookStoreId = $row['book_store_id'];
                $libraryBookImageLink = $row['image_link'];
                $libraryBookNumberOfPages = $row['number_of_pages'];
                $libraryBookClickCount = $row['click_count'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfBooks, array(
                    '1' => $libraryBookId,
                    '2' => $libraryBookTitle,
                    '3' => $libraryBookDescription,
                    '4' => $libraryBookAuthor,
                    '5' => $libraryBookStoreId,
                    '6' => $libraryBookLink,
                    '7' => $libraryBookImageLink,
                    '8' => $libraryBookNumberOfPages,
                    '9' => $isPublic,
                    'a' => $libraryBookClickCount,

                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentGamesList($isDeleted)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfGames = array();
            $queryListOfGames = "select library_game_id, title, description, author,
            game_link, game_package_name, image_link, rating, click_count, is_public,
            school_id, subject_id, date_created
            from library_games where is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

            while ($row = mysqli_fetch_array($resultListOfGames)) {
                $libraryGameId = $row['library_game_id'];
                $libraryGameTitle = $row['title'];
                $libraryGameDescription = $row['description'];
                $libraryGameAuthor = $row['author'];
                $libraryGameLink = $row['game_link'];
                $libraryGamePackageName = $row['game_package_name'];
                $libraryGameImageLink = $row['image_link'];
                $libraryGameRating = $row['rating'];
                $libraryGameClickCount = $row['click_count'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfGames, array(
                    '1' => $libraryGameId,
                    '2' => $libraryGameTitle,
                    '3' => $libraryGameDescription,
                    '4' => $libraryGameAuthor,
                    '5' => $libraryGameLink,
                    '6' => $libraryGamePackageName,
                    '7' => $libraryGameImageLink,
                    '8' => $libraryGameRating,
                    '9' => $isPublic,
                    'a' => $libraryGameClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function itemClickCountLibrary($type, $libraryItemId)
    {
        switch ($type) {
            case "app": {
                try {
                    $stmt = $this->con->prepare("UPDATE library_apps SET click_count = (click_count + 1),date_modified = ? 
                    WHERE library_apps.library_app_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("si", $dateModified, $libraryItemId);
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
                break;

            case "game": {
                try {
                    $stmt = $this->con->prepare("UPDATE library_games SET click_count = (click_count + 1),date_modified = ? 
                    WHERE library_games.library_game_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("si", $dateModified, $libraryItemId);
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
                break;

            case "video": {
                try {
                    $stmt = $this->con->prepare("UPDATE library_videos SET click_count = (click_count + 1),date_modified = ? 
                    WHERE library_videos.library_video_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("si", $dateModified, $libraryItemId);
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
                break;

            case "book": {
                try {
                    $stmt = $this->con->prepare("UPDATE library_books SET click_count = (click_count + 1),date_modified = ? 
                    WHERE library_books.library_book_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("si", $dateModified, $libraryItemId);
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
                break;

            default: {
                return false;
            }
                break;
        }
    }

    public function getIndividualApp($libraryAppId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title, description, subject_id,author,app_link,app_package_name,
            image_link,is_public,click_count,is_deleted,created_by_user_prime_id,created_by_user_account_id,
            created_by_user_sub_account_type, date_created, date_modified, rating, school_id FROM library_apps WHERE library_app_id = ?;");
            $stmt->bind_param("i", $libraryAppId);
            if ($stmt->execute()) {
                $stmt->bind_result($title, $description, $subjectId, $author, $appLink, $appPackageName,
                    $imageLink, $isPublic, $clickCount, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified, $rating, $schoolId);
                $stmt->fetch();
                $user = new user();
                $subject = new subject();
                $course = new course();
                $stream = new stream();
                $school = new school();

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $hasCourseSem = $subject->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                } else {
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                } else {
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $author;
                $returnArray["4"] = $appLink;

                $returnArray["5"] = $appPackageName;
                $returnArray["6"] = $imageLink;
                $returnArray["7"] = $isPublic;
                $returnArray["8"] = $clickCount;

                $returnArray["9"] = $isDeleted;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

                $returnArray["h"] = $subjectId;
                $returnArray["i"] = $subjectTitle;
                $returnArray["j"] = $subjectAbb;
                $returnArray["k"] = $subjectHasImage;
                $returnArray["l"] = $subjectImageLink;

                $returnArray["m"] = $streamId;
                $returnArray["n"] = $streamTitle;
                $returnArray["o"] = $streamAbb;
                $returnArray["p"] = $streamHasImage;
                $returnArray["q"] = $streamImageLink;

                $returnArray["r"] = $courseId;
                $returnArray["s"] = $courseTitle;
                $returnArray["t"] = $courseAbb;
                $returnArray["u"] = $courseHasImage;
                $returnArray["v"] = $courseImageLink;

                $returnArray["w"] = $courseYearId;
                $returnArray["x"] = $courseYearTitle;
                $returnArray["y"] = $courseYearAbb;
                $returnArray["z"] = $courseYearHasImage;
                $returnArray["a1"] = $courseYearImageLink;

                $returnArray["a2"] = $hasCourseSem;
                $returnArray["a3"] = $courseSemId;
                $returnArray["a4"] = $courseSemTitle;
                $returnArray["a5"] = $courseSemAbb;
                $returnArray["a6"] = $courseSemHasImage;
                $returnArray["a7"] = $courseSemImageLink;

                $returnArray["a8"] = $hasCourseUnit;
                $returnArray["a9"] = $courseUnitId;
                $returnArray["b1"] = $courseUnitTitle;
                $returnArray["b2"] = $courseUnitAbb;
                $returnArray["b3"] = $courseUnitHasImage;
                $returnArray["b4"] = $courseUnitImageLink;
                $returnArray["b5"] = $rating;

                $returnArray["b6"] = $schoolId;
                $returnArray["b7"] = $schoolTitle;
                $returnArray["b8"] = $schoolHasImage;
                $returnArray["b9"] = $schoolImageLink;
                $returnArray["c1"] = $schoolAbb;
                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualGame($libraryGameId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title, description, subject_id,author,game_link,game_package_name,
            image_link,is_public,click_count,is_deleted,created_by_user_prime_id,created_by_user_account_id,
            created_by_user_sub_account_type, date_created, date_modified, rating, school_id FROM library_games WHERE library_game_id = ?;");
            $stmt->bind_param("i", $libraryGameId);
            if ($stmt->execute()) {
                $stmt->bind_result($title, $description, $subjectId, $author, $gameLink, $gamePackageName,
                    $imageLink, $isPublic, $clickCount, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified, $rating,
                    $schoolId);
                $stmt->fetch();
                $user = new user();
                $subject = new subject();
                $course = new course();
                $stream = new stream();
                $school = new school();

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $hasCourseSem = $subject->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                } else {
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                } else {
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $author;
                $returnArray["4"] = $gameLink;

                $returnArray["5"] = $gamePackageName;
                $returnArray["6"] = $imageLink;
                $returnArray["7"] = $isPublic;
                $returnArray["8"] = $clickCount;

                $returnArray["9"] = $isDeleted;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

                $returnArray["h"] = $subjectId;
                $returnArray["i"] = $subjectTitle;
                $returnArray["j"] = $subjectAbb;
                $returnArray["k"] = $subjectHasImage;
                $returnArray["l"] = $subjectImageLink;

                $returnArray["m"] = $streamId;
                $returnArray["n"] = $streamTitle;
                $returnArray["o"] = $streamAbb;
                $returnArray["p"] = $streamHasImage;
                $returnArray["q"] = $streamImageLink;

                $returnArray["r"] = $courseId;
                $returnArray["s"] = $courseTitle;
                $returnArray["t"] = $courseAbb;
                $returnArray["u"] = $courseHasImage;
                $returnArray["v"] = $courseImageLink;

                $returnArray["w"] = $courseYearId;
                $returnArray["x"] = $courseYearTitle;
                $returnArray["y"] = $courseYearAbb;
                $returnArray["z"] = $courseYearHasImage;
                $returnArray["a1"] = $courseYearImageLink;

                $returnArray["a2"] = $hasCourseSem;
                $returnArray["a3"] = $courseSemId;
                $returnArray["a4"] = $courseSemTitle;
                $returnArray["a5"] = $courseSemAbb;
                $returnArray["a6"] = $courseSemHasImage;
                $returnArray["a7"] = $courseSemImageLink;

                $returnArray["a8"] = $hasCourseUnit;
                $returnArray["a9"] = $courseUnitId;
                $returnArray["b1"] = $courseUnitTitle;
                $returnArray["b2"] = $courseUnitAbb;
                $returnArray["b3"] = $courseUnitHasImage;
                $returnArray["b4"] = $courseUnitImageLink;
                $returnArray["b5"] = $rating;

                $returnArray["b6"] = $schoolId;
                $returnArray["b7"] = $schoolTitle;
                $returnArray["b8"] = $schoolHasImage;
                $returnArray["b9"] = $schoolImageLink;
                $returnArray["c1"] = $schoolAbb;
                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualBook($libraryBookId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title, description, subject_id,author,book_link,book_store_id,
            image_link,is_public,click_count,is_deleted,created_by_user_prime_id,created_by_user_account_id,
            created_by_user_sub_account_type, date_created, date_modified, number_of_pages, school_id FROM library_books WHERE library_book_id = ?;");
            $stmt->bind_param("i", $libraryBookId);
            if ($stmt->execute()) {
                $stmt->bind_result($title, $description, $subjectId, $author, $bookLink, $bookStoreId,
                    $imageLink, $isPublic, $clickCount, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified, $numberOfPages, $schoolId);
                $stmt->fetch();
                $user = new user();
                $subject = new subject();
                $course = new course();
                $stream = new stream();
                $school = new school();

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $hasCourseSem = $subject->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                } else {
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                } else {
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $author;
                $returnArray["4"] = $bookLink;

                $returnArray["5"] = $bookStoreId;
                $returnArray["6"] = $imageLink;
                $returnArray["7"] = $isPublic;
                $returnArray["8"] = $clickCount;

                $returnArray["9"] = $isDeleted;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

                $returnArray["h"] = $subjectId;
                $returnArray["i"] = $subjectTitle;
                $returnArray["j"] = $subjectAbb;
                $returnArray["k"] = $subjectHasImage;
                $returnArray["l"] = $subjectImageLink;

                $returnArray["m"] = $streamId;
                $returnArray["n"] = $streamTitle;
                $returnArray["o"] = $streamAbb;
                $returnArray["p"] = $streamHasImage;
                $returnArray["q"] = $streamImageLink;

                $returnArray["r"] = $courseId;
                $returnArray["s"] = $courseTitle;
                $returnArray["t"] = $courseAbb;
                $returnArray["u"] = $courseHasImage;
                $returnArray["v"] = $courseImageLink;

                $returnArray["w"] = $courseYearId;
                $returnArray["x"] = $courseYearTitle;
                $returnArray["y"] = $courseYearAbb;
                $returnArray["z"] = $courseYearHasImage;
                $returnArray["a1"] = $courseYearImageLink;

                $returnArray["a2"] = $hasCourseSem;
                $returnArray["a3"] = $courseSemId;
                $returnArray["a4"] = $courseSemTitle;
                $returnArray["a5"] = $courseSemAbb;
                $returnArray["a6"] = $courseSemHasImage;
                $returnArray["a7"] = $courseSemImageLink;

                $returnArray["a8"] = $hasCourseUnit;
                $returnArray["a9"] = $courseUnitId;
                $returnArray["b1"] = $courseUnitTitle;
                $returnArray["b2"] = $courseUnitAbb;
                $returnArray["b3"] = $courseUnitHasImage;
                $returnArray["b4"] = $courseUnitImageLink;

                $returnArray["b5"] = $numberOfPages;
                $returnArray["b6"] = $schoolId;
                $returnArray["b7"] = $schoolTitle;
                $returnArray["b8"] = $schoolHasImage;
                $returnArray["b9"] = $schoolImageLink;
                $returnArray["c1"] = $schoolAbb;
                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualVideo($libraryVideoId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title, description, subject_id,author,video_link,youtube_id,
            image_link,is_public,click_count,is_deleted,created_by_user_prime_id,created_by_user_account_id,
            created_by_user_sub_account_type, date_created, date_modified, duration, school_id FROM library_videos WHERE library_video_id = ?;");
            $stmt->bind_param("i", $libraryVideoId);
            if ($stmt->execute()) {
                $stmt->bind_result($title, $description, $subjectId, $author, $videoLink, $youtubeId,
                    $imageLink, $isPublic, $clickCount, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified, $duration,
                    $schoolId);
                $stmt->fetch();
                $user = new user();
                $subject = new subject();
                $course = new course();
                $stream = new stream();
                $school = new school();

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $hasCourseSem = $subject->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                } else {
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                } else {
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $author;
                $returnArray["4"] = $videoLink;

                $returnArray["5"] = $youtubeId;
                $returnArray["6"] = $imageLink;
                $returnArray["7"] = $isPublic;
                $returnArray["8"] = $clickCount;

                $returnArray["9"] = $isDeleted;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

                $returnArray["h"] = $subjectId;
                $returnArray["i"] = $subjectTitle;
                $returnArray["j"] = $subjectAbb;
                $returnArray["k"] = $subjectHasImage;
                $returnArray["l"] = $subjectImageLink;

                $returnArray["m"] = $streamId;
                $returnArray["n"] = $streamTitle;
                $returnArray["o"] = $streamAbb;
                $returnArray["p"] = $streamHasImage;
                $returnArray["q"] = $streamImageLink;

                $returnArray["r"] = $courseId;
                $returnArray["s"] = $courseTitle;
                $returnArray["t"] = $courseAbb;
                $returnArray["u"] = $courseHasImage;
                $returnArray["v"] = $courseImageLink;

                $returnArray["w"] = $courseYearId;
                $returnArray["x"] = $courseYearTitle;
                $returnArray["y"] = $courseYearAbb;
                $returnArray["z"] = $courseYearHasImage;
                $returnArray["a1"] = $courseYearImageLink;

                $returnArray["a2"] = $hasCourseSem;
                $returnArray["a3"] = $courseSemId;
                $returnArray["a4"] = $courseSemTitle;
                $returnArray["a5"] = $courseSemAbb;
                $returnArray["a6"] = $courseSemHasImage;
                $returnArray["a7"] = $courseSemImageLink;

                $returnArray["a8"] = $hasCourseUnit;
                $returnArray["a9"] = $courseUnitId;
                $returnArray["b1"] = $courseUnitTitle;
                $returnArray["b2"] = $courseUnitAbb;
                $returnArray["b3"] = $courseUnitHasImage;
                $returnArray["b4"] = $courseUnitImageLink;

                $returnArray["b5"] = $duration;
                $returnArray["b6"] = $schoolId;
                $returnArray["b7"] = $schoolTitle;
                $returnArray["b8"] = $schoolHasImage;
                $returnArray["b9"] = $schoolImageLink;
                $returnArray["c1"] = $schoolAbb;
                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllStudentVideosList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $general = new general();

            $studentSubjectList = $library->getLibraryStudentSubjectList($userAccountId);

            $responseListOfVideos = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];
                $queryListOfVideos = "select library_video_id, video_link, title,
                description, youtube_id, image_link, author, duration, date_created
                from library_videos where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_created desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);

                while ($row = mysqli_fetch_array($resultListOfVideos)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);
                    array_push($responseListOfVideos, array(
                        '1' => $row['library_video_id'],
                        '2' => $row['video_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['youtube_id'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['duration'],
                        '9' => $dateCreated
                    ));
                }
            }

            /*$creationDate = array();
            foreach ($responseListOfVideos as $key => $row) {
                $price[$key] = $row['9'];
            }

            array_multisort($creationDate, SORT_DESC, $responseListOfVideos);*/

            $key = '9';
            $responseListOfVideos = $general->valSortDes($responseListOfVideos, $key);

            //$responseListOfVideos = preg_replace('/[^[:print:]]/', '', $responseListOfVideos);

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllTeacherVideosList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryTeacherSubjectList($userAccountId);

            $responseListOfVideos = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfVideos = "select library_video_id, video_link, title,
                description, youtube_id, image_link, author, duration, date_created
                from library_videos where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);

                while ($row = mysqli_fetch_array($resultListOfVideos)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfVideos, array(
                        '1' => $row['library_video_id'],
                        '2' => $row['video_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['youtube_id'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['duration'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfVideos as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfVideos);

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllSchoolAdminVideosList($schoolId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibrarySchoolSubjectList($schoolId);

            $responseListOfVideos = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfVideos = "select library_video_id, video_link, title,
                description, youtube_id, image_link, author, duration, date_created
                from library_videos where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);

                while ($row = mysqli_fetch_array($resultListOfVideos)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfVideos, array(
                        '1' => $row['library_video_id'],
                        '2' => $row['video_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['youtube_id'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['duration'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfVideos as $key => $row) {
                $price[$key] = $row['9'];
            }

            array_multisort($creationDate, SORT_DESC, $responseListOfVideos);

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllStudentAppsList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryStudentSubjectList($userAccountId);

            $responseListOfApps = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfApps = "select library_app_id, app_link, title, app_package_name,
                description, image_link, author, rating, date_created
                from library_apps where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfApps = mysqli_query($this->con, $queryListOfApps);

                while ($row = mysqli_fetch_array($resultListOfApps)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfApps, array(
                        '1' => $row['library_app_id'],
                        '2' => $row['app_link'],
                        '3' => $row['title'],
                        '4' => $row['app_package_name'],
                        '5' => $row['description'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['rating'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfApps as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfApps);

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllTeacherAppsList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryTeacherSubjectList($userAccountId);

            $responseListOfApps = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfApps = "select library_app_id, app_link, title, app_package_name,
                description, image_link, author, rating, date_created
                from library_apps where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfApps = mysqli_query($this->con, $queryListOfApps);

                while ($row = mysqli_fetch_array($resultListOfApps)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfApps, array(
                        '1' => $row['library_app_id'],
                        '2' => $row['app_link'],
                        '3' => $row['title'],
                        '4' => $row['app_package_name'],
                        '5' => $row['description'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['rating'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfApps as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfApps);

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllSchoolAdminAppsList($schoolId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibrarySchoolSubjectList($schoolId);

            $responseListOfApps = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfApps = "select library_app_id, app_link, title, app_package_name,
                description, image_link, author, rating, date_created
                from library_apps where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfApps = mysqli_query($this->con, $queryListOfApps);

                while ($row = mysqli_fetch_array($resultListOfApps)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfApps, array(
                        '1' => $row['library_app_id'],
                        '2' => $row['app_link'],
                        '3' => $row['title'],
                        '4' => $row['app_package_name'],
                        '5' => $row['description'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['rating'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfApps as $key => $row) {
                $price[$key] = $row['9'];
            }

            array_multisort($creationDate, SORT_DESC, $responseListOfApps);

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllStudentBooksList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryStudentSubjectList($userAccountId);

            $responseListOfBooks = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfBooks = "select library_book_id, book_link, title, description,
                book_store_id, image_link, author, number_of_pages, date_created
                from library_books where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic)
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                mysqli_set_charset($this->con ,'utf8' );
                $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);

                while ($row = mysqli_fetch_array($resultListOfBooks)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfBooks, array(
                        '1' => $row['library_book_id'],
                        '2' => $row['book_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['book_store_id'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['number_of_pages'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfBooks as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfBooks);

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllTeacherBooksList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryTeacherSubjectList($userAccountId);

            $responseListOfBooks = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfBooks = "select library_book_id, book_link, title, description,
                book_store_id, image_link, author, number_of_pages, date_created
                from library_books where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic)
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);

                while ($row = mysqli_fetch_array($resultListOfBooks)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfBooks, array(
                        '1' => $row['library_book_id'],
                        '2' => $row['book_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['book_store_id'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['number_of_pages'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfBooks as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfBooks);

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllSchoolAdminBooksList($schoolId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibrarySchoolSubjectList($schoolId);

            $responseListOfBooks = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfBooks = "select library_book_id, book_link, title, description,
                book_store_id, image_link, author, number_of_pages, date_created
                from library_books where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic)
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);

                while ($row = mysqli_fetch_array($resultListOfBooks)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfBooks, array(
                        '1' => $row['library_book_id'],
                        '2' => $row['book_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['book_store_id'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['number_of_pages'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfBooks as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfBooks);

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllStudentGamesList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryStudentSubjectList($userAccountId);

            $responseListOfGames = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfGames = "select library_game_id, game_link, title, game_package_name,
                description, image_link, author, rating, date_created
                from library_games where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

                while ($row = mysqli_fetch_array($resultListOfGames)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfGames, array(
                        '1' => $row['library_game_id'],
                        '2' => $row['game_link'],
                        '3' => $row['title'],
                        '4' => $row['description'],
                        '5' => $row['game_package_name'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['rating'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfGames as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfGames);

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllTeacherGamesList($schoolId, $userAccountId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibraryTeacherSubjectList($userAccountId);

            $responseListOfGames = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfGames = "select library_game_id, game_link, title, game_package_name,
                description, image_link, author, rating, date_created
                from library_games where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

                while ($row = mysqli_fetch_array($resultListOfGames)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfGames, array(
                        '1' => $row['library_game_id'],
                        '2' => $row['game_link'],
                        '3' => $row['title'],
                        '4' => $row['game_package_name'],
                        '5' => $row['description'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['rating'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfGames as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfGames);

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLibraryAllSchoolAdminGamesList($schoolId)
    {
        try {
            $isDeleted = 0;
            $isPublic = 1;

            $library = new library();
            $studentSubjectList = $library->getLibrarySchoolSubjectList($schoolId);

            $responseListOfGames = array();
            foreach ($studentSubjectList as $key => $value) {
                $subjectId = $value['1'];

                $queryListOfGames = "select library_game_id, game_link, title, game_package_name,
                description, image_link, author, rating, date_created
                from library_games where (is_deleted = $isDeleted and subject_id = $subjectId and is_public = $isPublic) 
                or (is_deleted = $isDeleted and subject_id = $subjectId and school_id = $schoolId) order by date_modified desc;";
                $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

                while ($row = mysqli_fetch_array($resultListOfGames)) {
                    $dateCreated = $row['date_created'];
                    $dateCreated = strtotime($dateCreated);

                    array_push($responseListOfGames, array(
                        '1' => $row['library_game_id'],
                        '2' => $row['game_link'],
                        '3' => $row['title'],
                        '4' => $row['game_package_name'],
                        '5' => $row['description'],
                        '6' => $row['image_link'],
                        '7' => $row['author'],
                        '8' => $row['rating'],
                        '9' => $dateCreated
                    ));
                }
            }

            $creationDate = array();
            foreach ($responseListOfGames as $key => $row) {
                $price[$key] = $row['9'];
            }
            array_multisort($creationDate, SORT_DESC, $responseListOfGames);

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createHelp($parent, $forUserAccountType, $youtubeId,
                               $videoLink, $imageLink, $title, $description,
                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO help (parent, is_deleted, for_user_account_type, video_link,
            image_link,title,description, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,youtube_id,click_count) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("sisssssiissssi", $parent, $isDeleted, $forUserAccountType, $videoLink,
                $imageLink, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateCreated, $dateCreated, $youtubeId, $isDeleted);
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

    public function updateHelp($parent, $forUserAccountType, $youtubeId,
                               $videoLink, $imageLink, $title, $description,
                               $helpId, $isDeleted, $userPrimeId, $userAccountId,
                               $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE help SET parent = ?, is_deleted = ?, for_user_account_type = ?, video_link = ?,
            image_link = ?,title = ?,description = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,youtube_id = ? WHERE help.help_id = ?;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("sisssssiisssi", $parent, $isDeleted, $forUserAccountType, $videoLink,
                $imageLink, $title, $description, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $youtubeId, $helpId);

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

    public function getManageContentTeacherVideosList($userPrimeId,$userAccountId,
                                                      $userSubAccountType,$isDeleted)
    {
        try {
            $school = new school();
            $subject = new subject();

            $queryListOfVideos = "select library_video_id, youtube_id, video_link, image_link,
            click_count, author, duration, title, description,
            is_public, school_id, subject_id, date_created
            from library_videos where is_deleted = $isDeleted and created_by_user_prime_id = $userPrimeId
            and created_by_user_account_id = $userAccountId and created_by_user_sub_account_type = '$userSubAccountType'
            order by date_modified desc;";
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            $responseListOfVideos = array();

            while ($row = mysqli_fetch_array($resultListOfVideos)) {

                $libraryVideoId = $row['library_video_id'];
                $libraryVideoYoutubeId = $row['youtube_id'];
                $libraryVideoLink = $row['video_link'];
                $libraryVideoImageLink = $row['image_link'];
                $libraryVideoClickCount = $row['click_count'];
                $libraryVideoAuthor = $row['author'];
                $libraryVideoDuration = $row['duration'];
                $libraryVideoTitle = $row['title'];
                $libraryVideoDescription = $row['description'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('jS F l');

                array_push($responseListOfVideos, array(
                    '1' => $libraryVideoId,
                    '2' => $libraryVideoTitle,
                    '3' => $libraryVideoDescription,
                    '4' => $libraryVideoAuthor,
                    '5' => $libraryVideoLink,
                    '6' => $libraryVideoImageLink,
                    '7' => $libraryVideoYoutubeId,
                    '8' => $libraryVideoDuration,
                    '9' => $isPublic,
                    'a' => $libraryVideoClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function bulkVideosUpload($csvFile, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        try{
            $library = new library();
            //skip first line
            fgetcsv($csvFile);
            $response = array();
            $iteratorSuccess = 0;
            $iteratorFailed = 0;

            $iteratorCreateSuccess = 0;
            $iteratorCreateFailed = 0;

            $iteratorUpdateSuccess = 0;
            $iteratorUpdateFailed = 0;

            //parse data from csv file line by line
            while (($line = fgetcsv($csvFile)) !== FALSE) {
                /*Arrange variables*/
                $libraryVideoId = $line[0];
                $subjectId = $line[1];
                //$isCoaching = $line[2];
                $videoLink = $line[3];

                $youtubeId = $line[4];
                $imageLink = $line[5];
                $author = $line[6];
                $title = $line[7];
                $duration = $line[8];

                $description = $line[9];
                $isPublic = $line[10];
                $isDeleted = $line[11];

                if ($libraryVideoId == 0) {
                    /*Create*/
                    if ($library->createVideoLibrary($schoolId, $subjectId, $isPublic,
                        $youtubeId, $videoLink, $imageLink, $author,
                        $duration, $title, $description,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $iteratorSuccess++;
                        $iteratorCreateSuccess++;
                    } else {
                        $iteratorFailed++;
                        $iteratorCreateFailed++;
                    }
                } else {
                    /*Update*/
                    $currentSchoolId = $library->getSchoolIdFromLibraryVideoId($libraryVideoId);
                    if($currentSchoolId == $schoolId){
                        if ($library->updateVideoLibrary($schoolId, $subjectId, $isPublic,
                            $youtubeId, $videoLink, $imageLink, $author,
                            $duration, $title, $description,
                            $libraryVideoId, $isDeleted,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $iteratorSuccess++;
                            $iteratorUpdateSuccess++;
                        } else {
                            $iteratorFailed++;
                            $iteratorUpdateFailed++;
                        }
                    }
                }
            }

            $response['result'] = true;
            $response['success'] = $iteratorSuccess;
            $response['failed'] = $iteratorFailed;
            $response['create_success'] = $iteratorCreateSuccess;
            $response['create_failed'] = $iteratorCreateFailed;
            $response['update_success'] = $iteratorUpdateSuccess;
            $response['update_failed'] = $iteratorUpdateFailed;
            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromLibraryVideoId($libraryVideoId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM library_videos WHERE library_video_id = ?;");
            $stmt->bind_param("i", $libraryVideoId);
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

    public function bulkAppsUpload($csvFile, $userPrimeId, $userAccountId,
                                   $userSubAccountType, $schoolId)
    {
        try{
            $library = new library();
            //skip first line
            fgetcsv($csvFile);
            $response = array();
            $iteratorSuccess = 0;
            $iteratorFailed = 0;

            $iteratorCreateSuccess = 0;
            $iteratorCreateFailed = 0;

            $iteratorUpdateSuccess = 0;
            $iteratorUpdateFailed = 0;

            //parse data from csv file line by line
            while (($line = fgetcsv($csvFile)) !== FALSE) {
                /*Arrange variables*/
                $libraryAppId = $line[0];
                $subjectId = $line[1];
                //$isCoaching = $line[2];
                $appLink = $line[3];

                $packageName = $line[4];
                $imageLink = $line[5];
                $author = $line[6];
                $title = $line[7];
                $ratings = $line[8];

                $description = $line[9];
                $isPublic = $line[10];
                $isDeleted = $line[11];

                if ($libraryAppId == 0) {
                    /*Create*/
                    if ($library->createAppLibrary($schoolId, $subjectId, $appLink,
                        $packageName, $imageLink, $title, $description,
                        $author, $isPublic, $ratings,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $iteratorSuccess++;
                        $iteratorCreateSuccess++;
                    } else {
                        $iteratorFailed++;
                        $iteratorCreateFailed++;
                    }
                } else {
                    /*Update*/
                    $currentSchoolId = $library->getSchoolIdFromLibraryAppId($libraryAppId);
                    if($currentSchoolId == $schoolId){
                        if ($library->updateAppLibrary($schoolId, $subjectId, $appLink,
                            $packageName, $imageLink, $title, $description,
                            $author, $isPublic, $ratings,
                            $isDeleted, $libraryAppId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $iteratorSuccess++;
                            $iteratorUpdateSuccess++;
                        } else {
                            $iteratorFailed++;
                            $iteratorUpdateFailed++;
                        }
                    }
                }
            }

            $response['result'] = true;
            $response['success'] = $iteratorSuccess;
            $response['failed'] = $iteratorFailed;
            $response['create_success'] = $iteratorCreateSuccess;
            $response['create_failed'] = $iteratorCreateFailed;
            $response['update_success'] = $iteratorUpdateSuccess;
            $response['update_failed'] = $iteratorUpdateFailed;
            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function bulkGamesUpload($csvFile, $userPrimeId, $userAccountId,
                                    $userSubAccountType, $schoolId)
    {
        try{
            $library = new library();
            //skip first line
            fgetcsv($csvFile);
            $response = array();
            $iteratorSuccess = 0;
            $iteratorFailed = 0;

            $iteratorCreateSuccess = 0;
            $iteratorCreateFailed = 0;

            $iteratorUpdateSuccess = 0;
            $iteratorUpdateFailed = 0;

            //parse data from csv file line by line
            while (($line = fgetcsv($csvFile)) !== FALSE) {
                /*Arrange variables*/
                $libraryGameId = $line[0];
                $subjectId = $line[1];
                //$isCoaching = $line[2];
                $gameLink = $line[3];

                $packageName = $line[4];
                $imageLink = $line[5];
                $author = $line[6];
                $title = $line[7];
                $ratings = $line[8];

                $description = $line[9];
                $isPublic = $line[10];
                $isDeleted = $line[11];

                if ($libraryGameId == 0) {
                    /*Create*/
                    if ($library->createGameLibrary($schoolId, $subjectId, $gameLink,
                        $packageName, $imageLink, $title, $description,
                        $author, $isPublic, $ratings,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $iteratorSuccess++;
                        $iteratorCreateSuccess++;
                    } else {
                        $iteratorFailed++;
                        $iteratorCreateFailed++;
                    }
                } else {
                    /*Update*/
                    $currentSchoolId = $library->getSchoolIdFromLibraryGameId($libraryGameId);
                    if($currentSchoolId == $schoolId){
                        if ($library->updateGameLibrary($schoolId, $subjectId, $gameLink,
                            $packageName, $imageLink, $title, $description,
                            $author, $isPublic, $ratings,
                            $isDeleted, $libraryGameId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $iteratorSuccess++;
                            $iteratorUpdateSuccess++;
                        } else {
                            $iteratorFailed++;
                            $iteratorUpdateFailed++;
                        }
                    }
                }
            }

            $response['result'] = true;
            $response['success'] = $iteratorSuccess;
            $response['failed'] = $iteratorFailed;
            $response['create_success'] = $iteratorCreateSuccess;
            $response['create_failed'] = $iteratorCreateFailed;
            $response['update_success'] = $iteratorUpdateSuccess;
            $response['update_failed'] = $iteratorUpdateFailed;
            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromLibraryGameId($libraryGameId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM library_games WHERE library_game_id = ?;");
            $stmt->bind_param("i", $libraryGameId);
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

    private function getSchoolIdFromLibraryAppId($libraryAppId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM library_apps WHERE library_app_id = ?;");
            $stmt->bind_param("i", $libraryAppId);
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

    public function bulkBooksUpload($csvFile, $userPrimeId, $userAccountId,
                                    $userSubAccountType, $schoolId)
    {
        try{
            $library = new library();
            //skip first line
            fgetcsv($csvFile);
            $response = array();
            $iteratorSuccess = 0;
            $iteratorFailed = 0;

            $iteratorCreateSuccess = 0;
            $iteratorCreateFailed = 0;

            $iteratorUpdateSuccess = 0;
            $iteratorUpdateFailed = 0;

            //parse data from csv file line by line
            while (($line = fgetcsv($csvFile)) !== FALSE) {
                /*Arrange variables*/
                $libraryBookId = $line[0];
                $subjectId = $line[1];
                //$isCoaching = $line[2];
                $bookLink = $line[3];

                $bookStoreId = $line[4];
                $imageLink = $line[5];
                $author = $line[6];
                $title = $line[7];
                $numberOfPages = $line[8];

                $description = $line[9];
                $isPublic = $line[10];
                $isDeleted = $line[11];

                if ($libraryBookId == 0) {
                    /*Create*/
                    if ($library->createBookLibrary($schoolId, $subjectId, $bookLink,
                        $bookStoreId, $imageLink, $title, $description,
                        $author, $isPublic, $numberOfPages,
                        $userPrimeId, $userAccountId, $userSubAccountType)
                    ) {
                        $iteratorSuccess++;
                        $iteratorCreateSuccess++;
                    } else {
                        $iteratorFailed++;
                        $iteratorCreateFailed++;
                    }
                } else {
                    /*Update*/
                    $currentSchoolId = $library->getSchoolIdFromLibraryBookId($libraryBookId);
                    if($currentSchoolId == $schoolId){
                        if ($library->updateBookLibrary($schoolId, $subjectId, $bookLink,
                            $bookStoreId, $imageLink, $title, $description,
                            $author, $isPublic, $numberOfPages,
                            $isDeleted, $libraryBookId,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {
                            $iteratorSuccess++;
                            $iteratorUpdateSuccess++;
                        } else {
                            $iteratorFailed++;
                            $iteratorUpdateFailed++;
                        }
                    }
                }
            }

            $response['result'] = true;
            $response['success'] = $iteratorSuccess;
            $response['failed'] = $iteratorFailed;
            $response['create_success'] = $iteratorCreateSuccess;
            $response['create_failed'] = $iteratorCreateFailed;
            $response['update_success'] = $iteratorUpdateSuccess;
            $response['update_failed'] = $iteratorUpdateFailed;
            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromLibraryBookId($libraryBookId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM library_books WHERE library_book_id = ?;");
            $stmt->bind_param("i", $libraryBookId);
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

    public function getManageContentSubjectVideosList($isDeleted, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $queryListOfVideos = "select library_video_id, youtube_id, video_link, image_link,
            click_count, author, duration, title, description,
            is_public, school_id, date_created
            from library_videos where is_deleted = $isDeleted and subject_id = $subjectId
            order by date_modified desc;";
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            $responseListOfVideos = array();

            while ($row = mysqli_fetch_array($resultListOfVideos)) {

                $libraryVideoId = $row['library_video_id'];
                $libraryVideoYoutubeId = $row['youtube_id'];
                $libraryVideoLink = $row['video_link'];
                $libraryVideoImageLink = $row['image_link'];
                $libraryVideoClickCount = $row['click_count'];
                $libraryVideoAuthor = $row['author'];
                $libraryVideoDuration = $row['duration'];
                $libraryVideoTitle = $row['title'];
                $libraryVideoDescription = $row['description'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfVideos, array(
                    '1' => $libraryVideoId,
                    '2' => $libraryVideoTitle,
                    '3' => $libraryVideoDescription,
                    '4' => $libraryVideoAuthor,
                    '5' => $libraryVideoLink,
                    '6' => $libraryVideoImageLink,
                    '7' => $libraryVideoYoutubeId,
                    '8' => $libraryVideoDuration,
                    '9' => $isPublic,
                    'a' => $libraryVideoClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentVideosAllSchoolList($isDeleted, $schoolId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $queryListOfVideos = "select library_video_id, youtube_id, video_link, image_link,
            click_count, author, duration, title, description,
            is_public, subject_id, date_created
            from library_videos where is_deleted = $isDeleted and school_id = $schoolId
            order by date_modified desc;";
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            $responseListOfVideos = array();

            while ($row = mysqli_fetch_array($resultListOfVideos)) {

                $libraryVideoId = $row['library_video_id'];
                $libraryVideoYoutubeId = $row['youtube_id'];
                $libraryVideoLink = $row['video_link'];
                $libraryVideoImageLink = $row['image_link'];
                $libraryVideoClickCount = $row['click_count'];
                $libraryVideoAuthor = $row['author'];
                $libraryVideoDuration = $row['duration'];
                $libraryVideoTitle = $row['title'];
                $libraryVideoDescription = $row['description'];

                $isPublic = $row['is_public'];

                $subjectId = $row['subject_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfVideos, array(
                    '1' => $libraryVideoId,
                    '2' => $libraryVideoTitle,
                    '3' => $libraryVideoDescription,
                    '4' => $libraryVideoAuthor,
                    '5' => $libraryVideoLink,
                    '6' => $libraryVideoImageLink,
                    '7' => $libraryVideoYoutubeId,
                    '8' => $libraryVideoDuration,
                    '9' => $isPublic,
                    'a' => $libraryVideoClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentTeacherSubjectVideosList($userPrimeId, $userAccountId, $userSubAccountType,
                                                             $isDeleted, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $queryListOfVideos = "select library_video_id, youtube_id, video_link, image_link,
            click_count, author, duration, title, description,
            is_public, school_id, date_created
            from library_videos where is_deleted = $isDeleted and created_by_user_prime_id = $userPrimeId
            and created_by_user_account_id = $userAccountId and created_by_user_sub_account_type = '$userSubAccountType'
            order by date_modified desc;";
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            $responseListOfVideos = array();

            while ($row = mysqli_fetch_array($resultListOfVideos)) {

                $libraryVideoId = $row['library_video_id'];
                $libraryVideoYoutubeId = $row['youtube_id'];
                $libraryVideoLink = $row['video_link'];
                $libraryVideoImageLink = $row['image_link'];
                $libraryVideoClickCount = $row['click_count'];
                $libraryVideoAuthor = $row['author'];
                $libraryVideoDuration = $row['duration'];
                $libraryVideoTitle = $row['title'];
                $libraryVideoDescription = $row['description'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('jS F l');

                array_push($responseListOfVideos, array(
                    '1' => $libraryVideoId,
                    '2' => $libraryVideoTitle,
                    '3' => $libraryVideoDescription,
                    '4' => $libraryVideoAuthor,
                    '5' => $libraryVideoLink,
                    '6' => $libraryVideoImageLink,
                    '7' => $libraryVideoYoutubeId,
                    '8' => $libraryVideoDuration,
                    '9' => $isPublic,
                    'a' => $libraryVideoClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentVideosSchoolSubjectList($isDeleted, $schoolId, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $queryListOfVideos = "select library_video_id, youtube_id, video_link, image_link,
            click_count, author, duration, title, description, is_public, date_created
            from library_videos where is_deleted = $isDeleted and school_id = $schoolId
            and subject_id = $subjectId order by date_modified desc;";
            $resultListOfVideos = mysqli_query($this->con, $queryListOfVideos);
            $responseListOfVideos = array();

            while ($row = mysqli_fetch_array($resultListOfVideos)) {

                $libraryVideoId = $row['library_video_id'];
                $libraryVideoYoutubeId = $row['youtube_id'];
                $libraryVideoLink = $row['video_link'];
                $libraryVideoImageLink = $row['image_link'];
                $libraryVideoClickCount = $row['click_count'];
                $libraryVideoAuthor = $row['author'];
                $libraryVideoDuration = $row['duration'];
                $libraryVideoTitle = $row['title'];
                $libraryVideoDescription = $row['description'];

                $isPublic = $row['is_public'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfVideos, array(
                    '1' => $libraryVideoId,
                    '2' => $libraryVideoTitle,
                    '3' => $libraryVideoDescription,
                    '4' => $libraryVideoAuthor,
                    '5' => $libraryVideoLink,
                    '6' => $libraryVideoImageLink,
                    '7' => $libraryVideoYoutubeId,
                    '8' => $libraryVideoDuration,
                    '9' => $isPublic,
                    'a' => $libraryVideoClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfVideos)) {
                return $responseListOfVideos;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentAppsAllSchoolList($isDeleted, $schoolId)
    {
        try {
            $school = new school();
            $subject = new subject();
            $queryListOfApps = "select library_app_id, title, description, author,
            app_link, app_package_name, image_link, rating, click_count, is_public,
            subject_id, date_created from library_apps where is_deleted = $isDeleted 
            and school_id = $schoolId order by date_modified desc;";
            $resultListOfApps = mysqli_query($this->con, $queryListOfApps);
            $responseListOfApps = array();

            while ($row = mysqli_fetch_array($resultListOfApps)) {
                $libraryAppId = $row['library_app_id'];
                $libraryAppTitle = $row['title'];
                $libraryAppDescription = $row['description'];
                $libraryAppAuthor = $row['author'];
                $libraryAppLink = $row['app_link'];
                $libraryAppPackageName = $row['app_package_name'];
                $libraryAppImageLink = $row['image_link'];
                $libraryAppRating = $row['rating'];
                $libraryAppClickCount = $row['click_count'];
                $isPublic = $row['is_public'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfApps, array(
                    '1' => $libraryAppId,
                    '2' => $libraryAppTitle,
                    '3' => $libraryAppDescription,
                    '4' => $libraryAppAuthor,
                    '5' => $libraryAppLink,
                    '6' => $libraryAppPackageName,
                    '7' => $libraryAppImageLink,
                    '8' => $libraryAppRating,
                    '9' => $isPublic,
                    'a' => $libraryAppClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentAppsSchoolSubjectList($isDeleted, $schoolId, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();
            $queryListOfApps = "select library_app_id, title, description, author,
            app_link, app_package_name, image_link, rating, click_count, is_public,
            date_created from library_apps where is_deleted = $isDeleted 
            and school_id = $schoolId and subject_id = $subjectId order by date_modified desc;";
            $resultListOfApps = mysqli_query($this->con, $queryListOfApps);
            $responseListOfApps = array();

            while ($row = mysqli_fetch_array($resultListOfApps)) {
                $libraryAppId = $row['library_app_id'];
                $libraryAppTitle = $row['title'];
                $libraryAppDescription = $row['description'];
                $libraryAppAuthor = $row['author'];
                $libraryAppLink = $row['app_link'];
                $libraryAppPackageName = $row['app_package_name'];
                $libraryAppImageLink = $row['image_link'];
                $libraryAppRating = $row['rating'];
                $libraryAppClickCount = $row['click_count'];
                $isPublic = $row['is_public'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfApps, array(
                    '1' => $libraryAppId,
                    '2' => $libraryAppTitle,
                    '3' => $libraryAppDescription,
                    '4' => $libraryAppAuthor,
                    '5' => $libraryAppLink,
                    '6' => $libraryAppPackageName,
                    '7' => $libraryAppImageLink,
                    '8' => $libraryAppRating,
                    '9' => $isPublic,
                    'a' => $libraryAppClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentSubjectAppsList($isDeleted, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();
            $queryListOfApps = "select library_app_id, title, description, author,
            app_link, app_package_name, image_link, rating, click_count, is_public,
            school_id, date_created
            from library_apps where is_deleted = $isDeleted and subject_id = $subjectId
            order by date_modified desc;";
            $resultListOfApps = mysqli_query($this->con, $queryListOfApps);
            $responseListOfApps = array();

            while ($row = mysqli_fetch_array($resultListOfApps)) {
                $libraryAppId = $row['library_app_id'];
                $libraryAppTitle = $row['title'];
                $libraryAppDescription = $row['description'];
                $libraryAppAuthor = $row['author'];
                $libraryAppLink = $row['app_link'];
                $libraryAppPackageName = $row['app_package_name'];
                $libraryAppImageLink = $row['image_link'];
                $libraryAppRating = $row['rating'];
                $libraryAppClickCount = $row['click_count'];
                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfApps, array(
                    '1' => $libraryAppId,
                    '2' => $libraryAppTitle,
                    '3' => $libraryAppDescription,
                    '4' => $libraryAppAuthor,
                    '5' => $libraryAppLink,
                    '6' => $libraryAppPackageName,
                    '7' => $libraryAppImageLink,
                    '8' => $libraryAppRating,
                    '9' => $isPublic,
                    'a' => $libraryAppClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfApps)) {
                return $responseListOfApps;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentBooksAllSchoolList($isDeleted, $schoolId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfBooks = array();
            $queryListOfBooks = "select library_book_id, title, description, author, book_link,
            book_store_id, image_link, number_of_pages, click_count, is_public,
            subject_id, date_created from library_books where is_deleted = $isDeleted 
            and school_id = $schoolId order by date_modified desc;";
            $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);

            while ($row = mysqli_fetch_array($resultListOfBooks)) {

                $libraryBookId = $row['library_book_id'];
                $libraryBookTitle = $row['title'];
                $libraryBookDescription = $row['description'];
                $libraryBookAuthor = $row['author'];
                $libraryBookLink = $row['book_link'];
                $libraryBookStoreId = $row['book_store_id'];
                $libraryBookImageLink = $row['image_link'];
                $libraryBookNumberOfPages = $row['number_of_pages'];
                $libraryBookClickCount = $row['click_count'];

                $isPublic = $row['is_public'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfBooks, array(
                    '1' => $libraryBookId,
                    '2' => $libraryBookTitle,
                    '3' => $libraryBookDescription,
                    '4' => $libraryBookAuthor,
                    '5' => $libraryBookStoreId,
                    '6' => $libraryBookLink,
                    '7' => $libraryBookImageLink,
                    '8' => $libraryBookNumberOfPages,
                    '9' => $isPublic,
                    'a' => $libraryBookClickCount,

                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentBooksSchoolSubjectList($isDeleted, $schoolId, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfBooks = array();
            $queryListOfBooks = "select library_book_id, title, description, author, book_link,
            book_store_id, image_link, number_of_pages, click_count, is_public,
            date_created from library_books where is_deleted = $isDeleted 
            and school_id = $schoolId and subject_id = $subjectId order by date_modified desc;";
            $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);
            while ($row = mysqli_fetch_array($resultListOfBooks)) {

                $libraryBookId = $row['library_book_id'];
                $libraryBookTitle = $row['title'];
                $libraryBookDescription = $row['description'];
                $libraryBookAuthor = $row['author'];
                $libraryBookLink = $row['book_link'];
                $libraryBookStoreId = $row['book_store_id'];
                $libraryBookImageLink = $row['image_link'];
                $libraryBookNumberOfPages = $row['number_of_pages'];
                $libraryBookClickCount = $row['click_count'];

                $isPublic = $row['is_public'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfBooks, array(
                    '1' => $libraryBookId,
                    '2' => $libraryBookTitle,
                    '3' => $libraryBookDescription,
                    '4' => $libraryBookAuthor,
                    '5' => $libraryBookStoreId,
                    '6' => $libraryBookLink,
                    '7' => $libraryBookImageLink,
                    '8' => $libraryBookNumberOfPages,
                    '9' => $isPublic,
                    'a' => $libraryBookClickCount,

                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentSubjectBooksList($isDeleted, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfBooks = array();
            $queryListOfBooks = "select library_book_id, title, description, author, book_link,
            book_store_id, image_link, number_of_pages, click_count, is_public,
            school_id, date_created from library_books where is_deleted = $isDeleted 
            and subject_id = $subjectId order by date_modified desc;";
            $resultListOfBooks = mysqli_query($this->con, $queryListOfBooks);

            while ($row = mysqli_fetch_array($resultListOfBooks)) {

                $libraryBookId = $row['library_book_id'];
                $libraryBookTitle = $row['title'];
                $libraryBookDescription = $row['description'];
                $libraryBookAuthor = $row['author'];
                $libraryBookLink = $row['book_link'];
                $libraryBookStoreId = $row['book_store_id'];
                $libraryBookImageLink = $row['image_link'];
                $libraryBookNumberOfPages = $row['number_of_pages'];
                $libraryBookClickCount = $row['click_count'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfBooks, array(
                    '1' => $libraryBookId,
                    '2' => $libraryBookTitle,
                    '3' => $libraryBookDescription,
                    '4' => $libraryBookAuthor,
                    '5' => $libraryBookStoreId,
                    '6' => $libraryBookLink,
                    '7' => $libraryBookImageLink,
                    '8' => $libraryBookNumberOfPages,
                    '9' => $isPublic,
                    'a' => $libraryBookClickCount,

                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfBooks)) {
                return $responseListOfBooks;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentGamesAllSchoolList($isDeleted, $schoolId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfGames = array();
            $queryListOfGames = "select library_game_id, title, description, author,
            game_link, game_package_name, image_link, rating, click_count, is_public,
            subject_id, date_created from library_games where is_deleted = $isDeleted 
            and school_id = $schoolId order by date_modified desc;";
            $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

            while ($row = mysqli_fetch_array($resultListOfGames)) {
                $libraryGameId = $row['library_game_id'];
                $libraryGameTitle = $row['title'];
                $libraryGameDescription = $row['description'];
                $libraryGameAuthor = $row['author'];
                $libraryGameLink = $row['game_link'];
                $libraryGamePackageName = $row['game_package_name'];
                $libraryGameImageLink = $row['image_link'];
                $libraryGameRating = $row['rating'];
                $libraryGameClickCount = $row['click_count'];

                $isPublic = $row['is_public'];
                $subjectId = $row['subject_id'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfGames, array(
                    '1' => $libraryGameId,
                    '2' => $libraryGameTitle,
                    '3' => $libraryGameDescription,
                    '4' => $libraryGameAuthor,
                    '5' => $libraryGameLink,
                    '6' => $libraryGamePackageName,
                    '7' => $libraryGameImageLink,
                    '8' => $libraryGameRating,
                    '9' => $isPublic,
                    'a' => $libraryGameClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentGamesSchoolSubjectList($isDeleted, $schoolId, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfGames = array();
            $queryListOfGames = "select library_game_id, title, description, author,
            game_link, game_package_name, image_link, rating, click_count, is_public,
            date_created from library_games where is_deleted = $isDeleted 
            and subject_id = $subjectId and school_id = $schoolId order by date_modified desc;";
            $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

            while ($row = mysqli_fetch_array($resultListOfGames)) {
                $libraryGameId = $row['library_game_id'];
                $libraryGameTitle = $row['title'];
                $libraryGameDescription = $row['description'];
                $libraryGameAuthor = $row['author'];
                $libraryGameLink = $row['game_link'];
                $libraryGamePackageName = $row['game_package_name'];
                $libraryGameImageLink = $row['image_link'];
                $libraryGameRating = $row['rating'];
                $libraryGameClickCount = $row['click_count'];

                $isPublic = $row['is_public'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfGames, array(
                    '1' => $libraryGameId,
                    '2' => $libraryGameTitle,
                    '3' => $libraryGameDescription,
                    '4' => $libraryGameAuthor,
                    '5' => $libraryGameLink,
                    '6' => $libraryGamePackageName,
                    '7' => $libraryGameImageLink,
                    '8' => $libraryGameRating,
                    '9' => $isPublic,
                    'a' => $libraryGameClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getManageContentSubjectGamesList($isDeleted, $subjectId)
    {
        try {
            $school = new school();
            $subject = new subject();

            $responseListOfGames = array();
            $queryListOfGames = "select library_game_id, title, description, author,
            game_link, game_package_name, image_link, rating, click_count, is_public,
            school_id, date_created from library_games where is_deleted = $isDeleted 
            and subject_id = $subjectId order by date_modified desc;";
            $resultListOfGames = mysqli_query($this->con, $queryListOfGames);

            while ($row = mysqli_fetch_array($resultListOfGames)) {
                $libraryGameId = $row['library_game_id'];
                $libraryGameTitle = $row['title'];
                $libraryGameDescription = $row['description'];
                $libraryGameAuthor = $row['author'];
                $libraryGameLink = $row['game_link'];
                $libraryGamePackageName = $row['game_package_name'];
                $libraryGameImageLink = $row['image_link'];
                $libraryGameRating = $row['rating'];
                $libraryGameClickCount = $row['click_count'];

                $isPublic = $row['is_public'];

                $schoolId = $row['school_id'];
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('d/m/Y');

                array_push($responseListOfGames, array(
                    '1' => $libraryGameId,
                    '2' => $libraryGameTitle,
                    '3' => $libraryGameDescription,
                    '4' => $libraryGameAuthor,
                    '5' => $libraryGameLink,
                    '6' => $libraryGamePackageName,
                    '7' => $libraryGameImageLink,
                    '8' => $libraryGameRating,
                    '9' => $isPublic,
                    'a' => $libraryGameClickCount,
                    'b' => $subjectName,
                    'c' => $schoolTitle,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfGames)) {
                return $responseListOfGames;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

